<script setup lang="ts">
import { computed, provide, reactive, watch } from 'vue'
import { RouterLink, useRoute } from 'vue-router'

import type { NavSubItem } from '@/components/app-sidebar/types'

import { useAppNavigation } from '@/composables/use-app-navigation'
import { cn } from '@/lib/utils'

import { SUB_MENU_CONTEXT } from './sub-menu-context'
import SubMenuNode from './sub-menu-node.vue'

const props = withDefaults(defineProps<{
  /** Mixed layout: top bar already shows level-1, so the left column shows level-2 and the right shows level-3. */
  mixed?: boolean
}>(), {
  mixed: false,
})

const route = useRoute()
const { groups, activeGroup, containsRoute, translateTitle, isRouteActive } = useAppNavigation()

function firstRouteOf(group: NavSubItem): string {
  if (group.url)
    return group.url
  const findFirst = (items?: NavSubItem[]): string | undefined => {
    for (const item of items || []) {
      if (item.url)
        return item.url
      const nested = findFirst(item.items)
      if (nested)
        return nested
    }
  }
  return findFirst(group.items) || '/'
}

const activeSecondaryIndex = computed(() => {
  const items = activeGroup.value?.items ?? []
  const index = items.findIndex(item => containsRoute(item, route.path))
  return index >= 0 ? index : 0
})

const activeSecondary = computed<NavSubItem | undefined>(
  () => activeGroup.value?.items?.[activeSecondaryIndex.value],
)

const secondaryItems = computed<NavSubItem[]>(() => activeGroup.value?.items ?? [])
const railItems = computed<NavSubItem[]>(() => props.mixed ? secondaryItems.value : groups.value)
const activeRailTitle = computed(() =>
  props.mixed ? activeSecondary.value?.title : activeGroup.value?.title,
)
const menuItems = computed<NavSubItem[]>(() =>
  props.mixed ? (activeSecondary.value?.items ?? []) : secondaryItems.value,
)
const columnTitle = computed(() =>
  props.mixed ? activeSecondary.value?.title : activeGroup.value?.title,
)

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
  [() => route.path, () => activeGroup.value?.title, () => activeSecondary.value?.title],
  ([path, groupTitle, secondaryTitle], previous) => {
    if (previous && (groupTitle !== previous[1] || secondaryTitle !== previous[2]))
      openKeys.clear()
    for (const key of ancestorKeys(menuItems.value, path))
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
  <aside class="flex shrink-0 h-full border-r" aria-label="Two column navigation">
    <!-- First column: icon + label rail -->
    <div class="flex flex-col w-32 gap-1 pt-3 pb-12 bg-muted text-sidebar-foreground border-r shrink-0 overflow-y-auto">
      <RouterLink
        v-for="item in railItems"
        :key="item.title"
        :to="firstRouteOf(item)"
        :title="translateTitle(item.title)"
        :aria-label="translateTitle(item.title)"
        :aria-current="activeRailTitle === item.title ? 'page' : undefined"
        :class="cn(
          'flex flex-col items-center justify-center gap-1.5 mx-1.5 rounded-md px-1 py-2.5 text-center text-[11px] leading-tight transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring',
          activeRailTitle === item.title
            ? 'font-medium text-primary [&>svg]:text-primary'
            : 'text-muted-foreground hover:bg-background/70 hover:text-sidebar-accent-foreground',
        )"
      >
        <component :is="item.icon" v-if="item.icon" class="size-5 shrink-0" />
        <span class="line-clamp-2 w-full break-words">{{ translateTitle(item.title) }}</span>
      </RouterLink>
    </div>

    <!-- Second column: level-3 submenu tree (mixed) or level-2 submenu tree (standalone) -->
    <div class="flex flex-col w-56 py-3 bg-background shrink-0 overflow-y-auto">
      <div class="px-3 pb-2 text-xs font-semibold uppercase tracking-wide text-muted-foreground truncate">
        {{ columnTitle ? translateTitle(columnTitle) : '' }}
      </div>
      <nav class="flex flex-col gap-1 px-2" aria-label="Submenu">
        <SubMenuNode
          v-for="item in menuItems"
          :key="item.title"
          :node="item"
        />
      </nav>
    </div>
  </aside>
</template>
