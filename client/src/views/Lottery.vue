<template>
  <div class="lottery-page">
    <div class="page-header">
      <span class="header-emoji">🎰</span>
      <h2>今天吃什么？</h2>
    </div>

    <!-- 切换 Tab -->
    <div class="tab-wrapper">
      <div class="tab-bar">
        <div
          class="tab-item"
          :class="{ active: activeTab === 'restaurant' }"
          @click="onTabChange('restaurant')"
        >🏠 抽饭店</div>
        <div
          class="tab-item"
          :class="{ active: activeTab === 'dish' }"
          @click="onTabChange('dish')"
        >🍽️ 抽菜品</div>
      </div>
    </div>

    <!-- 菜品模式下的饭店筛选 -->
    <div v-if="mode === 'dish'" class="filter-bar">
      <van-dropdown-menu active-color="#ff9a9e">
        <van-dropdown-item
          v-model="selectedRestaurantId"
          :options="restaurantOptions"
          @change="onRestaurantFilterChange"
        />
      </van-dropdown-menu>
    </div>

    <!-- 转盘 -->
    <div class="wheel-section">
      <div class="wheel-wrapper">
        <LuckyWheel
          :key="mode"
          ref="wheelRef"
          width="280px"
          height="280px"
          :prizes="prizes"
          :blocks="blocks"
          :buttons="buttons"
          :defaultConfig="wheelConfig"
          @start="onWheelStart"
          @end="onWheelEnd"
        />
        <!-- 覆盖在转盘中间的按钮 -->
        <div
          class="center-btn"
          :class="{ spinning: isSpinning }"
          @click="isSpinning ? stopWheel() : onWheelStart()"
        >
          {{ isSpinning ? '停' : 'GO' }}
        </div>
      </div>
    </div>

    <!-- 结果弹窗 -->
    <van-dialog
      v-model:show="showResult"
      :title="mode === 'restaurant' ? '🎊 抽中饭店' : '🎊 抽中菜品'"
      confirm-button-text="好的"
      confirm-button-color="#ff9a9e"
    >
      <div class="result-dialog">
        <span class="result-name">{{ pickedResult?.name }}</span>
        <span v-if="mode === 'dish' && pickedResult" class="result-detail">
          {{ pickedResult.restaurant_name }} · ¥{{ pickedResult.price }}
        </span>
      </div>
    </van-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { DropdownMenu as VanDropdownMenu, DropdownItem as VanDropdownItem, Dialog as VanDialog } from 'vant'
import { LuckyWheel } from '@lucky-canvas/vue'
import { useLottery } from '../composables/useLottery'

const {
  mode,
  prizes,
  pickedResult,
  wheelRef,
  isSpinning,
  showResult,
  selectedRestaurantId,
  restaurantOptions,
  switchMode,
  onWheelStart,
  onWheelEnd,
  stopWheel,
  onRestaurantFilterChange
} = useLottery()

const activeTab = ref('restaurant')

function onTabChange(name) {
  activeTab.value = name
  switchMode(name)
}

const blocks = [
  { padding: '10px', background: '#ffecd2' }
]

const wheelConfig = {
  decelerationTime: 1500,
  accelerationTime: 500
}

const buttons = [{
  radius: '30%',
  background: '#ff9a9e',
  pointer: true,
  fonts: []
}]
</script>

<style scoped>
.lottery-page {
  background: linear-gradient(180deg, #fff5f5 0%, #ffecd2 100%);
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.page-header {
  text-align: center;
  padding: 12px 0 4px;
  flex-shrink: 0;
}

.header-emoji {
  font-size: 32px;
}

.page-header h2 {
  font-size: 18px;
  color: #4a3728;
  margin: 2px 0 0;
  font-weight: 700;
}

.tab-wrapper {
  padding: 8px 16px;
  flex-shrink: 0;
}

.tab-bar {
  display: flex;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 25px;
  padding: 4px;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 8px 0;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
  color: #7a5c4f;
  transition: all 0.3s;
}

.tab-item.active {
  background: linear-gradient(135deg, #ff9a9e 0%, #fad0c4 100%);
  color: #fff;
  box-shadow: 0 2px 8px rgba(255, 154, 158, 0.3);
}

.filter-bar {
  padding: 4px 16px;
  flex-shrink: 0;
}

.wheel-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 16px;
}

.wheel-wrapper {
  display: flex;
  justify-content: center;
  position: relative;
}

.center-btn {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 80px;
  height: 80px;
  margin-left: -40px;
  margin-top: -40px;
  border-radius: 50%;
  z-index: 10;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, #ff9a9e 0%, #fad0c4 100%);
  box-shadow: 0 4px 12px rgba(255, 154, 158, 0.4);
  transition: all 0.3s;
}

.center-btn.spinning {
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  color: #7a5c4f;
  box-shadow: 0 4px 12px rgba(252, 182, 159, 0.4);
}

.result-dialog {
  text-align: center;
  padding: 20px 16px;
}

.result-name {
  display: block;
  font-size: 24px;
  font-weight: bold;
  color: #4a3728;
}

.result-detail {
  display: block;
  font-size: 14px;
  color: #7a5c4f;
  margin-top: 8px;
}
</style>
