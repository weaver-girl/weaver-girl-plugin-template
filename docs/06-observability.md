# 06 — Observability extension points

Interception is one axis; the other is what a plugin contributes to the agent's own observability:
traces, metrics, health, alerts, events, sampling and context propagation. All of them are registered
through the `PluginContext` so the engine withdraws them on unload or hot-replace.

Code: `observability/DemoTracePlugin`, `observability/DemoMetricsPlugin`,
`observability/DemoEventPlugin`, `ObservabilityPluginTest`.

## The extension points at a glance

| Need | Interface | Register | Runs on | Must be |
| --- | --- | --- | --- | --- |
| Govern a completed span | `SpanProcessor` | `registerSpanProcessor` | thread that ended the span | fast, non-blocking; `null` drops for every consumer |
| Receive every completed span | `SpanSink` | `registerSpanSink` | thread that ended the span | non-blocking; queue and ship from your own thread |
| Add tags to a span | `TagEnricher` | `registerTagEnricher` | `Tracer.endSpan`, before processors | cheap |
| Add OTLP resource attributes | `ResourceAttributeProvider` | `registerResourceAttributes` | export thread, per batch | fast |
| Report whether a component is healthy | `HealthCheck` / `HealthCheckExtension` | `registerHealthCheck` / `registerHealthCheckExtension` | probe/scrape thread | fast, non-blocking |
| Emit metrics at scrape time | `MetricSource` | `registerMetricSource` | scrape thread | fast, read-only |
| Govern a metric sample | `MetricProcessor` | `registerMetricProcessor` | scrape thread | fast; `null` drops |
| Subscribe to interceptor events | `InterceptorEventListener` | `registerEventListener` | thread that published the event | non-blocking; no IO |
| Govern an event for all consumers | `InterceptorEventTransformer` | `registerEventTransformer` | thread that published the event | fast; `null` drops |
| Export events to a backend | `DataExporter` | `registerDataExporter` | thread that published the event | non-blocking; registered through the context is already active |
| Fire on a threshold | `AlertRule` | `registerAlertRule` | the caller of `AlertEngine.evaluate` | — |
| Send an alert somewhere | `AlertChannel` | `registerAlertChannel` | thread that evaluates the rule | queue, do not block |
| Decide which invocations are traced | `SamplingStrategy` | `registerSamplingStrategy` | application thread, every remaining invocation | pure in-memory, must not throw |
| Carry thread-local state across threads | `ContextPropagator` | `ContextPropagatorRegistry.register` (static) | capture/restore/cleanup | immutable snapshots |

`ConfigurableExtension`: implement it on any of the above to let an operator switch that extension off
by configuration (`isEnabled(PluginContext)` is asked once, at registration; a throwing predicate counts
as disabled).

## Traces

```java
context.registerSpanProcessor(new SpanProcessor() {
  public String name() { return "drop-health"; }
  public int priority() { return -100; }                       // noise filters run first
  public SpanContext process(SpanContext span) {
    if ("/health".equals(span.getAttribute("url.path"))) return null;   // drop for everyone
    return span;
  }
});
```

- A `SpanProcessor` runs inside `Tracer.endSpan` before completion listeners, so returning `null` hides
  the span from the built-in exporter **and** every sink. Use `span.toBuilder()` to modify; do not mutate.
- Priorities: negative first, then 0, then positive. Processors are invoked ascending.
- An exception isolates that processor and is counted (`SpanProcessors.getStats()`); the others still run.

### A SpanSink

```java
class MySink implements SpanSink {
  final BlockingQueue<SpanRecord> queue = new ArrayBlockingQueue<>(4096);
  public String name() { return "my-backend"; }
  public void onSpanEnd(SpanRecord span) { if (!queue.offer(span)) dropped++; }  // no IO here
}
```

- `onSpanEnd` runs on the thread that ended the span. Queue the record; a daemon thread ships batches.
- A sink sees every completed span, including unsampled ones; check `span.isSampled()`.
- Registration order is delivery order; exceptions from one sink do not affect the others.
- `SpanRecord` carries `getTraceId`, `getSpanId`, `getParentSpanId`, `getOperationName`, `getKind`,
  `getStartTimeMs`, `getDurationMs`, `getEndTimeMs`, `getStatus`, `isSampled`, `isError`,
  `getAttributes`, `getAttribute`, `getBaggage`.

### A TagEnricher and resource attributes

```java
context.registerTagEnricher(span -> {                      // Map<String,String> of tags
  String tenant = TenantContext.getTenantId();
  return tenant == null ? Collections.emptyMap() : Collections.singletonMap("tenant.id", tenant);
});
context.registerResourceAttributes(() -> Collections.singletonMap("deployment.template", "demo"));
```

- Enrichers run before the processors, so a processor can redact what an enricher added.
- Resource attributes are read per export batch; explicit agent config
  (`serviceName`/`serviceVersion`/`deploymentEnvironment`) wins over a provider.

### Tracer API (for opening spans from a hook)

`Tracer.startSpan(operation)`, `startChildSpan(operation)`, `endSpan(operation, status)`,
`getCurrentSpan`, `setCurrentSpan`, `clearCurrentSpan`, `inject(span, headers)`,
`extract(headers)`, `setBaggage`/`getBaggage`, `setAttribute`/`getAttribute`,
`capture()`/`restore(snapshot)`, `recordException(t)`. `SpanContext` carries `traceId`, `spanId`,
`parentSpanId`, `sampled`, `baggage`, `attributes`, `operationName`, `errorStatus`.

## Metrics

Two halves:

- `MetricRegistry.record(name, value)` at call time — aggregated over a sliding window, read back with
  `MetricRegistry.snapshot(name)` (count/sum/min/max/avg/percentiles/rate). Use it for counters and
  latency summaries.
- `MetricSource` at scrape time — for values only meaningful when read (queue depth, pool size).

```java
class QueueSource implements MetricSource {                     // pulled on every scrape
  public String name() { return "queue-depth"; }
  public void collect(MetricCollector c) { c.gauge("demo.job.queue.depth", "jobs waiting", depth.get()); }
}
```

- `MetricCollector` has `gauge`, `counter`, and `histogram` (labeled and unlabeled). The histogram
  arrays are `upperBounds` (ascending finite) and `cumulativeCounts` (<= each bound, last = total), plus
  `sum`; the collector adds the implicit `+Inf` bucket.
- The `weavergirl_` prefix is reserved; a source emitting it is skipped.
- Emit the same series with the same labels on every scrape while it exists — a dropped series looks to
  Prometheus like a process restart for counters.

### A MetricProcessor

```java
class Renamer implements MetricProcessor {
  public String name() { return "rename"; }
  public int priority() { return -10; }
  public MetricPoint process(MetricPoint p) {
    return p.name().startsWith("demo.")
        ? p.toBuilder().labels(withTemplateLabel(p.labels())).build()
        : p;
  }
}
```

- Runs per sample on the scrape thread, ascending priority; the next processor sees the rewrite.
- `null` drops the sample; an exception skips that processor and keeps the sample.

## Health

```java
context.registerHealthCheck(new HealthCheck() {
  public String name() { return "backend"; }
  public HealthCheckResult check() { return reachable() ? HealthCheckResult.up() : HealthCheckResult.down("unreachable"); }
});

// or, when the extension that owns the state is the same object that knows it:
context.registerHealthCheckExtension((HealthCheckExtension) mySink);   // component name = plugin + "/" + extension
```

A standalone `HealthCheck` (the first shape) is for a component that is not itself an extension; it
carries its own `name()` and is evaluated after the extension checks. `DemoGovernancePlugin` registers
one. `PluginHealthRegistry.reportHealthy(name)` is the separate plugin-level health channel.

- `HealthCheckResult`: `up`, `degraded(reason)`, `down(reason)`, `unknown(reason)`, `of(status, details)`,
  `isUp`, `getStatus`, `getDetails`.
- Runs on the probe/scrape thread; keep it fast. A check that throws (or returns null) is reported
  `DOWN` without affecting others.
- `HealthChecks.checkAll()` returns a `HealthReport` (overall status, per-component results, duration).
- `PluginHealthRegistry` is a separate, plugin-level health channel (`reportHealthy`,
  `reportDegraded`, `reportUnhealthy`).

## Events

```java
// publish, from an interceptor:
InterceptorEventPublisher.getInstance().publish(
    InterceptorEvent.builder().type("demo-order").plugin("demo").className("OrderService")
        .methodName("placeOrder").durationMs(12).attribute("orderId", "A-1").build());

// subscribe and govern:
context.registerEventListener(event -> history.add(event));
context.registerEventTransformer(e ->
    e.getAttributes().containsKey("http.header.authorization")
        ? e.toBuilder().attribute("http.header.authorization", "***").build()
        : e);
context.registerDataExporter(new MyBackendExporter());
```

- Transformers run before listeners/exporters/history; `null` drops for all consumers. A `toBuilder()`
  keeps the timestamp and trace/span ids.
- Registering a data exporter through the context activates it immediately (no separate `activate`).
- All of it runs on the thread that published the event; queue IO.
- `InterceptorEvent` carries `getType`, `getPlugin`, `getClassName`, `getMethodName`, `getTimestamp`,
  `getDurationMs`, `getAttributes`, `withTrace(traceId, spanId)`, `toMap`.
- `InterceptorEventPublisher.getHistory()` keeps a bounded recent history; `TaintFindings` publishes
  findings as ordinary events of type `iast-finding` (see [07](07-taint-iast.md)).

## Alerts

```java
context.registerAlertRule(AlertRule.builder()
    .name("order-failures").metric("demo.placeOrder.failures")
    .operator("gt").threshold(0.0).severity("warning").message("placeOrder failed").build());
context.registerAlertChannel(alert -> queue.add(alert));        // AlertChannel is functional

// evaluate from wherever you record the metric:
AlertEngine.evaluate("demo.placeOrder.failures", 1.0);          // delivers to every channel
```

Operators: `gt`, `gte`, `lt`, `lte`, `eq`. The newest rule with a given name wins.

## Sampling

```java
context.registerSamplingStrategy(new SamplingStrategy() {
  public String name() { return "url-based"; }
  public boolean shouldSample() { return !TenantContext.getTenantId().equals("noisy"); }
});
```

- The built-in load-shedding rate still runs first; a strategy only sees what the agent already kept.
- Called on the application thread for every remaining invocation: pure in-memory, thread-safe, no throw.
- Registering makes it the active strategy immediately; withdrawing falls back to adaptive sampling.
- `DemoGovernancePlugin` shows one that opts a tenant out; the built-in `FixedSamplingStrategy` and
  `ProbabilisticSamplingStrategy` cover the ratio cases.

## Context propagation

Thread-local state (trace ids, tenant, taint scope, arbitrary `ThreadContext` keys) does not cross a
thread boundary on its own. Two mechanisms:

- **Wrapping** — `ContextPropagator.wrap(...)` (and the `ContextPropagators` overloads for
  `Runnable`/`Callable`/`Function`/`Consumer`/`BiFunction`/`BiConsumer`) captures the caller's context
  and restores it inside the task:

  ```java
  executor.submit(ContextPropagators.wrap(() -> {
    String trace = ThreadContext.get("traceId");    // visible inside the worker
  }));
  ```

- **Executors** — `ContextExecutorService.wrap(raw)`, `ContextScheduledExecutorService.wrap(raw)`,
  `ContextExecutor.wrap(raw)`. JDK `Executors.*` results should be wrapped explicitly; the
  async-context-propagation runtime plugin weaves application executors it can see.
- **CompletableFuture** — use `ContextCompletableFuture.supplyAsync`/`runAsync` etc. instead of raw
  `CompletableFuture`; the agent cannot weave `CompletableFuture` itself (bootstrap class).

The custom `ContextPropagator` SPI lets a plugin propagate its own state:

```java
ContextPropagatorRegistry.register(new MyPropagator());   // capture / restore / cleanup; Snapshot immutable
```

Built-in propagators: `ThreadContext`, `Tracer` span, `TenantContext`, taint scope, and MDC.

## Agent status views

`AgentStatusHolder.get()` returns an `AgentStatusView`: transformation counts, interceptor invocation
counts, and `getInterceptorMetrics()` (per-definition `InterceptorMetricsView`: invocations, errors,
total/max/avg ns, percentiles, latency buckets). `CircuitBreakerRegistry.snapshots()` returns the
per-hook breaker state as `CircuitBreakerView`. Use these from a scrape or a management page, not on
the hot path.
