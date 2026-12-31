<script setup lang="ts">
import { ChevronsLeftIcon, ChevronsRightIcon } from '@lucide/vue'
import { computed } from 'vue'

import { useSidebar } from '@/components/ui/sidebar/utils'

const { state, isMobile, openMobile, setOpenMobile, toggleSidebar } = useSidebar()

const expanded = computed(() => (isMobile.value ? openMobile.value : state.value === 'expanded'))
</script>

<template>
  <div
    class="fixed bottom-0 left-0 z-50 flex items-center h-12 px-2 transition-[width] duration-200"
    :class="expanded ? 'w-64' : 'w-12'"
  >
    <button
      type="button"
      :aria-label="$t('theme.menuLayouts.toggleMenu')"
      :title="$t('theme.menuLayouts.toggleMenu')"
      :aria-expanded="expanded"
      class="flex items-center justify-center rounded-md size-8 text-muted-foreground hover:text-foreground transition-colors cursor-pointer focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
      @click="isMobile ? setOpenMobile(!openMobile) : toggleSidebar()"
    >
      <ChevronsLeftIcon v-if="expanded" class="size-4" />
      <ChevronsRightIcon v-else class="size-4" />
    </button>
  </div>
</template>
