import { PageHero } from "../components/PageHero";
import { LifecycleSteps } from "../components/LifecycleSteps";
import { CodeBlock } from "../components/CodeBlock";
import { Reveal } from "../components/Reveal";
import { CrossLinks } from "../components/CrossLinks";
import { docHref, contractRules } from "../data/content";

const INTERFACE = `public interface WeaverPlugin {
  String API_VERSION = "1.0.0";

  String name();                                                    // 必需
  default void init(PluginContext context) {}                        // 总是调用
  default boolean isEnabled(PluginContext context) { return true; }  // register 之前
  default void registerInterceptors(InterceptorRegistry registry) {} // 仅启用时
  default String[] instrumentedLibrary() { return null; }            // 可选的类存在性闸门
  default String[] instrumentedLibraries() { … }                     // 多库形式
  default String[] depends() { return new String[0]; }               // 排序
  default String[] requires() { return new String[0]; }              // 硬依赖
  default void destroy() {}                                          // 卸载 / 关闭
}`;

const META_PROPERTIES = `plugin.name=weaver-girl-plugin-demo
plugin.version=1.0.0-SNAPSHOT
plugin.apiVersion=1.0.0             # 必须等于 WeaverPlugin.API_VERSION
plugin.minimumAgentVersion=1.0.0    # 低于它的 agent 拒收
plugin.exports=com.example.weaverplugin.service   # 暴露给 depends() 的消费者`;

const CONTEXT_ROWS: { group: string; members: string }[] = [
    { group: "配置", members: "getConfig / getConfig(key, default) / getConfigLong / getConfigInt / getConfigBoolean / getConfigEnum / getAllConfig" },
    { group: "身份", members: "getPluginName / getLogger（命名空间 weavergirl.plugin.<name>）" },
    { group: "注册表", members: "getRegistry（运行期也可用：register / unregister / getAllDefinitions）" },
    { group: "类存在性", members: "classPresent(loader, className)——只看类文件，不加载" },
    { group: "服务", members: "registerService(Class, Object)——卸载时自动撤销" },
    { group: "Traces", members: "registerSpanSink / registerSpanProcessor / registerTagEnricher / registerResourceAttributes" },
    { group: "Metrics", members: "registerMetricSource / registerMetricProcessor" },
    { group: "Health", members: "registerHealthCheck / registerHealthCheckExtension" },
    { group: "Events", members: "registerEventListener / registerEventTransformer / registerDataExporter" },
    { group: "Alerts", members: "registerAlertRule / registerAlertChannel" },
    { group: "Sampling", members: "registerSamplingStrategy" },
    { group: "逃生口", members: "getInstrumentation / registerTransformer（原始 ClassFileTransformer，实验性）" },
];

export function ContractPage() {
  return (
    <>
      <PageHero
        kicker="CONTRACT"
        title="插件契约"
        lede="生命周期、插件拿到的上下文、身份规则、元数据与类加载器——这些由 agent 强制，破坏任何一条都会在加载时报错，或在运行时静默失败。"
      />

      <div className="page-body">
        <section className="page-section">
          <h2 className="subhead">接口只有这几个方法</h2>
          <p className="prose">
            继承 <code className="inline">AbstractPlugin</code> 会得到拦截器的流式 builder
            （<code className="inline">intercept(…)</code>、<code className="inline">interceptField(…)</code>、
            <code className="inline">interceptCatch(…)</code>）；只需要生命周期钩子时，直接实现接口即可。
          </p>
          <div className="split-two">
            <CodeBlock code={INTERFACE} file="WeaverPlugin.java" />
            <CodeBlock code={META_PROPERTIES} file="META-INF/weaver-girl-plugin.properties" />
          </div>
        </section>

        <section className="page-section">
          <h2 className="subhead">生命周期，按顺序</h2>
          <p className="prose">
            两条规则直接由这个顺序推出：<strong>init 必须廉价且无副作用</strong>（禁用时也会执行），
            以及 <strong>插件名必须写进 capabilities 文件</strong>（那是在任何类加载之前读的）。
          </p>
          <LifecycleSteps />
        </section>

        <section className="page-section">
          <h2 className="subhead">PluginContext：插件唯一持有的引擎对象</h2>
          <p className="prose">
            默认实现转发到进程级静态注册表；agent 的实现额外记住每一条登记，并在插件卸载时撤销。
            这正是“必须经 context 注册”的原因——否则卸载后你留下的就是一条不走的残留。
          </p>
          <div className="context-table">
            {CONTEXT_ROWS.map((row) => (
              <div className="context-row" key={row.group}>
                <span className="context-group">{row.group}</span>
                <code>{row.members}</code>
              </div>
            ))}
          </div>
        </section>

        <section className="page-section">
          <h2 className="subhead">身份：name / depends / requires</h2>
          <div className="split-two">
            <div className="prose-card">
              <h3>name()</h3>
              <p>
                一切以它为准：配置按它分组，<code className="inline">depends()</code> /
                <code className="inline">requires()</code> 引用它，
                <code className="inline">enabledPlugins</code> / <code className="inline">disabledPlugins</code>
                通过 capabilities 文件匹配它。跨版本保持稳定。
              </p>
            </div>
            <div className="prose-card">
              <h3>depends()</h3>
              <p>
                <strong>宽容</strong>：依赖从未加载时只记一条日志，不会阻断本插件。
                用于“我希望它先初始化”。
              </p>
            </div>
            <div className="prose-card">
              <h3>requires()</h3>
              <p>
                <strong>严格</strong>：缺失依赖时插件保持未加载（<code className="inline">init</code>
                不跑）；卸载被依赖方会级联卸载所有 require 它的插件。
              </p>
            </div>
          </div>
          <p className="prose">
            两者也可以写进 <code className="inline">META-INF/weaver-girl-plugin.properties</code>
            （<code className="inline">plugin.depends</code> / <code className="inline">plugin.requires</code>），
            生效值是方法与元数据的并集。
          </p>
        </section>

        <section className="page-section">
          <h2 className="subhead">类加载器规则：最容易踩的地方</h2>
          <ul className="rule-list">
            <li>
              每个插件 jar 由 <strong>child-first 的 PluginClassLoader</strong> 加载，父加载器是 agent 的隔离加载器。
            </li>
            <li>
              child-first 的包只有：<code className="inline">weavergirl.api</code>、
              <code className="inline">weavergirl.annotation</code>、重定位后的 SLF4J 与 JDK 包。
            </li>
            <li>
              其余一律先解析插件自己的 jar，然后 <code className="inline">lib/&lt;plugin&gt;/</code>、<code className="inline">lib/</code>、父链。
            </li>
            <li>
              <strong>绝不打包 weaver-girl-api。</strong>
              带一份副本会破坏 parent-first 委派，<code className="inline">PluginVerifier</code> 会直接拒收。
            </li>
            <li>
              应用没有的第三方依赖放在插件旁边：<code className="inline">lib/&lt;plugin&gt;/dep.jar</code>（私有）
              或 <code className="inline">lib/dep.jar</code>（共享），不要塞进应用的 class path。
            </li>
          </ul>
        </section>

        <section className="page-section">
          <h2 className="subhead">九个硬规则（一屏）</h2>
          <div className="rule-grid">
            {contractRules.map((rule, index) => (
              <Reveal key={rule.key} className="rule-card" delay={index * 40}>
                <span className="rule-index">{String(index + 1).padStart(2, "0")}</span>
                <h3>{rule.title}</h3>
                <p>{rule.body}</p>
              </Reveal>
            ))}
          </div>
          <p className="prose">
            完整细则见{" "}
            <a className="link-arrow" href={docHref("01-plugin-contract.md")} target="_blank" rel="noreferrer">
              01-plugin-contract.md
            </a>
            ，以及{" "}
            <a className="link-arrow" href={docHref("11-for-agents.md")} target="_blank" rel="noreferrer">
              11-for-agents.md
            </a>
            。
          </p>
        </section>

        <CrossLinks />
      </div>
    </>
  );
}
