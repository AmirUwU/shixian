<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import {
  CircleAlert,
  Clock,
  Leaf,
  Lock,
  Pencil,
  Plus,
  RotateCcw,
  Search,
  Sprout,
  Trash2,
} from '@lucide/vue'
import BaseModal from '../components/BaseModal.vue'
import EmptyState from '../components/EmptyState.vue'
import FoodGlyph from '../components/FoodGlyph.vue'
import PageHeader from '../components/PageHeader.vue'
import { ingredientApi } from '../api'
import { metaStore } from '../stores/meta'
import { askConfirm } from '../composables/confirm'
import { toast } from '../composables/toast'

const items = ref([])
const loading = ref(true)
const loadError = ref('')
const keyword = ref('')
const category = ref('')
const deletingId = ref(null)

const modalOpen = ref(false)
const editing = ref(null)
const saving = ref(false)
const formError = ref('')
const errors = reactive({ name: '', category: '', defaultUnit: '', defaultShelfLifeDays: '' })
const form = reactive({ name: '', category: '', defaultUnit: '', defaultShelfLifeDays: '' })

const meta = computed(() => metaStore.state.data)
const categories = computed(() => meta.value?.ingredientCategories || [])
const units = computed(() => meta.value?.units || [])
const mineCount = computed(() => items.value.filter((item) => item.mine).length)
const systemCount = computed(() => items.value.filter((item) => !item.mine).length)
const usedCategories = computed(() => {
  return categories.value
    .map((label) => ({ label, count: items.value.filter((item) => item.category === label).length }))
    .filter((entry) => entry.count > 0)
})
const visibleItems = computed(() => {
  const kw = keyword.value.trim().toLowerCase()
  return [...items.value]
    .filter((item) => {
      if (category.value && item.category !== category.value) return false
      if (kw && !`${item.name} ${item.category} ${item.defaultUnit}`.toLowerCase().includes(kw)) return false
      return true
    })
    .sort((a, b) => Number(b.mine) - Number(a.mine) || a.name.localeCompare(b.name, 'zh-CN'))
})
const hasFilters = computed(() => !!(keyword.value.trim() || category.value))
const modalTitle = computed(() => (editing.value ? '编辑自建食材' : '添加自建食材'))
const modalSubtitle = computed(() => (editing.value
  ? '修改后只影响之后新记的库存，已经写好的库存日期不会自动变化。'
  : '食材库里没有想用的？把它添进来，之后记录库存、加购物清单都能选到。'))

function clearError(field) {
  errors[field] = ''
  formError.value = ''
}

function clearFilters() {
  keyword.value = ''
  category.value = ''
}

async function load() {
  loading.value = true
  loadError.value = ''
  try {
    metaStore.load().catch(() => {})
    const list = await ingredientApi.list()
    items.value = list || []
  } catch (err) {
    loadError.value = err?.message || '食材库暂时没有加载出来'
  } finally {
    loading.value = false
  }
}

function resetErrors() {
  errors.name = ''
  errors.category = ''
  errors.defaultUnit = ''
  errors.defaultShelfLifeDays = ''
  formError.value = ''
}

function openCreate() {
  editing.value = null
  resetErrors()
  Object.assign(form, { name: '', category: '', defaultUnit: '', defaultShelfLifeDays: '' })
  modalOpen.value = true
}

function openEdit(item) {
  editing.value = item
  resetErrors()
  Object.assign(form, {
    name: item.name,
    category: item.category,
    defaultUnit: item.defaultUnit,
    defaultShelfLifeDays: String(item.defaultShelfLifeDays),
  })
  modalOpen.value = true
}

function closeModal() {
  if (saving.value) return
  modalOpen.value = false
}

function validate() {
  resetErrors()
  const name = String(form.name ?? '').trim()
  const shelfText = String(form.defaultShelfLifeDays ?? '').trim()
  if (!name) errors.name = '请输入食材名称'
  else if (name.length > 50) errors.name = '食材名称最多 50 个字'
  if (!form.category) errors.category = '请选择食材分类'
  if (!form.defaultUnit) errors.defaultUnit = '请选择默认单位'
  if (!shelfText) errors.defaultShelfLifeDays = '请输入默认保质期天数'
  else if (!/^\d+$/.test(shelfText)) errors.defaultShelfLifeDays = '保质期要填整数天数'
  else if (Number(shelfText) < 1 || Number(shelfText) > 3650) errors.defaultShelfLifeDays = '默认保质期要在 1 到 3650 天之间'
  return !Object.values(errors).some(Boolean)
}

async function submit() {
  if (saving.value) return
  if (!validate()) return
  saving.value = true
  formError.value = ''
  const body = {
    name: form.name.trim(),
    category: form.category,
    defaultUnit: form.defaultUnit,
    defaultShelfLifeDays: Number(form.defaultShelfLifeDays),
  }
  try {
    if (editing.value) {
      const saved = await ingredientApi.update(editing.value.id, body)
      const index = items.value.findIndex((item) => item.id === editing.value.id)
      if (index >= 0) items.value[index] = saved
      toast.success(`已更新自建食材「${saved.name}」`)
    } else {
      const saved = await ingredientApi.create(body)
      items.value.push(saved)
      toast.success(`「${saved.name}」已加进食材库`)
    }
    modalOpen.value = false
  } catch (err) {
    formError.value = err?.message || '没有保存成功，请稍后再试'
  } finally {
    saving.value = false
  }
}

async function remove(item) {
  if (deletingId.value) return
  const ok = await askConfirm({
    title: `删除自建食材「${item.name}」？`,
    message: `它的默认规格是 ${item.defaultUnit}、建议 ${item.defaultShelfLifeDays} 天内吃完。删除后，新增库存和新增购物项时不再能选到它。`,
    detail: '已经被菜谱、库存、购物清单或口味偏好引用的食材不能删除，会提示你先保留。',
    confirmText: '确认删除',
    cancelText: '先留着',
    tone: 'danger',
  })
  if (!ok) return
  deletingId.value = item.id
  try {
    await ingredientApi.remove(item.id)
    items.value = items.value.filter((row) => row.id !== item.id)
    if (category.value && !usedCategories.value.some((entry) => entry.label === category.value)) category.value = ''
    toast.info(`已删除自建食材「${item.name}」`)
  } catch (err) {
    toast.error(err?.message || '没有删除成功，请稍后再试')
  } finally {
    deletingId.value = null
  }
}

onMounted(load)
</script>

<template>
  <div class="page ingredients-page">
    <PageHeader title="食材库" description="按食材记库存更省事。这里维护每种食材的默认单位和保质期；自建食材只属于你，别人看不到。">
      <button type="button" class="btn btn-primary" @click="openCreate"><Plus :size="18" /> 添加自建食材</button>
    </PageHeader>

    <div v-if="loading" class="ing-loading" aria-label="正在加载食材库">
      <div class="skeleton sk-tool"></div>
      <div class="skeleton sk-table"></div>
    </div>

    <div v-else-if="loadError" class="panel load-error" role="alert">
      <CircleAlert :size="34" />
      <h3>食材库暂时没有打开</h3>
      <p>{{ loadError }}</p>
      <button type="button" class="btn btn-primary btn-sm" @click="load"><RotateCcw :size="15" /> 再试一次</button>
    </div>

    <template v-else>
      <section class="panel ing-tool-panel">
        <div class="ing-tool-row">
          <div class="search-field">
            <Search :size="17" aria-hidden="true" />
            <input v-model="keyword" type="search" placeholder="搜食材名、分类或单位" aria-label="搜索食材库" autocomplete="off" />
          </div>
          <div class="ing-counts" aria-live="polite">
            <span><strong class="num">{{ items.length }}</strong> 种食材</span>
            <i></i>
            <span>系统内置 <strong class="num">{{ systemCount }}</strong></span>
            <i></i>
            <span class="mine-count">我的自建 <strong class="num">{{ mineCount }}</strong></span>
          </div>
        </div>
        <div class="category-tabs" aria-label="按分类筛选食材">
          <button type="button" class="cat-tab" :class="{ active: category === '' }" :aria-pressed="category === ''" @click="category = ''">
            全部 <small>{{ items.length }}</small>
          </button>
          <button v-for="entry in usedCategories" :key="entry.label" type="button" class="cat-tab" :class="{ active: category === entry.label }" :aria-pressed="category === entry.label" @click="category = entry.label">
            {{ entry.label }} <small>{{ entry.count }}</small>
          </button>
        </div>
      </section>

      <section class="panel library-panel">
        <div class="library-head">
          <div class="library-title">
            <span class="library-icon"><Leaf :size="20" /></span>
            <div>
              <h2>食材档案</h2>
              <p v-if="hasFilters">筛选后找到 {{ visibleItems.length }} 种食材</p>
              <p v-else>这里的默认单位与天数，会在新建库存、从菜谱补缺料时自动带入。</p>
            </div>
          </div>
          <button v-if="hasFilters" type="button" class="btn-link" @click="clearFilters">清空筛选</button>
        </div>

        <div v-if="!items.length" class="ing-empty">
          <EmptyState title="食材库还是空的" text="可以先添加一种你常买的食材，记下它习惯的计量单位和大概能放多少天。">
            <template #art><Sprout :size="34" :stroke-width="1.5" /></template>
            <button type="button" class="btn btn-primary" @click="openCreate"><Plus :size="17" /> 添加第一种食材</button>
          </EmptyState>
        </div>
        <div v-else-if="!visibleItems.length" class="ing-empty">
          <EmptyState title="没有找到符合条件的食材" :text="`没有名称、分类或单位包含「${keyword.trim()}」的食材，换个词试试，或者清空筛选。`">
            <template #art><Search :size="31" :stroke-width="1.5" /></template>
            <button type="button" class="btn btn-secondary" @click="clearFilters">清空筛选</button>
            <button type="button" class="btn btn-primary" @click="openCreate"><Plus :size="17" /> 自建一种食材</button>
          </EmptyState>
        </div>

        <template v-else>
          <div class="ing-table-head" aria-hidden="true">
            <span>食材</span>
            <span>分类</span>
            <span>默认单位</span>
            <span>默认保质期</span>
            <span class="right">管理</span>
          </div>
          <ul class="ing-list">
            <li v-for="item in visibleItems" :key="item.id" :class="{ 'is-mine': item.mine, 'is-busy': deletingId === item.id }">
              <div class="ing-main">
                <FoodGlyph :category="item.category" :size="20" />
                <div class="ing-name">
                  <strong>{{ item.name }}</strong>
                  <span v-if="item.mine" class="mine-badge">自建</span>
                </div>
              </div>
              <div class="ing-category" data-label="分类"><span class="tag">{{ item.category }}</span></div>
              <div class="ing-unit" data-label="默认单位">{{ item.defaultUnit }}</div>
              <div class="ing-shelf" data-label="默认保质期"><Clock :size="14" /><span>约 <strong class="num">{{ item.defaultShelfLifeDays }}</strong> 天</span></div>
              <div class="ing-actions">
                <template v-if="item.mine">
                  <button type="button" class="btn btn-secondary btn-sm" :disabled="!!deletingId" @click="openEdit(item)"><Pencil :size="13" /> 编辑</button>
                  <button type="button" class="icon-btn is-danger" :disabled="!!deletingId" :aria-label="`删除自建食材 ${item.name}`" title="删除自建食材" @click="remove(item)">
                    <span v-if="deletingId === item.id" class="spinner spinner-xs"></span>
                    <Trash2 v-else :size="16" />
                  </button>
                </template>
                <span v-else class="locked-tip" title="系统内置食材由平台维护，不能修改或删除"><Lock :size="13" /> 平台维护</span>
              </div>
            </li>
          </ul>
        </template>
      </section>

      <p class="library-footnote">系统内置的食材和默认规格由平台维护，不能修改或删除；你自己的食材可以随时编辑或删除，但已被菜谱、库存、购物清单或口味偏好引用的自建食材会受保护，不能直接删掉。</p>
    </template>

    <BaseModal :open="modalOpen" :title="modalTitle" :subtitle="modalSubtitle" :busy="saving" width="540px" @close="closeModal">
      <form id="ingredient-form" class="ing-form" novalidate @submit.prevent="submit">
        <div class="field span-2">
          <label for="ing-name">食材名称<span class="required">*</span></label>
          <input id="ing-name" v-model="form.name" class="input" :class="{ 'is-invalid': errors.name }" type="text" maxlength="50" autocomplete="off" placeholder="例如：春笋、黑虎虾" data-autofocus @input="clearError('name')" />
          <p v-if="errors.name" class="field-error">{{ errors.name }}</p>
          <p v-else class="field-hint">用平时买菜时习惯叫的名字就好，最多 50 个字。</p>
        </div>
        <div class="field">
          <label for="ing-category">食材分类<span class="required">*</span></label>
          <select id="ing-category" v-model="form.category" class="select" :class="{ 'is-invalid': errors.category }" @change="clearError('category')">
            <option value="" disabled>选择分类</option>
            <option v-for="option in categories" :key="option" :value="option">{{ option }}</option>
          </select>
          <p v-if="errors.category" class="field-error">{{ errors.category }}</p>
        </div>
        <div class="field">
          <label for="ing-unit">默认单位<span class="required">*</span></label>
          <select id="ing-unit" v-model="form.defaultUnit" class="select" :class="{ 'is-invalid': errors.defaultUnit }" @change="clearError('defaultUnit')">
            <option value="" disabled>选择单位</option>
            <option v-for="option in units" :key="option" :value="option">{{ option }}</option>
          </select>
          <p v-if="errors.defaultUnit" class="field-error">{{ errors.defaultUnit }}</p>
          <p v-else class="field-hint">比如鸡蛋选「个」，牛奶选「毫升」。</p>
        </div>
        <div class="field span-2">
          <label for="ing-shelf">默认保质期<span class="required">*</span></label>
          <div class="input-with-unit shelf-input">
            <input id="ing-shelf" v-model="form.defaultShelfLifeDays" class="input" :class="{ 'is-invalid': errors.defaultShelfLifeDays }" type="number" min="1" max="3650" step="1" inputmode="numeric" placeholder="例如：7" @input="clearError('defaultShelfLifeDays')" />
            <span class="input-unit">天</span>
          </div>
          <p v-if="errors.defaultShelfLifeDays" class="field-error">{{ errors.defaultShelfLifeDays }}</p>
          <p v-else class="field-hint">指从采购入库当天算起，建议多少天内吃完。之后每次入库都会默认加上这个天数，单条库存仍可自行改日期。</p>
        </div>
        <div v-if="formError" class="form-error span-2" role="alert"><CircleAlert :size="16" /><span>{{ formError }}</span></div>
      </form>
      <template #footer>
        <button type="button" class="btn btn-secondary" :disabled="saving" @click="closeModal">取消</button>
        <button type="submit" form="ingredient-form" class="btn btn-primary" :disabled="saving">
          <span v-if="saving" class="spinner spinner-sm"></span>
          <span>{{ saving ? '正在保存…' : editing ? '保存修改' : '加进食材库' }}</span>
        </button>
      </template>
    </BaseModal>
  </div>
</template>

<style scoped>
.ing-loading {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.sk-tool { height: 140px; border-radius: 22px; }
.sk-table { height: 520px; border-radius: 22px; }

.spinner-sm {
  width: 16px;
  height: 16px;
  border-width: 2px;
}

.spinner-xs {
  width: 14px;
  height: 14px;
  border-width: 2px;
}

.ing-tool-panel {
  padding: 19px 22px 15px;
  margin-bottom: 18px;
}

.ing-tool-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

.search-field {
  display: flex;
  align-items: center;
  gap: 8px;
  width: min(360px, 100%);
  height: 42px;
  padding: 0 14px;
  border: 1px solid var(--line-strong);
  border-radius: 12px;
  background: #fffdf9;
  color: var(--muted);
  transition: border-color 0.16s ease, box-shadow 0.16s ease;
}

.search-field:focus-within {
  border-color: var(--pine-mid);
  box-shadow: 0 0 0 3px rgba(47, 93, 70, 0.12);
}

.search-field input {
  flex: 1;
  width: 100%;
  height: 100%;
  border: 0;
  outline: 0;
  background: transparent;
  color: var(--ink);
  font-size: 13.5px;
}

.search-field input::placeholder {
  color: #a6a696;
}

.ing-counts {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 9px;
  color: var(--muted);
  font-size: 12.5px;
}

.ing-counts strong {
  color: var(--ink);
  font-size: 17px;
  margin-right: 2px;
}

.ing-counts i {
  height: 12px;
  width: 1px;
  background: var(--line);
}

.ing-counts .mine-count strong {
  color: var(--orange-deep);
}

.category-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
  margin-top: 16px;
  padding-top: 14px;
  border-top: 1px solid #f0eadf;
}

.cat-tab {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  min-height: 32px;
  padding: 0 11px;
  border: 1px solid transparent;
  border-radius: 10px;
  color: var(--muted);
  font-size: 12.5px;
  font-weight: 500;
  transition: background 0.16s ease, color 0.16s ease, border-color 0.16s ease;
}

.cat-tab:hover {
  background: #f6f1e5;
  color: var(--ink-soft);
}

.cat-tab small {
  color: #a4a696;
  font-size: 10.5px;
  font-variant-numeric: tabular-nums;
}

.cat-tab.active {
  background: var(--pine-soft);
  border-color: #d4e0cf;
  color: var(--pine-deep);
  font-weight: 700;
}

.cat-tab.active small {
  color: var(--pine-mid);
}

.library-panel {
  padding: 0 24px 5px;
  overflow: hidden;
}

.library-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 21px 0 17px;
}

.library-title {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.library-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  flex: none;
  border-radius: 13px;
  background: var(--pine-soft);
  color: var(--pine);
}

.library-title h2 {
  font-size: 20px;
  color: var(--ink);
  line-height: 1.4;
}

.library-title p {
  margin-top: 2px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.65;
}

.ing-table-head,
.ing-list li {
  display: grid;
  grid-template-columns: minmax(215px, 1.65fr) minmax(78px, 0.62fr) minmax(78px, 0.56fr) minmax(124px, 0.78fr) 160px;
  align-items: center;
  column-gap: 16px;
}

.ing-table-head {
  padding: 9px 12px;
  border-radius: 10px;
  background: #f5f0e4;
  color: var(--muted);
  font-size: 11.5px;
  font-weight: 600;
  letter-spacing: 0.02em;
}

.ing-table-head .right {
  text-align: right;
}

.ing-list li {
  min-height: 67px;
  padding: 10px 12px;
  border-bottom: 1px solid #f1ebde;
  transition: background 0.16s ease, opacity 0.16s ease;
}

.ing-list li:last-child {
  border-bottom: 0;
}

.ing-list li:hover {
  background: #fdfaf1;
}

.ing-list li.is-mine {
  background: #fffaf2;
}

.ing-list li.is-busy {
  opacity: 0.55;
}

.ing-main {
  display: flex;
  align-items: center;
  gap: 11px;
  min-width: 0;
}

.ing-name {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  min-width: 0;
}

.ing-name strong {
  color: var(--ink);
  font-size: 14.5px;
  font-weight: 600;
  line-height: 1.5;
}

.mine-badge {
  padding: 0;
  color: var(--orange-deep);
  font-size: 11px;
  font-weight: 600;
  white-space: nowrap;
  line-height: 1.6;
}

.ing-unit {
  color: var(--ink-soft);
  font-size: 13.5px;
}

.ing-shelf {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: var(--muted);
  font-size: 12.5px;
  white-space: nowrap;
}

.ing-shelf svg {
  color: #a69a81;
  flex: none;
}

.ing-shelf strong {
  color: var(--ink);
  font-size: 14.5px;
  margin: 0 1px;
}

.ing-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 5px;
}

.ing-actions .btn {
  min-height: 32px;
  padding: 0 10px;
  font-size: 12px;
  background: transparent;
}

.ing-actions .btn:hover:not(:disabled) {
  background: #fffdf8;
}

.ing-actions .icon-btn {
  width: 32px;
  height: 32px;
}

.locked-tip {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #9a9c8d;
  font-size: 11.5px;
  white-space: nowrap;
}

.library-footnote {
  margin: 14px 4px 0;
  color: #8b8d7d;
  font-size: 11.5px;
  line-height: 1.75;
}

.ing-empty {
  border-top: 1px solid #f0eadf;
  padding: 6px 0 16px;
}

.ing-form {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 17px 16px;
}

.ing-form .span-2 {
  grid-column: 1 / -1;
}

.shelf-input {
  max-width: 240px;
}

@media (max-width: 930px) {
  .ing-table-head {
    display: none;
  }

  .ing-list li {
    grid-template-columns: minmax(160px, 1.4fr) minmax(70px, 0.6fr) minmax(100px, 0.8fr) minmax(120px, auto);
    row-gap: 5px;
    padding: 14px 5px;
  }

  .ing-list .ing-main {
    grid-column: 1 / 3;
  }

  .ing-category {
    grid-column: 3;
    grid-row: 1;
    justify-self: start;
  }

  .ing-actions {
    grid-column: 4;
    grid-row: 1;
  }

  .ing-unit,
  .ing-shelf {
    grid-column: span 2;
    padding-left: 3px;
  }

  .ing-unit::before,
  .ing-shelf::before {
    content: attr(data-label) "：";
    color: #a19f8f;
    font-size: 11.5px;
  }

  .ing-actions .locked-tip {
    display: none;
  }
}

@media (max-width: 680px) {
  .ing-tool-panel {
    padding: 15px;
  }

  .ing-tool-row {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }

  .search-field {
    width: 100%;
  }

  .ing-counts {
    justify-content: flex-start;
  }

  .library-panel {
    padding: 0 15px 4px;
  }

  .library-head {
    align-items: flex-start;
    padding: 18px 0 14px;
  }

  .library-title p {
    font-size: 11.5px;
  }

  .ing-list li {
    grid-template-columns: minmax(0, 1fr) auto;
    row-gap: 7px;
    padding: 15px 2px;
  }

  .ing-list .ing-main {
    grid-column: 1 / 2;
    grid-row: 1;
  }

  .ing-category {
    grid-column: 2;
    grid-row: 1;
    justify-self: end;
  }

  .ing-unit {
    grid-column: 1;
    grid-row: 2;
    font-size: 12.5px;
  }

  .ing-shelf {
    grid-column: 1;
    grid-row: 3;
  }

  .ing-actions {
    grid-column: 2;
    grid-row: 2 / 4;
    align-self: center;
  }

  .ing-form {
    grid-template-columns: 1fr;
  }

  .ing-form .span-2 {
    grid-column: auto;
  }
}
</style>
