# 12 — Recipes

Copy-paste shapes for the products this template is meant to seed. Each recipe names the example it
extends and the API it uses; the full signatures are in [08](08-api-reference.md).

## 1. Audit trail — who called what, with the caller

An audit line needs the caller's class, method and line, which is `trackCallSite`.

```java
@Override
public void registerInterceptors(InterceptorRegistry registry) {
  registry.register(
      intercept("com.example.Audit")          // name string; the app never references the plugin
          .method("record")
          .name("audit-record")
          .trackCallSite(true)                // populates inv.getCallerClass()/getCallerMethodName()
          .before(inv -> {
            String caller = inv.getCallerClass() == null
                ? "?"
                : inv.getCallerClass().getSimpleName() + "." + inv.getCallerMethodName()
                  + ":" + inv.getCallerLineNumber();
            audit.save(caller, inv.getTargetClass().getSimpleName(), inv.getMethodName());
          })
          .build());
}
```

`trackCallSite(true)` costs a stack walk per call; only the definition that reads the caller pays it.

## 2. Redaction — mask a field, redact an event, drop a span

Three layers, one product may use all three:

```java
// a. field read, so the value a caller sees is masked without touching storage
interceptField("com.example.User", "password")
    .onGet((inv, value) -> inv.setReturnValue("***"))
    .build();

// b. event, before listeners/exporters/history see the sensitive attribute
context.registerEventTransformer(event ->
    event.getAttributes().containsKey("http.header.authorization")
        ? event.toBuilder().attribute("http.header.authorization", "***").build()
        : event);

// c. span, before the built-in exporter and every sink
context.registerSpanProcessor(new SpanProcessor() {
  public String name() { return "redact"; }
  public SpanContext process(SpanContext span) {
    return span.getAttributes().containsKey("db.statement")
        ? span.toBuilder().removeAttribute("db.statement").build()
        : span;
  }
});
```

## 3. Circuit breaker — decide and observe in one definition

The three-callback `around` is the shape; separate definitions would weave the advice once per definition.

```java
AtomicInteger failures = new AtomicInteger();

registry.register(
    intercept("com.example.Gateway").method("charge")
        .name("gateway-breaker")
        .around(
            inv -> {                                  // decide: proceed or answer from fallback
              if (failures.get() >= 3) {
                inv.setReturnValue("queued");         // no proceed() → body skipped
              } else {
                inv.proceed();
              }
            },
            inv -> failures.set(0),                   // onSuccess
            inv -> failures.incrementAndGet())        // onFailure
        .build());
```

The base also ships `CircuitBreakerRegistry.snapshots()` / `CircuitBreakerView` for rendering breaker
state from a metrics bridge.

## 4. Per-tenant sampling

```java
@Override
public void init(PluginContext context) {
  context.registerSamplingStrategy(() -> {                        // SamplingStrategy is functional
    String tenant = TenantContext.getTenantId();
    if (tenant == null) return true;
    TenantConfig config = TenantConfigRegistry.get(tenant);
    return config == null || ThreadLocalRandom.current().nextInt(100) < config.getSamplingRate();
  });
}
```

Set the tenant around the request, and carry it across threads with
`ContextPropagators.wrap(...)`. The built-in load-shedding rate still runs first.

## 5. Slow-call and error reporting — `TimingInterceptor`

```java
registry.register(new InterceptorDefinition(
    "slow-charge",
    new Pointcut(ClassMatcher.byName("com.example.Gateway"), MethodMatcher.byName("charge")),
    TimingInterceptor.builder("demo", "slow-call", "call-error", 500L)
        .slowLog((inv, ms) -> log.warn("slow " + inv.getMethodName() + " " + ms + "ms"))
        .errorLog((inv, t) -> log.warn("failed " + inv.getMethodName(), t))
        .build()));
```

`TimingInterceptor` publishes a `slow-call` / `call-error` event; register an exporter to ship them.

## 6. Own APM backend — a span sink and an exporter

```java
context.registerSpanSink(record -> shipQueue.offer(record));       // non-blocking
context.registerTagEnricher(span -> tenantTag());                  // add context before export
context.registerResourceAttributes(() -> singletonMap("host", "pod-1"));
context.registerHealthCheckExtension((HealthCheckExtension) mySink);
context.registerDataExporter(event -> eventQueue.offer(event));    // interceptor events, already active
```

Both queues are drained by daemon threads started in `init` and stopped in `destroy()` (see
`observability/DemoTracePlugin`).

## 7. Scrape-time metric of your own — a `MetricSource`

```java
context.registerMetricSource(collector ->
    collector.gauge("demo.queue.depth", "jobs waiting", queue.size()));
context.registerMetricProcessor(point ->
    point.name().startsWith("demo.") ? stripHighCardinality(point) : point);
```

## 8. Alerting — a rule and a channel

```java
context.registerAlertRule(AlertRule.builder()
    .name("errors").metric("demo.call.errors").operator("gt").threshold(5)
    .severity("critical").message("too many failed calls").build());
context.registerAlertChannel(alert -> webhookQueue.offer(alert));
// from wherever the metric is recorded:
AlertEngine.evaluate("demo.call.errors", errorCount);
```

## 9. Threat model — report a finding, carry it as an event

```java
// in the interceptor for the dangerous call:
Taint.sink("command", argv);                    // publishes an iast-finding event per tainted slice
// in the exporter:
context.registerEventListener(e -> {
  if (TaintFindings.EVENT_TYPE.equals(e.getType())) { findings.add(e); }
});
```

## 10. Escape hatch — a class the registry cannot match

```java
@Override
public void init(PluginContext context) {
  if (context.getInstrumentation() == null) {
    context.getLogger().warn("host has no instrumentation; not weaving");
    return;
  }
  context.registerTransformer((loader, name, redefined, domain, bytes) ->
      name.equals("com.example.Vendor") ? rewrite(bytes) : null);   // null = decline, never throw
}
```

Read `InstrumentationHandle`'s Javadoc before shipping; it is marked experimental by the base. Prefer a
pointcut wherever it can express the need.

## 11. Two plugins in a product — publish and consume

Provider:

```properties
# META-INF/weaver-girl-plugin.properties
plugin.exports=com.example.clock
```

```java
context.registerService(Clock.class, new SystemClock());
```

Consumer:

```java
@Override public String[] requires() { return new String[] {"clock-provider"}; }
// then
PluginServices.get(Clock.class).forEach(c -> clock = c);
```

## 12. Feature gate / read-only mode

```java
@Override
public boolean isEnabled(PluginContext context) {
  return context.getConfigBoolean("enforce", true) && !readOnlyMode(context);
}

// per-call:
.before(inv -> {
  if (!enforce) return;
  if (!authorized(inv.getArgument(0), TenantContext.getTenantId())) {
    SecurityAuditLog.recordInterception(inv.getTargetClass().getName(), inv.getMethodName(), false);
    inv.skipMethod();
    inv.setReturnValue(null);
  }
})
```

## 13. An HTTP facade over your own data — `EndpointBinding`

A capability that wants to expose its data (a diagnostics page, a governance view) should not re-implement
an HTTP server. `api.http.EndpointBinding` builds a bounded `com.sun.net.httpserver.HttpServer` with the
agent's own endpoint defaults (loopback-only, bounded threads, optional bearer auth):

```java
HttpServer server = EndpointBinding.create(
    EndpointBinding.address(context.getConfig("endpointBindAddress", "127.0.0.1")),
    context.getConfigInt("demoHttpPort", 9410),
    EndpointBinding.maxThreads(context.getConfig("endpointMaxThreads", "16")));
server.createContext("/demo/health", EndpointBinding.authenticate(exchange -> {
  byte[] body = healthReport().getBytes(StandardCharsets.UTF_8);
  exchange.getResponseHeaders().add("Content-Type", "application/json");
  exchange.sendResponseHeaders(200, body.length);
  exchange.getResponseBody().write(body);
  exchange.close();
}, context.getConfig("endpointAuthToken", ""));
server.start();
```

Stop the server in `destroy()` (`server.stop(0)`). The default bind is `127.0.0.1` because an endpoint
without authentication should not be reachable off-host; set `endpointAuthToken` when you widen it. The
exact helpers (`create`, `authenticate`, `challenge`, `authorized`, `address`, `maxThreads`,
`boundedExecutor`) are in [08-api-reference.md](08-api-reference.md) (`com.github.cc11001100.weavergirl.api.http`).

## Where to stop

Each recipe is a shape, not a complete product. The full example for its family lives in the matching
`Demo*Plugin` and the matching `docs/` page; extend that rather than re-deriving it.
