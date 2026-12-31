<script setup lang="ts">
import { ExternalLinkIcon } from '@lucide/vue'
import { RouterLink } from 'vue-router'

import type { NavSubItem } from '@/components/app-sidebar/types'

import {
  DropdownMenuItem,
  DropdownMenuSub,
  DropdownMenuSubContent,
  DropdownMenuSubTrigger,
} from '@/components/ui/dropdown-menu'
import { useAppNavigation } from '@/composables/use-app-navigation'
import { isExternalUrl } from '@/utils/is-external-url'

defineProps<{
  items: NavSubItem[]
}>()

const { translateTitle } = useAppNavigation()
</script>

<template>
  <template v-for="item in items" :key="item.title">
    <DropdownMenuSub v-if="item.items?.length">
      <DropdownMenuSubTrigger class="flex items-center gap-2">
        <component :is="item.icon" v-if="item.icon" class="size-4" />
        <span>{{ translateTitle(item.title) }}</span>
      </DropdownMenuSubTrigger>
      <DropdownMenuSubContent class="min-w-48">
        <HorizontalMenuItems :items="item.items" />
      </DropdownMenuSubContent>
    </DropdownMenuSub>

    <DropdownMenuItem v-else as-child>
      <a
        v-if="isExternalUrl(item.url)"
        :href="item.url"
        target="_blank"
        rel="noopener noreferrer"
        class="flex items-center gap-2"
      >
        <component :is="item.icon" v-if="item.icon" class="size-4" />
        <span>{{ translateTitle(item.title) }}</span>
        <ExternalLinkIcon class="size-3.5 ml-auto" />
      </a>
      <RouterLink v-else :to="item.url || '/'" class="flex items-center gap-2">
        <component :is="item.icon" v-if="item.icon" class="size-4" />
        <span>{{ translateTitle(item.title) }}</span>
      </RouterLink>
    </DropdownMenuItem>
  </template>
</template>
