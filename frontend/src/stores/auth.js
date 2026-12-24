import { reactive } from 'vue'
import { authApi } from '../api'
import { getToken, setToken } from '../api/http'

const USER_KEY = 'shixian_user'

function readUser() {
  try {
    const raw = localStorage.getItem(USER_KEY)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

const state = reactive({
  token: getToken(),
  user: readUser(),
  ready: false,
})

let pendingCheck = null

function saveSession(result) {
  state.token = result.token
  state.user = result.user
  state.ready = true
  setToken(result.token)
  localStorage.setItem(USER_KEY, JSON.stringify(result.user))
}

function clear() {
  state.token = ''
  state.user = null
  state.ready = true
  setToken('')
  localStorage.removeItem(USER_KEY)
}

function ensure() {
  if (state.ready) return Promise.resolve(state.user)
  if (!state.token) {
    state.ready = true
    return Promise.resolve(null)
  }
  if (!pendingCheck) {
    pendingCheck = authApi
      .me()
      .then((user) => {
        state.user = user
        localStorage.setItem(USER_KEY, JSON.stringify(user))
        return user
      })
      .catch(() => {
        clear()
        return null
      })
      .finally(() => {
        state.ready = true
        pendingCheck = null
      })
  }
  return pendingCheck
}

async function login(payload) {
  const result = await authApi.login(payload)
  saveSession(result)
  return result
}

async function register(payload) {
  const result = await authApi.register(payload)
  saveSession(result)
  return result
}

async function logout() {
  try {
    if (state.token) await authApi.logout()
  } catch {
    // 本地会话仍然要退出；无状态 JWT 的注销由丢弃 token 完成。
  } finally {
    clear()
  }
}

export const auth = { state, ensure, login, register, logout, clear }
