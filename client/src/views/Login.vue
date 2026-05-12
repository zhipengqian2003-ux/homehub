<template>
  <div class="login-page">
    <div class="login-header">
      <div class="logo">🍜</div>
      <h1>吃饭抽奖</h1>
      <p>今天吃什么？让命运来决定吧～</p>
    </div>

    <div class="login-card">
      <van-form @submit="onSubmit">
        <van-cell-group inset>
          <van-field
            v-model="form.username"
            name="username"
            label="👤"
            placeholder="请输入用户名"
            :rules="[{ required: true, message: '请输入用户名' }]"
          />
          <van-field
            v-model="form.password"
            type="password"
            name="password"
            label="🔒"
            placeholder="请输入密码"
            :rules="[{ required: true, message: '请输入密码' }]"
          />
        </van-cell-group>

        <div class="login-actions">
          <van-button round block type="primary" native-type="submit" :loading="loading" class="submit-btn">
            {{ isLogin ? '登录 🎉' : '注册 ✨' }}
          </van-button>
          <div class="toggle-link" @click="toggleMode">
            {{ isLogin ? '没有账号？点这里注册 👉' : '已有账号？点这里登录 👈' }}
          </div>
        </div>
      </van-form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { Form as VanForm, Field as VanField, CellGroup as VanCellGroup, Button as VanButton } from 'vant'
import { login, register } from '../api/user'

const router = useRouter()
const isLogin = ref(true)
const loading = ref(false)
const form = ref({ username: '', password: '' })

function toggleMode() {
  isLogin.value = !isLogin.value
}

async function onSubmit() {
  loading.value = true
  try {
    const api = isLogin.value ? login : register
    const { data } = await api(form.value.username, form.value.password)
    localStorage.setItem('token', data.token)
    localStorage.setItem('user', JSON.stringify(data.user))
    showToast(isLogin.value ? '登录成功 🎊' : '注册成功 🎊')
    router.push('/')
  } catch (e) {
    showToast(e.response?.data?.error || '操作失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 0 24px;
  background: linear-gradient(160deg, #ffecd2 0%, #fcb69f 50%, #ff9a9e 100%);
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
}

.logo {
  font-size: 64px;
  margin-bottom: 8px;
}

.login-header h1 {
  font-size: 28px;
  color: #4a3728;
  margin: 0 0 8px;
  font-weight: 700;
}

.login-header p {
  font-size: 14px;
  color: #7a5c4f;
}

.login-card {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 20px;
  padding: 24px 0;
  box-shadow: 0 8px 32px rgba(252, 182, 159, 0.3);
}

.login-actions {
  padding: 20px 16px 0;
}

.submit-btn {
  background: linear-gradient(135deg, #ff9a9e 0%, #fad0c4 100%);
  border: none;
  font-size: 16px;
  font-weight: 600;
}

.toggle-link {
  text-align: center;
  margin-top: 16px;
  font-size: 13px;
  color: #b07a6a;
}
</style>
