import { formatDateTimeToDateTimeString } from '@/utils/date'

export const COLUMNS: any[] = [
  {
    title: '订单编号',
    align: 'left',
    fixed: 'left',
    width: 200,
    minWidth: '200px',
    colKey: 'id'
  },
  { title: '服务名称', width: 150, minWidth: '150px', colKey: 'serveItemName' },
  {
    title: '下单时间',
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
    title: '服务地址',
    colKey: 'serveAddress',
    width: 200,
    minWidth: '288px'
  },
  {
    title: '预约时间',
    minWidth: '180px',
    colKey: 'serveStartTime',
    sortType: 'all',
    cell: (h, { row }) =>
      h(
        'span',
        row.serveStartTime
          ? formatDateTimeToDateTimeString(new Date(row.serveStartTime))
          : '-'
      )
  },
  {
    title: '指派超时',
    colKey: 'isTransferManual',
    width: 120,
    minWidth: '120px',
    // 0 未超时 1 已超时转人工（字段对应后端 OrdersDispatch.isTransferManual）
    cell: (h, { row }) => {
      const list = {
        0: { label: '未超时', cls: 0 },
        1: { label: '已转人工', cls: 1 }
      }
      const item = list[row.isTransferManual] || { label: '-', cls: 3 }
      return h(
        'span',
        { class: `status-dot status-dot-${item.cls}` },
        item.label
      )
    }
  },
  {
    align: 'left',
    fixed: 'right',
    width: 157,
    minWidth: '157px',
    colKey: 'op',
    title: '操作'
  }
]
