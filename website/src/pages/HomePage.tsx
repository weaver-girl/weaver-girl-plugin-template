import { Link } from "react-router-dom";
import { StatsRow } from "../components/StatsRow";
import { ArchitectureStack } from "../components/ArchitectureStack";
import { PrincipleGrid } from "../components/PrincipleGrid";
import { ExampleTable } from "../components/ExampleTable";
import { CrossLinks } from "../components/CrossLinks";
import { CodeBlock } from "../components/CodeBlock";
import { Reveal } from "../components/Reveal";
import { SplitHeading, WeaveMesh, BrandMark } from "../components/Motion";
import { MAIN_SITE_URL, REPO_URL, principles, stats } from "../data/content";

const MINIMAL_PLUGIN = `public final class DemoPlugin extends AbstractPlugin {
  public static final String NAME = "demo";
  public static final String TARGET_CLASS = "com.example.weaverplugin.demo.OrderService";

  @Override public String name() { return NAME; }

  @Override public boolean isEnabled(PluginContext context) {
    return context.getConfigBoolean("enabled", true);   // 默认 true
  }

  @Override public void init(PluginContext context) {
    tag = context.getConfig("tag", "demo");             // 禁用时这里也会执行
    log = context.getLogger();
  }

  @Override public void registerInterceptors(InterceptorRegistry registry) {
    registry.register(
        intercept(TARGET_CLASS)                        // 类名字符串，不 import
            .method("placeOrder")
            .name("demo-place-order")
            .around(inv -> record("before:" + inv.getArgument(0)),
                    inv -> record("after:" + inv.getReturnValue()))
            .build());
  }
}`;

export function HomePage() {
    return (
    <div className="home">
      <header className="hero">
        <WeaveMesh />
        <div className="hero-grid">
          <div className="hero-copy">
            <p className="kicker">
              <span className="kicker-index">01</span>
              PLUGIN DEVELOPMENT
            </p>
            <SplitHeading text="从一行拦截，到一整个插件" />
            <p className="hero-line">
              不是一份示例代码，是一条完整的接入路径：
              契约、接入点、测试、打包，每一处限制都写在能被验证的地方。
            </p>
            <p className="lede">
              这里是 <strong>weaver-girl-plugin-template</strong> 的开发子站。
              模板仓库本身就是一个可直接运行的插件产品骨架——复制、改名、删掉用不到的示例，
              剩下你的产品层。
            </p>
            <div className="cta-row">
              <Link className="btn btn-primary" to="/guide">
                从这里开始 →
              </Link>
              <a className="btn btn-ghost" href={REPO_URL} target="_blank" rel="noreferrer">
                查看仓库
              </a>
            </div>
            <dl className="hero-spec">
              {stats.map((stat) => (
                <div key={stat.label}>
                  <dt>{stat.label}</dt>
                  <dd>{stat.value}</dd>
                </div>
              ))}
            </dl>
          </div>
          <div className="hero-panel-wrap">
            <div className="system-panel">
              <div className="panel-bar">
                <span className="panel-dots" aria-hidden="true">
                  <i />
                  <i />
                  <i />
                </span>
                <span className="panel-title">DemoPlugin.java</span>
                <span className="panel-status">weaver-girl</span>
              </div>
              <div className="panel-command">
                <span className="panel-prompt">$</span>
                mvn verify
              </div>
              <div className="panel-code">
                <code>
                  <span className="tok-flag">registry.register</span>(
                  <br />
                  &nbsp;&nbsp;&nbsp;&nbsp;<span className="tok-flag">intercept</span>(
                  <span className="tok-str">"…OrderService"</span>)
                  <br />
                  &nbsp;&nbsp;&nbsp;&nbsp;.method(<span className="tok-str">"placeOrder"</span>)
                  <br />
                  &nbsp;&nbsp;&nbsp;&nbsp;.before(inv -&gt; record(<span className="tok-str">"before"</span>))
                  <br />
                  &nbsp;&nbsp;&nbsp;&nbsp;.build());
                </code>
              </div>
              <div className="panel-lines">
                <div>
                  <dt>tests</dt>
                  <dd>39 passed · JDK 8 / 17 / 21</dd>
                </div>
                <div>
                  <dt>plugins</dt>
                  <dd>12 loaded from one jar</dd>
                </div>
                <div>
                  <dt>hook</dt>
                  <dd>placeOrder · around · 1 def</dd>
                </div>
                <div>
                  <dt>output</dt>
                  <dd>placeOrder -&gt; confirmed:A-1001</dd>
                </div>
              </div>
              <p className="panel-foot">the same call, with and without the plugin</p>
            </div>
            <div className="hero-caption">
              <BrandMark size={18} />
              <span>
                模板与底座，
                <a href={MAIN_SITE_URL} target="_blank" rel="noreferrer">
                  同一个组织 ↗
                </a>
              </span>
            </div>
          </div>
        </div>
        <div className="hero-chips">
          <span className="chips-label">同样可以读的入口</span>
          <ul className="chips">
            <li>
              <Link to="/contract">契约定稿</Link>
            </li>
            <li>
              <Link to="/join-points">join point 全景</Link>
            </li>
            <li>
              <Link to="/extensions">扩展点目录</Link>
            </li>
            <li>
              <Link to="/recipes">可复制配方</Link>
            </li>
            <li>
              <Link to="/docs">16 篇手册</Link>
            </li>
          </ul>
        </div>
      </header>

      <StatStrip />

      <section className="section wrap" id="what">
        <div className="section-head">
          <p className="eyebrow">
            <span>02</span> 它是什么
          </p>
          <h2>一个能被复制、改名、直接发布的产品骨架</h2>
          <p className="section-lede">
            本仓库不是一段“如何拦截方法”的教学代码。它把插件产品需要的全部契约一次性摆齐：
            生命周期、三个元数据文件、类加载器隔离、测试台、端到端验证。
            你要做的是删掉不归你管的那部分。
          </p>
        </div>

        <div className="orientation-grid">
          <Reveal className="orientation-main" variant="up">
            <h3>适用于两种读者</h3>
            <ul className="check-list">
              <li>
                <strong>开始做一个产品的人</strong>——APM agent、IAST 扫描器、审计留痕、特性开关，
                从这份模板起步，而不是从空目录开始。
              </li>
              <li>
                <strong>编码 Agent</strong>——本仓库按“契约即可执行”的标准写：
                每条承诺都有代码，每条代码都有测试，每处引擎限制都有出处。
              </li>
            </ul>
            <p className="orientation-note">
              <code>AGENTS.md</code> 是给 Agent 的一屏版；
              <code>docs/11-for-agents.md</code> 是细节。
            </p>
          </Reveal>
          <Reveal className="orientation-side" variant="up" delay={60}>
            <h3>最小插件长这样</h3>
            <CodeBlock code={MINIMAL_PLUGIN} file="DemoPlugin.java" />
          </Reveal>
        </div>
      </section>

      <section className="section wrap" id="architecture">
        <div className="section-head">
          <p className="eyebrow">
            <span>03</span> 四个层
          </p>
          <h2>插件夹在应用与契约之间</h2>
          <p className="section-lede">
            应用不知道插件的存在，插件不知道应用的存在，只有 agent 同时持有两边。
            这条链路决定了后面所有“为什么我的类看不见 / 为什么我的钩子不触发”的答案。
          </p>
        </div>
        <ArchitectureStack />
      </section>

      <section className="section wrap" id="principles">
        <div className="section-head">
          <p className="eyebrow">
            <span>04</span> 不变量
          </p>
          <h2>六条不能破的规则</h2>
          <p className="section-lede">
            每一条都来自加载器或引擎的真实行为，不是风格偏好。前两条决定插件能不能被加载，
            后四条决定它会不会在运行时悄悄失效。
          </p>
        </div>
        <PrincipleGrid items={principles} />
      </section>

      <section className="section wrap" id="examples">
        <div className="section-head">
          <p className="eyebrow">
            <span>05</span> 十二个示例
          </p>
          <h2>一个 jar，覆盖每种接入点</h2>
          <p className="section-lede">
            每个示例插件只讲一件事，并且有测试证明它确实发生了。
            要复制某个形状，直接打开对应类；要理解它为什么能成立，读对应文档。
          </p>
        </div>
        <ExampleTable />
      </section>

      <section className="section wrap">
        <CrossLinks />
      </section>
    </div>
  );
}

function StatStrip() {
  return (
    <div className="stat-strip">
      <StatsRow />
    </div>
  );
}
