import { request } from '@/utils/request'

// 次卡模板列表（MK-CARD-001）
export function getPassTemplateList() {
  return request.get({
    url: '/market/operation/pass/template/list'
  })
}

// 新增次卡模板
export function addPassTemplate(data: {
  name: string
  totalCount: number
  discountRate: number
  validDays: number
  status: number
}) {
  return request.post({
    url: '/market/operation/pass/template/add',
    data
  })
}

// 删除次卡模板
export function deletePassTemplate(id: number | string) {
  return request.delete({
    url: '/market/operation/pass/template/delete',
    params: { id }
  })
}

// 发放次卡给用户
export function grantPass(data: {
  userId: number | string
  templateId: number | string
}) {
  return request.post({
    url: '/market/operation/pass/grant',
    params: data
  })
}

// 次卡持有台账分页（S3-A5）：userId / templateId / status 均可选
export function getPassLedger(data: {
  pageNo: number
  pageSize: number
  userId?: number | string
  templateId?: number | string
  status?: number
}) {
  return request.get({
    url: '/market/operation/pass/ledger',
    params: data
  })
}

// 某张次卡的核销/回退流水（S3-A5）
export function getPassRecords(passUserId: number | string) {
  return request.get({
    url: `/market/operation/pass/${passUserId}/records`
  })
}
