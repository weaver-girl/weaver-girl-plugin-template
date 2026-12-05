package com.example.weaverplugin;

import com.example.weaverplugin.service.Clock;
import com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin;
import com.github.cc11001100.weavergirl.api.plugin.PluginContext;
import com.github.cc11001100.weavergirl.api.plugin.PluginServices;

/**
 * Publishes a {@link Clock} service other plugins can consume.
 *
 * <p>A service is how one plugin builds on another without naming it: the provider registers an
 * implementation of an interface, and the consumer looks the interface up. Neither side knows the
 * other's class. The engine withdraws the registration when the provider is unloaded or
 * destroyed, which a direct {@code PluginServices.register} call would not do.
 *
 * <p>For a consumer outside this template to see {@link Clock}, the provider jar must export its
 * package in {@code META-INF/weaver-girl-plugin.properties}:
 *
 * <pre>
 * plugin.exports=com.example.weaverplugin.service
 * </pre>
 *
 * and the consumer must declare {@code depends() = {"demo-service"}}.
 *
 * <p>This plugin has no interceptors: {@code registerInterceptors} is left at its no-op default,
 * which is exactly what a capability plugin should do.
 */
public final class DemoServicePlugin extends AbstractPlugin {

  public static final String NAME = "demo-service";

  @Override
  public String name() {
    return NAME;
  }

  @Override
  public void init(PluginContext context) {
    // The context remembers what this plugin published and withdraws it on unload.
    context.registerService(Clock.class, new SystemClock());
    context.getLogger().info("demo-service published " + Clock.class.getName());
  }

  /** The published implementation. A consumer gets this through {@code PluginServices.get}. */
  public static final class SystemClock implements Clock {
    @Override
    public long now() {
      return System.currentTimeMillis();
    }
  }
}
