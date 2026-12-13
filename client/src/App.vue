<template>
  <div id="app">
    <div class="page-content">
      <router-view />
    </div>
    <van-tabbar v-if="showTabbar" v-model="activeTab" route active-color="#ff9a9e" inactive-color="#c4a99a" class="cute-tabbar">
      <van-tabbar-item to="/lottery">
        <template #icon>
          <span class="tab-emoji">🎰</span>
        </template>
        抽奖
      </van-tabbar-item>
      <van-tabbar-item to="/weight">
        <template #icon>
          <span class="tab-emoji">⚖️</span>
        </template>
        体重
      </van-tabbar-item>
      <van-tabbar-item to="/admin">
        <template #icon>
          <span class="tab-emoji">⚙️</span>
        </template>
        管理
      </van-tabbar-item>
      <van-tabbar-item to="/settings">
        <template #icon>
          <span class="tab-emoji">🔧</span>
        </template>
        设置
      </van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { Tabbar as VanTabbar, TabbarItem as VanTabbarItem } from 'vant'

const route = useRoute()
const activeTab = ref(0)
const showTabbar = computed(() => route.path !== '/login')
</script>

<style>
* {
  box-sizing: border-box;
}

html, body {
  margin: 0;
  padding: 0;
  height: 100%;
  overflow: hidden;
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Segoe UI', Roboto, sans-serif;
  background: #fff5f5;
  -webkit-font-smoothing: antialiased;
}

#app {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.page-content {
  flex: 1;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
}

.cute-tabbar {
  flex-shrink: 0;
  border-top: 1px solid #ffecd2;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
}

.tab-emoji {
  font-size: 20px;
}
</style>
