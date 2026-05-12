<template>
  <div class="lottery-page">
    <div class="page-header">
      <span class="header-emoji">🎰</span>
      <h2>今天吃什么？</h2>
    </div>

    <!-- 切换 Tab -->
    <van-tabs v-model:active="activeTab" @change="onTabChange" class="mode-tabs" color="#ff9a9e" title-active-color="#ff9a9e">
      <van-tab title="🏠 抽饭店" name="restaurant" />
      <van-tab title="🍽️ 抽菜品" name="dish" />
    </van-tabs>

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
          ref="wheelRef"
          width="300px"
          height="300px"
          :prizes="prizes"
          :blocks="blocks"
          :buttons="buttons"
          :defaultConfig="wheelConfig"
          @start="onWheelStart"
          @end="onWheelEnd"
        />
      </div>

      <!-- 停止按钮 -->
      <van-button
        v-if="isSpinning"
        type="warning"
        round
        block
        size="large"
        class="stop-btn"
        @click="onStop"
      >
        🛑 停止
      </van-button>

      <!-- 结果展示 -->
      <div v-if="pickedResult" class="result-card">
        <template v-if="mode === 'restaurant'">
          <span class="result-emoji">🎊</span>
          <span class="result-label">抽中饭店</span>
          <span class="result-name">{{ pickedResult.name }}</span>
        </template>
        <template v-else>
          <span class="result-emoji">🎊</span>
          <span class="result-label">抽中菜品</span>
          <span class="result-name">{{ pickedResult.name }}</span>
          <span class="result-detail">{{ pickedResult.restaurant_name }} · ¥{{ pickedResult.price }}</span>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { NavBar as VanNavBar, Tabs as VanTabs, Tab as VanTab, DropdownMenu as VanDropdownMenu, DropdownItem as VanDropdownItem, Button as VanButton } from 'vant'
import { LuckyWheel } from '@lucky-canvas/vue'
import { useLottery } from '../composables/useLottery'

const {
  mode,
  prizes,
  pickedResult,
  wheelRef,
  isSpinning,
  selectedRestaurantId,
  restaurantOptions,
  switchMode,
  onWheelStart,
  onWheelEnd,
  onStop,
  onRestaurantFilterChange
} = useLottery()

const activeTab = ref('restaurant')

function onTabChange(name) {
  switchMode(name)
}

const blocks = [
  { padding: '12px', background: '#ffecd2', borderRadius: '50%' }
]

const wheelConfig = {
  decelerationTime: 1500,
  accelerationTime: 500
}

const buttons = [{
  radius: '32%',
  background: 'linear-gradient(135deg, #ff9a9e 0%, #fad0c4 100%)',
  pointer: true,
  fonts: [{ text: 'GO', top: '-12px', fontSize: '18px', fontColor: '#fff', fontWeight: '700' }]
}]
</script>

<style scoped>
.lottery-page {
  background: linear-gradient(180deg, #fff5f5 0%, #ffecd2 100%);
  min-height: 100%;
  padding-bottom: 20px;
}

.page-header {
  text-align: center;
  padding: 20px 0 8px;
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

.mode-tabs {
  margin-bottom: 0;
}

.filter-bar {
  padding: 8px 16px;
}

.wheel-section {
  background: rgba(255, 255, 255, 0.85);
  border-radius: 20px;
  margin: 12px 16px;
  padding: 24px 16px;
  box-shadow: 0 4px 20px rgba(255, 154, 158, 0.15);
}

.wheel-wrapper {
  display: flex;
  justify-content: center;
}

.stop-btn {
  margin-top: 16px;
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  border: none;
  color: #7a5c4f;
  font-weight: 600;
  font-size: 16px;
}

.result-card {
  margin-top: 20px;
  text-align: center;
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  border-radius: 16px;
  padding: 20px 16px;
  color: #4a3728;
}

.result-emoji {
  display: block;
  font-size: 32px;
  margin-bottom: 4px;
}

.result-label {
  display: block;
  font-size: 13px;
  opacity: 0.7;
}

.result-name {
  display: block;
  font-size: 24px;
  font-weight: bold;
  margin-top: 4px;
}

.result-detail {
  display: block;
  font-size: 13px;
  opacity: 0.7;
  margin-top: 6px;
}
</style>
