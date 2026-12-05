package com.example.weaverplugin.demo;

/**
 * The interface an introduction makes {@link OrderService} implement.
 *
 * <p>It lives in the application's package on purpose: a plugin runs in its own class loader, so an
 * interface defined inside the plugin would be a different {@code Class} from the one the
 * application compiles against, and {@code instanceof} would answer false. The plugin contributes
 * the implementation, not the interface.
 *
 * <p>{@code OrderService} does not declare this interface; the agent adds it at weave time. See
 * {@link com.example.weaverplugin.DemoIntroductionPlugin}.
 */
public interface Printable {

  String render();
}
