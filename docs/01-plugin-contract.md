# 01 — The plugin contract

This page is the contract a plugin is written against: the lifecycle the agent runs, the
`PluginContext` handed to `init`, the identity rules (`name()`, `depends()`, `requires()`), the
metadata file, service sharing between plugins, and the class-loader rules. Everything here is
enforced by the agent; breaking it fails at load time or silently at runtime.

Source of truth in code: `DemoPlugin`, `DemoServicePlugin`, `DemoClockConsumerPlugin`,
`META-INF/weaver-girl-plugin.properties`, `META-INF/weavergirl-capabilities`.

## The `WeaverPlugin` interface

```java
public interface WeaverPlugin {
  String API_VERSION = "1.0.0";

  String name();                                                  // required
  default void init(PluginContext context) {}                      // always called
  default boolean isEnabled(PluginContext context) { return true; } // called before register
  default void registerInterceptors(InterceptorRegistry registry) {} // only when enabled
  default String[] instrumentedLibrary() { return null; }         // optional class-presence gate
  default String[] instrumentedLibraries() { ... }                 // multi-library form
  default String[] depends() { return new String[0]; }             // ordering
  default String[] requires() { return new String[0]; }            // hard dependency
  default void destroy() {}                                        // shutdown / unload
}
```

Extend `AbstractPlugin` to get the fluent builder (`intercept(...)`, `interceptField(...)`,
`interceptCatch(...)`). Implement `WeaverPlugin` directly if you only need lifecycle hooks. `AbstractPlugin`
adds nothing to the lifecycle besides the builder and an `instrumentedLibrary(String)` helper.

## The lifecycle, in order

1. **Discovery** — `ServiceLoader` reads `META-INF/services/com.github.cc11001100.weavergirl.api.plugin.WeaverPlugin`.
2. **Dependency order** — plugins are sorted by `depends()` and `requires()`, across jars.
3. **Contract check** — `plugin.apiVersion` newer than the running agent's `API_VERSION` refuses the
   jar; `plugin.minimumAgentVersion` newer than the agent version refuses it too.
4. **`init(PluginContext)`** — **always** called, and called *before* the enable check.
5. **`isEnabled(PluginContext)`** — return `false` and the plugin is recorded *inactive*, not failed.
   Its interceptors are not registered. `destroy()` will not run for it.
6. **`instrumentedLibraries()`** — name a library presence gate; if none of the named classes is
   visible, the plugin is left inactive. The check looks for the class file without loading it.
7. **`registerInterceptors(InterceptorRegistry)`** — only when enabled. Optional; a capability-only
   plugin (one that only publishes a service or registers an extension) leaves it at the no-op default.
8. **Runtime** — the plugin's interceptors and extensions run; the plugin itself is passive.
9. **`destroy()`** — at agent shutdown or unload. Release what `init`/`registerInterceptors` allocated.

The two rules that follow from this order:

- **`init` must be cheap and side-effect free.** It runs even when the plugin is disabled. Do not start
  a thread or open a socket there unless you also stop it in `destroy()` **and** you accept that
  `destroy()` is skipped for an inactive plugin.
- **List the plugin in `META-INF/weavergirl-capabilities`.** That file is read before any class loads, so
  it is what `enabledPlugins`/`disabledPlugins` match. A plugin missing from it still loads, but a
  configuration that names its jar will not exclude it.

## `PluginContext` — the gateway

The context is the only engine object a plugin holds. Every method below is on `PluginContext`; the
default implementations forward to the process-wide static registries, and the **agent's** implementation
additionally remembers the registration and withdraws it when the plugin unloads. That difference is
the reason to register through the context rather than the `XxxSinks.register` helpers.

| Group | Members | Notes |
| --- | --- | --- |
| Config | `getConfig`, `getConfig(key, default)`, `getConfigLong`, `getConfigInt`, `getConfigBoolean`, `getConfigEnum`, `getAllConfig` | precedence in [02-configuration.md](02-configuration.md) |
| Identity | `getPluginName`, `getLogger` | logger namespaced `weavergirl.plugin.<name>` |
| Registry | `getRegistry` | same registry passed to `registerInterceptors`; usable at runtime |
| Class presence | `classPresent(ClassLoader, className)` | check *without* loading; the way to decide whether to hook an optional library |
| Services | `registerService(Class, Object)` | publish a service; withdrawn on unload |
| Traces | `registerSpanSink`, `registerSpanProcessor`, `registerTagEnricher`, `registerResourceAttributes` | see [06](06-observability.md) |
| Metrics | `registerMetricSource`, `registerMetricProcessor` | see [06](06-observability.md) |
| Health | `registerHealthCheck`, `registerHealthCheckExtension` | see [06](06-observability.md) |
| Events | `registerEventListener`, `registerEventTransformer`, `registerDataExporter` | see [06](06-observability.md) |
| Alerts | `registerAlertRule`, `registerAlertChannel` | see [06](06-observability.md) |
| Sampling | `registerSamplingStrategy` | see [06](06-observability.md) |
| Escape hatch | `getInstrumentation`, `registerTransformer` | raw `ClassFileTransformer`; see [03](03-interceptors.md#the-instrumentation-escape-hatch) |

The typed config readers (`getConfigLong`/`getConfigInt`/`getConfigBoolean`/`getConfigEnum`) log a
warning and return the default on a malformed value; they never throw.

## Identity: `name()`, `depends()`, `requires()`

`name()` is the key everything else uses: configuration is scoped by it, `depends()`/`requires()` refer
to it, `enabledPlugins`/`disabledPlugins` match a jar through the capabilities file, and the health
component name is derived from it. Keep it stable across versions.

- `depends()` orders initialisation and is **tolerant**: a dependency that was never loaded is logged
  and does not stop the dependent.
- `requires()` is **strict**: a missing requirement keeps the plugin unloaded (its `init` never runs),
  and unloading/removing a required plugin cascades to every plugin that requires it.
- Both can also be stated in `META-INF/weaver-girl-plugin.properties` (`plugin.depends`, `plugin.requires`);
  the effective requirement is the union of method and metadata.

Two services in one jar illustrate it: `DemoServicePlugin` publishes a `Clock`, and
`DemoClockConsumerPlugin` declares `depends() = {"demo-service"}` and looks the interface up with
`PluginServices.get(Clock.class)`. Neither side names the other's class.

## Services between plugins

```java
// provider, in init:
context.registerService(Clock.class, new SystemClock());

// consumer, anywhere:
for (Clock clock : PluginServices.get(Clock.class)) { clock.now(); }
```

The interface must be visible to both plugins. Each plugin jar has its own class loader, and the only
classes every plugin shares are `weaver-girl-api`. A type *not* in the API is visible to a consumer only
if the provider exports it:

```
META-INF/weaver-girl-plugin.properties
    plugin.exports=com.example.weaverplugin.service
```

and the consumer declares `depends() = {"demo-service"}`. A `com.example.X.Y class` entry exports that
one class instead of the package. A consumer that does not depend on the provider cannot see the
package at all.

A service registered through the context is withdrawn when the plugin unloads or is destroyed. A
service registered on `PluginServices` directly is not; that plugin must `unregister` it in `destroy()`.

## Class-loader rules

This is the part that breaks products that assume "everything on the classpath is visible".

- Each plugin jar is loaded by a **child-first `PluginClassLoader`** whose parent is the agent's isolated
  loader. The child-first packages are:
  `com.github.cc11001100.weavergirl.api`, `com.github.cc11001100.weavergirl.annotation`, the relocated
  SLF4J, and the JDK (`java`, `javax`, `sun`, `jdk`, `org.w3c.dom`, `org.xml.sax`, `org.ietf.jgss`,
  `org.omg`, `com.sun`).
- Everything else resolves from the plugin's own jar first, then from `lib/<plugin>/`, then `lib/`, then
  the parent chain. `weaver-girl-core` is reachable by **accident** through fall-through; it is not a
  contract. Do not use it.
- **Never bundle `weaver-girl-api`.** A copy in the plugin jar defeats the parent-first delegation that
  keeps the contract to one class set. `PluginVerifier` refuses a jar that bundles a `weavergirl.api` /
  `weavergirl.core` / ByteBuddy / ASM class.
- A third-party dependency the application does not carry goes beside the plugin, not on the app's class
  path: `lib/<plugin-name>/dep.jar` (private to that plugin) or `lib/dep.jar` (shared). See
  [05-packaging.md](05-packaging.md).

## Logging

Use `context.getLogger()`. It writes through the agent's logging, namespaced `weavergirl.plugin.<name>`,
so lines are filterable and a drop-in jar's logger does not bind to the application's own logging
configuration. A logger the plugin builds itself can end up silent in an isolated loader.

## Metadata file, in full

```properties
plugin.name=weaver-girl-plugin-demo           # jar identity (free-form; only for this jar)
plugin.version=1.0.0-SNAPSHOT
plugin.description=...
plugin.author=...
plugin.apiVersion=1.0.0                        # WeaverPlugin.API_VERSION compiled against
plugin.minimumAgentVersion=1.0.0               # minimum agent release
plugin.exports=com.example.weaverplugin.service
# plugin.depends=demo-service                  # same as depends()
# plugin.requires=                             # same as requires()
# plugin.sha256=<hex>                          # optional integrity check
# plugin.targetFrameworks=...                  # tooling only
```

Omitting `plugin.apiVersion` loads the jar unchecked, which is how the built-in capability jars ship. A
third-party product should set it.

## What a plugin may depend on

`weaver-girl-api` and the JDK. Nothing else at runtime. The one exception is a capability that ships
*with* the agent (`weaver-girl-runtime-*`), which may use core because it drives the engine; a
third-party product is not one of those.
