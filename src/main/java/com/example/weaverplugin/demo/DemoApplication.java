package com.example.weaverplugin.demo;

/**
 * Runnable target for the end-to-end check. It deliberately has no Weaver-Girl API on its class
 * path: the plugin is loaded by the agent, and the application only sees its own classes.
 *
 * <p>Run it under the agent with {@code plugins/} pointing at the built plugin jar; see
 * {@code README.md} and {@code docs/04-testing.md}. Without the agent it still runs, it just
 * produces no interception output.
 */
public final class DemoApplication {

  public static void main(String[] args) {
    OrderService service = new OrderService();
    System.out.println("placeOrder -> " + service.placeOrder("A-1001"));
    System.out.println("placeOrder -> " + service.placeOrder("A-1002"));
    System.out.println("preview -> " + service.preview("A-1004"));

    System.out.println("owner -> " + service.getOwner());
    service.setOwner("bob");
    System.out.println("owner -> " + service.getOwner());

    System.out.println("report -> " + new ReportService("quarterly").title());
    System.out.println("trucks -> " + new WarehouseService().trucks());

    try {
      System.out.println("cancelOrder -> " + service.cancelOrder("A-1003"));
    } catch (IllegalStateException expected) {
      System.out.println("cancelOrder threw: " + expected.getMessage());
    }

    System.out.println("toSql -> " + new SearchService().toSql("pen"));

    System.out.println("refundOrder -> " + refund(service, "A-1005"));

    // The introduction plugin adds Printable to OrderService at weave time. Without the agent the
    // cast fails, which is the honest answer: src/ never references the plugin, only the interface.
    if (service instanceof Printable) {
      System.out.println("render -> " + ((Printable) service).render());
    } else {
      System.out.println("render -> (no introduction; run under the agent)");
    }
  }

  /** The circuit-breaker example answers the third refund; the first two still throw. */
  private static String refund(OrderService service, String orderId) {
    Object last = null;
    for (int i = 1; i <= 3; i++) {
      try {
        last = service.refundOrder(orderId + "-" + i);
      } catch (UnsupportedOperationException refused) {
        last = "threw:" + refused.getMessage();
      }
    }
    return String.valueOf(last);
  }
}
