let initialized = false

/**
 * Global mouse-tracking spotlight glare for glassmorphic surfaces.
 * Uses event delegation + requestAnimationFrame for 60/120fps smoothness.
 */
export function initGlassSpotlight() {
  if (initialized || typeof window === 'undefined') return
  if (window.matchMedia?.('(prefers-reduced-motion: reduce)').matches) return
  initialized = true

  let rafId = null
  let lastEvent = null

  const TARGET_SELECTOR = '.el-card, .feature-item, .hero-card, .login-card, .pill-item'

  const update = () => {
    rafId = null
    if (!lastEvent) return

    const el = lastEvent.target?.closest?.(TARGET_SELECTOR)
    if (!el) return

    const rect = el.getBoundingClientRect()
    const x = lastEvent.clientX - rect.left
    const y = lastEvent.clientY - rect.top

    el.style.setProperty('--mx', `${x}px`)
    el.style.setProperty('--my', `${y}px`)
  }

  document.addEventListener(
    'pointermove',
    (e) => {
      if (e.pointerType !== 'mouse') return
      lastEvent = e
      if (rafId == null) {
        rafId = window.requestAnimationFrame(update)
      }
    },
    { passive: true }
  )
}
