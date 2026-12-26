import { apiFetch } from '@/lib/api-client'

import type { IResponse } from '../types/response.type'

export interface MenuNode {
  id: number
  name: string
  route: string
  icon: string
  permission: string
  parentId: number
  sort: number
  children: MenuNode[]
}

export interface AuthUserProfile {
  id: number
  username: string
  nickname: string
  email: string
  avatar: string
  userType: string
  roles: string[]
  permissions: string[]
  menus: MenuNode[]
}

export interface LoginPayload {
  username: string
  password: string
  rememberMe?: boolean
}

export async function loginApi(payload: LoginPayload) {
  return await apiFetch<IResponse<AuthUserProfile>>('/auth/login', {
    method: 'post',
    body: payload,
  })
}

export async function fetchProfileApi() {
  return await apiFetch<IResponse<AuthUserProfile>>('/auth/me', {
    method: 'get',
  })
}

export async function logoutApi() {
  return await apiFetch<IResponse<boolean>>('/auth/logout', {
    method: 'post',
  })
}
