<script setup>
import { computed } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import { ArrowLeft, BookOpen, ChefHat } from '@lucide/vue'

const route = useRoute()
const requestedPath = computed(() => {
  const full = route.fullPath || ''
  return full.length > 80 ? `${full.slice(0, 80)}…` : full
})
</script>

<template>
  <div class="page not-found-page">
    <section class="panel not-found-card">
      <div class="lost-art" aria-hidden="true">
        <span class="art-ring ring-one"></span>
        <span class="art-ring ring-two"></span>
        <span class="art-number">404</span>
        <span class="art-bowl"><ChefHat :size="38" :stroke-width="1.5" /></span>
      </div>
      <div class="lost-copy">
        <h1>这道「菜」不在菜单上</h1>
        <p>你找的页面可能被端走了，或者链接写得有点匆忙。别担心，冰箱还在，菜谱也都在。</p>
        <p v-if="requestedPath" class="lost-path">没能找到：<code>{{ requestedPath }}</code></p>
        <div class="lost-actions">
          <RouterLink to="/dashboard" class="btn btn-primary btn-lg"><ArrowLeft :size="17" /> 回到工作台</RouterLink>
          <RouterLink to="/recipes" class="btn btn-secondary btn-lg"><BookOpen :size="17" /> 去翻菜谱</RouterLink>
          <RouterLink to="/recommendations" class="btn-link">看看今天推荐什么</RouterLink>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.not-found-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: min(660px, calc(100vh - 150px));
}

.not-found-card {
  position: relative;
  display: flex;
  align-items: center;
  gap: 50px;
  width: min(860px, 100%);
  padding: 48px 54px;
  overflow: hidden;
  background: #fffcf4;
}

.not-found-card::after {
  content: "";
  position: absolute;
  right: -110px;
  bottom: -150px;
  width: 320px;
  height: 320px;
  border: 1px dashed #e3d7c2;
  border-radius: 50%;
  pointer-events: none;
}

.lost-art {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex: none;
  width: 215px;
  height: 226px;
}

.art-ring {
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
}

.ring-one {
  inset: 3px 0 10px;
  background: #eff3e6;
  border: 1px solid #dce6d1;
}

.ring-two {
  inset: 24px 22px 32px;
  border: 1px dashed #c3d2b8;
}

.art-number {
  position: relative;
  font-family: var(--font-serif);
  color: var(--pine-deep);
  font-size: 72px;
  font-weight: 700;
  line-height: 1;
  letter-spacing: -0.04em;
  transform: translateX(-6px);
}

.art-bowl {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 72px;
  height: 56px;
  margin-top: -4px;
  border-radius: 8px 8px 30px 30px;
  background: var(--orange);
  color: #fff7ea;
  border-top: 5px solid #e78a60;
  box-shadow: 0 12px 20px -15px rgba(140, 69, 33, 0.75);
}

.lost-copy {
  position: relative;
  z-index: 1;
  min-width: 0;
}

.lost-copy h1 {
  color: var(--pine-deep);
  font-size: clamp(28px, 3.3vw, 36px);
  line-height: 1.35;
}

.lost-copy > p {
  max-width: 430px;
  margin-top: 11px;
  color: var(--muted);
  font-size: 13.5px;
  line-height: 1.8;
}

.lost-copy .lost-path {
  margin-top: 12px;
  color: #8f907f;
  font-size: 11.5px;
  line-height: 1.6;
}

.lost-path code {
  padding: 2px 6px;
  border-radius: 5px;
  background: #f3ede0;
  color: #6d7566;
  font-family: Consolas, "Courier New", monospace;
  font-size: 11px;
  overflow-wrap: anywhere;
}

.lost-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 24px;
}

.lost-actions .btn-link {
  margin-left: 3px;
  font-size: 12.5px;
}

@media (max-width: 760px) {
  .not-found-page {
    align-items: flex-start;
    min-height: 0;
  }

  .not-found-card {
    flex-direction: column;
    gap: 18px;
    padding: 32px 22px 36px;
    text-align: center;
  }

  .lost-art {
    width: 185px;
    height: 195px;
  }

  .art-number {
    font-size: 60px;
  }

  .art-bowl {
    width: 62px;
    height: 48px;
  }

  .lost-copy > p {
    margin-left: auto;
    margin-right: auto;
  }

  .lost-actions {
    justify-content: center;
  }

  .lost-actions .btn {
    flex: 1 1 150px;
  }

  .lost-actions .btn-link {
    flex-basis: 100%;
    justify-content: center;
    margin-top: 4px;
  }
}
</style>
