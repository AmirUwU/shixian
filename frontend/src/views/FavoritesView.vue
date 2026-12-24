<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import {
  ArrowRight,
  ChefHat,
  CircleAlert,
  Clock3,
  CookingPot,
  Flame,
  Heart,
  Trash2,
  Users,
} from '@lucide/vue'
import DishArt from '../components/DishArt.vue'
import EmptyState from '../components/EmptyState.vue'
import PageHeader from '../components/PageHeader.vue'
import { favoriteApi } from '../api'
import { toast } from '../composables/toast'
import { askConfirm } from '../composables/confirm'

const items = ref([])
const loading = ref(true)
const error = ref('')
const busyId = ref(null)
let controller = null

function artClass(name) {
  return { 家常菜: 'art-home', 素菜: 'art-veg', 汤羹: 'art-soup', 凉菜: 'art-cold', 主食: 'art-staple' }[name] || 'art-home'
}

async function load() {
  controller?.abort()
  controller = new AbortController()
  loading.value = true
  error.value = ''
  try {
    items.value = (await favoriteApi.list(controller.signal)) || []
  } catch (err) {
    if (err?.name === 'AbortError' || err?.code === 'ERR_CANCELED') return
    error.value = err?.message || '收藏夹暂时打不开'
  } finally {
    loading.value = false
  }
}

async function removeFavorite(recipe) {
  if (busyId.value) return
  const ok = await askConfirm({
    title: `把「${recipe.name}」从收藏里取下？`,
    message: '只是不再放在收藏夹里，菜谱本身不会受影响，以后想找随时还能在菜谱里翻到。',
    confirmText: '取下收藏',
    cancelText: '继续留着',
  })
  if (!ok) return
  busyId.value = recipe.id
  try {
    await favoriteApi.remove(recipe.id)
    items.value = items.value.filter((item) => item.id !== recipe.id)
    toast.info(`已取下「${recipe.name}」`)
  } catch (err) {
    toast.error(err?.message || '没能取下收藏，请稍后再试')
  } finally {
    busyId.value = null
  }
}

onMounted(load)
onBeforeUnmount(() => controller?.abort())
</script>

<template>
  <div class="page favorites-page">
    <PageHeader title="我的收藏" description="把想做的、做得好吃的留在这里。下次不知道吃什么，就从这些熟悉的味道里挑一道。">
      <RouterLink to="/recipes" class="btn btn-secondary"><ChefHat :size="17" /> 去翻菜谱</RouterLink>
      <RouterLink to="/recommendations" class="btn btn-primary"><CookingPot :size="17" /> 按库存推荐</RouterLink>
    </PageHeader>

    <div v-if="loading" class="fav-grid" aria-label="正在加载收藏">
      <div v-for="n in 6" :key="n" class="skeleton fav-skeleton"></div>
    </div>

    <div v-else-if="error" class="panel load-error" role="alert">
      <CircleAlert :size="34" />
      <h3>收藏夹暂时没有打开</h3>
      <p>{{ error }}</p>
      <button type="button" class="btn btn-primary btn-sm" @click="load">再试一次</button>
    </div>

    <div v-else-if="!items.length" class="panel fav-empty">
      <EmptyState title="收藏夹还是空的" text="翻菜谱时点一下「收藏」，想把某道菜留作自己的拿手菜，这里都会替你记着。">
        <template #art><Heart :size="36" :stroke-width="1.5" /></template>
        <RouterLink to="/recipes" class="btn btn-primary">去菜谱里挑一挑</RouterLink>
        <RouterLink to="/recommendations" class="btn btn-secondary">看看今天推荐什么</RouterLink>
      </EmptyState>
    </div>

    <template v-else>
      <div class="fav-summary">
        <Heart :size="16" :fill="'currentColor'" />
        <p>已经收藏了 <strong>{{ items.length }}</strong> 道菜。想吃哪一道，就点开看做法。</p>
      </div>
      <div class="fav-grid">
        <article v-for="recipe in items" :key="recipe.id" class="fav-card panel">
          <div class="fav-art" :class="artClass(recipe.category)">
            <span class="fav-cat">{{ recipe.category }}</span>
            <button
              type="button"
              class="unfav-btn"
              :disabled="busyId === recipe.id"
              :aria-label="`取消收藏 ${recipe.name}`"
              :title="`取消收藏 ${recipe.name}`"
              @click="removeFavorite(recipe)"
            >
              <span v-if="busyId === recipe.id" class="spinner spinner-xs"></span>
              <Heart v-else :size="17" :fill="'currentColor'" />
              <span class="unfav-text">取下</span>
            </button>
            <DishArt :category="recipe.category" :name="recipe.name" />
          </div>
          <RouterLink :to="`/recipes/${recipe.id}`" class="fav-body">
            <h2>{{ recipe.name }}</h2>
            <p class="fav-desc">{{ recipe.description }}</p>
            <div class="fav-info">
              <span><Clock3 :size="14" /> {{ recipe.cookTimeMinutes }} 分钟</span>
              <span><Users :size="14" /> {{ recipe.servings }} 人份</span>
              <span><Flame :size="14" /> {{ recipe.difficulty }}</span>
            </div>
            <div class="fav-foot">
              <div class="tag-row">
                <span v-for="tag in recipe.tasteTags" :key="tag" class="tag">{{ tag }}</span>
              </div>
              <span class="go">看做法 <ArrowRight :size="15" /></span>
            </div>
          </RouterLink>
        </article>
      </div>
    </template>
  </div>
</template>

<style scoped>
.fav-empty {
  padding: 10px;
}

.fav-summary {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
  padding: 0 4px;
  color: #7b8275;
  font-size: 13px;
}

.fav-summary svg {
  color: #c96c57;
}

.fav-summary strong {
  color: var(--pine-deep);
  font-weight: 700;
}

.fav-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 21px;
}

.fav-skeleton {
  height: 365px;
  border-radius: 22px;
}

.fav-card {
  display: flex;
  flex-direction: column;
  min-width: 0;
  overflow: hidden;
  border-radius: 22px;
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
}

.fav-card:hover {
  transform: translateY(-3px);
  border-color: #d6cdb8;
  box-shadow: 0 18px 35px -22px rgba(55, 50, 35, 0.26);
}

.fav-art {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 164px;
  padding: 20px 16px 2px;
  overflow: hidden;
}

.fav-art.art-home { background: #f7e9d8; }
.fav-art.art-veg { background: #e8f0dc; }
.fav-art.art-soup { background: #f9eed5; }
.fav-art.art-cold { background: #e9f0e4; }
.fav-art.art-staple { background: #f5ead5; }

.fav-art::after {
  content: "";
  position: absolute;
  width: 180px;
  height: 180px;
  top: 55%;
  left: 50%;
  transform: translate(-50%, -50%);
  border-radius: 50%;
  border: 1px dashed rgba(99, 103, 70, 0.23);
}

.fav-art .dish-art {
  position: relative;
  z-index: 1;
  width: min(57%, 174px);
  filter: drop-shadow(0 11px 11px rgba(85, 60, 35, 0.09));
}

.fav-cat {
  position: absolute;
  z-index: 2;
  top: 13px;
  left: 14px;
  padding: 0;
  color: var(--pine-deep);
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.03em;
}

.unfav-btn {
  position: absolute;
  z-index: 2;
  top: 12px;
  right: 13px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  min-width: 33px;
  height: 32px;
  padding: 0 9px;
  border-radius: 10px;
  background: rgba(255, 253, 247, 0.9);
  color: #c36a55;
  font-size: 11px;
  font-weight: 600;
  transition: background 0.16s ease, color 0.16s ease;
}

.unfav-btn:hover:not(:disabled) {
  background: #fbe8e1;
  color: #a64e38;
}

.unfav-btn:disabled {
  opacity: 0.65;
}

.unfav-text {
  display: none;
}

.unfav-btn:hover .unfav-text,
.unfav-btn:focus-visible .unfav-text {
  display: inline;
}

.spinner-xs {
  width: 14px;
  height: 14px;
  border-width: 2px;
}

.fav-body {
  display: flex;
  flex-direction: column;
  flex: 1;
  padding: 18px 20px 17px;
  color: inherit;
}

.fav-body h2 {
  font-size: 22px;
  line-height: 1.4;
  color: var(--ink);
}

.fav-desc {
  display: -webkit-box;
  margin-top: 7px;
  overflow: hidden;
  min-height: 46px;
  color: #6c776c;
  font-size: 13px;
  line-height: 1.78;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.fav-info {
  display: flex;
  flex-wrap: wrap;
  gap: 5px 12px;
  margin-top: 12px;
  color: #778175;
  font-size: 12px;
}

.fav-info span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  white-space: nowrap;
}

.fav-info svg {
  color: var(--pine-mid);
}

.fav-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-top: auto;
  padding-top: 14px;
}

.fav-foot .tag-row {
  gap: 2px;
  overflow: hidden;
  max-height: 24px;
}

.fav-foot .tag {
  padding: 0;
  font-size: 11.5px;
}

.go {
  display: inline-flex;
  align-items: center;
  flex: none;
  gap: 3px;
  color: var(--pine);
  font-size: 12.5px;
  font-weight: 600;
}

@media (max-width: 1110px) {
  .fav-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .fav-grid {
    grid-template-columns: 1fr;
    gap: 17px;
  }
}
</style>
