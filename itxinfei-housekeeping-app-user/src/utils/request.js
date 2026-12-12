import { baseUrl } from './env'

// 参数： url:请求地址  params：GET 查询参数 / POST body（本工程 GET 用 params，POST 用 data）
//       method：请求方式
const TOKEN_STORAGE_KEY = 'token'

/** 写入登录 token */
export function setToken(token) {
  uni.setStorageSync(TOKEN_STORAGE_KEY, token)
}

/** 清除登录 token */
export function clearToken() {
  uni.removeStorageSync(TOKEN_STORAGE_KEY)
}

// 参数： url:请求地址  param：请求参数  method：请求方式 callBack：回调函数
export function request({ url = "", params = {}, data = {}, method = "GET" }) {

  // method 统一大写：调用方可能传 'get'/'GET'，否则 GET 分支判断失效会把 params 丢掉
  const methodUpper = String(method || 'GET').toUpperCase()

  // 获取token
  const token = uni.getStorageSync(TOKEN_STORAGE_KEY)
  let header = {
    "Access-Control-Allow-Origin": "*",
    "Content-Type": "application/json;charset=UTF-8",
    Authorization: token,
  }

  const requestRes = new Promise((resolve, reject) => {
    uni.request({
      url: baseUrl + url,
      data: methodUpper === 'GET' ? params : data,
      header: header,
      method: methodUpper,
      sslVerify: false
    }).then((res) => {
      const body = res.data
      // 网关对未带 token / token 无效的 C 端接口返回 HTTP 401 或业务码 403「拒绝访问」
      const needLogin =
        res.statusCode == 401 ||
        res.statusCode == 403 ||
        (body && body.code == 403)
      if (needLogin) {
        uni.showToast({
          title: '请先登录',
          duration: 2000,
          icon: 'none',
        })
        clearToken()
        uni.redirectTo({
          url: '/pages/login/index'
        })
        return false
      }
      // 账号被冻结（605）：清 token 并跳登录页
      let routes = getCurrentPages()
      const currentRoute = routes.length ? routes[routes.length - 1].route : ''
      if (body && body.code == 605 && currentRoute !== 'pages/login/index') {
        clearToken()
        uni.redirectTo({
          url: '/pages/login/index'
        })
        return false
      }
      if (body && (body.code == 0 || body.code == 200)) {
        resolve(body)
      } else {
        // 业务失败：把消息打平到 msg，便于页面直接展示
        reject({ code: body?.code, msg: body?.msg || '请求失败，请稍后重试' })
      }
    }).catch((err) => {
      reject({ code: -1, msg: err?.data?.msg || err?.msg || '网络异常，请检查连接' })
    })
  })
  return requestRes
}
