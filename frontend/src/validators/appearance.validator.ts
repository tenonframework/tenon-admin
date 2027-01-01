import z from 'zod'

import { LAYOUT_MODES, NAVIGATION_MODES } from '@/constants/appearance'
import { RADIUS, THEMES } from '@/constants/themes'

export const AppearanceConfigSchema = z.object({
  theme: z.enum(THEMES),
  radius: z.number().refine((value): value is typeof RADIUS[number] => (RADIUS as readonly number[]).includes(value)),
  colorMode: z.enum(['auto', 'light', 'dark']),
  layoutMode: z.enum(LAYOUT_MODES),
  navigationMode: z.enum(NAVIGATION_MODES),
  pageTabsEnabled: z.boolean(),
})

export type AppearanceConfig = z.infer<typeof AppearanceConfigSchema>
