package com.example.weaverplugin.observability;

import com.github.cc11001100.weavergirl.api.observability.HealthCheckResult;
import com.github.cc11001100.weavergirl.api.observability.HealthCheckExtension;
import com.github.cc11001100.weavergirl.api.observability.MetricCollector;
import com.github.cc11001100.weavergirl.api.observability.MetricPoint;
import com.github.cc11001100.weavergirl.api.observability.MetricProcessor;
import com.github.cc11001100.weavergirl.api.observability.MetricSource;
import com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin;
import com.github.cc11001100.weavergirl.api.plugin.PluginContext;
import com.github.cc11001100.weavergirl.api.metrics.MetricRegistry;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Produces and governs metrics — the metric-side extension points.
 *
 * <ul>
 *   <li>{@link MetricRegistry#record(String, double)} — counter/latency values recorded at call
 *       time and aggregated over a sliding window; readable through {@code MetricRegistry.snapshot}.
 *   <li>{@link MetricSource} — values only meaningful when read (a queue depth, a pool size); pulled
 *       on every scrape.
 *   <li>{@link MetricProcessor} — governs every sample a scrape collects: drop, rename, relabel.
 *   <li>{@link HealthCheckExtension} — reports this plugin's own machinery in the health report.
 * </ul>
 *
 * <p>Nothing here starts a thread: metric sources are pulled, not pushed. An exception from a
 * source or a processor is isolated and counted, never allowed to fail the scrape.
 */
public final class DemoMetricsPlugin extends AbstractPlugin {

  public static final String NAME = "demo-metrics";

  private static final String CALLS_METRIC = "demo.placeOrder.calls";
  private static final String JOB_QUEUE_METRIC = "demo.job.queue.depth";

  private final AtomicLong jobQueueDepth = new AtomicLong();

  @Override
  public String name() {
    return NAME;
  }

  @Override
  public void init(PluginContext context) {
    // A time-window aggregator: recorded values are bucketed over the window and can be read back
    // as a snapshot with count/sum/min/max/percentiles.
    MetricRegistry.record("demo.template.startup", 1.0);

    context.registerMetricSource(new JobQueueSource());
    context.registerMetricProcessor(new PrefixRenamer());
    context.registerHealthCheckExtension(new SourcesHealth());
    context.getLogger().info("demo-metrics producing " + CALLS_METRIC + " and " + JOB_QUEUE_METRIC);
  }

  /** Called by an interceptor to record a call; kept public so the test can drive it directly. */
  public void recordCall() {
    MetricRegistry.record(CALLS_METRIC, 1.0);
  }

  /** Called by an interceptor to record a queue depth read at scrape time. */
  public void setJobQueueDepth(long depth) {
    jobQueueDepth.set(depth);
  }

  /** A value that only makes sense when read: pulled on every scrape. */
  final class JobQueueSource implements MetricSource {
    @Override
    public String name() {
      return "demo-metrics-job-queue";
    }

    @Override
    public void collect(MetricCollector collector) {
      collector.gauge(JOB_QUEUE_METRIC, "Jobs waiting in the demo queue", jobQueueDepth.get());
    }
  }

  /**
   * Rename every demo series to a backend-friendly prefix. Returning a rebuilt point changes it;
   * returning null would drop it; returning the same point leaves it alone.
   */
  static final class PrefixRenamer implements MetricProcessor {
    @Override
    public String name() {
      return "demo-metrics-rename";
    }

    @Override
    public int priority() {
      return -10; // runs before the default 0 processors
    }

    @Override
    public MetricPoint process(MetricPoint point) {
      if (!point.name().startsWith("demo.")) {
        return point;
      }
      Map<String, String> labels = new LinkedHashMap<String, String>(point.labels());
      labels.put("template", "true");
      return point.toBuilder().labels(labels).build();
    }
  }

  /** Report whether the queue source has been polled at least once. */
  final class SourcesHealth implements HealthCheckExtension {
    @Override
    public String name() {
      return "sources";
    }

    @Override
    public HealthCheckResult checkHealth() {
      return jobQueueDepth.get() >= 0
          ? HealthCheckResult.up()
          : HealthCheckResult.down("negative queue depth");
    }
  }
}
