import { request } from '@/utils/request'

// 参数中心 - 配置项列表（GAP-CFG-005）
export function getSysConfigList(params: any) {
  return request.get({
    url: '/foundations/operation/sys-config/list',
    params
  })
}

// 参数中心 - 保存配置（校验类型/范围/关联规则 + 写审计）
export function saveSysConfig(data: any) {
  return request.post({
    url: '/foundations/operation/sys-config/save',
    data
  })
}

// 参数中心 - 变更历史
export function getConfigChangeLog(params: any) {
  return request.get({
    url: '/foundations/operation/sys-config/change-log',
    params
  })
}

// 参数中心 - 一键回滚
export function rollbackConfig(params: any) {
  return request.post({
    url: '/foundations/operation/sys-config/rollback',
    params
  })
}
