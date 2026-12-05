# 07 — Taint / IAST

Weaver-Girl's taint API is the substrate for an IAST product: it stores the origin of a value, carries
that origin through string operations, and reports when a tainted value reaches a sink. This page says
exactly what the plugin supplies and what the runtime `taint=true` plugin supplies, so you can tell
which half a bug is in.

Code: `DemoTaintPlugin`, `demo/SearchService`, `DemoTaintPluginTest`.

## The split: plugin vs runtime

| Half | Who does it | What it covers |
| --- | --- | --- |
| Tagging inputs | **a plugin** (or the runtime's HTTP plugin) | mark a request parameter/header/cookie/URI, or a non-HTTP entry point's input |
| Propagating through string ops | **runtime `taint=true`** | `String.concat`, `substring`, builders, `String.format`, char/byte round trips, `invokedynamic` concat, executor hand-off |
| Reporting a sink | **a plugin** (or the runtime's SQL/command advice) | call `Taint.sink(kind, values...)` from the dangerous call, or rely on the built-in SQL/process advice |
| Clearing on a sanitiser | **a plugin** | `TaintSanitizerInterceptor` on the encoder/validator's result |

A unit test that installs only the recorded plugin (testkit) sees **tagging and sink reporting but not
JDK string propagation** — the latter is woven into `String` by the runtime plugin, which the testkit
does not load. That is why `DemoTaintPluginTest` asserts the plugin-owned half and leaves propagation to
the agent's `taint=true` acceptance runs.

## Enable the runtime

`taint=true` as an agent argument (or top-level YAML key) turns on the runtime taint plugin. It is off
by default: instrumenting `String` on every launch is not free.

```bash
java -javaagent:weaver-girl-agent.jar=plugins=/opt/wg/plugins,taint=true -jar app.jar
```

## Scopes and tags

```java
Taint.openScope();                        // also installs the finding publisher (idempotent)
try {
  Taint.tag(request.getParameter("q"), Taint.PARAMETER_PREFIX + "q");
  // ... work, during which propagation copies the tag onto derived strings ...
  if (Taint.isTainted(sql)) { /* ... */ }
} finally {
  Taint.closeScope();
}
```

- A tag is visible only inside the scope that was open when it was written; a newer scope or a closed
  scope does not see it. `Taint.hasScope()`, `Taint.currentScopeId()` (a request identity for exporters).
- Source label prefixes: `Taint.PARAMETER_PREFIX` (`http.parameter:`), `HEADER_PREFIX`
  (`http.header:`), `COOKIE_PREFIX` (`http.cookie:`), plus `URI_LABEL`/`PATH_LABEL`/`QUERY_LABEL`.
- `HttpSourceCapture.captureParameter/captureHeader/captureCookie/captureUri/captureRequest(Object)`
  mark a servlet request's values, reflectively so a plugin need not compile against the servlet API.
- `Taint.isTainted(v)`, `hasSource(v, label)`, `sources(v)`, `ranges(v)` (start/end/source per slice).

## Sinks and findings

```java
// A sink with no built-in advice: report and learn whether anything was tainted.
boolean hit = Taint.sink("template", template, model);

// Built-in sink advice (runtime plugins) calls the same path:
SqlExecutionSink.observe(sql);            CommandExecutionSink.observe(cmd);
```

`TaintFindings.install()` (called by `openScope`, or once at startup) subscribes a `TaintBridge.SinkObserver`
that publishes each slice as an `InterceptorEvent` of type `TaintFindings.EVENT_TYPE` (`"iast-finding"`).
The same listener and exporter that carries ordinary events carries findings. Attributes: `source`,
`sink`, `argument`, `start`, `end`, and the application frame `callerClass`/`callerMethod`/`callerLine`.

To consume findings:

```java
context.registerEventListener(event -> {
  if (TaintFindings.EVENT_TYPE.equals(event.getType())) { report(event); }
});
```

## Sanitisers

A sanitiser disproofs a mark. Three forms:

```java
Taint.untaint(value);                            // drop every source on this thread's copy
Taint.untaint(value, sourceLabel);               // drop one label, keep the rest
Taint.untaintAll(a, b, c);                       // a whole parameter group; returns how many were marked

// as an interceptor:
TaintSanitizerInterceptor.returnValue()                    // clean the result
TaintSanitizerInterceptor.argument(n)                      // clean one argument (in-place validator)
TaintSanitizerInterceptor.returnValueAndArgument(n)        // both
```

`DemoTaintPlugin` registers a sink interceptor on `toSql` and `TaintSanitizerInterceptor.returnValue()`
on `sanitize`.

## Propagation primitives for a plugin's own flows

For a data flow the built-in string advice cannot see (a JSON encoder, a mapper, a template renderer),
either rely on the generic primitive or the slice-aware helpers:

```java
Taint.propagate(input, output);                  // copy every label from one value to another
```

`TaintPropagation` exposes the slice-aware helpers the JDK advice uses (concat, substring, append,
`toString`, format, `toCharArray`/array copy, split, trim, transform, join, delete, insert, replace,
`setLength`, reverse). A plugin rarely calls these directly — they are listed for completeness and for
the case where a plugin instruments an equivalent library method.

## Thread hand-off

The runtime plugin wraps `ThreadPoolExecutor.execute`, `ForkJoinPool.execute`/`submit`, the one-shot
`ScheduledThreadPoolExecutor.schedule` overloads, and `CompletableFuture` stages. For boundaries it does
not wrap (`new Thread(task)`, a third-party callback):

```java
Runnable carried = Taint.wrap(task);             // capture at submission time
Object snapshot = Taint.captureContext();        // or move it manually
Taint.restoreContext(snapshot);                  // inside the other thread
```

## Capsule summary (for an agent writing a scanner)

1. Endpoint interceptor opens a scope, tags parameters/headers/cookies/URI.
2. Application code runs; the runtime propagates.
3. Sink interceptors call `Taint.sink`/`SqlExecutionSink`/`CommandExecutionSink`.
4. Sanitiser interceptors clear marks on their result.
5. `TaintFindings` publishes findings as `iast-finding` events; an exporter ships them.
6. A plugin that owns a non-HTTP entry point (MQ consumer, scheduled job) opens the scope and tags the
   input itself.
