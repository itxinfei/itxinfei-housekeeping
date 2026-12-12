import { request } from '@/utils/request'

// 敏感词库列表（启用中）
export function getSensitiveWordList() {
  return request.get({
    url: '/foundations/operation/sensitive-word/list'
  })
}

// 新增敏感词（同名已删除会自动复活）
export function addSensitiveWord(data: { word: string; remark?: string }) {
  return request.post({
    url: '/foundations/operation/sensitive-word/add',
    params: data
  })
}

// 删除敏感词（逻辑删除）
export function deleteSensitiveWord(id: number | string) {
  return request.delete({
    url: '/foundations/operation/sensitive-word/delete',
    params: { id }
  })
}
