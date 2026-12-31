<script setup lang="ts">
import { provide, reactive, watch } from 'vue'
import { useRoute } from 'vue-router'

import type { NavSubItem } from '@/components/app-sidebar/types'

import { useAppNavigation } from '@/composables/use-app-navigation'

import { SUB_MENU_CONTEXT } from './sub-menu-context'
import SubMenuNode from './sub-menu-node.vue'

const route = useRoute()
const { activeGroup, containsRoute, translateTitle, isRouteActive } = useAppNavigation()

// Multiple branches can stay open at the same time.
const openKeys = reactive(new Set<string>())

function ancestorKeys(nodes: NavSubItem[], path: string, parentKey = ''): string[] {
  const keys: string[] = []
  for (const node of nodes) {
    if (!containsRoute(node, path))
      continue
    const key = `${parentKey}/${node.title}`
    if (node.items?.length) {
      keys.push(key)
      keys.push(...ancestorKeys(node.items, path, key))
    }
  }
  return keys
}

watch(
  [() => route.path, () => activeGroup.value?.title],
  ([path, title], previous) => {
    if (previous && title !== previous[1])
      openKeys.clear()
    for (const key of ancestorKeys(activeGroup.value?.items ?? [], path))
      openKeys.add(key)
  },
  { immediate: true },
)

provide(SUB_MENU_CONTEXT, {
  translateTitle,
  isRouteActive,
  isOpen: key => openKeys.has(key),
  setOpen: (key, open) => {
    if (open)
      openKeys.add(key)
    else
      openKeys.delete(key)
  },
})
</script>

<template>
  <aside class="flex flex-col w-60 shrink-0 h-full border-r bg-sidebar text-sidebar-foreground" aria-label="Vertical submenu">
    <div class="flex items-center h-12 px-4 text-sm font-semibold border-b shrink-0 truncate">
      {{ activeGroup ? translateTitle(activeGroup.title) : '' }}
    </div>
    <nav class="flex flex-col gap-1 pt-2 px-2 pb-12 overflow-y-auto" aria-label="Submenu">
      <SubMenuNode
        v-for="item in activeGroup?.items"
        :key="item.title"
        :node="item"
      />
    </nav>
  </aside>
</template>
