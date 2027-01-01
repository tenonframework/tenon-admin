import { defineStore } from 'pinia'
import { ref } from 'vue'

import { getAppearanceConfig } from '@/config/appearance'

export interface PageTab {
  path: string
  title: string
  icon?: string
}

export const PAGE_TABS_STORAGE_KEY = 'page-tabs-v2'

/**
 * Open page tabs state. Only the enabled preference is persisted; the open tab
 * list is rebuilt from navigation during the current session.
 */
export const usePageTabsStore = defineStore(
  'page-tabs',
  () => {
    if (typeof localStorage !== 'undefined') {
      localStorage.removeItem('page-tabs')
    }
    const enabled = ref(getAppearanceConfig().pageTabsEnabled)
    const tabs = ref<PageTab[]>([])
    const activePath = ref('')
    const refreshKey = ref(0)

    function setEnabled(value: boolean) {
      enabled.value = value
      if (!value) {
        tabs.value = []
        activePath.value = ''
      }
    }

    function refresh() {
      refreshKey.value += 1
    }

    function openTab(tab: PageTab) {
      activePath.value = tab.path
      if (!tabs.value.some(item => item.path === tab.path)) {
        tabs.value.push(tab)
      }
    }

    function closeTab(path: string): string | undefined {
      const index = tabs.value.findIndex(item => item.path === path)
      if (index < 0)
        return undefined
      tabs.value.splice(index, 1)
      if (activePath.value === path) {
        const next = tabs.value[index] ?? tabs.value[index - 1]
        activePath.value = next?.path ?? ''
        return activePath.value
      }
      return undefined
    }

    function closeLeft(path: string) {
      const index = tabs.value.findIndex(item => item.path === path)
      if (index <= 0)
        return
      tabs.value = tabs.value.slice(index)
      if (!tabs.value.some(item => item.path === activePath.value)) {
        activePath.value = path
      }
    }

    function closeRight(path: string) {
      const index = tabs.value.findIndex(item => item.path === path)
      if (index < 0 || index >= tabs.value.length - 1)
        return
      tabs.value = tabs.value.slice(0, index + 1)
      if (!tabs.value.some(item => item.path === activePath.value)) {
        activePath.value = path
      }
    }

    function closeOthers(path: string) {
      tabs.value = tabs.value.filter(item => item.path === path)
      activePath.value = path
    }

    function closeAll() {
      tabs.value = []
      activePath.value = ''
    }

    return {
      enabled,
      tabs,
      activePath,
      refreshKey,
      setEnabled,
      refresh,
      openTab,
      closeTab,
      closeLeft,
      closeRight,
      closeOthers,
      closeAll,
    }
  },
  {
    persist: {
      key: PAGE_TABS_STORAGE_KEY,
      storage: typeof localStorage !== 'undefined' ? localStorage : undefined,
      omit: ['tabs', 'activePath', 'refreshKey'],
    },
  },
)
