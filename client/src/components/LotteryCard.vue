<template>
  <div class="lottery-card" @click="$emit('roll')">
    <div class="result-area" :class="{ rolling: loading }">
      <slot name="result">
        <span class="placeholder">点击抽奖</span>
      </slot>
    </div>
    <van-button
      :type="buttonType"
      :loading="loading"
      round
      block
      size="large"
    >
      {{ buttonText }}
    </van-button>
  </div>
</template>

<script setup>
import { Button as VanButton } from 'vant'

defineProps({
  loading: { type: Boolean, default: false },
  buttonType: { type: String, default: 'primary' },
  buttonText: { type: String, default: '抽奖' }
})

defineEmits(['roll'])
</script>

<style scoped>
.lottery-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px 16px;
  margin-bottom: 16px;
}

.result-area {
  min-height: 80px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-size: 22px;
  font-weight: bold;
  margin-bottom: 20px;
  transition: all 0.3s;
}

.result-area.rolling {
  animation: pulse 0.5s infinite;
}

.placeholder {
  opacity: 0.7;
  font-size: 16px;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.03); }
}
</style>
