import type { Router } from 'vue-router'

import { storeToRefs } from 'pinia'

import { useAuth } from '@/composables/use-auth'
import pinia from '@/plugins/pinia/setup'
import { useAuthStore } from '@/stores/auth'

export function setupAuthGuard(router: Router) {
  router.beforeEach(async (to, from) => {
    const authStore = useAuthStore(pinia)
    const { isLogin, initialized } = storeToRefs(authStore)

    if (!initialized.value) {
      const { restoreSession } = useAuth()
      await restoreSession()
    }

    const authPaths = ['/auth/sign-in']
    const isAuthPage = authPaths.includes(to.path)
    const isFromAuthPage = authPaths.includes(from.path)

    // If logged in, redirect from auth pages to the previous non-auth page (if valid), otherwise redirect to home
    if (isLogin.value && isAuthPage) {
      if (from.path && from.path !== to.path && !isFromAuthPage) {
        return from
      }
      return { path: '/' }
    }

    // If page requires auth but user is not logged in, redirect to sign-in page
    if (to.meta.auth && !isLogin.value && !isAuthPage) {
      return {
        name: '/auth/sign-in',
        query: { redirect: to.fullPath },
      }
    }
  })
}
