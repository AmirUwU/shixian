<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { RouterLink } from 'vue-router'
import {
  ArrowRight,
  BookOpen,
  ChefHat,
  ChevronLeft,
  ChevronRight,
  CircleAlert,
  Clock3,
  CookingPot,
  Flame,
  Search,
  SlidersHorizontal,
  Users,
  X,
} from '@lucide/vue'
import DishArt from '../components/DishArt.vue'
import EmptyState from '../components/EmptyState.vue'
import PageHeader from '../components/PageHeader.vue'
import { recipeApi } from '../api'
import { metaStore } from '../stores/meta'

const PAGE_SIZE = 9

const recipes = ref([])
const total = ref(0)
const totalPages = ref(0)
const page = ref(1)
const loading = ref(true)
const error = ref('')
const keywordInput = ref('')
const filters = reactive({ keyword: '', category: '', taste: '' })
let controller = null

const meta = computed(() => metaStore.state.data)
const categories = computed(() => meta.value?.recipeCategories || [])
const tastes = computed(() => meta.value?.tasteTags || [])
const hasFilter = computed(() => !!(filters.keyword || filters.category || filters.taste))
const pages = computed(() => Array.from({ length: totalPages.value }, (_, index) => index + 1))
const resultStart = computed(() => (total.value ? (page.value - 1) * PAGE_SIZE + 1 : 0))
const resultEnd = computed(() => Math.min(page.value * PAGE_SIZE, total.value))

function artClass(name) {
  return { 家常菜: 'art-home', 素菜: 'art-veg', 汤羹: 'art-soup', 凉菜: 'art-cold', 主食: 'art-staple' }[name] || 'art-home'
}

async function load(targetPage = page.value) {
  controller?.abort()
  controller = new AbortController()
  loading.value = true
  error.value = ''
  try {
    const result = await recipeApi.list({
      keyword: filters.keyword || undefined,
      category: filters.category || undefined,
      taste: filters.taste || undefined,
      page: targetPage,
      size: PAGE_SIZE,
    }, controller.signal)
    recipes.value = result?.records || []
    total.value = result?.total || 0
    totalPages.value = result?.totalPages || 0
    page.value = result?.page || targetPage
    if (!recipes.value.length && page.value > 1 && total.value > 0) {
      await load(Math.min(page.value - 1, Math.ceil(total.value / PAGE_SIZE)))
    }
  } catch (err) {
    if (err?.name === 'AbortError' || err?.code === 'ERR_CANCELED') return
    error.value = err?.message || '菜谱暂时没有加载出来'
    recipes.value = []
    total.value = 0
    totalPages.value = 0
  } finally {
    loading.value = false
  }
}

function submitSearch() {
  filters.keyword = keywordInput.value.trim()
  load(1)
}

function pickCategory(name) {
  filters.category = filters.category === name ? '' : name
  load(1)
}

function clearFilters() {
  keywordInput.value = ''
  filters.keyword = ''
  filters.category = ''
  filters.taste = ''
  load(1)
}

onMounted(() => {
  metaStore.load().catch(() => {})
  load(1)
})
onBeforeUnmount(() => controller?.abort())
</script>

<template>
  <div class="page recipes-page">
    <PageHeader title="菜谱" description="从家常小炒到一碗热汤，翻一翻现在手边的锅灶能做什么。也可以交给拾鲜，按库存替你排。">
      <RouterLink to="/recommendations" class="btn btn-primary"><CookingPot :size="17" /> 按库存推荐</RouterLink>
    </PageHeader>

    <section class="recipe-toolbar panel" aria-label="筛选菜谱">
      <form class="search-row" role="search" @submit.prevent="submitSearch">
        <label class="search-box">
          <Search :size="18" />
          <span class="sr-only">搜索菜名</span>
          <input v-model="keywordInput" type="search" maxlength="40" placeholder="搜菜名，例如：番茄、西兰花" autocomplete="off" />
          <button v-if="keywordInput" type="button" class="search-clear" aria-label="清空搜索词" @click="keywordInput = ''"><X :size="15" /></button>
        </label>
        <button type="submit" class="btn btn-primary">找菜谱</button>
      </form>

      <div class="filter-row">
        <div class="category-tabs" role="group" aria-label="菜式分类">
          <button type="button" class="filter-pill" :class="{ active: !filters.category }" @click="filters.category = ''; load(1)">全部</button>
          <button v-for="name in categories" :key="name" type="button" class="filter-pill" :class="{ active: filters.category === name }" @click="pickCategory(name)">{{ name }}</button>
        </div>
        <label class="taste-select">
          <SlidersHorizontal :size="15" />
          <span class="sr-only">口味</span>
          <select v-model="filters.taste" class="select" aria-label="按口味筛选" @change="load(1)">
            <option value="">全部口味</option>
            <option v-for="taste in tastes" :key="taste" :value="taste">{{ taste }}</option>
          </select>
        </label>
        <button v-if="hasFilter" type="button" class="btn btn-ghost btn-sm clear-btn" @click="clearFilters"><X :size="14" /> 清空条件</button>
      </div>
    </section>

    <div class="result-bar">
      <p v-if="loading">正在翻菜谱…</p>
      <p v-else-if="total"><BookOpen :size="15" /> 共找到 <strong>{{ total }}</strong> 道菜<span v-if="totalPages > 1">，当前第 {{ resultStart }}–{{ resultEnd }} 道</span></p>
      <p v-else>还没有符合条件的菜谱</p>
      <span v-if="filters.keyword" class="active-filter">菜名含「{{ filters.keyword }}」</span>
      <span v-if="filters.category" class="active-filter">{{ filters.category }}</span>
      <span v-if="filters.taste" class="active-filter">{{ filters.taste }}口味</span>
    </div>

    <div v-if="loading" class="recipe-grid" aria-label="正在加载菜谱">
      <div v-for="n in 6" :key="n" class="skeleton recipe-skeleton"></div>
    </div>

    <div v-else-if="error" class="panel load-error" role="alert">
      <CircleAlert :size="34" />
      <h3>菜谱没翻出来</h3>
      <p>{{ error }}</p>
      <button type="button" class="btn btn-primary btn-sm" @click="load(page)">再试一次</button>
    </div>

    <div v-else-if="!recipes.length" class="panel empty-panel">
      <EmptyState :title="hasFilter ? '按这个条件没找到菜谱' : '菜谱还在整理中'" :text="hasFilter ? '菜谱搜索只认菜名，试试少输几个字，或者放宽分类和口味。' : '过一会儿再来看看，或者先去记录冰箱里的食材。'">
        <template #art><ChefHat :size="36" :stroke-width="1.5" /></template>
        <button v-if="hasFilter" type="button" class="btn btn-primary" @click="clearFilters"><X :size="16" /> 清空筛选条件</button>
        <RouterLink v-else to="/fridge" class="btn btn-primary">去记录食材</RouterLink>
      </EmptyState>
    </div>

    <template v-else>
      <div class="recipe-grid">
        <RouterLink v-for="recipe in recipes" :key="recipe.id" :to="`/recipes/${recipe.id}`" class="recipe-card panel">
          <div class="recipe-art" :class="artClass(recipe.category)">
            <span class="recipe-cat">{{ recipe.category }}</span>
            <DishArt :category="recipe.category" :name="recipe.name" />
          </div>
          <div class="recipe-body">
            <h2>{{ recipe.name }}</h2>
            <p class="recipe-desc">{{ recipe.description }}</p>
            <div class="recipe-info">
              <span><Clock3 :size="14" /> {{ recipe.cookTimeMinutes }} 分钟</span>
              <span><Users :size="14" /> {{ recipe.servings }} 人份</span>
              <span><Flame :size="14" /> {{ recipe.difficulty }}</span>
            </div>
            <div class="recipe-foot">
              <div class="tag-row">
                <span v-for="tag in recipe.tasteTags" :key="tag" class="tag">{{ tag }}</span>
              </div>
              <span class="go">看做法 <ArrowRight :size="15" /></span>
            </div>
          </div>
        </RouterLink>
      </div>

      <nav v-if="totalPages > 1" class="pagination" aria-label="菜谱翻页">
        <button type="button" class="page-btn" :disabled="page <= 1 || loading" aria-label="上一页" @click="load(page - 1)"><ChevronLeft :size="18" /></button>
        <button v-for="n in pages" :key="n" type="button" class="page-btn num" :class="{ active: n === page }" :aria-current="n === page ? 'page' : undefined" @click="load(n)">{{ n }}</button>
        <button type="button" class="page-btn" :disabled="page >= totalPages || loading" aria-label="下一页" @click="load(page + 1)"><ChevronRight :size="18" /></button>
      </nav>
    </template>
  </div>
</template>

<style scoped>
.recipe-toolbar {
  padding: 17px 19px;
  margin-bottom: 18px;
}

.search-row {
  display: flex;
  align-items: center;
  gap: 9px;
}

.search-box {
  display: flex;
  align-items: center;
  flex: 1;
  gap: 8px;
  height: 44px;
  padding: 0 12px;
  border: 1px solid var(--line-strong);
  border-radius: 11px;
  background: #fffdf9;
  color: #8e9485;
  transition: border-color 0.16s ease, box-shadow 0.16s ease;
}

.search-box:focus-within {
  border-color: var(--pine-mid);
  box-shadow: 0 0 0 3px rgba(47, 93, 70, 0.12);
  background: #fff;
}

.search-box input {
  flex: 1;
  min-width: 0;
  border: 0;
  outline: none;
  background: transparent;
  color: var(--ink);
  font-size: 14px;
}

.search-box input::placeholder {
  color: #a9a997;
}

.search-box input::-webkit-search-cancel-button {
  display: none;
}

.search-clear {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 7px;
  color: #8e9485;
}

.search-clear:hover {
  background: #f0ece2;
  color: var(--ink);
}

.filter-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 11px;
  margin-top: 14px;
  padding-top: 14px;
  border-top: 1px dashed var(--line);
}

.category-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 3px;
}

.filter-pill {
  min-height: 32px;
  padding: 0 13px;
  border-radius: 9px;
  color: #73796c;
  font-size: 12.5px;
  font-weight: 500;
  transition: background 0.16s ease, color 0.16s ease;
}

.filter-pill:hover {
  background: #f3eee1;
  color: var(--pine-deep);
}

.filter-pill.active {
  background: var(--pine-soft);
  color: var(--pine-deep);
  font-weight: 600;
}

.taste-select {
  position: relative;
  display: inline-flex;
  align-items: center;
  margin-left: auto;
  gap: 6px;
  color: #7a8377;
}

.taste-select .select {
  width: 116px;
  height: 34px;
  padding-left: 11px;
  border-radius: 9px;
  font-size: 12.5px;
}

.clear-btn {
  color: var(--muted);
  font-weight: 500;
}

.result-bar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  min-height: 30px;
  margin-bottom: 14px;
  color: var(--muted);
  font-size: 12.5px;
}

.result-bar p {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.result-bar strong {
  color: var(--pine-deep);
  font-weight: 700;
}

.active-filter {
  padding: 2px 8px;
  border-radius: 6px;
  background: var(--orange-soft);
  color: var(--orange-deep);
  font-size: 11.5px;
}

.recipe-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 21px;
}

.recipe-skeleton {
  height: 387px;
  border-radius: 22px;
}

.empty-panel {
  padding: 12px;
}

.recipe-card {
  display: flex;
  flex-direction: column;
  min-width: 0;
  overflow: hidden;
  border-radius: 22px;
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
}

.recipe-card:hover {
  transform: translateY(-3px);
  border-color: #d6cdb8;
  box-shadow: 0 18px 35px -22px rgba(55, 50, 35, 0.26);
}

.recipe-art {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 188px;
  padding: 18px 16px 0;
  overflow: hidden;
}

.recipe-art.art-home { background: #f7e9d8; }
.recipe-art.art-veg { background: #e8f0dc; }
.recipe-art.art-soup { background: #f9eed5; }
.recipe-art.art-cold { background: #e9f0e4; }
.recipe-art.art-staple { background: #f5ead5; }

.recipe-art::after {
  content: "";
  position: absolute;
  width: 210px;
  height: 210px;
  top: 53%;
  left: 50%;
  transform: translate(-50%, -50%);
  border-radius: 50%;
  border: 1px dashed rgba(99, 103, 70, 0.23);
}

.recipe-art .dish-art {
  position: relative;
  z-index: 1;
  width: min(62%, 190px);
  filter: drop-shadow(0 12px 12px rgba(85, 60, 35, 0.09));
  transition: transform 0.25s ease;
}

.recipe-card:hover .dish-art {
  transform: scale(1.035) rotate(-1deg);
}

.recipe-cat {
  position: absolute;
  z-index: 2;
  top: 14px;
  left: 15px;
  padding: 0;
  color: var(--pine-deep);
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.03em;
}

.recipe-body {
  display: flex;
  flex-direction: column;
  flex: 1;
  padding: 19px 20px 18px;
}

.recipe-body h2 {
  font-size: 22px;
  line-height: 1.4;
  color: var(--ink);
}

.recipe-desc {
  display: -webkit-box;
  margin-top: 7px;
  overflow: hidden;
  color: #6c776c;
  font-size: 13px;
  line-height: 1.78;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  min-height: 46px;
}

.recipe-info {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 5px 12px;
  margin-top: 13px;
  color: #778175;
  font-size: 12px;
}

.recipe-info span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  white-space: nowrap;
}

.recipe-info svg {
  color: var(--pine-mid);
}

.recipe-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-top: auto;
  padding-top: 15px;
}

.recipe-foot .tag-row {
  gap: 2px;
  overflow: hidden;
  max-height: 24px;
}

.recipe-foot .tag {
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

.go svg {
  transition: transform 0.18s ease;
}

.recipe-card:hover .go svg {
  transform: translateX(3px);
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 6px;
  margin-top: 28px;
}

.page-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: var(--card);
  color: var(--ink-soft);
  font-size: 13px;
  transition: background 0.16s ease, color 0.16s ease, border-color 0.16s ease;
}

.page-btn:hover:not(:disabled) {
  border-color: var(--pine-mid);
  color: var(--pine);
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.page-btn.active {
  border-color: var(--pine);
  background: var(--pine);
  color: #fffaf0;
  font-weight: 600;
}

@media (max-width: 1110px) {
  .recipe-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .taste-select {
    margin-left: 0;
  }

  .recipe-grid {
    grid-template-columns: 1fr;
    gap: 18px;
  }
}

@media (max-width: 560px) {
  .recipe-toolbar {
    padding: 14px;
  }

  .search-row .btn {
    padding: 0 13px;
  }

  .category-tabs {
    flex-wrap: nowrap;
    width: 100%;
    overflow-x: auto;
    padding-bottom: 2px;
    scrollbar-width: none;
    -ms-overflow-style: none;
  }

  .category-tabs::-webkit-scrollbar {
    display: none;
  }

  .filter-pill {
    flex: none;
  }

  .taste-select {
    flex: 1;
  }

  .taste-select .select {
    flex: 1;
    width: auto;
  }
}
</style>
