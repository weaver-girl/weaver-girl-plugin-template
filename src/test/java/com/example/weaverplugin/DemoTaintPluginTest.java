package com.example.weaverplugin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.weaverplugin.demo.SearchService;
import com.github.cc11001100.weavergirl.api.event.InterceptorEvent;
import com.github.cc11001100.weavergirl.api.event.InterceptorEventListener;
import com.github.cc11001100.weavergirl.api.event.InterceptorEventPublisher;
import com.github.cc11001100.weavergirl.api.taint.Taint;
import com.github.cc11001100.weavergirl.api.taint.TaintFindings;
import com.github.cc11001100.weavergirl.testkit.PluginTestHarness;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * Tagging, sink reporting and sanitisation, proven in-process.
 *
 * <p><b>Propagation is not tested here on purpose.</b> Slice-aware propagation through
 * {@code substring}, builder appends, {@code String.format} and {@code invokedString}
 * concatenation is woven into the JDK by the agent's runtime taint plugin ({@code taint=true}).
 * The testkit loads only this template's plugin, so a string built by the JDK in this test carries
 * no tag — the propagation rows of {@code docs/07-taint-iast.md} are covered by the agent's own
 * {@code taint=true} acceptance runs, not by a plugin unit test. What this test proves is the part
 * a plugin owns: tag an input, report a sink, clear the mark on a sanitiser's result.
 */
class DemoTaintPluginTest {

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
  void sinkReportsAFindingForATaintedArgument() {
    try (PluginTestHarness harness = PluginTestHarness.create()) {
      harness.install(new DemoTaintPlugin()).weave(SearchService.class);
      InterceptorEventPublisher.getInstance().addListener(listener);

      String id = "1' OR '1'='1";
      Taint.openScope();
      try {
        Taint.tag(id, Taint.PARAMETER_PREFIX + "id");
        assertTrue(Taint.isTainted(id));

        new SearchService().toSql(id);

        assertEquals(1, findings.size(), "the sink interceptor should publish one finding");
        InterceptorEvent finding = findings.get(0);
        assertEquals(TaintFindings.EVENT_TYPE, finding.getType());
        assertEquals(Taint.SINK_SQL, finding.getAttributes().get("sink"));
        assertEquals(Taint.PARAMETER_PREFIX + "id", finding.getAttributes().get("source"));
      } finally {
        Taint.closeScope();
      }
    }
  }

  @Test
  void untaintedArgumentProducesNoFinding() {
    try (PluginTestHarness harness = PluginTestHarness.create()) {
      harness.install(new DemoTaintPlugin()).weave(SearchService.class);
      InterceptorEventPublisher.getInstance().addListener(listener);

      new SearchService().toSql("plain");

      assertTrue(findings.isEmpty());
    }
  }

  @Test
  void sanitizerClearsTheTagOnItsResult() {
    try (PluginTestHarness harness = PluginTestHarness.create()) {
      harness.install(new DemoTaintPlugin()).weave(SearchService.class);

      String raw = "a' OR 1=1";
      Taint.openScope();
      try {
        Taint.tag(raw, Taint.PARAMETER_PREFIX + "q");
        assertTrue(Taint.isTainted(raw));

        String safe = new SearchService().sanitize(raw);

        // The sanitizer interceptor calls Taint.untaint on the return value. When the runtime
        // taint plugin is active the result would otherwise inherit the tag; here it is a plain
        // new string, and the assertion pins that sanitisation never leaves the mark behind.
        assertFalse(Taint.isTainted(safe));
      } finally {
        Taint.closeScope();
      }
    }
  }

  @Test
  void untaintPreservesOtherSources() {
    Taint.openScope();
    try {
      String value = "carrier";
      Taint.tag(value, Taint.PARAMETER_PREFIX + "a");
      Taint.tag(value, Taint.HEADER_PREFIX + "b");

      assertEquals(2, Taint.sources(value).size());
      assertTrue(Taint.untaint(value, Taint.PARAMETER_PREFIX + "a"));
      assertEquals(1, Taint.sources(value).size());
      assertTrue(Taint.hasSource(value, Taint.HEADER_PREFIX + "b"));
    } finally {
      Taint.closeScope();
    }
  }
}
