import request from './request'

export function getDishesByRestaurant(restaurantId) {
  return request.get(`/dishes/${restaurantId}`)
}

export function addDish(restaurantId, name, price) {
  return request.post('/dishes', { restaurant_id: restaurantId, name, price })
}

export function deleteDish(id) {
  return request.delete(`/dishes/${id}`)
}

export function toggleDish(id, enabled) {
  return request.put(`/dishes/${id}/toggle`, { enabled })
}

export function getEnabledDishes(restaurantId) {
  const params = restaurantId ? { restaurantId } : {}
  return request.get('/dishes/enabled', { params })
}
