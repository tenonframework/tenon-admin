import { storeToRefs } from 'pinia'
import { watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRoute, useRouter } from 'vue-router'

import type { MenuNode } from '@/services/api/auth.api'
import type { PageTab } from '@/stores/page-tabs'

import { useAuthStore } from '@/stores/auth'
import { usePageTabsStore } from '@/stores/page-tabs'

function findMenu(nodes: MenuNode[], path: string): MenuNode | undefined {
  for (const node of nodes) {
    if (node.route === path)
      return node
    const found = node.children?.length ? findMenu(node.children, path) : undefined
    if (found)
      return found
  }
  return undefined
}

/** Keeps open page tabs in sync with the current route while tabs are enabled. */
export function usePageTabs() {
  const route = useRoute()
  const router = useRouter()
  const { t, te } = useI18n()
  const { menus } = storeToRefs(useAuthStore())
  const tabsStore = usePageTabsStore()
  const { enabled, tabs, activePath, refreshKey } = storeToRefs(tabsStore)

  function resolveTab(path: string): PageTab {
    const menu = findMenu(menus.value, path)
    const title = menu?.name
      ? (te(menu.name) ? t(menu.name) : menu.name)
      : (typeof route.meta.title === 'string' ? route.meta.title : path)
    return { path, title, icon: menu?.icon }
  }

  watch(
    () => route.path,
    (path) => {
      if (enabled.value && path) {
        tabsStore.openTab(resolveTab(path))
      }
    },
    { immediate: true },
  )

  function closeTab(path: string) {
    const next = tabsStore.closeTab(path)
    if (next) {
      if (next !== route.path)
        router.push(next)
    }
    else if (route.path === path) {
      router.push('/')
    }
  }

  async function refreshTab(path: string) {
    if (route.path !== path) {
      await router.push(path)
    }
    tabsStore.refresh()
  }

  function closeLeft(path: string) {
    tabsStore.closeLeft(path)
    const next = tabsStore.activePath
    if (next && route.path !== next) {
      router.push(next)
    }
  }

  function closeRight(path: string) {
    tabsStore.closeRight(path)
    const next = tabsStore.activePath
    if (next && route.path !== next) {
      router.push(next)
    }
  }

  function closeOthers(path: string) {
    tabsStore.closeOthers(path)
    if (route.path !== path) {
      router.push(path)
    }
  }

  function closeAll() {
    tabsStore.closeAll()
  }

  return {
    enabled,
    tabs,
    activePath,
    refreshKey,
    refreshTab,
    closeTab,
    closeLeft,
    closeRight,
    closeOthers,
    closeAll,
  }
}
