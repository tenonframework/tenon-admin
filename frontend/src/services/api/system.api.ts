import { apiFetch } from '@/lib/api-client'

import type { IResponse } from '../types/response.type'

export interface PageData<T> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

export interface SysUser {
  id: number
  username: string
  nickname: string
  mobile: string
  email: string
  qq: string
  avatar: string
  userType: string
  remark: string
  status: number
  lastLoginIp: string
  lastLoginTime: string
  loginCount: number
  createTime: string
}

export interface SysRole {
  id: number
  name: string
  description: string
  available: number
  createTime: string
}

export interface SysResource {
  id: number
  name: string
  type: string
  url: string
  permission: string
  route: string
  parentId: number
  sort: number
  external: number
  available: number
  icon: string
}

export interface SelectionItem {
  id: number
  name: string
  checked: boolean
  parentId?: number | null
  type?: string
  icon?: string
  sort?: number
}

export interface SystemInfo {
  framework: string
  javaVersion: string
  os: string
  processors: number
  freeMemory: number
  totalMemory: number
}

export interface PageQuery {
  page?: number
  pageSize?: number
  keyword?: string
  status?: number
  type?: string
}

export async function fetchUsers(query: PageQuery = {}) {
  return await apiFetch<IResponse<PageData<SysUser>>>('/system/users', {
    method: 'get',
    query,
  })
}

export async function createUser(body: Partial<SysUser> & { password: string }) {
  return await apiFetch<IResponse<SysUser>>('/system/users', {
    method: 'post',
    body,
  })
}

export async function updateUser(id: number, body: Partial<SysUser> & { password?: string }) {
  return await apiFetch<IResponse<SysUser>>(`/system/users/${id}`, {
    method: 'put',
    body,
  })
}

export async function deleteUser(id: number) {
  return await apiFetch<IResponse<boolean>>(`/system/users/${id}`, {
    method: 'delete',
  })
}

export async function assignUserRoles(id: number, roleIds: number[]) {
  return await apiFetch<IResponse<boolean>>(`/system/users/${id}/roles`, {
    method: 'put',
    body: { roleIds },
  })
}

export async function fetchUserRoleOptions(userId?: number) {
  return await apiFetch<IResponse<SelectionItem[]>>('/system/users/role-options', {
    method: 'get',
    query: { userId },
  })
}

export async function fetchRoles(query: PageQuery = {}) {
  return await apiFetch<IResponse<PageData<SysRole>>>('/system/roles', {
    method: 'get',
    query,
  })
}

export async function createRole(body: Partial<SysRole>) {
  return await apiFetch<IResponse<SysRole>>('/system/roles', {
    method: 'post',
    body,
  })
}

export async function updateRole(id: number, body: Partial<SysRole>) {
  return await apiFetch<IResponse<SysRole>>(`/system/roles/${id}`, {
    method: 'put',
    body,
  })
}

export async function deleteRole(id: number) {
  return await apiFetch<IResponse<boolean>>(`/system/roles/${id}`, {
    method: 'delete',
  })
}

export async function assignRoleResources(id: number, resourceIds: number[]) {
  return await apiFetch<IResponse<boolean>>(`/system/roles/${id}/resources`, {
    method: 'put',
    body: { resourceIds },
  })
}

export async function fetchRoleResourceOptions(roleId?: number) {
  return await apiFetch<IResponse<SelectionItem[]>>('/system/roles/resource-options', {
    method: 'get',
    query: { roleId },
  })
}

export async function fetchResources(query: PageQuery = {}) {
  return await apiFetch<IResponse<PageData<SysResource>>>('/system/resources', {
    method: 'get',
    query,
  })
}

export async function createResource(body: Partial<SysResource>) {
  return await apiFetch<IResponse<SysResource>>('/system/resources', {
    method: 'post',
    body,
  })
}

export async function updateResource(id: number, body: Partial<SysResource>) {
  return await apiFetch<IResponse<SysResource>>(`/system/resources/${id}`, {
    method: 'put',
    body,
  })
}

export async function deleteResource(id: number) {
  return await apiFetch<IResponse<boolean>>(`/system/resources/${id}`, {
    method: 'delete',
  })
}

export async function fetchSystemInfo() {
  return await apiFetch<IResponse<SystemInfo>>('/system/info', {
    method: 'get',
  })
}
