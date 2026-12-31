<script setup lang="ts">
import {
  CircleXIcon,
  PanelLeftCloseIcon,
  PanelRightCloseIcon,
  RefreshCwIcon,
  XIcon,
} from '@lucide/vue'
import { useI18n } from 'vue-i18n'
import { RouterLink } from 'vue-router'

import {
  ContextMenu,
  ContextMenuContent,
  ContextMenuItem,
  ContextMenuSeparator,
  ContextMenuTrigger,
} from '@/components/ui/context-menu'
import { usePageTabs } from '@/composables/use-page-tabs'
import { iconComponents } from '@/constants/icon-options'

const { t } = useI18n()
const {
  tabs,
  activePath,
  refreshTab,
  closeTab,
  closeLeft,
  closeRight,
  closeOthers,
  closeAll,
} = usePageTabs()
</script>

<template>
  <div
    v-if="tabs.length"
    role="tablist"
    :aria-label="t('pageTabs.list')"
    class="flex items-center h-10 shrink-0 gap-1 border-b bg-muted/40 px-2 overflow-x-auto"
  >
    <ContextMenu v-for="(tab, index) in tabs" :key="tab.path">
      <ContextMenuTrigger as-child>
        <div
          class="group flex items-center shrink-0 rounded-md border-b-2 transition-colors"
          :class="tab.path === activePath ? 'border-primary bg-background' : 'border-transparent hover:bg-background/60'"
        >
          <RouterLink
            :to="tab.path"
            role="tab"
            :aria-selected="tab.path === activePath"
            class="flex items-center gap-1.5 h-8 pl-2.5 pr-1 text-xs whitespace-nowrap rounded-sm focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
            :class="tab.path === activePath ? 'font-medium text-primary [&>svg]:text-primary' : 'text-muted-foreground hover:text-foreground'"
          >
            <component
              :is="iconComponents[tab.icon || '']"
              v-if="tab.icon && iconComponents[tab.icon]"
              class="size-3.5 shrink-0"
            />
            <span>{{ tab.title }}</span>
          </RouterLink>
          <button
            type="button"
            :aria-label="`${t('pageTabs.close')}: ${tab.title}`"
            :title="t('pageTabs.close')"
            class="flex items-center justify-center size-5 mr-1 rounded-sm text-muted-foreground hover:bg-accent hover:text-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring transition-opacity"
            :class="tab.path === activePath ? 'opacity-70' : 'opacity-0 group-hover:opacity-100 focus-visible:opacity-100'"
            @click.stop="closeTab(tab.path)"
          >
            <XIcon class="size-3" />
          </button>
        </div>
      </ContextMenuTrigger>
      <ContextMenuContent class="min-w-40">
        <ContextMenuItem @select="refreshTab(tab.path)">
          <RefreshCwIcon />
          {{ t('pageTabs.refresh') }}
        </ContextMenuItem>
        <ContextMenuSeparator />
        <ContextMenuItem :disabled="index === 0" @select="closeLeft(tab.path)">
          <PanelLeftCloseIcon />
          {{ t('pageTabs.closeLeft') }}
        </ContextMenuItem>
        <ContextMenuItem :disabled="index === tabs.length - 1" @select="closeRight(tab.path)">
          <PanelRightCloseIcon />
          {{ t('pageTabs.closeRight') }}
        </ContextMenuItem>
        <ContextMenuItem :disabled="tabs.length <= 1" @select="closeOthers(tab.path)">
          <CircleXIcon />
          {{ t('pageTabs.closeOthers') }}
        </ContextMenuItem>
      </ContextMenuContent>
    </ContextMenu>

    <div class="flex-1" />
    <button
      type="button"
      :aria-label="t('pageTabs.closeAll')"
      :title="t('pageTabs.closeAll')"
      class="flex items-center justify-center size-7 shrink-0 rounded-md text-muted-foreground hover:bg-background hover:text-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring cursor-pointer"
      @click="closeAll()"
    >
      <XIcon class="size-3.5" />
    </button>
  </div>
</template>
