# 11 — For agents: invariants, checklist, and how to prove your work

This page is the working contract for a coding agent editing this repository or writing a plugin
elsewhere from it. `AGENTS.md` at the root is the one-screen version; this is the detail.

## Invariants (violating any of these breaks the plugin)

1. **Dependency shape.** `weaver-girl-api` and `weaver-girl-annotation` are `provided`;
   `weaver-girl-testkit` is `test`. `weaver-girl-core` and `byte-buddy-agent` may appear **only at
   test scope**, and only for `TaintPropagationTest`, which mirrors the runtime taint capability so the
   JDK propagation half is covered. Never bundle API/annotation/core/ByteBuddy/ASM classes.
   `PluginJarContractTest` fails the build if any **main-scope** source references core or weave.
2. **Contract version.** `plugin.apiVersion` == `WeaverPlugin.API_VERSION` (`1.0.0`). A newer value
   refuses the jar.
3. **META-INF sync.** A plugin class in the service file should also appear (by `name()`) in
   `weavergirl-capabilities`, so `disabledPlugins`/`enabledPlugins` match it.
4. **`init` is side-effect free.** It runs even when disabled. Threads/sockets belong after the
   activation check (or in `registerInterceptors`) and must be stopped in `destroy`.
5. **Register extensions through the context.** Only the context withdraws them on unload.
6. **No mutable interceptor state** without a thread-safe mechanism; callbacks must not throw.
7. **Names, not imports.** Target application classes by string.
8. **Field hooks see accessors only; constructors cannot be skipped or see exceptions; `<clinit>` runs
   once.** Do not write code that promises otherwise.
9. **`anyMethod()` for "all methods"**, not `.*` (which matches `<init>` and can fail the transform).
10. **Test order.** `install` before `weave`; `weave` fails when nothing matched.

## Adding a new example plugin

1. Put the application class it targets in `demo/` (or reuse one), with the accessor naming a field
   hook needs.
2. Write the plugin in `com.example.weaverplugin` or `observability/`.
3. Add its class to `META-INF/services/...WeaverPlugin` and its `name()` to
   `META-INF/weavergirl-capabilities`.
4. Add a test that proves the behaviour (harness if it weaves, recording context if it does not).
5. If the behaviour is visible in the demo, call it from `DemoApplication`.
6. Add a row to the `README.md` table and a section to the matching `docs/`.
7. Run `mvn -B verify` and the end-to-end run.

## Removing an example

Delete the plugin, its service line, its capabilities line, its test, its `docs/` section, and its
`README.md` row together. A lingering services line makes the agent try to load a class that is gone;
a lingering capabilities line makes `disabledPlugins` exclude a plugin that does not exist.

## Where a claim should live

- A behaviour a caller depends on → a guide (`docs/01`–`docs/07`) with the reason.
- An exact signature → generated into `docs/08-api-reference.md` (never hand-edited).
- A limit → the guide for that join point, stated as a limit with "why / what to do instead".
- A recipe → `docs/12-recipes.md`.

## Verification commands

```bash
mvn -B verify                                                            # compile + tests
python3 tools/generate_api_reference.py                                  # regenerate the index
git diff --exit-code docs/08-api-reference.md                            # fail if stale
```

The end-to-end run (build the jar, copy to `plugins/`, start `DemoApplication` under the agent) is in
[04](04-testing.md#end-to-end-run-under-the-agent). Keep at least one per release.

## Reading the code without reading every file

- Lifecycle and context: `DemoPlugin`.
- Join points, in one file: `DemoJoinPointPlugin`.
- Every binding shape: `DemoRawDefinitionPlugin` and `DemoIntroductionPlugin`.
- Services: `DemoServicePlugin` and `DemoClockConsumerPlugin`.
- Extension points: `observability/` (three files, one per family).
- Taint: `DemoTaintPlugin`; its JDK propagation half: `TaintPropagationTest`.
- Context propagation: `DemoContextPlugin`.
- Health, sampling, class-presence, trace headers: `DemoGovernancePlugin`.
- Tests: `src/test` — each test name states what it proves.

## Common agent failure modes in this repo

- Editing `docs/08-api-reference.md` by hand instead of regenerating it.
- Adding `weaver-girl-core` to make one symbol compile; the symbol is internal and not a contract.
- Using `.method(".*")` for "all methods"; that lands `<init>` and fails the whole class transform.
- Reading config in `registerInterceptors` instead of `init` (the config is available in both, but
  starting a resource there means it starts even when the plugin is never disabled).
- Forgetting to add a new plugin to `weavergirl-capabilities`, then wondering why `disabledPlugins` did
  not exclude it.
- Importing an application class into the plugin instead of naming it; the child-first loader does not
  share that `Class`.

## A checklist before declaring done

- [ ] `mvn -B verify` green.
- [ ] `docs/08-api-reference.md` regenerated and unchanged in git.
- [ ] Every new plugin listed in both META-INF files.
- [ ] Every new example has a test that asserts a real effect (not a no-op).
- [ ] Every claim added to `docs/` is true of the code; a limit is stated as a limit.
- [ ] The end-to-end run still produces the expected lines.
