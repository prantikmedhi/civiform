import {afterEach, beforeEach, describe, expect, it, vi} from 'vitest'
import {ToastController} from '@/toast'

describe('ToastController', () => {
  beforeEach(() => {
    document.body.innerHTML = ''
    Object.defineProperty(window, 'localStorage', {
      value: {
        getItem: vi.fn(() => null),
        setItem: vi.fn(),
        removeItem: vi.fn(),
      },
      configurable: true,
    })
  })

  afterEach(() => {
    document.body.innerHTML = ''
  })

  it('lets long toast text wrap instead of overflowing', () => {
    new ToastController()

    ToastController.showToastMessage({
      id: 'toast-id',
      canDismiss: true,
      canIgnore: false,
      content: 'averylongunbrokenstringthatshouldwrapinstead',
      condOnStorageKey: null,
      duration: 0,
      type: 'success',
    })

    const toast = document.getElementById('toast-id')
    expect(toast).not.toBeNull()
    const content = toast?.querySelector('span')
    expect(content).not.toBeNull()
    expect(content?.classList.contains('min-w-0')).toBe(true)
    expect(content?.classList.contains('flex-1')).toBe(true)
    expect(content?.classList.contains('break-words')).toBe(true)
  })
})
