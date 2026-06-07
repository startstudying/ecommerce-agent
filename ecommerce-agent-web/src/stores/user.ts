import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import request from '@/utils/request'

export interface UserInfo {
  id: number
  username: string
  nickname?: string
  avatar?: string
  email?: string
  phone?: string
  roles: string[]
  permissions: string[]
}

export const useUserStore = defineStore('user', () => {
  // State
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(null)

  // Getters
  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.roles?.includes('admin') ?? false)
  const isAgent = computed(() => userInfo.value?.roles?.includes('agent') ?? false)

  // Actions
  const setToken = (newToken: string) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUserInfo = (info: UserInfo) => {
    userInfo.value = info
  }

  const login = async (username: string, password: string) => {
    const res: any = await request.post('/auth/login', {
      username,
      password,
    })
    setToken(res.data.token)
    setUserInfo(res.data.userInfo)
    return res
  }

  const register = async (data: {
    username: string
    password: string
    email?: string
    phone?: string
  }) => {
    return request.post('/auth/register', data)
  }

  const getUserInfo = async () => {
    const res: any = await request.get('/user/info')
    setUserInfo(res.data)
    return res.data
  }

  const updateUserInfo = async (data: Partial<UserInfo>) => {
    const res: any = await request.put('/user/info', data)
    setUserInfo({ ...userInfo.value, ...res.data } as UserInfo)
    return res
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
  }

  const changePassword = async (oldPassword: string, newPassword: string) => {
    return request.post('/user/changePassword', {
      oldPassword,
      newPassword,
    })
  }

  return {
    // State
    token,
    userInfo,
    // Getters
    isLoggedIn,
    isAdmin,
    isAgent,
    // Actions
    setToken,
    setUserInfo,
    login,
    register,
    getUserInfo,
    updateUserInfo,
    logout,
    changePassword,
  }
})
