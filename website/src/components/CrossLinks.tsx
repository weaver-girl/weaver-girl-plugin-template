import { Reveal } from "./Reveal";
import { CORE_REPO_URL, MAIN_SITE_URL, REPO_URL } from "../data/content";

/**
 * The closing block shared by every page: a route back to the main site, the
 * repository, and the core. This is the "connect to the main site" invariant —
 * it never depends on the page a reader landed on.
 */
export function CrossLinks() {
  return (
    <Reveal className="crosslinks" variant="up">
      <div className="crosslink-lead">
        <h2>下一步</h2>
        <p>
          这份子站只讲插件开发一侧。底座本身的能力、运行时插件清单和架构说明在主站；
          模板的完整源码与全部手册在 GitHub。
        </p>
      </div>
      <div className="crosslink-grid">
        <a className="crosslink-card" href={MAIN_SITE_URL} target="_blank" rel="noreferrer">
          <span className="crosslink-kicker">MAIN SITE</span>
          <h3>回到主站</h3>
          <p>底座定位、126 个能力、架构与隔离、安装与挂载。</p>
          <span className="crosslink-open">weaver-girl.github.io ↗</span>
        </a>
        <a className="crosslink-card" href={REPO_URL} target="_blank" rel="noreferrer">
          <span className="crosslink-kicker">TEMPLATE</span>
          <h3>模板仓库</h3>
          <p>39 个测试、12 个示例插件、16 篇手册，可复制改名。</p>
          <span className="crosslink-open">weaver-girl-plugin-template ↗</span>
        </a>
        <a className="crosslink-card" href={CORE_REPO_URL} target="_blank" rel="noreferrer">
          <span className="crosslink-kicker">CORE</span>
          <h3>底座仓库</h3>
          <p>agent、weaver-girl-api、内置插件与运行时能力。</p>
          <span className="crosslink-open">weaver-girl ↗</span>
        </a>
      </div>
    </Reveal>
  );
}
