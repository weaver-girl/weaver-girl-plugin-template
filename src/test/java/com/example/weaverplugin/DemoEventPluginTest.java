package com.example.weaverplugin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.weaverplugin.observability.DemoEventPlugin;
import com.github.cc11001100.weavergirl.api.event.InterceptorEvent;
import com.github.cc11001100.weavergirl.api.plugin.PluginContext;
import com.github.cc11001100.weavergirl.testkit.RecordingInterceptorRegistry;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * Event publishing, redaction and export, proven without the agent.
 *
 * <p>The testkit's map-backed context forwards the registration calls to the static registries, so
 * this is the same code path the agent runs; the harness is not needed because nothing here weaves.
 */
class DemoEventPluginTest {

  private static PluginContext context(String pluginName) {
    return RecordingInterceptorRegistry.context(pluginName, Collections.<String, String>emptyMap());
  }

  @AfterEach
  void clear() {
    DemoEventPlugin.reset();
  }

  @Test
  void eventIsPublishedRedactedAndDelivered() {
    DemoEventPlugin plugin = new DemoEventPlugin();
    plugin.init(context(DemoEventPlugin.NAME));

    plugin.publishOrderEvent("A-1001", 12L, false);

    List<InterceptorEvent> history = DemoEventPlugin.history();
    assertEquals(1, history.size());
    InterceptorEvent event = history.get(0);
    assertEquals("demo-order", event.getType());
    assertEquals("A-1001", event.getAttributes().get("orderId"));
    // The transformer ran before the listener, so the history carries the redacted value.
    assertEquals("***", event.getAttributes().get("http.header.authorization"));

    // The exporter was activated by the context registration: it saw the same redacted event.
    List<InterceptorEvent> exported = DemoEventPlugin.exported();
    assertEquals(1, exported.size());
    assertEquals("***", exported.get(0).getAttributes().get("http.header.authorization"));

    plugin.destroy();
  }

  @Test
  void alertRuleFiresOnThresholdCrossing() {
    DemoEventPlugin plugin = new DemoEventPlugin();
    plugin.init(context(DemoEventPlugin.NAME));

    com.github.cc11001100.weavergirl.api.alert.AlertEngine.evaluate("demo.placeOrder.failures", 1.0);
    assertTrue(DemoEventPlugin.alerts().size() >= 1);

    com.github.cc11001100.weavergirl.api.alert.AlertEngine.clear();
    plugin.destroy();
  }
}
