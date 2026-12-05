package com.example.weaverplugin;

import com.github.cc11001100.weavergirl.api.context.ContextPropagators;
import com.github.cc11001100.weavergirl.api.context.ContextSnapshot;
import com.github.cc11001100.weavergirl.api.context.GlobalContext;
import com.github.cc11001100.weavergirl.api.context.ThreadContext;
import com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition;
import com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation;
import com.github.cc11001100.weavergirl.api.matcher.ClassMatcher;
import com.github.cc11001100.weavergirl.api.matcher.MethodMatcher;
import com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin;
import com.github.cc11001100.weavergirl.api.plugin.PluginContext;
import com.github.cc11001100.weavergirl.api.pointcut.Pointcut;
import com.github.cc11001100.weavergirl.api.registry.InterceptorRegistry;
import com.github.cc11001100.weavergirl.api.taint.Taint;
import com.github.cc11001100.weavergirl.api.tenant.TenantContext;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * Thread-local state and how to carry it across thread boundaries — the context layer.
 *
 * <p>Three scopes, deliberately different:
 *
 * <ul>
 *   <li>{@link ThreadContext} — request/trace data shared by interceptors on the <em>same</em> thread.
 *       The logging runtime plugin mirrors `traceId`/`spanId`/`tenantId` from it into SLF4J MDC.
 *   <li>{@link GlobalContext} — process-wide values every thread and plugin sees.
 *   <li>{@link TenantContext} / taint scope — structured context with its own propagation rules.
 * </ul>
 *
 * <p>Thread-local state does not cross a thread boundary on its own. Wrap the task (or the executor)
 * so the worker runs with the caller's snapshot and the worker's previous state is restored after:
 *
 * <pre>
 * executor.submit(ContextPropagators.wrap(() -&gt; {
 *   String trace = ThreadContext.get("traceId");   // visible because the caller set it
 * }));
 * </pre>
 *
 * <p>{@link ContextSnapshot}, {@link com.github.cc11001100.weavergirl.api.context.ContextScope}, and
 * the {@link com.github.cc11001100.weavergirl.api.context.ContextPropagator} SPI are the parts a
 * product customizes; the built-in propagators already cover ThreadContext, the tracer span, the
 * tenant, the taint scope and MDC.
 */
public final class DemoContextPlugin extends AbstractPlugin {

  public static final String NAME = "demo-context";

  static final String TARGET = "com.example.weaverplugin.demo.OrderService";

  /**
   * Daemon threads on purpose. A plugin that starts a non-daemon thread keeps the application JVM
   * alive after {@code main} returns, and the agent is not always in a position to stop it. Start
   * daemon threads (or stop them in {@code destroy()}) so a plugin never outlives the application
   * it observes.
   */
  private final ExecutorService pool =
      Executors.newFixedThreadPool(
          2,
          new ThreadFactory() {
            @Override
            public Thread newThread(Runnable task) {
              Thread thread = new Thread(task, NAME + "-worker");
              thread.setDaemon(true);
              return thread;
            }
          });

  @Override
  public String name() {
    return NAME;
  }

  @Override
  public void init(PluginContext context) {
    // Process-wide, visible to every thread and plugin. Set it once at startup.
    GlobalContext.put("deployment.template", "weaver-girl-plugin-template");
  }

  @Override
  public void registerInterceptors(InterceptorRegistry registry) {
    registry.register(
        new InterceptorDefinition(
            "demo-context-capture",
            new Pointcut(ClassMatcher.byName(TARGET), MethodMatcher.byName("placeOrder")),
            new ContextCapturingInterceptor(),
            0));
  }

  @Override
  public void destroy() {
    pool.shutdownNow();
  }

  /**
   * Records the current trace/tenant into ThreadContext, then hands work to a pool wrapped so the
   * worker sees it. This is the shape a plugin uses when an interceptor has to touch another thread.
   */
  private final class ContextCapturingInterceptor
      implements com.github.cc11001100.weavergirl.api.interceptor.Interceptor {

    @Override
    public void before(MethodInvocation invocation) {
      // Same-thread sharing for other interceptors on this call.
      ThreadContext.put("demo.order", invocation.getArgument(0));
      ThreadContext.put("demo.tenant", TenantContext.getTenantId());
      ThreadContext.put("demo.scope", Taint.currentScopeId());

      // A snapshot is immutable and can be moved to another thread or kept for later.
      ContextSnapshot snapshot = ContextSnapshot.capture();

      // ContextPropagators.wrap captures the caller's context at wrap time and restores it in the
      // worker, then puts the worker's previous state back in a finally block.
      final Runnable task =
          new Runnable() {
            @Override
            public void run() {
              String order = ThreadContext.get("demo.order");
              String tenant = ThreadContext.get("demo.tenant");
              if (order != null || tenant != null) {
                // In a real plugin this is where a batch record is emitted.
                record("async:" + order + "/" + tenant);
              }
            }
          };
      pool.execute(ContextPropagators.wrap(task));

      // Or move the snapshot explicitly when wrap() is not an option.
      pool.execute(() -> snapshot.activate().close());
    }

    @Override
    public void after(MethodInvocation invocation) {
      ThreadContext.remove("demo.order");
      ThreadContext.remove("demo.tenant");
      ThreadContext.remove("demo.scope");
    }
  }

  private static final Map<String, String> EVENTS = new HashMap<String, String>();

  private static synchronized void record(String event) {
    EVENTS.put(event, "1");
  }

  /** Events observed by the worker thread; used by the template's tests. */
  public static synchronized int asyncEvents() {
    return EVENTS.size();
  }

  public static synchronized void reset() {
    EVENTS.clear();
  }

  /** Process-wide value a plugin set at startup. */
  public static String templateMarker() {
    return GlobalContext.get("deployment.template", "unset");
  }

  /**
   * Whether a worker sees the caller's ThreadContext through {@link ContextPropagators#wrap}. Kept
   * here so the test documents the exact contract without starting the pool.
   */
  public static boolean contextCrossesWithWrap(String key, String value) {
    ThreadContext.put(key, value);
    try {
      final boolean[] seen = new boolean[1];
      // An explicit Runnable overload; a lambda would resolve to the Callable overload.
      ContextPropagators.wrap(
              new Runnable() {
                @Override
                public void run() {
                  seen[0] = value.equals(ThreadContext.get(key));
                }
              })
          .run();
      return seen[0];
    } finally {
      ThreadContext.remove(key);
    }
  }
}
