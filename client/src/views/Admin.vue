<template>
  <div class="admin-page">
    <div class="page-header">
      <span class="header-emoji">⚙️</span>
      <h2>管理中心</h2>
    </div>

    <!-- 饭店列表 -->
    <div class="section-header">
      <span>🏠 我的饭店</span>
      <van-button type="primary" size="small" round class="add-btn" @click="showAddRestaurant = true">+ 添加</van-button>
    </div>

    <div class="restaurant-list">
      <van-cell-group inset class="cute-card">
        <template v-for="item in restaurants" :key="item.id">
          <van-cell
            :title="item.name"
            :label="`${getDishCount(item.id)} 道菜`"
            is-link
            :class="{ active: currentRestaurant?.id === item.id }"
            @click="selectRestaurant(item)"
          >
            <template #right-icon>
              <van-switch
                :model-value="!!item.enabled"
                size="20px"
                class="cell-switch"
                active-color="#ff9a9e"
                @click.stop
                @update:model-value="val => handleToggleRestaurant(item.id, val)"
              />
              <van-icon name="delete-o" class="delete-icon" @click.stop="handleDeleteRestaurant(item.id)" />
            </template>
          </van-cell>

          <!-- 当前饭店展开的菜品 -->
          <template v-if="currentRestaurant?.id === item.id">
            <van-cell
              v-for="dish in dishes"
              :key="dish.id"
              :title="`🍽️ ${dish.name}`"
              :value="`¥${dish.price}`"
              class="dish-cell"
            >
              <template #right-icon>
                <van-switch
                  :model-value="!!dish.enabled"
                  size="20px"
                  class="cell-switch"
                  active-color="#ff9a9e"
                  @click.stop
                  @update:model-value="val => handleToggleDish(dish.id, val)"
                />
                <van-icon name="delete-o" class="delete-icon" @click.stop="handleDeleteDish(dish.id)" />
              </template>
            </van-cell>
            <van-cell class="add-dish-cell" @click="showAddDish = true">
              <template #title>
                <span class="add-dish-text">✨ 添加菜品</span>
              </template>
            </van-cell>
          </template>
        </template>

        <van-cell v-if="restaurants.length === 0" class="empty-cell">
          <template #title>
            <span class="empty-text">还没有饭店哦，快去添加吧～ 🏪</span>
          </template>
        </van-cell>
      </van-cell-group>
    </div>

    <!-- 添加饭店弹窗 -->
    <van-dialog
      v-model:show="showAddRestaurant"
      title="🏠 添加饭店"
      show-cancel-button
      confirm-button-color="#ff9a9e"
      @confirm="handleAddRestaurant"
    >
      <van-field
        v-model="newRestaurantName"
        label="名称"
        placeholder="请输入饭店名称"
        class="dialog-field"
      />
    </van-dialog>

    <!-- 添加菜品弹窗 -->
    <van-dialog
      v-model:show="showAddDish"
      title="🍽️ 添加菜品"
      show-cancel-button
      confirm-button-color="#ff9a9e"
      @confirm="handleAddDish"
    >
      <van-field
        v-model="newDish.name"
        label="菜名"
        placeholder="请输入菜名"
        class="dialog-field"
      />
      <van-field
        v-model="newDish.price"
        label="价格"
        type="number"
        placeholder="请输入价格"
        class="dialog-field"
      />
    </van-dialog>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { NavBar as VanNavBar, Button as VanButton, Dialog as VanDialog, Field as VanField, CellGroup as VanCellGroup, Cell as VanCell, Icon as VanIcon, Switch as VanSwitch } from 'vant'
import { useAdmin } from '../composables/useAdmin'

const {
  restaurants,
  dishes,
  currentRestaurant,
  showAddRestaurant,
  showAddDish,
  newRestaurantName,
  newDish,
  fetchRestaurants,
  getDishCount,
  selectRestaurant,
  handleAddRestaurant,
  handleDeleteRestaurant,
  handleToggleRestaurant,
  handleAddDish,
  handleDeleteDish,
  handleToggleDish
} = useAdmin()

onMounted(() => {
  fetchRestaurants()
})
</script>

<style scoped>
.admin-page {
  background: linear-gradient(180deg, #fff5f5 0%, #ffecd2 100%);
  height: 100%;
  display: flex;
  flex-direction: column;
}

.page-header {
  text-align: center;
  padding: 16px 0 4px;
  flex-shrink: 0;
}

.header-emoji {
  font-size: 36px;
}

.page-header h2 {
  font-size: 20px;
  color: #4a3728;
  margin: 4px 0 0;
  font-weight: 700;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px 4px;
  font-size: 15px;
  font-weight: 600;
  color: #4a3728;
  flex-shrink: 0;
}

.add-btn {
  background: linear-gradient(135deg, #ff9a9e 0%, #fad0c4 100%);
  border: none;
  font-weight: 600;
}

.restaurant-list {
  flex: 1;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
  padding: 8px 0 20px;
}

.cute-card {
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(255, 154, 158, 0.1);
}

.active {
  background: #fff5f5;
}

.dish-cell {
  padding-left: 40px;
  background: #fffaf5;
}

.add-dish-cell {
  padding-left: 40px;
  background: #fffaf5;
}

.add-dish-text {
  color: #ff9a9e;
  font-size: 14px;
  font-weight: 500;
}

.empty-cell {
  text-align: center;
}

.empty-text {
  color: #b07a6a;
  font-size: 14px;
}

.cell-switch {
  margin-right: 8px;
}

.delete-icon {
  font-size: 18px;
  color: #ee0a24;
  padding: 0 8px;
}

.dialog-field {
  padding: 12px 16px;
}
</style>
