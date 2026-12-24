import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { onUnauthorized } from './api/http'
import { auth } from './stores/auth'
import './styles/main.css'

onUnauthorized(() => {
  auth.clear()
  const current = router.currentRoute.value
  if (current.name !== 'login') {
    router.replace({ name: 'login', query: { expired: '1', redirect: current.fullPath } })
  }
})

createApp(App).use(router).mount('#app')
