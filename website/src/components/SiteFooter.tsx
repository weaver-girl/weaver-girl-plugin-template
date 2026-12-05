import { BrandMark } from "./Motion";
import { Link } from "react-router-dom";
import { CORE_REPO_URL, MAIN_SITE_URL, REPO_URL } from "../data/content";

/** The dark closing band: a route back to the main site and the source. */
export function SiteFooter() {
  return (
    <footer className="site-footer">
      <div className="footer-weave" aria-hidden="true" />
      <div className="footer-inner">
        <div>
          <Link to="/" className="footer-brand">
            <BrandMark size={22} />
            <span>plugin template</span>
          </Link>
          <p className="footer-about">
            Weaver-Girl 插件开发子站。从最小的 DemoPlugin 到 IAST、可观测、引入——
            每个接入点都有可运行的代码和证明它的测试。
          </p>
        </div>
        <div className="footer-col">
          <h3>了解</h3>
          <ul>
            <li>
              <a href={MAIN_SITE_URL} target="_blank" rel="noreferrer">
                Weaver-Girl 主站
              </a>
            </li>
            <li>
              <a href={CORE_REPO_URL} target="_blank" rel="noreferrer">
                底座仓库
              </a>
            </li>
            <li>
              <a href={`${CORE_REPO_URL}/blob/main/docs/ARCHITECTURE.md`} target="_blank" rel="noreferrer">
                架构说明
              </a>
            </li>
          </ul>
        </div>
        <div className="footer-col">
          <h3>开发</h3>
          <ul>
            <li>
              <Link to="/contract">插件契约</Link>
            </li>
            <li>
              <Link to="/join-points">接入点</Link>
            </li>
            <li>
              <Link to="/docs">参考手册</Link>
            </li>
            <li>
              <a href={`${REPO_URL}/blob/main/AGENTS.md`} target="_blank" rel="noreferrer">
                给 Agent 的一屏版
              </a>
            </li>
          </ul>
        </div>
        <div className="footer-col">
          <h3>源码</h3>
          <ul>
            <li>
              <a href={REPO_URL} target="_blank" rel="noreferrer">
                模板仓库
              </a>
            </li>
            <li>
              <a href={`${REPO_URL}/blob/main/README.zh-CN.md`} target="_blank" rel="noreferrer">
                README
              </a>
            </li>
            <li>
              <a href={`${REPO_URL}/blob/main/LICENSE`} target="_blank" rel="noreferrer">
                MIT 许可
              </a>
            </li>
          </ul>
        </div>
      </div>
      <div className="footer-meta-row">
        <span>weaver-girl / plugin template</span>
        <span>MIT · Java 8–21</span>
        <span>1.0.0 · API 契约 1.0.0</span>
        <span>文档与代码同一个版本</span>
      </div>
    </footer>
  );
}
