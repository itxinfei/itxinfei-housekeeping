import { request } from '@/utils/request'
import type { loginResult, userInfoResult } from '@/api/model/userModel'

// 登录
// 账号登录
export const userLogins = (params: any) =>
  request.post<loginResult>({
    url: `/foundations/open/login`,
    data: params
  })
// 获取用户信息
export const getUserInfo = () =>
  request.get<userInfoResult>({
    url: `/users/me`
  })
