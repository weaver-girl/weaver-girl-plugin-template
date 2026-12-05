import { Alert } from "antd";
import { PageHero } from "../components/PageHero";
import { ExtensionTable } from "../components/ExtensionTable";
import { CodeBlock } from "../components/CodeBlock";
import { Reveal } from "../components/Reveal";
import { CrossLinks } from "../components/CrossLinks";
import { docHref } from "../data/content";

const SPAN = `context.registerSpanSink(record -> shipQueue.offer(record));   // 非阻塞，自己的线程上送
context.registerTagEnricher(span -> tenantTag());                  // 导出前补上下文
context.registerResourceAttributes(() -> singletonMap("host", "pod-1"));`;

const METRIC = `context.registerMetricSource(collector ->
    collector.gauge("demo.queue.depth", "jobs waiting", queue.size()));
context.registerMetricProcessor(point ->
    point.name().startsWith("demo.") ? stripHighCardinality(point) : point);

// weavergirl_ 前缀为引擎保留：插件发出这个前缀的 family 会被跳过。`;

const EVENT = `context.registerEventListener(event -> history.add(event));
context.registerEventTransformer(e ->
    e.getAttributes().containsKey("http.header.authorization")
        ? e.toBuilder().attribute("http.header.authorization", "***").build()
        : e);
context.registerDataExporter(event -> eventQueue.offer(event));    // 经 context 注册即激活`;

const CONTEXT = `executor.submit(ContextPropagators.wrap(() -> {
  String trace = ThreadContext.get("traceId");   // 调方设置过，所以 worker 里看得见
}));

// 裸 new Thread(task) 不会携带状态；内置传播器覆盖 ThreadContext、span、tenant、taint 作用域与 MDC。`;

const TAINT = `Taint.openScope();                                  // 也安装 finding 发布器（幂等）
try {
  Taint.tag(request.getParameter("q"), Taint.PARAMETER_PREFIX + "q");
  // … 应用代码运行，运行时插件负责 JDK 字符串传播 …
  if (Taint.isTainted(sql)) { /* … */ }
} finally {
  Taint.closeScope();
}

Taint.sink("template", template, model);            // 无内置 advice 的 sink：上报并返回是否命中`;

const CATALOG_RULES: { need: string; provide: string }[] = [
  { need: "Prometheus 序列", provide: "MetricSource + MetricRegistry（由 prometheus 运行时渲染）" },
  { need: "某个组件的健康", provide: "HealthCheck / HealthCheckExtension（由 health 运行时渲染）" },
  { need: "把 span 送到后端", provide: "SpanSink（OTLP 用 otlp 运行时）" },
  { need: "结构化事件输出", provide: "DataExporter（stdout 用 json-events 运行时）" },
  { need: "限制追踪量", provide: "SamplingStrategy" },
  { need: "实时配置", provide: "DynamicConfigManager / watch=true" },
  { need: "跨线程携带上下文", provide: "ContextPropagators / ContextExecutorService" },
  { need: "管理页面", provide: "EndpointBinding + 你自己的 handler" },
];

export function ExtensionsPage() {
  return (
    <>
      <PageHero
        kicker="EXTENSION POINTS"
        title="拦截之外的另一半"
        lede="插件不只是钩住一次调用。它还是 agent 自身可观测体系的一等贡献者：trace、metric、health、事件、告警、采样与上下文传播——全部经 PluginContext 注册，卸载时一起撤销。"
      />

      <div className="page-body">
        <section className="page-section">
          <h2 className="subhead">扩展点总览</h2>
          <p className="prose">
            下表按“要做什么”索引。每一行都标了它跑在哪个线程、必须遵守哪条规则——
            这些扩展点都位于热路径或抓取路径上，做 IO 就等于给业务加延迟。
          </p>
          <ExtensionTable />
        </section>

        <section className="page-section">
          <h2 className="subhead">Traces：治理与接收 span</h2>
          <div className="split-two">
            <CodeBlock code={SPAN} file="DemoTracePlugin" />
            <div className="prose-card">
              <p>
                <code className="inline">SpanProcessor</code> 在
                <code className="inline">Tracer.endSpan</code> 内、所有消费者之前运行；
                返回 <code className="inline">null</code> 会把 span 从内置导出器和所有 sink 那里一起藏掉。
              </p>
              <p>
                <code className="inline">SpanSink.onSpanEnd</code> 在执行结束 span 的那个线程上被调用——入队，
                不要在这里做 IO。sink 看得到所有完成的 span，包括未采样的；先检查
                <code className="inline">span.isSampled()</code>。
              </p>
            </div>
          </div>
        </section>

        <section className="page-section">
          <h2 className="subhead">Metrics：抓取时产生、抓取时治理</h2>
          <div className="split-two">
            <CodeBlock code={METRIC} file="DemoMetricsPlugin" />
            <div className="prose-card">
              <p>
                两半：调用时记录的 <code className="inline">MetricRegistry.record(name, value)</code>
                （滑动窗口聚合，可读回 count/sum/min/max/avg/百分位）；抓取时才有意义的
                <code className="inline">MetricSource</code>（队列深度、池大小）。
              </p>
              <p>
                发出同一序列时，在它存在期间的每次抓取都要用同一组标签——序列消失对
                 Prometheus 而言就是一次进程重启。
              </p>
            </div>
          </div>
        </section>

        <section className="page-section">
          <h2 className="subhead">Events：发布、治理、导出</h2>
          <div className="split-two">
            <CodeBlock code={EVENT} file="DemoEventPlugin" />
            <div className="prose-card">
              <p>
                转换器先于监听器 / 导出器 / 历史运行；<code className="inline">null</code>
                对所有消费者丢弃。用 <code className="inline">toBuilder()</code>
                改写时会保留时间戳与 trace/span id。
              </p>
              <p>
                这些都跑在发布事件的线程上，所以必须排队做 IO。经 context 注册的数据导出器会立即激活，
                不需要额外调用 activate。
              </p>
            </div>
          </div>
        </section>

        <section className="page-section">
          <h2 className="subhead">上下文传播：线程本地状态不自己过边界</h2>
          <div className="split-two">
            <CodeBlock code={CONTEXT} file="DemoContextPlugin" />
            <div className="prose-card">
              <p>
                <code className="inline">ThreadContext</code> 是同一线程上的拦截器共享的请求 / trace 数据；
                <code className="inline">GlobalContext</code> 是进程级的；
                <code className="inline">TenantContext</code> / 污点作用域各有自己的传播规则。
              </p>
              <p>
                三种跨越方式：包装任务（<code className="inline">ContextPropagators.wrap</code>）、
                包装执行器（<code className="inline">ContextExecutorService.wrap</code>）、
                以及自定义 <code className="inline">ContextPropagator</code> SPI。
              </p>
            </div>
          </div>
        </section>

        <section className="page-section">
          <h2 className="subhead">IAST：插件负责的一半，与运行时负责的另一半</h2>
          <div className="split-two">
            <CodeBlock code={TAINT} file="DemoTaintPlugin" />
            <div className="prose-card">
              <p>
                <strong>插件负责</strong>：给输入打标、在 sink 上报、在消毒器上清除标记。
              </p>
              <p>
                <strong>运行时 <code className="inline">taint=true</code> 负责</strong>：
                穿过 <code className="inline">String</code>/<code className="inline">StringBuilder</code>、
                线程池与进程的切片传播。它默认关闭——每次启动都织入 String 并不便宜。
              </p>
              <p>
                finding 以普通 <code className="inline">InterceptorEvent</code> 发布（类型
                <code className="inline">iast-finding</code>），普通监听器与导出器就能带走它。
              </p>
            </div>
          </div>
        </section>

        <section className="page-section">
          <h2 className="subhead">先读能力目录，再动手造</h2>
          <p className="prose">下表是“agent 已经提供、不要再造一遍”的清单。造一个自己的 /metrics 服务或健康服务器，只会多出一个没有认证的端口。</p>
          <div className="catalog-table">
            {CATALOG_RULES.map((row) => (
              <div className="catalog-row" key={row.need}>
                <span className="catalog-need">{row.need}</span>
                <span className="catalog-provide">{row.provide}</span>
              </div>
            ))}
          </div>
          <Alert
            type="info"
            showIcon
            className="guide-alert"
            message="保留指标命名空间"
            description="weavergirl_ 前缀由引擎占用；插件自己的序列应放在产品前缀下（demo.…、acme.…），并在它存在期间保持稳定。"
          />
          <p className="prose">
            扩展点语义与线程约定在{" "}
            <a className="link-arrow" href={docHref("06-observability.md")} target="_blank" rel="noreferrer">
              06-observability.md
            </a>
            ，能力目录在{" "}
            <a className="link-arrow" href={docHref("14-catalog.md")} target="_blank" rel="noreferrer">
              14-catalog.md
            </a>
            ，污点分界在{" "}
            <a className="link-arrow" href={docHref("07-taint-iast.md")} target="_blank" rel="noreferrer">
              07-taint-iast.md
            </a>
            。
          </p>
          <Reveal className="ext-closing" variant="fade">
            <span className="ext-closing-index">贡献该放哪</span>
            <ul>
              <li>改变或观察一次调用 → <code>InterceptorDefinition</code></li>
              <li>运维该看到、但不是一次调用的值 → 可观测扩展点</li>
              <li>带端点 / 导出器的新信号 → 核心仓库里的运行时能力，不是热插插件</li>
              <li>其它插件要消费的服务 → <code>registerService</code> + <code>plugin.exports</code></li>
            </ul>
          </Reveal>
        </section>

        <CrossLinks />
      </div>
    </>
  );
}
