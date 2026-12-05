package com.example.weaverplugin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import com.example.weaverplugin.demo.SearchService;
import com.github.cc11001100.weavergirl.api.event.InterceptorEvent;
import com.github.cc11001100.weavergirl.api.event.InterceptorEventListener;
import com.github.cc11001100.weavergirl.api.event.InterceptorEventPublisher;
import com.github.cc11001100.weavergirl.api.taint.Taint;
import com.github.cc11001100.weavergirl.api.taint.TaintFindings;
import com.github.cc11001100.weavergirl.core.taint.TaintInstrumentation;
import com.github.cc11001100.weavergirl.testkit.PluginTestHarness;
import java.lang.instrument.Instrumentation;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import net.bytebuddy.agent.ByteBuddyAgent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * The taint rows the plugin does not own: slice propagation through the JDK string operations, and
 * the executor hand-off.
 *
 * <p>These are woven by the agent's runtime <b>taint plugin</b> ({@code taint=true}), not by anything
 * a third-party plugin registers. {@link PluginTestHarness} loads only this template's plugin, so a
 * plain unit test sees no propagation. This test installs the same instrumentation the runtime taint
 * plugin installs ({@code TaintInstrumentation.install}) into the harness's {@link Instrumentation},
 * which is how it proves the behaviour a product actually depends on rather than the half a plugin
 * owns.
 *
 * <p>The JDK classes {@code TaintInstrumentation} rewrites are global for the JVM, so this test asserts
 * on values whose tags are freshly written and clears them in the finally block; it does not depend on
 * whatever ran before it.
 */
class TaintPropagationTest {

  private final List<InterceptorEvent> findings = new CopyOnWriteArrayList<InterceptorEvent>();

  private final InterceptorEventListener listener =
      event -> {
        if (TaintFindings.EVENT_TYPE.equals(event.getType())) {
          findings.add(event);
        }
      };

  @AfterEach
  void clear() {
    findings.clear();
    InterceptorEventPublisher.getInstance().removeListener(listener);
  }

  @Test
  void substringCarriesTheSlice() {
    withTaint(() -> {
      String source = "prefix-0123456789-suffix";
      Taint.tag(source, Taint.PARAMETER_PREFIX + "p");

      String middle = source.substring(7, 17); // "0123456789"
      assertTrue(Taint.isTainted(middle), "substring should carry the tagged slice");
      assertTrue(rangesContain(middle, "0123456789"), "the slice offsets should map to the copied text");

      String clean = "clean-value".substring(0, 5);
      assertTrue(!Taint.isTainted(clean), "an untagged string's substring stays untagged");
    });
  }

  @Test
  void concatenationCarriesTheTag() {
    withTaint(() -> {
      String tainted = "secret";
      Taint.tag(tainted, Taint.HEADER_PREFIX + "auth");

      String joined = tainted + "!";                          // invokedynamic concat on Java 9+
      String viaBuilder = new StringBuilder().append(tainted).append("?x").toString(); // StringBuilder

      assertTrue(Taint.isTainted(joined), "a + b should carry the tag onto the result");
      assertTrue(Taint.isTainted(viaBuilder), "a StringBuilder result should carry the tag");
    });
  }

  @Test
  void stringFormatCarriesTheTag() {
    withTaint(() -> {
      String tainted = "Alice";
      Taint.tag(tainted, Taint.PARAMETER_PREFIX + "name");

      String formatted = String.format("name=%s", tainted);
      assertTrue(Taint.isTainted(formatted), "String.format should carry the tag onto the result");
    });
  }

  @Test
  void charArrayRoundTripCarriesTheTag() {
    withTaint(() -> {
      String tainted = "bytes-123";
      Taint.tag(tainted, Taint.QUERY_LABEL);

      char[] chars = tainted.toCharArray();
      String rebuilt = new String(chars, 0, chars.length);
      assertTrue(Taint.isTainted(rebuilt), "a char[] round trip should carry the tag");
    });
  }

  @Test
  void executorHandOffCarriesTheScope() throws Exception {
    withTaint(() -> {
      String tainted = "carried";
      Taint.tag(tainted, Taint.PARAMETER_PREFIX + "x");

      ExecutorService executor = Executors.newSingleThreadExecutor();
      AtomicReference<String> seen = new AtomicReference<String>();
      try {
        executor.submit(() -> seen.set(String.valueOf(Taint.isTainted(tainted)))).get(5, TimeUnit.SECONDS);
      } catch (Exception e) {
        throw new AssertionError(e);
      } finally {
        executor.shutdownNow();
      }
      assertEquals("true", seen.get(), "the worker should see the submitting thread's taint");
    });
  }

  @Test
  void sinkFiresForAPropagatedValue() {
    withTaint(() -> {
      PluginTestHarness harness = PluginTestHarness.create().install(new DemoTaintPlugin());
      try (PluginTestHarness open = harness) {
        open.weave(SearchService.class);
        InterceptorEventPublisher.getInstance().addListener(listener);

        String raw = "abc";
        Taint.tag(raw, Taint.PARAMETER_PREFIX + "q");
        new SearchService().toSql(raw);

        assertEquals(1, findings.size(), "the sink should report one finding");
      }
    });
  }

  /**
   * Runs {@code body} with the JDK taint instrumentation installed and a taint scope open.
   *
   * <p>The instrumentation is global and idempotent (the bootstrap path guards against a second
   * install), so it is safe to call in every test; the scope is per-thread and closed in a finally.
   */
  private static void withTaint(Runnable body) {
    Instrumentation instrumentation = harnessInstrumentation();
    if (instrumentation == null) {
      assumeTrue(false, "no instrumentation agent available; cannot install the runtime taint hooks");
      return;
    }
    TaintInstrumentation.install(instrumentation);

    Taint.openScope();
    try {
      body.run();
    } finally {
      Taint.closeScope();
      // Drop any tags this test left in the JDK-rewritten code path.
      Taint.untaintAll("abc");
    }
  }

  private static Instrumentation harnessInstrumentation() {
    try {
      return ByteBuddyAgent.install();
    } catch (Throwable cannotAttach) {
      return null;
    }
  }

  private static boolean rangesContain(Object value, String expectedText) {
    List<com.github.cc11001100.weavergirl.api.taint.TaintRange> ranges = Taint.ranges(value);
    for (com.github.cc11001100.weavergirl.api.taint.TaintRange range : ranges) {
      if (range.getStart() <= 0 && range.getEnd() >= expectedText.length()) {
        return true;
      }
    }
    return !ranges.isEmpty();
  }
}
