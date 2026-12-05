# 13 — Package map: every API package, what it is for, and where it is shown

`weaver-girl-api` is one contract made of 24 packages. The guides cover the packages a plugin usually
touches; this page is the index of *all* of them, so nothing in the contract is left unexplained. The
exact signatures are in [08-api-reference.md](08-api-reference.md).

| Package | What it is for | Shown in |
| --- | --- | --- |
| `api` | `ValidationUtils` (argument validation the engine uses) | — (internal helper) |
| `api.plugin` | lifecycle, `PluginContext`, metadata, services, health, manager, instrumentation handle | [01](01-plugin-contract.md), `DemoPlugin`, `DemoServicePlugin` |
| `api.registry` | the `InterceptorRegistry` interface a plugin registers into | [03](03-interceptors.md) |
| `api.interceptor` | `InterceptorDefinition`, `Interceptor`, `FieldInterceptor`, `CatchInterceptor`, the invocations, `TimingInterceptor` | [03](03-interceptors.md), `DemoPlugin`, `DemoJoinPointPlugin` |
| `api.matcher` | `ClassMatcher`, `MethodMatcher`, `FieldMatcher` | [09](09-matching.md) |
| `api.pointcut` | `Pointcut`, `PointcutExpression`, `PointcutParser`, `FieldPointcut`, `CatchPointcut` | [09](09-matching.md), `DemoRawDefinitionPlugin` |
| `api.introduction` | `IntroductionDefinition`, `IntroductionRegistrar`, `IntroductionRegistrarHolder`, registry | [03](03-interceptors.md#introductions-mixins), `DemoIntroductionPlugin` |
| `api.event` | `InterceptorEvent`, the publisher, listeners, transformers, `LifecycleEvents` | [06](06-observability.md#events), `DemoEventPlugin` |
| `api.exporter` | `DataExporter`, `ExporterRegistry` (static registry + activate) | [06](06-observability.md#events) |
| `api.metrics` | `MetricRegistry`, `MetricSnapshot`, `TimeWindowAggregator`, `MetricLabels`, `CoarseClock` | [06](06-observability.md#metrics), `DemoMetricsPlugin` |
| `api.observability` | spans, sinks, processors, enrichers, metric sources/processors, health, resource attributes, extension stats | [06](06-observability.md), `observability/` |
| `api.tracing` | `Tracer`, `SpanContext`, `SpanRecord`, span processors, completion listeners, executors | [06](06-observability.md#traces) |
| `api.context` | `ThreadContext`, `GlobalContext`, snapshots/scopes, propagators and executor wrappers | [06](06-observability.md#context-propagation), `DemoContextPlugin` |
| `api.tenant` | `TenantContext`, `TenantConfig`, `TenantConfigRegistry` (per-tenant rate/sampling) | [12](12-recipes.md#4-per-tenant-sampling) |
| `api.taint` | `Taint`, `TaintPropagation`, findings, source capture, sinks, sanitiser, the bootstrap bridge | [07](07-taint-iast.md), `DemoTaintPlugin` |
| `api.sampling` | `SamplingStrategy`, its registry, fixed/probabilistic built-ins | [06](06-observability.md#sampling) |
| `api.alert` | `AlertEngine`, `AlertRule`, `AlertChannel`, `AlertEvent` | [06](06-observability.md#alerts), `DemoEventPlugin` |
| `api.health` | health results/reports live in `api.observability`; `api.plugin.PluginHealthRegistry` is the plugin-level channel | [06](06-observability.md#health) |
| `api.config` | `DynamicConfigManager`, `ConfigSnapshot`, change events, `PerformanceSwitches` | [02](02-configuration.md#dynamic-configuration-and-performance-switches) |
| `api.status` | `AgentStatusView`, `InterceptorMetricsView` — read-only engine counters | [06](06-observability.md#agent-status-views) |
| `api.circuit` | `CircuitBreakerRegistry`, `CircuitBreakerView` — per-hook breaker state | [06](06-observability.md#agent-status-views) |
| `api.security` | `SecurityPolicy`, `SecurityAuditLog`, `AuditRecord` | [12](12-recipes.md#12-feature-gate--read-only-mode) |
| `api.topology` | `ServiceNode`, `ServiceEdge`, `TopologyGraph` — service call graph | [12](12-recipes.md) (the `recordCall` primitive) |
| `api.annotation` | `AnnotationHandler`, `AnnotationHandlerRegistry` — handle scanned annotations | [09](09-matching.md#the-annotation-api-weaver-girl-annotation) |
| `api.http` | `EndpointBinding` — bind/limit/auth an `HttpServer` endpoint a capability exposes | described below |
| `api.util` | `ReflectionSupport` — resolve/invoke without reflection boilerplate | — |

## The packages without a dedicated guide

- **`api.config` / `api.status` / `api.circuit`** are described in
  [02](02-configuration.md#dynamic-configuration-and-performance-switches) and
  [06](06-observability.md#agent-status-views). They are read-only or operator-facing; a plugin rarely
  writes to them.
- **`api.security`**: `SecurityAuditLog.recordInterception(className, methodName, allowed)` is the
  audit trail a policy hook writes; `SecurityPolicy` can allow/deny by class and method pattern. A
  plugin that enforces a policy sets it with `SecurityAuditLog.setPolicy(...)` and records every
  decision. It is not wired into the engine's dispatch automatically — the interceptors enforce it.
- **`api.topology`**: `TopologyGraph.recordCall(source, target, protocol, durationMs, error)` records a
  service-to-service edge. Call it from an interceptor that sees an outbound call.
- **`api.annotation`**: the runtime `annotation-scan` plugin loads `@WeaveClass` classes and calls the
  registered `AnnotationHandler`s; a product that ships its own annotation vocabulary registers a
  handler instead of scanning itself.
- **`api.http.EndpointBinding`**: for a capability that exposes an HTTP endpoint (a management page, a
  diagnostics view), `EndpointBinding.create(address, port, threads)` builds a bounded
  `com.sun.net.httpserver.HttpServer`, `authenticate(handler, token)` wraps a handler with bearer
  auth, and `address(...)`/`maxThreads(...)` parse the agent's endpoint configuration. Defaults are
  loopback-only and bounded, which is the safe posture for an unauthenticated endpoint.
- **`api.util.ReflectionSupport`**: `method(owner, name, paramTypes)` and `invokeQuietly(method, target,
  args)` — for the reflective lookups a plugin does when it instruments a library it does not bundle.
- **`api.ValidationUtils`**: the engine's own argument checks (`requireNonNull`, `requireNonEmpty`,
  `requireNonBlank`, `requirePositive`, `requireNonNegative`, `requireInRange`). A plugin may use it for
  consistency, but it is not required.

## The optional annotation module

`weaver-girl-annotation` (annotations such as `@WeaveClass`, `@Before`, `@Around`, `@OnFieldGet`) and
`weaver-girl-annotation-runtime` (the scanner/loader) are a separate artifact, not part of
`weaver-girl-api`. A product that registers definitions programmatically does not need them; the
`annotation-scan` runtime plugin turns them on. See
[09](09-matching.md#the-annotation-api-weaver-girl-annotation).

## The testkit, for completeness

`weaver-girl-testkit` is test scope only. Its public surface is `PluginTestHarness` (attach, config,
install, weave, retransform, isActive, context, registry, close) and `RecordingInterceptorRegistry`
(record definitions, provide a map-backed `PluginContext`). See [04](04-testing.md).
