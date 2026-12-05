package com.example.weaverplugin;

import com.github.cc11001100.weavergirl.api.observability.HealthCheck;
import com.github.cc11001100.weavergirl.api.observability.HealthCheckResult;
import com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin;
import com.github.cc11001100.weavergirl.api.plugin.PluginContext;
import com.github.cc11001100.weavergirl.api.sampling.SamplingStrategy;
import com.github.cc11001100.weavergirl.api.tenant.TenantContext;
import com.github.cc11001100.weavergirl.api.tracing.SpanContext;
import com.github.cc11001100.weavergirl.api.tracing.Tracer;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The remaining governance hooks a product needs, each on its own method so one plugin shows them
 * all: a standalone health check, a sampling strategy, a class-presence probe, and the trace-header
 * propagation helpers.
 *
 * <ul>
 *   <li>{@link HealthCheck} (not {@code HealthCheckExtension}) — a standalone probe object, for a
 *       component that is not itself an extension.
 *   <li>{@link SamplingStrategy} — decide which invocations are traced; made active immediately.
 *   <li>{@link PluginContext#classPresent} — whether an optional library is on the classpath,
 *       decided <em>without</em> loading it, so a plugin can adapt rather than weave blind.
 *   <li>{@link Tracer#inject} / {@link Tracer#extract} — carry a trace across an HTTP boundary.
 * </ul>
 *
 * <p>The health check and the sampling strategy are registered through the context, so the engine
 * withdraws them with the plugin; the class-presence probe and the header helpers cost nothing
 * until a hook calls them.
 */
public final class DemoGovernancePlugin extends AbstractPlugin {

  public static final String NAME = "demo-governance";

  /** A library this plugin would like to cover if it happens to be present. */
  static final String OPTIONAL_LIBRARY = "io.grpc.Server";

  private PluginContext context;
  private boolean grpcPresent;

  @Override
  public String name() {
    return NAME;
  }

  @Override
  public void init(PluginContext context) {
    this.context = context;

    // Decide once at startup, without loading the class. getClass().getClassLoader() is the
    // plugin's own loader; the context walks it, the thread context and the API loader, so an
    // application library is seen even though the plugin jar does not carry it.
    grpcPresent = context.classPresent(getClass().getClassLoader(), OPTIONAL_LIBRARY);
    context.getLogger().info("demo-governance: " + OPTIONAL_LIBRARY + " present=" + grpcPresent);

    // A standalone health check: the component is not an extension, so it gets its own probe.
    context.registerHealthCheck(new BacklogHealthCheck());

    // A sampling strategy; registering it makes it the active one, so it takes effect immediately.
    context.registerSamplingStrategy(new QuietTenantSampling());

    // A no-op health check for the plugin machinery itself, in the agent's plugin-health channel.
    reportHealthy(context);
  }

  /** Whether the optional library was found; the test asserts on this. */
  public boolean isOptionalLibraryPresent() {
    return grpcPresent;
  }

  /** Inject a trace into outgoing headers; the shape a client interceptor uses. */
  public static Map<String, String> outgoingHeaders(SpanContext span) {
    Map<String, String> headers = new LinkedHashMap<String, String>();
    Tracer.inject(span, headers); // W3C traceparent + baggage + legacy headers
    return headers;
  }

  /** Adopt a trace from incoming headers, or return null when they carry none. */
  public static SpanContext incomingSpan(Map<String, String> headers) {
    return Tracer.extract(headers);
  }

  private static void reportHealthy(PluginContext context) {
    // Plugin-level health is separate from the component checks above; it feeds the agent's
    // plugin-health view. The registry is static and null-safe, so a bare unit context is fine.
    com.github.cc11001100.weavergirl.api.plugin.PluginHealthRegistry.reportHealthy(NAME);
  }

  /** A standalone probe: answers whether a queue is below its ceiling. */
  static final class BacklogHealthCheck implements HealthCheck {
    private final int backlog = 17;
    private final int ceiling = 100;

    @Override
    public String name() {
      return "demo-governance-backlog";
    }

    @Override
    public HealthCheckResult check() {
      return backlog < ceiling
          ? HealthCheckResult.up()
          : HealthCheckResult.degraded("backlog " + backlog + " >= " + ceiling);
    }
  }

  /**
   * Sample every invocation except for one tenant that opted out of tracing.
   *
   * <p>This is a pure in-memory decision on the application thread, so it is deliberately simple:
   * one thread-local read and one string compare. A ratio-based strategy would need a counter; see
   * {@code FixedSamplingStrategy}/{@code ProbabilisticSamplingStrategy} for those. A strategy must
   * never throw — one that throws is bypassed and the invocation is kept.
   */
  static final class QuietTenantSampling implements SamplingStrategy {
    @Override
    public String name() {
      return "demo-governance-quiet-tenant";
    }

    @Override
    public boolean shouldSample() {
      return !"quiet".equals(TenantContext.getTenantId());
    }

    @Override
    public void reset() {
      // No counters to reset.
    }
  }
}
