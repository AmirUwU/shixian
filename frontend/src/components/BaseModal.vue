<script setup>
import { nextTick, onBeforeUnmount, ref, watch } from 'vue'
import { X } from '@lucide/vue'

const props = defineProps({
  open: { type: Boolean, default: false },
  title: { type: String, default: '' },
  subtitle: { type: String, default: '' },
  width: { type: String, default: '540px' },
  busy: { type: Boolean, default: false },
})
const emit = defineEmits(['close'])
const panel = ref(null)
let lastFocus = null

function requestClose() {
  if (!props.busy) emit('close')
}

function onKeydown(event) {
  if (event.key === 'Escape' && props.open) {
    event.preventDefault()
    requestClose()
  }
}

function syncOverlay(open) {
  document.body.classList.toggle('has-overlay', open)
}

watch(
  () => props.open,
  async (open) => {
    syncOverlay(open)
    if (open) {
      lastFocus = document.activeElement
      await nextTick()
      const target = panel.value?.querySelector('[data-autofocus], input:not([type="hidden"]), select, textarea, button')
      target?.focus?.()
    } else {
      lastFocus?.focus?.()
    }
  },
  { immediate: true },
)

window.addEventListener('keydown', onKeydown)
onBeforeUnmount(() => {
  window.removeEventListener('keydown', onKeydown)
  syncOverlay(false)
})
</script>

<template>
  <Teleport to="body">
    <Transition name="modal">
      <div v-if="open" class="modal-backdrop" @mousedown.self="requestClose">
        <section
          ref="panel"
          class="modal-panel"
          :style="{ maxWidth: width }"
          role="dialog"
          aria-modal="true"
          :aria-label="title"
        >
          <header class="modal-head">
            <div>
              <h2>{{ title }}</h2>
              <p v-if="subtitle">{{ subtitle }}</p>
            </div>
            <button type="button" class="icon-btn modal-close" aria-label="关闭弹窗" :disabled="busy" @click="requestClose">
              <X :size="19" />
            </button>
          </header>
          <div class="modal-body">
            <slot />
          </div>
          <footer v-if="$slots.footer" class="modal-foot">
            <slot name="footer" />
          </footer>
        </section>
      </div>
    </Transition>
  </Teleport>
</template>
