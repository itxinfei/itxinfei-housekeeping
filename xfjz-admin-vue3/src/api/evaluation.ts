import { request } from '@/utils/request'

// 运营端评价分页查询
export function evaluationPage(params) {
  return request.get({
    url: '/customer/operation/evaluation/page',
    params
  })
}

// 运营端回复评价
export function evaluationReply(data) {
  return request.post({
    url: '/customer/operation/evaluation/reply',
    data
  })
}

// 运营端删除评价（逻辑删除）
export function evaluationDelete(id) {
  return request.delete({
    url: `/customer/operation/evaluation/${id}`
  })
}

// 运营端审核评价（通过/驳回）
export function evaluationAudit(id, data) {
  return request.post({
    url: `/customer/operation/evaluation/audit/${id}`,
    data
  })
}
