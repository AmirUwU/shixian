import { reactive } from 'vue'
import { metaApi } from '../api'

const state = reactive({ data: null, loading: false, error: '' })
let pending = null

function load() {
  if (state.data) return Promise.resolve(state.data)
  if (pending) return pending
  state.loading = true
  state.error = ''
  pending = metaApi
    .get()
    .then((data) => {
      state.data = data
      return data
    })
    .catch((error) => {
      state.error = error?.message || '基础选项加载失败'
      throw error
    })
    .finally(() => {
      state.loading = false
      pending = null
    })
  return pending
}

export const metaStore = { state, load }
// 页面里既可能引用整个 store，也可能只关心响应式数据 meta.state，两种写法保持一致。
export const meta = metaStore
