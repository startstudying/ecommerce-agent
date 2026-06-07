import request from '@/utils/request'

export interface SystemAlert {
  id: number
  alertType: string
  level: string
  title: string
  content: string
  status: string
  createdAt: string
  handledAt: string | null
  handledBy: string | null
}

export function listAlerts(params?: { status?: string; level?: string }) {
  return request.get<SystemAlert[]>('/api/system/alerts', { params })
}

export function listActiveAlerts() {
  return request.get<SystemAlert[]>('/api/system/alerts/active')
}

export function getAlertStats() {
  return request.get<{ activeCount: number }>('/api/system/alerts/stats')
}

export function handleAlert(id: number, status: string, handledBy?: string) {
  return request.put<boolean>(`/api/system/alerts/${id}/handle`, null, {
    params: { status, handledBy }
  })
}
