<script setup lang="ts">
import { useColorMode } from '@vueuse/core'
import { storeToRefs } from 'pinia'
import { useI18n } from 'vue-i18n'

import type { LayoutMode } from '@/stores/sidebar-config'

import { useSidebarConfigStore } from '@/stores/sidebar-config'

import MenuLayoutPreview from './previews/menu-layout-preview.vue'

const sidebarConfigStore = useSidebarConfigStore()
const { layoutMode } = storeToRefs(sidebarConfigStore)
const mode = useColorMode()
const { t } = useI18n()

const menuLayouts: Array<{
  value: LayoutMode
  labelKey: string
  descriptionKey: string
}> = [
  {
    value: 'two-column',
    labelKey: 'theme.menuLayouts.twoColumn',
    descriptionKey: 'theme.menuLayouts.twoColumnDescription',
  },
  {
    value: 'horizontal',
    labelKey: 'theme.menuLayouts.horizontal',
    descriptionKey: 'theme.menuLayouts.horizontalDescription',
  },
  {
    value: 'side',
    labelKey: 'theme.menuLayouts.side',
    descriptionKey: 'theme.menuLayouts.sideDescription',
  },
  {
    value: 'mixed-vertical',
    labelKey: 'theme.menuLayouts.mixedVertical',
    descriptionKey: 'theme.menuLayouts.mixedVerticalDescription',
  },
  {
    value: 'mixed-two-column',
    labelKey: 'theme.menuLayouts.mixedTwoColumn',
    descriptionKey: 'theme.menuLayouts.mixedTwoColumnDescription',
  },
]

function handleLayoutChange(layout: LayoutMode) {
  sidebarConfigStore.setLayoutMode(layout)
}
</script>

<template>
  <div class="space-y-1.5 pt-6">
    <div id="menu-layout-label" class="text-xs font-medium">
      {{ t('theme.menuLayout') }}
    </div>
    <div role="group" aria-labelledby="menu-layout-label" class="grid grid-cols-3 gap-2 py-1.5">
      <button
        v-for="layout in menuLayouts"
        :key="layout.value"
        type="button"
        class="group flex flex-col items-center gap-1.5 text-left cursor-pointer focus-visible:outline-none"
        :aria-pressed="layoutMode === layout.value"
        :title="t(layout.descriptionKey)"
        @click="handleLayoutChange(layout.value)"
      >
        <div
          class="w-full p-0.5 rounded-[10px] border-2 transition-colors group-focus-visible:ring-2 group-focus-visible:ring-ring"
          :class="layoutMode === layout.value ? 'border-primary' : 'border-muted hover:border-accent-foreground/30'"
        >
          <MenuLayoutPreview
            :mode="layout.value"
            :theme="mode"
            class="block w-full h-auto"
          />
        </div>
        <span
          class="text-[11px] leading-tight text-center transition-colors"
          :class="layoutMode === layout.value ? 'font-medium text-foreground' : 'text-muted-foreground group-hover:text-foreground'"
        >
          {{ t(layout.labelKey) }}
        </span>
      </button>
    </div>
  </div>
</template>
