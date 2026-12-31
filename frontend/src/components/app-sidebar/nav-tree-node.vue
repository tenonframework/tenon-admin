<script setup lang="ts">
import { ChevronRightIcon, ExternalLinkIcon } from '@lucide/vue'
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { RouterLink, useRoute } from 'vue-router'

import { Collapsible, CollapsibleContent, CollapsibleTrigger } from '@/components/ui/collapsible'
import { SidebarMenuSub, SidebarMenuSubButton, SidebarMenuSubItem } from '@/components/ui/sidebar'
import { isExternalUrl } from '@/utils/is-external-url'

import type { NavSubItem } from './types'

const props = defineProps<{
  node: NavSubItem
  isActive: (node: NavSubItem) => boolean
}>()

const { t, te } = useI18n()
const route = useRoute()

function translateTitle(title: string) {
  return te(title) ? t(title) : title
}

const hasChildren = computed(() => !!props.node.items?.length)

function containsRoute(node: NavSubItem, path: string): boolean {
  if (node.url === path)
    return true
  return !!node.items?.some(child => containsRoute(child, path))
}

const defaultOpen = computed(() => hasChildren.value && containsRoute(props.node, route.path))
</script>

<template>
  <SidebarMenuSubItem v-if="hasChildren">
    <Collapsible as-child :default-open="defaultOpen" class="group/sub">
      <CollapsibleTrigger as-child>
        <SidebarMenuSubButton as-child :is-active="isActive(node)">
          <button type="button" class="flex w-full items-center gap-2 cursor-pointer">
            <component :is="node.icon" v-if="node.icon" class="size-4" />
            <span>{{ translateTitle(node.title) }}</span>
            <ChevronRightIcon class="ml-auto size-3.5 shrink-0 transition-transform duration-200 group-data-[state=open]/sub:rotate-90" />
          </button>
        </SidebarMenuSubButton>
      </CollapsibleTrigger>
      <CollapsibleContent>
        <SidebarMenuSub>
          <NavTreeNode
            v-for="child in node.items"
            :key="child.title"
            :node="child"
            :is-active="isActive"
          />
        </SidebarMenuSub>
      </CollapsibleContent>
    </Collapsible>
  </SidebarMenuSubItem>

  <SidebarMenuSubItem v-else>
    <SidebarMenuSubButton as-child :is-active="isActive(node)">
      <a
        v-if="isExternalUrl(node.url)"
        :href="node.url"
        target="_blank"
        rel="noopener noreferrer"
        class="flex items-center gap-2"
      >
        <component :is="node.icon" v-if="node.icon" class="size-4" />
        <span>{{ translateTitle(node.title) }}</span>
        <ExternalLinkIcon class="size-4 ml-auto" />
      </a>
      <RouterLink v-else :to="node.url || '/'">
        <component :is="node.icon" v-if="node.icon" class="size-4" />
        <span>{{ translateTitle(node.title) }}</span>
      </RouterLink>
    </SidebarMenuSubButton>
  </SidebarMenuSubItem>
</template>
