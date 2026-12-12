import { formatDateTimeToDateTimeString } from '@/utils/date'

export const COLUMNS: any[] = [
  {
    title: '评价人',
    colKey: 'name',
    width: 120,
    minWidth: '120px'
  },
  {
    title: '评价内容',
    align: 'left',
    width: 250,
    minWidth: '250px',
    colKey: 'content'
  },
  {
    title: '评价对象',
    minWidth: '130px',
    width: 130,
    colKey: 'targetName'
  },
  {
    title: '评价图片',
    width: 90,
    minWidth: '90px',
    colKey: 'picture'
  },
  {
    title: '评价评分',
    minWidth: '100px',
    width: 100,
    colKey: 'score_array'
  },
  {
    title: '评价时间',
    width: 180,
    minWidth: '180px',
    colKey: 'createTime',
    cell: (h, { row }) =>
      h(
        'span',
        row.createTime
          ? formatDateTimeToDateTimeString(new Date(row.createTime))
          : '-'
      )
  },
  {
    title: '审核状态',
    width: 100,
    minWidth: '100px',
    colKey: 'auditStatus',
    // 0 待审核 1 已通过 2 已驳回
    cell: (h, { row }) => {
      const statusList = {
        0: { label: '待审核', cls: 0 },
        1: { label: '已通过', cls: 2 },
        2: { label: '已驳回', cls: 1 }
      }
      const item = statusList[row.auditStatus] || { label: '-', cls: 3 }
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
    width: 280,
    minWidth: '280px',
    colKey: 'op',
    title: '操作'
  }
]
