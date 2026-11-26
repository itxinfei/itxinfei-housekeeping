import { formatDateTimeToDateTimeString } from '@/utils/date'

export const COLUMNS = [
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
      return h('span', { class: `status-dot status-dot-${item.cls}` }, item.label)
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
export const PERSON_COLUMNS = [
  {
    // title: '单选',
    // align: 'center',
    colKey: 'row-select',
    type: 'single',
    // 允许单选(Radio)取消行选中
    checkProps: { allowUncheck: true },

    // 禁用行选中方式一：使用 disabled 禁用行（示例代码有效，勿删，随时需要测试）。disabled 参数：{row: RowData; rowIndex: number })
    // 这种方式禁用行选中，当前行会添加行类名 t-table__row--disabled，禁用行文字变灰
    // disabled: ({ rowIndex }) => rowIndex === 1 || rowIndex === 3,

    // 禁用行选中方式二：使用 checkProps 禁用行（示例代码有效，勿删，随时需要测试）
    // 这种方式禁用行选中，行文本不会变灰，不会添加类名 t-table__row--disabled
    // checkProps: ({ rowIndex }) => ({ disabled: rowIndex % 2 !== 0 }),
    width: 40
  },
  {
    title: '个人/企业编号',
    align: 'left',
    width: 147,
    minWidth: '147px',
    colKey: 'id'
  },
  {
    title: '服务人员姓名（个体）',
    width: 160,
    minWidth: '160px',
    colKey: 'serveProviderStaffName',
    cell: (h, { row }) => h('span', row.serveProviderStaffName || '-')
  },
  {
    title: '企业名称',
    minWidth: '188px',
    colKey: 'serveProviderName',
    cell: (h, { row }) => h('span', row.serveProviderName || '-')
  },
  {
    title: '电话号码',
    colKey: 'contactsPhone',
    width: 119,
    minWidth: '119px'
  },
  {
    title: '已接单量',
    colKey: 'ordersStatus',
    width: 76,
    minWidth: '76px',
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
    title: '接单状态',
    colKey: 'canPickUp',
    width: 90,
    minWidth: '90px',
    cell: (h, { row }) => {
      // -1 未设置 0 休息中 1 接单中
      const statusList = {
        '-1': { label: '未设置', cls: 3 },
        0: { label: '休息中', cls: 1 },
        1: { label: '接单中', cls: 2 }
      }
      const item = statusList[row.canPickUp] || { label: '-', cls: 3 }
      return h('span', { class: `status-dot status-dot-${item.cls}` }, item.label)
    }
  },
  {
    title: '距离（公里）',
    minWidth: '104px',
    width: 104,
    colKey: 'distance',
    cell: (h, { row }) => h('span', row.distance ?? '-')
  },
  {
    align: 'left',
    fixed: 'right',
    width: 90,
    minWidth: '90px',
    colKey: 'op2',
    title: '操作'
  }
]
