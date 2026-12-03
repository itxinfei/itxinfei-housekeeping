import { formatDateTimeToDateTimeString } from '@/utils/date'

// 工单状态：0待受理 1处理中 2待客户补充 3已解决 4已关闭
export const TICKET_STATUS = [
  { label: '待受理', value: 0 },
  { label: '处理中', value: 1 },
  { label: '待客户补充', value: 2 },
  { label: '已解决', value: 3 },
  { label: '已关闭', value: 4 }
]

// 工单类型：1物品损坏 2服务加项争议 3质量投诉 4超时 5爽约 6其他
export const TICKET_TYPE = [
  { label: '物品损坏', value: 1 },
  { label: '服务加项争议', value: 2 },
  { label: '质量投诉', value: 3 },
  { label: '超时', value: 4 },
  { label: '爽约', value: 5 },
  { label: '其他', value: 6 }
]

// 结案结论：1重做 2退款 3补偿 4驳回 5无责 6走保险
export const CLOSE_RESULT = [
  { label: '重做', value: 1 },
  { label: '退款', value: 2 },
  { label: '补偿', value: 3 },
  { label: '驳回', value: 4 },
  { label: '无责', value: 5 },
  { label: '走保险', value: 6 }
]

// 期望处理：1重做 2退款 3补偿 4仅反馈
export const EXPECT_TYPE = [
  { label: '重做', value: 1 },
  { label: '退款', value: 2 },
  { label: '补偿', value: 3 },
  { label: '仅反馈', value: 4 }
]

// 优先级：0普通 1紧急 2重大
export const PRIORITY = [
  { label: '普通', value: 0 },
  { label: '紧急', value: 1 },
  { label: '重大', value: 2 }
]

const STATUS_MAP = Object.fromEntries(
  TICKET_STATUS.map((i) => [i.value, i.label])
)
const TYPE_MAP = Object.fromEntries(TICKET_TYPE.map((i) => [i.value, i.label]))

export function statusLabel(status: any) {
  return STATUS_MAP[status] ?? '-'
}
export function typeLabel(type: any) {
  return TYPE_MAP[type] ?? '-'
}

// 状态标签档位：0/1 进行中，2 待补充，3/4 终结
function statusDotClass(status: any) {
  if (status === 3 || status === 4) return 'status-dot-2'
  if (status === 2) return 'status-dot-1'
  return 'status-dot-0'
}

export const COLUMNS: any[] = [
  {
    title: '工单号',
    align: 'left',
    width: 180,
    minWidth: '180px',
    colKey: 'ticketNo'
  },
  {
    title: '订单编号',
    width: 180,
    minWidth: '180px',
    colKey: 'ordersCode'
  },
  {
    title: '标题',
    minWidth: '220px',
    colKey: 'title'
  },
  {
    title: '类型',
    width: 120,
    minWidth: '120px',
    colKey: 'type',
    cell: (h, { row }) => h('span', typeLabel(row.type))
  },
  {
    title: '状态',
    width: 110,
    minWidth: '110px',
    colKey: 'status',
    cell: (h, { row }) =>
      h(
        'span',
        { class: `status-dot ${statusDotClass(row.status)}` },
        statusLabel(row.status)
      )
  },
  {
    title: '创建时间',
    minWidth: '180px',
    colKey: 'createTime',
    sortType: 'all',
    cell: (h, { row }) =>
      h(
        'span',
        row.createTime
          ? formatDateTimeToDateTimeString(new Date(row.createTime))
          : '-'
      )
  },
  {
    align: 'left',
    fixed: 'right',
    width: 70,
    minWidth: '70px',
    colKey: 'op2',
    title: '操作'
  }
]
