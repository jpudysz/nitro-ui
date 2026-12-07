import { afterAll, describe, expect, it, waitFor } from 'nitro-ui-harness'
import { Appearance, type ColorSchemeName } from 'nitro-ui-renderer'

// An Android Activity that handles `uiMode` switches between light and dark mode in place, and one
// that doesn't is recreated. JavaScript sees the same thing either way, which these tests pin down.

function opposite(colorScheme: ColorSchemeName): ColorSchemeName {
  return colorScheme === 'dark' ? 'light' : 'dark'
}

function listen() {
  const changes: ColorSchemeName[] = []
  const subscription = Appearance.addOnColorSchemeChangedListener((colorScheme) => {
    changes.push(colorScheme)
  })
  return { changes: changes, subscription: subscription }
}

function settle() {
  return new Promise<void>((resolve) => {
    setTimeout(resolve, 500)
  })
}

describe('Appearance.setColorScheme', () => {
  afterAll(() => {
    Appearance.setColorScheme('auto')
  })

  it('returns the new scheme from getColorScheme right away', () => {
    const next = opposite(Appearance.getColorScheme())
    Appearance.setColorScheme(next)
    expect(Appearance.getColorScheme()).toBe(next)
    Appearance.setColorScheme(opposite(next))
    expect(Appearance.getColorScheme()).toBe(opposite(next))
  })

  it('calls a listener once for each change', async () => {
    const first = opposite(Appearance.getColorScheme())
    const listener = listen()
    Appearance.setColorScheme(first)
    await waitFor(() => expect(listener.changes).toEqual([first]), { timeout: 5000 })
    Appearance.setColorScheme(opposite(first))
    await waitFor(() => expect(listener.changes).toEqual([first, opposite(first)]), { timeout: 5000 })
    await settle()
    listener.subscription.remove()
    expect(listener.changes).toEqual([first, opposite(first)])
  })

  it('stays quiet when the scheme does not change', async () => {
    const current = Appearance.getColorScheme()
    const listener = listen()
    Appearance.setColorScheme(current)
    await settle()
    listener.subscription.remove()
    expect(listener.changes).toEqual([])
    expect(Appearance.getColorScheme()).toBe(current)
  })

  it('follows the system again with auto', async () => {
    Appearance.setColorScheme('auto')
    await settle()
    const system = Appearance.getColorScheme()
    const listener = listen()
    Appearance.setColorScheme(opposite(system))
    await waitFor(() => expect(listener.changes).toEqual([opposite(system)]), { timeout: 5000 })
    Appearance.setColorScheme('auto')
    await waitFor(() => expect(listener.changes).toEqual([opposite(system), system]), { timeout: 5000 })
    listener.subscription.remove()
    expect(Appearance.getColorScheme()).toBe(system)
  })
})
