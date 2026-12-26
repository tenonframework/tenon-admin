import { storeToRefs } from 'pinia'

import { useAuthStore } from '@/stores/auth'

/**
 * Reactive permission checks backed by the permissions returned from /api/auth/me.
 * Accepts a single permission key or a list (any match grants access).
 */
export function usePermission() {
  const authStore = useAuthStore()
  const { permissions, roles } = storeToRefs(authStore)

  return {
    permissions,
    roles,
    hasPermission: authStore.hasPermission,
  }
}
