import type { CSSProperties } from "react";
import { Statistic } from "antd";
import { Reveal } from "./Reveal";
import { stats } from "../data/content";

/** Four hard numbers, read as a spec strip rather than a dashboard. */
export function StatsRow() {
  return (
    <Reveal className="stats-row" variant="fade">
      {stats.map((stat, index) => (
        <div
          key={stat.label}
          className="stat-tile"
          style={{ "--reveal-delay": `${index * 60}ms` } as CSSProperties}
        >
          <Statistic
            value={stat.value}
            valueStyle={{
              color: "var(--ink)",
              fontFamily: "var(--serif)",
              fontSize: "clamp(30px, 3vw, 40px)",
              lineHeight: 1.1,
            }}
          />
          <span className="stat-label">{stat.label}</span>
          <span className="stat-detail">{stat.detail}</span>
        </div>
      ))}
    </Reveal>
  );
}
