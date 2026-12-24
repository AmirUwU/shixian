<script setup>
import { onBeforeUnmount, onMounted, watch } from 'vue'
import { CircleAlert, CircleHelp } from '@lucide/vue'
import { confirmState, settleConfirm } from '../composables/confirm'

function onKeydown(event) {
  if (event.key === 'Escape' && confirmState.open) {
    event.preventDefault()
    settleConfirm(false)
  }
}

watch(
  () => confirmState.open,
  (open) => {
    document.body.classList.toggle('has-overlay', open)
  },
)

onMounted(() => window.addEventListener('keydown', onKeydown))
onBeforeUnmount(() => window.removeEventListener('keydown', onKeydown))
</script>

<template>
  <Teleport to="body">
    <Transition name="modal">
      <div v-if="confirmState.open" class="modal-backdrop confirm-backdrop" @click.self="settleConfirm(false)">
        <div
          class="confirm-box"
          role="alertdialog"
          aria-modal="true"
          :aria-label="confirmState.title"
        >
          <div class="confirm-icon" :class="{ danger: confirmState.tone === 'danger' }">
            <CircleAlert v-if="confirmState.tone === 'danger'" :size="25" />
            <CircleHelp v-else :size="25" />
          </div>
          <div class="confirm-copy">
            <h2>{{ confirmState.title }}</h2>
            <p v-if="confirmState.message">{{ confirmState.message }}</p>
            <p v-if="confirmState.detail" class="confirm-detail">{{ confirmState.detail }}</p>
          </div>
          <div class="confirm-actions">
            <button type="button" class="btn btn-secondary" @click="settleConfirm(false)">
              {{ confirmState.cancelText }}
            </button>
            <button
              type="button"
              class="btn"
              :class="confirmState.tone === 'danger' ? 'btn-danger' : 'btn-primary'"
              data-autofocus
              @click="settleConfirm(true)"
            >
              {{ confirmState.confirmText }}
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>
