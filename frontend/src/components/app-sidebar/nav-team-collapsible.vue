<script setup lang="ts">
import { ChevronRightIcon } from '@lucide/vue'
import { useI18n } from 'vue-i18n'
import { useRoute } from 'vue-router'

import { Collapsible, CollapsibleContent, CollapsibleTrigger } from '@/components/ui/collapsible'
import { DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuLabel, DropdownMenuSeparator, DropdownMenuTrigger } from '@/components/ui/dropdown-menu'
import { SidebarGroup, SidebarGroupLabel, SidebarMenu, SidebarMenuButton, SidebarMenuItem, SidebarMenuSub, useSidebar } from '@/components/ui/sidebar'
import { isExternalUrl } from '@/utils/is-external-url'

import type { NavGroup, NavSubItem } from './types'

import MenuButton from './menu-button.vue'
import NavTreeNode from './nav-tree-node.vue'

const { navMain } = defineProps<{
  navMain: NavGroup[]
}>()

const { t, te } = useI18n()
const route = useRoute()
const initialPath = route.path

const { state, isMobile } = useSidebar()

function translateTitle(title: string) {
  return te(title) ? t(title) : title
}

function containsRoute(menu: NavSubItem, path: string): boolean {
  if (menu.url === path)
    return true
  return !!menu.items?.some(item => containsRoute(item, path))
}

function isCollapsed(menu: NavSubItem): boolean {
  return containsRoute(menu, initialPath)
}

function isActive(menu: NavSubItem): boolean {
  return containsRoute(menu, route.path)
}

function routableLeaves(items: NavSubItem[]): NavSubItem[] {
  return items.flatMap(item =>
    item.items?.length
      ? routableLeaves(item.items)
      : item.url ? [item] : [],
  )
}
</script>

<template>
  <SidebarGroup v-for="group in navMain" :key="group.title">
    <SidebarGroupLabel>{{ translateTitle(group.title) }}</SidebarGroupLabel>
    <SidebarMenu>
      <template v-for="menu in group.items" :key="menu.title">
        <SidebarMenuItem v-if="!menu.items">
          <MenuButton
            :is-active="isActive(menu)"
            :tooltip="menu.title"
            :is-external-url="isExternalUrl(menu.url)"
            :menu="menu"
          />
        </SidebarMenuItem>

        <SidebarMenuItem v-else>
          <!-- sidebar expanded -->
          <Collapsible
            v-if="state !== 'collapsed' || isMobile"
            as-child :default-open="isCollapsed(menu)"
            class="group/collapsible"
          >
            <SidebarMenuItem>
              <CollapsibleTrigger as-child>
                <SidebarMenuButton :tooltip="translateTitle(menu.title)" :is-active="isActive(menu)">
                  <component :is="menu.icon" v-if="menu.icon" />
                  <span>{{ translateTitle(menu.title) }}</span>
                  <ChevronRightIcon
                    class="ml-auto transition-transform duration-200 group-data-[state=open]/collapsible:rotate-90"
                  />
                </SidebarMenuButton>
              </CollapsibleTrigger>
            </SidebarMenuItem>
            <CollapsibleContent>
              <SidebarMenuSub>
                <NavTreeNode
                  v-for="subItem in menu.items"
                  :key="subItem.title"
                  :node="subItem"
                  :is-active="isActive"
                />
              </SidebarMenuSub>
            </CollapsibleContent>
          </Collapsible>

          <!-- sidebar collapsed -->
          <DropdownMenu v-else>
            <DropdownMenuTrigger as-child>
              <SidebarMenuButton :tooltip="translateTitle(menu.title)" :is-active="isActive(menu)">
                <component :is="menu.icon" v-if="menu.icon" />
                <span>{{ translateTitle(menu.title) }}</span>
              </SidebarMenuButton>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="start" side="right">
              <DropdownMenuLabel>{{ translateTitle(menu.title) }}</DropdownMenuLabel>
              <DropdownMenuSeparator />
              <DropdownMenuItem v-for="subItem in routableLeaves(menu.items)" :key="subItem.title" as-child>
                <MenuButton
                  :is-active="isActive(subItem)"
                  :tooltip="subItem.title"
                  :is-external-url="isExternalUrl(subItem.url)"
                  :menu="subItem"
                />
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
        </SidebarMenuItem>
      </template>
    </SidebarMenu>
  </SidebarGroup>
</template>
