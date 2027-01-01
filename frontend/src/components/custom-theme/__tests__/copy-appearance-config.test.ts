// @vitest-environment happy-dom
import { enableAutoUnmount, mount } from '@vue/test-utils'
import { createPinia } from 'pinia'
import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import { createI18n } from 'vue-i18n'

import en from '@/plugins/i18n/en.json'
import { usePageTabsStore } from '@/stores/page-tabs'
import { useSidebarConfigStore } from '@/stores/sidebar-config'
import { useThemeStore } from '@/stores/theme'

import CopyAppearanceConfig from '../copy-appearance-config.vue'

enableAutoUnmount(afterEach)

beforeEach(() => {
  localStorage.clear()
})

it('copies the current appearance configuration as JSON', async () => {
  const writeText = vi.fn().mockResolvedValue(undefined)
  Object.defineProperty(navigator, 'clipboard', {
    configurable: true,
    value: { writeText },
  })

  const i18n = createI18n({ legacy: false, locale: 'en', messages: { en } })
  const pinia = createPinia()
  const wrapper = mount(CopyAppearanceConfig, {
    global: { plugins: [pinia, i18n] },
  })

  const themeStore = useThemeStore(pinia)
  themeStore.setTheme('blue')
  themeStore.setRadius(0.75)
  useSidebarConfigStore(pinia).setLayoutMode('horizontal')
  usePageTabsStore(pinia).setEnabled(false)

  await wrapper.get('button').trigger('click')
  await vi.waitFor(() => expect(writeText).toHaveBeenCalledTimes(1))

  expect(JSON.parse(writeText.mock.calls[0][0])).toEqual({
    theme: 'blue',
    radius: 0.75,
    colorMode: 'auto',
    layoutMode: 'horizontal',
    navigationMode: 'collapsible',
    pageTabsEnabled: false,
  })
})
