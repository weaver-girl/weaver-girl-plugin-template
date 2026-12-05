/*
 * All copy the plugin-template site renders lives here, so a fact has one home.
 * The canonical engineering manual is the repository's docs/ directory; this
 * file is a curated, reader-first presentation of the same contract.
 */

export const MAIN_SITE_URL = "https://weaver-girl.github.io/";
export const SITE_URL = "https://weaver-girl.github.io/weaver-girl-plugin-template/";
export const REPO_URL = "https://github.com/weaver-girl/weaver-girl-plugin-template";
export const CORE_REPO_URL = "https://github.com/weaver-girl/weaver-girl";
export const DOCS_URL = `${REPO_URL}/blob/main/docs`;
export const AGENTS_URL = `${REPO_URL}/blob/main/AGENTS.md`;

/** Deep link into the repository's reference manual. */
export function docHref(file: string): string {
  return `${DOCS_URL}/${file}`;
}

/* -------------------------------------------------------------------------- */
/*  Home                                                                       */
/* -------------------------------------------------------------------------- */

export interface Stat {
  value: string;
  label: string;
  detail: string;
}

export const stats: Stat[] = [
  { value: "39", label: "测试", detail: "JDK 8 / 17 / 21 三套矩阵各跑一遍" },
  { value: "12", label: "示例插件", detail: "一个 jar，覆盖每种接入点" },
  { value: "24", label: "API 包", detail: "一份 weaver-girl-api 契约" },
  { value: "10", label: "join point", detail: "方法 / 字段 / 异常 / 构造 / 静态块…" },
];

export interface Principle {
  key: string;
  index: string;
  title: string;
  body: string;
  tone: "clay" | "olive" | "ochre" | "slate" | "plum" | "teal";
}

export const principles: Principle[] = [
  {
    key: "names",
    index: "01",
    title: "只认类名字符串",
    body: "插件对业务代码一无所知：目标类通过 intercept(\"com.example.Foo\") 这样的字符串声明，插件和业务互不编译依赖，类加载器因此不会串线。",
    tone: "clay",
  },
  {
    key: "provided",
    index: "02",
    title: "只依赖一份契约",
    body: "整份 weaver-girl-api 以 provided 作用域引入，由 agent 在运行时提供唯一副本。打包它就会破坏 parent-first 委派，PluginVerifier 会当场拒收。",
    tone: "olive",
  },
  {
    key: "sync",
    index: "03",
    title: "三个 META-INF 文件同步",
    body: "服务文件决定“有哪些插件”，capabilities 文件决定“这个 jar 进不进得去”，properties 文件决定“契约版本对不对”。三份必须一起改。",
    tone: "ochre",
  },
  {
    key: "init",
    index: "04",
    title: "init 里什么都不启动",
    body: "插件被禁用时 init 照样执行。线程、端口、缓冲区一律等激活之后再开，并在 destroy 里关掉——否则插件会在业务进程里留下一条删除不掉的尾巴。",
    tone: "slate",
  },
  {
    key: "limits",
    index: "05",
    title: "先读限制，再写承诺",
    body: "字段钩子只看 getX/isX/setX 访问器；构造器不能被跳过、看不到异常；通配 .* 会连 <init> 一起匹配。这些是引擎事实，不是 bug。",
    tone: "plum",
  },
  {
    key: "withdraw",
    index: "06",
    title: "一切经 context 注册",
    body: "扩展点通过 PluginContext 注册，只有它会记住你的登记，并在卸载或热替换时撤销。直接写静态 XxxSinks.register，卸载后就是不走的残留。",
    tone: "teal",
  },
];

export interface ArchRow {
  key: string;
  title: string;
  body: string;
  code: string;
  tone: "clay" | "olive" | "ochre" | "slate" | "plum" | "teal";
}

/** Where a plugin sits relative to the application and the agent. */
export const architectureRows: ArchRow[] = [
  {
    key: "app",
    title: "你的应用",
    body: "业务代码原样运行，没有任何 Weaver-Girl 引用。类第一次被加载时，agent 的转换器决定是否织入。",
    code: "new OrderService().placeOrder(\"A-1001\")",
    tone: "slate",
  },
  {
    key: "agent",
    title: "weaver-girl-agent",
    body: "premain 启动、扫描 plugins/ 目录、维护类加载器隔离，并把你的拦截器装进注册表。它是唯一接触 Instrumentation 的一方。",
    code: "java -javaagent:weaver-girl-agent.jar=plugins=/opt/wg/plugins",
    tone: "clay",
  },
  {
    key: "plugin",
    title: "你的插件 jar",
    body: "继承 AbstractPlugin，声明拦截器、扩展点和配置；被卸载时，经 context 注册的一切都会一起撤销。",
    code: "registry.register(intercept(\"…\").method(\"placeOrder\")…)",
    tone: "olive",
  },
  {
    key: "contract",
    title: "weaver-girl-api",
    body: "插件唯一编译依赖，agent 唯一共享副本。所有插件看得见同一份契约，因此不会看见彼此的类。",
    code: "<scope>provided</scope>",
    tone: "ochre",
  },
];

/* -------------------------------------------------------------------------- */
/*  Lifecycle                                                                  */
/* -------------------------------------------------------------------------- */

export interface LifecycleStep {
  key: string;
  title: string;
  signature: string;
  body: string;
  note: string;
  tone: "clay" | "olive" | "ochre" | "slate" | "plum" | "teal";
}

export const lifecycleSteps: LifecycleStep[] = [
  {
    key: "discover",
    title: "发现",
    signature: "ServiceLoader",
    body: "agent 读取 META-INF/services 里的 WeaverPlugin 类名，一个 jar 可以装多个插件。",
    note: "没有任何 class 被加载之前，先由 weavergirl-capabilities 决定这个 jar 进不进得来。",
    tone: "clay",
  },
  {
    key: "order",
    title: "排序",
    signature: "depends() / requires()",
    body: "跨 jar 按依赖排出初始化顺序：depends 是软依赖，require 缺失则整个插件不加载。",
    note: "两个插件互不引用类，只通过注册的服务名和接口协作。",
    tone: "olive",
  },
  {
    key: "verify",
    title: "契约校验",
    signature: "plugin.apiVersion",
    body: "声明了比 agent 更新的契约版本，或更高的 minimumAgentVersion，jar 会被直接拒收。",
    note: "失败发生在加载阶段，而不是 init 中途。",
    tone: "ochre",
  },
  {
    key: "init",
    title: "init",
    signature: "void init(PluginContext)",
    body: "永远先于启用判断执行。这里读配置、拿 logger、登记服务；不启动线程、不开端口。",
    note: "插件被禁用时 init 照样跑，所以它必须廉价且无副作用。",
    tone: "slate",
  },
  {
    key: "enable",
    title: "启用判断",
    signature: "boolean isEnabled(PluginContext)",
    body: "返回 false 时插件被记为 inactive，而不是失败：拦截器不注册，destroy 也不会执行。",
    note: "DemoPlugin 直接把它接到配置项 demo.enabled 上。",
    tone: "plum",
  },
  {
    key: "presence",
    title: "类存在性闸门",
    signature: "instrumentedLibraries()",
    body: "点名的库一个都不在类路径上时，插件保持 inactive。检查只看类文件，不触发加载。",
    note: "可选依赖的插件因此不会在别的进程里白跑。",
    tone: "teal",
  },
  {
    key: "register",
    title: "注册拦截器",
    signature: "void registerInterceptors(InterceptorRegistry)",
    body: "只有激活后才会调用。只登记扩展点的能力插件可以让这个方法是空的。",
    note: "同名定义按名字覆盖：两个同名 definition 只剩后一个。",
    tone: "clay",
  },
  {
    key: "destroy",
    title: "卸载",
    signature: "void destroy()",
    body: "agent 关闭或被移除时调用。释放 init / registerInterceptors 里申请的资源。",
    note: "经 context 注册的一切会由引擎自动撤销；静态注册的由你自己撤。",
    tone: "olive",
  },
];

/* -------------------------------------------------------------------------- */
/*  Join points                                                                */
/* -------------------------------------------------------------------------- */

export interface Joint {
  key: string;
  name: string;
  api: string;
  can: string;
  cannot: string;
  tone: "clay" | "olive" | "ochre" | "slate" | "plum" | "teal";
}

export const joints: Joint[] = [
  {
    key: "method",
    name: "方法",
    api: "intercept(…).method(…).before/after/onException/around",
    can: "观察参数、返回值、耗时；跳过方法体自带结果；抑制异常；改写参数需 ARGUMENT_REWRITE。",
    cannot: "skipMethod() 在 before/after 里不生效——只有不调 proceed() 的 around 才能跳过方法体。",
    tone: "clay",
  },
  {
    key: "field",
    name: "字段",
    api: "interceptField(…).onGet/onSet",
    can: "替换读取者看到的值；拒绝或改写写入的值。支持按类型匹配整类字段。",
    cannot: "只看 getX/isX/setX/access$X 访问器；另一方法里的裸 getfield/putfield 看不见。写入 null 与读取无法区分。",
    tone: "olive",
  },
  {
    key: "catch",
    name: "异常",
    api: "interceptCatch(…).onCatch",
    can: "吞掉异常并给默认值；替换成另一个异常；按异常类型匹配，子类也算。",
    cannot: "触发点是方法以该异常退出，不是进入某个 catch 块——JVM 没有“进入 catch 块”的字节码钩子。",
    tone: "ochre",
  },
  {
    key: "constructor",
    name: "构造器",
    api: "MethodMatcher.byConstructor(…) + 原始 InterceptorDefinition",
    can: "before 看参数，after 通过 getTarget() 拿到刚构造出的实例。",
    cannot: "builder 不选构造器，必须手工建定义。skipMethod() 被忽略；onException() 不会被调用。",
    tone: "slate",
  },
  {
    key: "clinit",
    name: "静态初始化",
    api: "MethodMatcher.byName(\"<clinit>\") + AdviceMode.STATIC_INIT",
    can: "每个类、每个 JVM 只触发一次，观察类首次使用的时机。",
    cannot: "不能被跳过，也不能改变已经发生的事；anyMethod() 不会选中它。",
    tone: "plum",
  },
  {
    key: "intro",
    name: "引入（mixin）",
    api: "IntroductionRegistrar.register(…)",
    can: "给类加上它没声明过的接口，由 delegate 应答新方法；在 init 里注册。",
    cannot: "没有拦截器能做这件事——接口列表是类的形状。已加载的类在某些 JVM 上拿不到引入，优先用方法钩子。",
    tone: "teal",
  },
];

export interface MatcherRow {
  key: string;
  where: string;
  exact: string;
  pattern: string;
  annotate: string;
  extra: string;
}

export const matchers: MatcherRow[] = [
  {
    key: "class",
    where: "类",
    exact: "ClassMatcher.byName(FQN)",
    pattern: "byNamePattern(regex)",
    annotate: "byAnnotation(FQN)",
    extra: "bySuperClass / byInterface / any()",
  },
  {
    key: "method",
    where: "方法",
    exact: "MethodMatcher.byName(name)",
    pattern: "byNamePattern(regex)",
    annotate: "byAnnotation(FQN)",
    extra: "bySignature / byConstructor / any()",
  },
  {
    key: "field",
    where: "字段",
    exact: "FieldMatcher.byName(field)",
    pattern: "byNamePattern(regex)",
    annotate: "byAnnotation(FQN)",
    extra: "byType / get() / set() / any()",
  },
];

/* -------------------------------------------------------------------------- */
/*  Extension points                                                           */
/* -------------------------------------------------------------------------- */

export interface ExtensionRow {
  key: string;
  group: string;
  need: string;
  iface: string;
  register: string;
  rule: string;
  tone: "clay" | "olive" | "ochre" | "slate" | "plum" | "teal";
}

export const extensions: ExtensionRow[] = [
  {
    key: "span-processor",
    group: "Trace",
    need: "治理一个已完成的 span",
    iface: "SpanProcessor",
    register: "context.registerSpanProcessor",
    rule: "在 emit 线程内、所有消费者之前运行；返回 null 等于对所有 sink 一并丢弃。",
    tone: "clay",
  },
  {
    key: "span-sink",
    group: "Trace",
    need: "接收每一个已完成的 span",
    iface: "SpanSink",
    register: "context.registerSpanSink",
    rule: "非阻塞：入队，由自己的线程批量上送。顺序即注册顺序。",
    tone: "olive",
  },
  {
    key: "metric-source",
    group: "Metric",
    need: "抓取时才产生的值",
    iface: "MetricSource",
    register: "context.registerMetricSource",
    rule: "在 scrape 线程只读快照；weavergirl_ 前缀为引擎保留，插件用不了的。",
    tone: "ochre",
  },
  {
    key: "metric-processor",
    group: "Metric",
    need: "治理每一个指标样本",
    iface: "MetricProcessor",
    register: "context.registerMetricProcessor",
    rule: "按优先级升序执行，下一个看到改写结果；返回 null 丢弃。",
    tone: "slate",
  },
  {
    key: "health",
    group: "Health",
    need: "报告某个组件是否健康",
    iface: "HealthCheck / HealthCheckExtension",
    register: "context.registerHealthCheck",
    rule: "在探测线程执行；抛异常或返回 null 记为 DOWN，不影响其它检查。",
    tone: "plum",
  },
  {
    key: "event-listener",
    group: "Event",
    need: "订阅拦截事件",
    iface: "InterceptorEventListener",
    register: "context.registerEventListener",
    rule: "在发布事件的线程执行；不阻塞、不做 IO。",
    tone: "teal",
  },
  {
    key: "event-transformer",
    group: "Event",
    need: "在所有人看到之前治理事件",
    iface: "InterceptorEventTransformer",
    register: "context.registerEventTransformer",
    rule: "先于监听器 / 导出器 / 历史；返回 null 对所有消费者丢弃。",
    tone: "clay",
  },
  {
    key: "exporter",
    group: "Event",
    need: "把事件送到后端",
    iface: "DataExporter",
    register: "context.registerDataExporter",
    rule: "经 context 注册即已激活；非阻塞，入队后由自己的线程上送。",
    tone: "olive",
  },
  {
    key: "alert",
    group: "Alert",
    need: "越过阈值时报警",
    iface: "AlertRule + AlertChannel",
    register: "context.registerAlertRule / registerAlertChannel",
    rule: "规则由 AlertEngine.evaluate 触发；通道里入队，不要阻塞。",
    tone: "ochre",
  },
  {
    key: "sampling",
    group: "Sampling",
    need: "决定哪些调用进入追踪",
    iface: "SamplingStrategy",
    register: "context.registerSamplingStrategy",
    rule: "每个剩余调用都在应用线程上问一次；纯内存、线程安全、绝不抛异常。",
    tone: "slate",
  },
  {
    key: "context",
    group: "Context",
    need: "把线程本地状态带过线程边界",
    iface: "ContextPropagator",
    register: "ContextPropagatorRegistry.register",
    rule: "快照不可变；用 ContextPropagators.wrap(...) 或 ContextExecutorService 包装任务。",
    tone: "plum",
  },
];

/* -------------------------------------------------------------------------- */
/*  Recipes                                                                    */
/* -------------------------------------------------------------------------- */

export interface Recipe {
  key: string;
  title: string;
  tag: string;
  body: string;
  code: string;
  file: string;
  tone: "clay" | "olive" | "ochre" | "slate" | "plum" | "teal";
}

export const recipes: Recipe[] = [
  {
    key: "audit",
    title: "审计：谁调用了什么",
    tag: "trackCallSite",
    body: "审计行需要调用方的类、方法与行号。只有开了 trackCallSite(true) 的定义会付出一次栈回溯的代价。",
    file: "AuditPlugin.java",
    tone: "clay",
    code: `@Override
public void registerInterceptors(InterceptorRegistry registry) {
  registry.register(
      intercept("com.example.Audit")
          .method("record")
          .name("audit-record")
          .trackCallSite(true)          // 填充 getCallerClass()/getCallerMethodName()
          .before(inv -> audit.save(
              inv.getCallerClass().getSimpleName(),
              inv.getCallerMethodName(),
              inv.getCallerLineNumber()))
          .build());
}`,
  },
  {
    key: "redact",
    title: "脱敏：字段、事件、span",
    tag: "三层",
    body: "字段钩子遮住调用方看到的值；事件转换器在任何消费者之前抹掉敏感属性；span 处理器在导出之前摘除 db.statement。",
    file: "RedactionPlugin.java",
    tone: "olive",
    code: `// a. 字段读取，不改存储本身
interceptField("com.example.User", "password")
    .onGet((inv, value) -> inv.setReturnValue("***"))
    .build();

// b. 事件，先于监听器 / 导出器
context.registerEventTransformer(e ->
    e.getAttributes().containsKey("http.header.authorization")
        ? e.toBuilder().attribute("http.header.authorization", "***").build()
        : e);

// c. span，先于内置导出器与所有 sink
context.registerSpanProcessor(new SpanProcessor() {
  public String name() { return "redact"; }
  public SpanContext process(SpanContext span) {
    return span.getAttributes().containsKey("db.statement")
        ? span.toBuilder().removeAttribute("db.statement").build()
        : span;
  }
});`,
  },
  {
    key: "breaker",
    title: "熔断：一个定义里决策并观察",
    tag: "three-callback around",
    body: "around(decision, onSuccess, onFailure) 是熔断需要的形状：决策回调决定是否 proceed，出口回调看到结果。拆成两个定义会把同一段 advice 织入方法两次。",
    file: "CircuitBreakerPlugin.java",
    tone: "ochre",
    code: `AtomicInteger failures = new AtomicInteger();

registry.register(
    intercept("com.example.Gateway").method("charge")
        .name("gateway-breaker")
        .around(
            inv -> {                          // 决策：proceed 还是直接应答
              if (failures.get() >= 3) {
                inv.setReturnValue("queued"); // 不 proceed() → 方法体被跳过
              } else {
                inv.proceed();
              }
            },
            inv -> failures.set(0),           // onSuccess
            inv -> failures.incrementAndGet()) // onFailure
        .build());`,
  },
  {
    key: "sampling",
    title: "按租户采样",
    tag: "SamplingStrategy",
    body: "内置的降载比例仍然先跑，策略只看到 agent 已经保留下来的调用；把租户放进 ThreadContext，并跨线程用 ContextPropagators.wrap(...) 携带。",
    file: "TenantSamplingPlugin.java",
    tone: "slate",
    code: `@Override
public void init(PluginContext context) {
  context.registerSamplingStrategy(() -> {          // SamplingStrategy 是函数式接口
    String tenant = TenantContext.getTenantId();
    if (tenant == null) return true;
    TenantConfig config = TenantConfigRegistry.get(tenant);
    return config == null
        || ThreadLocalRandom.current().nextInt(100) < config.getSamplingRate();
  });
}`,
  },
  {
    key: "finding",
    title: "IAST：上报一个污点命中",
    tag: "Taint / TaintFindings",
    body: "在危险调用的拦截器里报告污点；finding 以普通 InterceptorEvent 形式发布（类型 iast-finding），普通监听器与导出器就能带走它。",
    file: "IastPlugin.java",
    tone: "plum",
    code: `// 危险调用的拦截器里：
Taint.sink(Taint.SINK_SQL, sql);       // 已打标的每一片都会发布 iast-finding

// 导出器里：
context.registerEventListener(e -> {
  if (TaintFindings.EVENT_TYPE.equals(e.getType())) { findings.add(e); }
});`,
  },
  {
    key: "endpoint",
    title: "HTTP 门户：给自己的数据一个端点",
    tag: "EndpointBinding",
    body: "不要自己起裸 HttpServer。EndpointBinding 套用 agent 的端点默认值：默认只绑 127.0.0.1、有界线程、可选 Bearer 认证。",
    file: "HealthEndpoint.java",
    tone: "teal",
    code: `HttpServer server = EndpointBinding.create(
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
server.start();   // destroy() 里 server.stop(0)`,
  },
];

/* -------------------------------------------------------------------------- */
/*  Examples catalogue                                                         */
/* -------------------------------------------------------------------------- */

export interface Example {
  key: string;
  cls: string;
  name: string;
  what: string;
  test: string;
  tone: "clay" | "olive" | "ochre" | "slate" | "plum" | "teal";
}

export const examples: Example[] = [
  {
    key: "demo",
    cls: "DemoPlugin",
    name: "demo",
    what: "最小的完整插件：生命周期、配置读取、一个方法钩子。从这里开始读。",
    test: "DemoPluginTest",
    tone: "clay",
  },
  {
    key: "joinpoint",
    cls: "DemoJoinPointPlugin",
    name: "demo-joinpoint",
    what: "字段读写、catch、构造器、静态初始化、短路与三回调熔断，一网打尽。",
    test: "DemoJoinPointPluginTest",
    tone: "olive",
  },
  {
    key: "intro",
    cls: "DemoIntroductionPlugin",
    name: "demo-introduction",
    what: "引入（mixin）：让 OrderService 实现它从未声明过的 Printable 接口。",
    test: "（端到端验证）",
    tone: "ochre",
  },
  {
    key: "service",
    cls: "DemoServicePlugin",
    name: "demo-service",
    what: "经 context 发布 Clock 服务；消费者只认接口，不认类。",
    test: "DemoServicePluginTest",
    tone: "slate",
  },
  {
    key: "clock",
    cls: "DemoClockConsumerPlugin",
    name: "demo-clock-consumer",
    what: "按接口消费上面的 Clock，用 depends() 声明顺序；缺失时优雅回退。",
    test: "DemoServicePluginTest",
    tone: "plum",
  },
  {
    key: "raw",
    cls: "DemoRawDefinitionPlugin",
    name: "demo-raw",
    what: "手工构建定义、运行时解析的 AspectJ 风格 pointcut——builder 表达不了时的逃生口。",
    test: "（端到端验证）",
    tone: "teal",
  },
  {
    key: "taint",
    cls: "DemoTaintPlugin",
    name: "demo-taint",
    what: "IAST 半程：打标、sink 上报、消毒器清除标记，finding 以事件发布。",
    test: "DemoTaintPluginTest",
    tone: "clay",
  },
  {
    key: "trace",
    cls: "observability/DemoTracePlugin",
    name: "demo-trace",
    what: "SpanProcessor、SpanSink、TagEnricher、ResourceAttributes 与 sink 自身健康。",
    test: "ObservabilityPluginTest",
    tone: "olive",
  },
  {
    key: "metrics",
    cls: "observability/DemoMetricsPlugin",
    name: "demo-metrics",
    what: "MetricRegistry、MetricSource、MetricProcessor 与自身健康。",
    test: "ObservabilityPluginTest",
    tone: "ochre",
  },
  {
    key: "events",
    cls: "observability/DemoEventPlugin",
    name: "demo-events",
    what: "事件监听、脱敏转换、导出、告警规则与通道。",
    test: "DemoEventPluginTest",
    tone: "slate",
  },
  {
    key: "context",
    cls: "DemoContextPlugin",
    name: "demo-context",
    what: "ThreadContext / GlobalContext，以及 ContextPropagators.wrap 跨线程携带。",
    test: "DemoContextPluginTest",
    tone: "plum",
  },
  {
    key: "governance",
    cls: "DemoGovernancePlugin",
    name: "demo-governance",
    what: "独立健康检查、采样策略、类存在性探测（不加载类）、trace 头注入/提取。",
    test: "DemoGovernancePluginTest",
    tone: "teal",
  },
];

/* -------------------------------------------------------------------------- */
/*  Docs map                                                                   */
/* -------------------------------------------------------------------------- */

export interface DocEntry {
  key: string;
  file: string;
  title: string;
  hint: string;
  stage: "understand" | "build" | "prove" | "extend" | "lookup";
}

export const docStages: { key: DocEntry["stage"]; label: string; hint: string }[] = [
  { key: "understand", label: "先懂契约", hint: "生命周期、上下文的边界，先读这两篇。" },
  { key: "build", label: "写插件", hint: "join point 在哪、配置怎么进来、jar 怎么打。" },
  { key: "prove", label: "证明它生效", hint: "进程内 testkit 先跑通，再上真实 agent。" },
  { key: "extend", label: "扩展能力", hint: "不止拦截：可观测、污点、上下文。" },
  { key: "lookup", label: "查阅", hint: "签名字典、匹配器、故障排查。" },
];

export const docs: DocEntry[] = [
  { key: "overview", file: "00-overview.md", title: "仓库地图", hint: "本仓库是什么、怎么读、三个 META-INF 文件分别决定什么。", stage: "understand" },
  { key: "contract", file: "01-plugin-contract.md", title: "插件契约", hint: "生命周期、PluginContext、身份、服务共享、类加载器规则。", stage: "understand" },
  { key: "interceptors", file: "03-interceptors.md", title: "拦截器与 join point", hint: "每一种钩子能做与不能做的事——“钩子不触发”的答案多半在这。", stage: "build" },
  { key: "config", file: "02-configuration.md", title: "配置", hint: "一个键如何抵达插件：命名空间属性、YAML、agent 参数的优先级。", stage: "build" },
  { key: "packaging", file: "05-packaging.md", title: "打包与加载", hint: "jar 里放什么、lib/ 布局、热重载与卸载。", stage: "build" },
  { key: "testing", file: "04-testing.md", title: "测试", hint: "testkit 进程内验收，以及真实 agent 下的端到端运行。", stage: "prove" },
  { key: "observability", file: "06-observability.md", title: "可观测扩展点", hint: "trace、metric、health、告警、事件、采样、上下文传播。", stage: "extend" },
  { key: "taint", file: "07-taint-iast.md", title: "污点 / IAST", hint: "插件负责的那一半，与运行时 taint=true 插件负责的另一半。", stage: "extend" },
  { key: "api", file: "08-api-reference.md", title: "API 签名参考", hint: "机械生成的全部公开类型与成员，供 grep，不手改。", stage: "lookup" },
  { key: "matching", file: "09-matching.md", title: "匹配", hint: "类/方法/字段匹配器、pointcut 表达式、注解 API。", stage: "lookup" },
  { key: "trouble", file: "10-troubleshooting.md", title: "故障排查", hint: "钩子不触发、jar 不加载、类转换失败，按症状索引。", stage: "lookup" },
  { key: "agents", file: "11-for-agents.md", title: "给编码 Agent", hint: "不变量、检查清单、如何证明改动没错。", stage: "lookup" },
  { key: "recipes", file: "12-recipes.md", title: "配方", hint: "审计、脱敏、熔断、按租户采样、HTTP 门户。", stage: "extend" },
  { key: "packages", file: "13-package-map.md", title: "包地图", hint: "weaver-girl-api 全部 24 个包，每包做什么、示例在哪。", stage: "lookup" },
  { key: "catalog", file: "14-catalog.md", title: "能力目录", hint: "agent 已提供什么：端点、指标名、事件类型、配置键。", stage: "extend" },
  { key: "metadata", file: "15-repository-metadata.md", title: "仓库元数据", hint: "GitHub 描述、topic、template 状态，以及如何应用。", stage: "lookup" },
];

/* -------------------------------------------------------------------------- */
/*  Build path                                                                 */
/* -------------------------------------------------------------------------- */

export const buildPath = `# 1. 拿到底座契约（1.0.0 上 Central 之前，先从核心仓库装进本地仓库）
git clone ${CORE_REPO_URL}.git
cd weaver-girl && ./mvnw -DskipTests install

# 2. 克隆本模板，改名或直接试跑
git clone ${REPO_URL}.git plugin-project
cd plugin-project && mvn verify        # 编译 + 39 个测试

# 3. 打出插件 jar，放进 agent 的 plugins/ 目录
mvn package
mkdir -p /tmp/weaver-plugins
cp target/weaver-girl-plugin-demo-1.0.0-SNAPSHOT.jar /tmp/weaver-plugins/

# 4. 在真实 agent 下运行示例应用
java -javaagent:weaver-girl-agent-<version>.jar=plugins=/tmp/weaver-plugins \\
     -cp target/classes com.example.weaverplugin.demo.DemoApplication`;

export const e2eOutput = `[demo-raw] method placeOrder
placeOrder -> confirmed:A-1001
[demo-raw] method placeOrder
placeOrder -> confirmed:A-1002
preview -> preview(cached):A-1004
[demo-raw] read owner = alice
owner -> ***
report -> quarterly
trucks -> 3
cancelOrder -> cancelled:cancelOrder
toSql -> SELECT * FROM items WHERE name = 'pen'
refundOrder -> queued:A-1005-3
render -> printable(OrderService)`;

export const e2eExplain: { line: string; source: string; plugin: string }[] = [
  { line: "[demo-raw] method placeOrder", source: "解析式 pointcut", plugin: "DemoRawDefinitionPlugin" },
  { line: "placeOrder -> confirmed:A-1001", source: "方法钩子观察，返回不变", plugin: "DemoPlugin" },
  { line: "preview -> preview(cached):A-1004", source: "短路：方法体被跳过", plugin: "DemoJoinPointPlugin" },
  { line: "owner -> ***", source: "字段读取被遮蔽", plugin: "DemoJoinPointPlugin" },
  { line: "cancelOrder -> cancelled:cancelOrder", source: "catch 钩子吞掉异常", plugin: "DemoJoinPointPlugin" },
  { line: "refundOrder -> queued:A-1005-3", source: "三次失败后熔断应答", plugin: "DemoJoinPointPlugin" },
  { line: "render -> printable(OrderService)", source: "引入加上 Printable 接口", plugin: "DemoIntroductionPlugin" },
];

/* -------------------------------------------------------------------------- */
/*  Contract rules (one screen)                                                */
/* -------------------------------------------------------------------------- */

export const contractRules: { key: string; title: string; body: string }[] = [
  {
    key: "deps",
    title: "依赖形状",
    body: "weaver-girl-api / weaver-girl-annotation 用 provided；weaver-girl-testkit 用 test；weaver-girl-core 与 byte-buddy-agent 只能出现在 test，且只服务 TaintPropagationTest。",
  },
  {
    key: "version",
    title: "契约版本",
    body: "plugin.apiVersion 必须等于 WeaverPlugin.API_VERSION（当前 1.0.0）。更新合同被拒绝。",
  },
  {
    key: "meta",
    title: "META-INF 同步",
    body: "服务文件里的每个插件类，都要在 weavergirl-capabilities 里以 name() 出现同一行。",
  },
  {
    key: "init",
    title: "init 无副作用",
    body: "init 在禁用状态下也跑；线程和 socket 放在激活之后，并在 destroy 里停掉。",
  },
  {
    key: "register",
    title: "经 context 注册",
    body: "只用 PluginContext 注册扩展点：引擎靠它记住、热替换、卸载时撤销。",
  },
  {
    key: "threads",
    title: "线程安全",
    body: "一个拦截器实例服务所有应用线程：可变状态必须 ThreadContext / GlobalContext / 线程安全结构，回调不许抛。",
  },
  {
    key: "names",
    title: "名字，不是 import",
    body: "目标应用类一律用字符串点名；插件与业务代码互不编译依赖。",
  },
  {
    key: "limits",
    title: "引擎限制",
    body: "字段只看访问器；构造器不可跳、看不到异常；<clinit> 每类一次不可跳；anyMethod() 而非 .*。",
  },
  {
    key: "order",
    title: "测试顺序",
    body: "install 先于 weave；weave 在什么都没匹配上时让测试失败，而不是静默通过。",
  },
];
