import { request } from '@/utils/request'
// 运营端分页查询活动优惠券
export function getCouponList(data: any) {
  return request.get({
    url: '/market/operation/activity/page',
    params: data
  })
}
// 根据活动id查询活动优惠券领取记录
export function getCouponRecordList(data: any) {
  return request.get({
    url: '/market/operation/coupon/page',
    params: data
  })
}
// 活动保存
export function saveCoupon(data: any) {
  return request.post({
    url: '/market/operation/activity/save',
    data
  })
}
// 查询活动详情
export function getCouponDetail(id: any) {
  return request.get({
    url: `/market/operation/activity/${id}`
  })
}
// 活动撤销，即删除优惠券
export function deleteCoupon(id: any) {
  return request.post({
    url: `/market/operation/activity/revoke/${id}`
  })
}
// 券回退流水分页查询（OP-CPN-002）
export function getCouponUseBackList(data: any) {
  return request.get({
    url: '/market/operation/coupon/use-back/page',
    params: data
  })
}
// 手动作废优惠券（OP-CPN-003）
export function voidCoupon(data: any) {
  return request.post({
    url: '/market/operation/coupon/void',
    data
  })
}
