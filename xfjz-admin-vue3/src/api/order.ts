import { request } from '@/utils/request'

// 根据订单id查询
export function getOrderById(id: any) {
  return request.get({
    url: `/orders-manager/operation/orders/aggregation/${id}`
  })
}
// 订单分页查询
export function getOrderList(value: any) {
  return request.get({
    url: '/orders-manager/operation/orders/page',
    params: value
  })
}
// 取消订单（已支付订单由后端策略按状态发起退款）
export function cancelOrder(value: any) {
  return request.put({
    url: '/orders-manager/operation/orders/cancel',
    data: value
  })
}
// 历史订单分页查询
export function getHistoryOrderList(value: any) {
  return request.get({
    url: '/orders-history/operation/orders/page',
    params: value
  })
}
// 查询历史订单详情
export function getHistoryOrderById(id: any) {
  return request.get({
    url: `/orders-history/operation/orders/${id}`
  })
}
// 历史订单明细导出（OP-ORD-005，单次 ≤10000 条）
export function exportHistoryOrders(params: any) {
  return request.get({
    url: '/orders-history/operation/orders/export',
    params,
    responseType: 'blob'
  })
}
// 异常订单池分页（派单连续失败转人工）
export function getExceptionOrderList(value: any) {
  return request.get({
    url: '/orders-manager/operation/orders/exception/page',
    params: value
  })
}
// 异常池重新派单
export function redispatchExceptionOrder(id: any) {
  return request.put({
    url: `/orders-manager/operation/orders/redispatch/${id}`
  })
}
// 人工指派服务者/机构
export function assignExceptionOrder(value: any) {
  return request.put({
    url: '/orders-manager/operation/orders/assign',
    data: value
  })
}

// 运营代客下单（必须带 consumerUserId 指定客户）
export function placeOperationOrder(value: any) {
  return request.post({
    url: '/orders-manager/operation/orders/place',
    data: value
  })
}

// 运营代客支付（pay.realEnabled=false 时走沙箱直通，不产生真实扣款）
export function payOperationOrder(id: any, value: any) {
  return request.put({
    url: `/orders-manager/operation/orders/pay/${id}`,
    data: value
  })
}

// 线下收款确认（现金/对公转账到账后由运营确认；实收须与订单实付一致）
export function confirmOfflinePay(value: any) {
  return request.post({
    url: '/orders-manager/operation/orders/confirm-offline',
    data: value
  })
}

// 违约记录分页查询（OP-BRK-001）
export function getBreachRecordList(value: any) {
  return request.get({
    url: '/orders-manager/operation/breach-record/page',
    params: value
  })
}

// 违约聚合：按服务者汇总累计/近30天违约次数（OP-BRK-001）
export function getBreachAggregateList(value: any) {
  return request.get({
    url: '/orders-manager/operation/breach-record/aggregate',
    params: value
  })
}

// 服务单监管聚合（OP-ORD-006，按服务者汇总接单/完成/取消/违约与时长）
export function getServeMonitorList(value: any) {
  return request.get({
    url: '/orders-manager/operation/ordersServe/monitor/page',
    params: value
  })
}

// 运营看板首页汇总（OP-DASH-001 全量指标）
export function getDashboardSummary() {
  return request.get({
    url: '/orders-manager/operation/orders/dashboard-summary'
  })
}
