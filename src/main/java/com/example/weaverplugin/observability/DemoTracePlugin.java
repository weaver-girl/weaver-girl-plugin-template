package com.example.weaverplugin.observability;

import com.github.cc11001100.weavergirl.api.observability.HealthCheckResult;
import com.github.cc11001100.weavergirl.api.observability.HealthCheckExtension;
import com.github.cc11001100.weavergirl.api.observability.SpanRecord;
import com.github.cc11001100.weavergirl.api.observability.SpanSink;
import com.github.cc11001100.weavergirl.api.observability.TagEnricher;
import com.github.cc11001100.weavergirl.api.observability.ResourceAttributeProvider;
import com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin;
import com.github.cc11001100.weavergirl.api.plugin.PluginContext;
import com.github.cc11001100.weavergirl.api.plugin.PluginLogger;
import com.github.cc11001100.weavergirl.api.registry.InterceptorRegistry;
import com.github.cc11001100.weavergirl.api.tenant.TenantContext;
import com.github.cc11001100.weavergirl.api.tracing.SpanContext;
import com.github.cc11001100.weavergirl.api.tracing.SpanProcessor;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Receives, governs and enriches spans — the trace-side extension points.
 *
 * <ul>
 *   <li>{@link SpanProcessor} — runs inside {@code Tracer.endSpan}, before every consumer. Returns
 *       {@code null} to drop a span for the built-in exporter <em>and</em> every sink at once.
 *   <li>{@link SpanSink} — receives each completed span on the thread that ended it; this example
 *       only enqueues, and a daemon thread ships the batches, so the application thread never
 *       blocks on a slow backend.
 *   <li>{@link TagEnricher} — adds context tags (tenant, request) before the processor chain runs.
 *   <li>{@link ResourceAttributeProvider} — contributes process-level metadata to every OTLP export.
 *   <li>{@link HealthCheckExtension} — reports the sink's own health in the same health report.
 * </ul>
 *
 * <p>Every contribution is registered through the {@link PluginContext}, which means the engine
 * withdraws it when the plugin is unloaded or hot-replaced. The one resource the engine does not
 * own — the flusher thread — is started only after the enable check (from
 * {@link #registerInterceptors}) and stopped in {@link #destroy()}.
 */
public final class DemoTracePlugin extends AbstractPlugin {

  public static final String NAME = "demo-trace";

  private final AtomicLong accepted = new AtomicLong();
  private final AtomicLong dropped = new AtomicLong();
  private final AtomicLong shipped = new AtomicLong();

  private volatile boolean running;
  private volatile BlockingQueue<SpanRecord> buffer;
  private Thread flusher;
  private int spanBufferCapacity = 4096;
  private PluginLogger log;

  @Override
  public String name() {
    return NAME;
  }

  @Override
  public void init(PluginContext context) {
    // init() runs before the enable check, so it only reads configuration here; no thread starts.
    spanBufferCapacity = (int) context.getConfigLong("spanBuffer", 4096L);
    log = context.getLogger();

    // The observability extension points are not interceptors, so they are registered from init.
    // The context tracks each of them, and the engine withdraws them on unload or hot-replace.
    context.registerSpanProcessor(new DropHealthSpans());
    context.registerSpanSink(new BufferingSink());
    context.registerTagEnricher(new TenantTagEnricher());
    context.registerResourceAttributes(new BuildResourceAttributes());
    context.registerHealthCheckExtension(new SinkHealth());
  }

  @Override
  public void registerInterceptors(InterceptorRegistry registry) {
    // A capability plugin registers no interceptors, so this method is the only place the enable
    // check has passed: it starts the one resource the plugin owns, the flusher thread.
    startFlusher();
  }

  private synchronized void startFlusher() {
    if (running) {
      return;
    }
    final BlockingQueue<SpanRecord> queue = new ArrayBlockingQueue<SpanRecord>(spanBufferCapacity);
    buffer = queue;
    running = true;
    flusher = new Thread(() -> flushLoop(queue), NAME + "-flusher");
    flusher.setDaemon(true);
    flusher.start();
    log.info("demo-trace capturing spans, buffer=" + spanBufferCapacity);
  }

  @Override
  public synchronized void destroy() {
    running = false;
    Thread thread = flusher;
    flusher = null;
    if (thread != null) {
      thread.interrupt();
      try {
        thread.join(2000L);
      } catch (InterruptedException interrupted) {
        Thread.currentThread().interrupt();
      }
    }
    buffer = null;
  }

  private void flushLoop(BlockingQueue<SpanRecord> queue) {
    while (running) {
      try {
        SpanRecord first = queue.poll(1, TimeUnit.SECONDS);
        if (first == null) {
          continue;
        }
        // Drain up to 63 more to form a batch. In a real backend this is where the batch is sent;
        // here it is counted and discarded.
        int batch = 1;
        SpanRecord next;
        while (batch < 64 && (next = queue.poll()) != null) {
          batch++;
        }
        shipped.addAndGet(batch);
      } catch (InterruptedException interrupted) {
        Thread.currentThread().interrupt();
        return;
      }
    }
  }

  /** Counters for the template's tests; a real backend would not expose them this way. */
  public long acceptedSpans() {
    return accepted.get();
  }

  public long droppedSpans() {
    return dropped.get();
  }

  public long shippedSpans() {
    return shipped.get();
  }

  /** Drop health/ready probes so they do not become traces in front of every consumer. */
  static final class DropHealthSpans implements SpanProcessor {
    @Override
    public String name() {
      return "demo-trace-drop-health";
    }

    @Override
    public int priority() {
      return -100; // noise filters run first
    }

    @Override
    public SpanContext process(SpanContext span) {
      String path = span.getAttribute("url.path");
      if ("/health".equals(path) || "/ready".equals(path) || "/metrics".equals(path)) {
        return null;
      }
      return span;
    }
  }

  /** Non-blocking sink: enqueue on the application thread, ship from the flusher. */
  final class BufferingSink implements SpanSink {
    @Override
    public String name() {
      return "demo-trace-buffering";
    }

    @Override
    public void onSpanEnd(SpanRecord span) {
      // Called on the thread that ended the span. Never do IO here: offer, and move on.
      accepted.incrementAndGet();
      if (!buffer.offer(span)) {
        dropped.incrementAndGet();
      }
    }
  }

  /** Add the current tenant to every span, before the processors can see or drop it. */
  static final class TenantTagEnricher implements TagEnricher {
    @Override
    public String name() {
      return "demo-trace-tenant";
    }

    @Override
    public Map<String, String> enrichTags(SpanContext span) {
      String tenant = TenantContext.getTenantId();
      if (tenant == null) {
        return Collections.emptyMap();
      }
      Map<String, String> tags = new LinkedHashMap<String, String>();
      tags.put("tenant.id", tenant);
      return tags;
    }
  }

  /** Process-level metadata for every OTLP export. Explicit agent config wins over these. */
  static final class BuildResourceAttributes implements ResourceAttributeProvider {
    @Override
    public Map<String, String> resourceAttributes() {
      Map<String, String> attributes = new LinkedHashMap<String, String>();
      attributes.put("deployment.template", "weaver-girl-plugin-template");
      return attributes;
    }
  }

  /** Report the sink's health in the agent's normal health report. */
  final class SinkHealth implements HealthCheckExtension {
    @Override
    public String name() {
      return "sink";
    }

    @Override
    public HealthCheckResult checkHealth() {
      if (buffer == null) {
        return HealthCheckResult.down("sink not initialised");
      }
      return dropped.get() > 0
          ? HealthCheckResult.degraded("dropped " + dropped.get() + " spans; backend may be slow")
          : HealthCheckResult.up();
    }
  }
}
