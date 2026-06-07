import request from '@/utils/request'

/** 预览 CSV 导入 */
export function previewImport(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/merchant/products/import/preview', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}

/** 确认导入 */
export function confirmImport(rows: any[]) {
  return request.post('/merchant/products/import/confirm', rows)
}

/** 下载商品导入错误报告 */
export function downloadProductErrorReport(importResult: any) {
  return request.post('/merchant/products/import/error-report', importResult, {
    responseType: 'blob',
  })
}

/** 获取商品导入历史 */
export function getProductImportHistory() {
  return request.get('/merchant/products/import/history')
}
