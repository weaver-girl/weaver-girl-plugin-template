package com.example.weaverplugin;

import com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin;
import com.github.cc11001100.weavergirl.api.plugin.PluginContext;
import com.github.cc11001100.weavergirl.api.plugin.PluginLogger;
import com.github.cc11001100.weavergirl.api.registry.InterceptorRegistry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Minimal plugin: records and logs every {@code OrderService} call at method level.
 *
 * <p>This is the smallest complete plugin — the one a reader copies first. It shows the full
 * lifecycle: configuration in {@link #init}, an enable switch in {@link #isEnabled}, one method
 * interception in {@link #registerInterceptors}, and a {@link #destroy}.
 *
 * <p>Interception is declared by class name, not by a compile-time reference. That is what lets a
 * plugin instrument a library it does not bundle, and it keeps the plugin's class loader from
 * linking against application classes.
 *
 * <p>Configuration is scoped by {@link #name()}: in {@code weaver.yml} write
 * {@code plugins: {demo: {tag: checkout}}} and read it with {@code context.getConfig("tag", ...)}.
 * The same value can be a system property {@code -Dweavergirl.plugin.demo.tag=checkout}.
 *
 * <p>The more join points (fields, catch blocks, constructors, static initializers, introductions)
 * are shown in {@link DemoJoinPointPlugin}. The observability extension points are shown in the
 * package {@code com.example.weaverplugin.observability}; a service offered to other plugins is
 * shown in {@code com.example.weaverplugin.service}.
 */
public final class DemoPlugin extends AbstractPlugin {

  public static final String NAME = "demo";
  public static final String TARGET_CLASS = "com.example.weaverplugin.demo.OrderService";

  private static final List<String> EVENTS = Collections.synchronizedList(new ArrayList<String>());

  private String tag = "demo";
  private PluginLogger log;

  @Override
  public String name() {
    return NAME;
  }

  @Override
  public boolean isEnabled(PluginContext context) {
    // init() runs before this, so a plugin switched off has already read its config but done no
    // other work. Default is true; set demo.enabled=false to install it inactive.
    return context.getConfigBoolean("enabled", true);
  }

  @Override
  public void init(PluginContext context) {
    // init runs before the enable check, so it must not start threads or open sockets.
    tag = context.getConfig("tag", "demo");
    log = context.getLogger();
    log.info("demo plugin initialised, tag=" + tag);
  }

  @Override
  public void registerInterceptors(InterceptorRegistry registry) {
    // around(before, after) only observes the call: the body always runs, and the same definition
    // carries all three callbacks. Use around(callback) when the hook itself must decide whether
    // the body runs; see DemoJoinPointPlugin.
    registry.register(
        intercept(TARGET_CLASS)
            .method("placeOrder")
            .name("demo-place-order")
            .around(
                inv -> record("before:" + inv.getArgument(0)),
                inv -> record("after:" + inv.getReturnValue()))
            .onException(inv -> record("failed:" + inv.getThrowable().getMessage()))
            .build());
  }

  @Override
  public void destroy() {
    if (log != null) {
      log.info("demo plugin destroyed, recorded " + EVENTS.size() + " events");
    }
  }

  private void record(String event) {
    EVENTS.add(tag + ":" + event);
    log.info("[demo] " + event);
  }

  /** Observed calls, oldest first. */
  public static List<String> events() {
    synchronized (EVENTS) {
      return new ArrayList<String>(EVENTS);
    }
  }

  public static void reset() {
    EVENTS.clear();
  }
}
