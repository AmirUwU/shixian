<script setup>
import { onMounted } from 'vue'
import { RouterView } from 'vue-router'
import ToastHost from './components/ToastHost.vue'
import ConfirmHost from './components/ConfirmHost.vue'
import { auth } from './stores/auth'
import { metaStore } from './stores/meta'

onMounted(() => {
  auth.ensure()
  metaStore.load().catch(() => {})
})
</script>

<template>
  <RouterView />
  <ToastHost />
  <ConfirmHost />
</template>
