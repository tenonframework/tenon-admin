<script setup lang="ts">
import { PaintbrushIcon } from '@lucide/vue'
import { storeToRefs } from 'pinia'

import { Button } from '@/components/ui/button'
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from '@/components/ui/popover'
import { useSidebarConfigStore } from '@/stores/sidebar-config'

import CopyAppearanceConfig from './copy-appearance-config.vue'
import CustomColor from './custom-color.vue'
import CustomRadius from './custom-radius.vue'
import CustomThemeTitle from './custom-theme-title.vue'
import MenuStyle from './menu-style.vue'
import ToggleColorMode from './toggle-color-mode.vue'
import TogglePageTabs from './toggle-page-tabs.vue'

const { themePopoverOpen } = storeToRefs(useSidebarConfigStore())
</script>

<template>
  <Popover v-model:open="themePopoverOpen">
    <PopoverTrigger as-child>
      <Button
        variant="outline"
        size="icon-sm"
        :aria-label="$t('theme.customize')"
        :title="$t('theme.customize')"
      >
        <PaintbrushIcon />
        <span class="sr-only">{{ $t('theme.customize') }}</span>
      </Button>
    </PopoverTrigger>
    <PopoverContent align="end" class="w-96 max-w-[calc(100vw-2rem)] max-h-(--reka-popover-content-available-height) overflow-y-auto">
      <CustomThemeTitle />
      <CustomColor />
      <CustomRadius />
      <ToggleColorMode />
      <MenuStyle />
      <TogglePageTabs />
      <CopyAppearanceConfig />
    </PopoverContent>
  </Popover>
</template>
