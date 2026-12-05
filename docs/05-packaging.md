# 05 — Packaging, loading and hot reload

This page is what makes a directory of class files a plugin the agent will find, load, isolate, unload
and replace. Every claim is exercised by the end-to-end run in [04-testing.md](04-testing.md).

## What goes inside the jar

Three files, and nothing that belongs to the agent:

```
weaver-girl-plugin-demo-1.0.0-SNAPSHOT.jar
  META-INF/services/com.github.cc11001100.weavergirl.api.plugin.WeaverPlugin   # one plugin class per line
  META-INF/weavergirl-capabilities                                            # one name() per line
  META-INF/weaver-girl-plugin.properties                                      # jar identity + contract
  com/example/weaverplugin/...                                                # plugin classes
  (optional) lib/ or a product's own dependency jars, relocated
```

### `META-INF/services/...WeaverPlugin`

```text
com.example.weaverplugin.DemoPlugin
com.example.weaverplugin.DemoJoinPointPlugin
...
```

`ServiceLoader` discovers these. A jar can hold several plugins; each is loaded separately and its
`name()` drives configuration and dependencies.

### `META-INF/weavergirl-capabilities`

```text
demo
demo-joinpoint
demo-introduction
...
```

One plugin `name()` per line. Read **before any class loads**, which is what lets `disabledPlugins`/
`enabledPlugins` keep a jar off the classpath entirely. `enabledPlugins` is an allowlist when set;
otherwise `disabledPlugins` excludes. A third-party jar without this file is treated as a drop-in and
always loaded. Keep this file in sync with the service file.

### `META-INF/weaver-girl-plugin.properties`

```properties
plugin.name=weaver-girl-plugin-demo
plugin.version=1.0.0-SNAPSHOT
plugin.apiVersion=1.0.0
plugin.minimumAgentVersion=1.0.0
plugin.exports=com.example.weaverplugin.service
```

`plugin.apiVersion` / `plugin.minimumAgentVersion` are checked by `PluginCompatibilityChecker`;
`plugin.exports` is read by the class loader to expose packages to dependent plugins. The full key
list is in [01-plugin-contract.md](01-plugin-contract.md#metadata-file-in-full).

## The two things not to bundle

- **Do not bundle `weaver-girl-api`.** The agent supplies it parent-first; a second copy defeats
  delegation.
- **Do not bundle `weaver-girl-core`, Byte Buddy, ASM, or repackaged agent classes.** `PluginVerifier`
  refuses a jar that carries a `com.github.cc11001100.weavergirl.core` / `com.github.cc11001100.weavergirl.api`
  class, so a product that repackaged the agent jar fails loudly instead of running on a split copy.

## Deploying beside the agent

```
plugins/
  weaver-girl-plugin-demo-1.0.0-SNAPSHOT.jar
  lib/
    my-own-dep-1.0.0.jar                 # every plugin may use it
    weaver-girl-plugin-demo/             # private to this plugin (wins on a name clash)
      guava-31.0.jar
```

`lib/<plugin-name>/` is private to that plugin's class loader (the name is the jar name without the
version); `lib/` is shared by every plugin. This is how a product ships a compiled-in dependency the
application does not have, without putting it on the application class path where it could conflict.
Inside one plugin jar the plugin's own copy wins over `lib/` on a fully-qualified class name; the scan
logs the duplicate.

If a dependency really is missing, the load failure names the class:

```
Failed to load plugin demo: missing dependency com.google.common.base.Preconditions
  — add it to the plugin's lib/ directory, or bundle/relocate it in the plugin jar
```

## Scanning, watching, reloading

- **Boot** — the `plugins/` directory is scanned while the agent boots, **before** the transformer is
  installed. Classes the application loads afterwards are woven on first load.
- **Watching** — the directory is watched afterwards:
  - a jar **copied in** while the process runs is loaded once the copy has finished;
  - a jar **deleted** unloads the plugin it contributed, interceptors included;
  - a jar **overwritten in place** is reloaded: the previous version's plugins are unloaded, the new
    version loaded;
  - a jar whose content has not changed is not loaded again (content fingerprint, not mtime).
- **Already-loaded classes** are retransformed by the engine on a plugin added/replaced/removed at
  runtime, so a change applies to them too.

## Unload and enable/disable

- **Disabling** a plugin keeps its instance and unregisters its interceptors; enabling re-registers them.
- **Unloading** destroys it and withdraws everything registered through its context: services,
  observers, sinks, processors, health checks, exporters, transformers. Raw registrations made on the
  static registries are the plugin's own to remove in `destroy()`.
- A plugin that `requires()` an unloaded plugin is unloaded too, and then any plugin that required one
  that required it.

## Maven packaging

The pom builds one plain jar (no shade). If a product must ship a compiled-in library, prefer the
`lib/<plugin>/` layout over shading it into the plugin jar: shading tends to produce the "same FQN
twice" clash the scanner warns about, and a move to a newer version of the library means rebuilding
the whole plugin.

```xml
<dependency>
  <groupId>io.github.cc11001100</groupId>
  <artifactId>weaver-girl-api</artifactId>
  <version>${weaver-girl.version}</version>
  <scope>provided</scope>          <!-- exactly this -->
</dependency>
<dependency>
  <groupId>io.github.cc11001100</groupId>
  <artifactId>weaver-girl-annotation</artifactId>
  <version>${weaver-girl.version}</version>
  <scope>provided</scope>          <!-- only if you use @WeaveClass aspects -->
</dependency>
<dependency>
  <groupId>io.github.cc11001100</groupId>
  <artifactId>weaver-girl-testkit</artifactId>
  <version>${weaver-girl.version}</version>
  <scope>test</scope>              <!-- exactly this -->
</dependency>
<dependency>
  <groupId>io.github.cc11001100</groupId>
  <artifactId>weaver-girl-core</artifactId>
  <version>${weaver-girl.version}</version>
  <scope>test</scope>              <!-- only for TaintPropagationTest; never main -->
</dependency>
```

Until `1.0.0` is on Maven Central, `./mvnw -DskipTests install` in the core repository publishes the
snapshot this project resolves. CI does the same against the core's `main`.

## Renaming the template

1. `pom.xml` groupId/artifactId.
2. Java package.
3. `DemoPlugin.NAME` and every other `name()`.
4. `META-INF/services/...WeaverPlugin`, `META-INF/weavergirl-capabilities`,
   `META-INF/weaver-girl-plugin.properties`.
5. `server-url.txt` if any, CI branch names if any.
