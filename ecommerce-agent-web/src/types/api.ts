/** 统一 API 响应结构 */
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

/** 统一分页响应 */
export interface PageResponse<T> {
  records: T[]
  total: number
  page: number
  size: number
}

/** 统一分页请求参数 */
export interface PageParams {
  page?: number
  size?: number
}

/** 统一错误响应 */
export interface ApiError {
  code: number
  message: string
  details?: string[]
}
