<script setup lang="ts">
import { storeToRefs } from 'pinia'
import { computed } from 'vue'

import type { User } from '@/components/app-sidebar/types'

import ThemePopover from '@/components/custom-theme/theme-popover.vue'
import LanguageChange from '@/components/language-change.vue'
import ToggleTheme from '@/components/toggle-theme.vue'
import UserMenu from '@/components/user-menu.vue'
import { useAuthStore } from '@/stores/auth'
import { env } from '@/utils/env'

const { profile } = storeToRefs(useAuthStore())

const currentUser = computed<User>(() => ({
  name: profile.value?.nickname || profile.value?.username || 'shadcn',
  email: profile.value?.email || 'm@example.com',
  avatar: profile.value?.avatar || '/avatars/shadcn.jpg',
}))
</script>

<template>
  <div class="ml-auto flex items-center gap-2">
    <LanguageChange />
    <ToggleTheme />
    <ThemePopover v-if="env.VITE_SHOW_THEME_CUSTOMIZER" />
    <UserMenu :user="currentUser" />
  </div>
</template>
