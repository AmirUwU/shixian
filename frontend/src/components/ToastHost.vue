<script setup>
import { CircleAlert, CircleCheck, Info, X } from '@lucide/vue'
import { toast, toastState } from '../composables/toast'

const icons = { success: CircleCheck, error: CircleAlert, info: Info }
</script>

<template>
  <Teleport to="body">
    <TransitionGroup name="toast" tag="div" class="toast-stack" aria-live="polite" aria-atomic="false">
      <div v-for="item in toastState.items" :key="item.id" class="toast-item" :class="`is-${item.type}`">
        <component :is="icons[item.type] || Info" :size="19" :stroke-width="2" aria-hidden="true" />
        <span>{{ item.message }}</span>
        <button type="button" class="toast-close" aria-label="关闭提示" @click="toast.dismiss(item.id)">
          <X :size="15" />
        </button>
      </div>
    </TransitionGroup>
  </Teleport>
</template>
