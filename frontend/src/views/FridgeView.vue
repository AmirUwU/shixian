<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import {
  ArrowRight,
  CalendarDays,
  CircleAlert,
  Leaf,
  Pencil,
  Plus,
  Refrigerator,
  Search,
  SlidersHorizontal,
  Trash2,
  X,
} from '@lucide/vue'
import BaseModal from '../components/BaseModal.vue'
import EmptyState from '../components/EmptyState.vue'
import FoodGlyph from '../components/FoodGlyph.vue'
import PageHeader from '../components/PageHeader.vue'
import { fridgeApi, ingredientApi } from '../api'
import { meta } from '../stores/meta'
import { askConfirm } from '../composables/confirm'
import { toast } from '../composables/toast'
import { addDays, daysText, formatDateShort, formatQty, STATUS_TEXT, toISODate, todayISO } from '../utils/format'

const route = useRoute()
const router = useRouter()

const items = ref([])
const ingredients = ref([])
const loading = ref(true)
const loadError = ref('')
const ingredientError = ref('')
const keyword = ref('')
const category = ref('')
const status = ref('')
let controller = null

const modalOpen = ref(false)
const editing = ref(null)
const saving = ref(false)
const deletingId = ref(null)
const formError = ref('')
const expireTouched = ref(false)
const errors = reactive({ ingredientId: '', quantity: '', purchaseDate: '', expireDate: '' })
const form = reactive({ ingredientId: '', quantity: '1', purchaseDate: todayISO(), expireDate: '' })

const statusFilters = [
  { value: '', label: '全部' },
  { value: 'expiring', label: '临期' },
  { value: 'expired', label: '已过期' },
  { value: 'normal', label: '新鲜' },
]

const categories = computed(() => meta.state.data?.ingredientCategories || [])
const selectedIngredient = computed(() => ingredients.value.find((item) => item.id === form.ingredientId) || null)
const groupedIngredients = computed(() => {
  const groups = new Map()
  for (const item of ingredients.value) {
    if (!groups.has(item.category)) groups.set(item.category, [])
    groups.get(item.category).push(item)
  }
  return Array.from(groups, ([label, options]) => ({ label, options }))
})

const sortedItems = computed(() => {
  const order = { expired: 0, expiring: 1, normal: 2 }
  return [...items.value].sort((a, b) => {
    const diff = (order[a.status] ?? 3) - (order[b.status] ?? 3)
    if (diff !== 0) return diff
    return String(a.expireDate).localeCompare(String(b.expireDate)) || a.ingredientName.localeCompare(b.ingredientName, 'zh-CN')
  })
})

const filteredItems = computed(() => {
  const kw = keyword.value.trim().toLowerCase()
  return sortedItems.value.filter((item) => {
    if (kw && !item.ingredientName.toLowerCase().includes(kw)) return false
    if (category.value && item.category !== category.value) return false
    if (status.value && item.status !== status.value) return false
    return true
  })
})

const totalKinds = computed(() => new Set(items.value.map((item) => item.ingredientId)).size)
const summary = computed(() => {
  const result = { normal: 0, expiring: 0, expired: 0 }
  for (const item of items.value) result[item.status] = (result[item.status] || 0) + 1
  return result
})
const hasFilters = computed(() => !!(keyword.value.trim() || category.value || status.value))
const modalTitle = computed(() => (editing.value ? '调整这条库存' : '记一笔库存'))
const modalSubtitle = computed(() => (editing.value ? '食材本身不变，可以更新数量、购买日期和到期日。' : '记下买了什么、买了多少、什么时候到期。'))

function badgeClass(statusValue) {
  if (statusValue === 'expired') return 'badge-expired'
  if (statusValue === 'expiring') return 'badge-expiring'
  return 'badge-fresh'
}

async function load() {
  controller?.abort()
  controller = new AbortController()
  loading.value = true
  loadError.value = ''
  try {
    const [fridgeItems, ingredientList] = await Promise.all([
      fridgeApi.list({}, controller.signal),
      ingredientApi.list(),
    ])
    items.value = fridgeItems || []
    ingredients.value = ingredientList || []
    ingredientError.value = ''
  } catch (error) {
    if (error?.name === 'AbortError' || error?.code === 'ERR_CANCELED') return
    loadError.value = error?.message || '暂时没能读到库存'
  } finally {
    loading.value = false
  }
}

async function retryIngredients() {
  ingredientError.value = ''
  try {
    ingredients.value = (await ingredientApi.list()) || []
  } catch (error) {
    ingredientError.value = error?.message || '食材库暂时没能加载'
  }
}

function resetErrors() {
  errors.ingredientId = ''
  errors.quantity = ''
  errors.purchaseDate = ''
  errors.expireDate = ''
  formError.value = ''
}

function openCreate() {
  editing.value = null
  resetErrors()
  Object.assign(form, { ingredientId: '', quantity: '1', purchaseDate: todayISO(), expireDate: '' })
  expireTouched.value = false
  modalOpen.value = true
  if (ingredientError.value) retryIngredients()
}

function openEdit(item) {
  editing.value = item
  resetErrors()
  Object.assign(form, {
    ingredientId: item.ingredientId,
    quantity: String(item.quantity),
    purchaseDate: item.purchaseDate,
    expireDate: item.expireDate,
  })
  expireTouched.value = true
  modalOpen.value = true
}

function closeModal() {
  if (saving.value) return
  modalOpen.value = false
  if (route.query.add) router.replace({ path: '/fridge' })
}

function suggestedExpireDate(ingredient, purchaseDate) {
  if (!ingredient) return ''
  const start = /^\d{4}-\d{2}-\d{2}$/.test(purchaseDate || '') ? purchaseDate : todayISO()
  return toISODate(addDays(start, ingredient.defaultShelfLifeDays))
}

function onIngredientChange() {
  errors.ingredientId = ''
  if(!editing.value && !expireTouched.value) {
    form.expireDate = suggestedExpireDate(selectedIngredient.value, form.purchaseDate)
  }
}

function onPurchaseDateChange() {
  errors.purchaseDate = ''
  if (!editing.value && !expireTouched.value) {
    form.expireDate = suggestedExpireDate(selectedIngredient.value, form.purchaseDate)
  }
}

function useSuggestedDate() {
  if (!selectedIngredient.value) return
  form.expireDate = suggestedExpireDate(selectedIngredient.value, form.purchaseDate)
  expireTouched.value = false
  errors.expireDate = ''
}

function validate() {
  resetErrors()
  if (!form.ingredientId) errors.ingredientId = '请选择食材'
  const rawQty = String(form.quantity).trim()
  const qty = Number(rawQty)
  if (!rawQty) errors.quantity = '请输入数量'
  else if (!/^\d+(\.\d{1,2})?$/.test(rawQty) || !Number.isFinite(qty) || qty <= 0) errors.quantity = '请输入大于 0 的数量，最多保留两位小数'
  else if (qty > 99999999) errors.quantity = '数量太大了，请检查一下'
  if (!form.purchaseDate) errors.purchaseDate = '请选择购买日期'
  if (!form.expireDate) errors.expireDate = '请选择到期日'
  else if (form.purchaseDate && form.expireDate < form.purchaseDate) errors.expireDate = '到期日不能早于购买日期'
  return !errors.ingredientId && !errors.quantity && !errors.purchaseDate && !errors.expireDate
}

async function save() {
  if (saving.value || !validate()) return
  saving.value = true
  try {
    const payload = {
      quantity: Number(String(form.quantity).trim()),
      purchaseDate: form.purchaseDate,
      expireDate: form.expireDate,
    }
    if (editing.value) {
      await fridgeApi.update(editing.value.id, payload)
      toast.success('库存已经更新')
    } else {
      await fridgeApi.create({ ingredientId: form.ingredientId, ...payload })
      toast.success('记好了，这一份已经放进冰箱')
    }
    modalOpen.value = false
    if (route.query.add) router.replace({ path: '/fridge' })
    await load()
  } catch (error) {
    formError.value = error?.message || '没有保存成功，请稍后再试'
  } finally {
    saving.value = false
  }
}

async function removeItem(item) {
  if (deletingId.value) return
  const confirmed = await askConfirm({
    title: `要把${item.ingredientName}从库存里移除吗？`,
    message: `这次记录的 ${formatQty(item.quantity)} ${item.unit} 会被删掉，之后的配菜推荐也不会再把它算作现有库存。`,
    confirmText: '移除库存',
    cancelText: '先留着',
    tone: 'danger',
  })
  if (!confirmed) return
  deletingId.value = item.id
  try {
    await fridgeApi.remove(item.id)
    toast.success(`已移除${item.ingredientName}`)
    await load()
  } catch (error) {
    toast.error(error?.message || '没能移除，请稍后再试')
  } finally {
    deletingId.value = null
  }
}

function clearFilters() {
  keyword.value = ''
  category.value = ''
  status.value = ''
}

onMounted(async () => {
  await load()
  if (route.query.add === '1' && !loadError.value) openCreate()
})
onBeforeUnmount(() => controller?.abort())
</script>

<template>
  <div class="page fridge-page">
    <PageHeader title="冰箱库存" description="把买回来的食材记下来。数量、购买日和到期日清清楚楚，临期食材先安排。">
      <RouterLink to="/ingredients" class="btn btn-secondary"><SlidersHorizontal :size="17" /><span>管理食材库</span></RouterLink>
      <button type="button" class="btn btn-primary" :disabled="loading && !items.length" @click="openCreate"><Plus :size="18" /><span>记一笔库存</span></button>
    </PageHeader>

    <div v-if="loading && !items.length" class="panel">
      <div class="loading-state"><span class="spinner"></span><span>正在打开冰箱看看…</span></div>
    </div>

    <div v-else-if="loadError && !items.length" class="panel load-error" role="alert">
      <CircleAlert :size="34" />
      <h3>冰箱门暂时打不开</h3>
      <p>{{ loadError }}</p>
      <button type="button" class="btn btn-primary btn-sm" @click="load">再试一次</button>
    </div>

    <template v-else>
      <section class="fridge-board panel" aria-label="库存概况与筛选">
        <div class="fridge-board-top">
          <div class="fridge-total">
            <span class="fridge-icon"><Refrigerator :size="26" /></span>
            <div>
              <p>冰箱里现在有</p>
              <strong><b class="num">{{ items.length }}</b> 批食材<span v-if="items.length">，共 {{ totalKinds }} 种</span></strong>
            </div>
          </div>
          <div class="fridge-counts">
            <button type="button" class="count-cell" :class="{ active: status === '' }" @click="status = ''">
              <small>全部批次</small><strong class="num">{{ items.length }}</strong>
            </button>
            <button type="button" class="count-cell is-fresh" :class="{ active: status === 'normal' }" @click="status = 'normal'">
              <small>新鲜</small><strong class="num">{{ summary.normal }}</strong>
            </button>
            <button type="button" class="count-cell is-expiring" :class="{ active: status === 'expiring' }" @click="status = 'expiring'">
              <small>临期</small><strong class="num">{{ summary.expiring }}</strong>
            </button>
            <button type="button" class="count-cell is-expired" :class="{ active: status === 'expired' }" @click="status = 'expired'">
              <small>已过期</small><strong class="num">{{ summary.expired }}</strong>
            </button>
          </div>
        </div>
        <div class="fridge-filters">
          <div class="search-box">
            <Search :size="17" aria-hidden="true" />
            <input v-model="keyword" type="search" placeholder="找找冰箱里的食材" aria-label="按食材名称搜索库存" />
            <button v-if="keyword" type="button" class="search-clear" aria-label="清空搜索" @click="keyword = ''"><X :size="14" /></button>
          </div>
          <select v-model="category" class="select category-select" aria-label="按食材分类筛选">
            <option value="">全部分类</option>
            <option v-for="item in categories" :key="item" :value="item">{{ item }}</option>
          </select>
          <div class="status-pills" role="group" aria-label="按状态筛选">
            <button v-for="item in statusFilters" :key="item.value" type="button" class="status-pill" :class="{ active: status === item.value }" @click="status = item.value">{{ item.label }}</button>
          </div>
          <button v-if="hasFilters" type="button" class="btn btn-ghost btn-sm clear-btn" @click="clearFilters">清空筛选</button>
        </div>
      </section>

      <div v-if="loadError" class="form-error refresh-error" role="alert">
        <CircleAlert :size="16" /><span>{{ loadError }}</span>
        <button type="button" class="btn-link" @click="load">重新加载</button>
      </div>

      <section v-if="!items.length" class="panel">
        <EmptyState title="冰箱账本还是空的" text="先记下刚买回来的一样食材吧。没有库存时，配菜推荐也无从下手。">
          <template #art><Refrigerator :size="36" :stroke-width="1.5" /></template>
          <button type="button" class="btn btn-primary" @click="openCreate"><Plus :size="17" /> 记第一笔库存</button>
        </EmptyState>
      </section>

      <section v-else-if="!filteredItems.length" class="panel">
        <EmptyState title="没有符合条件的库存" text="换个关键词，或者把筛选条件放宽一点再看看。">
          <template #art><Search :size="32" :stroke-width="1.5" /></template>
          <button type="button" class="btn btn-secondary" @click="clearFilters">清空筛选</button>
        </EmptyState>
      </section>

      <section v-else class="stock-panel" aria-label="库存列表">
        <div class="stock-head">
          <div class="stock-title">
            <h2>食材清单</h2>
            <span v-if="hasFilters" class="filter-count">筛出 {{ filteredItems.length }} / {{ items.length }} 批</span>
          </div>
          <p class="stock-legend"><Leaf :size="14" /> 到期日当天到期；剩余 3 天以内记为临期</p>
        </div>

        <div class="stock-table panel">
          <div class="stock-row stock-table-head" aria-hidden="true">
            <span>食材</span><span>数量</span><span>购买日期</span><span>到期日期</span><span>状态</span><span class="align-right">操作</span>
          </div>
          <div
            v-for="item in filteredItems"
            :key="item.id"
            class="stock-row"
            :class="[`status-${item.status}`, { 'is-deleting': deletingId === item.id }]"
          >
            <div class="stock-food">
              <FoodGlyph :category="item.category" :size="21" />
              <div class="stock-food-words">
                <strong>{{ item.ingredientName }}</strong>
                <small>{{ item.category }}</small>
              </div>
            </div>
            <div class="stock-qty" data-label="数量">
              <strong class="num">{{ formatQty(item.quantity) }}</strong><span>{{ item.unit }}</span>
            </div>
            <div class="stock-date" data-label="购买">
              <span class="mobile-label">购买</span>{{ formatDateShort(item.purchaseDate) }}
            </div>
            <div class="stock-date" data-label="到期">
              <span class="mobile-label">到期</span><CalendarDays :size="14" class="desktop-date-icon" />{{ formatDateShort(item.expireDate) }}
            </div>
            <div class="stock-status">
              <span class="badge" :class="badgeClass(item.status)">{{ STATUS_TEXT[item.status] || item.status }}</span>
              <small>{{ daysText(item.daysLeft) }}</small>
            </div>
            <div class="stock-actions">
              <button type="button" class="icon-btn" :aria-label="`编辑${item.ingredientName}`" :title="`编辑${item.ingredientName}`" :disabled="deletingId === item.id" @click="openEdit(item)"><Pencil :size="17" /></button>
              <button type="button" class="icon-btn is-danger" :aria-label="`移除${item.ingredientName}`" :title="`移除${item.ingredientName}`" :disabled="deletingId === item.id" @click="removeItem(item)">
                <span v-if="deletingId === item.id" class="spinner spinner-xs"></span>
                <Trash2 v-else :size="17" />
              </button>
            </div>
          </div>
        </div>

        <div v-if="summary.expired > 0" class="expired-note soft-note is-danger">
          <CircleAlert :size="17" />
          <span>有 {{ summary.expired }} 批食材已过到期日。“过期”是日期提醒，不代表一定变质；请先检查状态和气味，拿不准就不要食用。</span>
        </div>
      </section>

      <div class="fridge-foot-link">
        <RouterLink to="/shopping" class="btn-link">买回来哪些食材？去购物清单勾选并入库 <ArrowRight :size="15" /></RouterLink>
      </div>
    </template>

    <BaseModal :open="modalOpen" :title="modalTitle" :subtitle="modalSubtitle" width="570px" :busy="saving" @close="closeModal">
      <form id="fridge-form" class="fridge-form" novalidate @submit.prevent="save">
        <div v-if="formError" class="form-error" role="alert"><CircleAlert :size="16" /><span>{{ formError }}</span></div>
        <div v-if="ingredientError" class="form-error" role="alert">
          <CircleAlert :size="16" /><span>{{ ingredientError }}</span>
          <button type="button" class="btn-link" @click="retryIngredients">重新加载食材</button>
        </div>
        <div class="field">
          <label for="fridge-ingredient">食材<span class="required">*</span></label>
          <select
            id="fridge-ingredient"
            v-model="form.ingredientId"
            class="select"
            :class="{ 'is-invalid': errors.ingredientId }"
            :disabled="!!editing"
            data-autofocus
            @change="onIngredientChange"
          >
            <option value="" disabled>选择要记录的一种食材</option>
            <optgroup v-for="group in groupedIngredients" :key="group.label" :label="group.label">
              <option v-for="item in group.options" :key="item.id" :value="item.id">{{ item.name }}（{{ item.defaultUnit }}）</option>
            </optgroup>
          </select>
          <span v-if="errors.ingredientId" class="field-error">{{ errors.ingredientId }}</span>
          <span v-else-if="editing" class="field-hint">食材已固定，如需换成别的食材，请移除后重新记一笔。</span>
          <span v-else-if="selectedIngredient" class="field-hint">默认单位：{{ selectedIngredient.defaultUnit }} · 默认保质期：{{ selectedIngredient.defaultShelfLifeDays }} 天</span>
          <span v-else class="field-hint">没找到？可以先去「食材库」添加自己的食材。</span>
        </div>

        <div class="form-grid">
          <div class="field">
            <label for="fridge-quantity">数量<span class="required">*</span></label>
            <div class="input-with-unit">
              <input
                id="fridge-quantity"
                v-model="form.quantity"
                class="input"
                :class="{ 'is-invalid': errors.quantity }"
                type="text"
                inputmode="decimal"
                autocomplete="off"
                placeholder="比如 2 或 0.5"
                @input="errors.quantity = ''"
              />
              <span class="input-unit">{{ selectedIngredient?.defaultUnit || editing?.unit || '单位' }}</span>
            </div>
            <span v-if="errors.quantity" class="field-error">{{ errors.quantity }}</span>
          </div>
          <div class="field">
            <label for="fridge-expire">到期日<span class="required">*</span></label>
            <input id="fridge-expire" v-model="form.expireDate" class="input" :class="{ 'is-invalid': errors.expireDate }" type="date" @input="errors.expireDate = ''; expireTouched = true" />
            <span v-if="errors.expireDate" class="field-error">{{ errors.expireDate }}</span>
            <button
              v-else-if="!editing && selectedIngredient"
              type="button"
              class="suggest-link"
              @click="useSuggestedDate"
            >按购买日 + {{ selectedIngredient.defaultShelfLifeDays }} 天建议</button>
          </div>
          <div class="field span-2">
            <label for="fridge-purchase">购买日期<span class="required">*</span></label>
            <input id="fridge-purchase" v-model="form.purchaseDate" class="input" :class="{ 'is-invalid': errors.purchaseDate }" type="date" @input="errors.purchaseDate = ''; onPurchaseDateChange()" />
            <span v-if="errors.purchaseDate" class="field-error">{{ errors.purchaseDate }}</span>
            <span v-else class="field-hint">通常填今天或实际购买的那一天。到期日不能早于购买日期。</span>
          </div>
        </div>
      </form>
      <template #footer>
        <button type="button" class="btn btn-secondary" :disabled="saving" @click="closeModal">先不记了</button>
        <button type="submit" form="fridge-form" class="btn btn-primary" :disabled="saving">
          <span v-if="saving" class="spinner"></span>
          <span>{{ saving ? '正在放进冰箱…' : editing ? '保存这次调整' : '记进冰箱' }}</span>
        </button>
      </template>
    </BaseModal>
  </div>
</template>

<style scoped>
.fridge-board {
  overflow: hidden;
  margin-bottom: 24px;
}

.fridge-board-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 22px 25px 19px;
}

.fridge-total {
  display: flex;
  align-items: center;
  gap: 14px;
}

.fridge-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 52px;
  height: 52px;
  flex: none;
  border-radius: 16px;
  background: var(--pine-soft);
  color: var(--pine);
}

.fridge-total p {
  color: var(--muted);
  font-size: 12px;
}

.fridge-total strong {
  color: var(--ink);
  font-size: 14px;
  font-weight: 500;
}

.fridge-total strong b {
  margin-right: 3px;
  font-family: var(--font-serif);
  font-size: 29px;
  font-weight: 700;
  color: var(--pine-deep);
  line-height: 1.2;
}

.fridge-counts {
  display: flex;
  align-items: stretch;
  gap: 2px;
  padding: 4px;
  border-radius: 14px;
  background: #f5f0e3;
}

.count-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1px;
  min-width: 68px;
  padding: 7px 10px;
  border-radius: 10px;
  transition: background 0.16s ease, box-shadow 0.16s ease;
}

.count-cell small {
  font-size: 11px;
  color: var(--muted);
  white-space: nowrap;
}

.count-cell strong {
  font-family: var(--font-serif);
  font-size: 20px;
  line-height: 1.3;
  color: var(--ink);
}

.count-cell:hover {
  background: rgba(255, 253, 248, 0.65);
}

.count-cell.active {
  background: var(--card);
  box-shadow: 0 3px 9px -5px rgba(56, 55, 37, 0.35);
}

.count-cell.is-fresh strong { color: var(--pine); }
.count-cell.is-expiring strong { color: #a36c22; }
.count-cell.is-expired strong { color: var(--red); }

.fridge-filters {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  padding: 15px 24px;
  background: #fbf8f0;
  border-top: 1px solid #f0e9db;
}

.search-box {
  position: relative;
  display: flex;
  align-items: center;
  width: 245px;
  flex: 0 1 245px;
}

.search-box > svg {
  position: absolute;
  left: 12px;
  color: #949889;
  pointer-events: none;
}

.search-box input {
  width: 100%;
  height: 40px;
  padding: 0 32px 0 37px;
  border: 1px solid var(--line-strong);
  border-radius: 11px;
  background: #fffdf8;
  font-size: 13px;
  outline: none;
}

.search-box input:focus {
  border-color: var(--pine-mid);
  box-shadow: 0 0 0 3px rgba(47, 93, 70, 0.1);
}

.search-box input::-webkit-search-cancel-button {
  display: none;
}

.search-clear {
  position: absolute;
  right: 7px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 7px;
  color: var(--muted);
}

.search-clear:hover {
  background: #f0eadc;
}

.category-select {
  width: 136px;
  height: 40px;
  font-size: 13px;
}

.status-pills {
  display: flex;
  align-items: center;
  gap: 2px;
  margin-left: auto;
}

.status-pill {
  padding: 6px 12px;
  border-radius: 9px;
  color: var(--muted);
  font-size: 12.5px;
  font-weight: 500;
  transition: color 0.16s ease, background 0.16s ease;
}

.status-pill:hover {
  color: var(--pine);
  background: #e9f0e4;
}

.status-pill.active {
  color: var(--pine-deep);
  background: #e1ebd9;
  font-weight: 600;
}

.clear-btn {
  color: var(--muted);
  font-size: 12px;
}

.refresh-error {
  margin-bottom: 16px;
  align-items: center;
}

.refresh-error .btn-link {
  margin-left: auto;
}

.stock-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 12px;
  padding: 0 4px;
}

.stock-title {
  display: flex;
  align-items: center;
  gap: 11px;
}

.stock-title h2 {
  font-size: 21px;
  color: var(--ink);
}

.filter-count {
  padding: 2px 8px;
  border-radius: 7px;
  background: var(--pine-soft);
  color: var(--pine);
  font-size: 11.5px;
  font-weight: 600;
}

.stock-legend {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: var(--muted);
  font-size: 12px;
}

.stock-legend svg {
  color: var(--pine-mid);
}

.stock-table {
  overflow: hidden;
}

.stock-row {
  display: grid;
  grid-template-columns: minmax(190px, 1.55fr) minmax(80px, 0.7fr) minmax(108px, 0.9fr) minmax(124px, 1fr) minmax(135px, 1.05fr) 88px;
  align-items: center;
  gap: 12px;
  padding: 15px 23px;
  border-bottom: 1px solid #f0e9db;
  transition: background 0.16s ease;
}

.stock-row:last-child {
  border-bottom: 0;
}

.stock-row:not(.stock-table-head):hover {
  background: #fdfaf3;
}

.stock-row.status-expiring {
  background: #fffcf5;
}

.stock-row.status-expiring:hover {
  background: #fff9ed;
}

.stock-row.status-expired {
  background: #fff9f5;
}

.stock-row.status-expired:hover {
  background: #fef5f0;
}

.stock-row.is-deleting {
  opacity: 0.58;
}

.stock-table-head {
  min-height: 42px;
  padding-top: 11px;
  padding-bottom: 11px;
  background: #f8f3e8;
  color: #898b7b;
  font-size: 11.5px;
  letter-spacing: 0.04em;
}

.align-right {
  text-align: right;
}

.stock-food {
  display: flex;
  align-items: center;
  gap: 11px;
  min-width: 0;
}

.stock-food .food-glyph {
  width: 42px;
  height: 42px;
  border-radius: 13px;
}

.stock-food-words {
  display: flex;
  flex-direction: column;
  line-height: 1.4;
  min-width: 0;
}

.stock-food-words strong {
  font-size: 14.5px;
  font-weight: 600;
  color: var(--ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.stock-food-words small {
  margin-top: 2px;
  font-size: 11.5px;
  color: var(--muted);
}

.stock-qty strong {
  font-size: 15px;
  font-weight: 600;
  color: var(--ink);
}

.stock-qty span {
  margin-left: 4px;
  font-size: 12px;
  color: var(--muted);
}

.stock-date {
  font-size: 13px;
  color: #566259;
  white-space: nowrap;
}

.desktop-date-icon {
  display: none;
}

.stock-status {
  display: flex;
  align-items: flex-start;
  flex-direction: column;
  gap: 3px;
}

.stock-status small {
  color: #8a8d7e;
  font-size: 11px;
  line-height: 1.4;
}

.stock-actions {
  display: flex;
  justify-content: flex-end;
  gap: 2px;
}

.stock-actions .icon-btn {
  width: 34px;
  height: 34px;
}

.spinner-xs {
  width: 15px;
  height: 15px;
  border-width: 2px;
}

.expired-note {
  margin-top: 15px;
}

.fridge-foot-link {
  margin-top: 18px;
  text-align: center;
}

.fridge-form {
  display: flex;
  flex-direction: column;
  gap: 17px;
}

.suggest-link {
  align-self: flex-start;
  color: var(--pine);
  font-size: 12px;
  font-weight: 500;
  text-decoration: underline;
  text-decoration-style: dotted;
  text-underline-offset: 3px;
  text-align: left;
}

.suggest-link:hover {
  color: var(--orange-deep);
}

.mobile-label {
  display: none;
}

@media (max-width: 1100px) {
  .fridge-board-top {
    flex-direction: column;
    align-items: stretch;
    gap: 15px;
  }

  .fridge-counts {
    align-self: flex-start;
  }

  .stock-row {
    grid-template-columns: minmax(165px, 1.4fr) minmax(70px, 0.65fr) minmax(94px, 0.85fr) minmax(105px, 0.9fr) minmax(116px, 1fr) 76px;
    gap: 8px;
    padding-left: 17px;
    padding-right: 17px;
  }

  .status-pills {
    margin-left: 0;
  }
}

@media (max-width: 820px) {
  .stock-table .stock-table-head {
    display: none;
  }

  .stock-table {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 13px;
    overflow: visible;
    background: transparent;
    border: 0;
    border-radius: 0;
    box-shadow: none;
  }

  .stock-row {
    position: relative;
    display: grid;
    grid-template-columns: 1fr auto;
    gap: 10px 12px;
    padding: 16px 16px 12px;
    border: 1px solid var(--line);
    border-radius: 17px;
    background: var(--card);
    box-shadow: var(--shadow-card);
  }

  .stock-row:last-child {
    border-bottom: 1px solid var(--line);
  }

  .stock-food {
    grid-column: 1 / 2;
  }

  .stock-qty {
    grid-column: 2 / 3;
    justify-self: end;
    align-self: center;
    padding: 3px 8px;
    border-radius: 8px;
    background: #f7f2e6;
  }

  .stock-date {
    grid-column: 1 / -1;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-top: 7px;
    border-top: 1px solid #f1ebde;
    font-size: 12px;
  }

  .stock-status {
    grid-column: 1 / 2;
    flex-direction: row;
    align-items: center;
    gap: 6px;
  }

  .stock-actions {
    grid-column: 2 / 3;
    grid-row: 4 / 5;
    justify-content: flex-end;
    margin: -3px -3px -1px 0;
  }

  .mobile-label {
    display: inline;
    color: var(--muted);
    font-size: 11.5px;
  }

  .stock-legend {
    display: none;
  }
}

@media (max-width: 680px) {
  .fridge-board {
    margin-bottom: 17px;
  }

  .fridge-board-top {
    padding: 17px 16px 14px;
  }

  .fridge-icon {
    width: 46px;
    height: 46px;
    border-radius: 14px;
  }

  .fridge-total strong b {
    font-size: 26px;
  }

  .fridge-counts {
    align-self: stretch;
    justify-content: space-between;
  }

  .count-cell {
    flex: 1;
    min-width: 0;
    padding-left: 4px;
    padding-right: 4px;
  }

  .fridge-filters {
    padding: 13px 15px;
    gap: 8px;
  }

  .search-box {
    flex: 1 1 100%;
    width: 100%;
  }

  .category-select {
    flex: 1;
    width: auto;
    height: 38px;
  }

  .status-pills {
    order: 3;
    width: 100%;
    margin-top: 1px;
    overflow-x: auto;
    scrollbar-width: none;
    -ms-overflow-style: none;
  }

  .status-pills::-webkit-scrollbar {
    display: none;
  }

  .status-pill {
    flex: 1;
    text-align: center;
    white-space: nowrap;
    padding: 6px 7px;
  }

  .clear-btn {
    order: 2;
  }

  .stock-table {
    grid-template-columns: 1fr;
  }

  .stock-head {
    padding: 0 2px;
  }
}
</style>
