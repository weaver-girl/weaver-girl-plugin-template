import { Table, Tag } from "antd";
import type { ColumnsType } from "antd/es/table";
import { joints, type Joint } from "../data/content";

const COLUMNS: ColumnsType<Joint> = [
  {
    title: "接入点",
    dataIndex: "name",
    width: 132,
    render: (name: string, row) => (
      <span className={`joint-name tone-${row.tone}`}>
        <i className="tone-dot" aria-hidden="true" />
        {name}
      </span>
    ),
  },
  {
    title: "声明方式",
    dataIndex: "api",
    width: 280,
    render: (api: string) => <code className="joint-api">{api}</code>,
  },
  {
    title: "能做",
    dataIndex: "can",
    width: 300,
    render: (can: string) => <span className="joint-can">{can}</span>,
  },
  {
    title: "不能做",
    dataIndex: "cannot",
    width: 300,
    render: (cannot: string) => <span className="joint-cannot">{cannot}</span>,
  },
];

/** Every join point the engine supports, with its exact limit stated beside it. */
export function JoinPointTable() {
  return (
    <div className="joint-table">
      <Table<Joint>
        rowKey="key"
        columns={COLUMNS}
        dataSource={joints}
        pagination={false}
        size="middle"
        scroll={{ x: "max-content" }}
        rowClassName={(row) => `joint-row tone-${row.tone}`}
      />
      <div className="joint-legend">
        <Tag bordered={false} color="success">
          能做
        </Tag>
        <span>
          引擎会照做。任何一条“能做”都在 <code>DemoJoinPointPlugin</code> 或
          <code>DemoIntroductionPlugin</code> 里有一个可运行的例子。
        </span>
        <Tag bordered={false} color="error">
          不能做
        </Tag>
        <span>
          引擎限制，不是插件 bug。按第二列的说法绕开，而不是和 JVM 较劲。
        </span>
      </div>
    </div>
  );
}
