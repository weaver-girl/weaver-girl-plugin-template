import { PageHero } from "../components/PageHero";
import { RecipeTabs } from "../components/RecipeTabs";
import { CrossLinks } from "../components/CrossLinks";
import { docHref } from "../data/content";

export function RecipesPage() {
  return (
    <>
      <PageHero
        kicker="RECIPES"
        title="六种可以照抄的插件形状"
        lede="每一条都对应一个真实的接入点组合：它演示的示例在哪、用到的 API 是什么、以及为什么必须这么做。它们是形状，不是完整产品——扩在那个 Demo 上，而不是从头推。"
      />

      <div className="page-body">
        <section className="page-section">
          <RecipeTabs />
          <p className="prose">
            这六条都来自{" "}
            <a className="link-arrow" href={docHref("12-recipes.md")} target="_blank" rel="noreferrer">
              12-recipes.md
            </a>
            。完整签名（含被省略的导入与类型）在{" "}
            <a className="link-arrow" href={docHref("08-api-reference.md")} target="_blank" rel="noreferrer">
              08-api-reference.md
            </a>
            。
          </p>
        </section>
        <CrossLinks />
      </div>
    </>
  );
}
