package com.example.weaverplugin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.cc11001100.weavergirl.api.observability.HealthCheck;
import com.github.cc11001100.weavergirl.api.observability.HealthChecks;
import com.github.cc11001100.weavergirl.api.observability.HealthReport;
import com.github.cc11001100.weavergirl.api.plugin.PluginContext;
import com.github.cc11001100.weavergirl.api.sampling.SamplingStrategyRegistry;
import com.github.cc11001100.weavergirl.api.tenant.TenantContext;
import com.github.cc11001100.weavergirl.api.tracing.SpanContext;
import com.github.cc11001100.weavergirl.api.tracing.Tracer;
import com.github.cc11001100.weavergirl.testkit.PluginTestHarness;
import com.github.cc11001100.weavergirl.testkit.RecordingInterceptorRegistry;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Health checks, sampling, class-presence and trace-header helpers, proven without the agent. */
class DemoGovernancePluginTest {

  @AfterEach
  void clear() {
    HealthChecks.clear();
    SamplingStrategyRegistry.clear();
    TenantContext.clear();
  }

  @Test
  void standaloneHealthCheckIsEvaluated() {
    DemoGovernancePlugin plugin = new DemoGovernancePlugin();
    plugin.init(context());

    HealthReport report = HealthChecks.checkAll();
    assertTrue(report.getComponentCount() >= 1);
    assertNotNull(report.getComponents().get("demo-governance-backlog"));
    assertTrue(report.getComponents().get("demo-governance-backlog").isUp());
  }

  @Test
  void classPresentDoesNotLoadOrThrowForAnAbsentOptionalLibrary() {
    // A real PluginContext (the harness builds the agent's DefaultPluginContext) answers the probe
    // from the class loaders; the map-backed test double always answers true, which is why this
    // uses the harness rather than RecordingInterceptorRegistry.context.
    try (PluginTestHarness harness = PluginTestHarness.create()) {
      DemoGovernancePlugin plugin = new DemoGovernancePlugin();
      harness.install(plugin);
      // gRPC is not on this project's classpath; the probe must answer false, not blow up.
      assertFalse(plugin.isOptionalLibraryPresent(), "io.grpc.Server must not be reported present");
    }
  }

  @Test
  void samplingStrategyIsActiveImmediatelyAndCanOptOutOneTenant() {
    DemoGovernancePlugin plugin = new DemoGovernancePlugin();
    plugin.init(context());

    assertEquals(
        "demo-governance-quiet-tenant", SamplingStrategyRegistry.getActiveName());

    TenantContext.setTenantId("quiet");
    for (int i = 0; i < 50; i++) {
      assertFalse(SamplingStrategyRegistry.decide(), "the quiet tenant opts out of every sample");
    }
    TenantContext.clear();
    assertTrue(SamplingStrategyRegistry.decide(), "a tenant without the opt-out is sampled");
  }

  @Test
  void traceHeadersSurviveInjectAndExtract() {
    Tracer.clearCurrentSpan();
    SpanContext span = Tracer.startSpan("demo-op");
    try {
      Map<String, String> headers = DemoGovernancePlugin.outgoingHeaders(span);
      assertTrue(headers.containsKey(Tracer.TRACEPARENT_HEADER));

      SpanContext extracted = DemoGovernancePlugin.incomingSpan(headers);
      assertNotNull(extracted);
      assertEquals(span.getTraceId(), extracted.getTraceId());
      assertEquals(span.getSpanId(), extracted.getSpanId());
    } finally {
      Tracer.endSpan("demo-op", "OK");
    }
    assertNull(DemoGovernancePlugin.incomingSpan(Collections.<String, String>emptyMap()));
  }

  @Test
  void healthCheckInterfaceIsImplementedDirectly() {
    // A standalone HealthCheck carries its own name() and check(); registering it does not add a
    // HealthCheckExtension. This asserts the shape the plugin uses.
    HealthCheck check = new DemoGovernancePlugin.BacklogHealthCheck();
    assertEquals("demo-governance-backlog", check.name());
    assertTrue(check.check().isUp());
  }

  private static PluginContext context() {
    return RecordingInterceptorRegistry.context(DemoGovernancePlugin.NAME, Collections.<String, String>emptyMap());
  }
}
