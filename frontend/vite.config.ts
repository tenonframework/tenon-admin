import type { PluginOption } from 'vite'

import tailwindcss from '@tailwindcss/vite'
import vue from '@vitejs/plugin-vue'
import process from 'node:process'
import { fileURLToPath, URL } from 'node:url'
import { visualizer } from 'rollup-plugin-visualizer'
import Layouts from 'vite-plugin-vue-layouts'
import { defineConfig } from 'vitest/config'
import VueRouter from 'vue-router/vite'

const RouteGenerateExclude = ['**/components/**', '**/layouts/**', '**/data/**', '**/types/**']

export default defineConfig({
  plugins: [
    VueRouter({
      exclude: RouteGenerateExclude,
      dts: 'src/types/route-map.d.ts',
      // Explicitly keep current case-insensitive matching; required to silence VUE_ROUTER_B0030.
      caseSensitive: false,
    }),
    vue(),
    tailwindcss(),
    ...(process.env.ANALYZE
      ? [visualizer({ gzipSize: true, brotliSize: true }) as PluginOption]
      : []),
    Layouts({
      defaultLayout: 'default',
    }),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
    dedupe: ['vue'],
  },
  // Pre-bundle runtime dependencies once at startup so the first page load does not
  // trigger a second optimize pass followed by a full reload.
  optimizeDeps: {
    include: [
      '@formkit/auto-animate/vue',
      '@internationalized/date',
      '@lucide/vue',
      '@tanstack/vue-form',
      '@tanstack/vue-query',
      '@tanstack/vue-table',
      '@vueuse/core',
      'class-variance-authority',
      'cn',
      'dayjs',
      'dayjs/locale/en',
      'dayjs/locale/zh-cn',
      'dayjs/plugin/relativeTime',
      'embla-carousel-vue',
      'nprogress',
      'ofetch',
      'pinia',
      'pinia-plugin-persistedstate',
      'reka-ui',
      'vue',
      'vue-i18n',
      'vue-router',
      'vue-sonner',
      'zod',
    ],
  },
  server: {
    port: 5174,
  },

  test: {
    coverage: {
      provider: 'v8',
      reporter: ['text', 'html'],
      include: [
        'src/lib/**/*.ts',
        'src/services/**/*.ts',
        'src/stores/**/*.ts',
        'src/composables/**/*.ts',
        'src/utils/**/*.ts',
        'src/validators/**/*.ts',
        'src/router/guard/**/*.ts',
      ],
      exclude: ['src/**/*.d.ts'],
    },
  },
})
