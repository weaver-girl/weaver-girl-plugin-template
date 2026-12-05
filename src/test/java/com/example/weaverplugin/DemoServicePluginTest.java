package com.example.weaverplugin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.weaverplugin.service.Clock;
import com.github.cc11001100.weavergirl.api.plugin.PluginContext;
import com.github.cc11001100.weavergirl.api.plugin.PluginServices;
import com.github.cc11001100.weavergirl.testkit.RecordingInterceptorRegistry;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * A published service, proven without the agent.
 *
 * <p>{@link PluginServices} is a process-wide static registry, so this test needs no instrumentation.
 * The context used is the testkit's map-backed double; its default {@code registerService}
 * delegates to {@code PluginServices}, which is exactly the path a real agent context takes before
 * it adds withdrawal tracking.
 */
class DemoServicePluginTest {

  @AfterEach
  void clearServices() {
    PluginServices.clear();
  }

  @Test
  void providerPublishesAndConsumerFindsIt() {
    PluginContext providerContext =
        RecordingInterceptorRegistry.context(DemoServicePlugin.NAME, Collections.<String, String>emptyMap());
    new DemoServicePlugin().init(providerContext);

    List<Clock> clocks = PluginServices.get(Clock.class);
    assertEquals(1, clocks.size());
    assertNotNull(clocks.get(0).now());

    PluginContext consumerContext =
        RecordingInterceptorRegistry.context(
            DemoClockConsumerPlugin.NAME, Collections.<String, String>emptyMap());
    new DemoClockConsumerPlugin().init(consumerContext);
    assertTrue(DemoClockConsumerPlugin.currentTimeMillis() > 0);
  }

  @Test
  void consumerFallsBackWhenNoProvider() {
    PluginContext consumerContext =
        RecordingInterceptorRegistry.context(
            DemoClockConsumerPlugin.NAME, Collections.<String, String>emptyMap());
    DemoClockConsumerPlugin consumer = new DemoClockConsumerPlugin();
    consumer.init(consumerContext);
    assertTrue(consumer.currentTimeMillis() > 0);
  }
}
