<template>
  <div class="weight-chart">
    <svg
      v-if="plotted.length"
      class="chart-svg"
      :viewBox="`0 0 ${WIDTH} ${HEIGHT}`"
      preserveAspectRatio="xMidYMid meet"
      role="img"
      aria-label="体重变化折线图"
    >
      <defs>
        <linearGradient id="weight-area-gradient" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stop-color="#ff9a9e" stop-opacity="0.35" />
          <stop offset="100%" stop-color="#ff9a9e" stop-opacity="0.02" />
        </linearGradient>
      </defs>

      <!-- 横向网格线与纵轴刻度 -->
      <g v-for="(tick, index) in yTicks" :key="`y-${index}`">
        <line
          :x1="PAD.left"
          :y1="tick.y"
          :x2="WIDTH - PAD.right"
          :y2="tick.y"
          class="grid-line"
        />
        <text :x="PAD.left - 8" :y="tick.y + 3" text-anchor="end" class="axis-text">
          {{ tick.label }}
        </text>
      </g>

      <!-- 折线下方的面积填充 -->
      <path :d="areaPath" fill="url(#weight-area-gradient)" />

      <!-- 折线 -->
      <polyline :points="linePoints" class="weight-line" />

      <!-- 数据点 -->
      <circle
        v-for="(point, index) in plotted"
        :key="`p-${index}`"
        :cx="point.x"
        :cy="point.y"
        r="4"
        class="weight-dot"
      >
        <title>{{ point.date }}：{{ point.weight.toFixed(1) }} kg</title>
      </circle>

      <!-- 最新一条的数值 -->
      <text
        :x="latestPoint.x"
        :y="latestPoint.y - 12"
        :text-anchor="latestAnchor"
        class="latest-value"
      >
        {{ latestPoint.valueLabel }}
      </text>

      <!-- 横轴日期 -->
      <text
        v-for="(label, index) in xLabels"
        :key="`x-${index}`"
        :x="label.x"
        :y="HEIGHT - 8"
        :text-anchor="label.anchor"
        class="axis-text"
      >
        {{ label.label }}
      </text>
    </svg>

    <div v-else class="chart-empty">
      <span class="empty-emoji">🌱</span>
      <span>还没有体重记录，先记下第一笔吧～</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  /** 数据点：{ date: 'yyyy-MM-dd', weight: Number }，后端已按日期升序返回 */
  points: {
    type: Array,
    default: () => []
  }
})

const WIDTH = 340
const HEIGHT = 190
const PAD = { top: 24, right: 18, bottom: 28, left: 46 }

function parseDate(dateStr) {
  const [year, month, day] = dateStr.split('-').map(Number)
  return new Date(year, month - 1, day)
}

function formatShort(dateStr) {
  const [, month, day] = dateStr.split('-')
  return `${Number(month)}/${Number(day)}`
}

const sorted = computed(() =>
  [...props.points]
    .filter(point => point && point.date && Number.isFinite(Number(point.weight)))
    .map(point => ({ date: point.date, weight: Number(point.weight) }))
    .sort((a, b) => a.date.localeCompare(b.date))
)

const xDomain = computed(() => {
  if (!sorted.value.length) return [0, 1]
  const times = sorted.value.map(point => parseDate(point.date).getTime())
  return [Math.min(...times), Math.max(...times)]
})

const yDomain = computed(() => {
  if (!sorted.value.length) return [0, 1]
  let min = Math.min(...sorted.value.map(point => point.weight))
  let max = Math.max(...sorted.value.map(point => point.weight))
  if (min === max) {
    min -= 1
    max += 1
  }
  const padding = (max - min) * 0.15
  return [min - padding, max + padding]
})

const innerWidth = WIDTH - PAD.left - PAD.right
const innerHeight = HEIGHT - PAD.top - PAD.bottom

function xAt(dateStr) {
  const [start, end] = xDomain.value
  if (start === end) return PAD.left + innerWidth / 2
  const ratio = (parseDate(dateStr).getTime() - start) / (end - start)
  return PAD.left + ratio * innerWidth
}

function yAt(value) {
  const [min, max] = yDomain.value
  if (min === max) return PAD.top + innerHeight / 2
  return PAD.top + ((max - value) / (max - min)) * innerHeight
}

const plotted = computed(() =>
  sorted.value.map(point => ({
    ...point,
    x: xAt(point.date),
    y: yAt(point.weight)
  }))
)

const linePoints = computed(() =>
  plotted.value.map(point => `${point.x.toFixed(2)},${point.y.toFixed(2)}`).join(' ')
)

const areaPath = computed(() => {
  const points = plotted.value
  if (!points.length) return ''
  const bottom = PAD.top + innerHeight
  const first = points[0]
  const last = points[points.length - 1]
  const line = points.map(point => `${point.x.toFixed(2)},${point.y.toFixed(2)}`).join(' L ')
  return `M ${first.x.toFixed(2)},${bottom} L ${line} L ${last.x.toFixed(2)},${bottom} Z`
})

const yTicks = computed(() => {
  if (!sorted.value.length) return []
  const [min, max] = yDomain.value
  const count = 3
  return Array.from({ length: count + 1 }, (_, index) => {
    const value = max - ((max - min) / count) * index
    return { y: yAt(value), label: value.toFixed(1) }
  })
})

const xLabels = computed(() => {
  const points = plotted.value
  if (!points.length) return []
  if (points.length === 1) {
    return [{ x: PAD.left + innerWidth / 2, anchor: 'middle', label: formatShort(points[0].date) }]
  }

  const indexes = new Set([0, points.length - 1])
  if (points.length >= 3) {
    indexes.add(Math.round((points.length - 1) / 2))
  }
  return [...indexes]
    .sort((a, b) => a - b)
    .map(index => ({
      x: points[index].x,
      anchor: index === 0 ? 'start' : index === points.length - 1 ? 'end' : 'middle',
      label: formatShort(points[index].date)
    }))
})

const latestPoint = computed(() => {
  const points = plotted.value
  if (!points.length) return { x: 0, y: 0, valueLabel: '' }
  const last = points[points.length - 1]
  return { x: last.x, y: last.y, valueLabel: last.weight.toFixed(1) }
})

const latestAnchor = computed(() => {
  const x = latestPoint.value.x
  if (x > WIDTH - PAD.right - 30) return 'end'
  if (x < PAD.left + 30) return 'start'
  return 'middle'
})
</script>

<style scoped>
.weight-chart {
  width: 100%;
}

.chart-svg {
  display: block;
  width: 100%;
  height: auto;
  overflow: visible;
}

.grid-line {
  stroke: #f3d9d4;
  stroke-width: 1;
  stroke-dasharray: 3 3;
}

.axis-text {
  font-size: 10px;
  fill: #b07a6a;
}

.weight-line {
  fill: none;
  stroke: #ff9a9e;
  stroke-width: 2.5;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.weight-dot {
  fill: #fff;
  stroke: #ff9a9e;
  stroke-width: 2;
}

.latest-value {
  font-size: 11px;
  font-weight: 700;
  fill: #ff7a81;
}

.chart-empty {
  height: 160px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #b07a6a;
  font-size: 13px;
}

.empty-emoji {
  font-size: 28px;
}
</style>
