import { ref, computed, onMounted, watch } from 'vue'
import { showToast } from 'vant'
import { getRestaurants } from '../api/restaurant'
import { getEnabledDishes } from '../api/dish'
import { lotteryRestaurant, lotteryDish } from '../api/lottery'

export function useLottery() {
  const mode = ref('restaurant')
  const restaurants = ref([])
  const dishes = ref([])
  const selectedRestaurantId = ref(null)
  const pickedResult = ref(null)
  const pendingResult = ref(null)
  const wheelRef = ref(null)
  const isSpinning = ref(false)
  const showResult = ref(false)
  const shouldStop = ref(false)

  const colors = ['#FFB3BA', '#FFDFBA', '#FFFFBA', '#BAFFC9', '#BAE1FF', '#E8BAFF', '#FFB3E6', '#B3FFE0']

  const prizes = computed(() => {
    const list = mode.value === 'restaurant'
      ? restaurants.value.filter(r => r.enabled)
      : dishes.value
    if (list.length === 0) {
      return [
        { fonts: [{ text: '暂无数据', top: '38%', fontSize: '14px', fontColor: '#999' }], background: '#f5f5f5' },
        { fonts: [], background: '#f5f5f5' }
      ]
    }
    if (list.length === 1) {
      return [
        { fonts: [{ text: list[0].name, top: '38%', fontSize: '15px', fontColor: '#fff' }], background: colors[0] },
        { fonts: [], background: colors[0] }
      ]
    }
    return list.map((item, i) => ({
      fonts: [{ text: item.name, top: '20%', fontSize: '13px' }],
      background: colors[i % colors.length]
    }))
  })

  const restaurantOptions = computed(() => {
    return [
      { text: '全部饭店', value: null },
      ...restaurants.value.map(r => ({ text: r.name, value: r.id }))
    ]
  })

  async function fetchRestaurants() {
    try {
      const { data } = await getRestaurants()
      restaurants.value = data
    } catch (e) {
      // ignore
    }
  }

  async function fetchDishes() {
    try {
      const { data } = await getEnabledDishes(selectedRestaurantId.value)
      dishes.value = data
    } catch (e) {
      // ignore
    }
  }

  function onWheelStart() {
    if (isSpinning.value) return

    // 开始
    const enabledList = mode.value === 'restaurant'
      ? restaurants.value.filter(r => r.enabled)
      : dishes.value

    if (enabledList.length === 0) {
      showToast(mode.value === 'restaurant' ? '请先添加并启用饭店' : '请先添加并启用菜品')
      return
    }

    pickedResult.value = null
    isSpinning.value = true
    shouldStop.value = false
    wheelRef.value?.play()

    const api = mode.value === 'restaurant'
      ? lotteryRestaurant()
      : lotteryDish(selectedRestaurantId.value)

    api.then(({ data }) => {
      pendingResult.value = data
      // 如果用户已经点了停止，立刻停
      if (shouldStop.value) {
        doStop()
      }
    }).catch(e => {
      wheelRef.value?.stop(0)
      showToast(e.response?.data?.error || '抽奖失败')
    })
  }

  function stopWheel() {
    if (!isSpinning.value) return
    shouldStop.value = true
    if (pendingResult.value) {
      doStop()
    }
    // 如果结果还没回来，等 api.then 里会自动停
  }

  function doStop() {
    const enabledList = mode.value === 'restaurant'
      ? restaurants.value.filter(r => r.enabled)
      : dishes.value
    const index = enabledList.findIndex(item => item.id === pendingResult.value.id)
    wheelRef.value?.stop(index >= 0 ? index : 0)
  }

  function onWheelEnd() {
    isSpinning.value = false
    if (!pendingResult.value) return
    pickedResult.value = pendingResult.value
    pendingResult.value = null
    showResult.value = true

    if (mode.value === 'restaurant') {
      selectedRestaurantId.value = pickedResult.value.id
    }
  }

  function switchMode(newMode) {
    mode.value = newMode
    pickedResult.value = null
    pendingResult.value = null
    isSpinning.value = false
    if (newMode === 'dish') {
      fetchDishes()
    }
  }

  function onRestaurantFilterChange(id) {
    selectedRestaurantId.value = id
    pickedResult.value = null
    fetchDishes()
  }

  watch(selectedRestaurantId, () => {
    if (mode.value === 'dish') {
      fetchDishes()
    }
  })

  onMounted(() => {
    fetchRestaurants()
  })

  return {
    mode,
    prizes,
    pickedResult,
    wheelRef,
    isSpinning,
    showResult,
    restaurants,
    selectedRestaurantId,
    restaurantOptions,
    switchMode,
    onWheelStart,
    onWheelEnd,
    stopWheel,
    onRestaurantFilterChange
  }
}
