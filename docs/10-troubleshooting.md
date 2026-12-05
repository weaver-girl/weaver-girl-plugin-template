# 10 — Troubleshooting

Start with the symptom. Each entry names the cause and the fix. Most are answered by a rule in
[01](01-plugin-contract.md) or a limit in [03](03-interceptors.md).

## The plugin is not loaded

| Check | What it means |
| --- | --- |
| Log `No plugin JARs found in: <dir>` | wrong `plugins=` path, or the jar is not there |
| Log `Plugin jar ... failed verification and will not be loaded` | missing SPI file, or a SHA-256 mismatch |
| Log `Capability ... disabled — its jar is not loaded` | `disabledPlugins` names it, or `enabledPlugins` omits it |
| Log `Plugin X was built against plugin contract ...` | `plugin.apiVersion` is newer than the agent's |
| Log `requires agent version >= ...` | `plugin.minimumAgentVersion` is newer than the agent |
| Log `No matching method found ...` never appears, but nothing registers | the plugin's `name()` is not in `weavergirl-capabilities` and `disabledPlugins` matched something else |

Fix: keep `META-INF/services/...WeaverPlugin`, `META-INF/weavergirl-capabilities`, and the `plugin.*`
properties in sync; deploy the jar into the directory you passed as `plugins=`.

## The plugin loads but registers nothing

- `isEnabled(PluginContext)` returned false → the plugin is **inactive**, not failed. Check the config
  (for `DemoPlugin` that is `demo.enabled`; `getConfigBoolean("enabled", true)`).
- `instrumentedLibraries()` named a class not on the classpath → the plugin is left inactive. Check
  `context.classPresent(loader, "lib.Class")` in `init` and log what you see.
- The plugin's `init` threw → the loader logs the failure; the plugin is not activated.

## An interceptor does not fire on the class

- **Class not loaded before/after the transformer?** Under the agent, classes loaded after attach are
  woven; a class loaded *before* the agent (a JDK class, or something on the bootstrap) is not, unless
  the plugin uses the instrumentation escape hatch to retransform it.
- **Constructor / static init:** a plain `.method("...")` (or `.anyMethod()` for `${clinit}`) does not
  select them. Use `MethodMatcher.byConstructor(...)` / `MethodMatcher.byName("<clinit>")` and
  `AdviceMode.STATIC_INIT`; see [03](03-interceptors.md#constructor-join-point).
- **Field hooks:** only `getX`/`isX`/`setX`/`access$X` accessor methods are seen. A raw field read inside
  another method is invisible; use method interception on the declaring class, or the escape hatch.
- **Wildcard:** `.method("*")` is a literal name and matches nothing — omit it or use `anyMethod()`.
- **Class name mismatch:** `className` is exact FQN; `classPattern` is a Java regex — `com.example.*Service`
  is not a glob.
- **A class that is already loaded and being retransformed** — the engine retransforms classes loaded
  before a plugin is added on reload; under the testkit, call `harness.weave(...)`.

## The class fails to transform

`Error transforming class X: ...` in the log, often with a Byte Buddy message such as *"Cannot catch
exception during constructor call"* or *"Cannot represent static &lt;clinit&gt;()"*. This happens when a
`STANDARD` advice is woven onto a constructor or `<clinit>`:

- a **`STANDARD`** advice binds an exception-exit hook, which a constructor cannot carry;
- a **method wildcard** (`.*` → `[^.]*`) matches `<init>`;
- the fix is `anyMethod()` (maps to `isMethod()`), or a concrete method name, or the right advice mode
  (`STATIC_INIT` / constructor matcher).

This template's `DemoRawDefinitionPlugin` documents exactly this trap; the end-to-end run caught it.

## An exception is not caught / a skip does not take

- `skipMethod()` from `before`, `around(before, after)`, or `after` does **not** skip the body — only
  `around(cb)` without `proceed()` (or a three-callback `around`) does. See
  [03](03-interceptors.md#method-join-point).
- `suppressException()` only takes effect in `onException`; a `catch` hook uses `CatchInvocation`'s
  `setCatchReturnValue`/`setCaughtException`/`suppressCatch`, not `MethodInvocation`'s.
- On a constructor, neither skip nor `onException` is honoured.
- On a static initializer, skipping is impossible.

## `NullPointerException` reading a field literal / a class from the plugin

If the plugin imports an application class, the child-first loader may not resolve it, or it resolves a
different `Class` than the application uses. Declare targets by **name string**; do not link against
application classes. For an introduction delegate, declare the receiver parameter `Object` (the
engine matches it structurally) so a non-shared interface type does not fail to match.

## A hook does not fire in a unit test

- The testkit loads the plugin on the test class path, so it proves callbacks but not isolation or jar
  layout. A hook that fires under the harness but not under the agent points at packaging or class
  loading, not the matcher.
- `PluginTestHarness.install()` must run before `weave()`; a definition registered after the transformer
  is built is not applied.
- `weave(Class)` fails when nothing matched — read the exception; it lists the registered definitions.
- JDK string taint propagation is not visible in a plugin-only test (the runtime `taint=true` plugin is
  not loaded); see [07](07-taint-iast.md).

## Multi-threaded surprises

- An interceptor instance is shared across threads. Mutable fields leak state between requests. Use
  `ThreadContext`/`GlobalContext`/`Taint` or a thread-safe structure.
- Thread-local state (trace, tenant, taint) does not cross a thread boundary unless wrapped:
  `ContextPropagators.wrap(...)` or `ContextExecutorService.wrap(...)`; see
  [06](06-observability.md#context-propagation).
- A `SpanSink`/`DataExporter`/`MetricSource` runs on the caller's (or scrape) thread; do no IO inline.

## Class-path / packaging problems

- `NoClassDefFoundError` for a library the application does not have → put it in `lib/` or
  `lib/<plugin-name>/`; see [05](05-packaging.md#deploying-beside-the-agent).
- Duplicate-class warning → the plugin jar and `lib/` carry the same FQN; relocate or drop one.
- `ExceptionInInitializerError` from bundling `weaver-girl-api` → remove the copy; the agent supplies it.

## Getting a log

- The plugin writes through `context.getLogger()` → `weavergirl.plugin.<name>`.
- The agent's own debug output is `debug=true` as an agent argument.
- `jsonEvents=true`, `metricsPort=9400`, `healthPort=9401` expose the agent's own views; see the base's
  `docs/yaml-config-reference.md`.

## Tests fail with `VerifyError` after building the core locally

`java.lang.VerifyError` from `PluginTestHarness.retransform` (or a class that "fails to transform")
after you ran `./mvnw install` in your core checkout usually means the snapshot in `~/.m2` was built
from an **uncommitted working tree** that is mid-refactor. The plugin compiles against the API it
expects, but the weave engine in the snapshot emits bytecode the JVM rejects.

Fix: build from a clean tree instead of a dirty one, and point this project at an isolated repository
so the dirty snapshot is not picked up:

```bash
git archive HEAD | tar -x -C /tmp/wg-head/src
cd /tmp/wg-head/src && ./mvnw install -DskipTests -Dmaven.repo.local=/tmp/wg-head/m2
MAVEN_ARGS="-Dmaven.repo.local=/tmp/wg-head/m2" ./tools/verify.sh
```

Confirm the diagnosis by comparing the two repositories' jar timestamps against
`git status` in the core checkout.

## Still stuck

- Run the end-to-end flow in [04-testing.md](04-testing.md#end-to-end-run-under-the-agent) and compare
  the log lines it lists.
- Grep [08-api-reference.md](08-api-reference.md) for the exact signature — a surprising compile error
  is often an erased generic or a method on a different interface (`FieldInterceptor` vs `Interceptor`).
