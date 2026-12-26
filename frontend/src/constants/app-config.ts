import { env } from '@/utils/env'

/**
 * Keep the local API origin on the same site as the browser origin.
 * Shiro's session cookie uses SameSite=Lax, so mixing `localhost` and `127.0.0.1`
 * between frontend and backend prevents the cookie from being sent on API calls.
 */
function resolveApiBaseUrl(): string {
  const rawUrl = env.VITE_SERVER_API_URL
  const prefix = env.VITE_SERVER_API_PREFIX ?? '/api'

  if (typeof window !== 'undefined' && /^https?:\/\/(?:localhost|127\.0\.0\.1)(?::\d+)?$/.test(rawUrl)) {
    const parsed = new URL(rawUrl)
    parsed.hostname = window.location.hostname
    return `${parsed.origin}${prefix}`
  }

  return `${rawUrl}${prefix}`
}

export const API_BASE_URL = resolveApiBaseUrl()
export const API_TIMEOUT = env.VITE_SERVER_API_TIMEOUT
