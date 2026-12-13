<template>
  <div class="settings-page">
    <div class="page-header">
      <span class="header-emoji">🔧</span>
      <h2>设置</h2>
    </div>

    <!-- 当前账号 -->
    <div class="user-card">
      <div class="avatar">👤</div>
      <div class="user-info">
        <span class="username">{{ username }}</span>
        <span class="user-tip">当前登录账号</span>
      </div>
    </div>

    <!-- 退出登录 -->
    <div class="action-card">
      <van-button round block class="logout-btn" @click="handleLogout">
        退出登录
      </van-button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { Button as VanButton, showConfirmDialog, showToast } from 'vant'

const router = useRouter()

const username = computed(() => {
  try {
    const user = JSON.parse(localStorage.getItem('user') || 'null')
    return user?.username || '未知用户'
  } catch {
    return '未知用户'
  }
})

async function handleLogout() {
  try {
    await showConfirmDialog({
      title: '退出登录',
      message: '确定要退出当前账号吗？',
      confirmButtonText: '退出',
      confirmButtonColor: '#ff9a9e'
    })
  } catch {
    return
  }

  localStorage.removeItem('token')
  localStorage.removeItem('user')
  showToast('已退出登录')
  router.replace('/login')
}
</script>

<style scoped>
.settings-page {
  min-height: 100%;
  padding-bottom: 24px;
  background: linear-gradient(180deg, #fff5f5 0%, #ffecd2 100%);
}

.page-header {
  text-align: center;
  padding: 16px 0 8px;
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

.user-card {
  margin: 8px 16px 0;
  padding: 20px 16px;
  display: flex;
  align-items: center;
  gap: 14px;
  background: #fff;
  border-radius: 18px;
  box-shadow: 0 4px 16px rgba(255, 154, 158, 0.12);
}

.avatar {
  width: 52px;
  height: 52px;
  flex-shrink: 0;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  background: linear-gradient(135deg, #ff9a9e 0%, #fad0c4 100%);
  box-shadow: 0 4px 12px rgba(255, 154, 158, 0.3);
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.username {
  font-size: 17px;
  font-weight: 700;
  color: #4a3728;
}

.user-tip {
  font-size: 12px;
  color: #b07a6a;
}

.action-card {
  margin: 24px 16px 0;
}

.logout-btn {
  background: #fff;
  border: 1px solid #ffd6d6;
  color: #ee0a24;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(238, 10, 36, 0.08);
}
</style>
