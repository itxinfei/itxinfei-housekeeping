import { request } from '@/utils/request'

// 运营结算单分页（支持状态/主体类型筛选）
export function getSettlementList(value: any) {
  return request.get({
    url: '/trade/operation/settlement',
    params: value
  })
}

// 结算单详情（表头 + 明细）
export function getSettlementDetail(id: any) {
  return request.get({
    url: `/trade/operation/settlement/${id}`
  })
}

// 打款登记：回填凭证号/时间/操作人，金额须等于应结净额
export function paySettlement(id: any, value: any) {
  return request.post({
    url: `/trade/operation/settlement/${id}/pay`,
    data: value
  })
}

// 人工调整：必填原因，生成人工调整明细并回写净额
export function adjustSettlement(id: any, value: any) {
  return request.post({
    url: `/trade/operation/settlement/${id}/adjust`,
    data: value
  })
}

// 归档：仅已打款结算单可归档
export function archiveSettlement(id: any) {
  return request.post({
    url: `/trade/operation/settlement/${id}/archive`
  })
}

// 运营处理异议：accepted=true 认错回待确认，false 不认写回复
export function resolveSettlementDispute(id: any, value: any) {
  return request.post({
    url: `/trade/operation/settlement/${id}/dispute/resolve`,
    params: value
  })
}
