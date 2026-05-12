import request from './request'

export function getDishesByRestaurant(restaurantId) {
  return request.get(`/dishes/${restaurantId}`)
}

export function addDish(restaurantId, name, price) {
  return request.post('/dishes', { restaurant_id: restaurantId, name, price })
}

export function updateDish(id, name, price) {
  return request.put(`/dishes/${id}`, { name, price })
}

export function deleteDish(id) {
  return request.delete(`/dishes/${id}`)
}

export function toggleDish(id, enabled) {
  return request.put(`/dishes/${id}/toggle`, { enabled })
}
