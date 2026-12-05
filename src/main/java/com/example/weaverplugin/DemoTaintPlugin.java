package com.example.weaverplugin;

import com.example.weaverplugin.demo.SearchService;
import com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition;
import com.github.cc11001100.weavergirl.api.matcher.ClassMatcher;
import com.github.cc11001100.weavergirl.api.matcher.MethodMatcher;
import com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin;
import com.github.cc11001100.weavergirl.api.plugin.PluginContext;
import com.github.cc11001100.weavergirl.api.pointcut.Pointcut;
import com.github.cc11001100.weavergirl.api.registry.InterceptorRegistry;
import com.github.cc11001100.weavergirl.api.taint.Taint;
import com.github.cc11001100.weavergirl.api.taint.TaintFindings;
import com.github.cc11001100.weavergirl.api.taint.TaintSanitizerInterceptor;

/**
 * An IAST-shaped plugin: tags untrusted input, reports when it reaches a sink, and clears the mark
 * when a sanitiser has made the value safe.
 *
 * <p>The pieces, in the order a real scanner uses them:
 *
 * <ul>
 *   <li>{@link Taint#openScope()} / {@link Taint#closeScope()} — a per-request taint scope. The
 *       agent's HTTP plugin opens one per request when {@code taint=true}; a plugin that instruments
 *       a non-HTTP entry point (a message consumer, a scheduled job) opens one itself.
 *   <li>{@link Taint#tag(Object, String)} — mark an input with its origin label.
 *   <li>Propagation — {@code String.concat}, {@code substring}, builders, {@code String.format},
 *       char/byte round trips, {@code invokedynamic} concatenation, and the executor hand-off are
 *       already woven by the runtime taint plugin. A plugin only adds tags for flows it owns.
 *   <li>{@link Taint#sink(String, Object...)} — report a finding for a sink with no built-in advice.
 *   <li>{@link TaintSanitizerInterceptor} — clear tags on an encoder/validator's result.
 *   <li>{@link TaintFindings#EVENT_TYPE} — every finding arrives as an {@code InterceptorEvent}, so
 *       the event listener and exporter above carry it too.
 * </ul>
 *
 * <p>{@code Taint.openScope()} also installs the finding publisher, so a caller only has to open
 * and close the scope. This plugin installs it once in {@link #init} too, so findings published
 * outside a scope (from code under test that tags directly) are still delivered.
 */
public final class DemoTaintPlugin extends AbstractPlugin {

  public static final String NAME = "demo-taint";

  static final String TARGET = "com.example.weaverplugin.demo.SearchService";

  @Override
  public String name() {
    return NAME;
  }

  @Override
  public void init(PluginContext context) {
    TaintFindings.install();
    context.getLogger().info("demo-taint installed; findings arrive as " + TaintFindings.EVENT_TYPE);
  }

  @Override
  public void registerInterceptors(InterceptorRegistry registry) {
    // Sink: a value reaching toSql is reported when it still carries taint. A real plugin would
    // call this from the interceptor of the actual dangerous call (SQL execution, command exec).
    registry.register(
        intercept(TARGET)
            .method("toSql")
            .name("demo-taint-sql-sink")
            .before(inv -> Taint.sink(Taint.SINK_SQL, inv.getArgument(0)))
            .build());

    // Sanitiser: the result of sanitize() is safe. The interceptor clears the tags on the return
    // value, so a value that was tainted stops being tainted once it passes through.
    registry.register(
        new InterceptorDefinition(
            "demo-taint-sanitizer",
            new Pointcut(
                ClassMatcher.byName(TARGET), MethodMatcher.byName("sanitize")),
            TaintSanitizerInterceptor.returnValue()));
  }

  /**
   * Opens a taint scope around a call. A plugin that owns an entry point wraps it:
   * <pre>
   * try (AutoCloseable scope = DemoTaintPlugin.openScope()) { handle(message); }
   * </pre>
   * The agent's HTTP plugin already does this for web requests; this helper is for the rest. The
   * same shape works for a message consumer or a scheduled job whose input a plugin tags itself.
   */
  public static AutoCloseable openScope() {
    Taint.openScope();
    return new AutoCloseable() {
      @Override
      public void close() {
        Taint.closeScope();
      }
    };
  }
}
