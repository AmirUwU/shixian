<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import {
  ArrowRight,
  CalendarDays,
  CheckCheck,
  CircleAlert,
  Clock3,
  CookingPot,
  Flame,
  Heart,
  ListPlus,
  Plus,
  Refrigerator,
  ShoppingBasket,
  Users,
} from '@lucide/vue'
import DishArt from '../components/DishArt.vue'
import EmptyState from '../components/EmptyState.vue'
import FoodGlyph from '../components/FoodGlyph.vue'
import { dashboardApi, shoppingApi } from '../api'
import { auth } from '../stores/auth'
import { toast } from '../composables/toast'
import { daysText, formatDateShort, formatQty, formatTodayLong, greetingText, STATUS_TEXT } from '../utils/format'

const router = useRouter()
const loading = ref(true)
const error = ref('')
const data = ref(null)
const addingId = ref(null)
let controller = null

const nickname = computed(() => auth.state.user?.nickname || auth.state.user?.username || '朋友')
const greeting = computed(() => greetingText())
const todayText = computed(() => formatTodayLong())
const picks = computed(() => data.value?.recommendations || [])
const topPick = computed(() => picks.value[0] || null)
const morePicks = computed(() => picks.value.slice(1, 3))
const expiringItems = computed(() => data.value?.expiringItems || [])

function artClass(category) {
  return {
    家常菜: 'art-home',
    素菜: 'art-veg',
    汤羹: 'art-soup',
    凉菜: 'art-cold',
    主食: 'art-staple',
  }[category] || 'art-home'
}

function scoreText(score) {
  return formatQty(Number(score || 0))
}

async function load() {
  controller?.abort()
  controller = new AbortController()
  loading.value = true
  error.value = ''
  try {
    data.value = await dashboardApi.get(controller.signal)
  } catch (err) {
    if (err?.name === 'AbortError' || err?.code === 'ERR_CANCELED') return
    error.value = err?.message || '暂时没能读到你的厨房近况'
  } finally {
    loading.value = false
  }
}

async function addMissing(item) {
  if (addingId.value) return
  addingId.value = item.recipeId
  try {
    const result = await shoppingApi.addFromRecipe(item.recipeId)
    toast.success(result?.message || '缺少的食材已记进购物清单')
  } catch (err) {
    toast.error(err?.message || '没能加入购物清单，请稍后再试')
  } finally {
    addingId.value = null
  }
}

onMounted(load)
onBeforeUnmount(() => controller?.abort())
</script>

<template>
  <div class="page dashboard-page">
    <header class="dash-header">
      <div class="dash-greeting">
        <p class="today-line"><CalendarDays :size="15" /><span>{{ todayText }}</span></p>
        <h1>{{ greeting }}，{{ nickname }}</h1>
        <p class="dash-sub">先看看手边有什么，再决定今天这一顿。</p>
      </div>
      <div class="page-actions">
        <RouterLink to="/recipes" class="btn btn-secondary">
          <Flame :size="17" />
          <span>翻翻菜谱</span>
        </RouterLink>
        <RouterLink :to="{ path: '/fridge', query: { add: '1' } }" class="btn btn-primary">
          <Plus :size="18" />
          <span>记录食材</span>
        </RouterLink>
      </div>
    </header>

    <template v-if="loading && !data">
      <div class="panel dash-skeleton-wrap" aria-label="正在加载工作台">
        <div class="dash-skeleton-strip">
          <div v-for="n in 4" :key="n" class="skeleton sk-metric"></div>
        </div>
        <div class="dash-skeleton-cols">
          <div class="skeleton sk-feature"></div>
          <div class="skeleton sk-side"></div>
        </div>
      </div>
    </template>

    <div v-else-if="error && !data" class="panel load-error" role="alert">
      <CircleAlert :size="34" />
      <h3>厨房近况没端上来</h3>
      <p>{{ error }}</p>
      <button type="button" class="btn btn-primary btn-sm" @click="load">再试一次</button>
    </div>

    <template v-else-if="data">
      <div v-if="error" class="form-error refresh-error" role="alert">
        <CircleAlert :size="16" /><span>{{ error }}</span>
        <button type="button" class="btn-link" @click="load">重新加载</button>
      </div>

      <section class="ledger panel" aria-label="厨房概览">
        <RouterLink to="/fridge" class="ledger-cell ledger-first">
          <span class="ledger-icon"><Refrigerator :size="20" /></span>
          <span class="ledger-words"><small>在库食材</small><strong class="num">{{ data.availableKinds }}<i>种</i></strong></span>
        </RouterLink>
        <RouterLink to="/fridge" class="ledger-cell">
          <span class="ledger-words"><small>需要留意的批次</small><strong class="num" :class="{ 'is-warn': data.expiringBatchCount > 0 || data.expiredBatchCount > 0 }">{{ data.expiringBatchCount }}<i>批临期</i></strong></span>
          <span v-if="data.expiredBatchCount > 0" class="ledger-foot is-danger">另有 {{ data.expiredBatchCount }} 批已过期</span>
          <span v-else-if="data.expiringBatchCount === 0" class="ledger-foot is-good"><CheckCheck :size="13" /> 没有临期食材</span>
          <span v-else class="ledger-foot">优先安排进这几天的菜单</span>
        </RouterLink>
        <RouterLink to="/shopping" class="ledger-cell">
          <span class="ledger-words"><small>购物清单待买</small><strong class="num">{{ data.pendingShoppingCount }}<i>项</i></strong></span>
          <span class="ledger-foot"><ShoppingBasket :size="13" /> 缺什么，记下来再一起买</span>
        </RouterLink>
        <RouterLink to="/favorites" class="ledger-cell">
          <span class="ledger-words"><small>常做的收藏</small><strong class="num">{{ data.favoriteCount }}<i>道菜</i></strong></span>
          <span class="ledger-foot"><Heart :size="13" /> 想不好吃什么时，回来挑一道</span>
        </RouterLink>
      </section>

      <div class="dash-columns">
        <div class="dash-main">
          <section class="pick-feature panel" aria-labelledby="pick-title">
            <template v-if="topPick">
              <div class="pick-art" :class="artClass(topPick.category)">
                <DishArt :category="topPick.category" :name="topPick.name" />
                <span class="score-seal"><strong>{{ scoreText(topPick.totalScore) }}</strong><small>匹配分</small></span>
              </div>
              <div class="pick-content">
                <div class="pick-tags">
                  <span class="tag tag-pine">{{ topPick.category }}</span>
                  <span v-for="tag in topPick.tasteTags" :key="tag" class="tag">{{ tag }}</span>
                </div>
                <h2 id="pick-title">{{ topPick.name }}</h2>
                <p class="pick-desc">{{ topPick.description }}</p>
                <div class="pick-facts">
                  <span><Clock3 :size="15" /> {{ topPick.cookTimeMinutes }} 分钟</span>
                  <span><Users :size="15" /> {{ topPick.servings }} 人份</span>
                  <span><Flame :size="15" /> 难度 {{ topPick.difficulty }}</span>
                </div>
                <div class="pick-reasons">
                  <p class="reasons-label">为什么推荐给你</p>
                  <ul>
                    <li v-for="reason in topPick.reasons" :key="reason"><span></span>{{ reason }}</li>
                  </ul>
                </div>
                <div v-if="topPick.scoreDetail" class="score-parts" aria-label="匹配分构成">
                  <div><small>库存契合</small><strong>{{ scoreText(topPick.scoreDetail.ingredient) }}</strong></div>
                  <div><small>临期优先</small><strong>{{ scoreText(topPick.scoreDetail.expiring) }}</strong></div>
                  <div><small>口味偏好</small><strong>{{ scoreText(topPick.scoreDetail.taste) }}</strong></div>
                </div>
                <div class="pick-actions">
                  <RouterLink :to="`/recipes/${topPick.recipeId}`" class="btn btn-primary">
                    <span>看做法</span><ArrowRight :size="17" />
                  </RouterLink>
                  <button type="button" class="btn btn-secondary" :disabled="addingId === topPick.recipeId" @click="addMissing(topPick)">
                    <span v-if="addingId === topPick.recipeId" class="spinner small-dark"></span>
                    <ListPlus v-else :size="17" />
                    <span>{{ addingId === topPick.recipeId ? '正在记下…' : '缺料加入清单' }}</span>
                  </button>
                </div>
              </div>
            </template>
            <div v-else class="pick-empty">
              <EmptyState
                :title="data.recommendationMessage || '还没有合适的配菜推荐'"
                text="先往冰箱里记几样食材，拾鲜才好按库存、临期和口味替你出主意。"
              >
                <template #art><CookingPot :size="32" :stroke-width="1.5" /></template>
                <RouterLink :to="{ path: '/fridge', query: { add: '1' } }" class="btn btn-primary"><Plus :size="17" /> 记一笔库存</RouterLink>
                <RouterLink to="/recipes" class="btn btn-secondary">先逛逛菜谱</RouterLink>
              </EmptyState>
            </div>
          </section>

          <section v-if="morePicks.length" class="more-picks" aria-labelledby="more-title">
            <div class="section-head">
              <div>
                <h2 id="more-title">也可以换换口味</h2>
                <p>同样按你的库存与口味排过序</p>
              </div>
              <RouterLink to="/recommendations" class="btn-link">看全部推荐 <ArrowRight :size="15" /></RouterLink>
            </div>
            <div class="more-grid">
              <article v-for="item in morePicks" :key="item.recipeId" class="mini-pick panel">
                <div class="mini-art" :class="artClass(item.category)">
                  <DishArt :category="item.category" :name="item.name" />
                  <span class="mini-score num">{{ scoreText(item.totalScore) }}<small>分</small></span>
                </div>
                <div class="mini-body">
                  <div class="mini-top">
                    <h3>{{ item.name }}</h3>
                    <span class="tag tag-pine">{{ item.category }}</span>
                  </div>
                  <p class="mini-meta"><Clock3 :size="13" /> {{ item.cookTimeMinutes }} 分钟<span></span><Flame :size="13" /> {{ item.difficulty }}</p>
                  <p v-if="item.reasons?.length" class="mini-reason">{{ item.reasons[0] }}</p>
                  <RouterLink :to="`/recipes/${item.recipeId}`" class="mini-link">查看做法 <ArrowRight :size="14" /></RouterLink>
                </div>
              </article>
            </div>
          </section>
        </div>

        <aside class="dash-side">
          <section class="expiring-panel panel" aria-labelledby="expiring-title">
            <div class="expiring-head">
              <div>
                <h2 id="expiring-title">先吃这些</h2>
                <p>临期与已过期的食材，排在前面</p>
              </div>
              <span class="expiring-count num">{{ expiringItems.length }}</span>
            </div>
            <ul v-if="expiringItems.length" class="expiring-list">
              <li v-for="item in expiringItems" :key="item.id" class="expiring-row">
                <FoodGlyph :category="item.category" :size="20" />
                <div class="expiring-info">
                  <div class="expiring-name">
                    <strong>{{ item.ingredientName }}</strong>
                    <span class="num">{{ formatQty(item.quantity) }} {{ item.unit }}</span>
                  </div>
                  <div class="expiring-date">
                    <span :class="`badge badge-${item.status === 'normal' ? 'fresh' : item.status}`">{{ item.status === 'normal' ? '正常' : STATUS_TEXT[item.status] || '留意' }}</span>
                    <span class="days-text">{{ daysText(item.daysLeft) }} · {{ formatDateShort(item.expireDate) }}</span>
                  </div>
                </div>
              </li>
            </ul>
            <div v-else class="expiring-clear">
              <span class="clear-icon"><CheckCheck :size="23" /></span>
              <div><strong>没有临期或过期食材</strong><p>按自己的节奏慢慢吃就好。</p></div>
            </div>
            <RouterLink to="/fridge" class="expiring-more">管理全部库存 <ArrowRight :size="15" /></RouterLink>
          </section>

          <div class="kitchen-tip">
            <span class="tip-leaf" aria-hidden="true"></span>
            <p class="tip-title">过日子的小提醒</p>
            <p>临期不等于坏了，先看看状态、闻闻气味。拿不准的食材，别勉强下锅。</p>
          </div>
        </aside>
      </div>
    </template>
  </div>
</template>

<style scoped>
.dash-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 26px;
}

.today-line {
  display: flex;
  align-items: center;
  gap: 7px;
  margin-bottom: 10px;
  color: var(--muted);
  font-size: 13px;
  letter-spacing: 0.03em;
}

.today-line svg {
  color: var(--orange-deep);
}

.dash-greeting h1 {
  font-size: clamp(30px, 3.6vw, 43px);
  line-height: 1.32;
  color: var(--pine-deep);
}

.dash-sub {
  margin-top: 9px;
  color: var(--muted);
  font-size: 14.5px;
}

.refresh-error {
  margin-bottom: 16px;
  align-items: center;
}

.refresh-error .btn-link {
  margin-left: auto;
}

.dash-skeleton-wrap {
  padding: 26px;
}

.dash-skeleton-strip {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.sk-metric { height: 74px; }

.dash-skeleton-cols {
  display: grid;
  grid-template-columns: minmax(0, 1.65fr) minmax(280px, 0.75fr);
  gap: 22px;
  margin-top: 22px;
}

.sk-feature { height: 480px; }
.sk-side { height: 380px; }

.ledger {
  display: grid;
  grid-template-columns: 0.92fr 1.25fr 1.22fr 1.2fr;
  overflow: hidden;
  margin-bottom: 24px;
  border-radius: 20px;
}

.ledger-cell {
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: center;
  min-height: 122px;
  padding: 20px 23px;
  transition: background 0.18s ease;
}

.ledger-cell + .ledger-cell::before {
  content: "";
  position: absolute;
  left: 0;
  top: 24px;
  bottom: 24px;
  width: 1px;
  background: var(--line);
}

.ledger-cell:hover {
  background: #fcf8ee;
}

.ledger-first {
  flex-direction: row;
  align-items: center;
  justify-content: flex-start;
  gap: 12px;
  background: #f1f5eb;
}

.ledger-first:hover {
  background: #eaf0e3;
}

.ledger-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  flex: none;
  border-radius: 14px;
  background: var(--pine);
  color: #fffaf0;
}

.ledger-words {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.ledger-words small {
  color: var(--muted);
  font-size: 12px;
  letter-spacing: 0.03em;
}

.ledger-words strong {
  color: var(--ink);
  font-family: var(--font-serif);
  font-size: 30px;
  line-height: 1.35;
  font-weight: 700;
}

.ledger-words strong.is-warn {
  color: #a06922;
}

.ledger-words strong i {
  margin-left: 5px;
  font-family: var(--font-sans);
  font-size: 12.5px;
  font-style: normal;
  font-weight: 500;
  color: var(--muted);
}

.ledger-foot {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  margin-top: 4px;
  color: #8a9083;
  font-size: 11.5px;
  line-height: 1.5;
}

.ledger-foot.is-danger { color: var(--red); }
.ledger-foot.is-good { color: var(--pine); }

.dash-columns {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 334px;
  gap: 24px;
  align-items: start;
}

.dash-main {
  display: flex;
  flex-direction: column;
  gap: 26px;
  min-width: 0;
}

.pick-feature {
  display: grid;
  grid-template-columns: minmax(250px, 41%) minmax(0, 1fr);
  overflow: hidden;
  min-height: 475px;
}

.pick-art {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 36px 20px 28px;
  overflow: hidden;
}

.pick-art::before {
  content: "";
  position: absolute;
  width: 260px;
  height: 260px;
  top: 50%;
  left: 50%;
  border-radius: 50%;
  border: 1px dashed rgba(93, 109, 76, 0.22);
  transform: translate(-50%, -46%);
}

.pick-art.art-home { background: #f6e6d2; }
.pick-art.art-veg { background: #e6edda; }
.pick-art.art-soup { background: #f8edd1; }
.pick-art.art-cold { background: #e7eee2; }
.pick-art.art-staple { background: #f3e8d2; }

.pick-art .dish-art {
  position: relative;
  z-index: 1;
  max-width: 340px;
  filter: drop-shadow(0 18px 18px rgba(89, 62, 33, 0.09));
}

.score-seal {
  position: absolute;
  z-index: 2;
  right: 18px;
  bottom: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 73px;
  height: 73px;
  border-radius: 50%;
  background: var(--pine);
  color: #fffaf0;
  box-shadow: 0 8px 18px -9px rgba(36, 75, 58, 0.68);
  transform: rotate(5deg);
}

.score-seal strong {
  font-family: var(--font-serif);
  font-size: 24px;
  line-height: 1.15;
}

.score-seal small {
  margin-top: 2px;
  font-size: 10px;
  letter-spacing: 0.06em;
  opacity: 0.78;
}

.pick-content {
  display: flex;
  flex-direction: column;
  padding: 31px 31px 26px;
  min-width: 0;
}

.pick-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 2px;
}

.pick-content h2 {
  margin-top: 13px;
  color: var(--ink);
  font-size: clamp(27px, 2.3vw, 34px);
  line-height: 1.35;
}

.pick-desc {
  margin-top: 9px;
  color: #687268;
  font-size: 13.5px;
  line-height: 1.85;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.pick-facts {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 16px;
  margin-top: 15px;
  color: #536359;
  font-size: 12.5px;
}

.pick-facts span {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.pick-facts svg {
  color: var(--pine-mid);
}

.pick-reasons {
  margin-top: 18px;
  padding: 13px 15px;
  border-radius: 13px;
  background: #f8f4e9;
}

.reasons-label {
  margin-bottom: 4px;
  color: #8f8a78;
  font-size: 11px;
  letter-spacing: 0.1em;
}

.pick-reasons ul {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.pick-reasons li {
  display: flex;
  align-items: flex-start;
  gap: 7px;
  color: #44564a;
  font-size: 12.5px;
  line-height: 1.65;
}

.pick-reasons li span {
  flex: none;
  width: 5px;
  height: 5px;
  margin-top: 7px;
  border-radius: 50%;
  background: var(--orange);
}

.score-parts {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin-top: 14px;
}

.score-parts div {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 4px;
  padding: 6px 9px;
  border: 1px solid #ede4d1;
  border-radius: 9px;
}

.score-parts small {
  color: var(--muted);
  font-size: 11px;
  white-space: nowrap;
}

.score-parts strong {
  color: var(--pine-deep);
  font-size: 13px;
  font-variant-numeric: tabular-nums;
}

.pick-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: auto;
  padding-top: 20px;
}

.spinner.small-dark {
  width: 15px;
  height: 15px;
  border-width: 2px;
}

.pick-empty {
  grid-column: 1 / -1;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  padding: 20px;
}

.section-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 13px;
}

.section-head h2 {
  font-size: 21px;
  color: var(--ink);
}

.section-head p {
  margin-top: 3px;
  color: var(--muted);
  font-size: 12.5px;
}

.section-head .btn-link {
  flex: none;
  font-size: 12.5px;
}

.more-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.mini-pick {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border-radius: 19px;
}

.mini-art {
  position: relative;
  padding: 12px 20px 0;
  overflow: hidden;
}

.mini-art.art-home { background: #f8ebdc; }
.mini-art.art-veg { background: #eaf0de; }
.mini-art.art-soup { background: #faf0d8; }
.mini-art.art-cold { background: #eaf0e5; }
.mini-art.art-staple { background: #f6ecd8; }

.mini-art .dish-art {
  max-height: 150px;
  margin: 0 auto;
}

.mini-score {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 3px 9px;
  border-radius: 8px;
  background: rgba(255, 253, 247, 0.86);
  color: var(--pine-deep);
  font-family: var(--font-serif);
  font-size: 16px;
  font-weight: 700;
}

.mini-score small {
  margin-left: 2px;
  font-family: var(--font-sans);
  font-size: 10px;
  font-weight: 500;
  color: var(--muted);
}

.mini-body {
  display: flex;
  flex-direction: column;
  padding: 14px 18px 17px;
  flex: 1;
}

.mini-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.mini-top h3 {
  font-size: 18px;
  line-height: 1.45;
  color: var(--ink);
}

.mini-top .tag {
  flex: none;
  font-size: 11px;
}

.mini-meta {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-top: 5px;
  color: var(--muted);
  font-size: 12px;
}

.mini-meta svg {
  color: var(--pine-mid);
}

.mini-meta span {
  width: 3px;
  height: 3px;
  margin: 0 3px;
  border-radius: 50%;
  background: #c4bfae;
}

.mini-reason {
  margin-top: 10px;
  color: #5f6e62;
  font-size: 12.5px;
  line-height: 1.7;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.mini-link {
  display: inline-flex;
  align-items: center;
  align-self: flex-start;
  gap: 4px;
  margin-top: auto;
  padding-top: 13px;
  color: var(--pine);
  font-size: 12.5px;
  font-weight: 600;
}

.mini-link:hover {
  color: var(--orange-deep);
}

.dash-side {
  display: flex;
  flex-direction: column;
  gap: 18px;
  min-width: 0;
}

.expiring-panel {
  padding: 24px 22px 16px;
}

.expiring-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.expiring-head h2 {
  font-size: 21px;
  color: var(--ink);
}

.expiring-head p {
  margin-top: 4px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.6;
}

.expiring-count {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 30px;
  height: 30px;
  padding: 0 8px;
  flex: none;
  border-radius: 10px;
  background: var(--amber-soft);
  color: #92631c;
  font-family: var(--font-serif);
  font-size: 16px;
  font-weight: 700;
}

.expiring-row {
  display: flex;
  align-items: flex-start;
  gap: 11px;
  padding: 13px 0;
  border-top: 1px solid #f0e8d9;
}

.expiring-row .food-glyph {
  width: 38px;
  height: 38px;
  border-radius: 11px;
}

.expiring-info {
  flex: 1;
  min-width: 0;
}

.expiring-name {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 8px;
}

.expiring-name strong {
  color: var(--ink);
  font-size: 14px;
  font-weight: 600;
}

.expiring-name > span {
  flex: none;
  color: var(--muted);
  font-size: 12px;
}

.expiring-date {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px 7px;
  margin-top: 6px;
}

.expiring-date .badge {
  min-height: 20px;
  padding: 0 6px;
  font-size: 11px;
  border-radius: 6px;
}

.days-text {
  color: #7a8175;
  font-size: 11.5px;
  line-height: 1.5;
}

.expiring-clear {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 17px 4px 23px;
  border-top: 1px solid #f0e8d9;
}

.clear-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 46px;
  height: 46px;
  flex: none;
  border-radius: 50%;
  background: var(--pine-soft);
  color: var(--pine);
}

.expiring-clear strong {
  display: block;
  font-size: 13.5px;
  font-weight: 600;
}

.expiring-clear p {
  margin-top: 2px;
  color: var(--muted);
  font-size: 12px;
}

.expiring-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  padding: 12px 6px 3px;
  border-top: 1px solid #f0e8d9;
  color: var(--pine);
  font-size: 12.5px;
  font-weight: 600;
}

.expiring-more:hover {
  color: var(--orange-deep);
}

.kitchen-tip {
  position: relative;
  padding: 22px 23px 23px;
  border-radius: 20px;
  background: #e8eddb;
  overflow: hidden;
}

.kitchen-tip::after {
  content: "";
  position: absolute;
  right: -34px;
  bottom: -48px;
  width: 138px;
  height: 138px;
  border-radius: 50%;
  border: 22px solid rgba(255, 253, 247, 0.3);
}

.tip-title {
  position: relative;
  z-index: 1;
  margin-bottom: 7px;
  color: var(--pine-deep);
  font-family: var(--font-serif);
  font-size: 16px;
  font-weight: 700;
}

.kitchen-tip > p:last-child {
  position: relative;
  z-index: 1;
  max-width: 250px;
  color: #5c6f5c;
  font-size: 12.5px;
  line-height: 1.85;
}

@media (max-width: 1260px) {
  .pick-feature {
    grid-template-columns: minmax(220px, 39%) minmax(0, 1fr);
  }

  .pick-content {
    padding: 26px 24px 23px;
  }

  .score-parts {
    display: none;
  }
}

@media (max-width: 1120px) {
  .dash-columns {
    grid-template-columns: minmax(0, 1fr) 300px;
  }

  .ledger {
    grid-template-columns: repeat(2, 1fr);
  }

  .ledger-cell:nth-child(3)::before {
    display: none;
  }

  .ledger-cell:nth-child(n + 3) {
    border-top: 1px solid var(--line);
  }

  .pick-feature {
    grid-template-columns: 1fr;
  }

  .pick-art {
    min-height: 220px;
    padding: 28px 20px 6px;
  }

  .pick-art .dish-art {
    max-width: 265px;
  }

  .pick-art::before {
    width: 220px;
    height: 220px;
    transform: translate(-50%, -44%);
  }

  .score-seal {
    right: 24px;
    bottom: 16px;
  }

  .pick-actions {
    margin-top: 18px;
  }

  .more-grid {
    grid-template-columns: 1fr;
  }

  .mini-pick {
    flex-direction: row;
  }

  .mini-art {
    width: 42%;
    flex: none;
    display: flex;
    align-items: center;
    padding: 8px 10px;
  }
}

@media (max-width: 900px) {
  .dash-columns {
    grid-template-columns: 1fr;
  }

  .dash-side {
    display: grid;
    grid-template-columns: minmax(0, 1.2fr) minmax(0, 0.8fr);
    align-items: start;
  }
}

@media (max-width: 680px) {
  .dash-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
    margin-bottom: 20px;
  }

  .dash-greeting h1 {
    font-size: 30px;
  }

  .dash-sub {
    font-size: 13px;
  }

  .dash-header .page-actions {
    width: 100%;
  }

  .dash-header .page-actions .btn {
    flex: 1;
  }

  .ledger {
    grid-template-columns: 1fr 1fr;
    margin-bottom: 17px;
  }

  .ledger-first {
    grid-column: 1 / -1;
  }

  .ledger-cell {
    min-height: 104px;
    padding: 16px 15px;
  }

  .ledger-cell:nth-child(3)::before {
    display: block;
    top: 18px;
    bottom: 18px;
  }

  .ledger-cell:nth-child(3) {
    border-top: 0;
  }

  .ledger-first {
    border-bottom: 1px solid var(--line);
  }

  .ledger-cell:nth-child(4) {
    border-top: 1px solid var(--line);
  }

  .ledger-words strong {
    font-size: 25px;
  }

  .ledger-foot {
    font-size: 10.5px;
    line-height: 1.4;
  }

  .ledger-foot svg {
    display: none;
  }

  .dash-side {
    display: flex;
  }

  .pick-content {
    padding: 21px 20px 20px;
  }

  .pick-actions .btn {
    flex: 1;
  }

  .score-parts {
    display: grid;
  }

  .mini-pick {
    flex-direction: column;
  }

  .mini-art {
    width: 100%;
    padding: 6px 20px 0;
  }

  .mini-art .dish-art {
    max-height: 150px;
  }

  .section-head {
    align-items: center;
  }

  .section-head p {
    display: none;
  }
}
</style>
