import { storeToRefs } from 'pinia'
import { shallowRef } from 'vue'
import { useRouter } from 'vue-router'
import { toast } from 'vue-sonner'

import type { LoginPayload } from '@/services/api/auth.api'

import { fetchProfileApi, loginApi, logoutApi } from '@/services/api/auth.api'
import { useAuthStore } from '@/stores/auth'

export function useAuth() {
  const router = useRouter()

  const authStore = useAuthStore()
  const { isLogin, initialized } = storeToRefs(authStore)
  const loading = shallowRef(false)

  function toHome() {
    router.push({ path: '/system/users' })
  }

  function resolveRedirect() {
    const redirect = router.currentRoute.value.query.redirect
    if (typeof redirect !== 'string' || !redirect.startsWith('/') || redirect.startsWith('//')) {
      toHome()
    }
    else {
      router.push(redirect)
    }
  }

  async function login(payload: LoginPayload) {
    loading.value = true
    try {
      const res = await loginApi(payload)
      authStore.setProfile(res.data)
      initialized.value = true
      resolveRedirect()
    }
    catch (error: any) {
      toast.error(error?.data?.message || error?.message || '登录失败，请检查用户名和密码')
      throw error
    }
    finally {
      loading.value = false
    }
  }

  async function logout() {
    try {
      await logoutApi()
    }
    catch {
      // Ignore network errors on logout; always clear the local session.
    }
    authStore.clear()
    router.push({ path: '/auth/sign-in' })
  }

  async function restoreSession() {
    if (initialized.value)
      return
    try {
      const res = await fetchProfileApi()
      authStore.setProfile(res.data)
    }
    catch {
      authStore.clear()
    }
    finally {
      initialized.value = true
    }
  }

  return {
    loading,
    isLogin,
    initialized,
    logout,
    login,
    restoreSession,
  }
}
