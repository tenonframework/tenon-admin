import { defineStore } from 'pinia'
import { shallowRef } from 'vue'

import type { Radius, Theme } from '@/constants/themes'

export const useThemeStore = defineStore('system-config', () => {
  const radius = shallowRef(0.5)
  function setRadius(newRadius: Radius) {
    radius.value = newRadius
  }
  const theme = shallowRef<Theme>('zinc')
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
