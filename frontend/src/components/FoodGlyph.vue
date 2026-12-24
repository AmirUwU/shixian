<script setup>
import { Apple, Bean, Carrot, Drumstick, Egg, Fish, Leaf, Package, Soup, Sprout, Wheat } from '@lucide/vue'

defineProps({
  category: { type: String, default: '其它' },
  size: { type: [Number, String], default: 20 },
})

const icons = {
  蔬菜: Carrot,
  水果: Apple,
  肉禽: Drumstick,
  水产: Fish,
  蛋奶: Egg,
  豆制品: Bean,
  菌菇: Sprout,
  主食: Wheat,
  干货: Package,
  调味: Soup,
  其它: Leaf,
}
</script>

<template>
  <span class="food-glyph" :data-category="category" aria-hidden="true">
    <component :is="icons[category] || Leaf" :size="size" :stroke-width="1.8" />
  </span>
</template>
