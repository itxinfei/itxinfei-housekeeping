// C 端下单相关接口：服务详情、地址簿、折扣、优惠券、权益包、提交订单
import { request } from '@/utils/request';

/** 服务详情（foundations，含上门费 visitFee） */
export const getServeDetail = (serveId) =>
  request({ url: `/foundations/customer/serve/${serveId}`, method: 'get' });

/** 地址簿分页 */
export const getAddressPage = (params) =>
  request({ url: '/customer/consumer/address-book/page', method: 'get', params });

/** 默认地址（无则返回空对象） */
export const getDefaultAddress = () =>
  request({ url: '/customer/consumer/address-book/defaultAddress', method: 'get' });

/** 新增地址 */
export const addAddress = (data) =>
  request({ url: '/customer/consumer/address-book', method: 'post', data });

/** 我的阶梯折扣 */
export const getMyDiscount = () =>
  request({ url: '/orders-manager/consumer/discount/my', method: 'get' });

/** 当前服务可用优惠券 */
export const getAvailableCoupons = (params) =>
  request({
    url: '/orders-manager/consumer/orders/getAvailableCoupons',
    method: 'get',
    params
  });

/** 我的权益包列表 */
export const getMyPassList = () =>
  request({ url: '/market/consumer/pass/list', method: 'get' });

/** 提交订单 */
export const submitOrder = (data) =>
  request({ url: '/orders-manager/consumer/orders/place', method: 'post', data });
