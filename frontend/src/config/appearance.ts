import type { AppearanceConfig } from '@/validators/appearance.validator'

import { APPEARANCE_CONFIG_FILE, DEFAULT_LAYOUT_MODE } from '@/constants/appearance'
import { AppearanceConfigSchema } from '@/validators/appearance.validator'

export const DEFAULT_APPEARANCE_CONFIG: AppearanceConfig = {
  theme: 'zinc',
  radius: 0.5,
  colorMode: 'auto',
  layoutMode: DEFAULT_LAYOUT_MODE,
  navigationMode: 'collapsible',
  pageTabsEnabled: true,
}

let currentConfig: AppearanceConfig = DEFAULT_APPEARANCE_CONFIG

export function getAppearanceConfig(): AppearanceConfig {
  return currentConfig
}

export function resolveAppearanceConfig(value: unknown): AppearanceConfig {
  const result = AppearanceConfigSchema.partial().safeParse(value)
  return result.success
    ? { ...DEFAULT_APPEARANCE_CONFIG, ...result.data }
    : DEFAULT_APPEARANCE_CONFIG
}

/**
 * Loads runtime appearance defaults from `public/appearance.json` before the
 * app mounts. Browser-local preferences persisted in localStorage still take
 * precedence over these defaults.
 */
export async function loadAppearanceConfig(): Promise<AppearanceConfig> {
  const url = `${import.meta.env.BASE_URL}${APPEARANCE_CONFIG_FILE}`
  try {
    const response = await fetch(url)
    if (!response.ok)
      return currentConfig

    const raw: unknown = await response.json()
    const result = AppearanceConfigSchema.partial().safeParse(raw)
    if (!result.success) {
      console.warn('[appearance] Invalid appearance.json, using built-in defaults:', result.error.issues)
      return currentConfig
    }

    currentConfig = { ...DEFAULT_APPEARANCE_CONFIG, ...result.data }
  }
  catch {
    // Missing or unreachable appearance.json falls back to built-in defaults.
  }
  return currentConfig
}
