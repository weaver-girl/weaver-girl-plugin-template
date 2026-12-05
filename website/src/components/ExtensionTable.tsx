import { useMemo, useState } from "react";
import { Segmented, Table, Tag } from "antd";
import type { ColumnsType } from "antd/es/table";
import { extensions, type ExtensionRow } from "../data/content";

const COLUMNS: ColumnsType<ExtensionRow> = [
  {
    title: "分组",
    dataIndex: "group",
    width: 110,
    render: (group: string, row) => (
      <Tag bordered={false} className={`group-tag tone-${row.tone}`}>
        {group}
      </Tag>
    ),
  },
  {
    title: "需求",
    dataIndex: "need",
    width: 200,
    render: (need: string) => <span className="ext-need">{need}</span>,
  },
  {
    title: "接口",
    dataIndex: "iface",
    width: 220,
    render: (iface: string) => <code className="ext-iface">{iface}</code>,
  },
  {
    title: "注册方式",
    dataIndex: "register",
    width: 250,
    render: (register: string) => <code className="ext-register">{register}</code>,
  },
  {
    title: "运行位置与规则",
    dataIndex: "rule",
    width: 330,
    render: (rule: string) => <span className="ext-rule">{rule}</span>,
  },
];

const GROUPS = ["全部", "Trace", "Metric", "Health", "Event", "Alert", "Sampling", "Context"];

/** The extension points beyond interception, as one filterable table. */
export function ExtensionTable() {
  const [group, setGroup] = useState("全部");

  const rows = useMemo(
    () => (group === "全部" ? extensions : extensions.filter((row) => row.group === group)),
    [group],
  );

  return (
    <div className="ext-table">
      <div className="ext-toolbar">
        <Segmented options={GROUPS} value={group} onChange={(value) => setGroup(String(value))} />
      </div>
      <Table<ExtensionRow>
        rowKey="key"
        columns={COLUMNS}
        dataSource={rows}
        pagination={false}
        size="middle"
        scroll={{ x: "max-content" }}
        rowClassName={(row) => `joint-row tone-${row.tone}`}
      />
    </div>
  );
}
