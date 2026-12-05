import type { CSSProperties } from "react";
import { Reveal } from "./Reveal";
import { docHref, docStages, docs } from "../data/content";

/** The manual index: one block per reading stage, every entry deep-linked. */
export function DocIndex() {
  return (
    <div className="doc-index">
      {docStages.map((stage, stageIndex) => {
        const entries = docs.filter((doc) => doc.stage === stage.key);
        return (
          <Reveal as="section" key={stage.key} className="doc-stage" delay={stageIndex * 40}>
            <header className="doc-stage-head">
              <span className="doc-stage-index" aria-hidden="true">
                {String(stageIndex + 1).padStart(2, "0")}
              </span>
              <h2 className="subhead">{stage.label}</h2>
              <p>{stage.hint}</p>
            </header>
            <div className="doc-cards">
              {entries.map((doc, index) => (
                <a
                  key={doc.key}
                  className="doc-card"
                  href={docHref(doc.file)}
                  target="_blank"
                  rel="noreferrer"
                  style={{ "--doc-delay": `${index * 40}ms` } as CSSProperties}
                >
                  <span className="doc-kicker">{doc.file}</span>
                  <h3>{doc.title}</h3>
                  <p>{doc.hint}</p>
                  <span className="doc-open">打开 ↗</span>
                </a>
              ))}
            </div>
          </Reveal>
        );
      })}
    </div>
  );
}
