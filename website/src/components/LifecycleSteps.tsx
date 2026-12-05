import { Steps } from "antd";
import { lifecycleSteps } from "../data/content";

/**
 * The eight lifecycle stops, as antd Steps. Each description carries what the
 * callback may and may not do — the part a matcher bug usually turns out to be.
 */
export function LifecycleSteps() {
  return (
    <div className="lifecycle-steps">
      <Steps
        direction="vertical"
        current={-1}
        items={lifecycleSteps.map((step, index) => ({
          title: (
            <span className={`lifecycle-title tone-${step.tone}`}>
              <span className="lifecycle-index">{String(index + 1).padStart(2, "0")}</span>
              <span>{step.title}</span>
              <code className="lifecycle-sig">{step.signature}</code>
            </span>
          ),
          description: (
            <div className="lifecycle-body">
              <p>{step.body}</p>
              <p className="lifecycle-note">{step.note}</p>
            </div>
          ),
        }))}
      />
    </div>
  );
}
