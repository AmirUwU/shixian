const TOKEN_KEY = 'shixian_token'

let unauthorizedHandler = null

export class ApiError extends Error {
  constructor(message, status = 0, code = -1, data = null) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.code = code
    this.data = data
  }
}

export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function setToken(token) {
  if (token) localStorage.setItem(TOKEN_KEY, token)
  else localStorage.removeItem(TOKEN_KEY)
}

export function onUnauthorized(handler) {
  unauthorizedHandler = handler
}

function buildQuery(query) {
  if (!query) return ''
  const params = new URLSearchParams()
  Object.entries(query).forEach(([key, value]) => {
    if (value === undefined || value === null || value === '') return
    params.append(key, String(value))
  })
  const text = params.toString()
  return text ? `?${text}` : ''
}

const FALLBACK_MESSAGES = {
  400: '提交的内容有误，请检查后再试。',
  401: '登录已失效，请重新登录。',
  403: '这项内容不属于你的账号，无法操作。',
  404: '没有找到这项内容。',
  409: '当前操作与已有数据冲突，请刷新后再试。',
  500: '服务开小差了，请稍后再试。',
}

export async function request(path, options = {}) {
  const { method = 'GET', body, query, auth = true, signal } = options
  const headers = { Accept: 'application/json' }
  if (body !== undefined) headers['Content-Type'] = 'application/json'

  const token = getToken()
  if (auth && token) headers.Authorization = `Bearer ${token}`

  let response
  try {
    response = await fetch(`/api${path}${buildQuery(query)}`, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
      signal,
    })
  } catch (error) {
    if (error?.name === 'AbortError') throw error
    throw new ApiError('暂时连不上服务，请确认后端已经启动，再试一次。', 0, -1)
  }

  const text = await response.text()
  let payload = null
  if (text) {
    try {
      payload = JSON.parse(text)
    } catch {
      payload = null
    }
  }

  const ok = response.ok && payload && payload.code === 0
  if (!ok) {
    const message = payload?.message || FALLBACK_MESSAGES[response.status] || '操作没有完成，请稍后再试。'
    const error = new ApiError(message, response.status, payload?.code ?? response.status, payload?.data ?? null)
    if (response.status === 401 && auth && !path.startsWith('/auth/login') && !path.startsWith('/auth/register')) {
      unauthorizedHandler?.()
    }
    throw error
  }
  return payload.data
}

export const http = {
  get: (path, options) => request(path, { ...options, method: 'GET' }),
  post: (path, body, options) => request(path, { ...options, method: 'POST', body }),
  put: (path, body, options) => request(path, { ...options, method: 'PUT', body }),
  patch: (path, body, options) => request(path, { ...options, method: 'PATCH', body }),
  delete: (path, options) => request(path, { ...options, method: 'DELETE' }),
}
