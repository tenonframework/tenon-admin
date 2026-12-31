<script setup lang="ts">
import { storeToRefs } from 'pinia'
import { useI18n } from 'vue-i18n'

import { Label } from '@/components/ui/label'
import { Switch } from '@/components/ui/switch'
import { usePageTabsStore } from '@/stores/page-tabs'

const { t } = useI18n()
const tabsStore = usePageTabsStore()
const { enabled } = storeToRefs(tabsStore)
</script>

<template>
  <div class="flex items-center justify-between gap-3 pt-6">
    <div class="space-y-0.5">
      <Label for="enable-page-tabs" class="text-xs font-medium">
        {{ t('theme.pageTabs') }}
      </Label>
      <p class="text-[11px] leading-tight text-muted-foreground">
        {{ t('theme.pageTabsDescription') }}
      </p>
    </div>
    <Switch
      id="enable-page-tabs"
      :model-value="enabled"
      @update:model-value="tabsStore.setEnabled($event)"
    />
  </div>
</template>
