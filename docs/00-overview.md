# 00 — Overview: what this repository is and how to read it

## Purpose

This repository is the **reference template** for a third-party Weaver-Girl plugin. Weaver-Girl is a
Java bytecode-instrumentation base: it weaves advice into classes and dispatches to plugin interceptors,
and it exposes a set of extension points for traces, metrics, events, health, alerts, sampling, taint
and context propagation. A *plugin* is a jar dropped into the agent's `plugins/` directory; the agent
discovers it, runs its lifecycle, and withdraws everything it contributed when the plugin is unloaded.

Two audiences:

- **A person starting a product** (an APM agent, IAST scanner, audit trail, feature-flag gate) copies
  this repository and deletes what they do not need.
- **A coding agent** reads this repository to learn the exact contract, then writes a plugin elsewhere
  (or edits this one). Every claim here is backed by code in `src/main` and a test in `src/test`.

The manual is written for completeness over polish: if an API is public and a plugin may touch it, it
appears here with its exact signature (`docs/08-api-reference.md`) and, where the semantics matter, a
worked example.

## Reading order

1. **[01-plugin-contract.md](01-plugin-contract.md)** — the lifecycle every plugin has, the
   `PluginContext` it is handed, and the class-loader rules. Read this first.
2. **[03-interceptors.md](03-interceptors.md)** — the join points. This is where you learn what each
   hook can and cannot do; most "it doesn't fire" bugs are here.
3. **[02-configuration.md](02-configuration.md)** — how a configuration key reaches a plugin.
4. **[04-testing.md](04-testing.md)** — prove a hook in-process before ever launching the agent.
5. **[05-packaging.md](05-packaging.md)** — what goes in the jar, and how the agent picks it up.
6. **[06-observability.md](06-observability.md)**, **[07-taint-iast.md](07-taint-iast.md)** — the
   extension points beyond raw interception.
7. **[09-matching.md](09-matching.md)**, **[08-api-reference.md](08-api-reference.md)** — lookup.
8. **[13-package-map.md](13-package-map.md)** — the index of every API package.
9. **[14-catalog.md](14-catalog.md)** — what the agent and its runtime capabilities already provide,
   so a plugin does not re-build it.
10. **[10-troubleshooting.md](10-troubleshooting.md)**, **[11-for-agents.md](11-for-agents.md)**,
   **[12-recipes.md](12-recipes.md)** — when something is wrong, or when you want to copy a shape.

## The repository layout

```
pom.xml                          standalone Maven project; NOT a module of the weaver-girl reactor
src/main/java/com/example/weaverplugin/
  DemoPlugin.java                smallest complete plugin (lifecycle + one method hook)
  DemoJoinPointPlugin.java       field/catch/constructor/static-init/short-circuit examples
  DemoIntroductionPlugin.java    introduction (mixin)
  DemoServicePlugin.java         publishes a service
  DemoClockConsumerPlugin.java   consumes it, declares depends()
  DemoTaintPlugin.java           IAST taint
  DemoContextPlugin.java         thread-local context and cross-thread propagation
  DemoGovernancePlugin.java      health check, sampling strategy, class-present, trace headers
  DemoRawDefinitionPlugin.java   hand-built definitions, parsed pointcuts
  DemoAnnotatedAspect.java       the @WeaveClass declarative alternative
  observability/                 trace / metric / event extension points
  demo/                          application classes the plugins instrument
  service/                       the interface a plugin exports to another
src/main/resources/META-INF/
  services/com.github.cc11001100.weavergirl.api.plugin.WeaverPlugin   ServiceLoader registration
  weavergirl-capabilities        one name() per line; how disabledPlugins/enabledPlugins match
  weaver-girl-plugin.properties  contract version, minimum agent, exports
src/test/java/                   39 tests, one per example, through the real agent lifecycle
                                 (TaintPropagationTest installs the runtime taint hooks to cover
                                 the JDK string propagation the testkit does not load)
docs/                            this manual
tools/generate_api_reference.py  regenerates docs/08-api-reference.md
```

## The three META-INF files

| File | Read by | What it decides |
| --- | --- | --- |
| `services/...WeaverPlugin` | `ServiceLoader` | which plugin classes exist in the jar |
| `weavergirl-capabilities` | `PluginJarSelector`, before any class loads | whether the jar is loaded at all (`enabledPlugins` allowlist / `disabledPlugins` exclusion) |
| `weaver-girl-plugin.properties` | `PluginVerifier` + `PluginCompatibilityChecker` | contract version, minimum agent, SHA-256, `exports`, `requires`, `depends` |

A jar that carries none of them is treated as a drop-in and always loaded, but this template ships all
three so the semantics are the ones a product gets.

## What "complete" means here

- Every public type in `weaver-girl-api` is listed in `docs/08-api-reference.md`, generated from the
  jar so it cannot drift.
- Every join point the base supports has an example in `DemoJoinPointPlugin` or
  `DemoIntroductionPlugin`.
- Every observability extension point has an example in `observability/`.
- Every claim about a limit (field hooks see only accessors, constructors cannot be skipped, a
  wildcard pointcut matches `<init>`) is stated with the reason and, where possible, demonstrated by a
  test or by the end-to-end run.
