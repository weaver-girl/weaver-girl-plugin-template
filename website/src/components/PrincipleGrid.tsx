import { Alert } from "antd";
import { Reveal } from "./Reveal";
import type { Principle } from "../data/content";

interface PrincipleGridProps {
  items: Principle[];
}

/** Six invariants as cards; a breaking-one-warning sits beside the heading. */
export function PrincipleGrid({ items }: PrincipleGridProps) {
  return (
    <div className="principle-grid">
      {items.map((item, index) => (
        <Reveal
          as="article"
          key={item.key}
          className={`principle-card tone-${item.tone}`}
          delay={index * 50}
        >
          <span className="principle-index">{item.index}</span>
          <h3>{item.title}</h3>
          <p>{item.body}</p>
        </Reveal>
      ))}
      <Reveal className="principle-warn" variant="fade">
        <Alert
          type="warning"
          showIcon
          message="违反任何一条，插件在加载时就会失败"
          description="这些不是风格建议，而是加载器与引擎的硬规则：打包了最新契约、缺 capabilities 文件、init 里起线程，都会让插件变成加载失败或静默 inactive。"
        />
      </Reveal>
    </div>
  );
}
