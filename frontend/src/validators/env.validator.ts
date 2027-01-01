import z from 'zod'

export const EnvSchema = z.object({
  // Add your environment variables here, for example:
  // VITE_API_BASE_URL: z.string().url(),
  VITE_SERVER_API_URL: z.url(),
  VITE_SERVER_API_PREFIX: z.string(),
  VITE_SERVER_API_TIMEOUT: z.coerce.number().default(5000),
  VITE_SHOW_THEME_CUSTOMIZER: z.enum(['true', 'false']).default('true').transform(value => value === 'true'),
})

export type env = z.infer<typeof EnvSchema>
