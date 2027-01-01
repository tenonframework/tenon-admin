export const NAVIGATION_MODES = ['collapsible', 'vercel'] as const
export type NavigationMode = typeof NAVIGATION_MODES[number]

export const LAYOUT_MODES = [
  'two-column',
  'horizontal',
  'side',
  'mixed-vertical',
  'mixed-two-column',
] as const
export type LayoutMode = typeof LAYOUT_MODES[number]

export const DEFAULT_LAYOUT_MODE: LayoutMode = 'mixed-vertical'
export const APPEARANCE_CONFIG_FILE = 'appearance.json'
