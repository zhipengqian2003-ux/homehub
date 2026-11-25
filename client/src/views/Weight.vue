<template>
  <div class="weight-page">
    <div class="page-header">
      <span class="header-emoji">⚖️</span>
      <h2>体重记录</h2>
    </div>

    <!-- 数据概览 -->
    <section class="card stats-card">
      <div
        class="card-header"
        role="button"
        tabindex="0"
        :aria-expanded="expanded.stats"
        @click="toggle('stats')"
        @keydown.enter.prevent="toggle('stats')"
        @keydown.space.prevent="toggle('stats')"
      >
        <span class="card-title">📊 数据概览</span>
        <van-icon name="arrow-down" class="collapse-arrow" :class="{ expanded: expanded.stats }" />
      </div>
      <div
        class="collapse-body"
        :class="{ collapsed: !expanded.stats }"
        :inert="!expanded.stats || undefined"
      >
        <div class="collapse-inner">
          <div class="card-body">
            <div class="stats-row">
              <div class="stat">
                <span class="stat-value">
                  {{ latestWeight }}<small v-if="latest">kg</small>
                </span>
                <span class="stat-label">最近体重</span>
              </div>
              <div class="stat">
                <span class="stat-value" :class="diffClass">{{ diffText }}</span>
                <span class="stat-label">较上次</span>
              </div>
              <div class="stat">
                <span class="stat-value">{{ records.length }}<small>次</small></span>
                <span class="stat-label">累计记录</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 折线图 -->
    <section class="card chart-card">
      <div
        class="card-header"
        role="button"
        tabindex="0"
        :aria-expanded="expanded.chart"
        @click="toggle('chart')"
        @keydown.enter.prevent="toggle('chart')"
        @keydown.space.prevent="toggle('chart')"
      >
        <span class="card-title">📈 体重趋势</span>
        <van-icon name="arrow-down" class="collapse-arrow" :class="{ expanded: expanded.chart }" />
      </div>
      <div
        class="collapse-body"
        :class="{ collapsed: !expanded.chart }"
        :inert="!expanded.chart || undefined"
      >
        <div class="collapse-inner">
          <div class="card-body">
            <WeightChart :points="chartPoints" />
          </div>
        </div>
      </div>
    </section>

    <!-- 填写体重 -->
    <section class="card form-card">
      <div
        class="card-header"
        role="button"
        tabindex="0"
        :aria-expanded="expanded.form"
        @click="toggle('form')"
        @keydown.enter.prevent="toggle('form')"
        @keydown.space.prevent="toggle('form')"
      >
        <span class="card-title">✍️ 记录体重</span>
        <van-icon name="arrow-down" class="collapse-arrow" :class="{ expanded: expanded.form }" />
      </div>
      <div
        class="collapse-body"
        :class="{ collapsed: !expanded.form }"
        :inert="!expanded.form || undefined"
      >
        <div class="collapse-inner">
          <div class="card-body">
            <van-field
              v-model="weightInput"
              type="number"
              label="体重"
              placeholder="例如 62.5"
              input-align="right"
              class="form-field"
            >
              <template #button>
                <span class="input-unit">kg</span>
              </template>
            </van-field>
            <van-field
              :model-value="recordDate"
              readonly
              is-link
              label="日期"
              input-align="right"
              class="form-field"
              @click="openDatePicker"
            />
            <div class="form-actions">
              <van-button
                round
                block
                class="submit-btn"
                :loading="submitting"
                loading-text="保存中..."
                @click="submitWeight"
              >
                保存记录
              </van-button>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 历史记录 -->
    <section class="card history-card">
      <div
        class="card-header"
        role="button"
        tabindex="0"
        :aria-expanded="expanded.history"
        @click="toggle('history')"
        @keydown.enter.prevent="toggle('history')"
        @keydown.space.prevent="toggle('history')"
      >
        <span class="card-title">🗂️ 历史记录</span>
        <van-icon name="arrow-down" class="collapse-arrow" :class="{ expanded: expanded.history }" />
      </div>
      <div
        class="collapse-body"
        :class="{ collapsed: !expanded.history }"
        :inert="!expanded.history || undefined"
      >
        <div class="collapse-inner">
          <div class="card-body history-body">
            <van-cell-group v-if="historyRecords.length" inset class="history-group">
              <van-cell
                v-for="item in historyRecords"
                :key="item.id"
                :title="formatDate(item.record_date)"
                :value="`${Number(item.weight).toFixed(1)} kg`"
                center
              >
                <template #right-icon>
                  <van-icon name="delete-o" class="delete-icon" @click.stop="removeRecord(item.id)" />
                </template>
              </van-cell>
            </van-cell-group>
            <div v-else class="empty-tip">还没有记录，写下第一条吧～</div>
          </div>
        </div>
      </div>
    </section>

    <!-- 日期选择 -->
    <van-popup v-model:show="showDatePicker" position="bottom" round>
      <van-date-picker
        v-model="pickerDate"
        title="选择日期"
        :min-date="minDate"
        :max-date="maxDate"
        @confirm="confirmDate"
        @cancel="showDatePicker = false"
      />
    </van-popup>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import {
  Field as VanField,
  Button as VanButton,
  CellGroup as VanCellGroup,
  Cell as VanCell,
  Icon as VanIcon,
  Popup as VanPopup,
  DatePicker as VanDatePicker
} from 'vant'
import { useWeight } from '../composables/useWeight'
import WeightChart from '../components/WeightChart.vue'

const {
  records,
  submitting,
  weightInput,
  recordDate,
  showDatePicker,
  pickerDate,
  minDate,
  maxDate,
  chartPoints,
  historyRecords,
  latest,
  latestWeight,
  diffText,
  diffClass,
  formatDate,
  openDatePicker,
  confirmDate,
  fetchRecords,
  submitWeight,
  removeRecord
} = useWeight()

// 各模块的折叠状态，默认全部展开
const expanded = reactive({
  stats: true,
  chart: true,
  form: true,
  history: true
})

function toggle(key) {
  expanded[key] = !expanded[key]
}

onMounted(() => {
  fetchRecords()
})
</script>

<style scoped>
.weight-page {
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

.card {
  margin: 14px 16px 0;
  background: #fff;
  border-radius: 18px;
  box-shadow: 0 4px 16px rgba(255, 154, 158, 0.12);
  overflow: hidden;
}

.stats-card {
  margin-top: 8px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  cursor: pointer;
  user-select: none;
  -webkit-tap-highlight-color: transparent;
}

.card-title {
  font-size: 14px;
  font-weight: 600;
  color: #4a3728;
}

.collapse-arrow {
  font-size: 14px;
  color: #b07a6a;
  transition: transform 0.25s ease;
}

.collapse-arrow.expanded {
  transform: rotate(180deg);
}

/* 用 grid-template-rows 做高度过渡，不需要 JS 计算内容高度 */
.collapse-body {
  display: grid;
  grid-template-rows: 1fr;
  transition: grid-template-rows 0.28s ease;
}

.collapse-body.collapsed {
  grid-template-rows: 0fr;
}

.collapse-inner {
  overflow: hidden;
  min-height: 0;
}

.card-body {
  padding: 0 16px 14px;
}

.stats-card .card-body {
  padding: 0 8px 14px;
}

.stats-row {
  display: flex;
  align-items: center;
}

.stat {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #ff7a81;
  line-height: 1.2;
}

.stat-value small {
  font-size: 11px;
  font-weight: 500;
  color: #b07a6a;
  margin-left: 2px;
}

.stat-label {
  font-size: 11px;
  color: #b07a6a;
}

.diff-up {
  color: #f56c6c;
}

.diff-down {
  color: #4caf50;
}

.diff-flat {
  color: #b07a6a;
}

.form-field {
  padding: 10px 0;
  border-bottom: 1px solid #fff0f0;
}

.input-unit {
  font-size: 13px;
  color: #b07a6a;
}

.form-actions {
  padding-top: 14px;
}

.submit-btn {
  background: linear-gradient(135deg, #ff9a9e 0%, #fad0c4 100%);
  border: none;
  color: #fff;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(255, 154, 158, 0.35);
}

.history-card .history-body {
  padding: 0 0 10px;
}

.history-group {
  margin: 0 12px;
  border-radius: 14px;
  overflow: hidden;
}

.delete-icon {
  font-size: 18px;
  color: #ee0a24;
  padding-left: 12px;
}

.empty-tip {
  text-align: center;
  color: #b07a6a;
  font-size: 13px;
  padding: 12px 0 4px;
}
</style>
