<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import {
  ArrowRight,
  ChefHat,
  CircleAlert,
  CircleCheck,
  Clock3,
  CookingPot,
  Flame,
  Info,
  ListPlus,
  Plus,
  RefreshCw,
  RotateCcw,
  SlidersHorizontal,
  Users,
} from '@lucide/vue'
import DishArt from '../components/DishArt.vue'
import EmptyState from '../components/EmptyState.vue'
import PageHeader from '../components/PageHeader.vue'
import { recommendationApi, shoppingApi } from '../api'
import { meta } from '../stores/meta'
import { toast } from '../composables/toast'
import { formatQty } from '../utils/format'

const items = ref([])
const message = ref('')
const loading = ref(true)
const error = ref('')
const limit = ref(12)
const category = ref('')
const completeOnly = ref(false)
const addingId = ref(null)
let controller = null

const categories = computed(() => ['全部', ...(meta.state.data?.recipeCategories || [])])
const categoriesWithItems = computed(() => {
  const present = new Set(items.value.map((item) => item.category))
  return categories.value.filter((name) => name === '全部' || present.has(name))
})
const completeCount = computed(() => items.value.filter((item) => isComplete(item)).length)
const filtered = computed(() => items.value.filter((item) => {
  if (category.value && item.category !== category.value) return false
  if (completeOnly.value && !isComplete(item)) return false
  return true
}))
const hasFilter = computed(() => !!category.value || completeOnly.value)
const hasMore = computed(() => items.value.length >= limit.value && limit.value < 20)

function isComplete(item) {
  return (item.ingredients || []).every((use) => Number(use.shortageAmount) <= 0)
}

function artClass(name) {
  return { 家常菜: 'art-home', 素菜: 'art-veg', 汤羹: 'art-soup', 凉菜: 'art-cold', 主食: 'art-staple' }[name] || 'art-home'
}

function scoreText(value) {
  return formatQty(Number(value || 0))
}

function barWidth(value, max) {
  const pct = Math.max(0, Math.min(100, (Number(value || 0) / max) * 100))
  return `${pct}%`
}

async function load() {
  controller?.abort()
  controller = new AbortController()
  loading.value = true
  error.value = ''
  try {
    const result = await recommendationApi.list(limit.value, controller.signal)
    items.value = result?.items || []
    message.value = result?.message || ''
  } catch (err) {
    if (err?.name === 'AbortError' || err?.code === 'ERR_CANCELED') return
    error.value = err?.message || '推荐引擎暂时没有回应'
  } finally {
    loading.value = false
  }
}

async function refresh() {
  if (loading.value) return
  await load()
  if (!error.value) toast.success('已经按最新库存重新算过一遍')
}

async function loadMore() {
  limit.value = 20
  await load()
}

async function addMissing(item) {
  if (addingId.value) return
  addingId.value = item.recipeId
  try {
    const result = await shoppingApi.addFromRecipe(item.recipeId)
    toast.success(result?.message || `已将「${item.name}」缺少的食材记入购物清单`)
  } catch (err) {
    toast.error(err?.message || '没能记入购物清单，请稍后再试')
  } finally {
    addingId.value = null
  }
}

function resetFilters() {
  category.value = ''
  completeOnly.value = false
}

onMounted(load)
onBeforeUnmount(() => controller?.abort())
</script>

<template>
  <div class="page rec-page">
    <PageHeader title="配菜推荐" description="不用猜今天吃什么。拾鲜把现有库存、临期食材和你的口味放在一起算，每一分都有来由。">
      <RouterLink to="/preferences" class="btn btn-secondary"><SlidersHorizontal :size="17" /><span>调整口味与忌口</span></RouterLink>
      <button type="button" class="btn btn-primary" :disabled="loading" @click="refresh">
        <span v-if="loading && items.length" class="spinner"></span>
        <RefreshCw v-else :size="17" />
        <span>重新算一遍</span>
      </button>
    </PageHeader>

    <div v-if="loading && !items.length" class="rec-skeleton-grid" aria-label="正在计算推荐">
      <div class="skeleton sk-rec-feature"></div>
      <div class="skeleton sk-rec-card"></div>
      <div class="skeleton sk-rec-card"></div>
    </div>

    <div v-else-if="error && !items.length" class="panel load-error" role="alert">
      <CircleAlert :size="34" />
      <h3>今天的主意还没算出来</h3>
      <p>{{ error }}</p>
      <button type="button" class="btn btn-primary btn-sm" @click="load">再试一次</button>
    </div>

    <template v-else>
      <div v-if="error" class="form-error refresh-error" role="alert">
        <CircleAlert :size="16" /><span>{{ error }}</span>
        <button type="button" class="btn-link" @click="load">重新加载</button>
      </div>

      <section v-if="items.length" class="rec-summary panel" aria-label="推荐计算说明">
        <div class="summary-main">
          <span class="summary-icon"><CookingPot :size="23" /></span>
          <div>
            <h2>{{ message || `已为你推荐 ${items.length} 道菜。` }}</h2>
            <p>其中 <strong>{{ completeCount }}</strong> 道所需食材已经备齐，可以直接开做。</p>
          </div>
        </div>
        <div class="score-legend">
          <div class="legend-row">
            <span class="legend-item"><i class="dot dot-ing"></i>库存契合 <b>60 分</b></span>
            <span class="legend-item"><i class="dot dot-exp"></i>临期优先 <b>20 分</b></span>
            <span class="legend-item"><i class="dot dot-taste"></i>口味偏好 <b>20 分</b></span>
          </div>
          <p><Info :size="13" /> 已过期食材不参与匹配；忌口食材所在的菜会被直接排除。</p>
        </div>
      </section>

      <div v-if="!items.length" class="panel rec-empty-wrap">
        <EmptyState :title="message || '暂时没有可以推荐的菜'" :text="message?.includes('忌口') ? '可以去「口味与忌口」里检查一下避开的食材，再回来看看。' : '先往冰箱里记一些还没过期的食材，拾鲜才好替你出主意。'">
          <template #art><CookingPot :size="36" :stroke-width="1.5" /></template>
          <RouterLink v-if="message?.includes('忌口')" to="/preferences" class="btn btn-primary"><SlidersHorizontal :size="17" /> 检查口味与忌口</RouterLink>
          <RouterLink v-else :to="{ path: '/fridge', query: { add: '1' } }" class="btn btn-primary"><Plus :size="17" /> 去记录食材</RouterLink>
          <RouterLink to="/recipes" class="btn btn-secondary">先自己翻翻菜谱</RouterLink>
        </EmptyState>
      </div>

      <template v-else>
        <div class="rec-tools">
          <div class="category-pills" role="group" aria-label="按菜式筛选推荐">
            <button
              v-for="name in categoriesWithItems"
              :key="name"
              type="button"
              class="category-pill"
              :class="{ active: (name === '全部' && !category) || category === name }"
              @click="category = name === '全部' ? '' : name"
            >{{ name }}</button>
          </div>
          <button type="button" class="complete-toggle" :class="{ active: completeOnly }" :aria-pressed="completeOnly" @click="completeOnly = !completeOnly">
            <span class="toggle-mark"><CircleCheck :size="15" /></span>
            <span>只看食材齐全的</span>
            <small class="num">{{ completeCount }}</small>
          </button>
          <button v-if="hasFilter" type="button" class="btn btn-ghost btn-sm" @click="resetFilters"><RotateCcw :size="14" /> 清空筛选</button>
        </div>

        <div v-if="!filtered.length" class="panel">
          <EmptyState compact title="这个条件下暂时没有合适的菜" text="换个菜式，或者暂时关掉「只看食材齐全的」，看看差一点就能做成的菜。">
            <template #art><ChefHat :size="28" :stroke-width="1.5" /></template>
            <button type="button" class="btn btn-secondary btn-sm" @click="resetFilters">看全部推荐</button>
          </EmptyState>
        </div>

        <div v-else class="rec-grid">
          <article v-for="(item, index) in filtered" :key="item.recipeId" class="rec-card panel" :class="{ 'rec-featured': index === 0 }">
            <div class="rec-art" :class="artClass(item.category)">
              <div class="rec-art-top">
                <span class="art-category">{{ item.category }}</span>
              </div>
              <DishArt :category="item.category" :name="item.name" />
              <div class="rec-score">
                <span>匹配分</span>
                <strong class="num">{{ scoreText(item.totalScore) }}</strong>
                <small>/ 100</small>
              </div>
            </div>

            <div class="rec-body">
              <div class="rec-title-row">
                <h2>{{ item.name }}</h2>
                <span v-if="isComplete(item)" class="ready-flag"><CircleCheck :size="15" /> 食材齐全</span>
                <span v-else class="almost-flag">差一点就能做</span>
              </div>
              <div class="rec-meta">
                <span><Clock3 :size="14" /> {{ item.cookTimeMinutes }} 分钟</span>
                <span><Users :size="14" /> {{ item.servings }} 人份</span>
                <span><Flame :size="14" /> 难度 {{ item.difficulty }}</span>
                <span v-for="tag in item.tasteTags" :key="tag" class="meta-tag">{{ tag }}</span>
              </div>
              <p class="rec-desc">{{ item.description }}</p>

              <div class="rec-reasons">
                <p class="block-label">推荐理由</p>
                <ul>
                  <li v-for="reason in item.reasons" :key="reason">{{ reason }}</li>
                </ul>
              </div>

              <div class="score-breakdown" aria-label="匹配分明细">
                <div class="score-line">
                  <span class="score-name"><i class="dot dot-ing"></i>库存契合</span>
                  <span class="score-track"><span class="score-fill fill-ing" :style="{ width: barWidth(item.scoreDetail?.ingredient, 60) }"></span></span>
                  <strong class="num">{{ scoreText(item.scoreDetail?.ingredient) }}<small> / 60</small></strong>
                </div>
                <div class="score-line">
                  <span class="score-name"><i class="dot dot-exp"></i>临期优先</span>
                  <span class="score-track"><span class="score-fill fill-exp" :style="{ width: barWidth(item.scoreDetail?.expiring, 20) }"></span></span>
                  <strong class="num">{{ scoreText(item.scoreDetail?.expiring) }}<small> / 20</small></strong>
                </div>
                <div class="score-line">
                  <span class="score-name"><i class="dot dot-taste"></i>口味偏好</span>
                  <span class="score-track"><span class="score-fill fill-taste" :style="{ width: barWidth(item.scoreDetail?.taste, 20) }"></span></span>
                  <strong class="num">{{ scoreText(item.scoreDetail?.taste) }}<small> / 20</small></strong>
                </div>
              </div>

              <div class="ing-section">
                <p class="block-label">食材准备 <small>实心为备齐，橙色为还缺</small></p>
                <div class="ing-chips">
                  <span
                    v-for="use in item.ingredients"
                    :key="use.ingredientId"
                    class="ing-chip"
                    :class="{ missing: Number(use.shortageAmount) > 0, main: use.main }"
                    :title="`${use.name}：需要 ${formatQty(Number(use.requiredAmount))}${use.unit}，现有 ${formatQty(Number(use.availableAmount))}${use.unit}`"
                  >
                    <CircleCheck v-if="Number(use.shortageAmount) <= 0" :size="13" />
                    <Plus v-else :size="13" />
                    <span>{{ use.name }}</span>
                    <small v-if="Number(use.shortageAmount) > 0">缺 {{ formatQty(Number(use.shortageAmount)) }}{{ use.unit }}</small>
                    <small v-else>{{ use.main ? '主料' : '已备齐' }}</small>
                  </span>
                </div>
              </div>

              <div class="rec-actions">
                <RouterLink :to="`/recipes/${item.recipeId}`" class="btn" :class="index === 0 ? 'btn-primary' : 'btn-soft'">
                  <span>看做法</span><ArrowRight :size="16" />
                </RouterLink>
                <button v-if="!isComplete(item)" type="button" class="btn btn-secondary" :disabled="addingId === item.recipeId" @click="addMissing(item)">
                  <span v-if="addingId === item.recipeId" class="spinner spinner-inline"></span>
                  <ListPlus v-else :size="16" />
                  <span>{{ addingId === item.recipeId ? '正在记下…' : '把缺料加入清单' }}</span>
                </button>
              </div>
            </div>
          </article>
        </div>

        <div v-if="hasMore && !hasFilter" class="rec-more">
          <button type="button" class="btn btn-secondary" :disabled="loading" @click="loadMore">
            <span v-if="loading" class="spinner spinner-inline"></span>
            <span>{{ loading ? '正在多算几道…' : '再多看几道' }}</span>
          </button>
        </div>
        <p v-else-if="!hasFilter" class="rec-end">共 {{ items.length }} 道菜谱参与排序，以上就是现在的全部推荐。</p>
      </template>
    </template>
  </div>
</template>

<style scoped>
.refresh-error {
  margin-bottom: 16px;
  align-items: center;
}

.refresh-error .btn-link {
  margin-left: auto;
}

.rec-skeleton-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 22px;
}

.sk-rec-feature {
  grid-column: 1 / -1;
  height: 390px;
  border-radius: 24px;
}

.sk-rec-card {
  height: 360px;
  border-radius: 24px;
}

.rec-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 21px;
  padding: 20px 24px;
  background: #f0f4e8;
  border-color: #d5dfcb;
}

.summary-main {
  display: flex;
  align-items: center;
  gap: 13px;
}

.summary-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 45px;
  height: 45px;
  flex: none;
  border-radius: 14px;
  background: var(--pine);
  color: #fffaf0;
}

.summary-main h2 {
  font-size: 19px;
  color: var(--pine-deep);
  line-height: 1.5;
}

.summary-main p {
  margin-top: 2px;
  color: #657461;
  font-size: 12.5px;
}

.summary-main strong {
  color: var(--pine-deep);
  font-weight: 700;
}

.score-legend {
  flex: none;
  padding-left: 22px;
  border-left: 1px solid #d9e2d0;
}

.legend-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px 14px;
}

.legend-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #50634f;
  font-size: 11.5px;
  white-space: nowrap;
}

.legend-item b {
  font-weight: 700;
  color: #3e5543;
}

.dot {
  display: inline-block;
  width: 7px;
  height: 7px;
  flex: none;
  border-radius: 50%;
}

.dot-ing { background: #4f7d5e; }
.dot-exp { background: #d79a46; }
.dot-taste { background: #d36b4d; }

.score-legend p {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 6px;
  color: #899380;
  font-size: 11px;
  line-height: 1.5;
}

.rec-empty-wrap {
  padding: 8px;
}

.rec-tools {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 18px;
}

.category-pills {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  padding: 4px;
  border-radius: 13px;
  background: #ece4d4;
}

.category-pill {
  min-height: 34px;
  padding: 0 14px;
  border-radius: 10px;
  color: #73796c;
  font-size: 12.5px;
  font-weight: 500;
  transition: background 0.16s ease, color 0.16s ease, box-shadow 0.16s ease;
}

.category-pill:hover {
  color: var(--pine-deep);
}

.category-pill.active {
  background: var(--card);
  color: var(--pine-deep);
  font-weight: 600;
  box-shadow: 0 2px 7px rgba(59, 53, 38, 0.09);
}

.complete-toggle {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  min-height: 42px;
  padding: 0 12px;
  border: 1px solid var(--line-strong);
  border-radius: 12px;
  background: var(--card);
  color: #687166;
  font-size: 12.5px;
  font-weight: 500;
  transition: border-color 0.16s ease, background 0.16s ease, color 0.16s ease;
}

.toggle-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;
  border: 1.5px solid #c8c2ae;
  border-radius: 6px;
  color: transparent;
  background: #fffdf8;
}

.complete-toggle small {
  padding: 0 5px;
  border-radius: 5px;
  background: #f1eadb;
  color: var(--muted);
  font-size: 11px;
}

.complete-toggle.active {
  border-color: var(--pine-mid);
  background: var(--pine-soft);
  color: var(--pine-deep);
  font-weight: 600;
}

.complete-toggle.active .toggle-mark {
  border-color: var(--pine);
  background: var(--pine);
  color: #fffaf0;
}

.rec-tools .btn-ghost {
  margin-left: auto;
  font-size: 12px;
  color: var(--muted);
}

.rec-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 22px;
  align-items: stretch;
}

.rec-card {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border-radius: 24px;
  min-width: 0;
}

.rec-art {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  flex: none;
  height: 188px;
  padding: 23px 20px 4px;
  overflow: hidden;
}

.rec-art::before {
  content: "";
  position: absolute;
  width: 214px;
  height: 214px;
  top: 54%;
  left: 50%;
  transform: translate(-50%, -50%);
  border-radius: 50%;
  border: 1px dashed rgba(99, 103, 70, 0.22);
}

.rec-art.art-home { background: #f7e9d8; }
.rec-art.art-veg { background: #e8f0dc; }
.rec-art.art-soup { background: #f9eed5; }
.rec-art.art-cold { background: #e9f0e4; }
.rec-art.art-staple { background: #f5ead5; }

.rec-art .dish-art {
  position: relative;
  z-index: 1;
  width: min(66%, 222px);
  filter: drop-shadow(0 13px 13px rgba(85, 60, 35, 0.09));
}

.rec-art-top {
  position: absolute;
  z-index: 2;
  top: 15px;
  left: 16px;
  right: 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.art-category {
  display: inline-flex;
  padding: 0;
  color: var(--pine-deep);
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.03em;
}

.rec-score {
  position: absolute;
  z-index: 2;
  right: 16px;
  bottom: 14px;
  display: flex;
  align-items: baseline;
  gap: 2px;
  padding: 6px 11px;
  border-radius: 11px;
  background: var(--pine);
  color: #fffaf0;
  box-shadow: 0 7px 15px -9px rgba(36, 75, 58, 0.7);
}

.rec-score span {
  margin-right: 3px;
  font-size: 10px;
  opacity: 0.73;
}

.rec-score strong {
  font-family: var(--font-serif);
  font-size: 24px;
  line-height: 1.25;
}

.rec-score small {
  font-size: 10px;
  opacity: 0.65;
}

.rec-body {
  display: flex;
  flex-direction: column;
  flex: 1;
  padding: 21px 23px 22px;
  min-width: 0;
}

.rec-title-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px 11px;
}

.rec-title-row h2 {
  font-size: 23px;
  line-height: 1.38;
  color: var(--ink);
}

.ready-flag, .almost-flag {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  padding: 0;
  font-size: 11.5px;
  font-weight: 600;
  white-space: nowrap;
}

.ready-flag { color: #3f6d51; }
.almost-flag { color: var(--orange-deep); }

.rec-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px 13px;
  margin-top: 7px;
  color: #717d70;
  font-size: 12px;
}

.rec-meta > span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.rec-meta svg {
  color: var(--pine-mid);
}

.rec-meta .meta-tag {
  padding: 0;
  color: #8b765b;
  font-size: 11.5px;
}

.rec-desc {
  margin-top: 12px;
  color: #667267;
  font-size: 13.5px;
  line-height: 1.8;
}

.rec-reasons {
  margin-top: 16px;
  padding: 13px 15px;
  border-radius: 13px;
  background: #f9f5eb;
  border: 1px solid #f1e9d9;
}

.block-label {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #5a665a;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.02em;
}

.block-label small {
  margin-left: 3px;
  color: #999b89;
  font-size: 10.5px;
  font-weight: 400;
  letter-spacing: 0;
}

.rec-reasons ul {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-top: 7px;
}

.rec-reasons li {
  position: relative;
  padding-left: 11px;
  color: #58695c;
  font-size: 12.5px;
  line-height: 1.7;
}

.rec-reasons li::before {
  content: "";
  position: absolute;
  left: 1px;
  top: 8px;
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: #d49a5f;
}

.score-breakdown {
  display: flex;
  flex-direction: column;
  gap: 7px;
  margin-top: 16px;
}

.score-line {
  display: grid;
  grid-template-columns: 82px minmax(60px, 1fr) 66px;
  align-items: center;
  gap: 9px;
}

.score-name {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: #6d786e;
  font-size: 11.5px;
  white-space: nowrap;
}

.score-track {
  height: 6px;
  border-radius: 6px;
  background: #efe9da;
  overflow: hidden;
}

.score-fill {
  display: block;
  height: 100%;
  min-width: 0;
  border-radius: 6px;
  transition: width 0.45s ease;
}

.fill-ing { background: #5e8d70; }
.fill-exp { background: #d9a055; }
.fill-taste { background: #d78063; }

.score-line strong {
  color: #4c5c50;
  font-size: 12px;
  font-weight: 600;
  text-align: right;
  white-space: nowrap;
}

.score-line strong small {
  color: #999c8e;
  font-size: 10px;
  font-weight: 400;
}

.ing-section {
  margin-top: 16px;
}

.ing-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 15px;
  margin-top: 8px;
}

.ing-chip {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 0;
  color: #44624e;
  font-size: 11.5px;
  line-height: 1.4;
  white-space: nowrap;
}

.ing-chip svg {
  color: #4d8a65;
}

.ing-chip small {
  margin-left: 1px;
  color: #8c9b8b;
  font-size: 10px;
}

.ing-chip.missing {
  color: #985335;
}

.ing-chip.missing svg {
  color: var(--orange-deep);
}

.ing-chip.missing small {
  color: #b26c4c;
}

.rec-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 9px;
  margin-top: auto;
  padding-top: 19px;
}

.spinner-inline {
  width: 15px;
  height: 15px;
  border-width: 2px;
}

.rec-featured {
  grid-column: 1 / -1;
  display: grid;
  grid-template-columns: minmax(270px, 0.86fr) minmax(0, 1.34fr);
}

.rec-featured .rec-art {
  height: auto;
  min-height: 400px;
  padding: 40px 28px 20px;
}

.rec-featured .rec-art::before {
  width: 340px;
  height: 340px;
}

.rec-featured .rec-art .dish-art {
  width: min(93%, 365px);
}

.rec-featured .rec-body {
  padding: 29px 30px 27px;
}

.rec-featured .rec-title-row h2 {
  font-size: 30px;
}

.rec-featured .rec-desc {
  font-size: 14px;
}

.rec-featured .rec-score {
  right: 22px;
  bottom: 20px;
  padding: 8px 13px;
}

.rec-featured .rec-score strong {
  font-size: 29px;
}

.rec-featured .rec-reasons {
  background: #fbf7ef;
}

.rec-featured .rec-actions {
  padding-top: 21px;
}

.rec-more {
  display: flex;
  justify-content: center;
  margin-top: 26px;
}

.rec-end {
  margin-top: 25px;
  color: #9a9c8e;
  font-size: 12px;
  text-align: center;
  letter-spacing: 0.03em;
}

@media (max-width: 1130px) {
  .rec-summary {
    flex-direction: column;
    align-items: flex-start;
    gap: 13px;
  }

  .score-legend {
    padding: 11px 0 0;
    border-left: 0;
    border-top: 1px solid #d9e2d0;
    width: 100%;
  }

  .rec-featured {
    display: flex;
    flex-direction: column;
  }

  .rec-featured .rec-art {
    min-height: 230px;
    height: 230px;
    padding: 26px 20px 6px;
  }

  .rec-featured .rec-art .dish-art {
    width: min(56%, 265px);
  }

  .rec-featured .rec-art::before {
    width: 230px;
    height: 230px;
  }

  .rec-featured .rec-body {
    padding: 23px 24px 24px;
  }
}

@media (max-width: 780px) {
  .rec-grid {
    grid-template-columns: 1fr;
    gap: 18px;
  }

  .sk-rec-feature, .sk-rec-card {
    grid-column: auto;
    height: 340px;
  }

  .rec-skeleton-grid {
    grid-template-columns: 1fr;
  }

  .rec-tools {
    gap: 8px;
  }

  .complete-toggle {
    margin-left: auto;
  }

  .rec-tools .btn-ghost {
    margin-left: 0;
  }
}

@media (max-width: 680px) {
  .rec-summary {
    padding: 17px;
  }

  .summary-main h2 {
    font-size: 17px;
  }

  .rec-tools {
    align-items: flex-start;
  }

  .category-pills {
    width: 100%;
    overflow-x: auto;
    flex-wrap: nowrap;
    scrollbar-width: none;
    -ms-overflow-style: none;
  }

  .category-pills::-webkit-scrollbar {
    display: none;
  }

  .category-pill {
    flex: none;
  }

  .complete-toggle {
    margin-left: 0;
    min-height: 38px;
  }

  .rec-art {
    height: 174px;
  }

  .rec-body, .rec-featured .rec-body {
    padding: 19px 18px 19px;
  }

  .rec-title-row h2, .rec-featured .rec-title-row h2 {
    font-size: 24px;
  }

  .rec-featured .rec-art {
    min-height: 190px;
    height: 190px;
    padding: 24px 16px 4px;
  }

  .rec-art .dish-art, .rec-featured .rec-art .dish-art {
    width: min(57%, 220px);
  }

  .score-line {
    grid-template-columns: 76px minmax(50px, 1fr) 61px;
    gap: 7px;
  }

  .rec-actions .btn {
    flex: 1;
    padding-left: 10px;
    padding-right: 10px;
  }
}
</style>
