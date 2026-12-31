<script setup lang="ts">
import type { LayoutMode } from '@/stores/sidebar-config'

import PreviewSvgFrame from './preview-svg-frame'

withDefaults(defineProps<{
  mode: LayoutMode
  theme?: 'light' | 'dark' | 'auto'
  ariaLabel?: string
}>(), {
  theme: 'auto',
})
</script>

<template>
  <PreviewSvgFrame
    v-slot="{ prefix }"
    id-prefix="cp-menu-layout"
    :theme="theme"
    :aria-label="ariaLabel"
  >
    <g :clip-path="`url(#${prefix}-win-clip)`">
      <!-- Base window -->
      <rect x="18" y="21" width="124" height="82" fill="var(--surface)" />

      <!-- Two-Column: icon + label rail + submenu column -->
      <template v-if="mode === 'two-column'">
        <rect x="18" y="21" width="30" height="82" fill="var(--slot)" />
        <rect x="48" y="21" width="26" height="82" fill="var(--surface)" />
        <rect x="18" y="21" width="124" height="10" fill="var(--tabbar)" />
        <rect x="29" y="37" width="6" height="6" rx="1.5" fill="var(--bar-title)" />
        <rect x="23" y="46" width="18" height="3" rx="1.5" fill="var(--bar-title)" />
        <rect x="29" y="56" width="6" height="6" rx="1.5" fill="var(--bar)" />
        <rect x="23" y="65" width="18" height="3" rx="1.5" fill="var(--bar)" />
        <rect x="29" y="75" width="6" height="6" rx="1.5" fill="var(--bar)" />
        <rect x="23" y="84" width="18" height="3" rx="1.5" fill="var(--bar)" />
        <rect x="53" y="38" width="16" height="5" rx="2" fill="var(--bar-title)" />
        <rect x="53" y="49" width="16" height="5" rx="2" fill="var(--bar)" />
        <rect x="53" y="60" width="16" height="5" rx="2" fill="var(--bar)" />
        <rect x="81" y="40" width="34" height="5" rx="2.5" fill="var(--bar-title)" />
        <rect x="81" y="50" width="61" height="20" rx="4" fill="var(--slot)" />
        <rect x="81" y="75" width="61" height="20" rx="4" fill="var(--slot)" />
      </template>

      <!-- Horizontal: top blue nav only -->
      <template v-else-if="mode === 'horizontal'">
        <rect x="18" y="21" width="124" height="14" fill="var(--accent)" />
        <rect x="23" y="24" width="8" height="8" rx="2" fill="var(--accent-fg)" />
        <rect x="40" y="26" width="14" height="4" rx="2" fill="var(--accent-fg)" />
        <rect x="62" y="26" width="14" height="4" rx="2" fill="var(--accent-fg)" />
        <rect x="84" y="26" width="14" height="4" rx="2" fill="var(--accent-fg)" />
        <rect x="26" y="45" width="46" height="5" rx="2.5" fill="var(--bar-title)" />
        <rect x="26" y="55" width="108" height="20" rx="4" fill="var(--slot)" />
        <rect x="26" y="80" width="108" height="16" rx="4" fill="var(--slot)" />
      </template>

      <!-- Side Navigation: narrow icon rail + light top bar -->
      <template v-else-if="mode === 'side'">
        <rect x="18" y="21" width="16" height="82" fill="var(--accent)" />
        <rect x="34" y="21" width="108" height="12" fill="var(--tabbar)" />
        <rect x="21" y="25" width="10" height="10" rx="2" fill="var(--accent-fg)" />
        <rect x="21" y="43" width="10" height="6" rx="1.5" fill="var(--accent-fg)" />
        <rect x="21" y="56" width="10" height="6" rx="1.5" fill="var(--accent-fg)" />
        <rect x="21" y="69" width="10" height="6" rx="1.5" fill="var(--accent-fg)" />
        <rect x="40" y="25" width="30" height="4" rx="2" fill="var(--bar)" />
        <rect x="40" y="42" width="40" height="5" rx="2.5" fill="var(--bar-title)" />
        <rect x="40" y="52" width="94" height="20" rx="4" fill="var(--slot)" />
        <rect x="40" y="77" width="94" height="20" rx="4" fill="var(--slot)" />
      </template>

      <!-- Mixed Vertical: top blue nav + light vertical submenu -->
      <template v-else-if="mode === 'mixed-vertical'">
        <rect x="18" y="21" width="124" height="14" fill="var(--accent)" />
        <rect x="23" y="24" width="8" height="8" rx="2" fill="var(--accent-fg)" />
        <rect x="40" y="26" width="14" height="4" rx="2" fill="var(--accent-fg)" />
        <rect x="62" y="26" width="14" height="4" rx="2" fill="var(--accent-fg)" />
        <rect x="84" y="26" width="14" height="4" rx="2" fill="var(--accent-fg)" />
        <rect x="18" y="35" width="38" height="68" fill="var(--slot)" />
        <rect x="24" y="44" width="26" height="6" rx="2" fill="var(--bar-title)" />
        <rect x="24" y="57" width="26" height="6" rx="2" fill="var(--bar)" />
        <rect x="24" y="70" width="26" height="6" rx="2" fill="var(--bar)" />
        <rect x="64" y="44" width="42" height="5" rx="2.5" fill="var(--bar-title)" />
        <rect x="64" y="54" width="70" height="20" rx="4" fill="var(--slot)" />
        <rect x="64" y="79" width="70" height="18" rx="4" fill="var(--slot)" />
      </template>

      <!-- Mixed Two-Column: top level-1 nav + level-2 column + level-3 column -->
      <template v-else>
        <rect x="18" y="21" width="124" height="14" fill="var(--accent)" />
        <rect x="23" y="24" width="8" height="8" rx="2" fill="var(--accent-fg)" />
        <rect x="40" y="26" width="14" height="4" rx="2" fill="var(--accent-fg)" />
        <rect x="62" y="26" width="14" height="4" rx="2" fill="var(--accent-fg)" />
        <rect x="84" y="26" width="14" height="4" rx="2" fill="var(--accent-fg)" />
        <rect x="18" y="35" width="30" height="68" fill="var(--slot)" />
        <rect x="48" y="35" width="26" height="68" fill="var(--surface)" />
        <rect x="29" y="41" width="6" height="6" rx="1.5" fill="var(--bar-title)" />
        <rect x="23" y="50" width="18" height="3" rx="1.5" fill="var(--bar-title)" />
        <rect x="29" y="58" width="6" height="6" rx="1.5" fill="var(--bar)" />
        <rect x="23" y="67" width="18" height="3" rx="1.5" fill="var(--bar)" />
        <rect x="29" y="75" width="6" height="6" rx="1.5" fill="var(--bar)" />
        <rect x="23" y="84" width="18" height="3" rx="1.5" fill="var(--bar)" />
        <rect x="53" y="43" width="16" height="4" rx="2" fill="var(--bar-title)" />
        <rect x="53" y="54" width="16" height="4" rx="2" fill="var(--bar)" />
        <rect x="53" y="65" width="16" height="4" rx="2" fill="var(--bar)" />
        <rect x="81" y="43" width="26" height="4" rx="2.5" fill="var(--bar-title)" />
        <rect x="81" y="53" width="51" height="20" rx="4" fill="var(--slot)" />
        <rect x="81" y="78" width="51" height="18" rx="4" fill="var(--slot)" />
      </template>
    </g>

    <rect
      x="18.5"
      y="21.5"
      width="123"
      height="81"
      rx="10.5"
      fill="none"
      stroke="var(--card-stroke)"
      stroke-width="1"
    />
  </PreviewSvgFrame>
</template>
