import { storeToRefs } from 'pinia'
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRoute } from 'vue-router'

import type { NavSubItem } from '@/components/app-sidebar/types'

import { useAuthStore } from '@/stores/auth'
import { navGroupsFromMenus } from '@/utils/nav-from-menus'

/**
 * Shared RBAC navigation model for all menu layout modes.
 * The menu tree is preserved at every depth so nested nodes can be expanded independently.
 */
export function useAppNavigation() {
  const { menus } = storeToRefs(useAuthStore())
  const route = useRoute()
  const { t, te } = useI18n()

  const groups = computed<NavSubItem[]>(
    () => navGroupsFromMenus(menus.value, t('system.common.groupTitle'))[0]?.items ?? [],
  )

  function containsRoute(node: NavSubItem, path: string): boolean {
    if (node.url === path)
      return true
    return !!node.items?.some(child => containsRoute(child, path))
  }

  const activeGroupIndex = computed(() => {
    const index = groups.value.findIndex(group => containsRoute(group, route.path))
    return index >= 0 ? index : 0
  })

  const activeGroup = computed<NavSubItem | undefined>(() => groups.value[activeGroupIndex.value])

  function translateTitle(title: string) {
    return te(title) ? t(title) : title
  }

  function isRouteActive(url?: string) {
    return !!url && route.path === url
  }

  return {
    groups,
    activeGroupIndex,
    activeGroup,
    containsRoute,
    translateTitle,
    isRouteActive,
  }
}
