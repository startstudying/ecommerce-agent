import request from '@/utils/request'

export interface DocumentItem {
  id: number
  docName: string
  fileType: string
  fileSize: number
  status: string
  chunkCount: number
  createdAt: string
}

export interface SearchResult {
  docName: string
  chunkContent: string
  score: number
  pageNo: number
  sectionTitle: string
}

export function uploadDocument(kbId: number, file: File) {
  const formData = new FormData()
  formData.append('kbId', String(kbId))
  formData.append('file', file)
  return request.post('/knowledge/documents/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function listDocuments(kbId?: number) {
  return request.get('/knowledge/documents', { params: { kbId } })
}

export function deleteDocument(docId: number) {
  return request.delete(`/knowledge/documents/${docId}`)
}

export function reindexDocument(docId: number) {
  return request.post(`/knowledge/documents/${docId}/reindex`)
}

export function searchKnowledge(query: string, kbId?: number, topK?: number) {
  return request.post('/knowledge/documents/search', { query, kbId, topK })
}
