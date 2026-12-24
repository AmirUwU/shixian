<script setup>
defineProps({ size: { type: [Number, String], default: 38 } })
</script>

<template>
  <svg :width="size" :height="size" viewBox="0 0 48 48" fill="none" aria-hidden="true" class="brand-mark">
    <rect width="48" height="48" rx="14" fill="currentColor" />
    <path d="M12.5 33.5c0-11.8 8-19.7 23-21.2-.8 12-8 19.8-20 21.2Z" fill="#fbf5e9" />
    <path d="M14.6 36.8c3.1-8.4 8.7-14.7 17.8-20" stroke="currentColor" stroke-width="2.8" stroke-linecap="round" />
    <circle cx="33.8" cy="33.1" r="4.8" fill="#e5875b" />
  </svg>
</template>

<style scoped>
.brand-mark {
  flex: none;
  color: #2f5d46;
}
</style>
