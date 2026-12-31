<script setup lang="ts">
import { ChevronDownIcon, GalleryVerticalEndIcon } from '@lucide/vue'
import { RouterLink } from 'vue-router'

import type { NavSubItem } from '@/components/app-sidebar/types'

import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu'
import { useAppNavigation } from '@/composables/use-app-navigation'
import { cn } from '@/lib/utils'

import HeaderTools from './header-tools.vue'
import HorizontalMenuItems from './horizontal-menu-items.vue'

const props = withDefaults(defineProps<{
  /** In mixed layouts, top-level items switch the vertical submenu instead of opening a dropdown. */
  interactiveGroups?: boolean
}>(), {
  interactiveGroups: false,
})

const { groups, activeGroupIndex, translateTitle, isRouteActive } = useAppNavigation()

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
</script>

<template>
  <header class="flex items-center gap-4 h-14 px-4 shrink-0 bg-background text-foreground border-b sticky top-0 z-40">
    <RouterLink
      to="/"
      class="flex items-center gap-2 shrink-0 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring rounded-md"
      :aria-label="$t('theme.menuLayouts.brand')"
    >
      <span class="flex items-center justify-center rounded-lg bg-muted text-foreground size-8">
        <GalleryVerticalEndIcon class="size-4" />
      </span>
      <span class="text-sm font-semibold tracking-tight whitespace-nowrap">
        {{ $t('theme.menuLayouts.brand') }}
      </span>
    </RouterLink>

    <nav class="flex items-center gap-1 overflow-x-auto" aria-label="Main navigation">
      <template v-for="(group, index) in groups" :key="group.title">
        <!-- Horizontal layout: dropdown reveals child pages -->
        <DropdownMenu v-if="!props.interactiveGroups">
          <DropdownMenuTrigger as-child>
            <button
              type="button"
              :class="cn(
                'flex items-center gap-1.5 px-3 py-1.5 rounded-md text-sm whitespace-nowrap cursor-pointer transition-colors hover:bg-muted focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring',
                isRouteActive(firstRouteOf(group)) || activeGroupIndex === index ? 'font-medium text-primary' : 'text-muted-foreground hover:text-foreground',
              )"
            >
              <component :is="group.icon" v-if="group.icon" class="size-4" />
              <span>{{ translateTitle(group.title) }}</span>
              <ChevronDownIcon class="size-3.5 opacity-75" />
            </button>
          </DropdownMenuTrigger>
          <DropdownMenuContent align="start" class="min-w-48">
            <HorizontalMenuItems :items="group.items || []" />
          </DropdownMenuContent>
        </DropdownMenu>

        <!-- Mixed layouts: click a top-level entry to switch its vertical submenu -->
        <RouterLink
          v-else
          :to="firstRouteOf(group)"
          :class="cn(
            'flex items-center gap-1.5 px-3 py-1.5 rounded-md text-sm whitespace-nowrap transition-colors hover:bg-muted focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring',
            activeGroupIndex === index ? 'font-medium text-primary' : 'text-muted-foreground hover:text-foreground',
          )"
        >
          <component :is="group.icon" v-if="group.icon" class="size-4" />
          <span>{{ translateTitle(group.title) }}</span>
        </RouterLink>
      </template>
    </nav>

    <HeaderTools />
  </header>
</template>
