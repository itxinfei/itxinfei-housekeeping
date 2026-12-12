import {
  request
} from "../../utils/request.js"

// 手机号登录
export const phoneLogins = (params) =>
  request({
    url: `/customer/open/login/worker`,
    method: 'post',
    params
  })
// 发送短信验证码
export const getsmsCode = (params) =>
  request({
    url: `/publics/sms-code/send`,
    method: 'post',
    params
  })
// 获取当前用户信息
export const getUserInfo = (params) =>
  request({
    url: `/customer/worker/serve-provider/currentUserInfo`,
    method: 'get',
    params
  })
// 退出登录（服务端同步失效 token，CU-AUTH-002）
export const logout = () =>
  request({
    url: `/customer/consumer/common-user/logout`,
    method: 'post'
  })
// 申请注销账号（进入 30 天冷静期）
export const cancelAccount = () =>
  request({
    url: `/customer/consumer/common-user/cancel`,
    method: 'post'
  })
// 查询注销申请状态
export const getCancelStatus = () =>
  request({
    url: `/customer/consumer/common-user/cancel/status`,
    method: 'get'
  })
// 撤销注销申请
export const revokeCancel = () =>
  request({
    url: `/customer/consumer/common-user/cancel/revoke`,
    method: 'post'
  })