import { useEffect } from "react";
import { useLocation } from "react-router-dom";
import { SITE_URL } from "../data/content";

interface RouteMetaShape {
  title: string;
  description: string;
}

/** One-line description per route, reused for <meta> and the share card. */
const META: Record<string, RouteMetaShape> = {
  "/": {
    title: "插件开发 · Weaver-Girl Plugin Template",
    description:
      "Weaver-Girl 插件模板子站：39 个测试、12 个示例插件，把 Java 字节码插桩、APM 与 IAST 的接入点一次讲清。",
  },
  "/contract": {
    title: "插件契约 · Weaver-Girl Plugin Template",
    description: "生命周期、PluginContext、三个 META-INF 文件、类加载器规则——写插件前先懂这些。",
  },
  "/join-points": {
    title: "接入点 · Weaver-Girl Plugin Template",
    description: "方法、字段、异常、构造器、静态初始化、引入，以及每一种钩子能做与不能做的事。",
  },
  "/guide": {
    title: "开发指南 · Weaver-Girl Plugin Template",
    description: "从克隆模板到跑通 39 个测试，再到真实 agent 下的端到端验证。",
  },
  "/extensions": {
    title: "扩展点 · Weaver-Girl Plugin Template",
    description: "trace、metric、health、事件、告警、采样与上下文传播，全部经 PluginContext 注册。",
  },
  "/recipes": {
    title: "配方 · Weaver-Girl Plugin Template",
    description: "可复制的插件形状：审计、脱敏、熔断、按租户采样、IAST 命中、HTTP 门户。",
  },
  "/docs": {
    title: "参考手册 · Weaver-Girl Plugin Template",
    description: "仓库内 16 篇参考手册的索引：从契约到歧义排查，文档与代码同一个版本。",
  },
};

function setMeta(selector: string, attr: "name" | "property", key: string, content: string) {
  let tag = document.head.querySelector<HTMLMetaElement>(selector);
  if (!tag) {
    tag = document.createElement("meta");
    tag.setAttribute(attr, key);
    document.head.appendChild(tag);
  }
  tag.setAttribute("content", content);
}

/** Keeps title, description, canonical and Open Graph tags in sync with the route. */
export function RouteMeta() {
  const { pathname } = useLocation();
  const normalized = pathname.length > 1 && pathname.endsWith("/") ? pathname.slice(0, -1) : pathname;
  const meta = META[normalized] ?? META["/"];
  const url = `${SITE_URL}${normalized === "/" ? "" : normalized.slice(1)}`;

  useEffect(() => {
    document.title = meta.title;
    setMeta('meta[name="description"]', "name", "description", meta.description);
    setMeta('meta[property="og:title"]', "property", "og:title", meta.title);
    setMeta('meta[property="og:description"]', "property", "og:description", meta.description);
    setMeta('meta[property="og:url"]', "property", "og:url", url);

    let canonical = document.head.querySelector<HTMLLinkElement>('link[rel="canonical"]');
    if (!canonical) {
      canonical = document.createElement("link");
      canonical.rel = "canonical";
      document.head.appendChild(canonical);
    }
    canonical.href = url;
  }, [meta, url]);

  return null;
}
