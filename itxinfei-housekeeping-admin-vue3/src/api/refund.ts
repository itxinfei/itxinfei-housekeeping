import { request } from '@/utils/request'

// 运营端退款记录分页查询（OP-REF-001）
export function getRefundRecordList(params: any) {
  return request.get({
    url: '/trade/operation/refund-record/page',
    params
  })
}

// 运营端重试失败退款单（OP-REF-001）
export function retryRefundRecord(id: any) {
  return request.post({
    url: `/trade/operation/refund-record/retry/${id}`
  })
}
