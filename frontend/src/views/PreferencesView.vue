<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { onBeforeRouteLeave, RouterLink } from 'vue-router'
import {
  ArrowRight,
  Ban,
  Check,
  ChefHat,
  CircleAlert,
  CircleCheck,
  Info,
  Leaf,
  Plus,
  RotateCcw,
  Save,
  Search,
  X,
} from '@lucide/vue'
import PageHeader from '../components/PageHeader.vue'
import { ingredientApi, preferenceApi } from '../api'
import { metaStore } from '../stores/meta'
import { askConfirm } from '../composables/confirm'
import { toast } from '../composables/toast'

const tasteNotes = {
  清淡: '少油少盐，突出食材本味',
  咸鲜: '鲜香适中，耐吃的家常味',
  酸甜: '酸酸甜甜，开胃解腻',
  香辣: '辣意明快，香气更突出',
  麻辣: '花椒与辣椒，层层麻香',
  酱香: '酱汁浓郁，下饭入味',
}

const loading = ref(true)
const loadError = ref('')
const loaded = ref(false)
const saving = ref(false)
const tasteOptions = ref([])
const ingredients = ref([])
const selectedTastes = ref([])
const avoidIds = ref([])
const saved = ref({ tastes: [], avoidIds: [] })
const keyword = ref('')
const category = ref('')

const avoidSet = computed(() => new Set(avoidIds.value))
const meta = computed(() => metaStore.state.data)
const ingredientCategories = computed(() => {
  const base = meta.value?.ingredientCategories || []
  const known = new Set(base)
  const extras = []
  for (const item of ingredients.value) {
    if (!known.has(item.category) && !extras.includes(item.category)) extras.push(item.category)
  }
  return [...base.filter((name) => ingredients.value.some((item) => item.category === name)), ...extras]
})
const selectedAvoidItems = computed(() => {
  const byId = new Map(ingredients.value.map((item) => [item.id, item]))
  return avoidIds.value.map((id) => byId.get(id)).filter(Boolean)
})
const filteredIngredients = computed(() => {
  const kw = keyword.value.trim().toLowerCase()
  return ingredients.value.filter((item) => {
    if (category.value && item.category !== category.value) return false
    if (kw && !item.name.toLowerCase().includes(kw)) return false
    return true
  })
})
const groupedIngredients = computed(() => {
  const groups = new Map()
  for (const name of ingredientCategories.value) groups.set(name, [])
  for (const item of filteredIngredients.value) {
    if (!groups.has(item.category)) groups.set(item.category, [])
    groups.get(item.category).push(item)
  }
  return Array.from(groups, ([name, items]) => ({
    name,
    items: [...items].sort((a, b) => Number(b.mine) - Number(a.mine) || a.name.localeCompare(b.name, 'zh-CN')),
  })).filter((group) => group.items.length)
})
const hasIngredientFilters = computed(() => !!(keyword.value.trim() || category.value))

function canonical(tastes, ids) {
  return JSON.stringify({
    tastes: [...new Set(tastes)].sort(),
    ids: [...new Set(ids.map(Number))].sort((a, b) => a - b),
  })
}

const dirty = computed(() => {
  if (!loaded.value) return false
  return canonical(selectedTastes.value, avoidIds.value) !== canonical(saved.value.tastes, saved.value.avoidIds)
})

function tasteNote(option) {
  return tasteNotes[option] || '按这个味道来找更合口的菜'
}

async function load() {
  loading.value = true
  loadError.value = ''
  try {
    const [preferences, ingredientList] = await Promise.all([
      preferenceApi.get(),
      ingredientApi.list(),
      metaStore.load().catch(() => {}),
    ])
    ingredients.value = ingredientList || []
    tasteOptions.value = preferences?.tasteOptions?.length
      ? preferences.tasteOptions
      : (metaStore.state.data?.tasteTags || [])
    selectedTastes.value = [...(preferences?.tasteTags || [])]
    avoidIds.value = [...(preferences?.avoidIngredientIds || [])]
    saved.value = { tastes: [...selectedTastes.value], avoidIds: [...avoidIds.value] }
    loaded.value = true
  } catch (err) {
    loadError.value = err?.message || '口味偏好暂时没有读取出来'
  } finally {
    loading.value = false
  }
}

function toggleTaste(option) {
  if (saving.value) return
  if (selectedTastes.value.includes(option)) {
    selectedTastes.value = selectedTastes.value.filter((tag) => tag !== option)
  } else {
    selectedTastes.value = [...selectedTastes.value, option]
  }
}

function clearTastes() {
  if (saving.value) return
  selectedTastes.value = []
}

function toggleAvoid(id) {
  if (saving.value) return
  if (avoidSet.value.has(id)) avoidIds.value = avoidIds.value.filter((value) => value !== id)
  else avoidIds.value = [...avoidIds.value, id]
}

function clearIngredientFilters() {
  keyword.value = ''
  category.value = ''
}

function resetChanges() {
  if (saving.value) return
  selectedTastes.value = [...saved.value.tastes]
  avoidIds.value = [...saved.value.avoidIds]
}

async function save() {
  if (saving.value || !dirty.value) return
  saving.value = true
  const body = { tasteTags: [...selectedTastes.value], avoidIngredientIds: [...avoidIds.value] }
  try {
    const result = await preferenceApi.update(body)
    const nextTastes = result?.tasteTags || body.tasteTags
    const nextAvoid = result?.avoidIngredientIds || body.avoidIngredientIds
    selectedTastes.value = [...nextTastes]
    avoidIds.value = [...nextAvoid]
    saved.value = { tastes: [...nextTastes], avoidIds: [...nextAvoid] }
    if (result?.tasteOptions?.length) tasteOptions.value = result.tasteOptions
    toast.success('口味与忌口已保存，之后的推荐会按新的偏好来')
  } catch (err) {
    toast.error(err?.message || '偏好没有保存成功，请稍后再试')
  } finally {
    saving.value = false
  }
}

function onBeforeUnload(event) {
  if (!dirty.value) return
  event.preventDefault()
  event.returnValue = ''
}

onBeforeRouteLeave(async () => {
  if (!dirty.value) return true
  return askConfirm({
    title: '还有修改没有保存',
    message: '现在离开的话，这次调整的口味和忌口不会生效，之后的推荐仍然按上次保存的偏好来。',
    confirmText: '离开，不保存',
    cancelText: '继续调整',
    tone: 'danger',
  })
})

onMounted(() => {
  window.addEventListener('beforeunload', onBeforeUnload)
  load()
})
onBeforeUnmount(() => {
  window.removeEventListener('beforeunload', onBeforeUnload)
})
</script>

<template>
  <div class="page preferences-page">
    <PageHeader title="口味与忌口" description="告诉拾鲜你爱吃什么味道、哪些食材不吃。推荐会先严格避开忌口，再结合当季、临期和手头已有食材来排序。">
      <RouterLink to="/recommendations" class="btn btn-secondary">先看看现在的推荐 <ArrowRight :size="16" /></RouterLink>
    </PageHeader>

    <div v-if="loading" class="pref-loading" aria-label="正在加载口味偏好">
      <div class="pref-skeleton-grid">
        <div class="skeleton sk-taste"></div>
        <div class="skeleton sk-side"></div>
      </div>
      <div class="skeleton sk-avoid"></div>
    </div>

    <div v-else-if="loadError" class="panel load-error" role="alert">
      <CircleAlert :size="34" />
      <h3>口味与忌口暂时没有读出来</h3>
      <p>{{ loadError }}</p>
      <button type="button" class="btn btn-primary btn-sm" @click="load"><RotateCcw :size="15" /> 再试一次</button>
    </div>

    <div v-else class="preferences-layout">
      <div class="pref-main">
        <section class="panel pref-panel taste-panel" aria-labelledby="taste-title">
          <header class="pref-head">
            <div class="pref-head-copy">
              <h2 id="taste-title">喜欢的口味</h2>
              <p>可以多选，也可以不选。不选口味时，推荐会把重点放在当季、临期和已有库存上。</p>
            </div>
            <span v-if="selectedTastes.length" class="picked-count">已选 {{ selectedTastes.length }} 项</span>
          </header>

          <div class="taste-grid" role="group" aria-label="口味偏好（可多选）">
            <button
              v-for="option in tasteOptions"
              :key="option"
              type="button"
              class="taste-option"
              :class="{ selected: selectedTastes.includes(option) }"
              role="checkbox"
              :aria-checked="selectedTastes.includes(option)"
              @click="toggleTaste(option)"
            >
              <span class="taste-mark" aria-hidden="true"><Check v-if="selectedTastes.includes(option)" :size="16" /><Plus v-else :size="15" /></span>
              <span class="taste-copy">
                <strong>{{ option }}</strong>
                <small>{{ tasteNote(option) }}</small>
              </span>
            </button>
          </div>

          <div v-if="selectedTastes.length" class="panel-foot">
            <p>推荐时会看菜谱的口味标签和这里的匹配程度。</p>
            <button type="button" class="btn-link" @click="clearTastes">清空口味选择</button>
          </div>
        </section>

        <section class="panel pref-panel avoid-panel" aria-labelledby="avoid-title">
          <header class="pref-head">
            <div class="pref-head-copy">
              <h2 id="avoid-title">忌口食材</h2>
              <p>这里选的是完全不吃或不能吃的食材。只要菜谱里用到其中一种，整道菜就不会出现在推荐里。</p>
            </div>
            <span v-if="avoidIds.length" class="picked-count picked-avoid">已选 {{ avoidIds.length }} 项</span>
          </header>

          <div v-if="selectedAvoidItems.length" class="selected-avoids">
            <span class="selected-label"><Ban :size="15" /> 已避开</span>
            <div class="selected-chips">
              <button v-for="item in selectedAvoidItems" :key="item.id" type="button" class="avoid-chip-selected" :aria-label="`取消忌口 ${item.name}`" :disabled="saving" @click="toggleAvoid(item.id)">
                {{ item.name }} <X :size="13" />
              </button>
            </div>
          </div>

          <div class="avoid-tools">
            <div class="search-field">
              <Search :size="17" aria-hidden="true" />
              <input v-model="keyword" type="search" placeholder="搜食材名，比如：虾仁、鸡蛋" aria-label="搜索忌口食材" autocomplete="off" />
            </div>
            <div class="avoid-tabs" aria-label="按分类筛选忌口食材">
              <button type="button" class="avoid-tab" :class="{ active: category === '' }" :aria-pressed="category === ''" @click="category = ''">全部</button>
              <button v-for="name in ingredientCategories" :key="name" type="button" class="avoid-tab" :class="{ active: category === name }" :aria-pressed="category === name" @click="category = name">{{ name }}</button>
            </div>
          </div>

          <div v-if="!ingredients.length" class="avoid-empty">
            <p>食材库现在还是空的，还没有可以勾选的忌口食材。</p>
            <RouterLink to="/ingredients" class="btn-link">去食材库看看 <ArrowRight :size="14" /></RouterLink>
          </div>
          <div v-else-if="!groupedIngredients.length" class="avoid-empty">
            <p>没有找到叫「{{ keyword.trim() }}」的食材{{ category ? `（${category}）` : '' }}，换个词试试。</p>
            <button type="button" class="btn-link" @click="clearIngredientFilters">清空食材筛选</button>
          </div>
          <div v-else class="avoid-groups">
            <div v-for="group in groupedIngredients" :key="group.name" class="avoid-group">
              <h3>{{ group.name }} <small>{{ group.items.length }}</small></h3>
              <div class="avoid-grid">
                <button
                  v-for="item in group.items"
                  :key="item.id"
                  type="button"
                  class="avoid-option"
                  :class="{ selected: avoidSet.has(item.id) }"
                  :aria-pressed="avoidSet.has(item.id)"
                  @click="toggleAvoid(item.id)"
                >
                  <span class="avoid-box" aria-hidden="true"><Check v-if="avoidSet.has(item.id)" :size="13" /></span>
                  <span class="avoid-name">{{ item.name }}</span>
                  <small v-if="item.mine">自建</small>
                </button>
              </div>
            </div>
          </div>

          <div class="avoid-note">
            <Info :size="17" />
            <p>只是不太爱吃、但可以接受的食材不用勾选，忌口是严格排除条件。如果忌口后暂时没有可推荐的菜，可以回来少选一两项；已经写在库存里的食材不会因为这里的选择而被改动。</p>
          </div>
        </section>
      </div>

      <aside class="pref-aside">
        <div class="panel summary-panel">
          <div class="summary-head">
            <span class="summary-mark"><ChefHat :size="21" /></span>
            <div>
              <h2>推荐会怎么用</h2>
              <p>只影响你自己看到的推荐。</p>
            </div>
          </div>
          <ol class="how-list">
            <li>
              <span class="how-num">1</span>
              <div><strong>先排除忌口</strong><p>用到已选忌口食材的菜，整道都不推荐。</p></div>
            </li>
            <li>
              <span class="how-num">2</span>
              <div><strong>再看手头与时节</strong><p>已有库存、需要尽快吃掉的临期批次、当季食材更靠前。</p></div>
            </li>
            <li>
              <span class="how-num">3</span>
              <div><strong>最后贴近喜欢的味道</strong><p v-if="selectedTastes.length">合「{{ selectedTastes.join('、') }}」口味的菜，会得到更高的口味分。</p><p v-else>还没选口味时，这一项不偏向任何菜谱。</p></div>
            </li>
          </ol>

          <div class="profile-summary">
            <div class="summary-row">
              <span class="summary-label">喜欢的口味</span>
              <div v-if="selectedTastes.length" class="summary-tags">
                <span v-for="tag in selectedTastes" :key="tag" class="summary-tag taste-tag">{{ tag }}</span>
              </div>
              <p v-else class="summary-empty">暂未选择，按默认口味排序</p>
            </div>
            <div class="summary-row">
              <span class="summary-label">忌口食材</span>
              <div v-if="selectedAvoidItems.length" class="summary-tags">
                <span v-for="item in selectedAvoidItems" :key="item.id" class="summary-tag">{{ item.name }}</span>
              </div>
              <p v-else class="summary-empty">暂未设置忌口</p>
            </div>
          </div>

          <div v-if="dirty" class="save-state is-dirty" role="status"><span class="dirty-dot"></span> 有修改还没保存，现在不会影响推荐</div>
          <div v-else class="save-state is-saved" role="status"><CircleCheck :size="15" /> 当前偏好已保存</div>

          <button type="button" class="btn btn-primary btn-lg btn-block" :disabled="saving || !dirty" @click="save">
            <span v-if="saving" class="spinner spinner-sm"></span>
            <Save v-else :size="17" />
            <span>{{ saving ? '正在保存…' : dirty ? '保存口味与忌口' : '已保存' }}</span>
          </button>
          <div class="aside-foot">
            <button v-if="dirty" type="button" class="btn-link" :disabled="saving" @click="resetChanges"><RotateCcw :size="14" /> 恢复上次保存</button>
            <RouterLink to="/recommendations" class="btn-link">看看推荐 <ArrowRight :size="14" /></RouterLink>
          </div>
        </div>
        <p class="aside-note"><Leaf :size="13" /> 口味和忌口可以随时回来调整，保存后立即用于后续推荐。</p>
      </aside>
    </div>

    <div v-if="!loading && !loadError" class="mobile-pref-bar">
      <div class="mobile-pref-state" :class="{ dirty }" role="status" aria-live="polite">
        <span v-if="dirty" class="dirty-dot"></span>
        <CircleCheck v-else :size="15" />
        <span>{{ saving ? '正在保存…' : dirty ? '有修改还没保存' : '当前偏好已保存' }}</span>
      </div>
      <div class="mobile-pref-buttons">
        <button v-if="dirty" type="button" class="btn-link" :disabled="saving" @click="resetChanges">
          <RotateCcw :size="14" /> 恢复
        </button>
        <button type="button" class="btn btn-primary" :disabled="saving || !dirty" @click="save">
          <span v-if="saving" class="spinner spinner-xs"></span>
          <Save v-else :size="15" />
          <span>{{ saving ? '正在保存…' : dirty ? '保存调整' : '已保存' }}</span>
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.pref-loading {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.mobile-pref-bar {
  display: none;
}

.pref-skeleton-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 300px;
  gap: 22px;
}

.sk-taste { height: 330px; border-radius: 22px; }
.sk-side { height: 440px; border-radius: 22px; }
.sk-avoid { height: 480px; border-radius: 22px; }

.spinner-sm {
  width: 16px;
  height: 16px;
  border-width: 2px;
}

.preferences-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 300px;
  align-items: start;
  gap: 22px;
}

.pref-main {
  display: flex;
  flex-direction: column;
  gap: 19px;
  min-width: 0;
}

.pref-panel {
  padding: 25px 25px 22px;
}

.pref-head {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 20px;
}

.pref-head-copy {
  flex: 1;
  min-width: 0;
}

.pref-head-copy h2 {
  font-size: 21px;
  line-height: 1.45;
  color: var(--ink);
}

.pref-head-copy p {
  margin-top: 4px;
  color: var(--muted);
  font-size: 12.5px;
  line-height: 1.75;
}

.picked-count {
  flex: none;
  padding: 0;
  color: var(--pine-deep);
  font-size: 11.5px;
  font-weight: 600;
  white-space: nowrap;
}

.picked-count.picked-avoid {
  color: var(--orange-deep);
}

.taste-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 11px;
}

.taste-option {
  display: flex;
  align-items: center;
  gap: 11px;
  min-height: 73px;
  padding: 13px 14px;
  text-align: left;
  border: 1px solid #e8e0d0;
  border-radius: 15px;
  background: #fdfbf5;
  transition: border-color 0.16s ease, background 0.16s ease, box-shadow 0.16s ease;
}

.taste-option:hover {
  border-color: #c4d3bf;
  background: #fbfcf6;
}

.taste-option.selected {
  border-color: #8eaf9a;
  background: #eff5e9;
  box-shadow: inset 0 0 0 1px rgba(72, 118, 93, 0.11);
}

.taste-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  flex: none;
  border-radius: 50%;
  border: 1px solid #d9d2bd;
  background: #fffdf8;
  color: #a6aa96;
  transition: background 0.16s ease, border-color 0.16s ease, color 0.16s ease;
}

.taste-option.selected .taste-mark {
  background: var(--pine);
  border-color: var(--pine);
  color: #fffaf0;
}

.taste-copy {
  display: flex;
  flex-direction: column;
  min-width: 0;
  gap: 1px;
}

.taste-copy strong {
  color: var(--ink);
  font-family: var(--font-serif);
  font-size: 18px;
  font-weight: 700;
  line-height: 1.4;
}

.taste-option.selected .taste-copy strong {
  color: var(--pine-deep);
}

.taste-copy small {
  color: #858b7c;
  font-size: 11.5px;
  line-height: 1.6;
}

.panel-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 17px;
  padding-top: 13px;
  border-top: 1px solid #f0eadf;
}

.panel-foot p {
  color: #8d917f;
  font-size: 11.5px;
  line-height: 1.6;
}

.panel-foot .btn-link {
  flex: none;
  font-size: 12px;
  color: var(--muted);
}

.panel-foot .btn-link:hover {
  color: var(--orange-deep);
}

.selected-avoids {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 11px 13px;
  margin-bottom: 15px;
  border-radius: 12px;
  background: #fcf1e6;
  border: 1px solid #f3ddc9;
}

.selected-label {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  flex: none;
  padding-top: 4px;
  color: var(--orange-deep);
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap;
}

.selected-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  min-width: 0;
}

.avoid-chip-selected {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  min-height: 26px;
  padding: 0 8px 0 10px;
  border-radius: 8px;
  background: #fffaf4;
  border: 1px solid #edd1b8;
  color: #8d4d2e;
  font-size: 12px;
  line-height: 1.3;
  transition: background 0.16s ease, border-color 0.16s ease;
}

.avoid-chip-selected:hover:not(:disabled) {
  background: #fbe4d2;
  border-color: #e1b590;
}

.avoid-tools {
  margin-bottom: 17px;
}

.search-field {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  height: 41px;
  padding: 0 13px;
  border: 1px solid var(--line-strong);
  border-radius: 11px;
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
  font-size: 13px;
}

.search-field input::placeholder {
  color: #a6a696;
}

.avoid-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 11px;
}

.avoid-tab {
  min-height: 28px;
  padding: 0 10px;
  border-radius: 8px;
  color: #7d8578;
  font-size: 12px;
  transition: background 0.16s ease, color 0.16s ease;
}

.avoid-tab:hover {
  background: #f5f0e4;
  color: var(--ink-soft);
}

.avoid-tab.active {
  background: var(--pine);
  color: #fffaf0;
  font-weight: 600;
}

.avoid-groups {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.avoid-group h3 {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
  color: #6d765f;
  font-family: var(--font-sans);
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.02em;
}

.avoid-group h3 small {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 19px;
  height: 18px;
  padding: 0 5px;
  border-radius: 6px;
  background: #f1ede2;
  color: #949282;
  font-size: 10px;
  font-weight: 500;
}

.avoid-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(124px, 1fr));
  gap: 7px;
}

.avoid-option {
  display: flex;
  align-items: center;
  gap: 7px;
  min-height: 36px;
  padding: 6px 9px;
  border: 1px solid #e9e1d1;
  border-radius: 10px;
  background: #fdfbf5;
  color: var(--ink-soft);
  font-size: 12.5px;
  text-align: left;
  transition: background 0.16s ease, border-color 0.16s ease, color 0.16s ease;
}

.avoid-option:hover {
  border-color: #d9b79f;
  background: #fffaf6;
}

.avoid-box {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 18px;
  height: 18px;
  flex: none;
  border: 1px solid #d3cbb6;
  border-radius: 5px;
  background: #fffdf8;
  color: transparent;
}

.avoid-option.selected {
  border-color: #e4b594;
  background: var(--orange-soft);
  color: #854b2f;
  font-weight: 600;
}

.avoid-option.selected .avoid-box {
  border-color: var(--orange);
  background: var(--orange);
  color: #fffaf2;
}

.avoid-name {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.avoid-option small {
  flex: none;
  padding: 0 4px;
  border-radius: 4px;
  background: rgba(255, 253, 248, 0.6);
  color: var(--orange-deep);
  font-size: 9.5px;
  font-weight: 500;
}

.avoid-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 26px 16px;
  border: 1px dashed var(--line-strong);
  border-radius: 14px;
  color: var(--muted);
  font-size: 13px;
  text-align: center;
}

.avoid-note {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-top: 19px;
  padding: 12px 14px;
  border-radius: 12px;
  background: #f8f4ea;
  color: #7c806e;
  font-size: 11.5px;
  line-height: 1.75;
}

.avoid-note svg {
  flex: none;
  margin-top: 2px;
  color: #9a9a7e;
}

.pref-aside {
  position: sticky;
  top: 26px;
  min-width: 0;
}

.summary-panel {
  padding: 22px 21px 18px;
  background: #fffcf4;
}

.summary-head {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ece4d2;
}

.summary-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  flex: none;
  border-radius: 13px;
  background: var(--orange-soft);
  color: var(--orange-deep);
}

.summary-head h2 {
  font-size: 18px;
  color: var(--ink);
  line-height: 1.4;
}

.summary-head p {
  margin-top: 1px;
  color: var(--muted);
  font-size: 11.5px;
}

.how-list {
  display: flex;
  flex-direction: column;
  gap: 13px;
  margin: 17px 0;
  padding: 0 0 16px;
  border-bottom: 1px solid #ece4d2;
}

.how-list li {
  display: flex;
  align-items: flex-start;
  gap: 9px;
}

.how-num {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 21px;
  height: 21px;
  flex: none;
  margin-top: 1px;
  border-radius: 50%;
  background: #f0e9d9;
  color: #7e7c67;
  font-family: var(--font-serif);
  font-size: 11px;
  font-weight: 700;
}

.how-list strong {
  display: block;
  color: var(--ink-soft);
  font-size: 12.5px;
  font-weight: 600;
  line-height: 1.55;
}

.how-list p {
  margin-top: 1px;
  color: var(--muted);
  font-size: 11.5px;
  line-height: 1.7;
  overflow-wrap: anywhere;
}

.profile-summary {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 16px;
}

.summary-row {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.summary-label {
  color: #8e907d;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.04em;
}

.summary-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 2px;
}

.summary-tag {
  display: inline-flex;
  align-items: center;
  padding: 0;
  color: #914c2e;
  font-size: 12px;
  line-height: 1.4;
}

.summary-tag + .summary-tag::before {
  content: "·";
  margin-right: 5px;
  color: #aaa895;
}

.summary-tag.taste-tag {
  color: var(--pine-deep);
}

.summary-empty {
  color: #9d9c8a;
  font-size: 11.5px;
  line-height: 1.6;
}

.save-state {
  display: flex;
  align-items: center;
  gap: 6px;
  min-height: 20px;
  margin-bottom: 10px;
  font-size: 11.5px;
  line-height: 1.6;
}

.save-state.is-dirty {
  color: #9b6b23;
}

.save-state.is-saved {
  color: #548265;
}

.dirty-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--orange);
  margin: 0 4px;
}

.summary-panel .btn-lg {
  min-height: 45px;
  border-radius: 13px;
  font-size: 13.5px;
}

.summary-panel .btn:disabled:not(.is-loading) {
  opacity: 0.7;
  box-shadow: none;
  background: #c3cbbd;
  color: #fafcf7;
}

.aside-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 4px 8px;
  margin-top: 10px;
}

.aside-foot .btn-link {
  font-size: 11.5px;
  padding: 4px 2px;
}

.aside-foot .btn-link:last-child {
  margin-left: auto;
}

.aside-foot .btn-link:disabled {
  opacity: 0.55;
}

.aside-note {
  display: flex;
  align-items: flex-start;
  gap: 5px;
  margin: 12px 4px 0;
  color: #8e927f;
  font-size: 11px;
  line-height: 1.7;
}

.aside-note svg {
  flex: none;
  margin-top: 3px;
  color: #9ba680;
}

@media (max-width: 1180px) {
  .preferences-layout,
  .pref-skeleton-grid {
    grid-template-columns: 1fr;
  }

  .pref-aside {
    position: static;
    order: -1;
  }

  .summary-panel {
    display: grid;
    grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
    column-gap: 24px;
    align-items: start;
  }

  .summary-head,
  .summary-panel .save-state,
  .summary-panel > .btn,
  .aside-foot {
    grid-column: 1 / -1;
  }

  .summary-head {
    margin-bottom: 4px;
  }

  .profile-summary {
    margin-bottom: 0;
  }

  .aside-foot {
    display: flex;
  }
}

@media (max-width: 760px) {
  .preferences-page {
    padding-bottom: 54px;
  }

  .pref-aside {
    order: 1;
  }

  .pref-panel {
    padding: 19px 16px 17px;
  }

  .pref-head {
    flex-wrap: wrap;
    margin-bottom: 16px;
  }

  .pref-head-copy {
    flex: 1 1 calc(100% - 50px);
  }

  .picked-count {
    margin-left: 0;
  }

  .taste-grid {
    grid-template-columns: 1fr;
  }

  .taste-option {
    min-height: 64px;
  }

  .panel-foot {
    flex-direction: column;
    align-items: flex-start;
    gap: 7px;
  }

  .summary-panel {
    display: block;
    padding: 19px 16px 16px;
  }

  .summary-head {
    margin-bottom: 0;
  }

  .profile-summary {
    margin-bottom: 14px;
  }

  .mobile-pref-bar {
    position: fixed;
    left: 0;
    right: 0;
    bottom: calc(61px + env(safe-area-inset-bottom, 0px));
    z-index: 24;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 10px;
    min-height: 58px;
    padding: 9px 15px;
    background: rgba(255, 252, 244, 0.98);
    border-top: 1px solid var(--line);
    box-shadow: 0 -10px 26px -22px rgba(50, 48, 34, 0.45);
  }

  .mobile-pref-state {
    display: flex;
    align-items: center;
    gap: 6px;
    min-width: 0;
    color: var(--muted);
    font-size: 12px;
    line-height: 1.4;
  }

  .mobile-pref-state.dirty {
    color: var(--orange-deep);
    font-weight: 600;
  }

  .mobile-pref-state .dirty-dot {
    flex: none;
  }

  .mobile-pref-buttons {
    display: flex;
    align-items: center;
    gap: 10px;
    flex: none;
  }

  .mobile-pref-buttons .btn-link {
    font-size: 12px;
    white-space: nowrap;
  }

  .mobile-pref-buttons .btn {
    min-height: 38px;
    padding: 0 14px;
    font-size: 12.5px;
    white-space: nowrap;
  }
}
</style>
