# Weaver-Girl 插件模板

[English](README.md) · **简体中文**

[![Build](https://github.com/weaver-girl/weaver-girl-plugin-template/actions/workflows/build.yml/badge.svg)](https://github.com/weaver-girl/weaver-girl-plugin-template/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

这是一个**完整、可直接运行的参考实现**，用来编写第三方 [Weaver-Girl](https://github.com/weaver-girl/weaver-girl)
插件——Weaver-Girl 是模块化的 Java 字节码插桩 / APM / IAST 底座。本仓库既是给人读的，也是给编码 Agent
读的：每个受支持的接入点都有可运行的代码、一条证明它有效的测试，以及一篇说清契约和引擎限制的文档。

它不是玩具：可以在 **JDK 8 / 17 / 21 上全绿**（39 个测试），示例插件也能在真实 agent 下加载（已用
`plugins/` 目录做过端到端验证）。你可以直接复制、改名，删掉用不到的示例。

## 三十秒看懂结构

```
src/main/java/com/example/weaverplugin/
  DemoPlugin.java                  最小的完整插件：生命周期 + 一个方法钩子
  DemoJoinPointPlugin.java         字段、异常、构造器、静态初始化、短路、熔断器
  DemoIntroductionPlugin.java      引入（mixin）：给一个类加上它没声明的接口
  DemoServicePlugin.java           向其它插件发布一个服务
  DemoClockConsumerPlugin.java     消费该服务，并声明 depends()
  DemoTaintPlugin.java             IAST：打标、sink、消毒器，finding 以事件形式发布
  DemoContextPlugin.java           ThreadContext / GlobalContext 与跨线程传递
  DemoGovernancePlugin.java        健康检查、采样策略、类存在性探测、trace 头
  DemoRawDefinitionPlugin.java     手工构建定义、解析式 pointcut
  DemoAnnotatedAspect.java         @WeaveClass 声明式写法（annotation-scan）
  observability/
    DemoTracePlugin.java           SpanProcessor、SpanSink、TagEnricher、ResourceAttributes、健康
    DemoMetricsPlugin.java         MetricRegistry、MetricSource、MetricProcessor、健康
    DemoEventPlugin.java           事件监听器、transform、exporter、告警规则 + 通道
    HealthEndpoint.java            用 EndpointBinding 构建的 HTTP 门户
  demo/                            被插件织入的应用类
  service/Clock.java               一个插件导出给另一个插件的接口
src/main/resources/META-INF/       让一个 jar 成为插件的三个文件
src/test/java/                     39 个测试，覆盖进程内与端到端（TaintPropagationTest 额外装载运行时 taint 钩子）
docs/                              参考手册——从 docs/00-overview.md 开始
tools/generate_api_reference.py    从 weaver-girl-api 重新生成 docs/08-api-reference.md
website/                           插件开发子站（TypeScript + React + Ant Design）
```

同一份手册的阅读版在 **<https://weaver-girl.github.io/weaver-girl-plugin-template/>** ——
模板自己的子站，与 [Weaver-Girl 主站](https://weaver-girl.github.io/)互相链接。

## 构建与运行

```bash
mvn verify          # 编译 + 39 个测试；testkit 会在测试 JVM 内挂载真实 agent
```

在真实 agent 下运行：

```bash
mvn package
mkdir -p /tmp/weaver-plugins
cp target/weaver-girl-plugin-demo-1.0.0-SNAPSHOT.jar /tmp/weaver-plugins/

java -javaagent:weaver-girl-agent-<version>.jar=plugins=/tmp/weaver-plugins \
     -cp target/classes com.example.weaverplugin.demo.DemoApplication
```

完整的预期输出与逐行解释在
[docs/04-testing.md](docs/04-testing.md#end-to-end-run-under-the-agent)。

在 `1.0.0` 上 Maven Central 之前，先构建底座：

```bash
git clone https://github.com/weaver-girl/weaver-girl.git
cd weaver-girl && ./mvnw -DskipTests install
```

之后 `mvn verify` 会从 `~/.m2` 解析 `1.0.0-SNAPSHOT`。CI 也是同样的做法
（`.github/workflows/build.yml` 会先从核心仓库的 `main` 构建契约模块）。

## 文档目录

| 文档 | 想知道什么时读它 |
| --- | --- |
| [00-overview.md](docs/00-overview.md) | 本仓库的地图与推荐阅读顺序 |
| [01-plugin-contract.md](docs/01-plugin-contract.md) | 生命周期、`PluginContext`、配置优先级、元数据、插件间服务共享、类加载器规则 |
| [02-configuration.md](docs/02-configuration.md) | 一个配置键如何抵达插件：YAML / 系统属性 / agent 参数三种形态，动态配置，性能开关 |
| [03-interceptors.md](docs/03-interceptors.md) | 每一种 join point，以及它**能做和不能做**的事，附引擎限制 |
| [04-testing.md](docs/04-testing.md) | testkit API、进程内验收测试、端到端运行 |
| [05-packaging.md](docs/05-packaging.md) | jar 里放什么、`lib/` 布局、热重载、校验、Maven 冲突 |
| [06-observability.md](docs/06-observability.md) | 全部可观测扩展点：trace、metric、health、告警、事件、采样、上下文传播 |
| [07-taint-iast.md](docs/07-taint-iast.md) | IAST 产品用的 taint API，以及运行时 `taint=true` 插件提供的那一半 |
| [08-api-reference.md](docs/08-api-reference.md) | **机械生成**——`weaver-girl-api` 与 `weaver-girl-annotation` 全部公开类型与成员，供 grep |
| [09-matching.md](docs/09-matching.md) | 类 / 方法 / 字段匹配器、pointcut 表达式、注解 API |
| [10-troubleshooting.md](docs/10-troubleshooting.md) | 钩子不触发、jar 不加载、类转换失败 |
| [11-for-agents.md](docs/11-for-agents.md) | 不变量、该做与不该做、Agent 修改本仓库的检查清单 |
| [12-recipes.md](docs/12-recipes.md) | 可复制配方：审计、脱敏、熔断、按租户采样、HTTP 门户 |
| [13-package-map.md](docs/13-package-map.md) | 每一个 API 包：用途与示例位置 |
| [14-catalog.md](docs/14-catalog.md) | 运行时能力、保留的指标名、事件类型、引擎读取的配置键 |
| [15-repository-metadata.md](docs/15-repository-metadata.md) | GitHub 仓库描述、topic 与 template 状态，以及如何应用 |

仓库根目录的 `AGENTS.md` 是给"冷启动 Agent"的一屏版。

## 契约规则（一屏）

- 只编译依赖 **`weaver-girl-api`**，且 `<scope>provided</scope>`。绝不打包它：agent 提供唯一共享副本，
  再带一份会破坏 parent-first 委派。
- **main 作用域不得依赖 `weaver-girl-core`。** 测试可以依赖它来模拟 agent 的行为；随产品发布的插件不行。
  `PluginJarContractTest` 会在 main 源码引用它时让构建失败。
- `plugin.apiVersion` 声明为你编译时的 `WeaverPlugin.API_VERSION`。加载器会拒绝针对更新契约构建的 jar，
  而不是让它在 `init` 中途失败。
- 在 `init` 里读配置；**线程与 socket 只在插件被激活后才启动**（插件被禁用时 `init` 也会执行）。
- 目标类以**类名字符串**声明，除非该库在你的编译类路径上。这正是插件能对没有打包的代码插桩的原因。
- 所有扩展都通过拿到的 `PluginContext` 注册，而不是静态注册表。只有 context 会记住你的注册，
  并在插件卸载时撤销它。

## 许可证

[MIT](LICENSE)
