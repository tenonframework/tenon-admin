<script setup lang="ts">
import { ChevronsLeftIcon, ChevronsRightIcon, GalleryVerticalEndIcon } from '@lucide/vue'
import { storeToRefs } from 'pinia'
import { computed, ref, watch } from 'vue'
import { RouterLink, RouterView } from 'vue-router'

import HeaderTools from '@/components/app-nav/header-tools.vue'
import HorizontalNav from '@/components/app-nav/horizontal-nav.vue'
import PageTabs from '@/components/app-nav/page-tabs.vue'
import SidebarToggle from '@/components/app-nav/sidebar-toggle.vue'
import SubMenuNav from '@/components/app-nav/sub-menu-nav.vue'
import TwoColumnNav from '@/components/app-nav/two-column-nav.vue'
import AppSidebar from '@/components/app-sidebar/index.vue'
import { SidebarInset, SidebarProvider } from '@/components/ui/sidebar'
import { usePageTabsStore } from '@/stores/page-tabs'
import { useSidebarConfigStore } from '@/stores/sidebar-config'

const { layoutMode } = storeToRefs(useSidebarConfigStore())
const { enabled: pageTabsEnabled, refreshKey: pageTabsRefreshKey } = storeToRefs(usePageTabsStore())

const isSidebarLayout = computed(() => layoutMode.value === 'side')
const hasTopNav = computed(() => layoutMode.value === 'horizontal' || layoutMode.value === 'mixed-vertical' || layoutMode.value === 'mixed-two-column')
const isMixedLayout = computed(() => layoutMode.value === 'mixed-vertical' || layoutMode.value === 'mixed-two-column')
const leftNavOpen = ref(true)

watch(layoutMode, () => {
  leftNavOpen.value = true
})
</script>

<template>
  <!-- Side Navigation: classic collapsible sidebar -->
  <SidebarProvider v-if="isSidebarLayout" :default-open="true">
    <AppSidebar />
    <SidebarToggle />
    <SidebarInset class="min-w-0 max-w-full">
      <header
        class="flex items-center gap-3 sm:gap-4 h-14 p-4 shrink-0 transition-[width,height] ease-linear border-b sticky top-0 z-40 bg-background"
      >
        <div class="flex-1" />
        <HeaderTools />
      </header>

      <PageTabs v-if="pageTabsEnabled" />

      <main class="p-4 grow relative">
        <RouterView :key="pageTabsRefreshKey" />
      </main>
    </SidebarInset>
  </SidebarProvider>

  <!-- Horizontal, Two-Column & Mixed layouts -->
  <div v-else class="flex h-svh flex-col bg-background">
    <HorizontalNav v-if="hasTopNav" :interactive-groups="isMixedLayout" />
    <header
      v-else-if="layoutMode === 'two-column'"
      class="flex items-center gap-3 h-14 px-4 shrink-0 border-b bg-background sticky top-0 z-40"
    >
      <RouterLink
        to="/"
        class="flex items-center gap-2 shrink-0 rounded-md focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
        :aria-label="$t('theme.menuLayouts.brand')"
      >
        <span class="flex items-center justify-center rounded-lg bg-muted text-foreground size-8">
          <GalleryVerticalEndIcon class="size-4" />
        </span>
        <span class="text-sm font-semibold tracking-tight whitespace-nowrap">
          {{ $t('theme.menuLayouts.brand') }}
        </span>
      </RouterLink>
      <HeaderTools />
    </header>

    <div class="flex min-h-0 flex-1">
      <TwoColumnNav
        v-if="(layoutMode === 'two-column' || layoutMode === 'mixed-two-column') && leftNavOpen"
        :mixed="layoutMode === 'mixed-two-column'"
      />
      <SubMenuNav v-else-if="layoutMode === 'mixed-vertical' && leftNavOpen" />

      <div class="flex min-w-0 flex-1 flex-col">
        <PageTabs v-if="pageTabsEnabled" />
        <main class="p-4 grow relative min-w-0 flex-1 overflow-y-auto">
          <RouterView :key="pageTabsRefreshKey" />
        </main>
      </div>
    </div>

    <div
      v-if="layoutMode !== 'horizontal'"
      class="fixed bottom-0 left-0 z-40 flex items-center h-12 px-2 transition-[width] duration-200"
      :class="leftNavOpen ? 'w-32' : 'w-12'"
    >
      <button
        type="button"
        :aria-label="$t('theme.menuLayouts.toggleMenu')"
        :title="$t('theme.menuLayouts.toggleMenu')"
        :aria-expanded="leftNavOpen"
        class="flex items-center justify-center rounded-md size-8 text-muted-foreground hover:text-foreground transition-colors cursor-pointer focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
        @click="leftNavOpen = !leftNavOpen"
      >
        <ChevronsLeftIcon v-if="leftNavOpen" class="size-4" />
        <ChevronsRightIcon v-else class="size-4" />
      </button>
    </div>
  </div>
</template>
