import { formatDateTimeToDateTimeString } from '@/utils/date'

// 结算单状态：1 待生成 2 待确认 3 已确认 4 已打款 5 已归档 6 有异议
export const SETTLE_STATUS = [
  { label: '待生成', value: 1 },
  { label: '待确认', value: 2 },
  { label: '已确认', value: 3 },
  { label: '已打款', value: 4 },
  { label: '已归档', value: 5 },
  { label: '有异议', value: 6 }
]

// 主体类型：2 个体 / 3 机构
export const SUBJECT_TYPE = [
  { label: '个体', value: 2 },
  { label: '机构', value: 3 }
]

// 明细类型：1 订单收入 2 退款扣回 3 罚金 4 人工调整 5 平台补贴 6 券分摊
const ITEM_TYPE_MAP = {
  1: '订单收入',
  2: '退款扣回',
  3: '罚金',
  4: '人工调整',
  5: '平台补贴',
  6: '券分摊'
}

const STATUS_MAP = Object.fromEntries(
  SETTLE_STATUS.map((i) => [i.value, i.label])
)
const SUBJECT_MAP = Object.fromEntries(
  SUBJECT_TYPE.map((i) => [i.value, i.label])
)

export function statusLabel(status: any) {
  return STATUS_MAP[status] ?? '-'
}
export function subjectLabel(type: any) {
  return SUBJECT_MAP[type] ?? '-'
}
export function itemTypeLabel(type: any) {
  return ITEM_TYPE_MAP[type] ?? '-'
}

// 状态标签档位：5 归档终结，6 异议警示，其余进行中
function statusDotClass(status: any) {
  if (status === 5) return 'status-dot-2'
  if (status === 6) return 'status-dot-1'
  return 'status-dot-0'
}

export function formatAmount(amount?: number | string) {
  if (amount === undefined || amount === null || amount === '') return '—'
  return Number(amount).toFixed(2)
}

export function formatDate(time?: string) {
  return time ? formatDateTimeToDateTimeString(new Date(time)) : '-'
}

export const COLUMNS: any[] = [
  {
    title: '结算单号',
    align: 'left',
    width: 200,
    minWidth: '200px',
    colKey: 'settlementNo'
  },
  {
    title: '主体类型',
    width: 100,
    minWidth: '100px',
    colKey: 'subjectType',
    cell: (h, { row }) => h('span', subjectLabel(row.subjectType))
  },
  {
    title: '城市',
    width: 110,
    minWidth: '110px',
    colKey: 'cityCode'
  },
  {
    title: '结算周期',
    width: 190,
    minWidth: '190px',
    colKey: 'period',
    cell: (h, { row }) =>
      h('span', `${row.periodStart ?? '-'} ~ ${row.periodEnd ?? '-'}`)
  },
  {
    title: '订单数',
    width: 90,
    minWidth: '90px',
    colKey: 'orderCount'
  },
  {
    title: '佣金基数',
    width: 120,
    minWidth: '120px',
    colKey: 'grossAmount',
    cell: (h, { row }) => h('span', formatAmount(row.grossAmount))
  },
  {
    title: '佣金合计',
    width: 120,
    minWidth: '120px',
    colKey: 'commissionAmount',
    cell: (h, { row }) => h('span', formatAmount(row.commissionAmount))
  },
  {
    title: '应结净额',
    width: 120,
    minWidth: '120px',
    colKey: 'netAmount',
    cell: (h, { row }) =>
      h('span', { class: 'net-amount' }, formatAmount(row.netAmount))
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
    cell: (h, { row }) => h('span', formatDate(row.createTime))
  },
  {
    align: 'left',
    fixed: 'right',
    width: 90,
    minWidth: '90px',
    colKey: 'op',
    title: '操作'
  }
]
