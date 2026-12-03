export const COLUMNS: any[] = [
  {
    title: '区域编号',
    align: 'left',
    width: 110,
    minWidth: '110px',
    colKey: 'cityCode'
  },
  { title: '区域名称', width: 170, minWidth: '150px', colKey: 'name' },
  { title: '区域负责人', width: 140, minWidth: '120px', colKey: 'managerName' },
  { title: '手机号码', minWidth: '160px', width: 160, colKey: 'managerPhone' },
  // { title: '服务范围', width: 250, minWidth: '250px', colKey: 'name' },
  {
    title: '状态',
    colKey: 'activeStatus',
    minWidth: '100px',
    width: 100,
    cell: (h, { row }) => {
      const statusList = {
        0: {
          label: '草稿'
        },
        1: {
          label: '禁用'
        },
        2: {
          label: '启用'
        }
      }
      // const status = row.activeStatus + 1
      return h(
        'span',
        {
          class: `status-dot status-dot-${row.activeStatus}`
        },
        statusList[row.activeStatus]?.label
      )
    }
  },
  {
    title: '更新时间',
    minWidth: '180px',
    width: 180,
    colKey: 'updateTime',
    sorter: true,
    sortType: 'all'
  },
  {
    align: 'left',
    fixed: 'right',
    width: 370,
    minWidth: '370px',
    colKey: 'op',
    title: '操作'
  }
]
