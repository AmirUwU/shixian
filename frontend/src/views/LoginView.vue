<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowRight, CircleAlert, Eye, EyeOff, Leaf, UserRound } from '@lucide/vue'
import BrandMark from '../components/BrandMark.vue'
import DishArt from '../components/DishArt.vue'
import { auth } from '../stores/auth'

const route = useRoute()
const router = useRouter()

const mode = ref(route.query.mode === 'register' ? 'register' : 'login')
const submitting = ref(false)
const showPassword = ref(false)
const serverError = ref('')
const errors = reactive({ username: '', password: '', nickname: '' })
const form = reactive({ username: '', password: '', nickname: '' })

const isRegister = computed(() => mode.value === 'register')
const submitText = computed(() => (isRegister.value ? '注册账号' : '登录'))
const expiredHint = computed(() => route.query.expired === '1')

watch(mode, () => {
  serverError.value = ''
  errors.username = ''
  errors.password = ''
  errors.nickname = ''
  form.password = ''
})

function validate() {
  errors.username = ''
  errors.password = ''
  errors.nickname = ''
  const username = form.username.trim()
  if (!username) errors.username = '请输入用户名'
  else if (isRegister.value && !/^[A-Za-z0-9_]{3,30}$/.test(username)) errors.username = '用户名需为 3-30 位字母、数字或下划线'
  if (!form.password) errors.password = '请输入密码'
  else if (isRegister.value && (form.password.length < 6 || form.password.length > 64)) errors.password = '密码长度需为 6-64 位'
  if (isRegister.value) {
    const nickname = form.nickname.trim()
    if (!nickname) errors.nickname = '请输入昵称'
    else if (nickname.length > 20) errors.nickname = '昵称最多 20 个字'
  }
  return !errors.username && !errors.password && !errors.nickname
}

async function submit() {
  serverError.value = ''
  if (!validate()) return
  submitting.value = true
  try {
    if (isRegister.value) {
      await auth.register({
        username: form.username.trim(),
        password: form.password,
        nickname: form.nickname.trim(),
      })
    } else {
      await auth.login({ username: form.username.trim(), password: form.password })
    }
    const redirect = typeof route.query.redirect === 'string' && route.query.redirect.startsWith('/') && !route.query.redirect.startsWith('//')
      ? route.query.redirect
      : '/dashboard'
    router.replace(redirect)
  } catch (error) {
    serverError.value = error?.message || '操作未完成，请检查网络后重试'
  } finally {
    submitting.value = false
  }
}

function switchMode(next) {
  if (submitting.value || mode.value === next) return
  mode.value = next
  serverError.value = ''
}
</script>

<template>
  <div class="auth-page">
    <header class="auth-top">
      <div class="auth-brand">
        <BrandMark :size="40" />
        <div class="auth-brand-words">
          <strong>拾鲜</strong>
          <span>把冰箱，做成餐桌</span>
        </div>
      </div>
    </header>

    <main class="auth-center">
      <div class="auth-layout">
        <div class="auth-art" aria-hidden="true">
          <div class="auth-art-ring"><DishArt category="家常菜" /></div>
        </div>

        <section class="auth-card" :aria-label="isRegister ? '注册账号' : '登录账号'">
          <div class="auth-card-head">
            <h1>{{ isRegister ? '注册拾鲜账号' : '登录拾鲜' }}</h1>
            <p>{{ isRegister ? '创建账号后，食材、购物清单和口味会保存在你的个人空间。' : '登录后继续管理食材库存、购物清单和口味偏好。' }}</p>
          </div>

          <div class="auth-tabs" role="tablist" aria-label="登录或注册">
            <button type="button" role="tab" :aria-selected="!isRegister" :class="{ active: !isRegister }" @click="switchMode('login')">登录</button>
            <button type="button" role="tab" :aria-selected="isRegister" :class="{ active: isRegister }" @click="switchMode('register')">注册</button>
          </div>

          <div v-if="expiredHint && !serverError" class="form-error session-hint">
            <CircleAlert :size="16" />
            <span>登录已过期，请重新登录后继续。</span>
          </div>
          <div v-if="serverError" class="form-error" role="alert">
            <CircleAlert :size="16" />
            <span>{{ serverError }}</span>
          </div>

          <form class="auth-form" novalidate @submit.prevent="submit">
            <div class="field">
              <label for="auth-username">用户名</label>
              <div class="auth-input-wrap">
                <UserRound :size="18" aria-hidden="true" />
                <input
                  id="auth-username"
                  v-model="form.username"
                  class="input"
                  :class="{ 'is-invalid': errors.username }"
                  type="text"
                  autocomplete="username"
                  maxlength="30"
                  placeholder="字母、数字或下划线"
                  :aria-invalid="!!errors.username"
                  @input="errors.username = ''"
                />
              </div>
              <span v-if="errors.username" class="field-error">{{ errors.username }}</span>
            </div>

            <div v-if="isRegister" class="field">
              <label for="auth-nickname">怎么称呼你</label>
              <div class="auth-input-wrap">
                <Leaf :size="18" aria-hidden="true" />
                <input
                  id="auth-nickname"
                  v-model="form.nickname"
                  class="input"
                  :class="{ 'is-invalid': errors.nickname }"
                  type="text"
                  autocomplete="nickname"
                  maxlength="20"
                  placeholder="一个喜欢的昵称"
                  :aria-invalid="!!errors.nickname"
                  @input="errors.nickname = ''"
                />
              </div>
              <span v-if="errors.nickname" class="field-error">{{ errors.nickname }}</span>
            </div>

            <div class="field">
              <label for="auth-password">密码</label>
              <div class="auth-input-wrap auth-password-wrap">
                <input
                  id="auth-password"
                  v-model="form.password"
                  class="input"
                  :class="{ 'is-invalid': errors.password }"
                  :type="showPassword ? 'text' : 'password'"
                  :autocomplete="isRegister ? 'new-password' : 'current-password'"
                  maxlength="64"
                  :placeholder="isRegister ? '至少 6 位' : '输入密码'"
                  :aria-invalid="!!errors.password"
                  @input="errors.password = ''"
                />
                <button
                  type="button"
                  class="password-toggle"
                  :aria-label="showPassword ? '隐藏密码' : '显示密码'"
                  :aria-pressed="showPassword"
                  @click="showPassword = !showPassword"
                >
                  <EyeOff v-if="showPassword" :size="18" />
                  <Eye v-else :size="18" />
                </button>
              </div>
              <span v-if="errors.password" class="field-error">{{ errors.password }}</span>
            </div>

            <button type="submit" class="btn btn-primary btn-lg btn-block auth-submit" :disabled="submitting">
              <span v-if="submitting" class="spinner" aria-hidden="true"></span>
              <span>{{ submitting ? (isRegister ? '正在创建账号…' : '正在登录…') : submitText }}</span>
              <ArrowRight v-if="!submitting" :size="18" aria-hidden="true" />
            </button>
          </form>

          <p class="auth-switch">
            <template v-if="isRegister">已经有账号了？<button type="button" class="btn-link" @click="switchMode('login')">直接登录</button></template>
            <template v-else>还没有账号？<button type="button" class="btn-link" @click="switchMode('register')">注册一个</button></template>
          </p>
          <p class="auth-privacy"><Leaf :size="13" aria-hidden="true" /> 食材、清单和口味都保存在你的个人账号里。</p>
        </section>
      </div>
    </main>
  </div>
</template>

<style scoped>
.auth-page {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: #f1eadc;
}

.auth-top {
  padding: 28px clamp(22px, 5vw, 64px) 0;
}

.auth-brand {
  display: inline-flex;
  align-items: center;
  gap: 12px;
}

.auth-brand-words {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}

.auth-brand-words strong {
  font-family: var(--font-serif);
  font-size: 25px;
  letter-spacing: 0.1em;
  color: var(--pine-deep);
}

.auth-brand-words span {
  margin-top: 2px;
  color: var(--muted);
  font-size: 11.5px;
  letter-spacing: 0.06em;
}

.auth-center {
  display: flex;
  flex: 1;
  align-items: center;
  justify-content: center;
  padding: 24px 24px 64px;
}

.auth-layout {
  display: grid;
  grid-template-columns: minmax(0, 348px) minmax(380px, 440px);
  align-items: center;
  justify-content: center;
  gap: clamp(48px, 7vw, 96px);
  width: 100%;
  max-width: 920px;
}

.auth-art {
  display: flex;
  justify-content: center;
}

.auth-art-ring {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: min(100%, 336px);
  aspect-ratio: 1;
  border-radius: 50%;
  background: #e8dec9;
}

.auth-art-ring::before {
  content: "";
  position: absolute;
  inset: -16px;
  border: 1px dashed #d3c5aa;
  border-radius: 50%;
}

.auth-art-ring .dish-art {
  position: relative;
  width: 86%;
  height: auto;
  filter: drop-shadow(0 16px 18px rgba(85, 60, 35, 0.1));
}

.auth-card {
  width: 100%;
  padding: 32px 34px 28px;
  border: 1px solid #e8decc;
  border-radius: 20px;
  background: #fffdf8;
  box-shadow: 0 28px 60px -48px rgba(64, 47, 29, 0.55);
}

.auth-card-head h1 {
  color: var(--pine-deep);
  font-size: clamp(26px, 2.4vw, 31px);
  line-height: 1.35;
}

.auth-card-head p {
  margin-top: 7px;
  color: var(--muted);
  font-size: 13px;
  line-height: 1.75;
}

.auth-tabs {
  display: flex;
  gap: 26px;
  margin-top: 22px;
  margin-bottom: 22px;
  border-bottom: 1px solid #ebe2d2;
}

.auth-tabs button {
  position: relative;
  padding: 0 2px 11px;
  border-bottom: 2px solid transparent;
  margin-bottom: -1px;
  color: #858777;
  font-size: 14px;
  font-weight: 500;
  transition: color 0.16s ease, border-color 0.16s ease;
}

.auth-tabs button:hover {
  color: var(--pine-deep);
}

.auth-tabs button.active {
  border-bottom-color: var(--pine);
  color: var(--pine-deep);
  font-weight: 600;
}

.session-hint {
  margin-bottom: 13px;
}

.auth-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.auth-form .form-error {
  margin-bottom: 0;
}

.auth-input-wrap {
  position: relative;
  display: flex;
  align-items: center;
}

.auth-input-wrap > svg {
  position: absolute;
  left: 13px;
  color: #9a9c8d;
  pointer-events: none;
}

.auth-input-wrap .input {
  height: 46px;
  padding-left: 41px;
  background: #fffefb;
}

.auth-password-wrap .input {
  padding-left: 13px;
  padding-right: 44px;
}

.password-toggle {
  position: absolute;
  right: 6px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  border-radius: 9px;
  color: #8c9386;
}

.password-toggle:hover {
  color: var(--pine);
  background: var(--pine-soft);
}

.auth-submit {
  margin-top: 6px;
}

.auth-switch {
  margin-top: 19px;
  color: var(--muted);
  font-size: 13px;
  text-align: center;
}

.auth-switch .btn-link {
  display: inline;
  padding: 0 2px;
  font-size: 13px;
}

.auth-privacy {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  margin-top: 22px;
  color: #9a9c8f;
  font-size: 11.5px;
}

@media (max-width: 880px) {
  .auth-layout {
    display: block;
    max-width: 440px;
  }

  .auth-art {
    display: none;
  }

  .auth-center {
    align-items: flex-start;
    padding-top: 30px;
  }
}

@media (max-width: 520px) {
  .auth-top {
    padding: 20px 22px 0;
  }

  .auth-brand :deep(.brand-mark) {
    width: 36px;
    height: 36px;
  }

  .auth-center {
    padding: 24px 18px 42px;
  }

  .auth-card {
    padding: 25px 22px 24px;
    border-radius: 18px;
  }

  .auth-card-head h1 {
    font-size: 26px;
  }

  .auth-tabs {
    margin-top: 19px;
    margin-bottom: 20px;
  }
}
</style>
