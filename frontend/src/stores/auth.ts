import { defineStore } from 'pinia'
import { shallowRef } from 'vue'

import type { AuthUserProfile, MenuNode } from '@/services/api/auth.api'

export const useAuthStore = defineStore('user', () => {
  const isLogin = shallowRef(false)
  const initialized = shallowRef(false)
  const profile = shallowRef<AuthUserProfile | null>(null)
  const permissions = shallowRef<string[]>([])
  const roles = shallowRef<string[]>([])
  const menus = shallowRef<MenuNode[]>([])

  function setProfile(data: AuthUserProfile) {
    profile.value = data
    permissions.value = data.permissions ?? []
    roles.value = data.roles ?? []
    menus.value = data.menus ?? []
    isLogin.value = true
  }

  function clear() {
    profile.value = null
    permissions.value = []
    roles.value = []
    menus.value = []
    isLogin.value = false
  }

  function hasPermission(required: string | string[] | null | undefined) {
    if (!required)
      return true
    const list = Array.isArray(required) ? required : [required]
    if (list.length === 0)
      return true
    return list.some(permission => !permission || permissions.value.some((granted) => {
      if (granted === '*' || granted === permission)
        return true
      if (granted.endsWith(':*'))
        return permission.startsWith(granted.slice(0, -1))
      return false
    }))
  }

  return {
    isLogin,
    initialized,
    profile,
    permissions,
    roles,
    menus,
    setProfile,
    clear,
    hasPermission,
  }
})
