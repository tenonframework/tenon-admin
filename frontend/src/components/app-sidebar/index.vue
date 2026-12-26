<script setup lang="ts">
import { storeToRefs } from 'pinia'
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'

import { Sidebar, SidebarContent, SidebarFooter, SidebarHeader, SidebarRail } from '@/components/ui/sidebar'
import { useAuthStore } from '@/stores/auth'
import { useSidebarConfigStore } from '@/stores/sidebar-config'
import { navGroupsFromMenus } from '@/utils/nav-from-menus'

import type { NavGroup, User } from './types'

import { sidebarData } from './data/sidebar-data'
import NavFooter from './nav-footer.vue'
import NavTeam from './nav-team.vue'
import TeamSwitcher from './team-switcher.vue'

const { t } = useI18n()
const { asideVariant, userMenuPosition } = storeToRefs(useSidebarConfigStore())
const { menus, profile } = storeToRefs(useAuthStore())

const navMain = computed<NavGroup[]>(() => navGroupsFromMenus(menus.value, t('system.common.groupTitle')))

const user = computed<User>(() => ({
  name: profile.value?.nickname || profile.value?.username || 'shadcn',
  email: profile.value?.email || 'm@example.com',
  avatar: profile.value?.avatar || '/avatars/shadcn.jpg',
}))
</script>

<template>
  <Sidebar :variant="asideVariant" collapsible="icon" class="z-50">
    <SidebarHeader class="border-b h-14 py-1 group-data-[collapsible=icon]:justify-center">
      <TeamSwitcher :teams="sidebarData.teams" />
    </SidebarHeader>

    <SidebarContent>
      <NavTeam :nav-main="navMain" />
    </SidebarContent>

    <SidebarFooter
      v-if="userMenuPosition === 'sidebar'"
      class="border-t h-14 py-1 group-data-[collapsible=icon]:justify-center"
    >
      <NavFooter :user="user" />
    </SidebarFooter>

    <SidebarRail />
  </Sidebar>
</template>
