package com.example.weaverplugin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.weaverplugin.observability.DemoMetricsPlugin;
import com.example.weaverplugin.observability.DemoTracePlugin;
import com.github.cc11001100.weavergirl.api.metrics.MetricRegistry;
import com.github.cc11001100.weavergirl.api.metrics.MetricSnapshot;
import com.github.cc11001100.weavergirl.api.observability.SpanSinks;
import com.github.cc11001100.weavergirl.api.tracing.Tracer;
import com.github.cc11001100.weavergirl.testkit.PluginTestHarness;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Trace and metric extension points, proven in-process. */
class ObservabilityPluginTest {

  @AfterEach
  void clear() {
    MetricRegistry.clear();
    SpanSinks.clear();
    Tracer.clearCurrentSpan();
  }

  @Test
  void spanSinkReceivesACompletedSpan() {
    try (PluginTestHarness harness = PluginTestHarness.create()) {
      DemoTracePlugin plugin = new DemoTracePlugin();
      harness.install(plugin);

      // The sink is a completion listener, not a woven hook, so a span opened and closed by the
      // application is enough to exercise it. The flusher drains asynchronously, so wait briefly.
      Tracer.startSpan("demo-operation");
      Tracer.endSpan("demo-operation", "OK");

      assertEquals(1, SpanSinks.getSinks().size());
      assertEquals("demo-trace-buffering", SpanSinks.getSinks().get(0).name());
      assertTrue(plugin.acceptedSpans() >= 1, "the sink should have accepted the span");
    }
  }

  @Test
  void recordedMetricIsReadableAsASnapshot() {
    try (PluginTestHarness harness = PluginTestHarness.create()) {
      DemoMetricsPlugin plugin = new DemoMetricsPlugin();
      harness.install(plugin);

      plugin.recordCall();

      MetricSnapshot snapshot = MetricRegistry.snapshot("demo.placeOrder.calls");
      assertEquals(1L, snapshot.getCount());
      assertEquals(1.0, snapshot.getSum());
    }
  }

  @Test
  void closeWithdrawsTheSink() {
    PluginTestHarness harness = PluginTestHarness.create();
    try {
      harness.install(new DemoTracePlugin());
      assertEquals(1, SpanSinks.getSinks().size());
    } finally {
      harness.close();
    }
    // close() withdraws what the plugin registered through the context, so the next test starts
    // with no sink of this plugin's.
    assertEquals(0, SpanSinks.getSinks().size());
  }
}
