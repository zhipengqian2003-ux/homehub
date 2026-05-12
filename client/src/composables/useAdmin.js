import { ref } from 'vue'
import { showToast } from 'vant'
import { getRestaurants, addRestaurant, deleteRestaurant, toggleRestaurant } from '../api/restaurant'
import { getDishesByRestaurant, addDish, deleteDish, toggleDish } from '../api/dish'

export function useAdmin() {
  const restaurants = ref([])
  const dishes = ref([])
  const currentRestaurant = ref(null)

  const showAddRestaurant = ref(false)
  const showAddDish = ref(false)
  const newRestaurantName = ref('')
  const newDish = ref({ name: '', price: 0 })

  async function fetchRestaurants() {
    const { data } = await getRestaurants()
    restaurants.value = data
  }

  function getDishCount(restaurantId) {
    const r = restaurants.value.find(item => item.id === restaurantId)
    return r?.dish_count || 0
  }

  async function fetchDishes(restaurantId) {
    const { data } = await getDishesByRestaurant(restaurantId)
    dishes.value = data
  }

  function selectRestaurant(restaurant) {
    if (currentRestaurant.value?.id === restaurant.id) {
      currentRestaurant.value = null
      dishes.value = []
    } else {
      currentRestaurant.value = restaurant
      fetchDishes(restaurant.id)
    }
  }

  async function handleAddRestaurant() {
    if (!newRestaurantName.value.trim()) {
      showToast('请输入饭店名称')
      return
    }
    await addRestaurant(newRestaurantName.value)
    newRestaurantName.value = ''
    showAddRestaurant.value = false
    fetchRestaurants()
    showToast('添加成功')
  }

  async function handleDeleteRestaurant(id) {
    await deleteRestaurant(id)
    if (currentRestaurant.value?.id === id) {
      currentRestaurant.value = null
      dishes.value = []
    }
    fetchRestaurants()
    showToast('删除成功')
  }

  async function handleToggleRestaurant(id, enabled) {
    await toggleRestaurant(id, enabled)
    fetchRestaurants()
  }

  async function handleAddDish() {
    if (!newDish.value.name.trim()) {
      showToast('请输入菜名')
      return
    }
    await addDish(currentRestaurant.value.id, newDish.value.name, newDish.value.price)
    newDish.value = { name: '', price: 0 }
    showAddDish.value = false
    fetchDishes(currentRestaurant.value.id)
    fetchRestaurants()
    showToast('添加成功')
  }

  async function handleDeleteDish(id) {
    await deleteDish(id)
    fetchDishes(currentRestaurant.value.id)
    fetchRestaurants()
    showToast('删除成功')
  }

  async function handleToggleDish(id, enabled) {
    await toggleDish(id, enabled)
    fetchDishes(currentRestaurant.value.id)
  }

  return {
    restaurants,
    dishes,
    currentRestaurant,
    showAddRestaurant,
    showAddDish,
    newRestaurantName,
    newDish,
    fetchRestaurants,
    getDishCount,
    selectRestaurant,
    handleAddRestaurant,
    handleDeleteRestaurant,
    handleToggleRestaurant,
    handleAddDish,
    handleDeleteDish,
    handleToggleDish
  }
}
