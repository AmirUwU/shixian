import { reactive } from 'vue'

export const toastState = reactive({ items: [] })
let seed = 0

function dismiss(id) {
  const index = toastState.items.findIndex((item) => item.id === id)
  if (index >= 0) toastState.items.splice(index, 1)
}

function push(message, type = 'success', duration = 3800) {
  if (!message) return
  const id = ++seed
  // 相同内容连续出现时只保留最新一条，避免重复点击叠成一列。
  const duplicate = toastState.items.find((item) => item.message === message && item.type === type)
  if (duplicate) dismiss(duplicate.id)
  toastState.items.push({ id, message, type })
  if (toastState.items.length > 4) toastState.items.shift()
  window.setTimeout(() => dismiss(id), duration)
}

export const toast = {
  success: (message) => push(message, 'success'),
  error: (message) => push(message, 'error', 4600),
  info: (message) => push(message, 'info'),
  dismiss,
}
