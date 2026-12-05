# 14 — Catalog: what the agent and its runtime capabilities exist for

Everything a plugin writes lands inside a bigger agent: the engine weaves, the runtime capabilities
(run on the agent's own class loader) add the HTTP endpoints, exporters and switches, and the plugin is
one contributor among many. This page is the catalog you need to place your contribution correctly —
**what already exists, what it is called, and what configuration turns it on**. It is the "do not
re-build what the agent already ships" reference.

The signatures referenced here are in [08-api-reference.md](08-api-reference.md); the extension-point
semantics are in [06-observability.md](06-observability.md).

## Runtime capabilities (`weaver-girl-runtime-*`)

Each is a jar beside the agent. They are the agent's own optional modules, loaded by the agent's
loader (so they may use core); a third-party plugin is not one of these. Read this table before adding
an endpoint or an exporter — the agent may already ship it.

| Runtime jar | `name()` / capability marker | Enabled by | What it does |
| --- | --- | --- | --- |
| `runtime-prometheus` | `prometheus` | `metricsPort` | Serves `/metrics` (Prometheus exposition) rendering the engine's own series and every `MetricSource`/`MetricProcessor` a plugin registers |
| `runtime-health` | `health` | `healthPort` | Serves health (`/health`, `/health/checks`) from `HealthChecks.checkAll()` |
| `runtime-diagnostics` | `diagnostics` | `diagnosticsPort` | Serves the engine's diagnostics view |
| `runtime-management-api` | `management-api` | `apiPort` | Serves the management endpoints (`/events`, `/traces`, `/audit`, interception switch, uninstall) |
| `runtime-json-events` | `json-events` | `jsonEvents=true` | Writes every `InterceptorEvent` as a JSON line to stdout |
| `runtime-otlp` | `otlp` | `otlpTracesEndpoint` / `otlpLogsEndpoint` | OTLP trace/log export |
| `runtime-span-export` | `span-export` | `spanExport=true` (no endpoint) | Logs spans instead of exporting them |
| `runtime-taint` | `taint` | `taint=true` | Instruments `String`/`StringBuilder`/executors/processes for taint (see [07](07-taint-iast.md)) |
| `runtime-alert-file` | `alert-file` | `alertFile` | Writes alert events to a file |
| `runtime-annotation-scan` | `annotation-scan` | `annotationPackages` | Scans `@WeaveClass` classes (see [09](09-matching.md#the-annotation-api-weaver-girl-annotation)) |
| `runtime-config-watch` | `config-watch` | `watch=true` (+ `config`) | Hot-reloads the YAML file |
| `runtime-dynamic-refresh` | *(jar-name derived)* | `refreshIntervalSeconds` | Periodic dynamic refresh |
| `runtime-jmx` | *(jar-name derived)* | `jmx=true` | JMX view of the engine's counters |
| `runtime-update-check` | `update-check` | `updateCheckEndpoint` | Periodic version check |

The two blank capability markers (`dynamic-refresh`, `jmx`) follow the jar-name convention
(`weaver-girl-runtime-<capability>-<version>.jar`), so `disabledPlugins=jmx` matches them. Read the jar
name rather than guessing.

`endpointBindAddress`, `endpointMaxThreads`, `endpointAuthToken` are shared by the HTTP-serving
capabilities: loopback by default, bounded threads, optional bearer token. A plugin that exposes its own
endpoint should build it with `EndpointBinding` ([12](12-recipes.md#13-an-http-facade-over-your-own-data--endpointbinding)) so
it inherits the same safe defaults.

## What the plugin should use instead of re-building

| Need | Already provided | Do not |
| --- | --- | --- |
| Prometheus series of an ad-hoc value | `MetricSource` + `MetricRegistry` (rendered by `prometheus`) | start your own `/metrics` server |
| A metric from a histogram you already keep | `MetricCollector.histogram(...)` inside a `MetricSource` | ship a custom exposition format |
| Health of a component | `HealthCheck` / `HealthCheckExtension` (rendered by `health`) | add a separate health server |
| Ship spans to a backend | `SpanSink` (and `otlp` for OTLP) | open an HTTP client in `onSpanEnd` |
| Structured event output | `DataExporter` (and `json-events` for stdout) | write your own JSON log format |
| Limit what is traced | `SamplingStrategy` | filter inside every interceptor |
| Live config | `DynamicConfigManager` / `watch=true` | poll a file yourself |
| Carry context across threads | `ContextPropagators` / `ContextExecutorService` (and the async runtime plugin) | hand-roll thread locals |
| A management page | `EndpointBinding` + your own handlers | serve on a second port with no auth |

## The agent's reserved metric namespace

A `MetricSource` that emits a `weavergirl_`-prefixed name has that family skipped, so a plugin cannot
shadow the agent's own series. The names the agent publishes (in plumbing where the Prometheus
exporter runs) include:

```
weavergirl_agent_transformations_total          weavergirl_agent_transformation_errors_total
weavergirl_agent_interceptor_invocations_total  weavergirl_agent_interceptor_errors_total
weavergirl_agent_registered_interceptors        weavergirl_active_plugins
weavergirl_interceptor_invocations_total        weavergirl_interceptor_errors_total
weavergirl_interceptor_duration_seconds_{sum,count,bucket}
weavergirl_interceptor_slow_calls_total         weavergirl_circuit_breaker_{open,trips_total,...}
weavergirl_events_total                         weavergirl_error_operations_total
weavergirl_span_sink_*                          weavergirl_spans_started_total
weavergirl_extension_{invocations_total,errors_total,error_rate,avg_duration_ms}
weavergirl_metric_processor_{processed,dropped,errors}_total
weavergirl_metric_source_errors_total
weavergirl_event_transformer_{processed,dropped,errors}_total
weavergirl_health_{overall,check,check_timestamp_seconds}
weavergirl_plugin_{state,health,avg_duration_ms,error_rate}
weavergirl_iast_findings_total
weavergirl_jvm_{classes_loaded,threads_current,threads_peak,uptime_seconds,...}
weavergirl_metric_{count,sum,min,max,avg,p50,p90,p95,p99}
```

A plugin's own series should live under its product prefix (`demo.…`, `acme.…`), and should stay stable
across scrapes while it exists (a dropped series reads as a process restart for a counter).

## Event types on the bus

An `InterceptorEvent` has a free-form `type()`. The agent and its plugins already publish these, so a
listener or exporter should branch on the ones it knows:

| Group | Types |
| --- | --- |
| Lifecycle (built-in) | `weaver-girl.lifecycle.registry`, `weaver-girl.lifecycle.plugin` — built by `LifecycleEvents`, with `phase` in `init`/`registerInterceptors`/`enable`/`disable`/`unload`/`destroy`/`shutdown`/`emergency` |
| Taint (built-in) | `iast-finding` (`TaintFindings.EVENT_TYPE`) |
| HTTP | `request`, `request-error`, `slow-request` |
| gRPC / Kafka | `slow-grpc`, `grpc-error`, `slow-kafka`, `kafka-error` |
| Data access | `slow-query`, `slow-mybatis`, `mybatis-error`, `slow-redis`, `redis-error`, `elasticsearch-error`, `elasticsearch-rest-error` |
| Pools | `pool-acquire`, `pool-acquire-error`, `okhttp-pool`, `connection-close` |
| Messaging | `rabbitmq-connection`, `rabbitmq-connection-error`, `rabbitmq-publish-error` |
| Exceptions / logging | `exception`, `log-capture` |
| Timing | `slow-method`, `trace` (the timing/correlation plugins) |

A product picks a stable prefix for its own types (`demo-order`, …) and registers an
`InterceptorEventTransformer` if it needs to redact or reshape any of the above before exporters see it.

## Configuration keys the engine reads (do not reuse as plugin-scoped names)

| Key | Read by | Meaning |
| --- | --- | --- |
| `config`, `watch` | engine / config-watch | YAML file path; hot reload |
| `plugins` | engine | plugin directory (or the YAML plugin map) |
| `disabledPlugins`, `enabledPlugins` | jar selector | capability allow/deny list |
| `excludedClasses`, `onlyInterceptPackages` | engine | scope control |
| `maxTransformations` | engine | class-transform ceiling |
| `samplingRate`, `samplingMaxRate`, `samplingThreshold`, `adaptiveSampling`, `samplingCheckIntervalSeconds` | engine | sampling |
| `circuitBreaker*`, `telemetry`, `returnSnapshot`, `mdc`, `pluginMetrics` | engine | performance switches |
| `endpointBindAddress`, `endpointMaxThreads`, `endpointAuthToken` | HTTP capabilities | shared endpoint defaults |
| `metricsPort`, `healthPort`, `diagnosticsPort`, `apiPort` | runtime capabilities | endpoint ports |
| `jsonEvents`, `otlp*`, `serviceName`, `serviceVersion`, `deploymentEnvironment` | runtime capabilities | exporters |
| `stateFile`, `statePersistIntervalMs` | engine | periodic state snapshots |
| `annotationPackages`, `alertFile`, `refreshIntervalSeconds`, `jmx`, `updateCheck*` | runtime capabilities | feature-specific |

Each of these also exists as an agent argument (`-javaagent:…=key=value`) and, where noted in
[02](02-configuration.md), as `-Dweavergirl.<name>.enabled`. A plugin's own keys are scoped by its name
(`plugins.<name>.<key>`), which never collides with these.

## Where a contribution belongs

1. **A hook that changes or observes one call** → an `InterceptorDefinition` ([03](03-interceptors.md)).
2. **A value the operator should see but that is not a call** → an observability extension point
   ([06](06-observability.md)).
3. **A whole new signal with an endpoint/exporter** → a runtime capability in the core repository, not
   a drop-in plugin. A third-party product ships a plugin next to the agent; a *runtime* capability
   ships with it.
4. **A service other plugins consume** → `PluginContext.registerService` + `plugin.exports`
   ([01](01-plugin-contract.md#services-between-plugins)).
