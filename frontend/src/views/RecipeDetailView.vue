<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import {
  ArrowLeft,
  Check,
  ChefHat,
  CircleAlert,
  CircleCheck,
  Clock3,
  Flame,
  Heart,
  Info,
  Lightbulb,
  ListPlus,
  RotateCcw,
  ShoppingBasket,
  Users,
} from '@lucide/vue'
import DishArt from '../components/DishArt.vue'
import { favoriteApi, fridgeApi, recipeApi, shoppingApi } from '../api'
import { toast } from '../composables/toast'
import { formatQty } from '../utils/format'

const route = useRoute()
const detail = ref(null)
const fridgeItems = ref([])
const stockKnown = ref(false)
const stockError = ref('')
const loading = ref(true)
const error = ref('')
const favorite = ref(false)
const favoriteBusy = ref(false)
const adding = ref(false)
let controller = null

const steps = computed(() => [...(detail.value?.steps || [])].sort((a, b) => a.stepNo - b.stepNo))
const artClass = computed(() => {
  const name = detail.value?.category
  return { 家常菜: 'art-home', 素菜: 'art-veg', 汤羹: 'art-soup', 凉菜: 'art-cold', 主食: 'art-staple' }[name] || 'art-home'
})

function availableOf(ingredientId) {
  return fridgeItems.value
    .filter((item) => item.ingredientId === ingredientId && item.status !== 'expired' && Number(item.daysLeft) >= 0)
    .reduce((sum, item) => sum + Number(item.quantity || 0), 0)
}

const ingredientRows = computed(() => (detail.value?.ingredients || []).map((use) => {
  const available = availableOf(use.ingredientId)
  const shortage = Math.max(0, Number(use.amount) - available)
  const enough = stockKnown.value && shortage <= 0.000001
  const hasSome = stockKnown.value && available > 0 && !enough
  return { ...use, available, shortage, enough, hasSome }
}))
const shortageRows = computed(() => ingredientRows.value.filter((row) => !stockKnown.value || row.shortage > 0.000001))
const readyCount = computed(() => ingredientRows.value.filter((row) => row.enough).length)
const coveragePct = computed(() => {
  if (!ingredientRows.value.length) return 0
  return Math.round((readyCount.value / ingredientRows.value.length) * 100)
})

async function load() {
  const id = route.params.id
  controller?.abort()
  controller = new AbortController()
  const current = controller
  loading.value = true
  error.value = ''
  stockError.value = ''
  stockKnown.value = false
  fridgeItems.value = []
  detail.value = null
  try {
    const [detailResult, fridgeResult] = await Promise.allSettled([
      recipeApi.get(id, current.signal),
      fridgeApi.list({}, current.signal),
    ])
    if (current.signal.aborted) return
    if (detailResult.status === 'rejected') throw detailResult.reason
    detail.value = detailResult.value
    favorite.value = !!detail.value.favorite
    if (fridgeResult.status === 'fulfilled') {
      fridgeItems.value = fridgeResult.value || []
      stockKnown.value = true
    } else {
      stockError.value = '冰箱库存暂时没读到，下面的食材暂按未核对展示。'
    }
  } catch (err) {
    if (err?.name === 'AbortError' || err?.code === 'ERR_CANCELED') return
    error.value = err?.message || '这道菜谱没有加载出来'
  } finally {
    if (controller === current) loading.value = false
  }
}

async function toggleFavorite() {
  if (favoriteBusy.value || !detail.value) return
  favoriteBusy.value = true
  try {
    if (favorite.value) {
      await favoriteApi.remove(detail.value.id)
      favorite.value = false
      toast.info('已从收藏里取下这道菜')
    } else {
      await favoriteApi.add(detail.value.id)
      favorite.value = true
      toast.success('已收藏，下次翻菜谱就能很快找到它')
    }
  } catch (err) {
    toast.error(err?.message || '收藏状态没有更新成功')
  } finally {
    favoriteBusy.value = false
  }
}

async function addMissingToList() {
  if (adding.value || !detail.value) return
  adding.value = true
  try {
    const result = await shoppingApi.addFromRecipe(detail.value.id)
    toast.success(result?.message || '已把缺少的食材加入购物清单')
  } catch (err) {
    toast.error(err?.message || '没能加入购物清单，请稍后再试')
  } finally {
    adding.value = false
  }
}

watch(() => route.params.id, () => {
  if (route.name === 'recipe-detail') load()
})
onMounted(load)
onBeforeUnmount(() => controller?.abort())
</script>

<template>
  <div class="page recipe-detail-page">
    <div class="detail-topline">
      <RouterLink to="/recipes" class="back-link"><ArrowLeft :size="17" /> 返回菜谱</RouterLink>
      <RouterLink v-if="detail" to="/recommendations" class="back-link subtle">看看按库存推荐的其他菜</RouterLink>
    </div>

    <div v-if="loading" class="detail-skeleton" aria-label="正在加载菜谱">
      <div class="skeleton sk-hero"></div>
      <div class="sk-cols">
        <div class="skeleton sk-block"></div>
        <div class="skeleton sk-side"></div>
      </div>
    </div>

    <div v-else-if="error" class="panel load-error" role="alert">
      <ChefHat :size="38" />
      <h3>这道菜谱暂时没端上来</h3>
      <p>{{ error }}</p>
      <div class="error-actions">
        <button type="button" class="btn btn-primary btn-sm" @click="load"><RotateCcw :size="15" /> 再试一次</button>
        <RouterLink to="/recipes" class="btn btn-secondary btn-sm">回到菜谱</RouterLink>
      </div>
    </div>

    <template v-else-if="detail">
      <section class="detail-hero panel">
        <div class="hero-art" :class="artClass">
          <span class="hero-cat">{{ detail.category }}</span>
          <DishArt :category="detail.category" :name="detail.name" />
        </div>
        <div class="hero-copy">
          <div class="hero-heading">
            <div>
              <h1>{{ detail.name }}</h1>
            </div>
            <button
              type="button"
              class="fav-btn"
              :class="{ active: favorite }"
              :disabled="favoriteBusy"
              :aria-pressed="favorite"
              :aria-label="favorite ? '取消收藏' : '收藏这道菜'"
              @click="toggleFavorite"
            >
              <Heart :size="19" :fill="favorite ? 'currentColor' : 'none'" />
              <span>{{ favoriteBusy ? '处理中…' : favorite ? '已收藏' : '收藏' }}</span>
            </button>
          </div>
          <p class="hero-desc">{{ detail.description }}</p>
          <div class="hero-meta">
            <div class="meta-tile"><Clock3 :size="18" /><span>用时</span><strong>{{ detail.cookTimeMinutes }} 分钟</strong></div>
            <div class="meta-tile"><Users :size="18" /><span>分量</span><strong>{{ detail.servings }} 人份</strong></div>
            <div class="meta-tile"><Flame :size="18" /><span>难度</span><strong>{{ detail.difficulty }}</strong></div>
          </div>
          <div class="hero-tags">
            <span v-for="tag in detail.tasteTags" :key="tag" class="tag">{{ tag }}</span>
          </div>
        </div>
      </section>

      <div class="detail-cols">
        <div class="detail-main">
          <section class="panel detail-panel ingredients-panel">
            <div class="section-head">
              <div>
                <h2>食材准备</h2>
                <p>{{ detail.servings }} 人份的用量，按家里现有可用库存对照。</p>
              </div>
              <span v-if="stockKnown" class="stock-summary"><CircleCheck :size="15" /> 已备齐 {{ readyCount }} / {{ ingredientRows.length }} 项</span>
            </div>
            <div v-if="stockError" class="soft-note is-warn stock-note"><Info :size="16" /><span>{{ stockError }}</span></div>
            <ul class="ingredients-list">
              <li v-for="row in ingredientRows" :key="row.ingredientId" :class="{ ready: row.enough, missing: stockKnown && !row.enough }">
                <span class="ing-mark">
                  <CircleCheck v-if="row.enough" :size="20" />
                  <ShoppingBasket v-else-if="stockKnown" :size="18" />
                  <span v-else class="plain-dot"></span>
                </span>
                <div class="ing-name">
                  <strong>{{ row.name }}</strong>
                  <small v-if="row.main">主料</small>
                </div>
                <span class="ing-amount num">{{ formatQty(Number(row.amount)) }} {{ row.unit }}</span>
                <div class="ing-stock">
                  <template v-if="stockKnown">
                    <span v-if="row.enough" class="stock-ok">库存够用 <small>现有 {{ formatQty(row.available) }}{{ row.unit }}</small></span>
                    <span v-else class="stock-missing">还缺 {{ formatQty(row.shortage) }} {{ row.unit }} <small>现有 {{ formatQty(row.available) }}{{ row.unit }}</small></span>
                  </template>
                  <span v-else class="stock-unknown">库存待核对</span>
                </div>
              </li>
            </ul>
            <p class="ing-foot"><Info :size="13" /> 只把未过期的库存算作可用，已过期批次不计入。</p>
          </section>

          <section class="panel detail-panel steps-panel">
            <div class="section-head">
              <div>
                <h2>开始下厨</h2>
                <p>一共 {{ steps.length }} 步，按顺序慢慢来。</p>
              </div>
              <span class="steps-count"><ChefHat :size="17" /> {{ detail.cookTimeMinutes }} 分钟</span>
            </div>
            <ol class="steps-list">
              <li v-for="step in steps" :key="step.stepNo">
                <span class="step-no num">{{ String(step.stepNo).padStart(2, '0') }}</span>
                <p>{{ step.content }}</p>
              </li>
            </ol>
          </section>
        </div>

        <aside class="detail-aside">
          <section class="panel cook-card">
            <h2>准备开火</h2>
            <template v-if="stockKnown">
              <div class="coverage-head">
                <span>食材已备齐</span>
                <strong class="num">{{ readyCount }}<small> / {{ ingredientRows.length }} 样</small></strong>
              </div>
              <div class="coverage-track" aria-hidden="true"><span :style="{ width: `${coveragePct}%` }"></span></div>
              <p class="coverage-note">
                {{ shortageRows.length ? `还差 ${shortageRows.length} 样，把缺的记下来，去采购时照着买。` : '食材都齐了，系上围裙，现在就可以开始。' }}
              </p>
            </template>
            <p v-else class="coverage-note">库存暂时无法核对，也可以先按菜谱上的用量把缺料记入清单。</p>
            <button
              v-if="!stockKnown || shortageRows.length"
              type="button"
              class="btn btn-primary btn-block btn-lg add-btn"
              :disabled="adding"
              @click="addMissingToList"
            >
              <span v-if="adding" class="spinner spinner-sm"></span>
              <ListPlus v-else :size="18" />
              <span>{{ adding ? '正在记下…' : stockKnown ? `把缺的 ${shortageRows.length} 样加入购物清单` : '把缺少的食材加入清单' }}</span>
            </button>
            <div v-else class="ready-message"><Check :size="17" /><span>所需食材已经备齐，不用加购。</span></div>
            <div class="cook-links">
              <RouterLink to="/shopping" class="btn btn-secondary btn-block"><ShoppingBasket :size="16" /> 打开购物清单</RouterLink>
              <RouterLink to="/fridge" class="text-link">核对或更新冰箱库存 →</RouterLink>
            </div>
          </section>

          <section v-if="detail.tips" class="panel tips-card">
            <div class="tips-title"><Lightbulb :size="18" /><h2>做这道菜的小提醒</h2></div>
            <p>{{ detail.tips }}</p>
          </section>

          <div class="aside-note">
            <CircleAlert :size="15" />
            <p>下厨前记得看看食材状态。冰箱库存只是记录，闻到异味或发现变质请勿食用。</p>
          </div>
        </aside>
      </div>
    </template>
  </div>
</template>

<style scoped>
.detail-topline {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 18px;
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: var(--pine);
  font-size: 13px;
  font-weight: 600;
  padding: 3px 4px 3px 0;
}

.back-link:hover {
  color: var(--orange-deep);
}

.back-link.subtle {
  color: #8b9182;
  font-weight: 400;
}

.back-link.subtle:hover {
  color: var(--pine);
}

.detail-skeleton .sk-hero {
  height: 336px;
  border-radius: 26px;
}

.sk-cols {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 316px;
  gap: 23px;
  margin-top: 23px;
}

.sk-block { height: 470px; border-radius: 22px; }
.sk-side { height: 320px; border-radius: 22px; }

.error-actions {
  display: flex;
  gap: 9px;
  margin-top: 3px;
}

.detail-hero {
  display: grid;
  grid-template-columns: minmax(300px, 0.86fr) minmax(0, 1.3fr);
  overflow: hidden;
  border-radius: 26px;
  margin-bottom: 23px;
}

.hero-art {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 330px;
  padding: 35px 28px 16px;
  overflow: hidden;
}

.hero-art.art-home { background: #f7e9d8; }
.hero-art.art-veg { background: #e8f0dc; }
.hero-art.art-soup { background: #f9eed5; }
.hero-art.art-cold { background: #e9f0e4; }
.hero-art.art-staple { background: #f5ead5; }

.hero-art::before {
  content: "";
  position: absolute;
  width: 330px;
  height: 330px;
  top: 55%;
  left: 50%;
  transform: translate(-50%, -50%);
  border-radius: 50%;
  border: 1px dashed rgba(99, 103, 70, 0.24);
}

.hero-art .dish-art {
  position: relative;
  z-index: 1;
  width: min(91%, 342px);
  filter: drop-shadow(0 16px 16px rgba(85, 60, 35, 0.11));
}

.hero-cat {
  position: absolute;
  z-index: 2;
  top: 20px;
  left: 22px;
  padding: 0;
  color: var(--pine-deep);
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.03em;
}

.hero-copy {
  padding: 35px 38px 32px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.hero-heading {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.hero-heading h1 {
  font-size: clamp(30px, 3.2vw, 42px);
  line-height: 1.32;
  color: var(--pine-deep);
}

.fav-btn {
  display: inline-flex;
  align-items: center;
  flex: none;
  gap: 6px;
  min-height: 39px;
  padding: 0 13px;
  border: 1px solid var(--line-strong);
  border-radius: 12px;
  background: #fffdf8;
  color: #6e776b;
  font-size: 12.5px;
  font-weight: 600;
  transition: background 0.16s ease, border-color 0.16s ease, color 0.16s ease;
}

.fav-btn:hover:not(:disabled) {
  border-color: #e2a596;
  color: #b45648;
}

.fav-btn.active {
  background: var(--orange-soft);
  border-color: #efc4b4;
  color: #bd5d49;
}

.fav-btn:disabled {
  opacity: 0.65;
}

.hero-desc {
  max-width: 620px;
  margin-top: 12px;
  color: #667267;
  font-size: 14px;
  line-height: 1.9;
}

.hero-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 22px;
  margin-top: 19px;
}

.meta-tile {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 0;
  min-width: 0;
}

.meta-tile svg {
  color: var(--pine-mid);
}

.meta-tile span {
  color: #828b7d;
  font-size: 12px;
}

.meta-tile strong {
  color: #465747;
  font-size: 12.5px;
  font-weight: 600;
}

.hero-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 2px;
  margin-top: 14px;
}

.detail-cols {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 316px;
  align-items: start;
  gap: 23px;
}

.detail-main {
  display: flex;
  flex-direction: column;
  gap: 21px;
  min-width: 0;
}

.detail-panel {
  padding: 26px 27px;
}

.section-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 17px;
}

.section-head h2 {
  font-size: 23px;
  color: var(--ink);
  line-height: 1.4;
}

.section-head p {
  margin-top: 4px;
  color: var(--muted);
  font-size: 12.5px;
  line-height: 1.65;
}

.stock-summary, .steps-count {
  display: inline-flex;
  align-items: center;
  flex: none;
  gap: 5px;
  margin-top: 2px;
  padding: 0;
  color: var(--pine-deep);
  font-size: 11.5px;
  font-weight: 600;
  white-space: nowrap;
}

.steps-count {
  color: #87643a;
}

.stock-note {
  margin-bottom: 13px;
  font-size: 12px;
}

.ingredients-list {
  display: flex;
  flex-direction: column;
}

.ingredients-list li {
  display: grid;
  grid-template-columns: 24px minmax(110px, 1fr) 112px minmax(150px, 1.15fr);
  align-items: center;
  gap: 10px;
  min-height: 55px;
  padding: 8px 2px;
  border-bottom: 1px solid #f0ebdf;
}

.ingredients-list li:last-child {
  border-bottom: 0;
}

.ing-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: #b8b49f;
}

.ingredients-list li.ready .ing-mark {
  color: #4f8c68;
}

.ingredients-list li.missing .ing-mark {
  color: var(--orange);
}

.plain-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  border: 1.5px solid #b8b49f;
}

.ing-name {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 7px;
  min-width: 0;
}

.ing-name strong {
  color: var(--ink);
  font-size: 14px;
  font-weight: 600;
}

.ing-name small {
  padding: 0;
  color: var(--orange-deep);
  font-size: 10.5px;
  font-weight: 600;
}

.ing-amount {
  color: #4b5b4d;
  font-size: 13.5px;
  font-weight: 600;
  text-align: right;
  white-space: nowrap;
}

.ing-stock {
  text-align: right;
  font-size: 12px;
  line-height: 1.55;
  white-space: nowrap;
}

.ing-stock small {
  display: block;
  color: #989a89;
  font-size: 10.5px;
}

.stock-ok { color: #4a7c5d; font-weight: 600; }
.stock-missing { color: #ae6244; font-weight: 600; }
.stock-unknown { color: #9a9b89; }

.ing-foot {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-top: 12px;
  padding-top: 13px;
  border-top: 1px dashed var(--line);
  color: #8d9283;
  font-size: 11.5px;
}

.steps-list {
  display: flex;
  flex-direction: column;
}

.steps-list li {
  display: flex;
  align-items: flex-start;
  gap: 15px;
  padding: 15px 0;
  border-bottom: 1px dashed var(--line);
}

.steps-list li:first-child {
  padding-top: 5px;
}

.steps-list li:last-child {
  padding-bottom: 3px;
  border-bottom: 0;
}

.step-no {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  flex: none;
  border-radius: 12px;
  background: var(--pine-soft);
  color: var(--pine-deep);
  font-family: var(--font-serif);
  font-size: 15px;
  font-weight: 700;
}

.steps-list p {
  padding-top: 4px;
  color: #4f5e51;
  font-size: 14px;
  line-height: 1.9;
}

.detail-aside {
  display: flex;
  flex-direction: column;
  gap: 17px;
  position: sticky;
  top: 22px;
}

.cook-card {
  padding: 24px 23px 21px;
}

.cook-card h2 {
  font-size: 22px;
  line-height: 1.4;
  color: var(--ink);
  margin-bottom: 14px;
}

.coverage-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 8px;
  color: #657267;
  font-size: 12.5px;
}

.coverage-head strong {
  color: var(--pine-deep);
  font-family: var(--font-serif);
  font-size: 25px;
  line-height: 1.3;
}

.coverage-head small {
  color: #909887;
  font-family: var(--font-sans);
  font-size: 11px;
  font-weight: 400;
}

.coverage-track {
  height: 7px;
  margin-top: 8px;
  border-radius: 7px;
  background: #efe9da;
  overflow: hidden;
}

.coverage-track span {
  display: block;
  height: 100%;
  min-width: 0;
  border-radius: 7px;
  background: var(--pine-mid);
  transition: width 0.4s ease;
}

.coverage-note {
  margin-top: 11px;
  color: #7b8477;
  font-size: 12.5px;
  line-height: 1.75;
}

.add-btn {
  margin-top: 17px;
  font-size: 13.5px;
  padding-left: 12px;
  padding-right: 12px;
  white-space: normal;
  line-height: 1.4;
}

.spinner-sm {
  width: 16px;
  height: 16px;
  border-width: 2px;
}

.ready-message {
  display: flex;
  align-items: center;
  gap: 7px;
  margin-top: 16px;
  padding: 12px 12px;
  border-radius: 12px;
  background: var(--pine-soft);
  color: var(--pine-deep);
  font-size: 12.5px;
  font-weight: 600;
  line-height: 1.6;
}

.cook-links {
  display: flex;
  flex-direction: column;
  align-items: stretch;
  gap: 9px;
  margin-top: 12px;
}

.cook-links .btn {
  min-height: 39px;
  font-size: 12.5px;
  font-weight: 500;
}

.text-link {
  padding: 4px;
  color: var(--pine);
  font-size: 12px;
  font-weight: 500;
  text-align: center;
}

.text-link:hover {
  color: var(--orange-deep);
}

.tips-card {
  padding: 19px 21px;
  background: #f9f3e6;
  border-color: #ebdfc9;
}

.tips-title {
  display: flex;
  align-items: center;
  gap: 7px;
  color: #8d672f;
}

.tips-title h2 {
  font-size: 16px;
  color: #6c562e;
}

.tips-card p {
  margin-top: 9px;
  color: #7f6a4d;
  font-size: 13px;
  line-height: 1.85;
  white-space: pre-line;
}

.aside-note {
  display: flex;
  align-items: flex-start;
  gap: 7px;
  padding: 0 4px;
  color: #929383;
  font-size: 11.5px;
  line-height: 1.7;
}

.aside-note svg {
  flex: none;
  margin-top: 2px;
  color: #b6a88a;
}

@media (max-width: 1120px) {
  .detail-cols {
    grid-template-columns: minmax(0, 1fr) 282px;
    gap: 18px;
  }

  .dish-placeholder { display: none; }

  .hero-copy {
    padding: 28px 28px 26px;
  }

  .ingredients-list li {
    grid-template-columns: 24px minmax(90px, 1fr) 96px minmax(120px, 1.1fr);
    gap: 8px;
  }
}

@media (max-width: 920px) {
  .detail-hero {
    grid-template-columns: minmax(240px, 0.8fr) minmax(0, 1.2fr);
  }

  .detail-cols {
    grid-template-columns: 1fr;
  }

  .detail-aside {
    position: static;
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    align-items: start;
  }

  .aside-note {
    grid-column: 1 / -1;
  }
}

@media (max-width: 720px) {
  .detail-hero {
    display: flex;
    flex-direction: column;
  }

  .hero-art {
    min-height: 190px;
    padding: 25px 18px 4px;
  }

  .hero-art::before {
    width: 230px;
    height: 230px;
  }

  .hero-art .dish-art {
    width: min(57%, 225px);
  }

  .hero-copy {
    padding: 22px 20px 23px;
  }

  .hero-heading h1 {
    font-size: 30px;
  }

  .ingredients-list li {
    grid-template-columns: 24px minmax(90px, 1fr) auto;
    row-gap: 2px;
    padding: 11px 2px;
  }

  .ing-stock {
    grid-column: 2 / 4;
    text-align: left;
    padding-bottom: 2px;
  }

  .ing-stock small {
    display: inline;
    margin-left: 5px;
  }

  .detail-aside {
    display: flex;
  }

  .detail-aside > * {
    width: 100%;
  }
}

@media (max-width: 520px) {
  .detail-topline .subtle {
    font-size: 11.5px;
  }

  .detail-panel {
    padding: 21px 17px;
  }

  .section-head {
    flex-direction: column;
    gap: 8px;
  }

  .fav-btn span {
    display: none;
  }

  .fav-btn {
    padding: 0 10px;
    min-height: 38px;
  }

  .hero-meta {
    gap: 8px 16px;
  }

  .meta-tile svg {
    width: 15px;
    height: 15px;
  }

  .meta-tile strong {
    font-size: 12px;
  }

  .steps-list li {
    gap: 11px;
  }
}
</style>
