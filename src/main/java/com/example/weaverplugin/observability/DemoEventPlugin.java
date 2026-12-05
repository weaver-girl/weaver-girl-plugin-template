package com.example.weaverplugin.observability;

import com.github.cc11001100.weavergirl.api.alert.AlertChannel;
import com.github.cc11001100.weavergirl.api.alert.AlertEvent;
import com.github.cc11001100.weavergirl.api.alert.AlertRule;
import com.github.cc11001100.weavergirl.api.event.InterceptorEvent;
import com.github.cc11001100.weavergirl.api.event.InterceptorEventPublisher;
import com.github.cc11001100.weavergirl.api.event.InterceptorEventTransformer;
import com.github.cc11001100.weavergirl.api.exporter.DataExporter;
import com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin;
import com.github.cc11001100.weavergirl.api.plugin.PluginContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Turns intercepted calls into events, governs them, and exports them — the event-side extension
 * points.
 *
 * <ul>
 *   <li>{@link InterceptorEventPublisher#publish(InterceptorEvent)} — publish a structured event
 *       from an interceptor; every listener and exporter sees it.
 *   <li>{@link com.github.cc11001100.weavergirl.api.event.InterceptorEventListener} — subscribe
 *       in-process (this example records a history a test can assert on).
 *   <li>{@link InterceptorEventTransformer} — redact or drop an event before any consumer sees it.
 *   <li>{@link DataExporter} — ship events to a backend. This example keeps them in memory;
 *       register it through the context so it is activated and withdrawn with the plugin.
 *   <li>{@link AlertRule} + {@link AlertChannel} — fire when a threshold is crossed.
 * </ul>
 *
 * <p>Everything runs on the thread that published the event, so nothing here blocks or does IO;
 * a real exporter would enqueue and ship from its own thread.
 */
public final class DemoEventPlugin extends AbstractPlugin {

  public static final String NAME = "demo-events";

  private static final List<InterceptorEvent> HISTORY =
      Collections.synchronizedList(new ArrayList<InterceptorEvent>());
  private static final List<AlertEvent> ALERTS =
      Collections.synchronizedList(new ArrayList<AlertEvent>());
  private static final List<InterceptorEvent> EXPORTED = new CopyOnWriteArrayList<InterceptorEvent>();

  @Override
  public String name() {
    return NAME;
  }

  @Override
  public void init(PluginContext context) {
    context.registerEventListener(event -> HISTORY.add(event));
    context.registerEventTransformer(new AuthorizationRedactor());
    context.registerDataExporter(new InMemoryExporter());
    context.registerAlertRule(
        AlertRule.builder()
            .name("demo-order-failures")
            .type("custom")
            .metric("demo.placeOrder.failures")
            .operator("gt")
            .threshold(0.0)
            .severity("warning")
            .message("placeOrder failed")
            .build());
    context.registerAlertChannel(alert -> ALERTS.add(alert));
    context.getLogger().info("demo-events listening and exporting");
  }

  @Override
  public void destroy() {
    HISTORY.clear();
    ALERTS.clear();
    EXPORTED.clear();
  }

  /** Called from an interceptor; a real plugin would publish from inside the callback. */
  public void publishOrderEvent(String orderId, long durationMs, boolean failed) {
    InterceptorEvent event =
        InterceptorEvent.builder()
            .type("demo-order")
            .plugin(NAME)
            .className("OrderService")
            .methodName("placeOrder")
            .durationMs(durationMs)
            .attribute("orderId", orderId)
            .attribute("failed", Boolean.toString(failed))
            .attribute("http.header.authorization", "Bearer secret-token")
            .build();
    InterceptorEventPublisher.getInstance().publish(event);
  }

  /** Events this plugin's exporter received; used by the template's tests. */
  public static List<InterceptorEvent> history() {
    synchronized (HISTORY) {
      return new ArrayList<InterceptorEvent>(HISTORY);
    }
  }

  /** Alerts this plugin's channel received. */
  public static List<AlertEvent> alerts() {
    synchronized (ALERTS) {
      return new ArrayList<AlertEvent>(ALERTS);
    }
  }

  public static void reset() {
    HISTORY.clear();
    ALERTS.clear();
    EXPORTED.clear();
  }

  /** Redact a header before listeners, exporters, and the event history see it. */
  static final class AuthorizationRedactor implements InterceptorEventTransformer {
    @Override
    public String name() {
      return "demo-events-redactor";
    }

    @Override
    public InterceptorEvent transform(InterceptorEvent event) {
      if (!event.getAttributes().containsKey("http.header.authorization")) {
        return event;
      }
      return event.toBuilder().attribute("http.header.authorization", "***").build();
    }
  }

  /**
   * An exporter that records what it was given instead of sending it. A real exporter would enqueue
   * here and ship from its own thread; the point is that a context-registered exporter is active
   * immediately, with no separate {@code activate} call.
   */
  static final class InMemoryExporter implements DataExporter {
    @Override
    public String name() {
      return "demo-events-memory";
    }

    @Override
    public void export(InterceptorEvent event) {
      EXPORTED.add(event);
    }
  }

  /** Events the exporter was handed, to show that registration activated it. */
  public static List<InterceptorEvent> exported() {
    synchronized (EXPORTED) {
      return new ArrayList<InterceptorEvent>(EXPORTED);
    }
  }
}
