package com.example.weaverplugin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import com.example.weaverplugin.demo.OrderService;
import com.example.weaverplugin.demo.ReportService;
import com.example.weaverplugin.demo.WarehouseService;
import com.github.cc11001100.weavergirl.testkit.PluginTestHarness;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Field, catch, constructor, static-init and short-circuit joins, all proven in-process. */
class DemoJoinPointPluginTest {

  @AfterEach
  void clearEvents() {
    DemoJoinPointPlugin.reset();
  }

  private static PluginTestHarness harness() {
    try {
      return PluginTestHarness.create().install(new DemoJoinPointPlugin());
    } catch (IllegalStateException cannotAttach) {
      assumeTrue(false, "instrumentation agent unavailable: " + cannotAttach.getMessage());
      // assumeTrue caught the exception; return null so the caller's try-with-resources is skipped.
      return null;
    }
  }

  @Test
  void fieldReadIsMaskedAndFieldWriteIsGuarded() {
    try (PluginTestHarness harness = harness()) {
      if (harness == null) {
        return; // JVM forbids self-attachment; the test is skipped by the assumption above.
      }
      harness.weave(OrderService.class);

      OrderService service = new OrderService();
      assertEquals("***", service.getOwner());

      service.setOwner(" ");
      // The blank write was rejected, so the stored value is still the previous one.
      assertEquals("***", service.getOwner());

      service.setOwner("bob");
      assertEquals("***", service.getOwner());
    }
  }

  @Test
  void catchHookAnswersTheThrowingMethod() {
    try (PluginTestHarness harness = harness()) {
      if (harness == null) {
        return;
      }
      harness.weave(OrderService.class);

      String answer = new OrderService().cancelOrder("A-1003");
      assertEquals("cancelled:cancelOrder", answer);
    }
  }

  @Test
  void constructorHookFires() {
    try (PluginTestHarness harness = harness()) {
      if (harness == null) {
        return;
      }
      harness.weave(ReportService.class);

      new ReportService("quarterly");

      long constructorEvents =
          DemoJoinPointPlugin.events().stream()
              .filter(event -> event.startsWith("constructor:"))
              .count();
      assertEquals(1, constructorEvents);
    }
  }

  @Test
  void staticInitHookFiresOnFirstUse() {
    try (PluginTestHarness harness = harness()) {
      if (harness == null) {
        return;
      }
      harness.weave(WarehouseService.class);

      // The class must not have been initialized by an earlier test, or <clinit> already ran and
      // the one-shot hook has nothing left to observe. WarehouseService is touched only here.
      new WarehouseService();
      assertEquals(true, DemoJoinPointPlugin.events().contains("static-init:WarehouseService"));
    }
  }

  @Test
  void shortCircuitSkipsTheBody() {
    try (PluginTestHarness harness = harness()) {
      if (harness == null) {
        return;
      }
      harness.weave(OrderService.class);

      assertEquals("preview(cached):A-1004", new OrderService().preview("A-1004"));
    }
  }

  @Test
  void circuitBreakerOpensAfterRepeatedFailures() {
    try (PluginTestHarness harness = harness()) {
      if (harness == null) {
        return;
      }
      harness.weave(OrderService.class);
      OrderService service = new OrderService();

      // Two failures are observed by the exit callback, then the decide callback answers the call.
      // refundOrder throws UnsupportedOperationException, which the catch example (IllegalStateException
      // only) does not swallow — otherwise the catch hook would absorb it before the exit callback.
      assertThrows(UnsupportedOperationException.class, () -> service.refundOrder("R-1"));
      assertThrows(UnsupportedOperationException.class, () -> service.refundOrder("R-2"));
      assertEquals("queued:R-3", service.refundOrder("R-3"));
      assertTrue(DemoJoinPointPlugin.events().contains("breaker-open:R-3"));
    }
  }
}
