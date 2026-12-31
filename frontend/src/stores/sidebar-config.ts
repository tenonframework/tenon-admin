import { defineStore } from 'pinia'
import { shallowRef } from 'vue'

export type NavigationMode = 'collapsible' | 'vercel'
export type LayoutMode
  = | 'two-column'
    | 'horizontal'
    | 'side'
    | 'mixed-vertical'
    | 'mixed-two-column'

export const LAYOUT_MODES: readonly LayoutMode[] = [
  'two-column',
  'horizontal',
  'side',
  'mixed-vertical',
  'mixed-two-column',
]

export const DEFAULT_LAYOUT_MODE: LayoutMode = 'mixed-vertical'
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
    const navigationMode = shallowRef<NavigationMode>('collapsible')
    const layoutMode = shallowRef<LayoutMode>(DEFAULT_LAYOUT_MODE)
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
