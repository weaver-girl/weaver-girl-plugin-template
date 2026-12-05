# Weaver-Girl Plugin Template

[简体中文](README.zh-CN.md) · **English**

[![Build](https://github.com/weaver-girl/weaver-girl-plugin-template/actions/workflows/build.yml/badge.svg)](https://github.com/weaver-girl/weaver-girl-plugin-template/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A **complete, executable reference** for writing a third-party [Weaver-Girl](https://github.com/weaver-girl/weaver-girl)
plugin — the modular Java bytecode-instrumentation / APM / IAST base. It is written to be read by a
coding agent as much as by a person: every supported integration point has working code, a test that
proves it, and a document that states the exact contract and the engine's limits.

The template is not a toy. It compiles, its **39 tests pass on JDK 8, 17 and 21**, and the example
plugins load under the real agent (verified end-to-end with a `plugins/` directory run). Copy it, rename
it, delete the examples you do not need.

## Thirty-second orientation

```
src/main/java/com/example/weaverplugin/
  DemoPlugin.java                  smallest complete plugin: lifecycle + one method hook
  DemoJoinPointPlugin.java         field, catch, constructor, static-init, short-circuit, circuit breaker
  DemoIntroductionPlugin.java      introduction (mixin): adds an interface to a class
  DemoServicePlugin.java           publishes a service other plugins can consume
  DemoClockConsumerPlugin.java     consumes that service, declares depends()
  DemoTaintPlugin.java             IAST: tag, sink, sanitiser, findings as events
  DemoContextPlugin.java           ThreadContext / GlobalContext and cross-thread wrapping
  DemoGovernancePlugin.java        health check, sampling, class-present probe, trace headers
  DemoRawDefinitionPlugin.java     hand-built definitions, parsed pointcuts
  DemoAnnotatedAspect.java         the @WeaveClass declarative alternative (annotation-scan)
  observability/
    DemoTracePlugin.java           SpanProcessor, SpanSink, TagEnricher, ResourceAttributes, health
    DemoMetricsPlugin.java         MetricRegistry, MetricSource, MetricProcessor, health
    DemoEventPlugin.java           event listener, transformer, exporter, alert rule + channel
    HealthEndpoint.java            an HTTP facade built with EndpointBinding
  demo/                            the application classes the plugins instrument
  service/Clock.java               the interface one plugin exports to another
src/main/resources/META-INF/       the three files that make the jar a plugin
src/test/java/                     39 tests, in-process and end-to-end (TaintPropagationTest
                                   installs the runtime taint hooks too)
docs/                              the reference manual — start at docs/00-overview.md
tools/generate_api_reference.py    regenerates docs/08-api-reference.md from weaver-girl-api
website/                           the plugin-development sub-site (TypeScript + React + Ant Design)
```

The same manual, presented for a reader, is at
**<https://weaver-girl.github.io/weaver-girl-plugin-template/>** — the template's own sub-site,
linked to the [main Weaver-Girl site](https://weaver-girl.github.io/).

## Build and run

```bash
mvn verify          # compile + 39 tests; the testkit attaches a real agent inside the test JVM
```

Under the real agent:

```bash
mvn package
mkdir -p /tmp/weaver-plugins
cp target/weaver-girl-plugin-demo-1.0.0-SNAPSHOT.jar /tmp/weaver-plugins/

java -javaagent:weaver-girl-agent-<version>.jar=plugins=/tmp/weaver-plugins \
     -cp target/classes com.example.weaverplugin.demo.DemoApplication
```

The full expected output and the explanation of each line is in
[docs/04-testing.md](docs/04-testing.md#end-to-end-run-under-the-agent).

Until `1.0.0` is on Maven Central, build the core first:

```bash
git clone https://github.com/weaver-girl/weaver-girl.git
cd weaver-girl && ./mvnw -DskipTests install
```

Then `mvn verify` resolves `1.0.0-SNAPSHOT` from `~/.m2`. CI does the same automatically
(`.github/workflows/build.yml` builds the contract modules from the core's `main` before this project).

## Documents

| Document | Read it when you need to know |
| --- | --- |
| [00-overview.md](docs/00-overview.md) | the map of this repo and the order to read it in |
| [01-plugin-contract.md](docs/01-plugin-contract.md) | the lifecycle, `PluginContext`, configuration precedence, metadata, service sharing, class-loader rules |
| [02-configuration.md](docs/02-configuration.md) | how a key reaches a plugin, YAML/system-property/agent-argument forms, dynamic config, performance switches |
| [03-interceptors.md](docs/03-interceptors.md) | every join point and exactly what each can and cannot do, with the engine's limits |
| [04-testing.md](docs/04-testing.md) | the testkit API, the in-process acceptance test, and the end-to-end run |
| [05-packaging.md](docs/05-packaging.md) | what goes inside the jar, the `lib/` layout, hot reload, verification, Maven conflicts |
| [06-observability.md](docs/06-observability.md) | every observability extension point: traces, metrics, health, alerts, events, sampling, context propagation |
| [07-taint-iast.md](docs/07-taint-iast.md) | the taint API for an IAST product and what the runtime `taint=true` plugin supplies |
| [08-api-reference.md](docs/08-api-reference.md) | **generated** — every public type and member in `weaver-girl-api` and `weaver-girl-annotation`, to grep |
| [09-matching.md](docs/09-matching.md) | class/method/field matchers, pointcut expressions, the annotation API |
| [10-troubleshooting.md](docs/10-troubleshooting.md) | a hook that does not fire, a jar that does not load, a class that fails to transform |
| [11-for-agents.md](docs/11-for-agents.md) | invariants, do/don't, and a checklist for an agent editing this repo |
| [12-recipes.md](docs/12-recipes.md) | copy-paste recipes: audit trail, redaction, circuit breaker, per-tenant sampling, an HTTP endpoint |
| [13-package-map.md](docs/13-package-map.md) | every API package, what it is for, and where it is shown |
| [14-catalog.md](docs/14-catalog.md) | runtime capabilities, reserved metric names, event types, and the config keys the engine reads |
| [15-repository-metadata.md](docs/15-repository-metadata.md) | GitHub description, topics and template status, and how to apply them |

`AGENTS.md` at the repository root is the one-screen version for an agent that lands here cold.

## Contract rules in one screen

- Compile against **`weaver-girl-api` only**, with `<scope>provided</scope>`. Never bundle it: the
  agent supplies the one shared copy, and a second copy defeats the parent-first delegation.
- **Do not depend on `weaver-girl-core` in main scope.** A test may, to mirror what the agent does; a
  shipped plugin may not. `PluginJarContractTest` fails the build if a main-scope source references it.
- Declare `plugin.apiVersion` as the `WeaverPlugin.API_VERSION` you compiled against. The loader
  refuses a jar built against a newer contract instead of failing halfway through `init`.
- Read configuration in `init`; **start threads and open sockets only once the plugin is activated**
  (`init` runs even when the plugin is disabled).
- Declare targets **by class name**, not by a compile-time reference, unless the library is on your
  compile classpath. That is what lets a plugin instrument code it does not bundle.
- Register every extension through the `PluginContext` you were given, not the static registries. Only
  the context remembers your registration and withdraws it when the plugin is unloaded.

## License

[MIT](LICENSE)
