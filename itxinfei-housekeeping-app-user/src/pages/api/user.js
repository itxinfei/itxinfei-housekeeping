// C 端用户相关接口：登录、服务列表、我的订单
import { request } from '@/utils/request';

/**
 * C 端登录（微信 code 换 openId）
 * 开发环境 H5 拿不到微信 code 时传约定值 __DEV_WX_CODE__，后端 dev/test profile 会走固定测试账号
 */
export const loginForCommonUser = (code) =>
  request({ url: '/customer/open/login/common/user', method: 'post', data: { code } });

// 注意：foundations 服务的网关前缀是 /foundations，customer 是 /customer，两者不要混

/** 已开通服务区域列表（C 端选城市用，foundations） */
export const getActiveRegionList = () =>
  request({ url: '/foundations/consumer/region/activeRegionList', method: 'get' });

/** 首页服务搜索（cityCode 必填，foundations） */
export const getServeList = (params) =>
  request({ url: '/foundations/customer/serve/search', method: 'get', params });

/** 服务详情（foundations，含价格、单位、上门费与服务详图） */
export const getServeDetail = (id) =>
  request({ url: `/foundations/customer/serve/${id}`, method: 'get' });

/**
 * 我的订单列表（滚动分页：sortBy 传上一页最后一条的排序值，不传则从头开始）
 * 后端不认 pageNum/pageSize，传了无效
 */
export const getMyOrders = (params) =>
  request({
    url: '/orders-manager/consumer/orders/consumerQueryList',
    method: 'get',
    params
  });

/** 订单详情 */
export const getOrderDetail = (id) =>
  request({ url: `/orders-manager/consumer/orders/${id}`, method: 'get' });

/** 取消订单（cancelReason 可空） */
export const cancelOrder = (data) =>
  request({ url: '/orders-manager/consumer/orders/cancel', method: 'put', data });
