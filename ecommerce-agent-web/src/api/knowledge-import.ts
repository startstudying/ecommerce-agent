import request from '@/utils/request'

/** 预览知识库 CSV 导入 */
export function previewKnowledgeImport(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/api/merchant/knowledge/import/preview', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}

/** 确认知识库导入 */
export function confirmKnowledgeImport(rows: any[]) {
  return request.post('/api/merchant/knowledge/import/confirm', rows)
}

/** 下载知识库导入错误报告 */
export function downloadKnowledgeErrorReport(importResult: any) {
  return request.post('/api/merchant/knowledge/import/error-report', importResult, {
    responseType: 'blob',
  })
}

/** 获取知识库导入历史 */
export function getKnowledgeImportHistory() {
  return request.get('/api/merchant/knowledge/import/history')
}
