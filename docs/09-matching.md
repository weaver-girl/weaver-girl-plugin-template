# 09 — Matching: classes, methods, fields, pointcuts, annotations

How to say "intercept here". Two vocabularies exist: the matcher objects (`ClassMatcher`,
`MethodMatcher`, `FieldMatcher`) that the builder wraps, and the AspectJ-style `PointcutExpression`
strings a configuration can carry.

Code: `DemoRawDefinitionPlugin`, `DemoJoinPointPlugin`; signatures in
[08-api-reference.md](08-api-reference.md).

## Class matchers

| Factory | Matches |
| --- | --- |
| `ClassMatcher.byName("com.example.Foo")` | exact FQN |
| `ClassMatcher.byNamePattern(regex)` | Java regex on the FQN |
| `ClassMatcher.byAnnotation("com.example.Monitored")` | classes carrying the annotation |
| `ClassMatcher.bySuperClass("com.example.Base")` | subclasses |
| `ClassMatcher.byInterface("java.io.Serializable")` | implementors |
| `ClassMatcher.any()` | every class (expensive; avoid without a method restriction) |

Builder equivalents: `intercept(name)`, `interceptClassPattern(regex)`, `interceptAnnotated(FQN)`,
`interceptSubclassOf(FQN)`, `interceptImplementing(FQN)`, `intercept(ClassMatcher)`.

> A `className` is exact; a `classPattern` is a **Java regex**, not a glob. `com.example.*Service` is a
> regex that matches a class literally named `com.example.<anything…>Service` where `.` means any char;
> write `com\\.example\\.\\w+Service` for one simple name, or `com\\.example\\..*Service` for any depth.

## Method matchers

| Factory | Matches |
| --- | --- |
| `MethodMatcher.byName("process")` | exact method name |
| `MethodMatcher.byNamePattern(regex)` | regex on the name |
| `MethodMatcher.byAnnotation(FQN)` | methods carrying the annotation |
| `MethodMatcher.bySignature("m", "java.lang.String,int")` | name + parameter types |
| `MethodMatcher.byConstructor("java.lang.String")` | that constructor (`""` = no-arg) |
| `MethodMatcher.byArgumentAnnotation(FQN, indexes...)` | methods whose argument type at `index` carries the annotation |
| `MethodMatcher.any()` | every (non-constructor) method |
| `MethodMatcher.byFieldGet("f")` / `byFieldSet("f")` | synthetic Byte Buddy field accessors |

Builder equivalents: `method(name)`, `methodPattern(regex)`, `methodAnnotated(FQN)`, `anyMethod()`.

> `anyMethod()` maps to `isMethod()`, which excludes constructors and `<clinit>`. A regex like `.*`
> **does** match `<init>` (its compiled form is `[^.]*`), and a `STANDARD` advice cannot be woven into
> a constructor — the whole class then fails to transform. This is exactly the trap the template hit and
> documents in `DemoRawDefinitionPlugin`; use `anyMethod()` or a concrete name when the intent is "all
> methods".

> `name("*")` is a literal name and matches nothing; to match every method omit the method or use
> `anyMethod()`.

## Field matchers

| Factory | Matches |
| --- | --- |
| `FieldMatcher.byName("owner")` | exact field |
| `FieldMatcher.byNamePattern(regex)` | regex |
| `FieldMatcher.byType("java.lang.String")` | every field of a type |
| `FieldMatcher.byAnnotation(FQN)` | annotated fields |
| `FieldMatcher.get()` / `set()` / `any()` | reads only / writes only / either |

Builder: `interceptField(className, fieldName)`, `interceptField(className, FieldMatcher)`,
`interceptField(ClassMatcher, ...)`.

Field hooks are woven on **accessor methods** only (see [03](03-interceptors.md#field-join-point)).

## Pointcut expressions (AspectJ-style strings)

```java
Pointcut p = PointcutParser.getInstance()
    .parse("execution(String com.example..Service.*(..)) && @annotation(com.example.Traced)")
    .toPointcut();
```

Supported designators (and the deliberate differences from AspectJ, which the base documents):

| Designator | Meaning here | Note |
| --- | --- | --- |
| `execution(ret Class.m(params))` | method body | return type and params participate in matching |
| `call(...)` | alias of `execution` | no call-site weaving |
| `within(pkg..)` | class in a package subtree | `..` and `*` |
| `@annotation(X)` | annotated method | |
| `@within(X)` | class annotated | |
| `@target(X)`, `@this(X)` | runtime receiver/target annotated | |
| `@args(X, i)` | argument type annotated | |
| `args(...)`, `target(...)`, `this(...)` | runtime argument/receiver/target types | |
| `cflow(e)`, `cflowbelow(e)` | control flow | both caller-excluding; differ in spelling only |
| `withincode(e)` | inside a named method | |
| `if(cond)` | runtime boolean | small condition language; unknown conditions evaluate true |
| `&&`, `\|\|`, `!`, `( )` | composition | |
| `subclassOf(C)`, `implementing(I)` | hierarchy | |
| `get(f)`, `set(f)` | field read/write | via the `FieldPointcut` API, not the string |
| `handler(X)` | catch block | matches a method named `handler` today — see [03](03-interceptors.md#catch-join-point) for the real catch hook |

Composition of matcher-based pointcuts also works without strings: `Pointcut.and`, `.or`, `.negate`,
`.pertarget()`, `.perthis()`. Runtime conditions (`cflow`/`if`) are carried by the `PointcutExpression`
inside the `Pointcut`; prefer the expression form when you need them.

> Read "supported" as "parses and matches as described here", not "identical to AspectJ". The base's
> own `docs/pointcut-capability-matrix.md` is the authoritative list of differences.

## The annotation API (`weaver-girl-annotation`)

A declarative alternative to registering definitions by hand: annotate an interceptor class, and the
runtime `annotation-scan` plugin loads it.

```java
@WeaveClass(target = "com.example.UserService")
public class AuditAspect {
  @Before
  public void before(MethodInvocation inv) { ... }
  @AfterReturning
  public void after(MethodInvocation inv, @Return Object value) { ... }
  @OnException
  public void onError(MethodInvocation inv) { ... }
  @OnFieldGet("password")
  public void mask(FieldInvocation inv) { ... }
  @OnCatch
  public void caught(CatchInvocation inv) { ... }
  @OnConstructor
  public void ctor(MethodInvocation inv) { ... }
  @OnStaticInit
  public void clinit(MethodInvocation inv) { ... }
}
```

Matching annotations: `@WeaveClass` (target / targetPattern / targetAnnotation / targetSuperClass /
targetInterface / pointcut), `@OnMethodPattern`, `@WhenAnnotated`, `@Pointcut`, `@Order`,
`@DeclarePrecedence`, `@SampleRate`.

It is turned on by the runtime `annotation-scan` plugin, configured with the packages to scan:

```yaml
annotationPackages: "com.example.aspects;com.other.aspects"
```

This module is optional. A third-party product that registers definitions programmatically does not
need it, and adding it means adding a runtime capability to the agent. Most of this template shows the
programmatic path; the annotation API is documented here for completeness because it exists in the
contract. `DemoAnnotatedAspect` (annotated with `@WeaveClass(target = "...")` and `@Before`, `@After`,
`@OnFieldGet`, `@OnCatch`, `@OnStaticInit`) defines the same shapes on `OrderService`; it is not in the
ServiceLoader file and only compiles, so it proves the API without changing the runtime demo. The
class-level `@WeaveClass` carries the target class, and the method-level annotations carry the method
name, so the two never have to be restated.


## Choosing a matcher

- Name a the target by **string** unless the class is on your compile classpath.
- Prefer an exact name for one known class; a regex on a stable package for a family; an annotation when
  the library exposes one (Spring, JAX-RS, a framework's own).
- Restrict the method wherever possible: `anyMethod()` on a broad class matcher weaves every method,
  which costs class shape and runtime dispatch.
- For a field, target the accessor convention and plan for direct field access being invisible.
