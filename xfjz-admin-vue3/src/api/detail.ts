import { request } from '@/utils/request'
import type { ListResult } from '@/api/model/listModel'

export function getProjectList() {
  return request.get<ListResult>({
    url: '/get-detail-list'
  })
}
// 首页数据
export function getDashBoardData(params) {
  return request.get({
    url: '/orders-history/operation/orders-statistics/homePage',
    params
  })
}
// 导出统计数据
export function exportStatisticsData(params) {
  return request.get({
    url: '/orders-history/operation/orders-statistics/downloadStatistics',
    params,
    responseType: 'blob'
  })
}
// 订单多维统计分组（OP-DASH-002）
export function getStatisticsGroupData(params) {
  return request.get({
    url: '/orders-history/operation/orders-statistics/group',
    params
  })
}
// 分组统计报表导出（OP-DASH-003，与页面同口径）
export function exportStatisticsGroupData(params) {
  return request.get({
    url: '/orders-history/operation/orders-statistics/group/export',
    params,
    responseType: 'blob'
  })
}
