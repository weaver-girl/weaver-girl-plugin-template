# weaver-girl-api and weaver-girl-annotation — full signature reference

Generated from `weaver-girl-api-1.0.0-SNAPSHOT.jar` and `weaver-girl-annotation-1.0.0-SNAPSHOT.jar`
by `tools/generate_api_reference.py`.
Do not edit by hand: re-run the script after changing `weaver-girl.version` in `pom.xml`.

This page is the exhaustive index of the plugin contract: every public type in
`weaver-girl-api` (and the separate `weaver-girl-annotation` module), with every public member
exactly as the compiler sees it. The package guides (`docs/01-plugin-contract.md` through
`docs/07-taint-iast.md`) say what the members *mean* and which ones to prefer; grep this page
when a guide does not answer the question.

`javap -public` output is used verbatim, so a few generic parameters appear erased
(`java.lang.String` instead of `String`) and nested types print as `Outer$Inner`.

## Packages

| Package | Types |
| --- | --- |
| `com.github.cc11001100.weavergirl.api` | 1 |
| `com.github.cc11001100.weavergirl.api.alert` | 5 |
| `com.github.cc11001100.weavergirl.api.annotation` | 2 |
| `com.github.cc11001100.weavergirl.api.circuit` | 3 |
| `com.github.cc11001100.weavergirl.api.config` | 6 |
| `com.github.cc11001100.weavergirl.api.context` | 30 |
| `com.github.cc11001100.weavergirl.api.event` | 9 |
| `com.github.cc11001100.weavergirl.api.exporter` | 2 |
| `com.github.cc11001100.weavergirl.api.http` | 1 |
| `com.github.cc11001100.weavergirl.api.interceptor` | 13 |
| `com.github.cc11001100.weavergirl.api.introduction` | 4 |
| `com.github.cc11001100.weavergirl.api.matcher` | 7 |
| `com.github.cc11001100.weavergirl.api.metrics` | 6 |
| `com.github.cc11001100.weavergirl.api.observability` | 33 |
| `com.github.cc11001100.weavergirl.api.plugin` | 38 |
| `com.github.cc11001100.weavergirl.api.pointcut` | 7 |
| `com.github.cc11001100.weavergirl.api.registry` | 1 |
| `com.github.cc11001100.weavergirl.api.sampling` | 4 |
| `com.github.cc11001100.weavergirl.api.security` | 5 |
| `com.github.cc11001100.weavergirl.api.status` | 3 |
| `com.github.cc11001100.weavergirl.api.taint` | 16 |
| `com.github.cc11001100.weavergirl.api.tenant` | 5 |
| `com.github.cc11001100.weavergirl.api.topology` | 4 |
| `com.github.cc11001100.weavergirl.api.tracing` | 17 |
| `com.github.cc11001100.weavergirl.api.util` | 2 |

## `com.github.cc11001100.weavergirl.api`

### `ValidationUtils`

```java
Compiled from "ValidationUtils.java"
public final class com.github.cc11001100.weavergirl.api.ValidationUtils {
  public static <T> T requireNonNull(T, java.lang.String);
  public static java.lang.String requireNonEmpty(java.lang.String, java.lang.String);
  public static java.lang.String requireNonBlank(java.lang.String, java.lang.String);
  public static int requirePositive(int, java.lang.String);
  public static long requireNonNegative(long, java.lang.String);
  public static int requireInRange(int, int, int, java.lang.String);
}
```

## `com.github.cc11001100.weavergirl.api.alert`

### `alert.AlertChannel`

```java
Compiled from "AlertChannel.java"
public interface com.github.cc11001100.weavergirl.api.alert.AlertChannel {
  public abstract void onAlert(com.github.cc11001100.weavergirl.api.alert.AlertEvent);
}
```

### `alert.AlertEngine`

```java
Compiled from "AlertEngine.java"
public final class com.github.cc11001100.weavergirl.api.alert.AlertEngine {
  public static void addRule(com.github.cc11001100.weavergirl.api.alert.AlertRule);
  public static void removeRule(java.lang.String);
  public static boolean removeRule(com.github.cc11001100.weavergirl.api.alert.AlertRule);
  public static void addChannel(com.github.cc11001100.weavergirl.api.alert.AlertChannel);
  public static void removeChannel(com.github.cc11001100.weavergirl.api.alert.AlertChannel);
  public static java.util.List<com.github.cc11001100.weavergirl.api.alert.AlertEvent> evaluate(java.lang.String, double);
  public static java.util.Collection<com.github.cc11001100.weavergirl.api.alert.AlertRule> getRules();
  public static java.util.Collection<com.github.cc11001100.weavergirl.api.alert.AlertChannel> getChannels();
  public static java.util.List<com.github.cc11001100.weavergirl.api.alert.AlertEvent> getHistory();
  public static void clear();
}
```

### `alert.AlertEvent`

```java
Compiled from "AlertEvent.java"
public class com.github.cc11001100.weavergirl.api.alert.AlertEvent {
  public com.github.cc11001100.weavergirl.api.alert.AlertEvent(long, java.lang.String, java.lang.String, java.lang.String, double, double);
  public long getTimestamp();
  public java.lang.String getRuleName();
  public java.lang.String getSeverity();
  public java.lang.String getMessage();
  public double getActualValue();
  public double getThreshold();
  public java.lang.String toString();
}
```

### `alert.AlertRule`

```java
Compiled from "AlertRule.java"
public class com.github.cc11001100.weavergirl.api.alert.AlertRule {
  public java.lang.String getName();
  public java.lang.String getType();
  public java.lang.String getMetric();
  public java.lang.String getOperator();
  public double getThreshold();
  public long getWindowMs();
  public java.lang.String getSeverity();
  public java.lang.String getMessage();
  public boolean isEnabled();
  public void setEnabled(boolean);
  public boolean evaluate(double);
  public static com.github.cc11001100.weavergirl.api.alert.AlertRule$Builder builder();
  public java.lang.String toString();
}
```

### `alert.AlertRule$Builder`

```java
Compiled from "AlertRule.java"
public class com.github.cc11001100.weavergirl.api.alert.AlertRule$Builder {
  public com.github.cc11001100.weavergirl.api.alert.AlertRule$Builder();
  public com.github.cc11001100.weavergirl.api.alert.AlertRule$Builder name(java.lang.String);
  public com.github.cc11001100.weavergirl.api.alert.AlertRule$Builder type(java.lang.String);
  public com.github.cc11001100.weavergirl.api.alert.AlertRule$Builder metric(java.lang.String);
  public com.github.cc11001100.weavergirl.api.alert.AlertRule$Builder operator(java.lang.String);
  public com.github.cc11001100.weavergirl.api.alert.AlertRule$Builder threshold(double);
  public com.github.cc11001100.weavergirl.api.alert.AlertRule$Builder windowMs(long);
  public com.github.cc11001100.weavergirl.api.alert.AlertRule$Builder severity(java.lang.String);
  public com.github.cc11001100.weavergirl.api.alert.AlertRule$Builder message(java.lang.String);
  public com.github.cc11001100.weavergirl.api.alert.AlertRule$Builder enabled(boolean);
  public com.github.cc11001100.weavergirl.api.alert.AlertRule build();
}
```

## `com.github.cc11001100.weavergirl.api.annotation`

### `annotation.AnnotationHandler`

```java
Compiled from "AnnotationHandler.java"
public interface com.github.cc11001100.weavergirl.api.annotation.AnnotationHandler {
  public abstract java.lang.Class<? extends java.lang.annotation.Annotation> supportedAnnotation();
  public abstract void handle(java.lang.reflect.AnnotatedElement, java.lang.Object, com.github.cc11001100.weavergirl.api.registry.InterceptorRegistry);
}
```

### `annotation.AnnotationHandlerRegistry`

```java
Compiled from "AnnotationHandlerRegistry.java"
public final class com.github.cc11001100.weavergirl.api.annotation.AnnotationHandlerRegistry {
  public static com.github.cc11001100.weavergirl.api.annotation.AnnotationHandlerRegistry getInstance();
  public void register(com.github.cc11001100.weavergirl.api.annotation.AnnotationHandler);
  public boolean unregister(java.lang.String);
  public boolean hasHandler(java.lang.Class<? extends java.lang.annotation.Annotation>);
  public java.util.Set<java.lang.String> getRegisteredAnnotations();
  public com.github.cc11001100.weavergirl.api.annotation.AnnotationHandler getHandler(java.lang.String);
  public void clear();
  public void handleAnnotations(java.lang.reflect.AnnotatedElement, java.lang.Object, com.github.cc11001100.weavergirl.api.registry.InterceptorRegistry);
}
```

## `com.github.cc11001100.weavergirl.api.circuit`

### `circuit.CircuitBreakerRegistry`

```java
Compiled from "CircuitBreakerRegistry.java"
public final class com.github.cc11001100.weavergirl.api.circuit.CircuitBreakerRegistry {
  public static void setProvider(com.github.cc11001100.weavergirl.api.circuit.CircuitBreakerRegistry$Provider);
  public static java.util.List<? extends com.github.cc11001100.weavergirl.api.circuit.CircuitBreakerView> snapshots();
}
```

### `circuit.CircuitBreakerView`

```java
Compiled from "CircuitBreakerView.java"
public interface com.github.cc11001100.weavergirl.api.circuit.CircuitBreakerView {
  public abstract java.lang.String getInterceptorName();
  public abstract boolean isOpen();
  public abstract int getConsecutiveFailures();
  public abstract int getConsecutiveSlow();
  public abstract long getTimesTripped();
}
```

### `circuit.CircuitBreakerRegistry$Provider`

```java
Compiled from "CircuitBreakerRegistry.java"
public interface com.github.cc11001100.weavergirl.api.circuit.CircuitBreakerRegistry$Provider {
  public abstract java.util.List<? extends com.github.cc11001100.weavergirl.api.circuit.CircuitBreakerView> snapshots();
}
```

## `com.github.cc11001100.weavergirl.api.config`

### `config.ConfigChangeEvent`

```java
Compiled from "ConfigChangeEvent.java"
public class com.github.cc11001100.weavergirl.api.config.ConfigChangeEvent {
  public com.github.cc11001100.weavergirl.api.config.ConfigChangeEvent(java.lang.String, java.lang.String, java.lang.String, java.lang.String);
  public java.lang.String getKey();
  public java.lang.String getOldValue();
  public java.lang.String getNewValue();
  public java.lang.String getSource();
  public long getTimestamp();
  public boolean isRemoval();
  public boolean isCreation();
  public java.lang.String toString();
}
```

### `config.ConfigChangeListener`

```java
Compiled from "ConfigChangeListener.java"
public interface com.github.cc11001100.weavergirl.api.config.ConfigChangeListener {
  public abstract void onConfigChange(com.github.cc11001100.weavergirl.api.config.ConfigChangeEvent);
}
```

### `config.ConfigSnapshot`

```java
Compiled from "ConfigSnapshot.java"
public class com.github.cc11001100.weavergirl.api.config.ConfigSnapshot {
  public com.github.cc11001100.weavergirl.api.config.ConfigSnapshot(long, long, java.util.Map<java.lang.String, java.lang.String>, java.lang.String);
  public long getVersion();
  public long getTimestamp();
  public java.util.Map<java.lang.String, java.lang.String> getConfig();
  public java.lang.String getDescription();
  public java.lang.String get(java.lang.String);
  public int size();
  public java.lang.String toString();
}
```

### `config.DynamicConfigManager`

```java
Compiled from "DynamicConfigManager.java"
public interface com.github.cc11001100.weavergirl.api.config.DynamicConfigManager {
  public static com.github.cc11001100.weavergirl.api.config.DynamicConfigManager getInstance();
  public abstract java.lang.String get(java.lang.String);
  public abstract java.lang.String get(java.lang.String, java.lang.String);
  public abstract java.util.Map<java.lang.String, java.lang.String> getAll();
  public abstract void set(java.lang.String, java.lang.String, java.lang.String);
  public abstract void remove(java.lang.String, java.lang.String);
  public abstract void setAll(java.util.Map<java.lang.String, java.lang.String>, java.lang.String);
  public abstract void addListener(com.github.cc11001100.weavergirl.api.config.ConfigChangeListener);
  public abstract void addListener(java.lang.String, com.github.cc11001100.weavergirl.api.config.ConfigChangeListener);
  public abstract void removeListener(com.github.cc11001100.weavergirl.api.config.ConfigChangeListener);
  public abstract java.util.List<com.github.cc11001100.weavergirl.api.config.ConfigChangeListener> getListeners();
  public abstract com.github.cc11001100.weavergirl.api.config.ConfigSnapshot snapshot(java.lang.String);
  public abstract java.util.List<com.github.cc11001100.weavergirl.api.config.ConfigSnapshot> getSnapshots();
  public abstract boolean rollback(long);
  public abstract boolean rollbackLast();
  public abstract java.util.List<com.github.cc11001100.weavergirl.api.config.ConfigChangeEvent> getAuditLog();
  public abstract java.util.List<com.github.cc11001100.weavergirl.api.config.ConfigChangeEvent> getAuditLog(java.lang.String);
  public abstract void loadFromSource(java.util.Map<java.lang.String, java.lang.String>, java.lang.String);
  public abstract void shutdown();
}
```

### `config.DynamicConfigManagerHolder`

```java
Compiled from "DynamicConfigManagerHolder.java"
public final class com.github.cc11001100.weavergirl.api.config.DynamicConfigManagerHolder {
  public static com.github.cc11001100.weavergirl.api.config.DynamicConfigManager getInstance();
  public static void setInstance(com.github.cc11001100.weavergirl.api.config.DynamicConfigManager);
}
```

### `config.PerformanceSwitches`

```java
Compiled from "PerformanceSwitches.java"
public final class com.github.cc11001100.weavergirl.api.config.PerformanceSwitches {
  public static final java.lang.String TELEMETRY;
  public static final java.lang.String RETURN_SNAPSHOT;
  public static final java.lang.String MDC_BRIDGE;
  public static final java.lang.String PLUGIN_METRICS;
  public static final java.lang.String CIRCUIT_BREAKER;
  public static boolean isTelemetryEnabled();
  public static boolean isReturnSnapshotEnabled();
  public static boolean isMdcBridgeEnabled();
  public static boolean isPluginMetricsEnabled();
  public static boolean isCircuitBreakerEnabled();
  public static boolean setEnabled(java.lang.String, boolean);
  public static void applyFrom(java.util.Map<java.lang.String, java.lang.String>);
  public static boolean isKnownKey(java.lang.String);
  public static java.util.Map<java.lang.String, java.lang.Boolean> snapshot();
  public static void reloadFromSystemPropertiesForTest();
  public static void resetForTest();
}
```

## `com.github.cc11001100.weavergirl.api.context`

### `context.ContextCallable`

```java
Compiled from "ContextCallable.java"
public class com.github.cc11001100.weavergirl.api.context.ContextCallable<V> implements java.util.concurrent.Callable<V> {
  public com.github.cc11001100.weavergirl.api.context.ContextCallable(java.util.concurrent.Callable<V>);
  public com.github.cc11001100.weavergirl.api.context.ContextCallable(java.util.concurrent.Callable<V>, com.github.cc11001100.weavergirl.api.context.ContextSnapshot);
  public V call() throws java.lang.Exception;
}
```

### `context.ContextCompletableFuture`

```java
Compiled from "ContextCompletableFuture.java"
public final class com.github.cc11001100.weavergirl.api.context.ContextCompletableFuture {
  public static <U> java.util.concurrent.CompletableFuture<U> supplyAsync(java.util.function.Supplier<U>);
  public static <U> java.util.concurrent.CompletableFuture<U> supplyAsync(java.util.function.Supplier<U>, java.util.concurrent.Executor);
  public static java.util.concurrent.CompletableFuture<java.lang.Void> runAsync(java.lang.Runnable);
  public static java.util.concurrent.CompletableFuture<java.lang.Void> runAsync(java.lang.Runnable, java.util.concurrent.Executor);
  public static <T, U> java.util.concurrent.CompletableFuture<U> thenApply(java.util.concurrent.CompletableFuture<T>, java.util.function.Function<? super T, ? extends U>);
  public static <T, U> java.util.concurrent.CompletableFuture<U> thenApplyAsync(java.util.concurrent.CompletableFuture<T>, java.util.function.Function<? super T, ? extends U>, java.util.concurrent.Executor);
  public static <T> java.util.concurrent.CompletableFuture<java.lang.Void> thenAccept(java.util.concurrent.CompletableFuture<T>, java.util.function.Consumer<? super T>);
  public static <T> java.util.concurrent.CompletableFuture<java.lang.Void> thenAcceptAsync(java.util.concurrent.CompletableFuture<T>, java.util.function.Consumer<? super T>, java.util.concurrent.Executor);
  public static java.util.concurrent.CompletableFuture<java.lang.Void> thenRun(java.util.concurrent.CompletableFuture<?>, java.lang.Runnable);
  public static java.util.concurrent.CompletableFuture<java.lang.Void> thenRunAsync(java.util.concurrent.CompletableFuture<?>, java.lang.Runnable, java.util.concurrent.Executor);
  public static <T, U> java.util.concurrent.CompletableFuture<U> thenCompose(java.util.concurrent.CompletableFuture<T>, java.util.function.Function<? super T, ? extends java.util.concurrent.CompletableFuture<U>>);
  public static <T, U> java.util.concurrent.CompletableFuture<U> thenComposeAsync(java.util.concurrent.CompletableFuture<T>, java.util.function.Function<? super T, ? extends java.util.concurrent.CompletableFuture<U>>, java.util.concurrent.Executor);
  public static <T> java.util.concurrent.CompletableFuture<T> exceptionallyAsync(java.util.concurrent.CompletableFuture<T>, java.util.function.Function<java.lang.Throwable, ? extends T>, java.util.concurrent.Executor);
  public static <T, U> java.util.concurrent.CompletableFuture<U> handleAsync(java.util.concurrent.CompletableFuture<T>, java.util.function.BiFunction<? super T, java.lang.Throwable, ? extends U>, java.util.concurrent.Executor);
  public static <T> java.util.concurrent.CompletableFuture<T> whenCompleteAsync(java.util.concurrent.CompletableFuture<T>, java.util.function.BiConsumer<? super T, ? super java.lang.Throwable>, java.util.concurrent.Executor);
}
```

### `context.ContextExecutor`

```java
Compiled from "ContextExecutor.java"
public class com.github.cc11001100.weavergirl.api.context.ContextExecutor implements java.util.concurrent.Executor {
  public com.github.cc11001100.weavergirl.api.context.ContextExecutor(java.util.concurrent.Executor);
  public void execute(java.lang.Runnable);
  public java.util.concurrent.Executor getDelegate();
  public static com.github.cc11001100.weavergirl.api.context.ContextExecutor wrap(java.util.concurrent.Executor);
  public static void startVirtualThread(java.lang.Runnable);
}
```

### `context.ContextExecutorService`

```java
Compiled from "ContextExecutorService.java"
public class com.github.cc11001100.weavergirl.api.context.ContextExecutorService extends com.github.cc11001100.weavergirl.api.context.ContextExecutor implements java.util.concurrent.ExecutorService {
  public com.github.cc11001100.weavergirl.api.context.ContextExecutorService(java.util.concurrent.ExecutorService);
  public void shutdown();
  public java.util.List<java.lang.Runnable> shutdownNow();
  public boolean isShutdown();
  public boolean isTerminated();
  public boolean awaitTermination(long, java.util.concurrent.TimeUnit) throws java.lang.InterruptedException;
  public <T> java.util.concurrent.Future<T> submit(java.util.concurrent.Callable<T>);
  public <T> java.util.concurrent.Future<T> submit(java.lang.Runnable, T);
  public java.util.concurrent.Future<?> submit(java.lang.Runnable);
  public <T> java.util.List<java.util.concurrent.Future<T>> invokeAll(java.util.Collection<? extends java.util.concurrent.Callable<T>>) throws java.lang.InterruptedException;
  public <T> java.util.List<java.util.concurrent.Future<T>> invokeAll(java.util.Collection<? extends java.util.concurrent.Callable<T>>, long, java.util.concurrent.TimeUnit) throws java.lang.InterruptedException;
  public <T> T invokeAny(java.util.Collection<? extends java.util.concurrent.Callable<T>>) throws java.lang.InterruptedException, java.util.concurrent.ExecutionException;
  public <T> T invokeAny(java.util.Collection<? extends java.util.concurrent.Callable<T>>, long, java.util.concurrent.TimeUnit) throws java.lang.InterruptedException, java.util.concurrent.ExecutionException, java.util.concurrent.TimeoutException;
  public java.util.concurrent.ExecutorService getDelegate();
  public static com.github.cc11001100.weavergirl.api.context.ContextExecutorService wrap(java.util.concurrent.ExecutorService);
  public java.util.concurrent.Executor getDelegate();
}
```

### `context.ContextPropagator`

```java
Compiled from "ContextPropagator.java"
public interface com.github.cc11001100.weavergirl.api.context.ContextPropagator {
  public abstract java.lang.String name();
  public abstract com.github.cc11001100.weavergirl.api.context.ContextPropagator$Snapshot capture();
  public abstract void restore(com.github.cc11001100.weavergirl.api.context.ContextPropagator$Snapshot);
  public abstract void cleanup(com.github.cc11001100.weavergirl.api.context.ContextPropagator$Snapshot);
  public default int priority();
}
```

### `context.ContextPropagatorRegistry`

```java
Compiled from "ContextPropagatorRegistry.java"
public final class com.github.cc11001100.weavergirl.api.context.ContextPropagatorRegistry {
  public static void register(com.github.cc11001100.weavergirl.api.context.ContextPropagator);
  public static boolean unregister(java.lang.String);
  public static java.util.List<com.github.cc11001100.weavergirl.api.context.ContextPropagator> getAll();
  public static com.github.cc11001100.weavergirl.api.context.ContextPropagator get(java.lang.String);
}
```

### `context.ContextPropagators`

```java
Compiled from "ContextPropagators.java"
public final class com.github.cc11001100.weavergirl.api.context.ContextPropagators {
  public static com.github.cc11001100.weavergirl.api.context.ContextSnapshot capture();
  public static com.github.cc11001100.weavergirl.api.context.ContextScope scope(com.github.cc11001100.weavergirl.api.context.ContextSnapshot);
  public static java.lang.Runnable wrap(java.lang.Runnable);
  public static java.lang.Runnable wrap(java.lang.Runnable, com.github.cc11001100.weavergirl.api.context.ContextSnapshot);
  public static <V> java.util.concurrent.Callable<V> wrap(java.util.concurrent.Callable<V>);
  public static <V> java.util.concurrent.Callable<V> wrap(java.util.concurrent.Callable<V>, com.github.cc11001100.weavergirl.api.context.ContextSnapshot);
  public static <V> java.util.List<java.util.concurrent.Callable<V>> wrapCallables(java.util.Collection<? extends java.util.concurrent.Callable<V>>);
  public static <V> java.util.List<java.util.concurrent.Callable<V>> wrapCallables(java.util.Collection<? extends java.util.concurrent.Callable<V>>, com.github.cc11001100.weavergirl.api.context.ContextSnapshot);
  public static <T, R> java.util.function.Function<T, R> wrap(java.util.function.Function<T, R>);
  public static <T, R> java.util.function.Function<T, R> wrap(java.util.function.Function<T, R>, com.github.cc11001100.weavergirl.api.context.ContextSnapshot);
  public static <T> java.util.function.Consumer<T> wrap(java.util.function.Consumer<T>);
  public static <T> java.util.function.Consumer<T> wrap(java.util.function.Consumer<T>, com.github.cc11001100.weavergirl.api.context.ContextSnapshot);
  public static <T, U, R> java.util.function.BiFunction<T, U, R> wrap(java.util.function.BiFunction<T, U, R>);
  public static <T, U, R> java.util.function.BiFunction<T, U, R> wrap(java.util.function.BiFunction<T, U, R>, com.github.cc11001100.weavergirl.api.context.ContextSnapshot);
  public static <T, U> java.util.function.BiConsumer<T, U> wrap(java.util.function.BiConsumer<T, U>);
  public static <T, U> java.util.function.BiConsumer<T, U> wrap(java.util.function.BiConsumer<T, U>, com.github.cc11001100.weavergirl.api.context.ContextSnapshot);
}
```

### `context.ContextRunnable`

```java
Compiled from "ContextRunnable.java"
public class com.github.cc11001100.weavergirl.api.context.ContextRunnable implements java.lang.Runnable {
  public com.github.cc11001100.weavergirl.api.context.ContextRunnable(java.lang.Runnable);
  public com.github.cc11001100.weavergirl.api.context.ContextRunnable(java.lang.Runnable, com.github.cc11001100.weavergirl.api.context.ContextSnapshot);
  public void run();
}
```

### `context.ContextScheduledExecutorService`

```java
Compiled from "ContextScheduledExecutorService.java"
public class com.github.cc11001100.weavergirl.api.context.ContextScheduledExecutorService extends com.github.cc11001100.weavergirl.api.context.ContextExecutorService implements java.util.concurrent.ScheduledExecutorService {
  public com.github.cc11001100.weavergirl.api.context.ContextScheduledExecutorService(java.util.concurrent.ScheduledExecutorService);
  public java.util.concurrent.ScheduledFuture<?> schedule(java.lang.Runnable, long, java.util.concurrent.TimeUnit);
  public <V> java.util.concurrent.ScheduledFuture<V> schedule(java.util.concurrent.Callable<V>, long, java.util.concurrent.TimeUnit);
  public java.util.concurrent.ScheduledFuture<?> scheduleAtFixedRate(java.lang.Runnable, long, long, java.util.concurrent.TimeUnit);
  public java.util.concurrent.ScheduledFuture<?> scheduleWithFixedDelay(java.lang.Runnable, long, long, java.util.concurrent.TimeUnit);
  public java.util.concurrent.ScheduledExecutorService getDelegate();
  public static com.github.cc11001100.weavergirl.api.context.ContextScheduledExecutorService wrap(java.util.concurrent.ScheduledExecutorService);
  public java.util.concurrent.ExecutorService getDelegate();
  public java.util.concurrent.Executor getDelegate();
}
```

### `context.ContextScope`

```java
Compiled from "ContextScope.java"
public final class com.github.cc11001100.weavergirl.api.context.ContextScope implements java.lang.AutoCloseable {
  public static com.github.cc11001100.weavergirl.api.context.ContextScope activate(com.github.cc11001100.weavergirl.api.context.ContextSnapshot);
  public void close();
}
```

### `context.ContextSnapshot`

```java
Compiled from "ContextSnapshot.java"
public final class com.github.cc11001100.weavergirl.api.context.ContextSnapshot {
  public static com.github.cc11001100.weavergirl.api.context.ContextSnapshot capture();
  public static com.github.cc11001100.weavergirl.api.context.ContextSnapshot empty();
  public static com.github.cc11001100.weavergirl.api.context.ContextSnapshot fromThreadContext(java.util.Map<java.lang.String, java.lang.Object>);
  public java.util.Map<java.lang.String, java.lang.Object> getThreadContext();
  public boolean isEmpty();
  public java.util.Map<java.lang.String, java.lang.Object> values();
  public com.github.cc11001100.weavergirl.api.context.ContextScope activate();
}
```

### `context.GlobalContext`

```java
Compiled from "GlobalContext.java"
public final class com.github.cc11001100.weavergirl.api.context.GlobalContext {
  public static void put(java.lang.String, java.lang.Object);
  public static <T> T get(java.lang.String);
  public static <T> T get(java.lang.String, T);
  public static void remove(java.lang.String);
  public static void clear();
  public static boolean containsKey(java.lang.String);
  public static <T> T computeIfAbsent(java.lang.String, java.util.function.Function<java.lang.String, T>);
  public static java.lang.Object putIfAbsent(java.lang.String, java.lang.Object);
  public static java.lang.Object replace(java.lang.String, java.lang.Object);
  public static boolean replace(java.lang.String, java.lang.Object, java.lang.Object);
  public static java.util.Map<java.lang.String, java.lang.Object> snapshot();
}
```

### `context.MdcAvailability`

```java
Compiled from "MdcAvailability.java"
public final class com.github.cc11001100.weavergirl.api.context.MdcAvailability {
  public static boolean isAvailable();
  public static void put(java.lang.String, java.lang.String);
  public static java.lang.String get(java.lang.String);
  public static void remove(java.lang.String);
  public static void resetForTest();
  public static boolean hasAnyKey(java.lang.String[]);
}
```

### `context.MdcPropagator`

```java
Compiled from "MdcPropagator.java"
public class com.github.cc11001100.weavergirl.api.context.MdcPropagator implements com.github.cc11001100.weavergirl.api.context.ContextPropagator {
  public com.github.cc11001100.weavergirl.api.context.MdcPropagator();
  public java.lang.String name();
  public int priority();
  public com.github.cc11001100.weavergirl.api.context.ContextPropagator$Snapshot capture();
  public void restore(com.github.cc11001100.weavergirl.api.context.ContextPropagator$Snapshot);
  public void cleanup(com.github.cc11001100.weavergirl.api.context.ContextPropagator$Snapshot);
}
```

### `context.TaintContextPropagator`

```java
Compiled from "TaintContextPropagator.java"
public final class com.github.cc11001100.weavergirl.api.context.TaintContextPropagator implements com.github.cc11001100.weavergirl.api.context.ContextPropagator {
  public static final java.lang.String NAME;
  public com.github.cc11001100.weavergirl.api.context.TaintContextPropagator();
  public java.lang.String name();
  public com.github.cc11001100.weavergirl.api.context.ContextPropagator$Snapshot capture();
  public void restore(com.github.cc11001100.weavergirl.api.context.ContextPropagator$Snapshot);
  public void cleanup(com.github.cc11001100.weavergirl.api.context.ContextPropagator$Snapshot);
  public int priority();
}
```

### `context.TenantContextPropagator`

```java
Compiled from "TenantContextPropagator.java"
public class com.github.cc11001100.weavergirl.api.context.TenantContextPropagator implements com.github.cc11001100.weavergirl.api.context.ContextPropagator {
  public com.github.cc11001100.weavergirl.api.context.TenantContextPropagator();
  public java.lang.String name();
  public int priority();
  public com.github.cc11001100.weavergirl.api.context.ContextPropagator$Snapshot capture();
  public void restore(com.github.cc11001100.weavergirl.api.context.ContextPropagator$Snapshot);
  public void cleanup(com.github.cc11001100.weavergirl.api.context.ContextPropagator$Snapshot);
}
```

### `context.ThreadContext`

```java
Compiled from "ThreadContext.java"
public class com.github.cc11001100.weavergirl.api.context.ThreadContext {
  public com.github.cc11001100.weavergirl.api.context.ThreadContext();
  public static void put(java.lang.String, java.lang.Object);
  public static boolean hasAnyBridgeValue();
  public static void putAll(java.util.Map<java.lang.String, java.lang.Object>);
  public static <T> T get(java.lang.String);
  public static <T> T get(java.lang.String, T);
  public static void remove(java.lang.String);
  public static boolean containsKey(java.lang.String);
  public static void clear();
  public static java.util.Map<java.lang.String, java.lang.Object> capture();
  public static void restore(java.util.Map<java.lang.String, java.lang.Object>);
  public static com.github.cc11001100.weavergirl.api.context.ContextSnapshot snapshot();
}
```

### `context.ThreadContextPropagator`

```java
Compiled from "ThreadContextPropagator.java"
public class com.github.cc11001100.weavergirl.api.context.ThreadContextPropagator implements com.github.cc11001100.weavergirl.api.context.ContextPropagator {
  public com.github.cc11001100.weavergirl.api.context.ThreadContextPropagator();
  public java.lang.String name();
  public com.github.cc11001100.weavergirl.api.context.ContextPropagator$Snapshot capture();
  public void restore(com.github.cc11001100.weavergirl.api.context.ContextPropagator$Snapshot);
  public void cleanup(com.github.cc11001100.weavergirl.api.context.ContextPropagator$Snapshot);
  public int priority();
}
```

### `context.TracerPropagator`

```java
Compiled from "TracerPropagator.java"
public class com.github.cc11001100.weavergirl.api.context.TracerPropagator implements com.github.cc11001100.weavergirl.api.context.ContextPropagator {
  public com.github.cc11001100.weavergirl.api.context.TracerPropagator();
  public java.lang.String name();
  public com.github.cc11001100.weavergirl.api.context.ContextPropagator$Snapshot capture();
  public void restore(com.github.cc11001100.weavergirl.api.context.ContextPropagator$Snapshot);
  public void cleanup(com.github.cc11001100.weavergirl.api.context.ContextPropagator$Snapshot);
  public int priority();
}
```

### `context.ContextPropagator$Snapshot`

```java
Compiled from "ContextPropagator.java"
public interface com.github.cc11001100.weavergirl.api.context.ContextPropagator$Snapshot {
}
```

## `com.github.cc11001100.weavergirl.api.event`

### `event.EventTransformerStats`

```java
Compiled from "EventTransformerStats.java"
public final class com.github.cc11001100.weavergirl.api.event.EventTransformerStats {
  public com.github.cc11001100.weavergirl.api.event.EventTransformerStats(java.lang.String, long, long, long);
  public java.lang.String getName();
  public long getProcessed();
  public long getDropped();
  public long getFailures();
}
```

### `event.EventTransformers`

```java
Compiled from "EventTransformers.java"
public final class com.github.cc11001100.weavergirl.api.event.EventTransformers {
  public static void register(com.github.cc11001100.weavergirl.api.event.InterceptorEventTransformer);
  public static void unregister(com.github.cc11001100.weavergirl.api.event.InterceptorEventTransformer);
  public static java.util.List<com.github.cc11001100.weavergirl.api.event.InterceptorEventTransformer> getTransformers();
  public static java.util.Map<java.lang.String, com.github.cc11001100.weavergirl.api.event.EventTransformerStats> getStats();
  public static com.github.cc11001100.weavergirl.api.event.InterceptorEvent transform(com.github.cc11001100.weavergirl.api.event.InterceptorEvent);
  public static void clear();
}
```

### `event.InterceptorEvent`

```java
Compiled from "InterceptorEvent.java"
public class com.github.cc11001100.weavergirl.api.event.InterceptorEvent {
  public static final java.lang.String TRACE_ID;
  public static final java.lang.String SPAN_ID;
  public java.lang.String getType();
  public java.lang.String getPlugin();
  public java.lang.String getClassName();
  public java.lang.String getMethodName();
  public long getTimestamp();
  public long getDurationMs();
  public java.util.Map<java.lang.String, java.lang.String> getAttributes();
  public com.github.cc11001100.weavergirl.api.event.InterceptorEvent withTrace(java.lang.String, java.lang.String);
  public java.util.Map<java.lang.String, java.lang.Object> toMap();
  public static com.github.cc11001100.weavergirl.api.event.InterceptorEvent$Builder builder();
  public com.github.cc11001100.weavergirl.api.event.InterceptorEvent$Builder toBuilder();
}
```

### `event.InterceptorEventListener`

```java
Compiled from "InterceptorEventListener.java"
public interface com.github.cc11001100.weavergirl.api.event.InterceptorEventListener {
  public abstract void onEvent(com.github.cc11001100.weavergirl.api.event.InterceptorEvent);
}
```

### `event.InterceptorEventPublisher`

```java
Compiled from "InterceptorEventPublisher.java"
public class com.github.cc11001100.weavergirl.api.event.InterceptorEventPublisher {
  public static com.github.cc11001100.weavergirl.api.event.InterceptorEventPublisher getInstance();
  public void addListener(com.github.cc11001100.weavergirl.api.event.InterceptorEventListener);
  public void removeListener(com.github.cc11001100.weavergirl.api.event.InterceptorEventListener);
  public java.util.List<com.github.cc11001100.weavergirl.api.event.InterceptorEventListener> getListeners();
  public int getListenerCount();
  public java.util.List<com.github.cc11001100.weavergirl.api.event.InterceptorEvent> getHistory();
  public void clearHistory();
  public void publish(com.github.cc11001100.weavergirl.api.event.InterceptorEvent);
}
```

### `event.InterceptorEventTransformer`

```java
Compiled from "InterceptorEventTransformer.java"
public interface com.github.cc11001100.weavergirl.api.event.InterceptorEventTransformer {
  public abstract java.lang.String name();
  public default int priority();
  public abstract com.github.cc11001100.weavergirl.api.event.InterceptorEvent transform(com.github.cc11001100.weavergirl.api.event.InterceptorEvent);
}
```

### `event.LifecycleEvents`

```java
Compiled from "LifecycleEvents.java"
public final class com.github.cc11001100.weavergirl.api.event.LifecycleEvents {
  public static final java.lang.String PHASE_INIT;
  public static final java.lang.String PHASE_REGISTER_INTERCEPTORS;
  public static final java.lang.String PHASE_DESTROY;
  public static final java.lang.String PHASE_ENABLE;
  public static final java.lang.String PHASE_DISABLE;
  public static final java.lang.String PHASE_UNLOAD;
  public static final java.lang.String PHASE_REGISTER;
  public static final java.lang.String PHASE_UNREGISTER;
  public static final java.lang.String PHASE_CLEAR;
  public static final java.lang.String PHASE_EMERGENCY;
  public static final java.lang.String PHASE_SHUTDOWN;
  public static com.github.cc11001100.weavergirl.api.event.InterceptorEvent registry(java.lang.String, java.lang.String, boolean, java.lang.String);
  public static com.github.cc11001100.weavergirl.api.event.InterceptorEvent plugin(java.lang.String, java.lang.String, boolean, java.lang.String);
}
```

### `event.InterceptorEvent$Builder`

```java
Compiled from "InterceptorEvent.java"
public class com.github.cc11001100.weavergirl.api.event.InterceptorEvent$Builder {
  public com.github.cc11001100.weavergirl.api.event.InterceptorEvent$Builder();
  public com.github.cc11001100.weavergirl.api.event.InterceptorEvent$Builder type(java.lang.String);
  public com.github.cc11001100.weavergirl.api.event.InterceptorEvent$Builder plugin(java.lang.String);
  public com.github.cc11001100.weavergirl.api.event.InterceptorEvent$Builder className(java.lang.String);
  public com.github.cc11001100.weavergirl.api.event.InterceptorEvent$Builder methodName(java.lang.String);
  public com.github.cc11001100.weavergirl.api.event.InterceptorEvent$Builder timestamp(long);
  public com.github.cc11001100.weavergirl.api.event.InterceptorEvent$Builder durationMs(long);
  public com.github.cc11001100.weavergirl.api.event.InterceptorEvent$Builder attribute(java.lang.String, java.lang.String);
  public com.github.cc11001100.weavergirl.api.event.InterceptorEvent build();
}
```

## `com.github.cc11001100.weavergirl.api.exporter`

### `exporter.DataExporter`

```java
Compiled from "DataExporter.java"
public interface com.github.cc11001100.weavergirl.api.exporter.DataExporter {
  public abstract java.lang.String name();
  public abstract void export(com.github.cc11001100.weavergirl.api.event.InterceptorEvent);
  public default void flush();
  public default void init(java.util.Map<java.lang.String, java.lang.String>);
  public default void shutdown();
  public default boolean isHealthy();
}
```

### `exporter.ExporterRegistry`

```java
Compiled from "ExporterRegistry.java"
public final class com.github.cc11001100.weavergirl.api.exporter.ExporterRegistry {
  public static void register(com.github.cc11001100.weavergirl.api.exporter.DataExporter);
  public static void unregister(java.lang.String);
  public static boolean unregister(com.github.cc11001100.weavergirl.api.exporter.DataExporter);
  public static boolean activate(java.lang.String);
  public static void deactivate(java.lang.String);
  public static void exportEvent(com.github.cc11001100.weavergirl.api.event.InterceptorEvent);
  public static com.github.cc11001100.weavergirl.api.exporter.DataExporter get(java.lang.String);
  public static java.util.Set<java.lang.String> getExporterNames();
  public static java.util.List<java.lang.String> getActiveExporterNames();
  public static void initExporter(java.lang.String, java.util.Map<java.lang.String, java.lang.String>);
  public static void flushAll();
  public static void shutdownAll();
  public static java.util.Map<java.lang.String, java.lang.Boolean> getHealthStatus();
}
```

## `com.github.cc11001100.weavergirl.api.http`

### `http.EndpointBinding`

```java
Compiled from "EndpointBinding.java"
public final class com.github.cc11001100.weavergirl.api.http.EndpointBinding {
  public static final java.lang.String DEFAULT_BIND_ADDRESS;
  public static final int DEFAULT_MAX_THREADS;
  public static com.sun.net.httpserver.HttpHandler authenticate(com.sun.net.httpserver.HttpHandler, java.lang.String);
  public static java.lang.String address(java.lang.String);
  public static int maxThreads(java.lang.String);
  public static com.sun.net.httpserver.HttpServer create(java.lang.String, int, int) throws java.io.IOException;
  public static java.util.concurrent.ExecutorService boundedExecutor(int);
  public static boolean authorized(java.lang.String, java.lang.String);
  public static void challenge(com.sun.net.httpserver.HttpExchange) throws java.io.IOException;
}
```

## `com.github.cc11001100.weavergirl.api.interceptor`

### `interceptor.CatchInterceptor`

```java
Compiled from "CatchInterceptor.java"
public interface com.github.cc11001100.weavergirl.api.interceptor.CatchInterceptor {
  public default void onCatch(com.github.cc11001100.weavergirl.api.interceptor.CatchInvocation);
  public abstract com.github.cc11001100.weavergirl.api.pointcut.CatchPointcut[] catchPointcuts();
  public default int getPriority();
}
```

### `interceptor.CatchInvocation`

```java
Compiled from "CatchInvocation.java"
public class com.github.cc11001100.weavergirl.api.interceptor.CatchInvocation {
  public com.github.cc11001100.weavergirl.api.interceptor.CatchInvocation(java.lang.Class<?>, java.lang.String, java.lang.Throwable);
  public void reset(java.lang.Class<?>, java.lang.String, java.lang.Throwable);
  public void clear();
  public void setAttachment(java.lang.String, java.lang.Object);
  public java.lang.Object getAttachment(java.lang.String);
  public <T> T getAttachment(java.lang.String, java.lang.Class<T>);
  public java.lang.Object removeAttachment(java.lang.String);
  public java.lang.Class<?> getTargetClass();
  public java.lang.String getMethodName();
  public java.lang.Throwable getCaughtException();
  public void suppressCatch();
  public boolean isCatchSuppressed();
  public void setCaughtException(java.lang.Throwable);
  public java.lang.Throwable getReplacementException();
  public boolean isExceptionOverridden();
  public void setCatchReturnValue(java.lang.Object);
  public java.lang.Object getCatchReturnValue();
  public boolean isReturnOverridden();
}
```

### `interceptor.FieldInterceptor`

```java
Compiled from "FieldInterceptor.java"
public interface com.github.cc11001100.weavergirl.api.interceptor.FieldInterceptor {
  public default void onFieldGet(com.github.cc11001100.weavergirl.api.interceptor.FieldInvocation, java.lang.Object);
  public default void onFieldSet(com.github.cc11001100.weavergirl.api.interceptor.FieldInvocation, java.lang.Object, java.lang.Object);
  public abstract com.github.cc11001100.weavergirl.api.pointcut.FieldPointcut[] fieldPointcuts();
  public default int getPriority();
}
```

### `interceptor.FieldInvocation`

```java
Compiled from "FieldInvocation.java"
public class com.github.cc11001100.weavergirl.api.interceptor.FieldInvocation {
  public com.github.cc11001100.weavergirl.api.interceptor.FieldInvocation(java.lang.Class<?>, java.lang.String, java.lang.String, java.lang.Object);
  public void reset(java.lang.Class<?>, java.lang.String, java.lang.String, java.lang.Object);
  public void clear();
  public void setAttachment(java.lang.String, java.lang.Object);
  public java.lang.Object getAttachment(java.lang.String);
  public <T> T getAttachment(java.lang.String, java.lang.Class<T>);
  public java.lang.Object removeAttachment(java.lang.String);
  public boolean hasAttachment(java.lang.String);
  public java.lang.Class<?> getTargetClass();
  public java.lang.String getFieldName();
  public java.lang.String getFieldTypeName();
  public java.lang.Object getTarget();
  public boolean isStatic();
  public java.lang.Object getReturnValue();
  public void setReturnValue(java.lang.Object);
  public boolean isReturnOverridden();
  public java.lang.Object getWriteValue();
  public void setWriteValue(java.lang.Object);
  public boolean isWriteOverridden();
  public void skipWrite();
  public boolean isWriteSkipped();
  public void setReturnSnapshot(com.github.cc11001100.weavergirl.api.interceptor.ReturnSnapshot);
  public com.github.cc11001100.weavergirl.api.interceptor.ReturnSnapshot getReturnSnapshot();
}
```

### `interceptor.Interceptor`

```java
Compiled from "Interceptor.java"
public interface com.github.cc11001100.weavergirl.api.interceptor.Interceptor {
  public default void before(com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation);
  public default void after(com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation);
  public default void onException(com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation);
  public default void around(com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation);
  public default boolean hasAround();
  public default void initialize();
  public default void destroy();
  public default void afterFinally(com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation);
}
```

### `interceptor.InterceptorDefinition`

```java
Compiled from "InterceptorDefinition.java"
public class com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition {
  public com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition(java.lang.String, com.github.cc11001100.weavergirl.api.pointcut.Pointcut, com.github.cc11001100.weavergirl.api.interceptor.Interceptor);
  public com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition(java.lang.String, com.github.cc11001100.weavergirl.api.pointcut.Pointcut, com.github.cc11001100.weavergirl.api.interceptor.Interceptor, int);
  public com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition(java.lang.String, com.github.cc11001100.weavergirl.api.pointcut.Pointcut, com.github.cc11001100.weavergirl.api.interceptor.Interceptor, int, com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition$AdviceMode);
  public com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition(java.lang.String, com.github.cc11001100.weavergirl.api.pointcut.Pointcut, com.github.cc11001100.weavergirl.api.interceptor.Interceptor, int, com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition$AdviceMode, boolean);
  public com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition(java.lang.String, com.github.cc11001100.weavergirl.api.pointcut.Pointcut, com.github.cc11001100.weavergirl.api.interceptor.Interceptor, int, com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition$AdviceMode, boolean, com.github.cc11001100.weavergirl.api.matcher.FieldMatcher, java.lang.String);
  public com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition(java.lang.String, com.github.cc11001100.weavergirl.api.pointcut.Pointcut, com.github.cc11001100.weavergirl.api.interceptor.Interceptor, int, com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition$AdviceMode, boolean, com.github.cc11001100.weavergirl.api.matcher.FieldMatcher, java.lang.String, java.lang.String);
  public boolean implementsExitCallbacks();
  public com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition withCallSiteTracking(boolean);
  public boolean isCallSiteTracking();
  public java.lang.String getName();
  public java.lang.Object getOwner();
  public void setOwner(java.lang.Object);
  public java.lang.String getAspectClassName();
  public com.github.cc11001100.weavergirl.api.pointcut.Pointcut getPointcut();
  public com.github.cc11001100.weavergirl.api.interceptor.Interceptor getInterceptor();
  public int getPriority();
  public com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition$AdviceMode getAdviceMode();
  public boolean equals(java.lang.Object);
  public int hashCode();
  public java.lang.String toString();
}
```

### `interceptor.MethodDescriptors`

```java
Compiled from "MethodDescriptors.java"
public final class com.github.cc11001100.weavergirl.api.interceptor.MethodDescriptors {
  public static java.lang.reflect.Method resolve(java.lang.Class<?>, java.lang.String, java.lang.String);
  public static java.lang.Class<?> returnType(java.lang.Class<?>, java.lang.String);
  public static java.lang.Class<?>[] parameterTypesOf(java.lang.Class<?>, java.lang.String);
}
```

### `interceptor.MethodInvocation`

```java
Compiled from "MethodInvocation.java"
public class com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation {
  public com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation(java.lang.Class<?>, java.lang.String, java.lang.Object, java.lang.Object[]);
  public com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation(java.lang.Class<?>, java.lang.String, java.lang.reflect.Method, java.lang.Object, java.lang.Object[]);
  public static com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation describedBy(java.lang.Class<?>, java.lang.String, java.lang.String, java.lang.Object, java.lang.Object[]);
  public static com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation forWovenCall(java.lang.Class<?>, java.lang.String, java.lang.String, java.lang.Object, java.lang.Object[]);
  public void reset(java.lang.Class<?>, java.lang.String, java.lang.reflect.Method, java.lang.Object, java.lang.Object[]);
  public void clear();
  public void setAttachment(java.lang.String, java.lang.Object);
  public java.lang.Object getAttachment(java.lang.String);
  public <T> T getAttachment(java.lang.String, java.lang.Class<T>);
  public java.lang.Object removeAttachment(java.lang.String);
  public boolean hasAttachment(java.lang.String);
  public java.util.Map<java.lang.String, java.lang.Object> drainAttachments();
  public void restoreAttachments(java.util.Map<java.lang.String, java.lang.Object>);
  public java.lang.Class<?> getTargetClass();
  public java.lang.String getMethodName();
  public java.lang.String getMethodDescriptor();
  public java.lang.reflect.Method getMethod();
  public java.lang.Object getTarget();
  public void setTarget(java.lang.Object);
  public java.lang.Object[] getArguments();
  public int getArgumentCount();
  public java.lang.Object getArgument(int);
  public void setArgument(int, java.lang.Object);
  public java.lang.Class<?>[] getParameterTypes();
  public java.lang.Class<?> getReturnType();
  public java.lang.Object getReturnValue();
  public void setReturnValue(java.lang.Object);
  public void initReturnValue(java.lang.Object);
  public java.lang.Throwable getThrowable();
  public void setThrowable(java.lang.Throwable);
  public boolean hasException();
  public boolean isSkipped();
  public void setSkipMethod(boolean);
  public void skipMethod();
  public boolean isReturnOverridden();
  public void suppressException();
  public boolean isExceptionSuppressed();
  public void setProceedable(boolean);
  public boolean isProceedable();
  public boolean isProceedCalled();
  public int getProceedDepth();
  public void proceed();
  public void setCaller(java.lang.Class<?>, java.lang.String, int);
  public java.lang.Class<?> getCallerClass();
  public java.lang.String getCallerMethodName();
  public int getCallerLineNumber();
  public boolean hasCaller();
  public void setReturnSnapshot(com.github.cc11001100.weavergirl.api.interceptor.ReturnSnapshot);
  public com.github.cc11001100.weavergirl.api.interceptor.ReturnSnapshot getReturnSnapshot();
  public void setConditionMatched(boolean);
  public boolean isConditionMatched();
  public boolean isConditionEvaluated();
  public void setPerInstance(java.lang.Object);
  public java.lang.Object getPerInstance();
  public boolean hasPerInstance();
}
```

### `interceptor.ReturnSnapshot`

```java
Compiled from "ReturnSnapshot.java"
public class com.github.cc11001100.weavergirl.api.interceptor.ReturnSnapshot {
  public com.github.cc11001100.weavergirl.api.interceptor.ReturnSnapshot(java.lang.Object, long, java.lang.String, java.lang.Class<?>);
  public long getId();
  public java.lang.Object getValue();
  public long getVersion();
  public long getTimestampNanos();
  public java.lang.String getMethodName();
  public java.lang.Class<?> getReturnType();
  public java.lang.String toString();
}
```

### `interceptor.ReturnVersion`

```java
Compiled from "ReturnVersion.java"
public class com.github.cc11001100.weavergirl.api.interceptor.ReturnVersion {
  public static long next(java.lang.String);
  public static boolean snapshotRecordingEnabled();
  public static java.util.concurrent.atomic.AtomicLong counterFor(java.lang.String);
  public static long get(java.lang.String);
  public static void recordSnapshot(java.lang.String, com.github.cc11001100.weavergirl.api.interceptor.ReturnSnapshot);
  public static com.github.cc11001100.weavergirl.api.interceptor.ReturnSnapshot latestSnapshot(java.lang.String);
  public static void clearSnapshot(java.lang.String);
  public static void reset(java.lang.String);
  public static void clear();
}
```

### `interceptor.TimingInterceptor`

```java
Compiled from "TimingInterceptor.java"
public class com.github.cc11001100.weavergirl.api.interceptor.TimingInterceptor implements com.github.cc11001100.weavergirl.api.interceptor.Interceptor {
  public com.github.cc11001100.weavergirl.api.interceptor.TimingInterceptor(java.lang.String, java.lang.String, java.lang.String, long);
  public static com.github.cc11001100.weavergirl.api.interceptor.TimingInterceptor$Builder builder(java.lang.String, java.lang.String, java.lang.String, long);
  public long getThresholdMs();
  public void before(com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation);
  public void after(com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation);
  public void onException(com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation);
}
```

### `interceptor.InterceptorDefinition$AdviceMode`

```java
Compiled from "InterceptorDefinition.java"
public final class com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition$AdviceMode extends java.lang.Enum<com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition$AdviceMode> {
  public static final com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition$AdviceMode STANDARD;
  public static final com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition$AdviceMode ARGUMENT_REWRITE;
  public static final com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition$AdviceMode FIELD;
  public static final com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition$AdviceMode CATCH;
  public static final com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition$AdviceMode STATIC_INIT;
  public static com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition$AdviceMode[] values();
  public static com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition$AdviceMode valueOf(java.lang.String);
}
```

### `interceptor.TimingInterceptor$Builder`

```java
Compiled from "TimingInterceptor.java"
public final class com.github.cc11001100.weavergirl.api.interceptor.TimingInterceptor$Builder {
  public com.github.cc11001100.weavergirl.api.interceptor.TimingInterceptor$Builder slowLog(java.util.function.BiConsumer<com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation, java.lang.Long>);
  public com.github.cc11001100.weavergirl.api.interceptor.TimingInterceptor$Builder errorLog(java.util.function.BiConsumer<com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation, java.lang.Throwable>);
  public com.github.cc11001100.weavergirl.api.interceptor.TimingInterceptor build();
}
```

## `com.github.cc11001100.weavergirl.api.introduction`

### `introduction.IntroductionDefinition`

```java
Compiled from "IntroductionDefinition.java"
public class com.github.cc11001100.weavergirl.api.introduction.IntroductionDefinition {
  public com.github.cc11001100.weavergirl.api.introduction.IntroductionDefinition(java.lang.String, com.github.cc11001100.weavergirl.api.matcher.ClassMatcher, java.lang.Class<?>, java.lang.Object);
  public java.lang.String getName();
  public com.github.cc11001100.weavergirl.api.matcher.ClassMatcher getClassMatcher();
  public java.lang.Class<?> getIntroductionType();
  public java.lang.Object getDelegate();
}
```

### `introduction.IntroductionRegistrar`

```java
Compiled from "IntroductionRegistrar.java"
public interface com.github.cc11001100.weavergirl.api.introduction.IntroductionRegistrar {
  public abstract java.lang.String register(com.github.cc11001100.weavergirl.api.introduction.IntroductionDefinition);
  public abstract boolean unregister(java.lang.String);
}
```

### `introduction.IntroductionRegistrarHolder`

```java
Compiled from "IntroductionRegistrarHolder.java"
public final class com.github.cc11001100.weavergirl.api.introduction.IntroductionRegistrarHolder {
  public static com.github.cc11001100.weavergirl.api.introduction.IntroductionRegistrar get();
  public static void set(com.github.cc11001100.weavergirl.api.introduction.IntroductionRegistrar);
}
```

### `introduction.IntroductionRegistry`

```java
Compiled from "IntroductionRegistry.java"
public class com.github.cc11001100.weavergirl.api.introduction.IntroductionRegistry {
  public com.github.cc11001100.weavergirl.api.introduction.IntroductionRegistry();
  public void register(com.github.cc11001100.weavergirl.api.introduction.IntroductionDefinition);
  public boolean unregister(java.lang.String);
  public java.util.List<com.github.cc11001100.weavergirl.api.introduction.IntroductionDefinition> getAllDefinitions();
  public java.util.List<com.github.cc11001100.weavergirl.api.introduction.IntroductionDefinition> getDefinitionsForClass(java.lang.String);
  public void clear();
}
```

## `com.github.cc11001100.weavergirl.api.matcher`

### `matcher.ClassMatcher`

```java
Compiled from "ClassMatcher.java"
public class com.github.cc11001100.weavergirl.api.matcher.ClassMatcher {
  public static com.github.cc11001100.weavergirl.api.matcher.ClassMatcher byName(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.matcher.ClassMatcher byNamePattern(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.matcher.ClassMatcher byAnnotation(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.matcher.ClassMatcher bySuperClass(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.matcher.ClassMatcher byInterface(java.lang.String);
  public com.github.cc11001100.weavergirl.api.matcher.ClassMatcher$MatchType getMatchType();
  public java.lang.String getPattern();
  public static com.github.cc11001100.weavergirl.api.matcher.ClassMatcher any();
  public boolean matches(java.lang.String);
  public boolean matches(java.lang.Class<?>);
  public boolean equals(java.lang.Object);
  public int hashCode();
  public java.lang.String toString();
}
```

### `matcher.FieldMatcher`

```java
Compiled from "FieldMatcher.java"
public class com.github.cc11001100.weavergirl.api.matcher.FieldMatcher {
  public static com.github.cc11001100.weavergirl.api.matcher.FieldMatcher byName(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.matcher.FieldMatcher byNamePattern(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.matcher.FieldMatcher byType(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.matcher.FieldMatcher byAnnotation(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.matcher.FieldMatcher get();
  public static com.github.cc11001100.weavergirl.api.matcher.FieldMatcher set();
  public static com.github.cc11001100.weavergirl.api.matcher.FieldMatcher any();
  public com.github.cc11001100.weavergirl.api.matcher.FieldMatcher$MatchType getMatchType();
  public java.lang.String getPattern();
  public boolean matches(java.lang.String, java.lang.String);
  public boolean equals(java.lang.Object);
  public int hashCode();
  public java.lang.String toString();
}
```

### `matcher.MethodMatcher`

```java
Compiled from "MethodMatcher.java"
public class com.github.cc11001100.weavergirl.api.matcher.MethodMatcher {
  public static com.github.cc11001100.weavergirl.api.matcher.MethodMatcher byName(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.matcher.MethodMatcher byNamePattern(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.matcher.MethodMatcher byAnnotation(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.matcher.MethodMatcher bySignature(java.lang.String, java.lang.String);
  public static com.github.cc11001100.weavergirl.api.matcher.MethodMatcher any();
  public static com.github.cc11001100.weavergirl.api.matcher.MethodMatcher byConstructor();
  public static com.github.cc11001100.weavergirl.api.matcher.MethodMatcher byConstructor(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.matcher.MethodMatcher byFieldGet(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.matcher.MethodMatcher byFieldSet(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.matcher.MethodMatcher byArgumentAnnotation(java.lang.String, int...);
  public com.github.cc11001100.weavergirl.api.matcher.MethodMatcher$MatchType getMatchType();
  public java.lang.String getPattern();
  public java.lang.String getArgumentAnnotationClassName();
  public int[] getArgumentIndexes();
  public boolean matches(java.lang.String);
  public boolean matches(java.lang.String, java.lang.Class<?>[]);
  public boolean equals(java.lang.Object);
  public int hashCode();
  public java.lang.String toString();
}
```

### `matcher.ClassMatcher$MatchType`

```java
Compiled from "ClassMatcher.java"
public final class com.github.cc11001100.weavergirl.api.matcher.ClassMatcher$MatchType extends java.lang.Enum<com.github.cc11001100.weavergirl.api.matcher.ClassMatcher$MatchType> {
  public static final com.github.cc11001100.weavergirl.api.matcher.ClassMatcher$MatchType EXACT_NAME;
  public static final com.github.cc11001100.weavergirl.api.matcher.ClassMatcher$MatchType NAME_PATTERN;
  public static final com.github.cc11001100.weavergirl.api.matcher.ClassMatcher$MatchType ANY;
  public static final com.github.cc11001100.weavergirl.api.matcher.ClassMatcher$MatchType ANNOTATION;
  public static final com.github.cc11001100.weavergirl.api.matcher.ClassMatcher$MatchType SUPER_CLASS;
  public static final com.github.cc11001100.weavergirl.api.matcher.ClassMatcher$MatchType INTERFACE;
  public static com.github.cc11001100.weavergirl.api.matcher.ClassMatcher$MatchType[] values();
  public static com.github.cc11001100.weavergirl.api.matcher.ClassMatcher$MatchType valueOf(java.lang.String);
}
```

### `matcher.FieldMatcher$MatchType`

```java
Compiled from "FieldMatcher.java"
public final class com.github.cc11001100.weavergirl.api.matcher.FieldMatcher$MatchType extends java.lang.Enum<com.github.cc11001100.weavergirl.api.matcher.FieldMatcher$MatchType> {
  public static final com.github.cc11001100.weavergirl.api.matcher.FieldMatcher$MatchType EXACT_NAME;
  public static final com.github.cc11001100.weavergirl.api.matcher.FieldMatcher$MatchType NAME_PATTERN;
  public static final com.github.cc11001100.weavergirl.api.matcher.FieldMatcher$MatchType TYPE;
  public static final com.github.cc11001100.weavergirl.api.matcher.FieldMatcher$MatchType ANNOTATION;
  public static final com.github.cc11001100.weavergirl.api.matcher.FieldMatcher$MatchType GET;
  public static final com.github.cc11001100.weavergirl.api.matcher.FieldMatcher$MatchType SET;
  public static final com.github.cc11001100.weavergirl.api.matcher.FieldMatcher$MatchType ANY;
  public static com.github.cc11001100.weavergirl.api.matcher.FieldMatcher$MatchType[] values();
  public static com.github.cc11001100.weavergirl.api.matcher.FieldMatcher$MatchType valueOf(java.lang.String);
}
```

### `matcher.MethodMatcher$MatchType`

```java
Compiled from "MethodMatcher.java"
public final class com.github.cc11001100.weavergirl.api.matcher.MethodMatcher$MatchType extends java.lang.Enum<com.github.cc11001100.weavergirl.api.matcher.MethodMatcher$MatchType> {
  public static final com.github.cc11001100.weavergirl.api.matcher.MethodMatcher$MatchType EXACT_NAME;
  public static final com.github.cc11001100.weavergirl.api.matcher.MethodMatcher$MatchType NAME_PATTERN;
  public static final com.github.cc11001100.weavergirl.api.matcher.MethodMatcher$MatchType ANNOTATION;
  public static final com.github.cc11001100.weavergirl.api.matcher.MethodMatcher$MatchType SIGNATURE;
  public static final com.github.cc11001100.weavergirl.api.matcher.MethodMatcher$MatchType CONSTRUCTOR;
  public static final com.github.cc11001100.weavergirl.api.matcher.MethodMatcher$MatchType ARGS;
  public static final com.github.cc11001100.weavergirl.api.matcher.MethodMatcher$MatchType ANY;
  public static final com.github.cc11001100.weavergirl.api.matcher.MethodMatcher$MatchType CFIELD_GET;
  public static final com.github.cc11001100.weavergirl.api.matcher.MethodMatcher$MatchType CFIELD_SET;
  public static com.github.cc11001100.weavergirl.api.matcher.MethodMatcher$MatchType[] values();
  public static com.github.cc11001100.weavergirl.api.matcher.MethodMatcher$MatchType valueOf(java.lang.String);
}
```

## `com.github.cc11001100.weavergirl.api.metrics`

### `metrics.CoarseClock`

```java
Compiled from "CoarseClock.java"
public final class com.github.cc11001100.weavergirl.api.metrics.CoarseClock {
  public static long millis();
}
```

### `metrics.MetricLabels`

```java
Compiled from "MetricLabels.java"
public class com.github.cc11001100.weavergirl.api.metrics.MetricLabels {
  public com.github.cc11001100.weavergirl.api.metrics.MetricLabels();
  public com.github.cc11001100.weavergirl.api.metrics.MetricLabels label(java.lang.String, java.lang.String);
  public java.util.Map<java.lang.String, java.lang.String> build();
  public static com.github.cc11001100.weavergirl.api.metrics.MetricLabels of(java.lang.String, java.lang.String);
  public static com.github.cc11001100.weavergirl.api.metrics.MetricLabels of(java.lang.String, java.lang.String, java.lang.String, java.lang.String);
  public static java.util.Map<java.lang.String, java.lang.String> empty();
}
```

### `metrics.MetricRegistry`

```java
Compiled from "MetricRegistry.java"
public final class com.github.cc11001100.weavergirl.api.metrics.MetricRegistry {
  public static final long WINDOW_1MIN;
  public static final long WINDOW_5MIN;
  public static final long WINDOW_1HOUR;
  public static com.github.cc11001100.weavergirl.api.metrics.TimeWindowAggregator getOrCreate(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.metrics.TimeWindowAggregator getOrCreate(java.lang.String, long);
  public static com.github.cc11001100.weavergirl.api.metrics.TimeWindowAggregator getOrCreateStrict(java.lang.String, long);
  public static void record(java.lang.String, double);
  public static com.github.cc11001100.weavergirl.api.metrics.MetricSnapshot snapshot(java.lang.String);
  public static java.util.Map<java.lang.String, com.github.cc11001100.weavergirl.api.metrics.MetricSnapshot> snapshotAll();
  public static java.util.Set<java.lang.String> getMetricNames();
  public static void record(java.lang.String, java.util.Map<java.lang.String, java.lang.String>, double);
  public static com.github.cc11001100.weavergirl.api.metrics.MetricSnapshot snapshot(java.lang.String, java.util.Map<java.lang.String, java.lang.String>);
  public static java.util.List<java.lang.String> getMetricsByName(java.lang.String);
  public static void remove(java.lang.String);
  public static void clear();
  public static int size();
}
```

### `metrics.MetricSnapshot`

```java
Compiled from "MetricSnapshot.java"
public class com.github.cc11001100.weavergirl.api.metrics.MetricSnapshot {
  public com.github.cc11001100.weavergirl.api.metrics.MetricSnapshot(long, long, java.lang.String, long, double, double, double, java.util.Map<java.lang.Double, java.lang.Double>);
  public com.github.cc11001100.weavergirl.api.metrics.MetricSnapshot(long, long, java.lang.String, long, double, double, double, java.util.Map<java.lang.Double, java.lang.Double>, java.util.Map<java.lang.String, java.lang.String>);
  public long getWindowStartMs();
  public long getWindowEndMs();
  public java.lang.String getMetricName();
  public long getCount();
  public double getSum();
  public double getMin();
  public double getMax();
  public double getAvg();
  public java.util.Map<java.lang.String, java.lang.String> getLabels();
  public java.util.Map<java.lang.Double, java.lang.Double> getPercentiles();
  public double getPercentile(double);
  public double getRatePerSecond();
  public java.lang.String toString();
}
```

### `metrics.TimeWindowAggregator`

```java
Compiled from "TimeWindowAggregator.java"
public class com.github.cc11001100.weavergirl.api.metrics.TimeWindowAggregator {
  public com.github.cc11001100.weavergirl.api.metrics.TimeWindowAggregator(java.lang.String, long);
  public synchronized void record(double);
  public synchronized com.github.cc11001100.weavergirl.api.metrics.MetricSnapshot snapshot();
  public java.lang.String getName();
  public long getWindowMs();
  public synchronized int size();
  public synchronized void clear();
}
```

## `com.github.cc11001100.weavergirl.api.observability`

### `observability.ConfigurableExtension`

```java
Compiled from "ConfigurableExtension.java"
public interface com.github.cc11001100.weavergirl.api.observability.ConfigurableExtension {
  public abstract java.lang.String configKey();
  public abstract boolean isEnabled(com.github.cc11001100.weavergirl.api.plugin.PluginContext);
}
```

### `observability.ExtensionPerformanceTracker`

```java
Compiled from "ExtensionPerformanceTracker.java"
public final class com.github.cc11001100.weavergirl.api.observability.ExtensionPerformanceTracker {
  public static final java.lang.String KIND_SPAN_PROCESSOR;
  public static final java.lang.String KIND_SPAN_SINK;
  public static final java.lang.String KIND_METRIC_SOURCE;
  public static final java.lang.String KIND_HEALTH_CHECK;
  public static final java.lang.String KIND_TAG_ENRICHER;
  public static final java.lang.String KIND_METRIC_PROCESSOR;
  public static final java.lang.String KIND_EVENT_TRANSFORMER;
  public static void record(java.lang.String, java.lang.String, long, boolean);
  public static com.github.cc11001100.weavergirl.api.observability.ExtensionStats get(java.lang.String, java.lang.String);
  public static java.util.List<com.github.cc11001100.weavergirl.api.observability.ExtensionStats> getAll();
  public static java.util.Map<java.lang.String, com.github.cc11001100.weavergirl.api.observability.ExtensionStats> getByKind(java.lang.String);
  public static void remove(java.lang.String, java.lang.String);
  public static void clear();
}
```

### `observability.ExtensionStats`

```java
Compiled from "ExtensionStats.java"
public final class com.github.cc11001100.weavergirl.api.observability.ExtensionStats {
  public java.lang.String getKind();
  public java.lang.String getName();
  public long getInvocations();
  public long getErrors();
  public double getTotalDurationMs();
  public double getAvgDurationMs();
  public long getLastInvocationAt();
  public long getLastErrorAt();
  public double getErrorRate();
  public java.lang.String toString();
}
```

### `observability.HealthCheck`

```java
Compiled from "HealthCheck.java"
public interface com.github.cc11001100.weavergirl.api.observability.HealthCheck {
  public abstract java.lang.String name();
  public abstract com.github.cc11001100.weavergirl.api.observability.HealthCheckResult check();
}
```

### `observability.HealthCheckExtension`

```java
Compiled from "HealthCheckExtension.java"
public interface com.github.cc11001100.weavergirl.api.observability.HealthCheckExtension {
  public default java.lang.String name();
  public default com.github.cc11001100.weavergirl.api.observability.HealthCheckResult checkHealth();
}
```

### `observability.HealthCheckResult`

```java
Compiled from "HealthCheckResult.java"
public final class com.github.cc11001100.weavergirl.api.observability.HealthCheckResult {
  public static com.github.cc11001100.weavergirl.api.observability.HealthCheckResult up();
  public static com.github.cc11001100.weavergirl.api.observability.HealthCheckResult up(java.util.Map<java.lang.String, java.lang.String>);
  public static com.github.cc11001100.weavergirl.api.observability.HealthCheckResult degraded(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.observability.HealthCheckResult degraded(java.util.Map<java.lang.String, java.lang.String>);
  public static com.github.cc11001100.weavergirl.api.observability.HealthCheckResult down(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.observability.HealthCheckResult down(java.util.Map<java.lang.String, java.lang.String>);
  public static com.github.cc11001100.weavergirl.api.observability.HealthCheckResult unknown(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.observability.HealthCheckResult of(com.github.cc11001100.weavergirl.api.observability.HealthCheckResult$Status, java.util.Map<java.lang.String, java.lang.String>);
  public com.github.cc11001100.weavergirl.api.observability.HealthCheckResult$Status getStatus();
  public java.util.Map<java.lang.String, java.lang.String> getDetails();
  public boolean isUp();
  public java.lang.String toString();
}
```

### `observability.HealthChecks`

```java
Compiled from "HealthChecks.java"
public final class com.github.cc11001100.weavergirl.api.observability.HealthChecks {
  public static void register(com.github.cc11001100.weavergirl.api.observability.HealthCheck);
  public static void register(com.github.cc11001100.weavergirl.api.observability.HealthCheckExtension);
  public static void register(java.lang.String, com.github.cc11001100.weavergirl.api.observability.HealthCheckExtension);
  public static void unregister(com.github.cc11001100.weavergirl.api.observability.HealthCheck);
  public static void unregister(com.github.cc11001100.weavergirl.api.observability.HealthCheckExtension);
  public static java.util.List<com.github.cc11001100.weavergirl.api.observability.HealthCheck> getChecks();
  public static java.util.List<com.github.cc11001100.weavergirl.api.observability.HealthCheckExtension> getExtensions();
  public static boolean isEmpty();
  public static com.github.cc11001100.weavergirl.api.observability.HealthReport checkAll();
  public static void clear();
  public static java.lang.String componentName(java.lang.String, com.github.cc11001100.weavergirl.api.observability.HealthCheckExtension);
}
```

### `observability.HealthReport`

```java
Compiled from "HealthReport.java"
public final class com.github.cc11001100.weavergirl.api.observability.HealthReport {
  public com.github.cc11001100.weavergirl.api.observability.HealthCheckResult$Status getOverallStatus();
  public java.util.Map<java.lang.String, com.github.cc11001100.weavergirl.api.observability.HealthCheckResult> getComponents();
  public long getDurationMs();
  public long getTimestamp();
  public int getComponentCount();
  public boolean isUp();
}
```

### `observability.MetricCollector`

```java
Compiled from "MetricCollector.java"
public interface com.github.cc11001100.weavergirl.api.observability.MetricCollector {
  public abstract void gauge(java.lang.String, java.lang.String, double);
  public abstract void gauge(java.lang.String, java.lang.String, java.util.Map<java.lang.String, java.lang.String>, double);
  public abstract void counter(java.lang.String, java.lang.String, double);
  public abstract void counter(java.lang.String, java.lang.String, java.util.Map<java.lang.String, java.lang.String>, double);
  public default void histogram(java.lang.String, java.lang.String, double[], long[], double);
  public default void histogram(java.lang.String, java.lang.String, java.util.Map<java.lang.String, java.lang.String>, double[], long[], double);
}
```

### `observability.MetricPoint`

```java
Compiled from "MetricPoint.java"
public final class com.github.cc11001100.weavergirl.api.observability.MetricPoint {
  public java.lang.String name();
  public java.lang.String help();
  public com.github.cc11001100.weavergirl.api.observability.MetricPoint$Type type();
  public java.util.Map<java.lang.String, java.lang.String> labels();
  public double value();
  public boolean isHistogram();
  public double[] upperBounds();
  public long[] cumulativeCounts();
  public double sum();
  public com.github.cc11001100.weavergirl.api.observability.MetricPoint$Builder toBuilder();
  public static com.github.cc11001100.weavergirl.api.observability.MetricPoint gauge(java.lang.String, java.lang.String, java.util.Map<java.lang.String, java.lang.String>, double);
  public static com.github.cc11001100.weavergirl.api.observability.MetricPoint counter(java.lang.String, java.lang.String, java.util.Map<java.lang.String, java.lang.String>, double);
  public static com.github.cc11001100.weavergirl.api.observability.MetricPoint histogram(java.lang.String, java.lang.String, java.util.Map<java.lang.String, java.lang.String>, double[], long[], double);
}
```

### `observability.MetricProcessor`

```java
Compiled from "MetricProcessor.java"
public interface com.github.cc11001100.weavergirl.api.observability.MetricProcessor {
  public abstract java.lang.String name();
  public default int priority();
  public abstract com.github.cc11001100.weavergirl.api.observability.MetricPoint process(com.github.cc11001100.weavergirl.api.observability.MetricPoint);
}
```

### `observability.MetricProcessorStats`

```java
Compiled from "MetricProcessorStats.java"
public final class com.github.cc11001100.weavergirl.api.observability.MetricProcessorStats {
  public com.github.cc11001100.weavergirl.api.observability.MetricProcessorStats(java.lang.String, long, long, long);
  public java.lang.String getName();
  public long getProcessed();
  public long getDropped();
  public long getFailures();
}
```

### `observability.MetricProcessors`

```java
Compiled from "MetricProcessors.java"
public final class com.github.cc11001100.weavergirl.api.observability.MetricProcessors {
  public static void register(com.github.cc11001100.weavergirl.api.observability.MetricProcessor);
  public static void unregister(com.github.cc11001100.weavergirl.api.observability.MetricProcessor);
  public static java.util.List<com.github.cc11001100.weavergirl.api.observability.MetricProcessor> getProcessors();
  public static boolean isEmpty();
  public static java.util.Map<java.lang.String, com.github.cc11001100.weavergirl.api.observability.MetricProcessorStats> getStats();
  public static void clear();
  public static com.github.cc11001100.weavergirl.api.observability.MetricPoint apply(com.github.cc11001100.weavergirl.api.observability.MetricPoint);
}
```

### `observability.MetricSource`

```java
Compiled from "MetricSource.java"
public interface com.github.cc11001100.weavergirl.api.observability.MetricSource {
  public abstract java.lang.String name();
  public abstract void collect(com.github.cc11001100.weavergirl.api.observability.MetricCollector);
  public default int priority();
}
```

### `observability.MetricSources`

```java
Compiled from "MetricSources.java"
public final class com.github.cc11001100.weavergirl.api.observability.MetricSources {
  public static void register(com.github.cc11001100.weavergirl.api.observability.MetricSource);
  public static void unregister(com.github.cc11001100.weavergirl.api.observability.MetricSource);
  public static java.util.List<com.github.cc11001100.weavergirl.api.observability.MetricSource> getSources();
  public static void clear();
}
```

### `observability.ResourceAttributeProvider`

```java
Compiled from "ResourceAttributeProvider.java"
public interface com.github.cc11001100.weavergirl.api.observability.ResourceAttributeProvider {
  public abstract java.util.Map<java.lang.String, java.lang.String> resourceAttributes();
}
```

### `observability.ResourceAttributes`

```java
Compiled from "ResourceAttributes.java"
public final class com.github.cc11001100.weavergirl.api.observability.ResourceAttributes {
  public static void register(com.github.cc11001100.weavergirl.api.observability.ResourceAttributeProvider);
  public static void unregister(com.github.cc11001100.weavergirl.api.observability.ResourceAttributeProvider);
  public static java.util.Map<java.lang.String, java.lang.String> getAttributes();
  public static void clear();
}
```

### `observability.SpanRecord`

```java
Compiled from "SpanRecord.java"
public final class com.github.cc11001100.weavergirl.api.observability.SpanRecord {
  public static final java.lang.String KIND_INTERNAL;
  public java.lang.String getTraceId();
  public java.lang.String getSpanId();
  public java.lang.String getParentSpanId();
  public java.lang.String getOperationName();
  public java.lang.String getKind();
  public long getStartTimeMs();
  public long getDurationMs();
  public long getEndTimeMs();
  public java.lang.String getStatus();
  public boolean isSampled();
  public boolean isError();
  public java.util.Map<java.lang.String, java.lang.String> getAttributes();
  public java.lang.String getAttribute(java.lang.String);
  public java.util.Map<java.lang.String, java.lang.String> getBaggage();
  public static com.github.cc11001100.weavergirl.api.observability.SpanRecord$Builder builder();
  public java.lang.String toString();
}
```

### `observability.SpanSink`

```java
Compiled from "SpanSink.java"
public interface com.github.cc11001100.weavergirl.api.observability.SpanSink {
  public abstract java.lang.String name();
  public abstract void onSpanEnd(com.github.cc11001100.weavergirl.api.observability.SpanRecord);
}
```

### `observability.SpanSinkStats`

```java
Compiled from "SpanSinkStats.java"
public final class com.github.cc11001100.weavergirl.api.observability.SpanSinkStats {
  public com.github.cc11001100.weavergirl.api.observability.SpanSinkStats(java.lang.String, long, long);
  public java.lang.String getName();
  public long getDeliveries();
  public long getFailures();
}
```

### `observability.SpanSinks`

```java
Compiled from "SpanSinks.java"
public final class com.github.cc11001100.weavergirl.api.observability.SpanSinks {
  public static void register(com.github.cc11001100.weavergirl.api.observability.SpanSink);
  public static void unregister(com.github.cc11001100.weavergirl.api.observability.SpanSink);
  public static java.util.List<com.github.cc11001100.weavergirl.api.observability.SpanSink> getSinks();
  public static void clear();
  public static java.util.Map<java.lang.String, com.github.cc11001100.weavergirl.api.observability.SpanSinkStats> getSinkStats();
}
```

### `observability.TagEnricher`

```java
Compiled from "TagEnricher.java"
public interface com.github.cc11001100.weavergirl.api.observability.TagEnricher {
  public abstract java.lang.String name();
  public abstract java.util.Map<java.lang.String, java.lang.String> enrichTags(com.github.cc11001100.weavergirl.api.tracing.SpanContext);
  public default int priority();
}
```

### `observability.TagEnrichers`

```java
Compiled from "TagEnrichers.java"
public final class com.github.cc11001100.weavergirl.api.observability.TagEnrichers {
  public static void register(com.github.cc11001100.weavergirl.api.observability.TagEnricher);
  public static void unregister(com.github.cc11001100.weavergirl.api.observability.TagEnricher);
  public static java.util.List<com.github.cc11001100.weavergirl.api.observability.TagEnricher> getEnrichers();
  public static boolean isEmpty();
  public static com.github.cc11001100.weavergirl.api.tracing.SpanContext apply(com.github.cc11001100.weavergirl.api.tracing.SpanContext);
  public static void clear();
}
```

### `observability.HealthCheckResult$Status`

```java
Compiled from "HealthCheckResult.java"
public final class com.github.cc11001100.weavergirl.api.observability.HealthCheckResult$Status extends java.lang.Enum<com.github.cc11001100.weavergirl.api.observability.HealthCheckResult$Status> {
  public static final com.github.cc11001100.weavergirl.api.observability.HealthCheckResult$Status UP;
  public static final com.github.cc11001100.weavergirl.api.observability.HealthCheckResult$Status DEGRADED;
  public static final com.github.cc11001100.weavergirl.api.observability.HealthCheckResult$Status DOWN;
  public static final com.github.cc11001100.weavergirl.api.observability.HealthCheckResult$Status UNKNOWN;
  public static com.github.cc11001100.weavergirl.api.observability.HealthCheckResult$Status[] values();
  public static com.github.cc11001100.weavergirl.api.observability.HealthCheckResult$Status valueOf(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.observability.HealthCheckResult$Status parse(java.lang.String);
}
```

### `observability.MetricPoint$Builder`

```java
Compiled from "MetricPoint.java"
public final class com.github.cc11001100.weavergirl.api.observability.MetricPoint$Builder {
  public com.github.cc11001100.weavergirl.api.observability.MetricPoint$Builder();
  public com.github.cc11001100.weavergirl.api.observability.MetricPoint$Builder name(java.lang.String);
  public com.github.cc11001100.weavergirl.api.observability.MetricPoint$Builder help(java.lang.String);
  public com.github.cc11001100.weavergirl.api.observability.MetricPoint$Builder type(com.github.cc11001100.weavergirl.api.observability.MetricPoint$Type);
  public com.github.cc11001100.weavergirl.api.observability.MetricPoint$Builder labels(java.util.Map<java.lang.String, java.lang.String>);
  public com.github.cc11001100.weavergirl.api.observability.MetricPoint$Builder value(double);
  public com.github.cc11001100.weavergirl.api.observability.MetricPoint$Builder histogram(double[], long[], double);
  public com.github.cc11001100.weavergirl.api.observability.MetricPoint build();
}
```

### `observability.MetricPoint$Type`

```java
Compiled from "MetricPoint.java"
public final class com.github.cc11001100.weavergirl.api.observability.MetricPoint$Type extends java.lang.Enum<com.github.cc11001100.weavergirl.api.observability.MetricPoint$Type> {
  public static final com.github.cc11001100.weavergirl.api.observability.MetricPoint$Type GAUGE;
  public static final com.github.cc11001100.weavergirl.api.observability.MetricPoint$Type COUNTER;
  public static final com.github.cc11001100.weavergirl.api.observability.MetricPoint$Type HISTOGRAM;
  public static com.github.cc11001100.weavergirl.api.observability.MetricPoint$Type[] values();
  public static com.github.cc11001100.weavergirl.api.observability.MetricPoint$Type valueOf(java.lang.String);
}
```

### `observability.SpanRecord$Builder`

```java
Compiled from "SpanRecord.java"
public final class com.github.cc11001100.weavergirl.api.observability.SpanRecord$Builder {
  public com.github.cc11001100.weavergirl.api.observability.SpanRecord$Builder();
  public com.github.cc11001100.weavergirl.api.observability.SpanRecord$Builder traceId(java.lang.String);
  public com.github.cc11001100.weavergirl.api.observability.SpanRecord$Builder spanId(java.lang.String);
  public com.github.cc11001100.weavergirl.api.observability.SpanRecord$Builder parentSpanId(java.lang.String);
  public com.github.cc11001100.weavergirl.api.observability.SpanRecord$Builder operationName(java.lang.String);
  public com.github.cc11001100.weavergirl.api.observability.SpanRecord$Builder kind(java.lang.String);
  public com.github.cc11001100.weavergirl.api.observability.SpanRecord$Builder startTimeMs(long);
  public com.github.cc11001100.weavergirl.api.observability.SpanRecord$Builder durationMs(long);
  public com.github.cc11001100.weavergirl.api.observability.SpanRecord$Builder status(java.lang.String);
  public com.github.cc11001100.weavergirl.api.observability.SpanRecord$Builder sampled(boolean);
  public com.github.cc11001100.weavergirl.api.observability.SpanRecord$Builder attribute(java.lang.String, java.lang.String);
  public com.github.cc11001100.weavergirl.api.observability.SpanRecord$Builder attributes(java.util.Map<java.lang.String, java.lang.String>);
  public com.github.cc11001100.weavergirl.api.observability.SpanRecord$Builder baggage(java.util.Map<java.lang.String, java.lang.String>);
  public com.github.cc11001100.weavergirl.api.observability.SpanRecord build();
}
```

## `com.github.cc11001100.weavergirl.api.plugin`

### `plugin.AbstractPlugin`

```java
Compiled from "AbstractPlugin.java"
public abstract class com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin implements com.github.cc11001100.weavergirl.api.plugin.WeaverPlugin {
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin();
  public java.lang.String instrumentedLibrary();
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$InterceptorDefinitionBuilder intercept(java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$InterceptorDefinitionBuilder intercept(com.github.cc11001100.weavergirl.api.matcher.ClassMatcher);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$InterceptorDefinitionBuilder interceptClassPattern(java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$InterceptorDefinitionBuilder interceptAnnotated(java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$InterceptorDefinitionBuilder interceptSubclassOf(java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$InterceptorDefinitionBuilder interceptImplementing(java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$FieldInterceptorDefinitionBuilder interceptField(java.lang.String, java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$FieldInterceptorDefinitionBuilder interceptField(com.github.cc11001100.weavergirl.api.matcher.ClassMatcher, java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$FieldInterceptorDefinitionBuilder interceptField(com.github.cc11001100.weavergirl.api.matcher.ClassMatcher, com.github.cc11001100.weavergirl.api.matcher.FieldMatcher);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$FieldInterceptorDefinitionBuilder interceptField(java.lang.String, com.github.cc11001100.weavergirl.api.matcher.FieldMatcher);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$CatchInterceptorDefinitionBuilder interceptCatch(java.lang.String, java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$CatchInterceptorDefinitionBuilder interceptCatch(com.github.cc11001100.weavergirl.api.matcher.ClassMatcher, java.lang.String);
}
```

### `plugin.ApplicationClasspath`

```java
Compiled from "ApplicationClasspath.java"
public final class com.github.cc11001100.weavergirl.api.plugin.ApplicationClasspath {
  public static boolean present(java.lang.String);
}
```

### `plugin.InstrumentationHandle`

```java
Compiled from "InstrumentationHandle.java"
public interface com.github.cc11001100.weavergirl.api.plugin.InstrumentationHandle {
  public abstract java.lang.instrument.Instrumentation getInstrumentation();
  public abstract com.github.cc11001100.weavergirl.api.plugin.InstrumentationHandle$Retransformation registerTransformer(java.lang.instrument.ClassFileTransformer);
}
```

### `plugin.PluginContext`

```java
Compiled from "PluginContext.java"
public interface com.github.cc11001100.weavergirl.api.plugin.PluginContext {
  public abstract com.github.cc11001100.weavergirl.api.registry.InterceptorRegistry getRegistry();
  public abstract java.lang.String getConfig(java.lang.String);
  public abstract java.lang.String getConfig(java.lang.String, java.lang.String);
  public abstract java.util.Map<java.lang.String, java.lang.String> getAllConfig();
  public default com.github.cc11001100.weavergirl.api.plugin.PluginLogger getLogger();
  public default void registerService(java.lang.Class<?>, java.lang.Object);
  public default void registerSpanSink(com.github.cc11001100.weavergirl.api.observability.SpanSink);
  public default void registerSpanProcessor(com.github.cc11001100.weavergirl.api.tracing.SpanProcessor);
  public default void registerMetricSource(com.github.cc11001100.weavergirl.api.observability.MetricSource);
  public default void registerResourceAttributes(com.github.cc11001100.weavergirl.api.observability.ResourceAttributeProvider);
  public default void registerHealthCheck(com.github.cc11001100.weavergirl.api.observability.HealthCheck);
  public default void registerHealthCheckExtension(com.github.cc11001100.weavergirl.api.observability.HealthCheckExtension);
  public default void registerTagEnricher(com.github.cc11001100.weavergirl.api.observability.TagEnricher);
  public default void registerAlertChannel(com.github.cc11001100.weavergirl.api.alert.AlertChannel);
  public default void registerAlertRule(com.github.cc11001100.weavergirl.api.alert.AlertRule);
  public default void registerMetricProcessor(com.github.cc11001100.weavergirl.api.observability.MetricProcessor);
  public default void registerEventTransformer(com.github.cc11001100.weavergirl.api.event.InterceptorEventTransformer);
  public default void registerSamplingStrategy(com.github.cc11001100.weavergirl.api.sampling.SamplingStrategy);
  public default void registerEventListener(com.github.cc11001100.weavergirl.api.event.InterceptorEventListener);
  public default void registerDataExporter(com.github.cc11001100.weavergirl.api.exporter.DataExporter);
  public default boolean classPresent(java.lang.ClassLoader, java.lang.String);
  public abstract java.lang.String getPluginName();
  public default long getConfigLong(java.lang.String, long);
  public default int getConfigInt(java.lang.String, int);
  public default boolean getConfigBoolean(java.lang.String, boolean);
  public default java.lang.instrument.Instrumentation getInstrumentation();
  public default com.github.cc11001100.weavergirl.api.plugin.InstrumentationHandle$Retransformation registerTransformer(java.lang.instrument.ClassFileTransformer);
  public default java.lang.String getConfigEnum(java.lang.String, java.lang.String, java.lang.String...);
}
```

### `plugin.PluginHealth`

```java
Compiled from "PluginHealth.java"
public class com.github.cc11001100.weavergirl.api.plugin.PluginHealth {
  public com.github.cc11001100.weavergirl.api.plugin.PluginHealth(java.lang.String, com.github.cc11001100.weavergirl.api.plugin.PluginHealth$Status, java.lang.String);
  public java.lang.String getPluginName();
  public com.github.cc11001100.weavergirl.api.plugin.PluginHealth$Status getStatus();
  public java.lang.String getMessage();
  public long getCheckTimestamp();
  public boolean isHealthy();
  public java.lang.String toString();
  public static com.github.cc11001100.weavergirl.api.plugin.PluginHealth healthy(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.plugin.PluginHealth degraded(java.lang.String, java.lang.String);
  public static com.github.cc11001100.weavergirl.api.plugin.PluginHealth unhealthy(java.lang.String, java.lang.String);
}
```

### `plugin.PluginHealthRegistry`

```java
Compiled from "PluginHealthRegistry.java"
public final class com.github.cc11001100.weavergirl.api.plugin.PluginHealthRegistry {
  public static void report(com.github.cc11001100.weavergirl.api.plugin.PluginHealth);
  public static void reportHealthy(java.lang.String);
  public static void reportDegraded(java.lang.String, java.lang.String);
  public static void reportUnhealthy(java.lang.String, java.lang.String);
  public static com.github.cc11001100.weavergirl.api.plugin.PluginHealth getHealth(java.lang.String);
  public static java.util.Map<java.lang.String, com.github.cc11001100.weavergirl.api.plugin.PluginHealth> getAllHealth();
  public static boolean allHealthy();
  public static java.util.List<java.lang.String> getUnhealthyPlugins();
  public static void clear();
}
```

### `plugin.PluginInfo`

```java
Compiled from "PluginInfo.java"
public class com.github.cc11001100.weavergirl.api.plugin.PluginInfo {
  public com.github.cc11001100.weavergirl.api.plugin.PluginInfo(java.lang.String, com.github.cc11001100.weavergirl.api.plugin.PluginState, java.lang.String, int, long, long, long, long, double, long);
  public com.github.cc11001100.weavergirl.api.plugin.PluginInfo(java.lang.String, com.github.cc11001100.weavergirl.api.plugin.PluginState, java.lang.String, int, long, long);
  public java.lang.String getName();
  public com.github.cc11001100.weavergirl.api.plugin.PluginState getState();
  public java.lang.String getVersion();
  public int getInterceptorCount();
  public long getLoadedAt();
  public long getLastStateChangedAt();
  public long getInvocationCount();
  public long getErrorCount();
  public double getAvgDurationMs();
  public long getLastInvocationAt();
  public java.lang.String toString();
}
```

### `plugin.PluginLogger`

```java
Compiled from "PluginLogger.java"
public interface com.github.cc11001100.weavergirl.api.plugin.PluginLogger {
  public abstract void info(java.lang.String);
  public abstract void warn(java.lang.String);
  public abstract void error(java.lang.String, java.lang.Throwable);
}
```

### `plugin.PluginManager`

```java
Compiled from "PluginManager.java"
public interface com.github.cc11001100.weavergirl.api.plugin.PluginManager {
  public static com.github.cc11001100.weavergirl.api.plugin.PluginManager getInstance();
  public abstract boolean disablePlugin(java.lang.String);
  public abstract boolean enablePlugin(java.lang.String);
  public abstract boolean unloadPlugin(java.lang.String);
  public abstract java.util.Optional<com.github.cc11001100.weavergirl.api.plugin.PluginInfo> getPluginInfo(java.lang.String);
  public abstract java.util.List<com.github.cc11001100.weavergirl.api.plugin.PluginInfo> getAllPluginInfo();
  public abstract boolean isPluginActive(java.lang.String);
  public abstract int getActivePluginCount();
}
```

### `plugin.PluginManagerHolder`

```java
Compiled from "PluginManagerHolder.java"
public final class com.github.cc11001100.weavergirl.api.plugin.PluginManagerHolder {
  public static com.github.cc11001100.weavergirl.api.plugin.PluginManager getInstance();
  public static void setInstance(com.github.cc11001100.weavergirl.api.plugin.PluginManager);
}
```

### `plugin.PluginMetadata`

```java
Compiled from "PluginMetadata.java"
public class com.github.cc11001100.weavergirl.api.plugin.PluginMetadata {
  public static final java.lang.String METADATA_PATH;
  public java.lang.String getName();
  public java.lang.String getVersion();
  public java.lang.String getDescription();
  public java.lang.String getAuthor();
  public java.util.List<java.lang.String> getDepends();
  public java.util.List<java.lang.String> getRequires();
  public java.util.List<java.lang.String> getExports();
  public boolean isExportedClass(int);
  public java.util.List<java.lang.String> getTargetFrameworks();
  public java.lang.String getMinimumAgentVersion();
  public java.lang.String getApiVersion();
  public java.lang.String getExpectedSha256();
  public static com.github.cc11001100.weavergirl.api.plugin.PluginMetadata fromProperties(java.io.InputStream) throws java.io.IOException;
  public com.github.cc11001100.weavergirl.api.plugin.PluginMetadata withName(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.plugin.PluginMetadata$Builder builder();
  public java.lang.String toString();
}
```

### `plugin.PluginPerformanceTracker`

```java
Compiled from "PluginPerformanceTracker.java"
public final class com.github.cc11001100.weavergirl.api.plugin.PluginPerformanceTracker {
  public static void recordInvocation(com.github.cc11001100.weavergirl.api.plugin.WeaverPlugin, long, boolean);
  public static void recordInvocationByName(java.lang.String, long, boolean);
  public static com.github.cc11001100.weavergirl.api.plugin.PluginPerformanceTracker$PluginMetricsSnapshot getMetrics(java.lang.String);
  public static java.util.concurrent.ConcurrentMap<java.lang.String, com.github.cc11001100.weavergirl.api.plugin.PluginPerformanceTracker$PluginMetricsSnapshot> getAllMetrics();
  public static void clear();
  public static void removeMetrics(java.lang.String);
}
```

### `plugin.PluginServices`

```java
Compiled from "PluginServices.java"
public final class com.github.cc11001100.weavergirl.api.plugin.PluginServices {
  public static void register(java.lang.Class<?>, java.lang.Object);
  public static <T> java.util.List<T> get(java.lang.Class<T>);
  public static int unregister(java.lang.Object);
  public static void clear();
}
```

### `plugin.PluginState`

```java
Compiled from "PluginState.java"
public final class com.github.cc11001100.weavergirl.api.plugin.PluginState extends java.lang.Enum<com.github.cc11001100.weavergirl.api.plugin.PluginState> {
  public static final com.github.cc11001100.weavergirl.api.plugin.PluginState LOADED;
  public static final com.github.cc11001100.weavergirl.api.plugin.PluginState ACTIVE;
  public static final com.github.cc11001100.weavergirl.api.plugin.PluginState DISABLED;
  public static final com.github.cc11001100.weavergirl.api.plugin.PluginState UNLOADED;
  public static com.github.cc11001100.weavergirl.api.plugin.PluginState[] values();
  public static com.github.cc11001100.weavergirl.api.plugin.PluginState valueOf(java.lang.String);
  public boolean canTransitionTo(com.github.cc11001100.weavergirl.api.plugin.PluginState);
}
```

### `plugin.WeaverPlugin`

```java
Compiled from "WeaverPlugin.java"
public interface com.github.cc11001100.weavergirl.api.plugin.WeaverPlugin {
  public static final java.lang.String API_VERSION;
  public abstract java.lang.String name();
  public default void init(com.github.cc11001100.weavergirl.api.plugin.PluginContext);
  public default void registerInterceptors(com.github.cc11001100.weavergirl.api.registry.InterceptorRegistry);
  public default java.lang.String[] depends();
  public default java.lang.String[] requires();
  public default void destroy();
  public default boolean isEnabled(com.github.cc11001100.weavergirl.api.plugin.PluginContext);
  public default java.lang.String instrumentedLibrary();
  public default java.lang.String[] instrumentedLibraries();
}
```

### `plugin.AbstractPlugin$AfterCallback`

```java
Compiled from "AbstractPlugin.java"
public interface com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$AfterCallback {
  public abstract void after(com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation);
}
```

### `plugin.AbstractPlugin$AroundCallback`

```java
Compiled from "AbstractPlugin.java"
public interface com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$AroundCallback {
  public abstract void around(com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation);
}
```

### `plugin.AbstractPlugin$BeforeCallback`

```java
Compiled from "AbstractPlugin.java"
public interface com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$BeforeCallback {
  public abstract void before(com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation);
}
```

### `plugin.AbstractPlugin$CatchCallback`

```java
Compiled from "AbstractPlugin.java"
public interface com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$CatchCallback {
  public abstract void onCatch(com.github.cc11001100.weavergirl.api.interceptor.CatchInvocation);
}
```

### `plugin.AbstractPlugin$CatchInterceptorDefinitionBuilder`

```java
Compiled from "AbstractPlugin.java"
public class com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$CatchInterceptorDefinitionBuilder {
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$CatchInterceptorDefinitionBuilder onCatch(com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$CatchCallback);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$CatchInterceptorDefinitionBuilder priority(int);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$CatchInterceptorDefinitionBuilder name(java.lang.String);
  public com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition build();
}
```

### `plugin.AbstractPlugin$ExceptionCallback`

```java
Compiled from "AbstractPlugin.java"
public interface com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$ExceptionCallback {
  public abstract void onException(com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation);
}
```

### `plugin.AbstractPlugin$FieldGetCallback`

```java
Compiled from "AbstractPlugin.java"
public interface com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$FieldGetCallback {
  public abstract void onGet(com.github.cc11001100.weavergirl.api.interceptor.FieldInvocation, java.lang.Object);
}
```

### `plugin.AbstractPlugin$FieldInterceptorDefinitionBuilder`

```java
Compiled from "AbstractPlugin.java"
public class com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$FieldInterceptorDefinitionBuilder {
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$FieldInterceptorDefinitionBuilder onGet(com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$FieldGetCallback);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$FieldInterceptorDefinitionBuilder onSet(com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$FieldSetCallback);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$FieldInterceptorDefinitionBuilder priority(int);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$FieldInterceptorDefinitionBuilder name(java.lang.String);
  public com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition build();
}
```

### `plugin.AbstractPlugin$FieldSetCallback`

```java
Compiled from "AbstractPlugin.java"
public interface com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$FieldSetCallback {
  public abstract void onSet(com.github.cc11001100.weavergirl.api.interceptor.FieldInvocation, java.lang.Object, java.lang.Object);
}
```

### `plugin.AbstractPlugin$InterceptorDefinitionBuilder`

```java
Compiled from "AbstractPlugin.java"
public class com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$InterceptorDefinitionBuilder {
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$InterceptorDefinitionBuilder method(java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$InterceptorDefinitionBuilder methodPattern(java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$InterceptorDefinitionBuilder methodAnnotated(java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$InterceptorDefinitionBuilder anyMethod();
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$InterceptorDefinitionBuilder name(java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$InterceptorDefinitionBuilder priority(int);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$InterceptorDefinitionBuilder before(com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$BeforeCallback);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$InterceptorDefinitionBuilder after(com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$AfterCallback);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$InterceptorDefinitionBuilder onException(com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$ExceptionCallback);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$InterceptorDefinitionBuilder around(com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$BeforeCallback, com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$AfterCallback);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$InterceptorDefinitionBuilder around(com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$AroundCallback, com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$AfterCallback, com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$ExceptionCallback);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$InterceptorDefinitionBuilder around(com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$AroundCallback);
  public com.github.cc11001100.weavergirl.api.plugin.AbstractPlugin$InterceptorDefinitionBuilder trackCallSite(boolean);
  public com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition build();
}
```

### `plugin.InstrumentationHandle$Retransformation`

```java
Compiled from "InstrumentationHandle.java"
public interface com.github.cc11001100.weavergirl.api.plugin.InstrumentationHandle$Retransformation extends java.lang.AutoCloseable {
  public abstract int retransform(java.lang.Class<?>...);
  public abstract void close();
}
```

### `plugin.PluginHealth$Status`

```java
Compiled from "PluginHealth.java"
public final class com.github.cc11001100.weavergirl.api.plugin.PluginHealth$Status extends java.lang.Enum<com.github.cc11001100.weavergirl.api.plugin.PluginHealth$Status> {
  public static final com.github.cc11001100.weavergirl.api.plugin.PluginHealth$Status HEALTHY;
  public static final com.github.cc11001100.weavergirl.api.plugin.PluginHealth$Status DEGRADED;
  public static final com.github.cc11001100.weavergirl.api.plugin.PluginHealth$Status UNHEALTHY;
  public static com.github.cc11001100.weavergirl.api.plugin.PluginHealth$Status[] values();
  public static com.github.cc11001100.weavergirl.api.plugin.PluginHealth$Status valueOf(java.lang.String);
}
```

### `plugin.PluginMetadata$Builder`

```java
Compiled from "PluginMetadata.java"
public class com.github.cc11001100.weavergirl.api.plugin.PluginMetadata$Builder {
  public com.github.cc11001100.weavergirl.api.plugin.PluginMetadata$Builder();
  public com.github.cc11001100.weavergirl.api.plugin.PluginMetadata$Builder name(java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.PluginMetadata$Builder version(java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.PluginMetadata$Builder description(java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.PluginMetadata$Builder author(java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.PluginMetadata$Builder depend(java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.PluginMetadata$Builder require(java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.PluginMetadata$Builder export(java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.PluginMetadata$Builder export(java.lang.String, boolean);
  public com.github.cc11001100.weavergirl.api.plugin.PluginMetadata$Builder targetFramework(java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.PluginMetadata$Builder minimumAgentVersion(java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.PluginMetadata$Builder apiVersion(java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.PluginMetadata$Builder expectedSha256(java.lang.String);
  public com.github.cc11001100.weavergirl.api.plugin.PluginMetadata build();
}
```

### `plugin.PluginPerformanceTracker$PluginMetricsSnapshot`

```java
Compiled from "PluginPerformanceTracker.java"
public final class com.github.cc11001100.weavergirl.api.plugin.PluginPerformanceTracker$PluginMetricsSnapshot {
  public long getInvocationCount();
  public long getErrorCount();
  public double getAvgDurationMs();
  public long getLastInvocationAt();
  public long getLastErrorAt();
  public double getErrorRate();
}
```

## `com.github.cc11001100.weavergirl.api.pointcut`

### `pointcut.CatchPointcut`

```java
Compiled from "CatchPointcut.java"
public class com.github.cc11001100.weavergirl.api.pointcut.CatchPointcut {
  public com.github.cc11001100.weavergirl.api.pointcut.CatchPointcut(com.github.cc11001100.weavergirl.api.pointcut.Pointcut, java.lang.String);
  public static com.github.cc11001100.weavergirl.api.pointcut.CatchPointcut inClass(com.github.cc11001100.weavergirl.api.matcher.ClassMatcher, java.lang.Class<? extends java.lang.Throwable>);
  public static com.github.cc11001100.weavergirl.api.pointcut.CatchPointcut inMethod(com.github.cc11001100.weavergirl.api.pointcut.Pointcut, java.lang.Class<? extends java.lang.Throwable>);
  public com.github.cc11001100.weavergirl.api.pointcut.Pointcut getMethodPointcut();
  public java.lang.String getExceptionTypeName();
  public boolean matches(java.lang.String, java.lang.String, java.lang.Class<?>);
  public boolean matches(java.lang.Class<?>, java.lang.String, java.lang.Class<?>);
  public boolean equals(java.lang.Object);
  public int hashCode();
  public java.lang.String toString();
}
```

### `pointcut.FieldPointcut`

```java
Compiled from "FieldPointcut.java"
public class com.github.cc11001100.weavergirl.api.pointcut.FieldPointcut {
  public com.github.cc11001100.weavergirl.api.pointcut.FieldPointcut(com.github.cc11001100.weavergirl.api.pointcut.Pointcut, com.github.cc11001100.weavergirl.api.matcher.FieldMatcher);
  public static com.github.cc11001100.weavergirl.api.pointcut.FieldPointcut inClass(com.github.cc11001100.weavergirl.api.matcher.ClassMatcher, com.github.cc11001100.weavergirl.api.matcher.FieldMatcher);
  public static com.github.cc11001100.weavergirl.api.pointcut.FieldPointcut byField(com.github.cc11001100.weavergirl.api.matcher.FieldMatcher);
  public com.github.cc11001100.weavergirl.api.pointcut.Pointcut getMethodPointcut();
  public com.github.cc11001100.weavergirl.api.matcher.FieldMatcher getFieldMatcher();
  public boolean matches(java.lang.String, java.lang.String, java.lang.String, java.lang.String);
  public boolean matches(java.lang.Class<?>, java.lang.String, java.lang.String, java.lang.String);
  public boolean equals(java.lang.Object);
  public int hashCode();
  public java.lang.String toString();
}
```

### `pointcut.Pointcut`

```java
Compiled from "Pointcut.java"
public class com.github.cc11001100.weavergirl.api.pointcut.Pointcut {
  public com.github.cc11001100.weavergirl.api.pointcut.Pointcut(com.github.cc11001100.weavergirl.api.matcher.ClassMatcher, com.github.cc11001100.weavergirl.api.matcher.MethodMatcher);
  public com.github.cc11001100.weavergirl.api.pointcut.Pointcut(com.github.cc11001100.weavergirl.api.matcher.ClassMatcher, com.github.cc11001100.weavergirl.api.matcher.MethodMatcher, com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression);
  public com.github.cc11001100.weavergirl.api.pointcut.Pointcut(com.github.cc11001100.weavergirl.api.matcher.ClassMatcher, com.github.cc11001100.weavergirl.api.matcher.MethodMatcher, com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression, boolean);
  public com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression getExpression();
  public boolean isInstanceBound();
  public com.github.cc11001100.weavergirl.api.matcher.ClassMatcher getClassMatcher();
  public com.github.cc11001100.weavergirl.api.matcher.MethodMatcher getMethodMatcher();
  public boolean matches(java.lang.String, java.lang.String);
  public boolean matches(java.lang.Class<?>, java.lang.String);
  public boolean matchRuntime(java.lang.String, java.lang.String, java.lang.Class<?>[], java.lang.Object[], java.lang.Object, java.lang.Throwable);
  public boolean matchRuntime(java.lang.String, java.lang.String, java.lang.Class<?>[], java.lang.Object[], java.lang.Object, java.lang.Throwable, java.lang.Object);
  public com.github.cc11001100.weavergirl.api.pointcut.Pointcut and(com.github.cc11001100.weavergirl.api.pointcut.Pointcut);
  public com.github.cc11001100.weavergirl.api.pointcut.Pointcut or(com.github.cc11001100.weavergirl.api.pointcut.Pointcut);
  public com.github.cc11001100.weavergirl.api.pointcut.Pointcut negate();
  public com.github.cc11001100.weavergirl.api.pointcut.Pointcut pertarget();
  public com.github.cc11001100.weavergirl.api.pointcut.Pointcut perthis();
  public boolean equals(java.lang.Object);
  public int hashCode();
  public java.lang.String toString();
}
```

### `pointcut.PointcutExpression`

```java
Compiled from "PointcutExpression.java"
public class com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression {
  public static boolean isCflowTrackingRequired();
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression execution(java.lang.String, java.lang.String, java.lang.String, java.lang.String);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression atAnnotation(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression atWithin(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression within(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression subclassOf(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression implementing(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression atArgs(java.lang.String, int...);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression argsTypes(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression targetType(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression thisType(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression atTarget(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression atThis(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression getField(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression setField(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression bean(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression and(com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression, com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression or(com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression, com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression not(com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression call(java.lang.String, java.lang.String, java.lang.String, java.lang.String);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression handler(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression cflow(com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression cflowBelow(com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression withincode(com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression);
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression ifCondition(java.lang.String);
  public com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type getType();
  public java.lang.String getReturnType();
  public java.lang.String getClassPattern();
  public java.lang.String getMethodPattern();
  public java.lang.String getParamPattern();
  public java.lang.String getAnnotationClassName();
  public java.lang.String getPackageName();
  public java.lang.String getClassName();
  public java.lang.String getInterfaceName();
  public com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression getLeft();
  public com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression getRight();
  public com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression getOperand();
  public java.lang.String getArgumentAnnotationClassName();
  public int[] getArgumentIndexes();
  public java.lang.String getTargetAnnotationClassName();
  public java.lang.String getCallReturnType();
  public java.lang.String getCallClassPattern();
  public java.lang.String getCallMethodPattern();
  public java.lang.String getCallParamPattern();
  public java.lang.String getHandlerExceptionType();
  public com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression getCflowExpression();
  public java.lang.String getIfCondition();
  public boolean evaluateRuntimeCondition(java.lang.String, java.lang.String, java.lang.Object[], java.lang.Object, java.lang.Throwable);
  public boolean evaluateRuntimeCondition(java.lang.String, java.lang.String, java.lang.Object[], java.lang.Object, java.lang.Throwable, java.lang.Object);
  public static boolean enterCflow(java.lang.String, java.lang.String);
  public static void exitCflow(java.lang.String, java.lang.String);
  public static void resetCflow();
  public com.github.cc11001100.weavergirl.api.pointcut.Pointcut toPointcut();
  public com.github.cc11001100.weavergirl.api.pointcut.Pointcut toPointcutWithClassScope(com.github.cc11001100.weavergirl.api.matcher.ClassMatcher);
  public java.lang.String toString();
}
```

### `pointcut.PointcutParser`

```java
Compiled from "PointcutParser.java"
public class com.github.cc11001100.weavergirl.api.pointcut.PointcutParser {
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutParser getInstance();
  public com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression parse(java.lang.String);
}
```

### `pointcut.PointcutExpression$CflowContext`

```java
Compiled from "PointcutExpression.java"
public final class com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$CflowContext {
  public com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$CflowContext();
}
```

### `pointcut.PointcutExpression$Type`

```java
Compiled from "PointcutExpression.java"
public final class com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type extends java.lang.Enum<com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type> {
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type EXECUTION;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type AT_ANNOTATION;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type AT_WITHIN;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type WITHIN;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type SUBCLASS_OF;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type IMPLEMENTING;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type AT_ARGS;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type AT_TARGET;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type CALL;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type HANDLER;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type AND;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type OR;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type NOT;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type CFLOW;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type IF;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type ARGS;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type TARGET;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type THIS;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type CFLOW_BELOW;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type WITHIN_CODE;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type AT_THIS;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type GET_FIELD;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type SET_FIELD;
  public static final com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type BEAN;
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type[] values();
  public static com.github.cc11001100.weavergirl.api.pointcut.PointcutExpression$Type valueOf(java.lang.String);
}
```

## `com.github.cc11001100.weavergirl.api.registry`

### `registry.InterceptorRegistry`

```java
Compiled from "InterceptorRegistry.java"
public interface com.github.cc11001100.weavergirl.api.registry.InterceptorRegistry {
  public abstract void register(com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition);
  public abstract boolean unregister(java.lang.String);
  public abstract java.util.List<com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition> getInterceptorsForClass(java.lang.String);
  public abstract java.util.List<com.github.cc11001100.weavergirl.api.interceptor.InterceptorDefinition> getAllDefinitions();
  public default void clear();
}
```

## `com.github.cc11001100.weavergirl.api.sampling`

### `sampling.FixedSamplingStrategy`

```java
Compiled from "FixedSamplingStrategy.java"
public class com.github.cc11001100.weavergirl.api.sampling.FixedSamplingStrategy implements com.github.cc11001100.weavergirl.api.sampling.SamplingStrategy {
  public com.github.cc11001100.weavergirl.api.sampling.FixedSamplingStrategy(int);
  public java.lang.String name();
  public boolean shouldSample();
  public void reset();
  public void setRate(int);
  public int getRate();
}
```

### `sampling.ProbabilisticSamplingStrategy`

```java
Compiled from "ProbabilisticSamplingStrategy.java"
public class com.github.cc11001100.weavergirl.api.sampling.ProbabilisticSamplingStrategy implements com.github.cc11001100.weavergirl.api.sampling.SamplingStrategy {
  public com.github.cc11001100.weavergirl.api.sampling.ProbabilisticSamplingStrategy(double);
  public java.lang.String name();
  public boolean shouldSample();
  public void reset();
  public void setProbability(double);
  public double getProbability();
  public double getActualRate();
}
```

### `sampling.SamplingStrategy`

```java
Compiled from "SamplingStrategy.java"
public interface com.github.cc11001100.weavergirl.api.sampling.SamplingStrategy {
  public abstract java.lang.String name();
  public abstract boolean shouldSample();
  public default void updateMetrics(long, double);
  public default void reset();
}
```

### `sampling.SamplingStrategyRegistry`

```java
Compiled from "SamplingStrategyRegistry.java"
public final class com.github.cc11001100.weavergirl.api.sampling.SamplingStrategyRegistry {
  public static void register(com.github.cc11001100.weavergirl.api.sampling.SamplingStrategy);
  public static boolean unregister(com.github.cc11001100.weavergirl.api.sampling.SamplingStrategy);
  public static void clear();
  public static com.github.cc11001100.weavergirl.api.sampling.SamplingStrategy get(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.sampling.SamplingStrategy getActive();
  public static boolean setActive(java.lang.String);
  public static java.lang.String getActiveName();
  public static java.util.Set<java.lang.String> getStrategyNames();
  public static boolean decide();
  public static long getSampled();
  public static long getDropped();
  public static long getFailures();
}
```

## `com.github.cc11001100.weavergirl.api.security`

### `security.AuditRecord`

```java
Compiled from "AuditRecord.java"
public class com.github.cc11001100.weavergirl.api.security.AuditRecord {
  public com.github.cc11001100.weavergirl.api.security.AuditRecord(long, java.lang.String, java.lang.String, java.lang.String, java.lang.String, java.util.Map<java.lang.String, java.lang.String>);
  public long getTimestamp();
  public java.lang.String getOperation();
  public java.lang.String getPrincipal();
  public java.lang.String getTarget();
  public java.lang.String getResult();
  public java.util.Map<java.lang.String, java.lang.String> getDetails();
  public java.lang.String toString();
  public static com.github.cc11001100.weavergirl.api.security.AuditRecord$Builder builder();
}
```

### `security.SecurityAuditLog`

```java
Compiled from "SecurityAuditLog.java"
public final class com.github.cc11001100.weavergirl.api.security.SecurityAuditLog {
  public static void record(com.github.cc11001100.weavergirl.api.security.AuditRecord);
  public static void recordInterception(java.lang.String, java.lang.String, boolean);
  public static void recordConfigChange(java.lang.String, java.lang.String, java.lang.String, java.lang.String);
  public static java.util.List<com.github.cc11001100.weavergirl.api.security.AuditRecord> getRecords();
  public static java.util.List<com.github.cc11001100.weavergirl.api.security.AuditRecord> getRecords(java.lang.String);
  public static void setPolicy(com.github.cc11001100.weavergirl.api.security.SecurityPolicy);
  public static com.github.cc11001100.weavergirl.api.security.SecurityPolicy getPolicy();
  public static boolean isInterceptionAllowed(java.lang.String, java.lang.String);
  public static void clear();
  public static int size();
}
```

### `security.SecurityPolicy`

```java
Compiled from "SecurityPolicy.java"
public class com.github.cc11001100.weavergirl.api.security.SecurityPolicy {
  public boolean isClassAllowed(java.lang.String);
  public boolean isMethodAllowed(java.lang.String, java.lang.String);
  public boolean shouldAuditAll();
  public java.util.List<java.lang.String> getAllowPatterns();
  public java.util.List<java.lang.String> getDenyPatterns();
  public static com.github.cc11001100.weavergirl.api.security.SecurityPolicy$Builder builder();
}
```

### `security.AuditRecord$Builder`

```java
Compiled from "AuditRecord.java"
public class com.github.cc11001100.weavergirl.api.security.AuditRecord$Builder {
  public com.github.cc11001100.weavergirl.api.security.AuditRecord$Builder();
  public com.github.cc11001100.weavergirl.api.security.AuditRecord$Builder timestamp(long);
  public com.github.cc11001100.weavergirl.api.security.AuditRecord$Builder operation(java.lang.String);
  public com.github.cc11001100.weavergirl.api.security.AuditRecord$Builder principal(java.lang.String);
  public com.github.cc11001100.weavergirl.api.security.AuditRecord$Builder target(java.lang.String);
  public com.github.cc11001100.weavergirl.api.security.AuditRecord$Builder result(java.lang.String);
  public com.github.cc11001100.weavergirl.api.security.AuditRecord$Builder detail(java.lang.String, java.lang.String);
  public com.github.cc11001100.weavergirl.api.security.AuditRecord build();
}
```

### `security.SecurityPolicy$Builder`

```java
Compiled from "SecurityPolicy.java"
public class com.github.cc11001100.weavergirl.api.security.SecurityPolicy$Builder {
  public com.github.cc11001100.weavergirl.api.security.SecurityPolicy$Builder();
  public com.github.cc11001100.weavergirl.api.security.SecurityPolicy$Builder allowPattern(java.lang.String);
  public com.github.cc11001100.weavergirl.api.security.SecurityPolicy$Builder denyPattern(java.lang.String);
  public com.github.cc11001100.weavergirl.api.security.SecurityPolicy$Builder defaultAllow(boolean);
  public com.github.cc11001100.weavergirl.api.security.SecurityPolicy$Builder auditAllInterceptions(boolean);
  public com.github.cc11001100.weavergirl.api.security.SecurityPolicy build();
}
```

## `com.github.cc11001100.weavergirl.api.status`

### `status.AgentStatusHolder`

```java
Compiled from "AgentStatusHolder.java"
public final class com.github.cc11001100.weavergirl.api.status.AgentStatusHolder {
  public static void set(com.github.cc11001100.weavergirl.api.status.AgentStatusView);
  public static com.github.cc11001100.weavergirl.api.status.AgentStatusView get();
}
```

### `status.AgentStatusView`

```java
Compiled from "AgentStatusView.java"
public interface com.github.cc11001100.weavergirl.api.status.AgentStatusView {
  public abstract long getTransformationCount();
  public abstract long getTransformationErrorCount();
  public abstract long getInterceptorInvocationCount();
  public abstract long getInterceptorErrorCount();
  public abstract int getRegisteredInterceptorCount();
  public default java.util.Map<java.lang.String, ? extends com.github.cc11001100.weavergirl.api.status.InterceptorMetricsView> getInterceptorMetrics();
}
```

### `status.InterceptorMetricsView`

```java
Compiled from "InterceptorMetricsView.java"
public interface com.github.cc11001100.weavergirl.api.status.InterceptorMetricsView {
  public abstract long getInvocations();
  public abstract long getErrors();
  public abstract long getTotalNanos();
  public abstract long getMaxNanos();
  public abstract long getSlowCalls();
  public abstract double getAverageNanos();
  public abstract double estimatePercentile(double);
  public default long[] getLatencyBucketBoundsNanos();
  public default long[] getLatencyBucketCounts();
}
```

## `com.github.cc11001100.weavergirl.api.taint`

### `taint.CommandExecutionSink`

```java
Compiled from "CommandExecutionSink.java"
public final class com.github.cc11001100.weavergirl.api.taint.CommandExecutionSink {
  public static void observe(java.lang.String);
  public static void observe(java.lang.String...);
  public static void observe(java.util.List<java.lang.String>);
}
```

### `taint.HttpSourceCapture`

```java
Compiled from "HttpSourceCapture.java"
public final class com.github.cc11001100.weavergirl.api.taint.HttpSourceCapture {
  public static void captureParameter(java.lang.String, java.lang.String);
  public static void captureHeader(java.lang.String, java.lang.String);
  public static void captureCookie(java.lang.String, java.lang.String);
  public static void captureUri(java.lang.String);
  public static void captureRequest(java.lang.Object);
}
```

### `taint.SqlExecutionSink`

```java
Compiled from "SqlExecutionSink.java"
public final class com.github.cc11001100.weavergirl.api.taint.SqlExecutionSink {
  public static void observe(java.lang.String);
}
```

### `taint.Taint`

```java
Compiled from "Taint.java"
public final class com.github.cc11001100.weavergirl.api.taint.Taint {
  public static final java.lang.String SINK_COMMAND;
  public static final java.lang.String SINK_SQL;
  public static final java.lang.String PARAMETER_PREFIX;
  public static final java.lang.String HEADER_PREFIX;
  public static final java.lang.String COOKIE_PREFIX;
  public static final java.lang.String URI_LABEL;
  public static final java.lang.String PATH_LABEL;
  public static final java.lang.String QUERY_LABEL;
  public static void openScope();
  public static void closeScope();
  public static boolean hasScope();
  public static long currentScopeId();
  public static void tag(java.lang.Object, java.lang.String);
  public static boolean untaint(java.lang.Object);
  public static boolean untaint(java.lang.Object, java.lang.String);
  public static int untaintAll(java.lang.Object...);
  public static java.lang.Object captureContext();
  public static void restoreContext(java.lang.Object);
  public static java.lang.Runnable wrap(java.lang.Runnable);
  public static <V> java.util.concurrent.Callable<V> wrap(java.util.concurrent.Callable<V>);
  public static void propagate(java.lang.Object, java.lang.Object);
  public static boolean sink(java.lang.String, java.lang.Object...);
  public static boolean isTainted(java.lang.Object);
  public static boolean hasSource(java.lang.Object, java.lang.String);
  public static java.util.List<java.lang.String> sources(java.lang.Object);
  public static java.util.List<com.github.cc11001100.weavergirl.api.taint.TaintRange> ranges(java.lang.Object);
}
```

### `taint.TaintBridge`

```java
Compiled from "TaintBridge.java"
public final class com.github.cc11001100.weavergirl.api.taint.TaintBridge {
  public static final java.lang.String SINK_COMMAND;
  public static final java.lang.String SINK_SQL;
  public static final java.lang.String PARAMETER_PREFIX;
  public static final java.lang.String HEADER_PREFIX;
  public static final java.lang.String COOKIE_PREFIX;
  public static final java.lang.String URI_LABEL;
  public static final java.lang.String PATH_LABEL;
  public static final java.lang.String QUERY_LABEL;
  public static volatile boolean suppressProcessStart;
  public static void addObserver(com.github.cc11001100.weavergirl.api.taint.TaintBridge$SinkObserver);
  public static void removeObserver(com.github.cc11001100.weavergirl.api.taint.TaintBridge$SinkObserver);
  public static boolean tryEnter();
  public static void leave();
  public static void release(boolean);
  public static boolean isSameInstance(java.lang.Object, java.lang.Object);
  public static boolean beginExecObservation();
  public static void endExecObservation();
  public static void openScope();
  public static void closeScope();
  public static void tag(java.lang.Object, java.lang.String);
  public static boolean hasScope();
  public static long currentScopeId();
  public static boolean isTainted(java.lang.Object);
  public static boolean hasSource(java.lang.Object, java.lang.String);
  public static java.util.List<java.lang.String> sources(java.lang.Object);
  public static boolean clear(java.lang.Object);
  public static boolean clear(java.lang.Object, java.lang.String);
  public static java.util.ArrayList<com.github.cc11001100.weavergirl.api.taint.TaintBridge$Range> lookup(java.lang.Object);
  public static void emit(java.lang.String, java.lang.String);
  public static void emitValue(java.lang.String, java.lang.Object);
  public static java.lang.Object emptySnapshot();
  public static java.lang.Runnable wrap(java.lang.Runnable);
  public static <V> java.util.concurrent.Callable<V> wrap(java.util.concurrent.Callable<V>);
  public static java.lang.Object capture();
  public static void restore(java.lang.Object);
}
```

### `taint.TaintConcat`

```java
Compiled from "TaintConcat.java"
public final class com.github.cc11001100.weavergirl.api.taint.TaintConcat {
  public static java.lang.String propagate(java.lang.String, java.lang.String, java.lang.Object[]);
}
```

### `taint.TaintFindings`

```java
Compiled from "TaintFindings.java"
public final class com.github.cc11001100.weavergirl.api.taint.TaintFindings {
  public static final java.lang.String EVENT_TYPE;
  public static void install();
}
```

### `taint.TaintPropagation`

```java
Compiled from "TaintPropagation.java"
public final class com.github.cc11001100.weavergirl.api.taint.TaintPropagation {
  public static void propagateSliceCopy(java.lang.CharSequence, java.lang.CharSequence);
  public static void propagateConcat(java.lang.String, java.lang.CharSequence...);
  public static void propagateSubstring(java.lang.String, java.lang.CharSequence, int, int);
  public static void propagateSubstring(java.lang.String, java.lang.CharSequence, int);
  public static void propagateAppend(java.lang.CharSequence, java.lang.CharSequence, int);
  public static void propagateAppendSlice(java.lang.CharSequence, java.lang.CharSequence, int, int, int);
  public static void propagateAppendObject(java.lang.CharSequence, java.lang.Object, int, int);
  public static void propagateAppendArray(java.lang.CharSequence, java.lang.Object, int, int, int);
  public static void propagateToCharArray(char[], java.lang.CharSequence);
  public static void propagateArrayCopy(java.lang.Object, java.lang.Object, int, int);
  public static void propagateToCharArray(char[], java.lang.CharSequence, int, int, int);
  public static void propagateFromCharArray(java.lang.String, char[], int, int);
  public static void propagateFromArray(java.lang.String, java.lang.Object[]);
  public static void propagateSetCharAt(java.lang.CharSequence, int);
  public static void propagateToString(java.lang.String, java.lang.CharSequence);
  public static void propagateFormat(java.lang.String, java.lang.Object[]);
  public static void propagateSplit(java.lang.String[], java.lang.CharSequence);
  public static void propagateFormatArray(java.lang.String, java.lang.CharSequence, java.lang.Object[]);
  public static void propagate(java.lang.Object, java.lang.Object);
  public static void propagateTransform(java.lang.CharSequence, java.lang.Object...);
  public static void propagateJoin(java.lang.CharSequence, java.lang.Object...);
  public static void propagateDelete(java.lang.CharSequence, int, int, int);
  public static void propagateInsert(java.lang.CharSequence, int, java.lang.CharSequence, int);
  public static void propagateInsertValue(java.lang.CharSequence, int, java.lang.Object, int);
  public static void propagateInsertArray(java.lang.CharSequence, int, char[], int, int, int);
  public static void propagateReplace(java.lang.CharSequence, int, int, java.lang.CharSequence, int);
  public static void propagateSetLength(java.lang.CharSequence, int);
  public static void propagateReverse(java.lang.CharSequence);
  public static boolean observeSink(java.lang.String, java.lang.Object...);
  public static void observeCommand(java.lang.String);
  public static void observeCommandList(java.util.List<?>);
  public static void observeCommandValue(java.lang.Object);
  public static void observeSql(java.lang.String);
}
```

### `taint.TaintRange`

```java
Compiled from "TaintRange.java"
public final class com.github.cc11001100.weavergirl.api.taint.TaintRange {
  public com.github.cc11001100.weavergirl.api.taint.TaintRange(int, int, java.lang.String);
  public int getStart();
  public int getEnd();
  public java.lang.String getSource();
}
```

### `taint.TaintSanitizerInterceptor`

```java
Compiled from "TaintSanitizerInterceptor.java"
public final class com.github.cc11001100.weavergirl.api.taint.TaintSanitizerInterceptor implements com.github.cc11001100.weavergirl.api.interceptor.Interceptor {
  public static com.github.cc11001100.weavergirl.api.taint.TaintSanitizerInterceptor returnValue();
  public static com.github.cc11001100.weavergirl.api.taint.TaintSanitizerInterceptor argument(int);
  public static com.github.cc11001100.weavergirl.api.taint.TaintSanitizerInterceptor returnValueAndArgument(int);
  public void after(com.github.cc11001100.weavergirl.api.interceptor.MethodInvocation);
}
```

### `taint.TaintBridge$Range`

```java
Compiled from "TaintBridge.java"
public final class com.github.cc11001100.weavergirl.api.taint.TaintBridge$Range {
  public final int start;
  public final int end;
  public final java.lang.String source;
}
```

### `taint.TaintBridge$SinkObserver`

```java
Compiled from "TaintBridge.java"
public interface com.github.cc11001100.weavergirl.api.taint.TaintBridge$SinkObserver {
  public abstract void onFinding(java.lang.String, java.lang.String, java.lang.String, int, int);
}
```

### `taint.TaintBridge$WrappedCallable`

```java
Compiled from "TaintBridge.java"
public final class com.github.cc11001100.weavergirl.api.taint.TaintBridge$WrappedCallable<V> implements java.util.concurrent.Callable<V> {
  public V call() throws java.lang.Exception;
  public java.lang.String toString();
}
```

### `taint.TaintBridge$WrappedRunnable`

```java
Compiled from "TaintBridge.java"
public final class com.github.cc11001100.weavergirl.api.taint.TaintBridge$WrappedRunnable implements java.lang.Runnable {
  public void run();
  public java.lang.String toString();
}
```

## `com.github.cc11001100.weavergirl.api.tenant`

### `tenant.TenantConfig`

```java
Compiled from "TenantConfig.java"
public class com.github.cc11001100.weavergirl.api.tenant.TenantConfig {
  public java.lang.String getTenantId();
  public int getSamplingRate();
  public int getMaxRate();
  public long getThresholdInvocationsPerSecond();
  public java.util.Map<java.lang.String, java.lang.String> getCustomProperties();
  public java.lang.String getCustomProperty(java.lang.String);
  public java.lang.String getCustomProperty(java.lang.String, java.lang.String);
  public static com.github.cc11001100.weavergirl.api.tenant.TenantConfig$Builder builder();
}
```

### `tenant.TenantConfigRegistry`

```java
Compiled from "TenantConfigRegistry.java"
public final class com.github.cc11001100.weavergirl.api.tenant.TenantConfigRegistry {
  public static void register(com.github.cc11001100.weavergirl.api.tenant.TenantConfig);
  public static com.github.cc11001100.weavergirl.api.tenant.TenantConfig get(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.tenant.TenantConfig getCurrent();
  public static com.github.cc11001100.weavergirl.api.tenant.TenantConfig unregister(java.lang.String);
  public static java.util.Set<java.lang.String> getRegisteredTenantIds();
  public static void clear();
  public static int size();
}
```

### `tenant.TenantContext`

```java
Compiled from "TenantContext.java"
public final class com.github.cc11001100.weavergirl.api.tenant.TenantContext {
  public static void setTenantId(java.lang.String);
  public static java.lang.String getTenantId();
  public static void setTenantGroup(java.lang.String);
  public static java.lang.String getTenantGroup();
  public static boolean isSet();
  public static void clear();
  public static com.github.cc11001100.weavergirl.api.tenant.TenantSnapshot capture();
  public static void restore(com.github.cc11001100.weavergirl.api.tenant.TenantSnapshot);
}
```

### `tenant.TenantSnapshot`

```java
Compiled from "TenantSnapshot.java"
public final class com.github.cc11001100.weavergirl.api.tenant.TenantSnapshot {
  public com.github.cc11001100.weavergirl.api.tenant.TenantSnapshot(java.lang.String, java.lang.String);
  public java.lang.String getTenantId();
  public java.lang.String getTenantGroup();
  public boolean hasTenant();
  public java.lang.String toString();
}
```

### `tenant.TenantConfig$Builder`

```java
Compiled from "TenantConfig.java"
public class com.github.cc11001100.weavergirl.api.tenant.TenantConfig$Builder {
  public com.github.cc11001100.weavergirl.api.tenant.TenantConfig$Builder();
  public com.github.cc11001100.weavergirl.api.tenant.TenantConfig$Builder tenantId(java.lang.String);
  public com.github.cc11001100.weavergirl.api.tenant.TenantConfig$Builder samplingRate(int);
  public com.github.cc11001100.weavergirl.api.tenant.TenantConfig$Builder maxRate(int);
  public com.github.cc11001100.weavergirl.api.tenant.TenantConfig$Builder thresholdInvocationsPerSecond(long);
  public com.github.cc11001100.weavergirl.api.tenant.TenantConfig$Builder customProperty(java.lang.String, java.lang.String);
  public com.github.cc11001100.weavergirl.api.tenant.TenantConfig build();
}
```

## `com.github.cc11001100.weavergirl.api.topology`

### `topology.ServiceEdge`

```java
Compiled from "ServiceEdge.java"
public class com.github.cc11001100.weavergirl.api.topology.ServiceEdge {
  public com.github.cc11001100.weavergirl.api.topology.ServiceEdge(java.lang.String, java.lang.String, java.lang.String, long, long, double);
  public java.lang.String getSource();
  public java.lang.String getTarget();
  public java.lang.String getProtocol();
  public long getCallCount();
  public long getErrorCount();
  public double getAvgLatencyMs();
  public double getErrorRate();
  public java.lang.String toString();
}
```

### `topology.ServiceNode`

```java
Compiled from "ServiceNode.java"
public class com.github.cc11001100.weavergirl.api.topology.ServiceNode {
  public com.github.cc11001100.weavergirl.api.topology.ServiceNode(java.lang.String, java.lang.String, java.util.Map<java.lang.String, java.lang.String>);
  public com.github.cc11001100.weavergirl.api.topology.ServiceNode(java.lang.String, java.lang.String);
  public java.lang.String getName();
  public java.lang.String getType();
  public java.util.Map<java.lang.String, java.lang.String> getMetadata();
  public boolean equals(java.lang.Object);
  public int hashCode();
  public java.lang.String toString();
}
```

### `topology.TopologyGraph`

```java
Compiled from "TopologyGraph.java"
public final class com.github.cc11001100.weavergirl.api.topology.TopologyGraph {
  public static void addNode(com.github.cc11001100.weavergirl.api.topology.ServiceNode);
  public static void recordCall(java.lang.String, java.lang.String, java.lang.String, long, boolean);
  public static java.util.Collection<com.github.cc11001100.weavergirl.api.topology.ServiceNode> getNodes();
  public static java.util.List<com.github.cc11001100.weavergirl.api.topology.ServiceEdge> getEdges();
  public static java.util.List<com.github.cc11001100.weavergirl.api.topology.ServiceEdge> getOutgoingEdges(java.lang.String);
  public static java.util.List<com.github.cc11001100.weavergirl.api.topology.ServiceEdge> getIncomingEdges(java.lang.String);
  public static int nodeCount();
  public static int edgeCount();
  public static void clear();
  public static java.lang.String toText();
}
```

## `com.github.cc11001100.weavergirl.api.tracing`

### `tracing.CompositeSpanCompletionListener`

```java
Compiled from "CompositeSpanCompletionListener.java"
public class com.github.cc11001100.weavergirl.api.tracing.CompositeSpanCompletionListener implements com.github.cc11001100.weavergirl.api.tracing.SpanCompletionListener {
  public com.github.cc11001100.weavergirl.api.tracing.CompositeSpanCompletionListener();
  public void addListener(com.github.cc11001100.weavergirl.api.tracing.SpanCompletionListener);
  public void removeListener(com.github.cc11001100.weavergirl.api.tracing.SpanCompletionListener);
  public int size();
  public java.util.List<com.github.cc11001100.weavergirl.api.tracing.SpanCompletionListener> getListeners();
  public void onSpanComplete(com.github.cc11001100.weavergirl.api.tracing.SpanContext, long);
}
```

### `tracing.SpanCompletionListener`

```java
Compiled from "SpanCompletionListener.java"
public interface com.github.cc11001100.weavergirl.api.tracing.SpanCompletionListener {
  public abstract void onSpanComplete(com.github.cc11001100.weavergirl.api.tracing.SpanContext, long);
}
```

### `tracing.SpanContext`

```java
Compiled from "SpanContext.java"
public class com.github.cc11001100.weavergirl.api.tracing.SpanContext {
  public java.lang.String getTraceId();
  public java.lang.String getSpanId();
  public java.lang.String getParentSpanId();
  public boolean isSampled();
  public java.util.Map<java.lang.String, java.lang.String> getBaggage();
  public java.lang.String getBaggageItem(java.lang.String);
  public java.util.Map<java.lang.String, java.lang.String> getAttributes();
  public java.lang.String getAttribute(java.lang.String);
  public boolean isRoot();
  public long getStartTimeMs();
  public java.lang.String getOperationName();
  public java.lang.String getErrorStatus();
  public com.github.cc11001100.weavergirl.api.tracing.SpanContext newChild(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.tracing.SpanContext$Builder builder();
  public com.github.cc11001100.weavergirl.api.tracing.SpanContext$Builder toBuilder();
  public java.lang.String toString();
}
```

### `tracing.SpanLink`

```java
Compiled from "SpanLink.java"
public class com.github.cc11001100.weavergirl.api.tracing.SpanLink {
  public java.lang.String getTraceId();
  public java.lang.String getSpanId();
  public java.util.Map<java.lang.String, java.lang.String> getAttributes();
  public com.github.cc11001100.weavergirl.api.tracing.SpanReferenceType getReferenceType();
  public static com.github.cc11001100.weavergirl.api.tracing.SpanLink$Builder builder();
  public java.lang.String toString();
}
```

### `tracing.SpanProcessor`

```java
Compiled from "SpanProcessor.java"
public interface com.github.cc11001100.weavergirl.api.tracing.SpanProcessor {
  public abstract java.lang.String name();
  public abstract com.github.cc11001100.weavergirl.api.tracing.SpanContext process(com.github.cc11001100.weavergirl.api.tracing.SpanContext);
  public default int priority();
}
```

### `tracing.SpanProcessorStats`

```java
Compiled from "SpanProcessorStats.java"
public final class com.github.cc11001100.weavergirl.api.tracing.SpanProcessorStats {
  public com.github.cc11001100.weavergirl.api.tracing.SpanProcessorStats(java.lang.String, long, long, long);
  public java.lang.String getName();
  public long getProcessed();
  public long getDropped();
  public long getFailures();
}
```

### `tracing.SpanProcessors`

```java
Compiled from "SpanProcessors.java"
public final class com.github.cc11001100.weavergirl.api.tracing.SpanProcessors {
  public static void register(com.github.cc11001100.weavergirl.api.tracing.SpanProcessor);
  public static void unregister(com.github.cc11001100.weavergirl.api.tracing.SpanProcessor);
  public static java.util.List<com.github.cc11001100.weavergirl.api.tracing.SpanProcessor> getProcessors();
  public static java.util.Map<java.lang.String, com.github.cc11001100.weavergirl.api.tracing.SpanProcessorStats> getStats();
  public static void clear();
  public static com.github.cc11001100.weavergirl.api.tracing.SpanContext apply(com.github.cc11001100.weavergirl.api.tracing.SpanContext);
}
```

### `tracing.SpanReferenceType`

```java
Compiled from "SpanReferenceType.java"
public final class com.github.cc11001100.weavergirl.api.tracing.SpanReferenceType extends java.lang.Enum<com.github.cc11001100.weavergirl.api.tracing.SpanReferenceType> {
  public static final com.github.cc11001100.weavergirl.api.tracing.SpanReferenceType CHILD_OF;
  public static final com.github.cc11001100.weavergirl.api.tracing.SpanReferenceType FOLLOWS_FROM;
  public static com.github.cc11001100.weavergirl.api.tracing.SpanReferenceType[] values();
  public static com.github.cc11001100.weavergirl.api.tracing.SpanReferenceType valueOf(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.tracing.SpanReferenceType fromString(java.lang.String);
}
```

### `tracing.TraceCallable`

```java
Compiled from "TraceCallable.java"
public class com.github.cc11001100.weavergirl.api.tracing.TraceCallable<V> implements java.util.concurrent.Callable<V> {
  public com.github.cc11001100.weavergirl.api.tracing.TraceCallable(java.util.concurrent.Callable<V>);
  public V call() throws java.lang.Exception;
}
```

### `tracing.TraceExecutorService`

```java
Compiled from "TraceExecutorService.java"
public class com.github.cc11001100.weavergirl.api.tracing.TraceExecutorService implements java.util.concurrent.ExecutorService {
  public com.github.cc11001100.weavergirl.api.tracing.TraceExecutorService(java.util.concurrent.ExecutorService);
  public void execute(java.lang.Runnable);
  public <T> java.util.concurrent.Future<T> submit(java.util.concurrent.Callable<T>);
  public java.util.concurrent.Future<?> submit(java.lang.Runnable);
  public <T> java.util.concurrent.Future<T> submit(java.lang.Runnable, T);
  public <T> java.util.List<java.util.concurrent.Future<T>> invokeAll(java.util.Collection<? extends java.util.concurrent.Callable<T>>) throws java.lang.InterruptedException;
  public <T> java.util.List<java.util.concurrent.Future<T>> invokeAll(java.util.Collection<? extends java.util.concurrent.Callable<T>>, long, java.util.concurrent.TimeUnit) throws java.lang.InterruptedException;
  public <T> T invokeAny(java.util.Collection<? extends java.util.concurrent.Callable<T>>) throws java.lang.InterruptedException, java.util.concurrent.ExecutionException;
  public <T> T invokeAny(java.util.Collection<? extends java.util.concurrent.Callable<T>>, long, java.util.concurrent.TimeUnit) throws java.lang.InterruptedException, java.util.concurrent.ExecutionException, java.util.concurrent.TimeoutException;
  public void shutdown();
  public java.util.List<java.lang.Runnable> shutdownNow();
  public boolean isShutdown();
  public boolean isTerminated();
  public boolean awaitTermination(long, java.util.concurrent.TimeUnit) throws java.lang.InterruptedException;
  public static com.github.cc11001100.weavergirl.api.tracing.TraceExecutorService wrap(java.util.concurrent.ExecutorService);
}
```

### `tracing.TraceRunnable`

```java
Compiled from "TraceRunnable.java"
public class com.github.cc11001100.weavergirl.api.tracing.TraceRunnable implements java.lang.Runnable {
  public com.github.cc11001100.weavergirl.api.tracing.TraceRunnable(java.lang.Runnable);
  public void run();
  public static com.github.cc11001100.weavergirl.api.tracing.TraceRunnable wrap(java.lang.Runnable);
}
```

### `tracing.Tracer`

```java
Compiled from "Tracer.java"
public final class com.github.cc11001100.weavergirl.api.tracing.Tracer {
  public static final java.lang.String TRACEPARENT_HEADER;
  public static final java.lang.String BAGGAGE_HEADER;
  public static final java.lang.String SPAN_KIND_ATTRIBUTE;
  public static void setCompletionListener(com.github.cc11001100.weavergirl.api.tracing.SpanCompletionListener);
  public static void addCompletionListener(com.github.cc11001100.weavergirl.api.tracing.SpanCompletionListener);
  public static void removeCompletionListener(com.github.cc11001100.weavergirl.api.tracing.SpanCompletionListener);
  public static void setCurrentSpan(com.github.cc11001100.weavergirl.api.tracing.SpanContext);
  public static com.github.cc11001100.weavergirl.api.tracing.SpanContext getCurrentSpan();
  public static boolean hasCurrentSpan();
  public static void clearCurrentSpan();
  public static com.github.cc11001100.weavergirl.api.tracing.SpanContext startSpan();
  public static com.github.cc11001100.weavergirl.api.tracing.SpanContext startSpan(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.tracing.SpanContext startChildSpan();
  public static com.github.cc11001100.weavergirl.api.tracing.SpanContext startChildSpan(java.lang.String);
  public static com.github.cc11001100.weavergirl.api.tracing.SpanContext endSpan(java.lang.String, java.lang.String);
  public static com.github.cc11001100.weavergirl.api.tracing.TracingSnapshot capture();
  public static void restore(com.github.cc11001100.weavergirl.api.tracing.TracingSnapshot);
  public static void inject(com.github.cc11001100.weavergirl.api.tracing.SpanContext, java.util.Map<java.lang.String, java.lang.String>);
  public static com.github.cc11001100.weavergirl.api.tracing.SpanContext extract(java.util.Map<java.lang.String, java.lang.String>);
  public static void setBaggage(java.lang.String, java.lang.String);
  public static java.lang.String getBaggage(java.lang.String);
  public static void setAttribute(java.lang.String, java.lang.String);
  public static java.lang.String getAttribute(java.lang.String);
  public static void recordException(java.lang.Throwable);
}
```

### `tracing.TracingMetrics`

```java
Compiled from "TracingMetrics.java"
public final class com.github.cc11001100.weavergirl.api.tracing.TracingMetrics {
  public static void recordSpanStarted();
  public static void recordSpanEnded();
  public static void recordSpanDropped();
  public static void recordSpanPublished();
  public static long getStarted();
  public static long getEnded();
  public static long getDropped();
  public static long getPublished();
  public static void reset();
}
```

### `tracing.TracingSnapshot`

```java
Compiled from "TracingSnapshot.java"
public final class com.github.cc11001100.weavergirl.api.tracing.TracingSnapshot {
  public com.github.cc11001100.weavergirl.api.tracing.TracingSnapshot(com.github.cc11001100.weavergirl.api.tracing.SpanContext);
  public com.github.cc11001100.weavergirl.api.tracing.SpanContext getSpanContext();
  public boolean hasSpan();
}
```

### `tracing.SpanContext$Builder`

```java
Compiled from "SpanContext.java"
public class com.github.cc11001100.weavergirl.api.tracing.SpanContext$Builder {
  public com.github.cc11001100.weavergirl.api.tracing.SpanContext$Builder();
  public com.github.cc11001100.weavergirl.api.tracing.SpanContext$Builder traceId(java.lang.String);
  public com.github.cc11001100.weavergirl.api.tracing.SpanContext$Builder spanId(java.lang.String);
  public com.github.cc11001100.weavergirl.api.tracing.SpanContext$Builder parentSpanId(java.lang.String);
  public com.github.cc11001100.weavergirl.api.tracing.SpanContext$Builder sampled(boolean);
  public com.github.cc11001100.weavergirl.api.tracing.SpanContext$Builder baggage(java.lang.String, java.lang.String);
  public com.github.cc11001100.weavergirl.api.tracing.SpanContext$Builder baggage(java.util.Map<java.lang.String, java.lang.String>);
  public com.github.cc11001100.weavergirl.api.tracing.SpanContext$Builder startTimeMs(long);
  public com.github.cc11001100.weavergirl.api.tracing.SpanContext$Builder operationName(java.lang.String);
  public com.github.cc11001100.weavergirl.api.tracing.SpanContext$Builder errorStatus(java.lang.String);
  public com.github.cc11001100.weavergirl.api.tracing.SpanContext$Builder attribute(java.lang.String, java.lang.String);
  public com.github.cc11001100.weavergirl.api.tracing.SpanContext$Builder removeAttribute(java.lang.String);
  public com.github.cc11001100.weavergirl.api.tracing.SpanContext$Builder attributes(java.util.Map<java.lang.String, java.lang.String>);
  public com.github.cc11001100.weavergirl.api.tracing.SpanContext build();
}
```

### `tracing.SpanLink$Builder`

```java
Compiled from "SpanLink.java"
public class com.github.cc11001100.weavergirl.api.tracing.SpanLink$Builder {
  public com.github.cc11001100.weavergirl.api.tracing.SpanLink$Builder();
  public com.github.cc11001100.weavergirl.api.tracing.SpanLink$Builder traceId(java.lang.String);
  public com.github.cc11001100.weavergirl.api.tracing.SpanLink$Builder spanId(java.lang.String);
  public com.github.cc11001100.weavergirl.api.tracing.SpanLink$Builder referenceType(com.github.cc11001100.weavergirl.api.tracing.SpanReferenceType);
  public com.github.cc11001100.weavergirl.api.tracing.SpanLink$Builder attribute(java.lang.String, java.lang.String);
  public com.github.cc11001100.weavergirl.api.tracing.SpanLink$Builder attributes(java.util.Map<java.lang.String, java.lang.String>);
  public com.github.cc11001100.weavergirl.api.tracing.SpanLink build();
}
```

## `com.github.cc11001100.weavergirl.api.util`

### `util.ReflectionSupport`

```java
Compiled from "ReflectionSupport.java"
public final class com.github.cc11001100.weavergirl.api.util.ReflectionSupport {
  public static java.lang.reflect.Method method(java.lang.Class<?>, java.lang.String, java.lang.Class<?>...);
  public static java.lang.Object invokeQuietly(java.lang.reflect.Method, java.lang.Object, java.lang.Object...);
}
```

## `com.github.cc11001100.weavergirl.annotation`

The annotation contract, shipped as `weaver-girl-annotation-1.0.0-SNAPSHOT.jar` (separate from `weaver-girl-api`). A plugin that
uses `@WeaveClass` aspects compiles against it with `<scope>provided</scope>`; the runtime
`annotation-scan` capability turns each annotated method into an interceptor definition.
See [09-matching.md](09-matching.md) and `DemoAnnotatedAspect`.

### `After`

```java
Compiled from "After.java"
public interface com.github.cc11001100.weavergirl.annotation.After extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String[] parameterTypes();
}
```

### `AfterFinally`

```java
Compiled from "AfterFinally.java"
public interface com.github.cc11001100.weavergirl.annotation.AfterFinally extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String[] parameterTypes();
}
```

### `AfterReturning`

```java
Compiled from "AfterReturning.java"
public interface com.github.cc11001100.weavergirl.annotation.AfterReturning extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String[] parameterTypes();
}
```

### `AfterThrowing`

```java
Compiled from "AfterThrowing.java"
public interface com.github.cc11001100.weavergirl.annotation.AfterThrowing extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String[] parameterTypes();
  public abstract java.lang.Class<? extends java.lang.Throwable> exceptionType();
}
```

### `Arg`

```java
Compiled from "Arg.java"
public interface com.github.cc11001100.weavergirl.annotation.Arg extends java.lang.annotation.Annotation {
  public abstract int value();
}
```

### `Around`

```java
Compiled from "Around.java"
public interface com.github.cc11001100.weavergirl.annotation.Around extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String[] parameterTypes();
}
```

### `Audited`

```java
Compiled from "Audited.java"
public interface com.github.cc11001100.weavergirl.annotation.Audited extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String action();
  public abstract boolean includeArgs();
  public abstract boolean includeResult();
}
```

### `Before`

```java
Compiled from "Before.java"
public interface com.github.cc11001100.weavergirl.annotation.Before extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String[] parameterTypes();
}
```

### `Bulkhead`

```java
Compiled from "Bulkhead.java"
public interface com.github.cc11001100.weavergirl.annotation.Bulkhead extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract int maxConcurrent();
  public abstract long maxWaitMs();
}
```

### `CacheEvict`

```java
Compiled from "CacheEvict.java"
public interface com.github.cc11001100.weavergirl.annotation.CacheEvict extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String keyPrefix();
  public abstract boolean allEntries();
  public abstract boolean beforeInvocation();
}
```

### `CachePut`

```java
Compiled from "CachePut.java"
public interface com.github.cc11001100.weavergirl.annotation.CachePut extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract long ttlMs();
  public abstract java.lang.String keyPrefix();
  public abstract int[] keyArgIndices();
  public abstract int maxSize();
}
```

### `CacheResult`

```java
Compiled from "CacheResult.java"
public interface com.github.cc11001100.weavergirl.annotation.CacheResult extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract long ttlMs();
  public abstract int maxSize();
  public abstract java.lang.String keyPrefix();
  public abstract int[] keyArgIndices();
}
```

### `Caught`

```java
Compiled from "Caught.java"
public interface com.github.cc11001100.weavergirl.annotation.Caught extends java.lang.annotation.Annotation {
}
```

### `CircuitBreaker`

```java
Compiled from "CircuitBreaker.java"
public interface com.github.cc11001100.weavergirl.annotation.CircuitBreaker extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract int failureThreshold();
  public abstract long openTimeoutMs();
  public abstract int successThreshold();
  public abstract java.lang.Class<? extends java.lang.Throwable>[] failureTypes();
}
```

### `Counted`

```java
Compiled from "Counted.java"
public interface com.github.cc11001100.weavergirl.annotation.Counted extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String name();
  public abstract java.lang.String description();
  public abstract boolean recordFailuresOnly();
}
```

### `DeclarePrecedence`

```java
Compiled from "DeclarePrecedence.java"
public interface com.github.cc11001100.weavergirl.annotation.DeclarePrecedence extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
}
```

### `DenyAll`

```java
Compiled from "DenyAll.java"
public interface com.github.cc11001100.weavergirl.annotation.DenyAll extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String message();
}
```

### `Elapsed`

```java
Compiled from "Elapsed.java"
public interface com.github.cc11001100.weavergirl.annotation.Elapsed extends java.lang.annotation.Annotation {
}
```

### `EnableIf`

```java
Compiled from "EnableIf.java"
public interface com.github.cc11001100.weavergirl.annotation.EnableIf extends java.lang.annotation.Annotation {
  public abstract java.lang.String property();
  public abstract java.lang.String env();
  public abstract java.lang.String havingValue();
  public abstract boolean matchIfMissing();
}
```

### `Fallback`

```java
Compiled from "Fallback.java"
public interface com.github.cc11001100.weavergirl.annotation.Fallback extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String method();
  public abstract java.lang.Class<? extends java.lang.Throwable>[] onExceptions();
}
```

### `FallbackValue`

```java
Compiled from "FallbackValue.java"
public interface com.github.cc11001100.weavergirl.annotation.FallbackValue extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String stringValue();
  public abstract long longValue();
  public abstract double doubleValue();
  public abstract boolean booleanValue();
  public abstract boolean useBooleanValue();
  public abstract java.lang.Class<? extends java.lang.Throwable>[] onExceptions();
}
```

### `Gauge`

```java
Compiled from "Gauge.java"
public interface com.github.cc11001100.weavergirl.annotation.Gauge extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String name();
  public abstract int argIndex();
  public abstract boolean useReturn();
}
```

### `Histogram`

```java
Compiled from "Histogram.java"
public interface com.github.cc11001100.weavergirl.annotation.Histogram extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String name();
  public abstract long[] buckets();
}
```

### `Idempotent`

```java
Compiled from "Idempotent.java"
public interface com.github.cc11001100.weavergirl.annotation.Idempotent extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract long ttlMs();
  public abstract int[] keyArgIndices();
}
```

### `Logged`

```java
Compiled from "Logged.java"
public interface com.github.cc11001100.weavergirl.annotation.Logged extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String level();
  public abstract boolean logArgs();
  public abstract boolean logResult();
  public abstract boolean logTime();
  public abstract java.lang.String prefix();
}
```

### `Metric`

```java
Compiled from "Metric.java"
public interface com.github.cc11001100.weavergirl.annotation.Metric extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String name();
  public abstract int argIndex();
  public abstract boolean useReturn();
}
```

### `NotNull`

```java
Compiled from "NotNull.java"
public interface com.github.cc11001100.weavergirl.annotation.NotNull extends java.lang.annotation.Annotation {
  public abstract java.lang.String message();
}
```

### `OnCatch`

```java
Compiled from "OnCatch.java"
public interface com.github.cc11001100.weavergirl.annotation.OnCatch extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
}
```

### `OnConstructor`

```java
Compiled from "OnConstructor.java"
public interface com.github.cc11001100.weavergirl.annotation.OnConstructor extends java.lang.annotation.Annotation {
  public abstract java.lang.String[] parameterTypes();
}
```

### `OnException`

```java
Compiled from "OnException.java"
public interface com.github.cc11001100.weavergirl.annotation.OnException extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String[] parameterTypes();
  public abstract java.lang.Class<? extends java.lang.Throwable> exceptionType();
}
```

### `OnFieldGet`

```java
Compiled from "OnFieldGet.java"
public interface com.github.cc11001100.weavergirl.annotation.OnFieldGet extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
}
```

### `OnFieldSet`

```java
Compiled from "OnFieldSet.java"
public interface com.github.cc11001100.weavergirl.annotation.OnFieldSet extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
}
```

### `OnMethodPattern`

```java
Compiled from "OnMethodPattern.java"
public interface com.github.cc11001100.weavergirl.annotation.OnMethodPattern extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
}
```

### `OnStaticInit`

```java
Compiled from "OnStaticInit.java"
public interface com.github.cc11001100.weavergirl.annotation.OnStaticInit extends java.lang.annotation.Annotation {
}
```

### `Order`

```java
Compiled from "Order.java"
public interface com.github.cc11001100.weavergirl.annotation.Order extends java.lang.annotation.Annotation {
  public abstract int value();
}
```

### `Origin`

```java
Compiled from "Origin.java"
public interface com.github.cc11001100.weavergirl.annotation.Origin extends java.lang.annotation.Annotation {
}
```

### `Pointcut`

```java
Compiled from "Pointcut.java"
public interface com.github.cc11001100.weavergirl.annotation.Pointcut extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
}
```

### `PreAuthorize`

```java
Compiled from "PreAuthorize.java"
public interface com.github.cc11001100.weavergirl.annotation.PreAuthorize extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String expression();
  public abstract java.lang.String message();
}
```

### `RateLimiter`

```java
Compiled from "RateLimiter.java"
public interface com.github.cc11001100.weavergirl.annotation.RateLimiter extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract double permitsPerSecond();
  public abstract long acquireTimeoutMs();
}
```

### `ReadOnly`

```java
Compiled from "ReadOnly.java"
public interface com.github.cc11001100.weavergirl.annotation.ReadOnly extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
}
```

### `RequiresRole`

```java
Compiled from "RequiresRole.java"
public interface com.github.cc11001100.weavergirl.annotation.RequiresRole extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String role();
  public abstract int principalArgIndex();
  public abstract java.lang.String message();
}
```

### `RetryOnException`

```java
Compiled from "RetryOnException.java"
public interface com.github.cc11001100.weavergirl.annotation.RetryOnException extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract int maxRetries();
  public abstract long delayMs();
  public abstract java.lang.Class<? extends java.lang.Throwable>[] retryFor();
}
```

### `Return`

```java
Compiled from "Return.java"
public interface com.github.cc11001100.weavergirl.annotation.Return extends java.lang.annotation.Annotation {
}
```

### `RewriteArg`

```java
Compiled from "RewriteArg.java"
public interface com.github.cc11001100.weavergirl.annotation.RewriteArg extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String[] parameterTypes();
}
```

### `SampleRate`

```java
Compiled from "SampleRate.java"
public interface com.github.cc11001100.weavergirl.annotation.SampleRate extends java.lang.annotation.Annotation {
  public abstract double value();
}
```

### `SpanAttribute`

```java
Compiled from "SpanAttribute.java"
public interface com.github.cc11001100.weavergirl.annotation.SpanAttribute extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String key();
  public abstract java.lang.String attributeValue();
  public abstract int argIndex();
  public abstract boolean useReturn();
}
```

### `SpanKind`

```java
Compiled from "SpanKind.java"
public final class com.github.cc11001100.weavergirl.annotation.SpanKind extends java.lang.Enum<com.github.cc11001100.weavergirl.annotation.SpanKind> {
  public static final com.github.cc11001100.weavergirl.annotation.SpanKind INTERNAL;
  public static final com.github.cc11001100.weavergirl.annotation.SpanKind SERVER;
  public static final com.github.cc11001100.weavergirl.annotation.SpanKind CLIENT;
  public static final com.github.cc11001100.weavergirl.annotation.SpanKind PRODUCER;
  public static final com.github.cc11001100.weavergirl.annotation.SpanKind CONSUMER;
  public static com.github.cc11001100.weavergirl.annotation.SpanKind[] values();
  public static com.github.cc11001100.weavergirl.annotation.SpanKind valueOf(java.lang.String);
}
```

### `SuppressExceptions`

```java
Compiled from "SuppressExceptions.java"
public interface com.github.cc11001100.weavergirl.annotation.SuppressExceptions extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.Class<? extends java.lang.Throwable>[] suppressFor();
}
```

### `Synchronized`

```java
Compiled from "Synchronized.java"
public interface com.github.cc11001100.weavergirl.annotation.Synchronized extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String lockKey();
  public abstract boolean instanceLevel();
}
```

### `Tag`

```java
Compiled from "Tag.java"
public interface com.github.cc11001100.weavergirl.annotation.Tag extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String key();
  public abstract java.lang.String tagValue();
  public abstract int argIndex();
  public abstract boolean useReturn();
}
```

### `This`

```java
Compiled from "This.java"
public interface com.github.cc11001100.weavergirl.annotation.This extends java.lang.annotation.Annotation {
}
```

### `Timed`

```java
Compiled from "Timed.java"
public interface com.github.cc11001100.weavergirl.annotation.Timed extends java.lang.annotation.Annotation {
  public abstract boolean log();
  public abstract java.lang.String label();
}
```

### `Timeout`

```java
Compiled from "Timeout.java"
public interface com.github.cc11001100.weavergirl.annotation.Timeout extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract long durationMs();
  public abstract boolean cancelOnTimeout();
}
```

### `Trace`

```java
Compiled from "Trace.java"
public interface com.github.cc11001100.weavergirl.annotation.Trace extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String spanName();
  public abstract com.github.cc11001100.weavergirl.annotation.SpanKind kind();
  public abstract boolean recordException();
}
```

### `ValidateArgs`

```java
Compiled from "ValidateArgs.java"
public interface com.github.cc11001100.weavergirl.annotation.ValidateArgs extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String[] rules();
  public abstract java.lang.String message();
}
```

### `ValidateReturn`

```java
Compiled from "ValidateReturn.java"
public interface com.github.cc11001100.weavergirl.annotation.ValidateReturn extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String[] rules();
  public abstract java.lang.String message();
}
```

### `WarnIfSlow`

```java
Compiled from "WarnIfSlow.java"
public interface com.github.cc11001100.weavergirl.annotation.WarnIfSlow extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract long thresholdMs();
}
```

### `WeaveClass`

```java
Compiled from "WeaveClass.java"
public interface com.github.cc11001100.weavergirl.annotation.WeaveClass extends java.lang.annotation.Annotation {
  public abstract java.lang.String target();
  public abstract java.lang.String targetPattern();
  public abstract java.lang.String targetAnnotation();
  public abstract java.lang.String targetSuperClass();
  public abstract java.lang.String targetInterface();
  public abstract java.lang.String pointcut();
}
```

### `WhenAnnotated`

```java
Compiled from "WhenAnnotated.java"
public interface com.github.cc11001100.weavergirl.annotation.WhenAnnotated extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
}
```

### `WithMDC`

```java
Compiled from "WithMDC.java"
public interface com.github.cc11001100.weavergirl.annotation.WithMDC extends java.lang.annotation.Annotation {
  public abstract java.lang.String value();
  public abstract java.lang.String[] keys();
  public abstract int[] argIndices();
  public abstract java.lang.String[] staticValues();
}
```

