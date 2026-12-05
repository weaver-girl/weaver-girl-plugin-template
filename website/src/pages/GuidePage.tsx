import { Alert as AntAlert } from "antd";
import { PageHero } from "../components/PageHero";
import { CodeBlock } from "../components/CodeBlock";
import { Reveal } from "../components/Reveal";
import { CrossLinks } from "../components/CrossLinks";
import { buildPath, e2eExplain, e2eOutput, docHref } from "../data/content";

const HARNESS = `PluginTestHarness harness = PluginTestHarness.create()      // 在测试 JVM 内挂载 agent
    .config("demo", "tag", "checkout")                   // 插件域配置，install 之前
    .config("spanBuffer", "1024")                        // 全局配置
    .install(new DemoPlugin());                          // 跑完 init → isEnabled → registerInterceptors

try (PluginTestHarness open = harness) {
  open.weave(OrderService.class);                        // 重转换；什么都没匹配上就失败
  new OrderService().placeOrder("A-1001");
}`;

const E2E_CMD = `mvn package
mkdir -p /tmp/weaver-plugins
cp target/weaver-girl-plugin-demo-1.0.0-SNAPSHOT.jar /tmp/weaver-plugins/

java -javaagent:weaver-girl-agent-<version>.jar=plugins=/tmp/weaver-plugins \\
     -cp target/classes com.example.weaverplugin.demo.DemoApplication`;

const STAGES = [
  {
    key: "clone",
    index: "01",
    title: "克隆并改名",
    body: "复制仓库后先改五处：pom 的 groupId/artifactId、Java 包名、每个 name()、三个 META-INF 文件，以及可选的 server-url.txt 与 CI 分支名。",
    file: "docs/05-packaging.md#renaming-the-template",
  },
  {
    key: "deps",
    index: "02",
    title: "确认依赖形状",
    body: "weaver-girl-api 与 weaver-girl-annotation 用 provided；weaver-girl-testkit 用 test。main 作用域绝不能出现 weaver-girl-core——PluginJarContractTest 会让构建失败。",
    file: "docs/05-packaging.md#maven-packaging",
  },
  {
    key: "write",
    index: "03",
    title: "写第一个钩子",
    body: "从 DemoPlugin 起步：在 init 里读配置，在 registerInterceptors 里注册一个方法钩子。目标类用类名字符串点，不要 import 应用类。",
    file: "docs/03-interceptors.md",
  },
  {
    key: "test",
    index: "04",
    title: "先用 testkit 跑通",
    body: "每个会织入的插件都该有一条进程内测试。weave() 在什么都没匹配上时让测试失败——拼错匹配器不会变成静默通过。",
    file: "docs/04-testing.md",
  },
  {
    key: "pack",
    index: "05",
    title: "打包与加载",
    body: "一个普通 jar，三份 META-INF，绝不 shade agent 类。放进 plugins/ 目录，热重载由 agent 的目录监视负责。",
    file: "docs/05-packaging.md",
  },
  {
    key: "e2e",
    index: "06",
    title: "上真实 agent",
    body: "jar 布局、类加载器隔离、只碰允许的类——这三件事只有端到端运行能证明。CI 的 JDK 17 分支每次都会跑一次。",
    file: "docs/04-testing.md#end-to-end-run-under-the-agent",
  },
];

export function GuidePage() {
  return (
    <>
      <PageHero
        kicker="GUIDE"
        title="从模板到一个跑得起来的插件"
        lede="六步。前三步决定插件长什么样，后三步证明它确实生效——模板把这六步都做成了可执行的检查，你只要照着删改。"
      />

      <div className="page-body">
        <section className="page-section">
          <h2 className="subhead">一条命令先跑一遍</h2>
          <div className="split-two">
            <CodeBlock code={buildPath} file="terminal" />
            <div className="prose-card">
              <h3>先看见它生效，再开始改</h3>
              <p>
                克隆下来先别动任何代码，跑一次 <code className="inline">mvn verify</code>：
                它同时验证底座契约能解析、testkit 能挂载、39 个测试的结果。
                测试与 CI 当前的真实状态看仓库的 Actions 页，不要凭这一页猜。
              </p>
              <p>
                在 1.0.0 上 Maven Central 之前，需要先从核心仓库
                <code className="inline">./mvnw -DskipTests install</code> 把契约装进本地仓库；
                CI 也是这么做的（它从核心仓库的 main 构建契约模块）。
              </p>
            </div>
          </div>
        </section>

        <section className="page-section">
          <h2 className="subhead">六步拆解</h2>
          <div className="stage-grid">
            {STAGES.map((stage, index) => (
              <Reveal key={stage.key} className="stage-card" delay={index * 50}>
                <span className="stage-index">{stage.index}</span>
                <h3>{stage.title}</h3>
                <p>{stage.body}</p>
                <a className="link-arrow" href={docHref(stage.file.split("#")[0])} target="_blank" rel="noreferrer">
                  {stage.file}
                </a>
              </Reveal>
            ))}
          </div>
        </section>

        <section className="page-section">
          <h2 className="subhead">进程内测试：testkit</h2>
          <p className="prose">
            testkit 在测试 JVM 内挂载一个真实 agent，按真实生命周期安装插件，只织入测试点名的类。
            它回答“这个回调会不会触发、它对这次调用做了什么”。
          </p>
          <CodeBlock code={HARNESS} file="PluginTestHarness" />
          <div className="callout">
            <strong>testkit 是 test 作用域。</strong>
            它永远不会随产品发布；只有 <code className="inline">TaintPropagationTest</code>
            合法地编译依赖 weaver-girl-core 与 byte-buddy-agent，且两者都是 test 作用域。
          </div>
        </section>

        <section className="page-section">
          <h2 className="subhead">端到端：在真实 agent 下跑</h2>
          <p className="prose">
            慢，但它是唯一能证明 jar 布局、类加载器隔离、以及“插件只碰允许的类”的测试。
          </p>
          <div className="split-two split-wide-left">
            <CodeBlock code={E2E_CMD} file="terminal" />
            <CodeBlock code={e2eOutput} file="expected output" />
          </div>
          <div className="e2e-explain">
            {e2eExplain.map((row) => (
              <div className="e2e-row" key={row.line}>
                <code className="e2e-line">{row.line}</code>
                <span className="e2e-source">{row.source}</span>
                <span className="e2e-plugin">{row.plugin}</span>
              </div>
            ))}
          </div>
          <AntAlert
            type="info"
            showIcon
            className="guide-alert"
            message="agent 日志会显示：Loaded N plugins … out of N discovered"
            description="以及每个定义的 Registered interceptor: <name>、每个类的 Transformed class: …，以及引入安装时的 Introduction '…' installed: …。输出与这里的序列不一致，就是出问题的第一现场。"
          />
          <p className="prose">
            完整预期输出与逐行解释在{" "}
            <a
              className="link-arrow"
              href={`${docHref("04-testing.md")}#end-to-end-run-under-the-agent`}
              target="_blank"
              rel="noreferrer"
            >
              docs/04-testing.md
            </a>
            。
          </p>
        </section>

        <section className="page-section">
          <h2 className="subhead">改名之后，别忘记</h2>
          <CodeBlock
            file="renaming checklist"
            code={`# 1. pom.xml 的 groupId / artifactId
# 2. Java 包名
# 3. DemoPlugin.NAME 与其它每个 name()
# 4. META-INF/services/...WeaverPlugin
#    META-INF/weavergirl-capabilities
#    META-INF/weaver-girl-plugin.properties
# 5. server-url.txt（如果有）与 CI 分支名`}
          />
          <p className="prose">
            三份 META-INF 必须一起改：服务文件里有的插件类，必须在 capabilities 里以 <code className="inline">name()</code> 出现一行，
            否则 <code className="inline">disabledPlugins</code>/<code className="inline">enabledPlugins</code> 的语义会对不上它。
          </p>
        </section>

        <CrossLinks />
      </div>
    </>
  );
}
