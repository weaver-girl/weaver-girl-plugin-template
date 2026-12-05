# 03 — Interceptors and join points

The interceptor registry is the primary way a plugin affects a program. This page lists every join
point, the exact API shape for each, and **what the engine can and cannot do at each one**. Most "the
hook does not fire" or "the hook fired on the wrong thing" reports are answered here.

Code: `DemoPlugin` (method), `DemoJoinPointPlugin` (field/catch/constructor/static-init/skip),
`DemoRawDefinitionPlugin` (hand-built definitions and parsed pointcuts).

## The model

An `InterceptorDefinition` binds a `Pointcut` (where) to an `Interceptor` (what):

```java
new InterceptorDefinition(name, pointcut, interceptor, priority, adviceMode);
```

The fluent builder on `AbstractPlugin` produces the definition for you and sets the advice mode to the
matching shape. Use the builder unless you need a shape it does not expose (constructor, static init)
or you build definitions dynamically.

| Concept | Type | What it means |
| --- | --- | --- |
| where (class) | `ClassMatcher` | exact name, regex, annotation, superclass, interface |
| where (method) | `MethodMatcher` | exact name, regex, annotation, signature, constructor, field accessor, argument annotation |
| where (field) | `FieldMatcher` | name, regex, type, annotation, get/set |
| advice shape | `InterceptorDefinition.AdviceMode` | `STANDARD`, `ARGUMENT_REWRITE`, `FIELD`, `CATCH`, `STATIC_INIT` |
| action | `Interceptor` / `FieldInterceptor` / `CatchInterceptor` | callbacks |

Registration replaces by name: two definitions with the same name collapse into the last one. The
builder derives a name from plugin+class+method; give each explicit `name(...)` when more than one
definition targets the same join point.

Priority: lower runs first. Within equal priority, registration order.

## Method join point

```java
registry.register(
    intercept("com.example.Service")            // or interceptClassPattern(regex)
        .method("process")                      // or methodPattern(regex) / methodAnnotated(FQN) / anyMethod()
        .name("my-hook")
        .before(inv -> ...)
        .after(inv -> ...)
        .onException(inv -> ...)
        .build());
```

`MethodInvocation` carries everything a callback needs:

| Need | Member |
| --- | --- |
| target class / method / descriptor | `getTargetClass`, `getMethodName`, `getMethodDescriptor`, `getMethod` |
| receiver | `getTarget`, `setTarget` |
| arguments | `getArguments`, `getArgumentCount`, `getArgument(i)`, `setArgument(i, v)`, `getParameterTypes` |
| return value | `getReturnValue`, `setReturnValue(v)`, `getReturnType`, `isReturnOverridden` |
| failure | `getThrowable`, `hasException`, `suppressException`, `isExceptionSuppressed` |
| skip the body | `skipMethod`, `setSkipMethod`, `isSkipped` |
| around-chain | `proceed`, `isProceedCalled`, `getProceedDepth`, `isProceedable` |
| per-call attachments | `setAttachment`, `getAttachment`, `removeAttachment`, `drainAttachments`, `restoreAttachments` |
| caller (opt-in) | `getCallerClass`, `getCallerMethodName`, `getCallerLineNumber`, `hasCaller` |
| return snapshot (opt-in) | `getReturnSnapshot` |

The three callback forms differ, and picking the wrong one is a common bug:

```java
// Observe (body always runs, no proceed needed). after also runs on exception here.
.around(beforeCb, afterCb)

// Full around: you must call proceed() or the body is skipped. One definition, all three exit hooks:
.around(aroundCb, onSuccessCb, onFailureCb)     // circuit-breaker / cache shape

// Around alone (must call proceed() to run the body):
.around(aroundCb)
```

`before` + `around(aroundCb)` on the same builder runs `before` at entry, then `aroundCb`.

### Skip the body and answer yourself

```java
.before(inv -> {
  if (cached(inv.getArgument(0))) {
    inv.skipMethod();
    inv.setReturnValue(cachedValue);
  }
})
```

`DemoJoinPointPlugin.answerPreviewFromCache` does this through `around(cb)` without `proceed()`.

### Suppress an exception

```java
.onException(inv -> {
  inv.suppressException();
  inv.setReturnValue(fallback);
})
```

### Call-site tracking (opt-in, costs a stack walk)

```java
intercept("com.example.Audit").method("record")
    .trackCallSite(true)                        // populates inv.getCallerClass()/getCallerMethodName()
    .before(inv -> recordCaller(inv.getCallerClass(), inv.getCallerMethodName()))
    .build();
```

Off by default: capturing the caller walks the stack on **every** invocation (roughly 1 µs on a
current JVM), which dwarfs the interception itself. Only the definition that reads the caller pays.

### Argument rewriting — `AdviceMode.ARGUMENT_REWRITE`

`setArgument(i, v)` on a `STANDARD` advice does not write back to the target method's parameter slots.
To replace an argument in place the definition must use `ARGUMENT_REWRITE` (Byte Buddy binds the first
eight arguments writably). This is skipped for bootstrap-loaded classes (Byte Buddy cannot bind an
argument there). The async-context-propagation runtime plugin uses it to wrap `Runnable`/`Callable`
arguments.

## Field join point

```java
registry.register(
    interceptField("com.example.User", "password")
        .onGet((inv, value) -> inv.setReturnValue("***"))     // replace what the reader sees
        .onSet((inv, target, value) -> {
          if (bad(value)) inv.skipWrite();                    // reject the write
          else inv.setWriteValue(mask(value));                // or change what is stored
        })
        .build());

// every field of a type, not one name:
interceptField("com.example.User", FieldMatcher.byType("java.lang.String"))
    .onGet((inv, value) -> record(inv.getFieldName()))
    .build();
```

`FieldInvocation` carries `getFieldName`, `getFieldTypeName`, `getTarget`, `isStatic`,
`getReturnValue`/`setReturnValue`, `getWriteValue`/`setWriteValue`, `skipWrite`/`isWriteSkipped`,
and attachments.

### Limits (engine, not bugs)

- Only **accessor methods** are seen: `getX()`, `isX()`, `setX()`, and the JDK `access$X` bridges. A
  direct `getfield`/`putfield` inside another method is invisible. This is why `OrderService` exposes
  `getOwner`/`setOwner` rather than a bare field read — a raw field access would not be intercepted.
- A write of `null` cannot be told apart from a read.
- To see a direct field access, weave the declaring class's methods (method interception) or use the
  instrumentation escape hatch.

`DemoJoinPointPlugin` masks the read and rejects a blank write; `DemoJoinPointPluginTest` proves both.

## Catch join point

```java
registry.register(
    interceptCatch("com.example.Job", "java.lang.IllegalStateException")
        .onCatch(inv -> inv.setCatchReturnValue("degraded"))   // swallow + return a value
        // or inv.setCaughtException(other)                    // rethrow a replacement
        // or inv.suppressCatch()                               // swallow, return default
        .build());
```

`CatchInvocation`: `getTargetClass`, `getMethodName`, `getCaughtException`, `setCaughtException`,
`getReplacementException`, `isExceptionOverridden`, `setCatchReturnValue`, `isReturnOverridden`,
`suppressCatch`, `isCatchSuppressed`, attachments.

### Limit

The catch advice fires when the **method exits with the exception**, not when a particular `catch` block
is entered (the JVM has no bytecode hook for "entered the catch block"). For "does this method throw X",
that is exactly what you want; for block-level behaviour it is not. Subclasses of the named exception
match too.

`DemoJoinPointPlugin.recoverFromCancel` answers `OrderService.cancelOrder` without it throwing.

## Constructor join point

The builder selects methods by name and does not expose constructors, so this is a raw definition:

```java
registry.register(new InterceptorDefinition(
    "ctor-hook",
    new Pointcut(ClassMatcher.byName("com.example.Foo"), MethodMatcher.byConstructor("java.lang.String")),
    new Interceptor() {
      public void before(MethodInvocation inv) { note(inv.getArgument(0)); }
      public void after(MethodInvocation inv)   { note(inv.getTarget()); }      // the constructed object
    },
    0));
```

`MethodMatcher.byConstructor()` matches any constructor; `byConstructor("java.lang.String,int")` matches
that signature; `byConstructor("")` matches the no-arg constructor.

### Limits

- `skipMethod()` is **ignored**: the constructor body runs (the JVM cannot produce an uninitialized
  object).
- `onException()` is **not invoked**: Byte Buddy cannot wrap a constructor body in an exception-exit
  binding (the `super()` call cannot be inside a try block).
- `getMethod()` is null and `getParameterTypes()` is empty; take the types from your own matcher.
- `after` sees the constructed instance through `getTarget()`.

## Static initializer join point

```java
registry.register(new InterceptorDefinition(
    "clinit-hook",
    new Pointcut(ClassMatcher.byName("com.example.Constants"), MethodMatcher.byName("<clinit>")),
    watcher,
    0,
    InterceptorDefinition.AdviceMode.STATIC_INIT));      // required: binds @Advice.Origin Class only
```

### Limits

- One invocation per class per JVM. It cannot be skipped, and it cannot change what happened.
- `intercept("...").anyMethod()` does **not** select `<clinit>`; it maps to `isMethod()`, which excludes
  it. Use the raw definition above or the annotation API's `@OnStaticInit`.

## Introductions (mixins)

An introduction makes a class implement an interface it never declared. No interceptor can do this —
the interface list is class shape, not method body.

```java
IntroductionRegistrar registrar = IntroductionRegistrarHolder.get();     // null when no engine published one
if (registrar != null) {
  registrar.register(new IntroductionDefinition(
      "printable", ClassMatcher.byName("com.example.Order"), Printable.class, new PrintableDelegate()));
}
```

- The interface must live where both the application and the plugin see the same `Class` (the
  application's own jar, or the shared API). This template ships the interface (`demo/Printable`) inside
  the plugin jar for the demo; at runtime the woven class resolves it through the plugin's loader.
- The delegate answers the added methods. Declare the target as an extra first parameter
  (`String render(Object self)`) so the delegate can read the real object. The engine matches that
  parameter structurally; declaring it `Object` is the loader-safe choice when the interface class is not
  shared.
- Introductions are registered in `init`, not `registerInterceptors`.
- A class already loaded when the introduction is installed gets no introduction on some JVMs
  (changing an interface list is a shape change, which retransformation forbids). Prefer method hooks
  where they suffice; treat introductions as the escape hatch.

`DemoIntroductionPlugin` + `demo/Printable`; `DemoApplication` prints `render -> printable(OrderService)`.

## Multiple interceptors on one method

They run in priority order. For a decision hook and an outcome hook on the same method, use one
definition with the three-callback `around(aroundCb, onSuccessCb, onFailureCb)` — registering them as
separate definitions weaves the advice into the method once per definition.

## Registry at runtime

`context.getRegistry()` is the live registry. `register`, `unregister(name)`, `getInterceptorsForClass`,
`getAllDefinitions`, `clear` are available. A definition registered after startup reaches classes
loaded afterwards; retransformation of already-loaded classes is the engine's job on reload.

## The instrumentation escape hatch

When the declarative registry cannot express the bytecode you need (your own `ClassFileTransformer`,
lambda metafactories, a vendor's generated proxies, retransformation the engine does not do):

```java
@Override
public void init(PluginContext context) {
  if (context.getInstrumentation() == null) {
    context.getLogger().warn("no instrumentation handle on this host; not weaving");
    return;
  }
  InstrumentationHandle.Retransformation handle =
      context.registerTransformer((loader, className, redefined, domain, bytes) -> {
        // Return null to decline; never throw (the JVM disables a transformer that throws).
        return myRewrite(bytes);
      });
  handle.retransform(SomeLoadedClass.class);    // optional: apply to already-loaded classes
}
```

Rules (from `InstrumentationHandle`):

- Never weave the agent's own classes (`com.github.cc11001100.weavergirl.*`, shaded Byte Buddy, ASM).
- Be idempotent and fast; return the original bytes for anything you do not own.
- A transformer added to the raw `Instrumentation` must be removed in `destroy()`; the handle the context
  returns is withdrawn for you.
- Do not change a class's shape in a retransform (no new fields or methods) — the JVM refuses it.
- **Experimental** in the base's own wording: prefer the pointcut API wherever it can express the need.
