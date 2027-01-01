<script setup lang="ts">
import { CheckIcon, CopyIcon } from '@lucide/vue'
import { useSupported } from '@vueuse/core'
import { storeToRefs } from 'pinia'
import { computed, onUnmounted, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { toast } from 'vue-sonner'

import type { AppearanceConfig } from '@/validators/appearance.validator'

import { Button } from '@/components/ui/button'
import { useColorModeConfig } from '@/composables/use-color-mode-config'
import { usePageTabsStore } from '@/stores/page-tabs'
import { useSidebarConfigStore } from '@/stores/sidebar-config'
import { useThemeStore } from '@/stores/theme'

const { t } = useI18n()
const themeStore = useThemeStore()
const sidebarConfigStore = useSidebarConfigStore()
const pageTabsStore = usePageTabsStore()
const { colorMode } = useColorModeConfig()

const { theme, radius } = storeToRefs(themeStore)
const { layoutMode, navigationMode } = storeToRefs(sidebarConfigStore)
const { enabled: pageTabsEnabled } = storeToRefs(pageTabsStore)

const currentConfig = computed<AppearanceConfig>(() => ({
  theme: theme.value,
  radius: radius.value,
  colorMode: colorMode.value,
  layoutMode: layoutMode.value,
  navigationMode: navigationMode.value,
  pageTabsEnabled: pageTabsEnabled.value,
}))

const json = computed(() => JSON.stringify(currentConfig.value, null, 2))
const isSupported = useSupported(() => typeof navigator !== 'undefined' && !!navigator.clipboard?.writeText)
const copied = ref(false)
let resetTimer: ReturnType<typeof setTimeout> | undefined

async function handleCopy() {
  if (!isSupported.value) {
    toast.error(t('common.clipboardUnsupported'))
    return
  }
  try {
    await navigator.clipboard.writeText(json.value)
    copied.value = true
    toast.success(t('theme.copyJsonSuccess'), {
      description: t('theme.copyJsonHint'),
    })
    if (resetTimer)
      clearTimeout(resetTimer)
    resetTimer = setTimeout(() => {
      copied.value = false
    }, 2000)
  }
  catch {
    toast.error(t('common.clipboardUnsupported'))
  }
}

onUnmounted(() => {
  if (resetTimer)
    clearTimeout(resetTimer)
})
</script>

<template>
  <div class="mt-4 border-t pt-4">
    <Button
      type="button"
      variant="outline"
      size="sm"
      class="w-full"
      :disabled="!isSupported"
      @click="handleCopy"
    >
      <CheckIcon v-if="copied" />
      <CopyIcon v-else />
      {{ copied ? t('common.copied') : t('theme.copyJson') }}
    </Button>
  </div>
</template>
