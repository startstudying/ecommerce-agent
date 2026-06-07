import request from '@/utils/request'
import type { LoginForm, RegisterForm, User } from '@/types'

/**
 * 用户相关接口
 */

/**
 * 用户登录
 */
export function login(data: LoginForm) {
  return request.post('/auth/login', data)
}

/**
 * 用户注册
 */
export function register(data: RegisterForm) {
  return request.post('/auth/register', data)
}

/**
 * 用户登出
 */
export function logout() {
  return request.post('/auth/logout')
}

/**
 * 获取当前用户信息
 */
export function getUserInfo() {
  return request.get('/user/info')
}

/**
 * 更新用户信息
 */
export function updateUserInfo(data: Partial<User>) {
  return request.put('/user/info', data)
}

/**
 * 修改密码
 */
export function changePassword(oldPassword: string, newPassword: string) {
  return request.post('/user/changePassword', {
    oldPassword,
    newPassword,
  })
}

/**
 * 上传头像
 */
export function uploadAvatar(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/user/avatar', formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  })
}

/**
 * 获取用户列表（管理员）
 */
export function getUsers(params?: { page?: number; size?: number; keyword?: string }) {
  return request.get('/admin/users', { params })
}

/**
 * 获取用户详情（管理员）
 */
export function getUserDetail(userId: number) {
  return request.get(`/admin/users/${userId}`)
}

/**
 * 更新用户状态（管理员）
 */
export function updateUserStatus(userId: number, status: number) {
  return request.put(`/admin/users/${userId}/status`, { status })
}

/**
 * 重置用户密码（管理员）
 */
export function resetUserPassword(userId: number, newPassword: string) {
  return request.post(`/admin/users/${userId}/resetPassword`, { newPassword })
}

/**
 * 获取用户角色列表（管理员）
 */
export function getRoles() {
  return request.get('/admin/roles')
}

/**
 * 分配用户角色（管理员）
 */
export function assignUserRoles(userId: number, roleIds: number[]) {
  return request.post(`/admin/users/${userId}/roles`, { roleIds })
}

export default {
  login,
  register,
  logout,
  getUserInfo,
  updateUserInfo,
  changePassword,
  uploadAvatar,
  getUsers,
  getUserDetail,
  updateUserStatus,
  resetUserPassword,
  getRoles,
  assignUserRoles,
}
