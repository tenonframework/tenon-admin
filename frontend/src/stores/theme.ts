import { defineStore } from 'pinia'
import { shallowRef } from 'vue'

import type { Radius, Theme } from '@/constants/themes'

import { getAppearanceConfig } from '@/config/appearance'

export const useThemeStore = defineStore('system-config', () => {
  const appearanceConfig = getAppearanceConfig()
  const radius = shallowRef<Radius>(appearanceConfig.radius)
  function setRadius(newRadius: Radius) {
    radius.value = newRadius
  }
  const theme = shallowRef<Theme>(appearanceConfig.theme)
  function setTheme(newTheme: Theme) {
    theme.value = newTheme
  }

  return {
    radius,
    setRadius,

    theme,
    setTheme,
  }
}, {
  persist: {
    storage: typeof localStorage !== 'undefined' ? localStorage : undefined,
  },
})
