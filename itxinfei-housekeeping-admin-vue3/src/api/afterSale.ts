import { request } from '@/utils/request'

// 工单池分页（支持状态/类型/城市/超首响筛选）
export function getAfterSaleTicketList(value: any) {
  return request.get({
    url: '/orders-manager/operation/after-sale/tickets/page',
    params: value
  })
}

// 工单详情
export function getAfterSaleTicketDetail(id: any) {
  return request.get({
    url: `/orders-manager/operation/after-sale/tickets/${id}`
  })
}

// 受理工单（写受理人并启动首响 SLA）
export function acceptAfterSaleTicket(id: any) {
  return request.post({
    url: `/orders-manager/operation/after-sale/tickets/${id}/accept`
  })
}

// 回复或索要材料
export function replyAfterSaleTicket(id: any, value: any) {
  return request.post({
    url: `/orders-manager/operation/after-sale/tickets/${id}/reply`,
    data: value
  })
}

// 结案（重做/退款/补偿/驳回/无责/走保险）
export function resolveAfterSaleTicket(id: any, value: any) {
  return request.post({
    url: `/orders-manager/operation/after-sale/tickets/${id}/resolve`,
    data: value
  })
}
