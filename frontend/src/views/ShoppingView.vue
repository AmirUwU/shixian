<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { RouterLink } from 'vue-router'
import {
  Check,
  CircleAlert,
  CircleCheck,
  ListChecks,
  PackagePlus,
  Pencil,
  Plus,
  RotateCcw,
  ShoppingBasket,
  Trash2,
  X,
} from '@lucide/vue'
import EmptyState from '../components/EmptyState.vue'
import PageHeader from '../components/PageHeader.vue'
import { ingredientApi, shoppingApi } from '../api'
import { askConfirm } from '../composables/confirm'
import { toast } from '../composables/toast'
import { formatQty } from '../utils/format'

const items = ref([])
const ingredients = ref([])
const ingredientError = ref('')
const loading = ref(true)
const error = ref('')
const busyId = ref(null)
const restocking = ref(false)
const adding = ref(false)
const addError = ref('')
const addForm = reactive({ ingredientId: '', quantity: '' })
const editingId = ref(null)
const editValue = ref('')
const editError = ref('')
let controller = null

const pendingItems = computed(() => items.value.filter((item) => !item.checked))
const boughtItems = computed(() => items.value.filter((item) => item.checked))
const totalCount = computed(() => items.value.length)
const checkedCount = computed(() => boughtItems.value.length)
const progressPct = computed(() => totalCount.value ? Math.round((checkedCount.value / totalCount.value) * 100) : 0)
const selectedIngredient = computed(() => ingredients.value.find((item) => item.id === Number(addForm.ingredientId)) || null)

function quantityError(raw) {
  const text = String(raw ?? '').trim()
  if (!text) return '请输入数量'
  if (!/^\d+(\.\d{1,2})?$/.test(text)) return '数量要写成数字，最多保留两位小数'
  const number = Number(text)
  if (!Number.isFinite(number) || number <= 0) return '数量必须大于 0'
  if (number > 99999999.99) return '数量太大了，最多 8 位整数'
  return ''
}

async function load(silent = false) {
  controller?.abort()
  controller = new AbortController()
  if (!silent) loading.value = true
  error.value = ''
  try {
    items.value = (await shoppingApi.list(controller.signal)) || []
  } catch (err) {
    if (err?.name === 'AbortError' || err?.code === 'ERR_CANCELED') return
    if (silent) toast.error(err?.message || '清单刷新失败，请重试')
    else error.value = err?.message || '购物清单暂时没有加载出来'
  } finally {
    if (!silent) loading.value = false
  }
}

async function loadIngredients() {
  ingredientError.value = ''
  try {
    ingredients.value = (await ingredientApi.list()) || []
  } catch (err) {
    ingredientError.value = err?.message || '食材选项加载失败'
  }
}

async function submitAdd() {
  if (adding.value) return
  addError.value = ''
  if (!addForm.ingredientId) {
    addError.value = '请先选择要买什么食材'
    return
  }
  const raw = String(addForm.quantity ?? '').trim()
  const message = quantityError(raw)
  if (message) {
    addError.value = message
    return
  }
  adding.value = true
  try {
    await shoppingApi.add({ ingredientId: Number(addForm.ingredientId), quantity: Number(raw) })
    toast.success(`已把「${selectedIngredient.value?.name || '食材'}」记进购物清单`)
    addForm.quantity = ''
    addError.value = ''
    await load(true)
  } catch (err) {
    addError.value = err?.message || '没有加进清单，请稍后再试'
  } finally {
    adding.value = false
  }
}

async function toggleChecked(item) {
  if (busyId.value) return
  busyId.value = item.id
  try {
    const updated = await shoppingApi.setChecked(item.id, !item.checked)
    const index = items.value.findIndex((row) => row.id === item.id)
    if (index >= 0) items.value[index] = updated
    if (updated.checked) toast.success(`已把「${item.ingredientName}」标为买到`)
    else toast.info(`「${item.ingredientName}」已改回待买`)
  } catch (err) {
    toast.error(err?.message || '勾选状态没有保存成功')
  } finally {
    busyId.value = null
  }
}

function startEdit(item) {
  if (busyId.value) return
  editingId.value = item.id
  editValue.value = String(item.quantity)
  editError.value = ''
}

function cancelEdit() {
  editingId.value = null
  editValue.value = ''
  editError.value = ''
}

async function saveQuantity(item) {
  if (busyId.value) return
  const raw = String(editValue.value ?? '').trim()
  const message = quantityError(raw)
  if (message) {
    editError.value = message
    return
  }
  busyId.value = item.id
  try {
    const updated = await shoppingApi.updateQuantity(item.id, Number(raw))
    const index = items.value.findIndex((row) => row.id === item.id)
    if (index >= 0) items.value[index] = updated
    cancelEdit()
    toast.success(`「${item.ingredientName}」的数量已改为 ${formatQty(updated.quantity)} ${updated.unit}`)
  } catch (err) {
    editError.value = err?.message || '数量没有改成，请再试一次'
  } finally {
    busyId.value = null
  }
}

async function removeItem(item) {
  if (busyId.value) return
  const ok = await askConfirm({
    title: `把「${item.ingredientName}」从购物清单移除？`,
    message: `要移除的是 ${formatQty(item.quantity)} ${item.unit}${item.checked ? '，它目前已经标为买到。' : '，它目前还没有买。'}`,
    detail: '只是不再记录在清单里，不会改动冰箱里的库存。',
    confirmText: '从清单移除',
    cancelText: '先留着',
    tone: 'danger',
  })
  if (!ok) return
  busyId.value = item.id
  try {
    await shoppingApi.remove(item.id)
    items.value = items.value.filter((row) => row.id !== item.id)
    if (editingId.value === item.id) cancelEdit()
    toast.info(`已从清单移除「${item.ingredientName}」`)
  } catch (err) {
    toast.error(err?.message || '没有移除成功，请稍后再试')
  } finally {
    busyId.value = null
  }
}

async function restock() {
  if (restocking.value || !checkedCount.value) return
  const count = checkedCount.value
  const ok = await askConfirm({
    title: `把这 ${count} 项已经买到的食材入库？`,
    message: '拾鲜会以今天的日期为这些食材新建库存批次，并按各食材的默认保质期自动算出到期日。',
    detail: '入库完成后，这些购物项会从清单里移走；之后可以在「冰箱库存」里调整数量或日期。',
    confirmText: `确认入库 ${count} 项`,
    cancelText: '再核对一下',
  })
  if (!ok) return
  restocking.value = true
  try {
    const result = await shoppingApi.restock()
    toast.success(result?.message || '已把买到的食材入库')
    cancelEdit()
    await load(true)
  } catch (err) {
    toast.error(err?.message || '入库没有完成，请稍后再试')
  } finally {
    restocking.value = false
  }
}

onMounted(() => {
  load()
  loadIngredients()
})
onBeforeUnmount(() => controller?.abort())
</script>

<template>
  <div class="page shopping-page">
    <PageHeader title="购物清单" description="买菜前看一眼还缺什么，买回来勾一下就能存进冰箱。清单按食材合并数量，不会越记越乱。">
      <RouterLink to="/recommendations" class="btn btn-secondary"><ShoppingBasket :size="17" /> 从推荐里补缺料</RouterLink>
      <button type="button" class="btn btn-primary" :disabled="restocking || !checkedCount" @click="restock">
        <span v-if="restocking" class="spinner spinner-sm"></span>
        <PackagePlus v-else :size="18" />
        <span>{{ restocking ? '正在入库…' : checkedCount ? `把已买的 ${checkedCount} 项入库` : '把已买的入库' }}</span>
      </button>
    </PageHeader>

    <div v-if="loading" class="shop-loading" aria-label="正在加载购物清单">
      <div class="skeleton sk-summary"></div>
      <div class="skeleton sk-add"></div>
      <div class="skeleton sk-list"></div>
    </div>

    <div v-else-if="error" class="panel load-error" role="alert">
      <CircleAlert :size="34" />
      <h3>购物清单暂时没有拿出来</h3>
      <p>{{ error }}</p>
      <button type="button" class="btn btn-primary btn-sm" @click="load()"><RotateCcw :size="15" /> 再试一次</button>
    </div>

    <template v-else>
      <section v-if="totalCount" class="shop-summary panel">
        <div class="summary-copy">
          <span class="summary-badge"><ListChecks :size="20" /></span>
          <div>
            <h2 v-if="pendingItems.length">还有 <strong>{{ pendingItems.length }}</strong> 样待买<span v-if="boughtItems.length">，已买到 {{ boughtItems.length }} 样</span></h2>
            <h2 v-else><strong>要买的都买齐了</strong></h2>
            <p>{{ pendingItems.length ? '照着清单一样样买，到家后勾选已买到，最后点右上角入库。' : '把已买到的食材入库，它们就会出现在你的冰箱库存里。' }}</p>
          </div>
        </div>
        <div class="summary-progress">
          <div class="progress-number"><strong class="num">{{ progressPct }}<small>%</small></strong><span>采购进度</span></div>
          <div class="progress-track" aria-hidden="true"><span :style="{ width: `${progressPct}%` }"></span></div>
        </div>
      </section>

      <section class="panel add-panel" aria-label="手动添加购物项">
        <form class="add-form" @submit.prevent="submitAdd">
          <div class="field ingredient-field">
            <label for="shop-ingredient">要把什么记进清单</label>
            <select id="shop-ingredient" v-model.number="addForm.ingredientId" class="select" :disabled="!!ingredientError || adding">
              <option value="">选择食材</option>
              <option v-for="ingredient in ingredients" :key="ingredient.id" :value="ingredient.id">{{ ingredient.name }}（{{ ingredient.defaultUnit }}）</option>
            </select>
          </div>
          <div class="field qty-field">
            <label for="shop-qty">要买多少</label>
            <div class="input-with-unit">
              <input id="shop-qty" v-model="addForm.quantity" class="input" type="text" inputmode="decimal" maxlength="11" autocomplete="off" placeholder="例如 2" :disabled="adding" @input="addError = ''" />
              <span class="input-unit">{{ selectedIngredient?.defaultUnit || '单位' }}</span>
            </div>
          </div>
          <button type="submit" class="btn btn-primary add-submit" :disabled="adding || !!ingredientError">
            <span v-if="adding" class="spinner spinner-sm"></span>
            <Plus v-else :size="17" />
            <span>{{ adding ? '正在记下…' : '加入清单' }}</span>
          </button>
        </form>
        <button v-if="ingredientError" type="button" class="retry-ing" @click="loadIngredients"><RotateCcw :size="13" /> 食材选项没加载出来，点这里重试</button>
        <div v-if="addError" class="form-error add-error" role="alert"><CircleAlert :size="15" /><span>{{ addError }}</span></div>
        <p v-if="!ingredientError" class="add-hint">同一种食材重复添加会自动合并数量；如果之前已勾选买到，会重新恢复成待买。</p>
      </section>

      <section v-if="!totalCount" class="panel shop-empty">
        <EmptyState title="购物清单还是空的" text="去菜谱里挑一道想做的菜，点「把缺料加入清单」，或者在上方手动记下要买的食材。">
          <template #art><ShoppingBasket :size="36" :stroke-width="1.5" /></template>
          <RouterLink to="/recommendations" class="btn btn-primary">看看今天推荐什么</RouterLink>
          <RouterLink to="/recipes" class="btn btn-secondary">去翻菜谱</RouterLink>
        </EmptyState>
      </section>

      <div v-else class="shop-lists">
        <section class="panel shop-list-panel">
          <div class="list-head">
            <h2>待采购 <small class="num">{{ pendingItems.length }}</small></h2>
            <span>买到了就点一下左边的圆圈</span>
          </div>
          <div v-if="!pendingItems.length" class="all-bought-note">
            <CircleCheck :size="18" /><span>清单上的食材都已经买到了，记得在右上角入库。</span>
          </div>
          <ul v-else class="shop-list">
            <li v-for="item in pendingItems" :key="item.id" :class="{ busy: busyId === item.id }">
              <button type="button" class="check-btn" :aria-label="`标记 ${item.ingredientName} 已买到`" :aria-pressed="false" :disabled="!!busyId" @click="toggleChecked(item)">
                <span v-if="busyId === item.id" class="spinner spinner-xs"></span>
                <Check v-else :size="15" />
              </button>
              <div class="item-name">
                <strong>{{ item.ingredientName }}</strong>
                <small v-if="editingId !== item.id">待买</small>
              </div>
              <div class="item-qty">
                <form v-if="editingId === item.id" class="edit-form" @submit.prevent="saveQuantity(item)">
                  <div class="edit-input-row">
                    <div class="input-with-unit edit-input-unit">
                      <input v-model="editValue" class="input" type="text" inputmode="decimal" maxlength="11" :aria-label="`${item.ingredientName} 的数量`" :disabled="busyId === item.id" @input="editError = ''" />
                      <span class="input-unit">{{ item.unit }}</span>
                    </div>
                    <button type="submit" class="icon-btn save-btn" :disabled="!!busyId" aria-label="保存数量"><Check :size="17" /></button>
                    <button type="button" class="icon-btn" :disabled="!!busyId" aria-label="取消修改" @click="cancelEdit"><X :size="17" /></button>
                  </div>
                  <p v-if="editError" class="field-error">{{ editError }}</p>
                </form>
                <button v-else type="button" class="qty-button" title="点击修改数量" @click="startEdit(item)">
                  <span class="num">{{ formatQty(item.quantity) }}</span> {{ item.unit }} <Pencil :size="12" />
                </button>
              </div>
              <div class="item-actions">
                <button type="button" class="icon-btn is-danger" :disabled="!!busyId" :aria-label="`移除 ${item.ingredientName}`" title="从清单移除" @click="removeItem(item)"><Trash2 :size="17" /></button>
              </div>
            </li>
          </ul>
        </section>

        <section v-if="boughtItems.length" class="panel shop-list-panel bought-panel">
          <div class="list-head">
            <h2>已经买到 <small class="num">{{ boughtItems.length }}</small></h2>
            <span>确认无误后，一起入库</span>
          </div>
          <ul class="shop-list bought-list">
            <li v-for="item in boughtItems" :key="item.id" :class="{ busy: busyId === item.id }">
              <button type="button" class="check-btn checked" :aria-label="`把 ${item.ingredientName} 改回待买`" :aria-pressed="true" :disabled="!!busyId" @click="toggleChecked(item)">
                <span v-if="busyId === item.id" class="spinner spinner-xs"></span>
                <Check v-else :size="15" />
              </button>
              <div class="item-name">
                <strong>{{ item.ingredientName }}</strong>
                <small class="bought-tag">已买到</small>
              </div>
              <div class="item-qty">
                <button v-if="editingId !== item.id" type="button" class="qty-button" title="点击修改数量" @click="startEdit(item)">
                  <span class="num">{{ formatQty(item.quantity) }}</span> {{ item.unit }} <Pencil :size="12" />
                </button>
                <form v-else class="edit-form" @submit.prevent="saveQuantity(item)">
                  <div class="edit-input-row">
                    <div class="input-with-unit edit-input-unit">
                      <input v-model="editValue" class="input" type="text" inputmode="decimal" maxlength="11" :aria-label="`${item.ingredientName} 的数量`" :disabled="busyId === item.id" @input="editError = ''" />
                      <span class="input-unit">{{ item.unit }}</span>
                    </div>
                    <button type="submit" class="icon-btn save-btn" :disabled="!!busyId" aria-label="保存数量"><Check :size="17" /></button>
                    <button type="button" class="icon-btn" :disabled="!!busyId" aria-label="取消修改" @click="cancelEdit"><X :size="17" /></button>
                  </div>
                  <p v-if="editError" class="field-error">{{ editError }}</p>
                </form>
              </div>
              <div class="item-actions">
                <button type="button" class="icon-btn is-danger" :disabled="!!busyId" :aria-label="`移除 ${item.ingredientName}`" title="从清单移除" @click="removeItem(item)"><Trash2 :size="17" /></button>
              </div>
            </li>
          </ul>
          <div class="bought-foot">
            <p><PackagePlus :size="15" /> 入库后会按食材的默认保质期，从今天起计算到期日。</p>
            <button type="button" class="btn btn-primary" :disabled="restocking" @click="restock">
              <span v-if="restocking" class="spinner spinner-sm"></span>
              <PackagePlus v-else :size="17" />
              <span>{{ restocking ? '正在入库…' : `把已买的 ${checkedCount} 项入库` }}</span>
            </button>
          </div>
        </section>
      </div>
    </template>
  </div>
</template>

<style scoped>
.shop-loading {
  display: flex;
  flex-direction: column;
  gap: 17px;
}

.sk-summary { height: 104px; border-radius: 22px; }
.sk-add { height: 132px; border-radius: 22px; }
.sk-list { height: 380px; border-radius: 22px; }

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

.shop-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 26px;
  padding: 20px 25px;
  margin-bottom: 18px;
  background: #f0f4e8;
  border-color: #d5dfcb;
}

.summary-copy {
  display: flex;
  align-items: center;
  gap: 13px;
  min-width: 0;
}

.summary-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 46px;
  height: 46px;
  flex: none;
  border-radius: 14px;
  background: var(--pine);
  color: #fffaf0;
}

.summary-copy h2 {
  color: var(--pine-deep);
  font-size: 19px;
  line-height: 1.45;
}

.summary-copy h2 strong {
  font-family: var(--font-serif);
  font-size: 25px;
  font-weight: 700;
}

.summary-copy p {
  margin-top: 3px;
  color: #6a7868;
  font-size: 12.5px;
  line-height: 1.65;
}

.summary-progress {
  display: flex;
  align-items: center;
  flex: none;
  gap: 12px;
  min-width: 245px;
}

.progress-number {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  flex: none;
  line-height: 1.2;
}

.progress-number strong {
  color: var(--pine-deep);
  font-family: var(--font-serif);
  font-size: 25px;
}

.progress-number small {
  font-family: var(--font-sans);
  font-size: 11px;
  font-weight: 400;
  margin-left: 1px;
}

.progress-number span {
  color: #7c8878;
  font-size: 10.5px;
}

.progress-track {
  width: 135px;
  height: 7px;
  border-radius: 7px;
  background: #dde6d3;
  overflow: hidden;
}

.progress-track span {
  display: block;
  height: 100%;
  min-width: 0;
  border-radius: 7px;
  background: var(--pine-mid);
  transition: width 0.3s ease;
}

.add-panel {
  padding: 19px 22px 17px;
  margin-bottom: 18px;
}

.add-form {
  display: flex;
  align-items: flex-end;
  gap: 13px;
}

.add-form .field {
  flex: 1;
  min-width: 0;
}

.add-form .ingredient-field {
  flex: 1.55;
}

.add-form .qty-field {
  flex: 0.7;
  max-width: 250px;
  min-width: 150px;
}

.add-form .field > label {
  font-size: 12.5px;
}

.add-submit {
  flex: none;
  min-height: 44px;
}

.add-error {
  margin-top: 12px;
}

.add-hint {
  margin-top: 11px;
  color: #929584;
  font-size: 11.5px;
  line-height: 1.65;
}

.retry-ing {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  margin-top: 10px;
  color: var(--red);
  font-size: 12px;
}

.shop-empty {
  padding: 12px;
}

.shop-lists {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.shop-list-panel {
  padding: 21px 24px 8px;
}

.list-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 13px;
  border-bottom: 1px solid #f0ebdf;
}

.list-head h2 {
  font-size: 21px;
  color: var(--ink);
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.list-head h2 small {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 25px;
  height: 23px;
  padding: 0 7px;
  border-radius: 7px;
  background: var(--orange-soft);
  color: var(--orange-deep);
  font-family: var(--font-sans);
  font-size: 12px;
  font-weight: 700;
}

.list-head > span {
  color: #969787;
  font-size: 11.5px;
}

.all-bought-note {
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 25px 4px;
  color: #4e7c5d;
  font-size: 13px;
}

.shop-list {
  display: flex;
  flex-direction: column;
}

.shop-list li {
  display: grid;
  grid-template-columns: 32px minmax(120px, 1fr) minmax(140px, auto) 40px;
  align-items: center;
  gap: 11px;
  min-height: 62px;
  padding: 8px 1px;
  border-bottom: 1px solid #f2ede2;
  transition: opacity 0.16s ease;
}

.shop-list li:last-child {
  border-bottom: 0;
}

.shop-list li.busy {
  opacity: 0.68;
}

.check-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 27px;
  height: 27px;
  border: 1.5px solid #c9c5ad;
  border-radius: 9px;
  background: #fffdf9;
  color: transparent;
  transition: background 0.16s ease, border-color 0.16s ease, color 0.16s ease;
}

.check-btn:hover:not(:disabled) {
  border-color: var(--pine-mid);
  background: var(--pine-soft);
  color: #6d927b;
}

.check-btn.checked {
  background: var(--pine);
  border-color: var(--pine);
  color: #fffaf0;
}

.check-btn .spinner {
  border-color: rgba(47, 93, 70, 0.2);
  border-top-color: var(--pine);
}

.item-name {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 7px;
  min-width: 0;
}

.item-name strong {
  color: var(--ink);
  font-size: 14.5px;
  font-weight: 600;
}

.item-name small {
  padding: 1px 7px;
  border-radius: 6px;
  background: var(--orange-soft);
  color: var(--orange-deep);
  font-size: 10.5px;
  font-weight: 600;
}

.item-name small.bought-tag {
  background: var(--pine-soft);
  color: var(--pine-deep);
}

.item-qty {
  min-width: 0;
}

.qty-button {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  min-height: 34px;
  padding: 0 9px;
  border-radius: 9px;
  color: #55644f;
  font-size: 12.5px;
  font-weight: 500;
  transition: background 0.16s ease, color 0.16s ease;
}

.qty-button:hover {
  background: #f4f0e5;
  color: var(--pine-deep);
}

.qty-button .num {
  font-size: 15px;
  font-weight: 700;
  color: var(--ink);
}

.qty-button svg {
  margin-left: 3px;
  color: #a0a08f;
}

.edit-form {
  max-width: 250px;
}

.edit-input-row {
  display: flex;
  align-items: center;
  gap: 4px;
}

.edit-input-unit {
  flex: 1;
  min-width: 0;
}

.edit-input-unit .input {
  height: 37px;
  min-width: 60px;
  padding: 0 9px;
  font-size: 13px;
}

.edit-input-unit .input-unit {
  min-width: 40px;
  padding: 0 7px;
  font-size: 11.5px;
}

.edit-form .icon-btn {
  width: 31px;
  height: 31px;
}

.save-btn {
  color: var(--pine);
}

.edit-form .field-error {
  margin-top: 4px;
}

.item-actions {
  display: flex;
  justify-content: flex-end;
}

.item-actions .icon-btn {
  width: 33px;
  height: 33px;
}

.bought-panel {
  background: #fcfbf4;
  border-color: #e5e2ce;
}

.bought-panel .list-head h2 small {
  background: var(--pine-soft);
  color: var(--pine-deep);
}

.bought-list .item-name strong {
  color: #6c7767;
  text-decoration: line-through;
  text-decoration-color: #b4b6a5;
}

.bought-list .qty-button {
  color: #8c9787;
}

.bought-list .qty-button .num {
  color: #6d7b6b;
}

.bought-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 10px;
  padding: 14px 0 13px;
  border-top: 1px dashed #e3dfcb;
}

.bought-foot p {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #878d7d;
  font-size: 11.5px;
}

.bought-foot .btn {
  min-height: 38px;
  padding: 0 15px;
  font-size: 13px;
}

@media (max-width: 900px) {
  .shop-summary {
    flex-direction: column;
    align-items: flex-start;
    gap: 14px;
  }

  .summary-progress {
    width: 100%;
    justify-content: flex-start;
  }

  .progress-number {
    align-items: flex-start;
  }

  .progress-track {
    flex: 1;
    max-width: 260px;
  }
}

@media (max-width: 640px) {
  .shop-summary {
    padding: 18px;
  }

  .add-panel {
    padding: 16px;
  }

  .add-form {
    flex-wrap: wrap;
    align-items: flex-end;
  }

  .add-form .ingredient-field {
    flex: 1 1 100%;
  }

  .add-form .qty-field {
    flex: 1;
    max-width: none;
    min-width: 0;
  }

  .add-submit {
    flex: none;
  }

  .shop-list-panel {
    padding: 18px 15px 6px;
  }

  .list-head {
    align-items: flex-start;
    flex-direction: column;
    gap: 3px;
  }

  .shop-list li {
    grid-template-columns: 30px minmax(80px, 1fr) auto 34px;
    gap: 7px;
  }

  .qty-button {
    padding: 0 5px;
  }

  .qty-button svg {
    display: inline;
    margin-left: 0;
  }

  .bought-foot {
    align-items: stretch;
    flex-direction: column;
  }

  .bought-foot .btn {
    width: 100%;
  }
}
</style>
