import { ref, computed } from 'vue'
import { showToast, showConfirmDialog } from 'vant'
import { getWeights, addWeight, deleteWeight } from '../api/weight'

const pad2 = (n) => String(n).padStart(2, '0')

function toDateString(date) {
  return `${date.getFullYear()}-${pad2(date.getMonth() + 1)}-${pad2(date.getDate())}`
}

/**
 * 体重页面的状态与操作：
 * - records 由后端按日期升序返回，图表直接使用，历史列表倒序展示
 * - 同一天重复提交时后端会覆盖原有体重
 */
export function useWeight() {
  const records = ref([])
  const submitting = ref(false)
  const weightInput = ref('')
  const recordDate = ref(toDateString(new Date()))
  const showDatePicker = ref(false)
  const pickerDate = ref(recordDate.value.split('-'))

  const minDate = new Date(2015, 0, 1)
  const maxDate = new Date()

  const chartPoints = computed(() =>
    records.value.map(item => ({ date: item.record_date, weight: Number(item.weight) }))
  )

  const historyRecords = computed(() => [...records.value].reverse())

  const latest = computed(() => records.value[records.value.length - 1] || null)
  const previous = computed(() =>
    records.value.length > 1 ? records.value[records.value.length - 2] : null
  )

  const latestWeight = computed(() =>
    latest.value ? Number(latest.value.weight).toFixed(1) : '--'
  )

  const diff = computed(() => {
    if (!latest.value || !previous.value) return null
    return Number(latest.value.weight) - Number(previous.value.weight)
  })

  const diffText = computed(() => {
    if (diff.value === null) return '--'
    const sign = diff.value > 0 ? '+' : ''
    return `${sign}${diff.value.toFixed(1)} kg`
  })

  const diffClass = computed(() => {
    if (diff.value === null || diff.value === 0) return 'diff-flat'
    return diff.value > 0 ? 'diff-up' : 'diff-down'
  })

  function formatDate(dateStr) {
    if (!dateStr) return ''
    const [year, month, day] = dateStr.split('-')
    const isThisYear = Number(year) === new Date().getFullYear()
    return isThisYear
      ? `${Number(month)}月${Number(day)}日`
      : `${year}年${Number(month)}月${Number(day)}日`
  }

  function openDatePicker() {
    pickerDate.value = recordDate.value.split('-')
    showDatePicker.value = true
  }

  function confirmDate({ selectedValues }) {
    recordDate.value = selectedValues.join('-')
    showDatePicker.value = false
  }

  async function fetchRecords() {
    try {
      const { data } = await getWeights()
      records.value = Array.isArray(data) ? data : []
    } catch (error) {
      showToast(error.response?.data?.error || '加载体重记录失败')
    }
  }

  async function submitWeight() {
    const value = Number(weightInput.value)
    if (weightInput.value === '' || Number.isNaN(value)) {
      showToast('请输入体重')
      return
    }
    if (value < 1 || value > 500) {
      showToast('体重需在 1-500 kg 之间')
      return
    }

    submitting.value = true
    try {
      await addWeight(value, recordDate.value)
      weightInput.value = ''
      await fetchRecords()
      showToast('记录成功')
    } catch (error) {
      showToast(error.response?.data?.error || '保存失败')
    } finally {
      submitting.value = false
    }
  }

  async function removeRecord(id) {
    try {
      await showConfirmDialog({
        title: '删除记录',
        message: '确定要删除这条体重记录吗？',
        confirmButtonColor: '#ff9a9e'
      })
    } catch {
      return
    }

    try {
      await deleteWeight(id)
      await fetchRecords()
      showToast('已删除')
    } catch (error) {
      showToast(error.response?.data?.error || '删除失败')
    }
  }

  return {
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
    diff,
    diffText,
    diffClass,
    formatDate,
    openDatePicker,
    confirmDate,
    fetchRecords,
    submitWeight,
    removeRecord
  }
}
