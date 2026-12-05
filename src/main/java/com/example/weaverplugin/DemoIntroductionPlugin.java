package com.example.weaverplugin;

import com.example.weaverplugin.demo.Printable;
import com.github.cc11001100.weavergirl.api.introduction.IntroductionDefinition;
import com.github.cc11001100.weavergirl.api.introduction.IntroductionRegistrar;
import com.github.cc11001100.weavergirl.api.introduction.IntroductionRegistrarHolder;
import com.github.cc11001100.weavergirl.api.matcher.ClassMatcher;
import com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin;
import com.github.cc11001100.weavergirl.api.plugin.PluginContext;

/**
 * An <em>introduction</em> (mixin): makes {@code OrderService} implement {@link Printable}, a
 * interface it never declared.
 *
 * <p>No interceptor can do this — an interface list is class shape, not method body. The plugin
 * registers a definition through the agent's {@link IntroductionRegistrar}, and the delegate below
 * answers the added method. The delegate's first parameter is the object the call was made on,
 * which is how it reads the real {@code OrderService}.
 *
 * <p>Registration happens in {@link #init} rather than {@link #registerInterceptors}: an
 * introduction is not an interceptor and never enters the interceptor registry.
 *
 * <p>This is the most engine-dependent join point in the template (bytecode shape changes are
 * pinned by the JVM), so the agent's own docs mark introductions as the escape hatch of last resort.
 * A plain method hook is preferable where it can express the need.
 */
public final class DemoIntroductionPlugin extends AbstractPlugin {

  public static final String NAME = "demo-introduction";

  static final String TARGET = "com.example.weaverplugin.demo.OrderService";

  private IntroductionRegistrar registrar;

  @Override
  public String name() {
    return NAME;
  }

  @Override
  public void init(PluginContext context) {
    registrar = IntroductionRegistrarHolder.get();
    if (registrar == null) {
      // Running outside the engine (a unit test that constructs the plugin directly): there is
      // nothing to install into. Be loud but do not fail — the plugin is simply inactive here.
      context.getLogger().warn("no introduction registrar published; demo-introduction inactive");
      return;
    }
    registrar.register(
        new IntroductionDefinition(
            "demo-printable", ClassMatcher.byName(TARGET), Printable.class, new PrintableDelegate()));
    context.getLogger().info("demo introduction registered for " + TARGET);
  }

  @Override
  public void destroy() {
    // The agent withdraws introductions with the plugin; an explicit unregister is only needed
    // when the registration was made on a static registry instead of through the context.
    registrar = null;
  }

  /** Answers {@link Printable#render()} on any object the introduction reached. */
  public static final class PrintableDelegate {

    /**
     * Called for {@code render()} on the woven object. The target is passed first so the delegate
     * can read the real instance instead of answering with constants.
     *
     * <p>The receiver parameter is declared {@code Object}, not {@link Printable}: this template
     * ships the application's classes inside the plugin jar, so the plugin's class loader defines
     * its own {@code Printable} and a delegate parameter typed as that copy would not match the
     * application's interface at runtime. The engine matches the extra first parameter structurally
     * (any type the interface is assignable from), so {@code Object} is the loader-safe choice.
     * A product that keeps the interface in a plugin-independent jar can type it exactly.
     */
    public String render(Object self) {
      return "printable(" + self.getClass().getSimpleName() + ")";
    }
  }
}
