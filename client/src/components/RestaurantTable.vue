<template>
  <div class="restaurant-list">
    <van-cell-group inset>
      <van-cell
        v-for="item in restaurants"
        :key="item.id"
        :title="item.name"
        :label="`${getDishCount(item.id)} 道菜`"
        is-link
        @click="$emit('select', item)"
      >
        <template #right-icon>
          <van-icon name="delete-o" class="delete-icon" @click.stop="$emit('delete', item.id)" />
        </template>
      </van-cell>
    </van-cell-group>
  </div>
</template>

<script setup>
import { CellGroup as VanCellGroup, Cell as VanCell, Icon as VanIcon } from 'vant'

defineProps({
  restaurants: { type: Array, required: true },
  getDishCount: { type: Function, required: true }
})

defineEmits(['select', 'delete'])
</script>

<style scoped>
.restaurant-list {
  margin-top: 12px;
}

.delete-icon {
  font-size: 18px;
  color: #ee0a24;
  padding: 0 8px;
}
</style>
