package com.example.weaverplugin;

import com.example.weaverplugin.service.Clock;
import com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin;
import com.github.cc11001100.weavergirl.api.plugin.PluginContext;
import com.github.cc11001100.weavergirl.api.plugin.PluginServices;
import java.util.List;

/**
 * Consumes the service {@link DemoServicePlugin} publishes.
 *
 * <p>Consumption is by interface, not by class: {@link PluginServices#get} returns every provider
 * registered so far, in registration order. A consumer that must run after the provider states
 * {@code depends() = {"demo-service"}}; a consumer that cannot work without it states
 * {@code requires() = {"demo-service"}} instead, which keeps it unloaded rather than half started.
 *
 * <p>{@link #currentTimeMillis()} falls back to the JDK clock when the provider is absent, which is
 * the normal case in a unit test that installs only this plugin.
 */
public final class DemoClockConsumerPlugin extends AbstractPlugin {

  public static final String NAME = "demo-clock-consumer";

  @Override
  public String name() {
    return NAME;
  }

  @Override
  public String[] depends() {
    // Ordering only: a missing provider does not keep this plugin out.
    return new String[] {DemoServicePlugin.NAME};
  }

  @Override
  public void init(PluginContext context) {
    List<Clock> clocks = PluginServices.get(Clock.class);
    if (clocks.isEmpty()) {
      context.getLogger().warn("no Clock provider registered; using SystemClock directly");
      return;
    }
    context.getLogger().info("demo-clock-consumer using " + clocks.size() + " Clock provider(s)");
  }

  /** A direct look-up, for code that needs the time inside an interceptor. */
  public static long currentTimeMillis() {
    List<Clock> clocks = PluginServices.get(Clock.class);
    return clocks.isEmpty() ? System.currentTimeMillis() : clocks.get(0).now();
  }
}
