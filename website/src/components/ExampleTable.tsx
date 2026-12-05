import { useMemo, useState } from "react";
import { Input, Segmented, Table, Tag } from "antd";
import type { ColumnsType } from "antd/es/table";
import { examples, type Example } from "../data/content";

const COLUMNS: ColumnsType<Example> = [
  {
    title: "插件",
    dataIndex: "cls",
    width: 280,
    render: (cls: string, row) => (
      <div className={`example-name tone-${row.tone}`}>
        <code>{cls}</code>
        <span className="example-alias">name() = {row.name}</span>
      </div>
    ),
  },
  {
    title: "它演示什么",
    dataIndex: "what",
    width: 360,
    render: (what: string) => <span className="example-what">{what}</span>,
  },
  {
    title: "证明它的测试",
    dataIndex: "test",
    width: 220,
    render: (test: string) => <code className="example-test">{test}</code>,
  },
];

const GROUPS = [
  { label: "全部", value: "all" },
  { label: "拦截", value: "core" },
  { label: "可观测", value: "observe" },
  { label: "安全 / 治理", value: "safe" },
];

const GROUP_MEMBERS: Record<string, string[]> = {
  all: examples.map((item) => item.key),
  core: ["demo", "joinpoint", "raw", "intro", "service", "clock"],
  observe: ["trace", "metrics", "events", "context"],
  safe: ["taint", "governance"],
};

/** The twelve example plugins, filterable — the same shape the main site uses. */
export function ExampleTable() {
  const [query, setQuery] = useState("");
  const [group, setGroup] = useState("all");

  const rows = useMemo(() => {
    const members = GROUP_MEMBERS[group] ?? GROUP_MEMBERS.all;
    const keyword = query.trim().toLowerCase();
    return examples.filter((item) => {
      if (!members.includes(item.key)) return false;
      if (!keyword) return true;
      return (
        item.cls.toLowerCase().includes(keyword) ||
        item.name.toLowerCase().includes(keyword) ||
        item.what.toLowerCase().includes(keyword)
      );
    });
  }, [query, group]);

  return (
    <div className="example-table">
      <div className="example-toolbar">
        <Segmented
          options={GROUPS}
          value={group}
          onChange={(value) => setGroup(String(value))}
          aria-label="按类别筛选示例"
        />
        <Input.Search
          allowClear
          placeholder="按类名 / name() / 描述搜索"
          value={query}
          onChange={(event) => setQuery(event.target.value)}
          style={{ width: 300 }}
        />
      </div>
      <Table<Example>
        rowKey="key"
        columns={COLUMNS}
        dataSource={rows}
        pagination={false}
        size="middle"
        scroll={{ x: "max-content" }}
        rowClassName={(row) => `joint-row tone-${row.tone}`}
      />
      <div className="example-foot">
        <Tag bordered={false}>39 个测试</Tag>
        <span>
          每个会织入的示例都有进程内测试；不织入的（如引入与手工定义）在端到端运行里断言。
          测试清单见 <code>docs/04-testing.md</code>。
        </span>
      </div>
    </div>
  );
}
