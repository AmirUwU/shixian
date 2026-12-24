import { createRouter, createWebHistory } from 'vue-router'
import { auth } from '../stores/auth'
import AppShell from '../components/AppShell.vue'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/LoginView.vue'),
    meta: { guest: true, title: '登录' },
  },
  {
    path: '/',
    component: AppShell,
    meta: { requiresAuth: true },
    children: [
      { path: '', redirect: '/dashboard' },
      {
        path: 'dashboard',
        name: 'dashboard',
        component: () => import('../views/DashboardView.vue'),
        meta: { title: '工作台' },
      },
      {
        path: 'fridge',
        name: 'fridge',
        component: () => import('../views/FridgeView.vue'),
        meta: { title: '冰箱库存' },
      },
      {
        path: 'recommendations',
        name: 'recommendations',
        component: () => import('../views/RecommendationsView.vue'),
        meta: { title: '配菜推荐' },
      },
      {
        path: 'recipes',
        name: 'recipes',
        component: () => import('../views/RecipesView.vue'),
        meta: { title: '菜谱' },
      },
      {
        path: 'recipes/:id(\\d+)',
        name: 'recipe-detail',
        component: () => import('../views/RecipeDetailView.vue'),
        meta: { title: '菜谱详情' },
      },
      {
        path: 'favorites',
        name: 'favorites',
        component: () => import('../views/FavoritesView.vue'),
        meta: { title: '我的收藏' },
      },
      {
        path: 'shopping',
        name: 'shopping',
        component: () => import('../views/ShoppingView.vue'),
        meta: { title: '购物清单' },
      },
      {
        path: 'ingredients',
        name: 'ingredients',
        component: () => import('../views/IngredientsView.vue'),
        meta: { title: '食材库' },
      },
      {
        path: 'preferences',
        name: 'preferences',
        component: () => import('../views/PreferencesView.vue'),
        meta: { title: '口味与忌口' },
      },
      {
        path: ':pathMatch(.*)*',
        name: 'not-found',
        component: () => import('../views/NotFoundView.vue'),
        meta: { title: '页面走丢了' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    return { top: 0 }
  },
})

router.beforeEach(async (to) => {
  const user = await auth.ensure()
  if (to.meta.requiresAuth && !user) {
    return {
      name: 'login',
      query: { redirect: to.fullPath === '/dashboard' ? undefined : to.fullPath },
    }
  }
  if (to.meta.guest && user) {
    return { name: 'dashboard' }
  }
  return true
})

router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} · 拾鲜` : '拾鲜 · 今天吃什么，先看冰箱'
})

export default router
