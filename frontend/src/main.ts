import { createApp } from 'vue'

import App from './App.vue'
import { loadAppearanceConfig } from './config/appearance'
import { setupPlugins } from './plugins'

import '@/assets/index.css'
import '@/assets/scrollbar.css'
import '@/assets/themes.css'
import '@/assets/chart-theme.css'
import 'vue-sonner/style.css' // vue sonner style

import '@/utils/env'

async function bootstrap() {
  await loadAppearanceConfig()

  const app = createApp(App)

  setupPlugins(app)

  app.mount('#app')
}

bootstrap()
