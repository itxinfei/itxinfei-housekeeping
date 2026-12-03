import { request } from '@/utils/request'

// 运营端评价分页查询
export function evaluationPage(params: any) {
  return request.get({
    url: '/customer/operation/evaluation/page',
    params
  })
}

// 运营端回复评价
export function evaluationReply(data: any) {
  return request.post({
    url: '/customer/operation/evaluation/reply',
    data
  })
}

// 运营端删除评价（逻辑删除）
export function evaluationDelete(id: any) {
  return request.delete({
    url: `/customer/operation/evaluation/${id}`
  })
}

// 运营端审核评价（通过/驳回）
export function evaluationAudit(id: any, data: any) {
  return request.post({
    url: `/customer/operation/evaluation/audit/${id}`,
    data
  })
}

// 运营端评价举报分页查询（OP-EVL-002）
export function evaluationReportPage(params: any) {
  return request.get({
    url: '/customer/operation/evaluation/report/page',
    params
  })
}

// 运营端处理评价举报（隐藏评价/警告用户 或 驳回举报）
export function evaluationReportHandle(id: any, data: any) {
  return request.post({
    url: `/customer/operation/evaluation/report/handle/${id}`,
    data
  })
}
