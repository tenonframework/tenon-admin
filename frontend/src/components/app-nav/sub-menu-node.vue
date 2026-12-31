<script setup lang="ts">
import { ChevronRightIcon, ExternalLinkIcon } from '@lucide/vue'
import { computed, inject } from 'vue'
import { RouterLink } from 'vue-router'

import type { NavSubItem } from '@/components/app-sidebar/types'

import { Collapsible, CollapsibleContent, CollapsibleTrigger } from '@/components/ui/collapsible'
import { cn } from '@/lib/utils'
import { isExternalUrl } from '@/utils/is-external-url'

import { SUB_MENU_CONTEXT } from './sub-menu-context'

const props = withDefaults(defineProps<{
  node: NavSubItem
  depth?: number
  parentKey?: string
}>(), {
  depth: 0,
  parentKey: '',
})

const ctx = inject(SUB_MENU_CONTEXT)!
const key = computed(() => `${props.parentKey}/${props.node.title}`)
const hasChildren = computed(() => !!props.node.items?.length)
const isActive = computed(() => ctx.isRouteActive(props.node.url))
const indentStyle = computed(() => ({ paddingLeft: `${10 + props.depth * 14}px` }))
</script>

<template>
  <Collapsible
    v-if="hasChildren"
    :open="ctx.isOpen(key)"
    @update:open="(open: boolean) => ctx.setOpen(key, open)"
  >
    <CollapsibleTrigger as-child>
      <button
        type="button"
        :style="indentStyle"
        :class="cn(
          'flex w-full items-center gap-2 rounded-md pr-2.5 py-2 text-sm text-left transition-colors cursor-pointer hover:bg-sidebar-accent hover:text-sidebar-accent-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring',
          isActive ? 'font-medium text-primary' : 'text-muted-foreground',
        )"
      >
        <component :is="node.icon" v-if="node.icon" class="size-4 shrink-0" />
        <span class="truncate">{{ ctx.translateTitle(node.title) }}</span>
        <ChevronRightIcon
          class="ml-auto size-3.5 shrink-0 transition-transform duration-200"
          :class="ctx.isOpen(key) ? 'rotate-90' : ''"
        />
      </button>
    </CollapsibleTrigger>
    <CollapsibleContent class="flex flex-col gap-1">
      <SubMenuNode
        v-for="child in node.items"
        :key="child.title"
        :node="child"
        :depth="depth + 1"
        :parent-key="key"
      />
    </CollapsibleContent>
  </Collapsible>

  <a
    v-else-if="isExternalUrl(node.url)"
    :href="node.url"
    :style="indentStyle"
    target="_blank"
    rel="noopener noreferrer"
    class="flex items-center gap-2 rounded-md pr-2.5 py-2 text-sm text-muted-foreground hover:bg-sidebar-accent hover:text-sidebar-accent-foreground transition-colors"
  >
    <component :is="node.icon" v-if="node.icon" class="size-4 shrink-0" />
    <span class="truncate">{{ ctx.translateTitle(node.title) }}</span>
    <ExternalLinkIcon class="ml-auto size-3.5 shrink-0" />
  </a>

  <RouterLink
    v-else
    :to="node.url || '/'"
    :style="indentStyle"
    :class="cn(
      'flex items-center gap-2 rounded-md pr-2.5 py-2 text-sm transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring hover:bg-sidebar-accent',
      isActive ? 'font-medium text-primary' : 'text-muted-foreground hover:text-sidebar-accent-foreground',
    )"
  >
    <component :is="node.icon" v-if="node.icon" class="size-4 shrink-0" />
    <span class="truncate">{{ ctx.translateTitle(node.title) }}</span>
  </RouterLink>
</template>
