<script setup>
import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { RouterLink, RouterView, useRoute, useRouter } from 'vue-router'
import {
  BookOpen,
  CookingPot,
  Heart,
  LayoutDashboard,
  LibraryBig,
  LogOut,
  Menu,
  Refrigerator,
  ShoppingBasket,
  SlidersHorizontal,
  X,
} from '@lucide/vue'
import BrandMark from './BrandMark.vue'
import { auth } from '../stores/auth'
import { toast } from '../composables/toast'
import { askConfirm } from '../composables/confirm'

const route = useRoute()
const router = useRouter()
const drawerOpen = ref(false)

const mealLinks = [
  { to: '/dashboard', label: '工作台', icon: LayoutDashboard },
  { to: '/fridge', label: '冰箱库存', icon: Refrigerator },
  { to: '/recommendations', label: '配菜推荐', icon: CookingPot },
  { to: '/recipes', label: '菜谱', icon: BookOpen },
]
const mineLinks = [
  { to: '/shopping', label: '购物清单', icon: ShoppingBasket },
  { to: '/favorites', label: '我的收藏', icon: Heart },
  { to: '/ingredients', label: '食材库', icon: LibraryBig },
  { to: '/preferences', label: '口味与忌口', icon: SlidersHorizontal },
]
const mobileLinks = mealLinks

const nickname = computed(() => auth.state.user?.nickname || auth.state.user?.username || '朋友')
const avatarChar = computed(() => nickname.value.trim().slice(0, 1) || '拾')
const personalActive = computed(() => mineLinks.some((item) => route.path.startsWith(item.to)))

watch(
  () => route.fullPath,
  () => {
    drawerOpen.value = false
  },
)

watch(drawerOpen, (open) => {
  if (open) document.body.classList.add('drawer-open')
  else document.body.classList.remove('drawer-open')
})
onBeforeUnmount(() => document.body.classList.remove('drawer-open'))

async function handleLogout() {
  const ok = await askConfirm({
    title: '要退出登录吗？',
    message: '退出后需要重新输入账号和密码。你的库存、收藏和清单都会好好留在账号里。',
    confirmText: '退出登录',
    cancelText: '继续待着',
  })
  if (!ok) return
  await auth.logout()
  toast.info('已退出登录')
  router.replace({ name: 'login' })
}
</script>

<template>
  <div class="app-shell">
    <div v-if="drawerOpen" class="drawer-scrim" aria-hidden="true" @click="drawerOpen = false"></div>
    <aside class="sidebar" :class="{ 'is-open': drawerOpen }" aria-label="侧边导航">
      <div class="sidebar-brand-row">
        <RouterLink to="/dashboard" class="brand-link" aria-label="拾鲜工作台">
          <BrandMark :size="42" />
          <span class="brand-words">
            <span class="brand-name">拾鲜</span>
            <span class="brand-note">把冰箱，做成餐桌</span>
          </span>
        </RouterLink>
        <button type="button" class="icon-btn drawer-close" aria-label="关闭导航" @click="drawerOpen = false">
          <X :size="20" />
        </button>
      </div>

      <nav class="side-nav">
        <div class="nav-group">
          <p class="nav-label">一日三餐</p>
          <RouterLink v-for="item in mealLinks" :key="item.to" :to="item.to" class="nav-link">
            <component :is="item.icon" :size="19" :stroke-width="1.8" />
            <span>{{ item.label }}</span>
          </RouterLink>
        </div>
        <div class="nav-group">
          <p class="nav-label">我的厨房</p>
          <RouterLink v-for="item in mineLinks" :key="item.to" :to="item.to" class="nav-link">
            <component :is="item.icon" :size="19" :stroke-width="1.8" />
            <span>{{ item.label }}</span>
          </RouterLink>
        </div>
      </nav>

      <div class="sidebar-foot">
        <RouterLink to="/preferences" class="profile-card" aria-label="查看口味与忌口">
          <span class="avatar">{{ avatarChar }}</span>
          <span class="profile-words">
            <strong>{{ nickname }}</strong>
            <small>口味与忌口</small>
          </span>
        </RouterLink>
        <button type="button" class="logout-link" @click="handleLogout">
          <LogOut :size="16" />
          <span>退出登录</span>
        </button>
      </div>
    </aside>

    <div class="app-frame">
      <header class="mobile-bar">
        <RouterLink to="/dashboard" class="brand-link" aria-label="拾鲜工作台">
          <BrandMark :size="34" />
          <span class="brand-name">拾鲜</span>
        </RouterLink>
        <button type="button" class="icon-btn mobile-menu-btn" aria-label="打开导航" @click="drawerOpen = true">
          <Menu :size="22" />
        </button>
      </header>

      <main class="app-main">
        <RouterView />
      </main>

      <nav class="mobile-dock" aria-label="底部导航">
        <RouterLink v-for="item in mobileLinks" :key="item.to" :to="item.to" class="dock-link">
          <component :is="item.icon" :size="21" :stroke-width="1.8" />
          <span>{{ item.label }}</span>
        </RouterLink>
        <button type="button" class="dock-link" :class="{ 'is-active': personalActive }" @click="drawerOpen = true">
          <span class="dock-avatar">{{ avatarChar }}</span>
          <span>我的</span>
        </button>
      </nav>
    </div>
  </div>
</template>
