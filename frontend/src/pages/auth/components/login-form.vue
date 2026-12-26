<script setup lang="ts">
import { ref } from 'vue'
import { useI18n } from 'vue-i18n'

import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Checkbox } from '@/components/ui/checkbox'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Spinner } from '@/components/ui/spinner'
import { useAuth } from '@/composables/use-auth'

const { t } = useI18n()
const { login, loading } = useAuth()

const username = ref('')
const password = ref('')
const rememberMe = ref(false)

function handleSubmit() {
  login({ username: username.value, password: password.value, rememberMe: rememberMe.value })
}
</script>

<template>
  <Card class="w-full max-w-sm sm:min-w-sm">
    <CardHeader>
      <CardTitle class="text-2xl">
        {{ t('login') }}
      </CardTitle>
      <CardDescription>
        {{ t('auth.signIn.description') }}
      </CardDescription>
    </CardHeader>
    <CardContent class="grid gap-4">
      <form class="grid gap-4" @submit.prevent="handleSubmit">
        <div class="grid gap-2">
          <Label for="username">
            {{ t('username') }}
          </Label>
          <Input id="username" v-model="username" autocomplete="username" placeholder="root" required />
        </div>
        <div class="grid gap-2">
          <Label for="password">
            {{ t('password') }}
          </Label>
          <Input id="password" v-model="password" type="password" autocomplete="current-password" required placeholder="*********" />
        </div>
        <div class="flex items-center gap-2">
          <Checkbox id="remember-me" v-model="rememberMe" />
          <Label for="remember-me" class="text-sm font-normal">
            {{ t('rememberMe') }}
          </Label>
        </div>

        <Button type="submit" class="w-full" :disabled="loading">
          <Spinner v-if="loading" class="mr-2" />
          {{ t('login') }}
        </Button>
      </form>
    </CardContent>
  </Card>
</template>
