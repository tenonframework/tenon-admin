import { defineStore } from 'pinia'
import { shallowRef } from 'vue'

import type { LayoutMode, NavigationMode } from '@/constants/appearance'

import { getAppearanceConfig } from '@/config/appearance'
import { DEFAULT_LAYOUT_MODE, LAYOUT_MODES } from '@/constants/appearance'

export type { LayoutMode, NavigationMode }
export { DEFAULT_LAYOUT_MODE, LAYOUT_MODES }

export const SIDEBAR_CONFIG_STORAGE_KEY = 'sidebar-config-v2'

export function resolveLayoutMode(mode: unknown): LayoutMode {
  return LAYOUT_MODES.includes(mode as LayoutMode)
    ? mode as LayoutMode
    : DEFAULT_LAYOUT_MODE
}

/**
 * Sidebar configuration store
 * Manages user preferences for sidebar navigation mode
 */
export const useSidebarConfigStore = defineStore(
  'sidebar-config',
  () => {
    if (typeof localStorage !== 'undefined') {
      localStorage.removeItem('sidebar-config')
    }
    const appearanceConfig = getAppearanceConfig()
    const navigationMode = shallowRef<NavigationMode>(appearanceConfig.navigationMode)
    const layoutMode = shallowRef<LayoutMode>(resolveLayoutMode(appearanceConfig.layoutMode))
    const themePopoverOpen = shallowRef(false)

    function setNavigationMode(mode: NavigationMode) {
      navigationMode.value = mode
    }

    function setLayoutMode(mode: LayoutMode) {
      layoutMode.value = resolveLayoutMode(mode)
    }

    return {
      navigationMode,
      setNavigationMode,
      layoutMode,
      setLayoutMode,
      themePopoverOpen,
    }
  },
  {
    persist: {
      key: SIDEBAR_CONFIG_STORAGE_KEY,
      storage: typeof localStorage !== 'undefined' ? localStorage : undefined,
      omit: ['themePopoverOpen'],
      afterHydrate(ctx) {
        ctx.store.layoutMode = resolveLayoutMode(ctx.store.layoutMode)
      },
    },
  },
)
