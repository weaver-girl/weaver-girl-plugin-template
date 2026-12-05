package com.example.weaverplugin;

import com.github.cc11001100.weavergirl.annotation.After;
import com.github.cc11001100.weavergirl.annotation.Before;
import com.github.cc11001100.weavergirl.annotation.OnCatch;
import com.github.cc11001100.weavergirl.annotation.OnFieldGet;
import com.github.cc11001100.weavergirl.annotation.OnStaticInit;
import com.github.cc11001100.weavergirl.annotation.WeaveClass;
import com.github.cc11001100.weavergirl.api.interceptor.CatchInvocation;
import com.github.cc11001100.weavergirl.api.interceptor.FieldInvocation;
import com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation;

/**
 * The declarative alternative to registering definitions by hand: an aspect class annotated with
 * {@link WeaveClass}, whose methods carry the lifecycle annotations ({@code @Before}, {@code @After},
 * {@code @OnException}, {@code @OnFieldGet}, {@code @OnCatch}, {@code @OnStaticInit}, ...).
 *
 * <p>This class is <b>not</b> a {@link com.github.cc11001100.weavergirl.api.plugin.WeaverPlugin} and is
 * not in the ServiceLoader file. The runtime {@code annotation-scan} capability finds it when the
 * agent is started with the packages to scan:
 *
 * <pre>
 * java -javaagent:weaver-girl-agent.jar=plugins=/opt/wg/plugins,annotationPackages=com.example.weaverplugin
 * </pre>
 *
 * and turns each annotated method into an {@code InterceptorDefinition}.
 *
 * <p>It is here to be read and to compile, so the annotation module is covered by the build; a product
 * that registers definitions programmatically does not need it. The full annotation vocabulary and the
 * matching annotations ({@code @WeaveClass}, {@code @OnMethodPattern}, {@code @WhenAnnotated},
 * {@code @Pointcut}, {@code @Order}, {@code @DeclarePrecedence}) are listed in
 * {@code docs/09-matching.md}.
 *
 * <p>Annotation parameters are reflective: {@code @WeaveClass(target = "...")} takes the class name
 * as a string, exactly like the programmatic matchers, so an aspect never links against the
 * application it watches.
 */
@WeaveClass(target = "com.example.weaverplugin.demo.OrderService")
public class DemoAnnotatedAspect {

  /**
   * A before callback on {@code placeOrder}. The annotations carry the method name; the class
   * annotation carries the target class, so no separate {@code OnMethodPattern} is needed here.
   */
  @Before("placeOrder")
  public void beforePlaceOrder(MethodInvocation invocation) {
    // The scanned definition routes @Before methods here; invocation is the same object the
    // programmatic builder would hand to a before callback.
    System.out.println("[annotated] placeOrder(" + invocation.getArgument(0) + ")");
  }

  /** An after callback; runs only on a normal return. */
  @After("placeOrder")
  public void afterPlaceOrder(MethodInvocation invocation) {
    System.out.println("[annotated] placeOrder returned " + invocation.getReturnValue());
  }

  /** A field read hook: the annotated target is {@code OrderService}, the field is {@code owner}. */
  @OnFieldGet("owner")
  public void maskOwner(FieldInvocation invocation) {
    invocation.setReturnValue("***");
  }

  /**
   * A catch hook: answers {@code cancelOrder}'s exception through {@link CatchInvocation}.
   *
   * <p>{@code @OnCatch} names the exception type and fires when a method on the target class exits
   * with it; it is not a per-catch-block hook (the JVM has none). See {@code docs/03-interceptors.md}.
   */
  @OnCatch("java.lang.IllegalStateException")
  public void recover(CatchInvocation invocation) {
    invocation.setCatchReturnValue("cancelled:" + invocation.getMethodName());
  }

  /** A static-initializer hook on the class it is declared for; fires once per JVM. */
  @OnStaticInit
  public void onClassLoaded(MethodInvocation invocation) {
    System.out.println("[annotated] " + invocation.getTargetClass().getSimpleName() + " initialised");
  }
}
