import { Reveal } from "./Reveal";
import { architectureRows } from "../data/content";

/**
 * Where the plugin sits: four layers, with the contract threaded down the left.
 * The row order is reading order — the application first, the contract last —
 * because the contract is the thing every other layer is judged against.
 */
export function ArchitectureStack() {
  return (
    <div className="arch-stack">
      <div className="arch-thread" aria-hidden="true">
        {architectureRows.map((row) => (
          <i key={row.key} className={`arch-knot tone-${row.tone}`} />
        ))}
      </div>
      {architectureRows.map((row, index) => (
        <Reveal
          as="article"
          key={row.key}
          className={`arch-layer tone-${row.tone}`}
          delay={index * 70}
        >
          <div className="arch-index">L{index + 1}</div>
          <div className="arch-main">
            <h3>{row.title}</h3>
            <p>{row.body}</p>
          </div>
          <code className="arch-code">{row.code}</code>
        </Reveal>
      ))}
    </div>
  );
}
