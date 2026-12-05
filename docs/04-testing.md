# 04 — Testing

Two kinds of test, and both are worth having:

1. **In-process** — `weaver-girl-testkit` attaches a real agent to the test JVM, installs the plugin
   through the real lifecycle, and weaves only the classes the test names. Fast; answers "does this
   callback fire, and what does it do to the call?".
2. **End-to-end** — build the jar, put it in a `plugins/` directory, launch an application with
   `-javaagent`. Slow; the only test that proves jar layout, class-loader isolation, and that the
   plugin only touches classes it is allowed to see.

The testkit is **test scope only** (`weaver-girl-testkit:test`). It is never shipped with a product.

Code: every test in `src/test/java/com/example/weaverplugin/`.

## The testkit API

```java
PluginTestHarness harness = PluginTestHarness.create()                  // attaches the agent
    .config("demo", "tag", "checkout")                                 // plugin-scoped config, before install
    .config("spanBuffer", "1024")                                      // launch-wide config (DemoTracePlugin)
    .install(new DemoPlugin());                                        // runs init, isEnabled, registerInterceptors
try (PluginTestHarness open = harness) {
  open.weave(OrderService.class);                                      // retransform + fail if nothing matched
  new OrderService().placeOrder("A-1001");
}
```

| Method | Purpose |
| --- | --- |
| `create()` | attach the instrumentation agent; throws `IllegalStateException` when the JVM forbids self-attachment |
| `create(WeaverPlugin...)` | create and install in one call |
| `config(key, value)` / `config(pluginName, key, value)` | set launch-wide / plugin-scoped configuration; call before `install` |
| `install(plugin)` | run `init` → `isEnabled` → `instrumentedLibraries` → `registerInterceptors`; must precede `weave` |
| `weave(Class...)` | retransform the classes and **fail** when none matched (a matcher typo becomes a failure, not a green no-op) |
| `retransform(Class...)` | retransform without asserting a match |
| `wovenClasses()` | the class names woven so far |
| `isActive(name)` | whether the plugin was activated (registered interceptors) |
| `context(name)` | the `PluginContext` the plugin was initialised with |
| `registry()` | the registry the plugins registered into |
| `close()` | destroy plugins newest-first, withdraw services, un-weave every class, restore global state |

One harness owns the JVM's interceptor registry while open — do not open two at once; prefer one per
test. Closing twice is safe.

### When the JVM forbids self-attachment

On JDK 21+ with `-XX:-EnableDynamicAgentLoading`, or under a security manager, `create()` throws
`IllegalStateException`. Turn it into a skipped test:

```java
@Test
void hookFires() {
  PluginTestHarness harness;
  try {
    harness = PluginTestHarness.create().install(new DemoPlugin());
  } catch (IllegalStateException cannotAttach) {
    assumeTrue(false, "instrumentation agent unavailable: " + cannotAttach.getMessage());
    return;
  }
  try (PluginTestHarness open = harness) { ... }
}
```

### Testing a plugin that does not weave

Services, metric recording, event listeners, and health checks need no instrumentation, so the simple
map-backed context from the testkit is enough:

```java
PluginContext context = RecordingInterceptorRegistry.context("demo-service", Collections.emptyMap());
new DemoServicePlugin().init(context);
assertEquals(1, PluginServices.get(Clock.class).size());
```

`RecordingInterceptorRegistry` records definitions (`size()`, `getAllDefinitions()`) and provides
`context(name, config)` whose `classPresent` is always true.

`DemoServicePluginTest` and `DemoEventPluginTest` use this path; `DemoPluginTest`,
`DemoJoinPointPluginTest`, `DemoTaintPluginTest`, `ObservabilityPluginTest` use the harness.

## What each test proves

| Test | Proves |
| --- | --- |
| `DemoPluginTest.placeOrderIsObserved` | one method hook fires with the configured tag, and the return value is unchanged |
| `DemoPluginTest.disabledPluginRegistersNothing` | `isEnabled=false` → inactive, no definitions, body runs normally |
| `DemoJoinPointPluginTest.fieldReadIsMaskedAndFieldWriteIsGuarded` | field read override + field write rejection through accessors |
| `DemoJoinPointPluginTest.catchHookAnswersTheThrowingMethod` | catch hook swallows the exception and returns a fallback |
| `DemoJoinPointPluginTest.constructorHookFires` | constructor hook sees the argument and the constructed instance |
| `DemoJoinPointPluginTest.staticInitHookFiresOnFirstUse` | `<clinit>` hook fires once |
| `DemoJoinPointPluginTest.shortCircuitSkipsTheBody` | `around` without `proceed()` skips the body |
| `DemoTaintPluginTest.sinkReportsAFindingForATaintedArgument` | a tainted value reaching a sink publishes one finding |
| `DemoTaintPluginTest.untaintedArgumentProducesNoFinding` | an untainted value publishes none |
| `DemoTaintPluginTest.sanitizerClearsTheTagOnItsResult` | the sanitiser interceptor clears the mark |
| `DemoTaintPluginTest.untaintPreservesOtherSources` | per-label untaint keeps the other labels |
| `DemoServicePluginTest` | a published service is visible to a consumer and withdrawn on clear |
| `DemoEventPluginTest.eventIsPublishedRedactedAndDelivered` | a transformed event reaches the listener redacted |
| `DemoEventPluginTest.alertRuleFiresOnThresholdCrossing` | an alert rule fires through `AlertEngine` |
| `ObservabilityPluginTest.spanSinkReceivesACompletedSpan` | a context-registered sink is on the dispatch list and receives a span |
| `ObservabilityPluginTest.recordedMetricIsReadableAsASnapshot` | a recorded metric reads back as a snapshot |
| `ObservabilityPluginTest.closeWithdrawsTheSink` | a harness close destroys the plugin and withdraws its sink |
| `DemoJoinPointPluginTest.circuitBreakerOpensAfterRepeatedFailures` | the three-callback around observes failures and then short-circuits |
| `DemoContextPluginTest` (4 tests) | global context, `ContextPropagators.wrap` carries state, and a bare `Thread` does not |
| `PluginJarContractTest` (4 tests) | the service and capabilities lists agree, every listed class compiles, the jar carries no copy of the API, and no main-scope source references core |
| `HealthEndpointTest` | the HTTP facade serves health, requires the bearer token, and stops cleanly |
| `DemoGovernancePluginTest` (5 tests) | a standalone health check, an immediately-active sampling strategy, a class-present probe that does not load, and trace-header inject/extract |
| `TaintPropagationTest` (6 tests) | the JDK string propagation and executor hand-off the runtime `taint=true` plugin supplies: substring, concat, `String.format`, char[] round trip, executor hand-off, and a sink over a propagated value |

Run them:

```bash
mvn -B verify
```

## Testing the runtime half of taint

A plugin unit test normally sees only the half of taint a plugin owns (tagging, sinks, sanitisers).
The other half — slice propagation through `String.substring`, `+`, `String.format`, `char[]` round
trips, and the executor hand-off — is woven into the JDK by the agent's **runtime taint plugin**
(`taint=true`), which the testkit does not load. `TaintPropagationTest` closes that gap by installing
the same instrumentation the runtime plugin installs:

```java
Instrumentation instrumentation = net.bytebuddy.agent.ByteBuddyAgent.install();
com.github.cc11001100.weavergirl.core.taint.TaintInstrumentation.install(instrumentation);

Taint.openScope();
try {
  Taint.tag(source, Taint.PARAMETER_PREFIX + "p");
  assertTrue(Taint.isTainted(source.substring(7, 17)));
} finally {
  Taint.closeScope();
}
```

That test is the one place a plugin project legitimately compiles against `weaver-girl-core` and
`byte-buddy-agent`, and both are **test scope**. `PluginJarContractTest.mainSourcesDoNotReferenceCore`
fails the build if a main-scope source ever imports core, so copying the test dependency without
changing its scope is caught.

## End-to-end run under the agent

```bash
mvn package
mkdir -p /tmp/weaver-plugins
cp target/weaver-girl-plugin-demo-1.0.0-SNAPSHOT.jar /tmp/weaver-plugins/

java -javaagent:weaver-girl-agent-<version>.jar=plugins=/tmp/weaver-plugins \
     -cp target/classes com.example.weaverplugin.demo.DemoApplication
```

Expected application output (after the agent's own startup log):

```
[demo-raw] method placeOrder
placeOrder -> confirmed:A-1001
[demo-raw] method placeOrder
placeOrder -> confirmed:A-1002
preview -> preview(cached):A-1004
[demo-raw] read owner = alice
owner -> ***
[demo-raw] read owner = bob
owner -> ***
report -> quarterly
trucks -> 3
cancelOrder -> cancelled:cancelOrder
toSql -> SELECT * FROM items WHERE name = 'pen'
refundOrder -> queued:A-1005-3
render -> printable(OrderService)
```

Each line comes from a different feature:

| Line | Source |
| --- | --- |
| `[demo-raw] method placeOrder` | `DemoRawDefinitionPlugin`'s parsed pointcut |
| `placeOrder -> confirmed:A-1001` | `DemoPlugin` observed the call; the body's return is unchanged |
| `preview -> preview(cached):A-1004` | `DemoJoinPointPlugin` short-circuited the body |
| `owner -> ***` | the field read hook masked the value |
| `cancelOrder -> cancelled:cancelOrder` | the catch hook swallowed the exception |
| `refundOrder -> queued:A-1005-3` | the circuit-breaker example answered the third call |
| `render -> printable(OrderService)` | the introduction added `Printable` and the delegate answered it |

The agent log around it shows `Loaded N plugins (...) out of N discovered`, `Registered interceptor:
<name>` for each definition, `Transformed class: ...` for each class, and
`Introduction '...' installed: ...` for the introduction.

## CI

`.github/workflows/build.yml`:

1. builds `weaver-girl-api` and `weaver-girl-testkit` from the core's `main` into the local repository
   (the `1.0.0-SNAPSHOT` is not on Maven Central yet);
2. runs `mvn verify` on JDK 8, 17 and 21;
3. on the JDK 17 leg, regenerates `docs/08-api-reference.md` and fails on a diff (a stale reference
   lies about the contract);
4. on the JDK 17 leg, builds the shaded agent from the core checkout and runs the end-to-end
   application under it, asserting the expected output with `tools/verify.sh`.

After `1.0.0` is released, drop the core checkout and the install step, and let Maven resolve the
released version. Keep steps 3 and 4: they are the checks a released version does not replace.
