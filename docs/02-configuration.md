# 02 — Configuration

A plugin reads configuration only through the `PluginContext` it is given. This page states exactly how
a key reaches a plugin, how to write it, and which keys the agent itself consumes (so a plugin does not
shadow them).

Code: `DemoPlugin` reads `tag` and `enabled`; `DemoTracePlugin` reads `spanBuffer`;
`observability/DemoMetricsPlugin` uses a fixed metric name.

## Precedence, most specific first

`PluginContext.getConfig(key)` resolves in this order:

1. **Namespaced system property** — `-Dweavergirl.plugin.<pluginName>.<key>`
2. **YAML plugin section** — `plugins.<pluginName>.<key>`
3. **Plain system property** — `-D<key>`
4. **Agent argument / top-level YAML** — `key=value` in the `-javaagent:` string, or a top-level YAML
   scalar
5. the default you passed to `getConfig(key, default)`

The namespaced forms (1 and 2) are the ones that scope a key to one plugin. A plain key shared by two
plugins reaches both, which is convenient for operator-wide switches and confusing otherwise; prefer the
namespaced form.

The same chain is used by `getConfigLong`, `getConfigInt`, `getConfigBoolean`, `getConfigEnum`. A
malformed value logs a warning and returns the default; none of them throw.

`getAllConfig()` returns the flat launch map (YAML plugin sections flattened to `plugins.<name>.<key>`
entries, agent arguments with their plain keys). It does **not** copy system properties, because they can
change after startup — use `getConfig` for the full chain.

## Writing the configuration

YAML file passed as `config=`:

```yaml
plugins:
  demo:                       # the plugin's name()
    tag: checkout
    enabled: true
  demo-trace:
    spanBuffer: 8192
```

Agent argument (same effect, wins over the file):

```bash
java -javaagent:weaver-girl-agent.jar=plugins=/opt/wg/plugins,plugins.demo.tag=checkout \
     -jar app.jar
```

System property (most specific):

```bash
-Dweavergirl.plugin.demo.tag=checkout
```

In code:

```java
@Override
public void init(PluginContext context) {
  String tag = context.getConfig("tag", "demo");
  boolean enabled = context.getConfigBoolean("enabled", true);
  int buffer = context.getConfigInt("spanBuffer", 4096);
  String mode = context.getConfigEnum("mode", "all", "all", "sampled", "off");
}
```

## Keys the agent consumes itself

Do not reuse these as plugin-scoped key names unless you mean the agent-level setting:

- Agent arguments: `samplingRate`, `samplingMaxRate`, `circuitBreakerThreshold`,
  `circuitBreakerCooldownMs`, `adaptiveSampling`, `samplingCheckIntervalSeconds`, `maxTransformations`,
  `telemetry`, `returnSnapshot`, `mdc`, `pluginMetrics`, `circuitBreaker`, `stateFile`,
  `endpointBindAddress`, `endpointMaxThreads`, `endpointAuthToken`, `config`, `watch`, `plugins`.
- Top-level YAML: `excludedClasses`, `onlyInterceptPackages`, `disabledPlugins`, `enabledPlugins`.
- The taint runtime plugin is turned on by `taint=true` (see [07](07-taint-iast.md)).

A plugin-scoped key with a different prefix (`plugins.demo.samplingRate`) is isolated by the namespaced
lookup, so it is safe.

## Dynamic configuration and performance switches

Some agent-level settings are dynamically reloadable and reachable from the API:

- `DynamicConfigManagerHolder.getInstance()` — the agent's `DynamicConfigManager`, if it published one.
  It exposes the current `ConfigSnapshot` and change listeners (`ConfigChangeEvent`, `ConfigChangeListener`).
  Use it only if a product genuinely needs live reload; the plugin's own `getConfig` values are fixed
  after `init`.
- `PerformanceSwitches` — the five boolean switches (`telemetry`, `returnSnapshot`, `mdc`,
  `pluginMetrics`, `circuitBreaker`) that change **what the agent records**, never whether interception
  happens. A plugin can read `PerformanceSwitches.isTelemetryEnabled()` etc. to decide how much to
  record. These can be set as agent arguments, top-level YAML, or `-Dweavergirl.<name>.enabled=false`.

## Plugin enable/disable at runtime

The operator (or a management call) can disable a plugin without unloading it: its interceptors are
unregistered but the instance is kept, and enabling it re-registers them. A plugin can also decide
`isEnabled` from configuration (see `DemoPlugin.isEnabled`). Disabling is not unloading: a plugin that
`requires()` a disabled plugin is *suspended* (interceptors removed, instance kept) and comes back when
the requirement is re-enabled.

To observe state changes, subscribe to `InterceptorEventPublisher` lifecycle events (`LifecycleEvents`
constants: `PHASE_ENABLE`, `PHASE_DISABLE`, `PHASE_UNLOAD`, ...).
