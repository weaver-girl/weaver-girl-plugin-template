# AGENTS.md — instructions for a coding agent working in this repository

This repository is a **reference template for a Weaver-Girl plugin**. It is read by agents as much as
by people, so the rules below are the short version of the full manual in `docs/`.

## What this repository is

- `src/main` builds ONE plugin jar that contains many example plugins (one per integration point).
- `src/main/resources/META-INF` holds the three files that make a jar a plugin. Changing any of them
  changes what the agent loads.
- `src/test` proves each example through the real agent lifecycle (`weaver-girl-testkit`).
- `docs/` is the manual; `docs/08-api-reference.md` is generated, never hand-edited.
- `website/` is the plugin-development sub-site (TypeScript + React + Ant Design). It quotes
  `docs/`; it is not a second source of truth and adds nothing to the plugin jar.
- `demo/` classes are the *application* being instrumented. Plugins must reference them by **name
  string**, never by an import, so the plugin never links against application classes.

## Hard invariants (breaking one breaks the plugin at load time)

1. Depend on **`weaver-girl-api`** (and optionally `weaver-girl-annotation`) with
   `<scope>provided</scope>`. `weaver-girl-core`/`byte-buddy-agent` may appear only at **test scope**
   (`TaintPropagationTest`), never main. Never shade/bundle `weaver-girl-api`, Byte Buddy, ASM, or
   `com.github.cc11001100.weavergirl.core` classes into the jar. `PluginVerifier` and the class loader
   refuse a bundled copy, and `PluginJarContractTest` fails on a main-scope core reference.
2. Keep `plugin.apiVersion` in `META-INF/weaver-girl-plugin.properties` equal to
   `WeaverPlugin.API_VERSION` (`1.0.0` today). A jar declaring a newer contract is refused.
3. Every plugin class listed in `META-INF/services/com.github.cc11001100.weavergirl.api.plugin.WeaverPlugin`
   should also be listed (by `name()`) in `META-INF/weavergirl-capabilities`, or the jar's `disabledPlugins`
   semantics stop matching it. Both files must stay in sync when a plugin is added or removed.
4. `init()` runs even when `isEnabled()` returns false. Do **not** start threads, open sockets, or
   register anything that must outlive a disabled plugin inside `init` unless you also stop it in
   `destroy()` and tolerate `destroy()` not running for an inactive plugin.
5. Register observability extensions through the `PluginContext`, not the static `XxxSinks.register`
   helpers, so the engine withdraws them on unload/hot-replace.
6. Thread-safety: one interceptor instance serves many application threads. No mutable instance fields
   without `ThreadContext`, `GlobalContext`, or a thread-safe structure. Callbacks must not throw.
7. Instrumentation targets are **class-name strings** unless the class is on the plugin's compile
   classpath. `intercept("com.example.Foo")`, never `intercept(Foo.class.getName())` for application
   classes that are not a compile dependency.
8. Field hooks only see `getX`/`isX`/`setX`/`access$X` accessor methods; a raw `getfield`/`putfield`
   inside another method is invisible. Do not claim otherwise in code or docs.
9. A wildcard method pointcut like `.*` also matches the constructor `<init>`, and a `STANDARD` advice
   cannot be woven into a constructor (Byte Buddy refuses the exception-exit binding). Use
   `anyMethod()` (maps to `isMethod()`) or a concrete method name when the intent is "all methods".
10. `PluginTestHarness.install()` must run before `weave()`; `weave()` fails if no definition matched.
    Registering a definition after the transformer was built will not take effect.

## Which example to copy

| Need | Copy from |
| --- | --- |
| Smallest plugin | `DemoPlugin` |
| Field, catch, constructor, static-init, skip-body | `DemoJoinPointPlugin` |
| Add an interface to a class (mixin) | `DemoIntroductionPlugin` + `demo/Printable` |
| Publish/consume a service between plugins | `DemoServicePlugin`, `DemoClockConsumerPlugin` |
| Traces, metrics, health, alerts, events | `observability/` |
| IAST / taint | `DemoTaintPlugin` |
| Thread-local context / cross-thread state | `DemoContextPlugin` |
| Health check / sampling / class-present | `DemoGovernancePlugin` |
| Hand-built definitions, parsed pointcuts | `DemoRawDefinitionPlugin` |

## Repo metadata

`.github/repository-metadata.json` is the canonical GitHub description, homepage and topic list. It is
not read by GitHub automatically; apply it with the commands in `docs/15-repository-metadata.md` after
renaming the template. Keep the topic list valid GitHub topics (no lowercase-only custom labels unless
the org allows them).

## Where the truth lives

- Lifecycle and context: `docs/01-plugin-contract.md`
- Config precedence: `docs/02-configuration.md`
- Join-point limits: `docs/03-interceptors.md` (read this before promising a behaviour)
- Testing: `docs/04-testing.md`
- Jar layout and class loading: `docs/05-packaging.md`
- Extension point semantics and threading: `docs/06-observability.md`
- Taint: `docs/07-taint-iast.md`
- Every signature (API and annotation contract): `docs/08-api-reference.md` (generated; regenerate with
  `python3 tools/generate_api_reference.py`)
- Matching and annotations: `docs/09-matching.md`
- Every API package in one table: `docs/13-package-map.md`
- What the agent already ships (endpoints, metric names, event types, config keys): `docs/14-catalog.md`

## Verification before you finish

```bash
mvn -B verify                       # unit + in-process instrumentation tests
python3 tools/generate_api_reference.py && git diff --exit-code docs/08-api-reference.md
```

The second command fails if the generated reference is stale after an API version bump. An end-to-end
run under the real agent is described in `docs/04-testing.md`; keep at least one per release.

If you changed `website/`, also run:

```bash
cd website && npm ci && npm run lint && npm run build
```

The site is deployed to GitHub Pages by `.github/workflows/pages-plugin-site.yml` (as a project site
under `/weaver-girl-plugin-template/`). Keep its copy aligned with `docs/`; the sub-site is a
presentation of the manual, not a place to invent contract claims.

## Do not

- Do not introduce Byte Buddy, `AgentBuilder`, or your own `ClassFileTransformer` engine. Use
  `InterceptorRegistry`; if bytecode is genuinely unreachable, use `PluginContext.registerTransformer`
  (the documented escape hatch) and say so in a comment.
- Do not make the plugin depend on the application compiling against it, and do not have the
  application reference the plugin.
- Do not edit `docs/08-api-reference.md` by hand.
- Do not restate a contract rule on `website/` that the `docs/` page does not say; link to it.
- Do not add a sibling-directory worktree; branch in place.
