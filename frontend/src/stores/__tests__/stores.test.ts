// @vitest-environment happy-dom

import { createPinia, setActivePinia } from 'pinia'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import { beforeEach, describe, expect, it } from 'vitest'
import { createApp } from 'vue'

import { useAuthStore } from '../auth'
import { resolveLayoutMode, SIDEBAR_CONFIG_STORAGE_KEY, useSidebarConfigStore } from '../sidebar-config'
import { useThemeStore } from '../theme'

describe('stores', () => {
  beforeEach(() => {
    localStorage.clear()
    setActivePinia(createPinia())
  })

  it('updates auth state', () => {
    const authStore = useAuthStore()

    expect(authStore.isLogin).toBe(false)

    authStore.isLogin = true

    expect(authStore.isLogin).toBe(true)
  })

  it('checks role permissions including wildcards and lists', () => {
    const authStore = useAuthStore()
    authStore.setProfile({
      id: 2,
      username: 'admin',
      nickname: 'Admin',
      email: 'admin@a.com',
      avatar: '',
      userType: 'ADMIN',
      roles: ['role:admin'],
      permissions: ['users', 'user:edit', 'user:*', 'role:add'],
      menus: [],
    })

    expect(authStore.hasPermission('user:edit')).toBe(true)
    expect(authStore.hasPermission('user:add')).toBe(true)
    expect(authStore.hasPermission('user:delete')).toBe(true)
    expect(authStore.hasPermission('role:edit')).toBe(false)
    expect(authStore.hasPermission(['role:edit', 'role:add'])).toBe(true)
    expect(authStore.hasPermission('')).toBe(true)
    expect(authStore.hasPermission([])).toBe(true)

    authStore.clear()
    expect(authStore.hasPermission('user:edit')).toBe(false)
  })

  it('updates theme preferences', () => {
    const themeStore = useThemeStore()

    themeStore.setTheme('blue')
    themeStore.setRadius(0.75)

    expect(themeStore.theme).toBe('blue')
    expect(themeStore.radius).toBe(0.75)
  })

  it('updates sidebar navigation mode', () => {
    const sidebarConfigStore = useSidebarConfigStore()

    expect(sidebarConfigStore.navigationMode).toBe('collapsible')

    sidebarConfigStore.setNavigationMode('vercel')

    expect(sidebarConfigStore.navigationMode).toBe('vercel')
  })

  it.each(['two-column', 'horizontal', 'side', 'mixed-vertical', 'mixed-two-column'] as const)('updates layout mode to %s', (mode) => {
    const sidebarConfigStore = useSidebarConfigStore()

    expect(sidebarConfigStore.layoutMode).toBe('mixed-vertical')
    sidebarConfigStore.setLayoutMode(mode)
    expect(sidebarConfigStore.layoutMode).toBe(mode)
  })

  it.each([null, undefined, '', 'invalid', 123])('resolves invalid layout mode %o to mixed-vertical', (invalid) => {
    expect(resolveLayoutMode(invalid)).toBe('mixed-vertical')
  })

  it.each([
    ['{"layoutMode":null}', 'mixed-vertical'],
    ['{"layoutMode":"invalid"}', 'mixed-vertical'],
    ['{"layoutMode":"two-column"}', 'two-column'],
  ])('hydrates persisted sidebar config %s as %s', (persisted, expected) => {
    localStorage.setItem(SIDEBAR_CONFIG_STORAGE_KEY, persisted)

    const pinia = createPinia()
    pinia.use(piniaPluginPersistedstate)
    createApp({}).use(pinia)
    setActivePinia(pinia)

    const sidebarConfigStore = useSidebarConfigStore()

    expect(sidebarConfigStore.layoutMode).toBe(expected)
  })

  it('resets legacy persisted layout to mixed-vertical', () => {
    localStorage.setItem('sidebar-config', '{"layoutMode":"side"}')

    const pinia = createPinia()
    pinia.use(piniaPluginPersistedstate)
    createApp({}).use(pinia)
    setActivePinia(pinia)

    const sidebarConfigStore = useSidebarConfigStore()

    expect(sidebarConfigStore.layoutMode).toBe('mixed-vertical')
    expect(localStorage.getItem('sidebar-config')).toBeNull()
  })
})
