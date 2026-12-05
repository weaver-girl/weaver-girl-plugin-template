import { PageHero } from "../components/PageHero";
import { JoinPointTable } from "../components/JoinPointTable";
import { CodeBlock } from "../components/CodeBlock";
import { Reveal } from "../components/Reveal";
import { CrossLinks } from "../components/CrossLinks";
import { SplitHeading } from "../components/Motion";
import { docHref, joints, matchers } from "../data/content";

const METHOD_SNIPPET = `registry.register(
    intercept("com.example.Service")            // 或 interceptClassPattern(regex)
        .method("process")                      // 或 methodPattern / methodAnnotated / anyMethod()
        .name("my-hook")
        .before(inv -> …)
        .after(inv -> …)
        .onException(inv -> …)
        .build());`;

const CALLBACKS = `// 只观察：方法体永远执行，不需要 proceed
.around(beforeCb, afterCb)

// 完整 around：必须调 proceed()，一次定义带齐三个出口
.around(aroundCb, onSuccessCb, onFailureCb)     // 熔断 / 缓存的形状

// 只有 around：不调 proceed() 方法体被跳过
.around(aroundCb)`;

const SKIP = `inv.skipMethod();        // 从 before / after / around(before, after) 调用——不生效
inv.setReturnValue(…)    // 同上：方法体已经跑过了

// 真正能跳过的只有一种：不调 proceed() 的 around
.around(inv -> {
  if (cached(inv.getArgument(0))) {
    inv.setReturnValue(cachedValue);   // 没有 proceed() → 方法体不执行
  }
})`;

const TRACK_CALLSITE = `intercept("com.example.Audit").method("record")
    .trackCallSite(true)                    // 打开后填充 getCallerClass()/getCallerMethodName()
    .before(inv -> recordCaller(inv.getCallerClass(), inv.getCallerMethodName()))
    .build();
// 默认关闭：每次调用都会回溯一次栈（当前 JVM 上约 1µs），
// 只有真正读调用方的那个定义才该付这个代价。`;

const FIELD_LIMIT = `// 字段钩子只看访问器：getX() / isX() / setX() / access$X
interceptField("com.example.User", "password")
    .onGet((inv, value) -> inv.setReturnValue("***"))     // 替换读取者看到的值
    .onSet((inv, target, value) -> {
      if (bad(value)) inv.skipWrite();                   // 拒绝写入
      else inv.setWriteValue(mask(value));               // 或改写存入的值
    })
    .build();

// 另一个方法里的裸 getfield / putfield —— 看不见。
// 要拦截它，就改织声明类的方法，或用 instrumentation 逃生口。`;

const CTOR = `registry.register(new InterceptorDefinition(
    "ctor-hook",
    new Pointcut(ClassMatcher.byName("com.example.Foo"),
                 MethodMatcher.byConstructor("java.lang.String")),
    new Interceptor() {
      public void before(MethodInvocation inv) { note(inv.getArgument(0)); }
      public void after(MethodInvocation inv)  { note(inv.getTarget()); }   // 刚构造出的实例
    },
    0));

// 限制：skipMethod() 被忽略；onException() 不会被调用（Byte Buddy 无法把 super() 包进 try 块）。
// getMethod() 为 null，getParameterTypes() 为空——参数类型从你自己的 matcher 取。`;

export function JoinPointsPage() {
  return (
    <>
      <PageHero
        kicker="JOIN POINTS"
        title="十个接入点，与它们的边界"
        lede="拦截器注册表是插件影响程序的主通道。这一页列出每一种接入点、确切的 API 形状，以及引擎在每处能做与不能做的事——大多数“钩子不触发”的答案都在这里。"
      />

      <div className="page-body">
        <section className="page-section">
          <SplitHeading
            className="section-split"
            text="模型：把“在哪”和“做什么”绑在一起"
            stagger={22}
            delay={80}
            lean={0}
          />
          <div className="split-two">
            <div className="prose-card">
              <p>
                <code className="inline">InterceptorDefinition</code> 把
                <code className="inline">Pointcut</code>（在哪）与
                <code className="inline">Interceptor</code>（做什么）绑在一起：
                构造参数是 <code className="inline">(name, pointcut, interceptor, priority, adviceMode)</code>。
                builder 会替你生成定义，并自动选择匹配的 advice 形状。
              </p>
              <p>
                优先级越小越先执行；同优先级按注册顺序。注册按名字覆盖：两个同名定义只剩后一个。
              </p>
            </div>
            <div className="prose-card">
              <h3>五种 advice 形状</h3>
              <ul className="plain-list">
                <li><code>STANDARD</code> — 方法 / 构造 / 静态块上的普通 advice</li>
                <li><code>ARGUMENT_REWRITE</code> — 原地改写参数（前八个参数可写）</li>
                <li><code>FIELD</code> — 字段读写，只走访问器</li>
                <li><code>CATCH</code> — 异常退出时的捕获点</li>
                <li><code>STATIC_INIT</code> — <code>&lt;clinit&gt;</code>，只绑 Class</li>
              </ul>
            </div>
          </div>
          <JoinPointTable />
        </section>

        <section className="page-section">
          <h2 className="subhead">方法：三种回调，别选错</h2>
          <p className="prose">选错回调形式是常见 bug：它决定了方法体执行几次、能不能被跳过。</p>
          <div className="split-two">
            <CodeBlock code={METHOD_SNIPPET} file="registry.register" />
            <CodeBlock code={CALLBACKS} file="around 的三种形态" />
          </div>
        </section>

        <section className="page-section">
          <h2 className="subhead">跳过与抑制</h2>
          <div className="split-two">
            <CodeBlock code={SKIP} file="谁真正能跳过方法体" />
            <div className="prose-card">
              <h3>抑制异常</h3>
              <p>
                <code className="inline">onException</code> 里调用
                <code className="inline">inv.suppressException()</code> 再
                <code className="inline">inv.setReturnValue(fallback)</code>，
                调用方就会看到你给的结果，而不是异常。
              </p>
              <p>
                异常（catch）钩子则用<code className="inline"> CatchInvocation</code> 的
                <code className="inline">setCatchReturnValue</code> /
                <code className="inline">setCaughtException</code> /
                <code className="inline">suppressCatch</code>，不要混用。
              </p>
            </div>
          </div>
        </section>

        <section className="page-section">
          <h2 className="subhead">调用方追踪（opt-in，代价是一次栈回溯）</h2>
          <CodeBlock code={TRACK_CALLSITE} file="Audit" />
        </section>

        <section className="page-section">
          <h2 className="subhead">字段：只看访问器</h2>
          <div className="split-two">
            <CodeBlock code={FIELD_LIMIT} file="字段钩子的真实边界" />
            <div className="prose-card">
              <h3>为什么不直接观察字段</h3>
              <p>
                JVM 的字段访问没有可织入的调用点；引擎把字段钩子附着在
                <code className="inline">getX</code>/<code className="inline">isX</code>/
                <code className="inline">setX</code> 与 JDK 生成的 <code className="inline">access$X</code> 桥接方法上。
                这也是 <code className="inline">OrderService</code> 必须暴露
                <code className="inline">getOwner</code>/<code className="inline">setOwner</code> 的原因。
              </p>
              <p>
                另外，<strong>写入 null 与读取无法区分</strong>——两者在调用点上都只是一次无参方法调用。
              </p>
            </div>
          </div>
        </section>

        <section className="page-section">
          <h2 className="subhead">构造器与静态初始化：必须手工建定义</h2>
          <div className="split-two">
            <CodeBlock code={CTOR} file="构造器钩子" />
            <div className="prose-card">
              <h3>静态初始化 &lt;clinit&gt;</h3>
              <p>
                用 <code className="inline">MethodMatcher.byName("&lt;clinit&gt;")</code> 加
                <code className="inline">AdviceMode.STATIC_INIT</code>（必需，只绑 @Advice.Origin Class）。
              </p>
              <p>
                每个类每个 JVM 只触发一次，不能跳过、不能改变已发生的事。
                <code className="inline">anyMethod()</code> 不会选中它。
              </p>
              <p>
                <code className="inline">intercept("…").anyMethod()</code> 映射到
                <code className="inline">isMethod()</code>，排除构造器与 <code className="inline">&lt;clinit&gt;</code>；
                而正则 <code className="inline">.*</code> 会连 <code className="inline">&lt;init&gt;</code> 一起匹配，
                <code className="inline">STANDARD</code> advice 织不进去，整个类转换失败。
              </p>
            </div>
          </div>
        </section>

        <section className="page-section">
          <h2 className="subhead">匹配器：名字、正则、注解</h2>
          <p className="prose">
            <code className="inline">className</code> 是精确的全限定名；
            <code className="inline">classPattern</code> 是 Java 正则，不是 glob。
          </p>
          <div className="matcher-scroll">
            <div className="matcher-table">
              <div className="matcher-head">
                <span>目标</span>
                <span>精确</span>
                <span>正则</span>
                <span>注解</span>
                <span>其它</span>
              </div>
              {matchers.map((row) => (
                <div className="matcher-row" key={row.key}>
                  <span className="matcher-where">{row.where}</span>
                  <code>{row.exact}</code>
                  <code>{row.pattern}</code>
                  <code>{row.annotate}</code>
                  <code>{row.extra}</code>
                </div>
              ))}
            </div>
          </div>
          <div className="callout">
            <strong>陷阱：</strong>
            <code className="inline">com.example.*Service</code> 是正则（<code className="inline">.</code> 匹配任意字符）；
            要匹配“一个简单类名”写 <code className="inline">com\.example\.\w+Service</code>，
            “任意深度”写 <code className="inline">com\.example\..*Service</code>。
          </div>
        </section>

        <section className="page-section">
          <h2 className="subhead">引入（mixin）：唯一能改类形状的接入点</h2>
          <div className="split-two">
            <CodeBlock
              file="DemoIntroductionPlugin"
              code={`IntroductionRegistrar registrar = IntroductionRegistrarHolder.get();  // 没有引擎时为 null
if (registrar != null) {
  registrar.register(new IntroductionDefinition(
      "printable", ClassMatcher.byName("com.example.Order"),
      Printable.class, new PrintableDelegate()));
}
// 在 init 里注册，而不是 registerInterceptors；delegate 第一个参数声明成 Object，
// 这样接口类型不在共享类路径上也不会匹配失败。`}
            />
            <div className="prose-card">
              <p>
                引入让一个类实现它从未声明过的接口。没有拦截器能这么做——接口列表是类的形状。
              </p>
              <p>
                这是模板里最依赖引擎的接入点（形状变更被 JVM 钉死），
                所以能用法钩子解决时优先用方法钩子，把引入当成最后的逃生口。
              </p>
            </div>
          </div>
        </section>

        <section className="page-section">
          <h2 className="subhead">逐行读引擎的限制</h2>
          <div className="limit-grid">
            {joints.map((joint, index) => (
              <Reveal key={joint.key} className={`limit-card tone-${joint.tone}`} delay={index * 40}>
                <span className="limit-name">{joint.name}</span>
                <p className="limit-can">{joint.can}</p>
                <p className="limit-cannot">
                  <span className="limit-tag">限制</span> {joint.cannot}
                </p>
              </Reveal>
            ))}
          </div>
          <p className="prose">
            更多细节：{" "}
            <a className="link-arrow" href={docHref("03-interceptors.md")} target="_blank" rel="noreferrer">
              03-interceptors.md
            </a>{" "}
            与{" "}
            <a className="link-arrow" href={docHref("09-matching.md")} target="_blank" rel="noreferrer">
              09-matching.md
            </a>
            。“钩子不触发”的排查清单在{" "}
            <a className="link-arrow" href={docHref("10-troubleshooting.md")} target="_blank" rel="noreferrer">
              10-troubleshooting.md
            </a>
            。
          </p>
        </section>

        <CrossLinks />
      </div>
    </>
  );
}
