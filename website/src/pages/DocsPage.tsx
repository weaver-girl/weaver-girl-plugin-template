import { PageHero } from "../components/PageHero";
import { DocIndex } from "../components/DocIndex";
import { CrossLinks } from "../components/CrossLinks";
import { AGENTS_URL, DOCS_URL, REPO_URL } from "../data/content";

export function DocsPage() {
  return (
    <>
      <PageHero
        kicker="REFERENCE MANUAL"
        title="十六篇手册，与代码同版本"
        lede="docs/ 是这份模板的参考手册：每条承诺都有代码地出处，每处限制都有原因。下面按“先懂、再写、再证明、再扩展、再查阅”排好了顺序。"
      />

      <div className="page-body">
        <section className="page-section">
          <DocIndex />
        </section>

        <section className="page-section">
          <h2 className="subhead">三份一屏版</h2>
          <div className="one-screen-grid">
            <a className="one-screen-card" href={REPO_URL} target="_blank" rel="noreferrer">
              <span className="doc-kicker">README</span>
              <h3>README</h3>
              <p>三十秒看懂结构、构建与运行、文档目录。</p>
            </a>
            <a className="one-screen-card" href={AGENTS_URL} target="_blank" rel="noreferrer">
              <span className="doc-kicker">AGENTS.md</span>
              <h3>AGENTS.md</h3>
              <p>给编码 Agent 的一屏版：不变量、该抄哪个示例、验证命令。</p>
            </a>
            <a className="one-screen-card" href={`${DOCS_URL}/00-overview.md`} target="_blank" rel="noreferrer">
              <span className="doc-kicker">docs/00</span>
              <h3>仓库地图</h3>
              <p>本仓库是什么、怎么读、三个 META-INF 文件分别决定什么。</p>
            </a>
          </div>
        </section>

        <section className="page-section">
          <h2 className="subhead">API 签名参考是机械生成的</h2>
          <p className="prose">
            <code className="inline">docs/08-api-reference.md</code> 由
            <code className="inline">tools/generate_api_reference.py</code> 从 jar 反编译生成，
            覆盖 <code className="inline">weaver-girl-api</code> 与
            <code className="inline">weaver-girl-annotation</code> 的全部公开类型与成员，供 grep。
            <strong>不要手改</strong>：CI 会重新生成它并在有差异时让构建失败——一份过期的参考就是在撒谎。
          </p>
        </section>

        <CrossLinks />
      </div>
    </>
  );
}
