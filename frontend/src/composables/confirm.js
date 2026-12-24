import { reactive } from 'vue'

export const confirmState = reactive({
  open: false,
  title: '',
  message: '',
  detail: '',
  confirmText: '确认',
  cancelText: '再想想',
  tone: 'default',
  busy: false,
  action: null,
})

export function askConfirm(options = {}) {
  return new Promise((resolve) => {
    Object.assign(confirmState, {
      open: true,
      title: options.title || '确认这项操作？',
      message: options.message || '',
      detail: options.detail || '',
      confirmText: options.confirmText || '确认',
      cancelText: options.cancelText || '再想想',
      tone: options.tone || 'default',
      busy: false,
      action: resolve,
    })
  })
}

export function settleConfirm(value) {
  if (!confirmState.open) return
  const resolve = confirmState.action
  confirmState.open = false
  confirmState.action = null
  resolve?.(value)
}
