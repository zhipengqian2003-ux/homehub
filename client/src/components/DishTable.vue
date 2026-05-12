<template>
  <div class="dish-list">
    <van-cell-group :title="restaurantName" inset>
      <van-cell
        v-for="item in dishes"
        :key="item.id"
        :title="item.name"
        :value="`¥${item.price}`"
      >
        <template #right-icon>
          <van-icon name="delete-o" class="delete-icon" @click.stop="$emit('delete', item.id)" />
        </template>
      </van-cell>
      <van-cell v-if="dishes.length === 0" title="暂无菜品" />
    </van-cell-group>
  </div>
</template>

<script setup>
import { CellGroup as VanCellGroup, Cell as VanCell, Icon as VanIcon } from 'vant'

defineProps({
  dishes: { type: Array, required: true },
  restaurantName: { type: String, required: true }
})

defineEmits(['delete'])
</script>

<style scoped>
.dish-list {
  margin-top: 12px;
}

.delete-icon {
  font-size: 18px;
  color: #ee0a24;
  padding: 0 8px;
}
</style>
