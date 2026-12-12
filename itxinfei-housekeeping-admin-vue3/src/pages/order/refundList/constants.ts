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
    title: '订单状态',
    colKey: 'ordersStatus',
    width: 76,
    minWidth: '130px',
    cell: (h, { row }) => {
      const statusList = {
        0: {
          label: '待支付'
        },
        100: {
          label: '派单中'
        },
        200: {
          label: '待服务'
        },
        300: {
          label: '服务中'
        },
        400: {
          label: '待评价'
        },
        500: {
          label: '订单完成'
        },
        600: {
          label: '订单取消'
        },
        700: {
          label: '已关闭'
        }
      }
      let status = 0
      if (row.ordersStatus === 500 || row.ordersStatus === 600) {
        status = 2
      } else {
        status = 0
      }
      return h(
        'span',
        {
          class: `status-dot status-dot-${status}`
        },
        statusList[row.ordersStatus]?.label
      )
    }
  },
  {
    title: '交易完成时间',
    minWidth: '180px',
    colKey: 'updateTime',
    sortType: 'all',
    cell: (h, { row }) =>
      h(
        'span',
        row.updateTime
          ? formatDateTimeToDateTimeString(new Date(row.updateTime))
          : '-'
      )
  },
  {
    title: '服务人员',
    colKey: 'serveProviderStaffName',
    width: 120,
    minWidth: '120px',
    cell: (h, { row }) => h('span', row.serveProviderStaffName || '-')
  },
  {
    title: '服务人员电话',
    width: 150,
    minWidth: '150px',
    colKey: 'serveProviderStaffPhone',
    cell: (h, { row }) => h('span', row.serveProviderStaffPhone || '-')
  },
  {
    title: '订单金额（元）',
    width: 150,
    minWidth: '150px',
    colKey: 'totalAmount'
  },
  {
    title: '实付金额（元）',
    width: 150,
    minWidth: '150px',
    colKey: 'realPayAmount'
  },
  {
    title: '交易状态',
    colKey: 'payStatus',
    width: 130,
    minWidth: '130px',
    // 2 未支付 4 已支付
    cell: (h, { row }) => {
      const statusList = {
        2: { label: '未支付', cls: 1 },
        4: { label: '已支付', cls: 2 }
      }
      const item = statusList[row.payStatus] || { label: '-', cls: 3 }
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
    width: 70,
    minWidth: '70px',
    colKey: 'op2',
    title: '操作'
  }
]
