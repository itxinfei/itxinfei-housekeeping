import { formatDateTimeToDateTimeString } from '@/utils/date'

export const COLUMNS = [
  {
    title: '评价人',
    colKey: 'name',
    width: 150,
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
    minWidth: '120px',
    width: 160,
    colKey: 'targetName'
  },
  {
    title: '评价图片',
    width: 150,
    minWidth: '150px',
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
    colKey: 'auditStatus'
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
