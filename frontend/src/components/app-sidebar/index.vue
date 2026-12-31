<script setup lang="ts">
import { GalleryVerticalEndIcon } from '@lucide/vue'
import { storeToRefs } from 'pinia'
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { RouterLink } from 'vue-router'

import { Sidebar, SidebarContent, SidebarHeader, SidebarRail } from '@/components/ui/sidebar'
import { useAuthStore } from '@/stores/auth'
import { navGroupsFromMenus } from '@/utils/nav-from-menus'

import type { NavGroup } from './types'

import NavTeam from './nav-team.vue'

const { t } = useI18n()
const { menus } = storeToRefs(useAuthStore())

const navMain = computed<NavGroup[]>(() => navGroupsFromMenus(menus.value, t('system.common.groupTitle')))
</script>

<template>
  <Sidebar collapsible="icon" class="z-50">
    <SidebarHeader class="border-b h-14 p-2 justify-center">
      <RouterLink
        to="/"
        class="flex h-8 items-center gap-2 rounded-md p-2 text-sm font-semibold tracking-tight text-foreground whitespace-nowrap focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring group-data-[collapsible=icon]:size-8! group-data-[collapsible=icon]:justify-center group-data-[collapsible=icon]:p-2!"
        :aria-label="$t('theme.menuLayouts.brand')"
      >
        <GalleryVerticalEndIcon class="size-4 shrink-0" />
        <span class="group-data-[collapsible=icon]:hidden">
          {{ $t('theme.menuLayouts.brand') }}
        </span>
      </RouterLink>
    </SidebarHeader>

    <SidebarContent class="pb-12">
      <NavTeam :nav-main="navMain" />
    </SidebarContent>

    <SidebarRail />
  </Sidebar>
</template>
