import request from '@/utils/request'
import type { Product, ProductCategory } from '@/types'

/**
 * 商品相关接口
 */

/**
 * 获取商品列表
 */
export function getProducts(params?: {
  page?: number
  size?: number
  categoryId?: string
  keyword?: string
  sort?: string
  minPrice?: number
  maxPrice?: number
}) {
  return request.get('/products', { params })
}

/**
 * 获取商品详情
 */
export function getProductDetail(productId: string) {
  return request.get(`/products/${productId}`)
}

/**
 * 获取商品分类列表
 */
export function getCategories() {
  return request.get('/categories')
}

/**
 * 获取分类详情
 */
export function getCategoryDetail(categoryId: string) {
  return request.get(`/categories/${categoryId}`)
}

/**
 * 获取推荐商品
 */
export function getRecommendProducts(limit = 10) {
  return request.get('/products/recommend', { params: { limit } })
}

/**
 * 获取热门商品
 */
export function getHotProducts(limit = 10) {
  return request.get('/products/hot', { params: { limit } })
}

/**
 * 获取新品上市
 */
export function getNewProducts(limit = 10) {
  return request.get('/products/new', { params: { limit } })
}

/**
 * 搜索商品
 */
export function searchProducts(keyword: string, params?: { page?: number; size?: number }) {
  return request.get('/products/search', {
    params: {
      keyword,
      ...params,
    },
  })
}

// ==================== 管理员接口 ====================

/**
 * 创建商品（管理员）
 */
export function createProduct(data: Partial<Product>) {
  return request.post('/admin/products', data)
}

/**
 * 更新商品（管理员）
 */
export function updateProduct(productId: string, data: Partial<Product>) {
  return request.put(`/admin/products/${productId}`, data)
}

/**
 * 删除商品（管理员）
 */
export function deleteProduct(productId: string) {
  return request.delete(`/admin/products/${productId}`)
}

/**
 * 批量更新商品状态（管理员）
 */
export function batchUpdateProductStatus(productIds: string[], status: number) {
  return request.post('/admin/products/batch/status', {
    productIds,
    status,
  })
}

/**
 * 创建分类（管理员）
 */
export function createCategory(data: Partial<ProductCategory>) {
  return request.post('/admin/categories', data)
}

/**
 * 更新分类（管理员）
 */
export function updateCategory(categoryId: string, data: Partial<ProductCategory>) {
  return request.put(`/admin/categories/${categoryId}`, data)
}

/**
 * 删除分类（管理员）
 */
export function deleteCategory(categoryId: string) {
  return request.delete(`/admin/categories/${categoryId}`)
}

/**
 * 上传商品图片（管理员）
 */
export function uploadProductImage(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/admin/products/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  })
}

export default {
  getProducts,
  getProductDetail,
  getCategories,
  getCategoryDetail,
  getRecommendProducts,
  getHotProducts,
  getNewProducts,
  searchProducts,
  createProduct,
  updateProduct,
  deleteProduct,
  batchUpdateProductStatus,
  createCategory,
  updateCategory,
  deleteCategory,
  uploadProductImage,
}
