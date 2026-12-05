package com.example.weaverplugin;

import com.github.cc11001100.weavergirl.api.interceptor.FieldInvocation;
import com.github.cc11001100.weavergirl.api.interceptor.FieldInterceptor;
import com.github.cc11001100.weavergirl.api.interceptor.Interceptor;
import com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition;
import com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation;
import com.github.cc11001100.weavergirl.api.matcher.ClassMatcher;
import com.github.cc11001100.weavergirl.api.matcher.FieldMatcher;
import com.github.cc11001100.weavergirl.api.matcher.MethodMatcher;
import com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin;
import com.github.cc11001100.weavergirl.api.pointcut.FieldPointcut;
import com.github.cc11001100.weavergirl.api.pointcut.Pointcut;
import com.github.cc11001100.weavergirl.api.pointcut.PointcutParser;
import com.github.cc11001100.weavergirl.api.registry.InterceptorRegistry;

/**
 * Raw, hand-built definitions — for a reader who needs a shape the fluent builder does not expose,
 * or who builds definitions dynamically (from configuration, from an annotation scan, or from a
 * helper class).
 *
 * <p>Three shapes:
 *
 * <ul>
 *   <li>A {@link FieldInterceptor} built by hand — the builder does this for you, but seeing both
 *       halves ({@code AdviceMode.FIELD} and {@code fieldPointcuts()}) explains why a mismatched
 *       pair never fires.
 *   <li>A {@link PointcutParser} expression parsed at runtime, for configuration-driven hooks.
 *   <li>Annotation-based class and method matchers, for libraries whose entry points carry an
 *       annotation rather than a stable name.
 * </ul>
 *
 * <p>Prefer the builder for the common cases; these are here so nothing the builder does is
 * invisible to a reader.
 */
public final class DemoRawDefinitionPlugin extends AbstractPlugin {

  public static final String NAME = "demo-raw";

  static final String ORDER = "com.example.weaverplugin.demo.OrderService";

  @Override
  public String name() {
    return NAME;
  }

  @Override
  public void registerInterceptors(InterceptorRegistry registry) {
    // 1. A field interceptor built by hand: the definition must carry AdviceMode.FIELD, and its
    //    interceptor must implement FieldInterceptor and advertise the same pointcut, or nothing
    //    fires. The definition's method matcher only decides which classes get woven.
    final FieldPointcut[] pointcuts = {
      FieldPointcut.inClass(ClassMatcher.byName(ORDER), FieldMatcher.byName("owner"))
    };
    registry.register(
        new InterceptorDefinition(
            "raw-field-read",
            new Pointcut(ClassMatcher.byName(ORDER), MethodMatcher.any()),
            new RawFieldInterceptor(pointcuts),
            0,
            InterceptorDefinition.AdviceMode.FIELD));

    // 2. A pointcut parsed from an AspectJ-style expression; parse returns a PointcutExpression,
    //    which is turned into a Pointcut with toPointcut().
    //
    //    Name the methods explicitly. A wildcard such as `.*` compiles to the regex `[^.]*`, which
    //    also matches the constructor name `<init>`; a STANDARD advice carries an exception-exit
    //    binding, and Byte Buddy refuses to put that on a constructor, so the whole class would
    //    fail to transform. Prefer `anyMethod()` on the builder, which maps to isMethod(), over a
    //    parseable wildcard, when every method is the intent.
    Pointcut parsed =
        PointcutParser.getInstance()
            .parse("execution(* com.example.weaverplugin.demo.OrderService.placeOrder(..))")
            .toPointcut();
    registry.register(
        new InterceptorDefinition("raw-parsed-pointcut", parsed, new PrintNameInterceptor(), 10));
  }

  /**
   * A field interceptor. A definition always expects an {@link Interceptor}; the field advice then
   * casts it to {@link FieldInterceptor}. So the object implements both — {@link FieldInterceptor}
   * is a separate interface, and a class implementing only {@code Interceptor} is never consulted
   * for field access.
   */
  static final class RawFieldInterceptor implements Interceptor, FieldInterceptor {
    private final FieldPointcut[] pointcuts;

    RawFieldInterceptor(FieldPointcut[] pointcuts) {
      this.pointcuts = pointcuts;
    }

    @Override
    public FieldPointcut[] fieldPointcuts() {
      return pointcuts;
    }

    @Override
    public void onFieldGet(FieldInvocation invocation, Object originalValue) {
      System.out.println("[demo-raw] read " + invocation.getFieldName() + " = " + originalValue);
    }

    @Override
    public int getPriority() {
      return 0;
    }
  }

  /** A method interceptor built by hand, logging the selected method name. */
  static final class PrintNameInterceptor implements Interceptor {
    @Override
    public void before(MethodInvocation invocation) {
      System.out.println("[demo-raw] method " + invocation.getMethodName());
    }
  }
}
