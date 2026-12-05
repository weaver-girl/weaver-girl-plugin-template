package com.example.weaverplugin;

import com.github.cc11001100.weavergirl.api.interceptor.CatchInvocation;
import com.github.cc11001100.weavergirl.api.interceptor.FieldInvocation;
import com.github.cc11001100.weavergirl.api.interceptor.Interceptor;
import com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition;
import com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation;
import com.github.cc11001100.weavergirl.api.matcher.ClassMatcher;
import com.github.cc11001100.weavergirl.api.matcher.MethodMatcher;
import com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin;
import com.github.cc11001100.weavergirl.api.plugin.PluginContext;
import com.github.cc11001100.weavergirl.api.pointcut.Pointcut;
import com.github.cc11001100.weavergirl.api.registry.InterceptorRegistry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Every join point beyond a plain method hook, on one plugin: the four the builder exposes
 * (field read, field write, catch, short-circuit) and the two it cannot (constructor, static
 * initializer).
 *
 * <p>Read this when the simple {@link DemoPlugin} is not enough:
 *
 * <ul>
 *   <li><b>Field read</b> — {@code interceptField(...).onGet(...)} replaces the value the caller
 *       sees, without touching the stored field.
 *   <li><b>Field write</b> — {@code onSet(...)} replaces the value being stored or rejects it with
 *       {@code skipWrite()}.
 *   <li><b>Catch</b> — {@code interceptCatch(...).onCatch(...)} answers a method that threw, either
 *       by swallowing the exception and returning a fallback or by replacing the exception.
 *   <li><b>Constructor</b> — the builder cannot select {@code <init>}, so this uses a raw
 *       {@link InterceptorDefinition} with {@code MethodMatcher.byConstructor}.
 *   <li><b>Static initializer</b> — likewise raw, with {@code AdviceMode.STATIC_INIT}; the JVM runs
 *       {@code <clinit>} once per class and it cannot be skipped.
 *   <li><b>Short-circuit</b> — {@code around(inv -> ...)} without calling {@code proceed()} skips
 *       the body; this is the shape a cache or a circuit breaker needs.
 *   <li><b>Three-callback around</b> — {@code around(decide, onSuccess, onFailure)} is the shape a
 *       circuit breaker needs: the decide callback chooses whether to proceed, and the exit callbacks
 *       see the outcome. It is one definition on purpose; two definitions would weave the advice
 *       into the method twice.
 * </ul>
 *
 * <p>The engine limits each of these inherits are documented in {@code docs/03-interceptors.md}:
 * field hooks only see accessor methods, catch hooks fire on method exit, constructor hooks cannot
 * skip or see exceptions, and static-init hooks cannot skip.
 */
public final class DemoJoinPointPlugin extends AbstractPlugin {

  public static final String NAME = "demo-joinpoint";

  /**
   * One interceptor instance serves every application thread, so shared state is atomic rather than
   * a plain field: a plain counter would interleave between requests. See docs/01 and AGENTS.md.
   */
  private final AtomicInteger consecutiveFailures = new AtomicInteger();

  static final String ORDER = "com.example.weaverplugin.demo.OrderService";
  static final String REPORT = "com.example.weaverplugin.demo.ReportService";
  static final String WAREHOUSE = "com.example.weaverplugin.demo.WarehouseService";

  private static final List<String> EVENTS = Collections.synchronizedList(new ArrayList<String>());

  @Override
  public String name() {
    return NAME;
  }

  @Override
  public void init(PluginContext context) {
    context.getLogger().info("join-point plugin initialised");
  }

  @Override
  public void registerInterceptors(InterceptorRegistry registry) {
    // --- Field read: mask the owner, without changing what is stored. ---------------------------
    registry.register(
        interceptField(ORDER, "owner")
            .name("demo-field-read")
            .onGet(DemoJoinPointPlugin::maskOwner)
            .build());

    // --- Field write: reject blank values, accept the rest. --------------------------------------
    registry.register(
        interceptField(ORDER, "owner")
            .name("demo-field-write")
            .onSet(DemoJoinPointPlugin::guardOwner)
            .build());

    // --- Catch: answer cancelOrder's IllegalStateException with a fallback string. ---------------
    registry.register(
        interceptCatch(ORDER, "java.lang.IllegalStateException")
            .name("demo-catch")
            .onCatch(DemoJoinPointPlugin::recoverFromCancel)
            .build());

    // --- Constructor: the builder selects by method name, so <init> needs a raw definition. ------
    registry.register(
        new InterceptorDefinition(
            "demo-constructor",
            new Pointcut(ClassMatcher.byName(REPORT), MethodMatcher.byConstructor("java.lang.String")),
            new ConstructorWatcher(),
            0));

    // --- Static initializer: raw definition, and AdviceMode.STATIC_INIT is required. -------------
    registry.register(
        new InterceptorDefinition(
            "demo-static-init",
            new Pointcut(ClassMatcher.byName(WAREHOUSE), MethodMatcher.byName("<clinit>")),
            new StaticInitWatcher(),
            0,
            InterceptorDefinition.AdviceMode.STATIC_INIT));

    // --- Short-circuit: an around callback that never calls proceed() skips the body. -----------
    registry.register(
        intercept(ORDER)
            .method("preview")
            .name("demo-preview-cache")
            .around(DemoJoinPointPlugin::answerPreviewFromCache)
            .build());

    // --- Circuit breaker shape: one definition, decide + observe the outcome. -------------------
    // Separate definitions would weave the advice into refundOrder twice; the three-callback form
    // is the only way to decide and observe in one hook.
    registry.register(
        intercept(ORDER)
            .method("refundOrder")
            .name("demo-breaker")
            .around(
                this::decideBreaker,
                inv -> consecutiveFailures.set(0),
                inv -> consecutiveFailures.incrementAndGet())
            .build());
  }

  private void decideBreaker(MethodInvocation invocation) {
    if (consecutiveFailures.get() >= 2) {
      // Do not call proceed(): the body (the throw) never runs, and the caller sees the fallback.
      record("breaker-open:" + invocation.getArgument(0));
      invocation.setReturnValue("queued:" + invocation.getArgument(0));
      return;
    }
    invocation.proceed();
  }

  private static void maskOwner(FieldInvocation invocation, Object value) {
    record("field-read:" + invocation.getFieldName() + "=" + value);
    invocation.setReturnValue("***");
  }

  private static void guardOwner(FieldInvocation invocation, Object target, Object value) {
    record("field-write:" + invocation.getFieldName() + "=" + value);
    if (value == null || String.valueOf(value).trim().isEmpty()) {
      invocation.skipWrite();
    }
  }

  private static void recoverFromCancel(CatchInvocation invocation) {
    record("catch:" + invocation.getCaughtException().getClass().getSimpleName());
    invocation.setCatchReturnValue("cancelled:" + invocation.getMethodName());
  }

  private static void answerPreviewFromCache(MethodInvocation invocation) {
    // No proceed() call: the target method body never runs, and the return value below is what
    // the caller receives.
    record("around-skip:" + invocation.getArgument(0));
    invocation.setReturnValue("preview(cached):" + invocation.getArgument(0));
  }

  static List<String> events() {
    synchronized (EVENTS) {
      return new ArrayList<String>(EVENTS);
    }
  }

  static void reset() {
    EVENTS.clear();
  }

  private static void record(String event) {
    EVENTS.add(event);
  }

  /** Constructor hook: arguments and the constructed instance, but no return value. */
  static final class ConstructorWatcher implements Interceptor {
    @Override
    public void before(MethodInvocation invocation) {
      record("constructor:" + invocation.getArgument(0));
    }

    @Override
    public void after(MethodInvocation invocation) {
      record("constructor-after:" + invocation.getTarget());
    }
  }

  /** Static-init hook: one invocation per class per JVM, and it cannot be skipped. */
  static final class StaticInitWatcher implements Interceptor {
    @Override
    public void before(MethodInvocation invocation) {
      record("static-init:" + invocation.getTargetClass().getSimpleName());
    }
  }
}
