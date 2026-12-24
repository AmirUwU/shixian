<script setup>
import { Leaf } from '@lucide/vue'

defineProps({
  title: { type: String, required: true },
  text: { type: String, default: '' },
  compact: { type: Boolean, default: false },
})
</script>

<template>
  <div class="empty-state" :class="{ compact }">
    <div class="empty-art" aria-hidden="true">
      <slot name="art">
        <span class="empty-art-ring"></span>
        <Leaf :size="34" :stroke-width="1.5" />
      </slot>
    </div>
    <h3>{{ title }}</h3>
    <p v-if="text">{{ text }}</p>
    <div v-if="$slots.default" class="empty-actions">
      <slot />
    </div>
  </div>
</template>
