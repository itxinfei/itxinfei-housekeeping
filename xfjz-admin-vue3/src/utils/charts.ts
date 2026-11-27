import dayjs from 'dayjs'

/**
 * 获取随机数
 *
 * @param {number} [num=100]
 * @returns
 *
 * @memberOf DashboardBase
 */
export function getRandomArray(num = 100): number {
  let resultNum = Number((Math.random() * num).toFixed(0))

  if (resultNum <= 1) {
    resultNum = 1
  }

  return resultNum
}
export const dateTag = [
  {
    tag: '7天',
    time: [
      dayjs().subtract(7, 'day').format('YYYY-MM-DD'),
      dayjs().subtract(1, 'day').format('YYYY-MM-DD')
    ],
    num: 7
  },
  {
    tag: '15天',
    time: [
      dayjs().subtract(15, 'day').format('YYYY-MM-DD'),
      dayjs().subtract(1, 'day').format('YYYY-MM-DD')
    ],
    num: 15
  },
  {
    tag: '30天',
    time: [
      dayjs().subtract(30, 'day').format('YYYY-MM-DD'),
      dayjs().subtract(1, 'day').format('YYYY-MM-DD')
    ],
    num: 30
  },
  {
    tag: '90天',
    time: [
      dayjs().subtract(90, 'day').format('YYYY-MM-DD'),
      dayjs().subtract(1, 'day').format('YYYY-MM-DD')
    ],
    num: 90
  }
]
