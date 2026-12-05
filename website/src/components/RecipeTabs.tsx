import { useState } from "react";
import { Tabs } from "antd";
import { CodeBlock } from "./CodeBlock";
import { Reveal } from "./Reveal";
import { recipes, type Recipe } from "../data/content";

/** The recipes page: a tab per shape, each one a copyable code window. */
export function RecipeTabs() {
  const [active, setActive] = useState(recipes[0].key);

  return (
    <div className="recipe-tabs">
      <Tabs
        activeKey={active}
        onChange={setActive}
        items={recipes.map((recipe) => ({
          key: recipe.key,
          label: (
            <span className={`recipe-tab-label tone-${recipe.tone}`}>
              <i className="tone-dot" aria-hidden="true" />
              {recipe.title}
            </span>
          ),
          children: <RecipeBody recipe={recipe} />,
        }))}
      />
    </div>
  );
}

function RecipeBody({ recipe }: { recipe: Recipe }) {
  return (
    <Reveal className="recipe-body" variant="fade">
      <div className="recipe-copy">
        <span className={`recipe-tag tone-${recipe.tone}`}>{recipe.tag}</span>
        <p>{recipe.body}</p>
      </div>
      <CodeBlock code={recipe.code} file={recipe.file} />
    </Reveal>
  );
}
