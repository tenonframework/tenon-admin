// @vitest-environment happy-dom
import { afterEach, describe, expect, it, vi } from 'vitest'

describe('appearance config loader', () => {
  afterEach(() => {
    vi.unstubAllGlobals()
    vi.restoreAllMocks()
    vi.resetModules()
  })

  async function loadModule() {
    vi.resetModules()
    return await import('../appearance')
  }

  it('loads public/appearance.json and merges partial overrides', async () => {
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => ({ theme: 'blue', layoutMode: 'two-column', pageTabsEnabled: false }),
    })
    vi.stubGlobal('fetch', fetchMock)

    const { DEFAULT_APPEARANCE_CONFIG, loadAppearanceConfig } = await loadModule()
    const config = await loadAppearanceConfig()

    expect(fetchMock).toHaveBeenCalledWith('/appearance.json')
    expect(config).toEqual({
      ...DEFAULT_APPEARANCE_CONFIG,
      theme: 'blue',
      layoutMode: 'two-column',
      pageTabsEnabled: false,
    })
  })

  it('falls back to defaults when appearance.json contains invalid values', async () => {
    vi.spyOn(console, 'warn').mockImplementation(() => {})
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
      ok: true,
      json: async () => ({ theme: 'not-a-theme' }),
    }))

    const { DEFAULT_APPEARANCE_CONFIG, loadAppearanceConfig } = await loadModule()
    expect(await loadAppearanceConfig()).toEqual(DEFAULT_APPEARANCE_CONFIG)
  })

  it('keeps defaults when appearance.json is missing or unreachable', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new Error('network error')))

    const { DEFAULT_APPEARANCE_CONFIG, loadAppearanceConfig } = await loadModule()
    expect(await loadAppearanceConfig()).toEqual(DEFAULT_APPEARANCE_CONFIG)
  })

  it('resolves partial config objects against defaults', async () => {
    const { DEFAULT_APPEARANCE_CONFIG, resolveAppearanceConfig } = await loadModule()
    expect(resolveAppearanceConfig({ radius: 0.75 })).toEqual({
      ...DEFAULT_APPEARANCE_CONFIG,
      radius: 0.75,
    })
  })
})
