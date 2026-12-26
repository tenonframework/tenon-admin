<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { toast } from 'vue-sonner'

import type { SystemInfo } from '@/services/api/system.api'

import { BasicPage } from '@/components/global-layout'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { fetchSystemInfo } from '@/services/api/system.api'

const { t } = useI18n()

const info = ref<SystemInfo | null>(null)
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const res = await fetchSystemInfo()
    info.value = res.data
  }
  catch (error: any) {
    toast.error(error?.data?.message || t('system.info.loadFailed'))
  }
  finally {
    loading.value = false
  }
}

function formatMemory(bytes: number) {
  return `${(bytes / 1024 / 1024).toFixed(1)} MB`
}

onMounted(load)
</script>

<template>
  <BasicPage :title="t('system.info.title')" :description="t('system.info.description')" sticky>
    <Card v-if="info" class="max-w-xl">
      <CardHeader>
        <CardTitle>{{ info.framework }}</CardTitle>
        <CardDescription>{{ t('system.info.cardDescription') }}</CardDescription>
      </CardHeader>
      <CardContent class="grid gap-3 text-sm">
        <div class="flex justify-between border-b pb-2">
          <span class="text-muted-foreground">{{ t('system.info.javaVersion') }}</span>
          <span>{{ info.javaVersion }}</span>
        </div>
        <div class="flex justify-between border-b pb-2">
          <span class="text-muted-foreground">{{ t('system.info.os') }}</span>
          <span>{{ info.os }}</span>
        </div>
        <div class="flex justify-between border-b pb-2">
          <span class="text-muted-foreground">{{ t('system.info.processors') }}</span>
          <span>{{ info.processors }}</span>
        </div>
        <div class="flex justify-between border-b pb-2">
          <span class="text-muted-foreground">{{ t('system.info.freeMemory') }}</span>
          <span>{{ formatMemory(info.freeMemory) }}</span>
        </div>
        <div class="flex justify-between">
          <span class="text-muted-foreground">{{ t('system.info.totalMemory') }}</span>
          <span>{{ formatMemory(info.totalMemory) }}</span>
        </div>
      </CardContent>
    </Card>
    <p v-else-if="!loading" class="text-sm text-muted-foreground">
      {{ t('system.info.empty') }}
    </p>
  </BasicPage>
</template>

<route lang="yaml">
meta:
  auth: true
</route>
