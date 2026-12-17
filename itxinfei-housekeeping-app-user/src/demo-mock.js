/**
 * 演示站专用假数据层
 * ------------------------------------------------------------------
 * 只在 `vite build --mode demo`（.env.demo 里 VITE_DEMO=true）时生效；
 * 正常构建时本文件仍被引入，但逻辑不执行，接口走真实网关。
 * 不修改 request.js，不污染业务代码。
 */

const ENABLED = import.meta.env.VITE_DEMO === 'true';

// 演示站服务配图：真实数据的 serveItemIcon 来自 serve_sync 同步表，
// 这里用同风格线稿（品牌红 #F74346）代替，避免卡片出现空白占位块。
const ICON_DIR = '/static/demo-serves/';
const ICON = {
  mop: ICON_DIR + 'mop.png',
  spray: ICON_DIR + 'spray.png',
  ac: ICON_DIR + 'ac.png',
  pan: ICON_DIR + 'pan.png',
  scraper: ICON_DIR + 'scraper.png'
};

const CITIES = [
  { id: 1, name: '杭州市', cityCode: '0571' },
  { id: 2, name: '上海市', cityCode: '021' },
  { id: 3, name: '武汉市', cityCode: '027' }
];

const SERVES = [
  {
    id: '1860000000000000001',
    serveItemName: '空调维修 · 2 小时',
    serveItemIcon: ICON.mop,
    serveItemImg: ICON.mop,
    detailImg: '',
    price: 128,
    unit: 1,
    visitFee: 0,
    serveTypeName: '家电维修'
  },
  {
    id: '1860000000000000002',
    serveItemName: '水电维修 · 4 小时',
    serveItemIcon: ICON.spray,
    serveItemImg: ICON.spray,
    detailImg: '',
    price: 298,
    unit: 3,
    visitFee: 0,
    serveTypeName: '水电维修'
  },
  {
    id: '1860000000000000003',
    serveItemName: '空调清洗 · 挂机',
    serveItemIcon: ICON.ac,
    serveItemImg: ICON.ac,
    detailImg: '',
    price: 120,
    unit: 4,
    visitFee: 20,
    serveTypeName: '家电清洗'
  },
  {
    id: '1860000000000000004',
    serveItemName: '管道疏通 · 2 小时',
    serveItemIcon: ICON.pan,
    serveItemImg: ICON.pan,
    detailImg: '',
    price: 158,
    unit: 1,
    visitFee: 0,
    serveTypeName: '管道疏通'
  },
  {
    id: '1860000000000000005',
    serveItemName: '家电维修 · 6 小时',
    serveItemIcon: ICON.scraper,
    serveItemImg: ICON.scraper,
    detailImg: '',
    price: 428,
    unit: 3,
    visitFee: 0,
    serveTypeName: '家电维修'
  }
];

const ORDERS = [
  {
    id: '1860000000000001001',
    ordersCode: 'JZ20261208001201',
    ordersStatus: 200,
    serveItemName: '空调维修 · 2 小时',
    serveItemImg: ICON.mop,
    serveStartTime: '2026-12-08 14:00:00',
    serveAddress: '杭州市西湖区文三路 128 号 3 幢 1902',
    contactsName: '林女士',
    contactsPhone: '138****6621',
    realPayAmount: 128,
    totalAmount: 128,
    discountAmount: 0,
    purNum: 2,
    price: 64,
    unit: 1,
    visitFee: 0,
    serverName: '王建国',
    serveTypeName: '家电维修',
    createTime: '2026-12-07 20:15:00',
    cancelReason: '',
    cancelTime: '',
    paymentTimeout: '2026-12-07 20:45:00'
  },
  {
    id: '1860000000000001002',
    ordersCode: 'JZ20261207001188',
    ordersStatus: 500,
    serveItemName: '水电维修 · 4 小时',
    serveItemImg: ICON.spray,
    serveStartTime: '2026-12-07 09:00:00',
    serveAddress: '杭州市滨江区江南大道 9 号 2 单元 601',
    contactsName: '陈先生',
    contactsPhone: '139****3388',
    realPayAmount: 298,
    totalAmount: 318,
    discountAmount: 20,
    purNum: 1,
    price: 298,
    unit: 3,
    visitFee: 0,
    serverName: '陈志强',
    serveTypeName: '水电维修',
    createTime: '2026-12-06 18:02:00',
    cancelReason: '',
    cancelTime: '',
    paymentTimeout: ''
  },
  {
    id: '1860000000000001003',
    ordersCode: 'JZ20261206001066',
    ordersStatus: 300,
    serveItemName: '空调清洗 · 挂机',
    serveItemImg: ICON.ac,
    serveStartTime: '2026-12-06 15:00:00',
    serveAddress: '杭州市拱墅区莫干山路 66 号 1 幢 502',
    contactsName: '周女士',
    contactsPhone: '137****9021',
    realPayAmount: 260,
    totalAmount: 260,
    discountAmount: 0,
    purNum: 2,
    price: 120,
    unit: 4,
    visitFee: 20,
    serverName: '刘师傅',
    serveTypeName: '家电清洗',
    createTime: '2026-12-05 21:40:00',
    cancelReason: '客户临时调整时间',
    cancelTime: '2026-12-06 10:12:00',
    paymentTimeout: ''
  }
];

/** 逐条匹配请求路径；命中返回业务体，未命中返回 null 交给真实网络 */
function resolve(path, options) {
  const query = options && options.data ? options.data : {};

  if (path === '/foundations/consumer/region/activeRegionList') {
    return { code: 0, msg: 'ok', data: CITIES };
  }
  if (path === '/foundations/customer/serve/search') {
    const kw = String((query && query.keyword) || '').trim();
    const list = kw ? SERVES.filter((s) => s.serveItemName.includes(kw)) : SERVES;
    return { code: 0, msg: 'ok', data: list };
  }
  let m = path.match(/^\/foundations\/customer\/serve\/([^/]+)$/);
  if (m) {
    const hit = SERVES.find((s) => String(s.id) === String(m[1])) || SERVES[0];
    return { code: 0, msg: 'ok', data: hit };
  }
  if (path === '/orders-manager/consumer/orders/consumerQueryList') {
    // tab 传 ordersStatus 做筛选，null/空 表示"全部"
    const st = query && query.ordersStatus;
    const filtered = st === undefined || st === null || st === ''
      ? ORDERS
      : ORDERS.filter((o) => String(o.ordersStatus) === String(st));
    return { code: 0, msg: 'ok', data: filtered };
  }
  m = path.match(/^\/orders-manager\/consumer\/orders\/([^/]+)$/);
  if (m && m[1] !== 'cancel' && m[1] !== 'place' && m[1] !== 'consumerQueryList') {
    const hit = ORDERS.find((o) => String(o.id) === String(m[1])) || ORDERS[0];
    return { code: 0, msg: 'ok', data: hit };
  }
  if (path === '/orders-manager/consumer/orders/cancel') {
    return { code: 0, msg: 'ok', data: true };
  }
  if (path === '/orders-manager/consumer/orders/place') {
    return { code: 0, msg: 'ok', data: { ordersId: ORDERS[0].id, ordersCode: ORDERS[0].ordersCode } };
  }
  if (path === '/customer/open/login/common/user') {
    return { code: 0, msg: 'ok', data: { token: 'demo-token', id: 'demo', nickname: '演示用户' } };
  }
  if (path === '/customer/consumer/address-book/defaultAddress' ||
      path === '/customer/consumer/address-book/page' ||
      path === '/customer/consumer/address-book') {
    return { code: 0, msg: 'ok', data: [] };
  }
  if (path === '/market/consumer/pass/list' ||
      path === '/orders-manager/consumer/discount/my' ||
      path === '/orders-manager/consumer/orders/getAvailableCoupons') {
    return { code: 0, msg: 'ok', data: [] };
  }
  return null;
}

if (ENABLED) {
  const rawRequest = uni.request;
  uni.request = function (options) {
    const path = String((options && options.url) || '').replace(/^\/api/, '').split('?')[0];
    let body = null;
    try {
      body = resolve(path, options);
    } catch (e) {
      body = null;
    }
    if (!body) return rawRequest.call(uni, options);
    return new Promise((resolve) => {
      setTimeout(() => {
        const res = { data: body, statusCode: 200, header: {}, errMsg: 'request:ok' };
        if (options.success) options.success(res);
        if (options.complete) options.complete(res);
        resolve(res);
      }, 30);
    });
  };
}