package com.example.weaverplugin.demo;

/**
 * Stand-in for a class with a static initializer.
 *
 * <p>The JVM runs a class's {@code <clinit>} once, on first active use. A static-init hook
 * observes that one execution; it cannot skip it. The type is kept separate from {@link
 * ReportService} so a test that initializes one does not consume the other's one-shot hook.
 */
public class WarehouseService {

  private static final int TRUCK_COUNT;

  static {
    TRUCK_COUNT = 3;
  }

  public int trucks() {
    return TRUCK_COUNT;
  }
}
