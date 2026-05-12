import request from './request'

export function getRestaurants() {
  return request.get('/restaurants')
}

export function addRestaurant(name) {
  return request.post('/restaurants', { name })
}

export function updateRestaurant(id, name) {
  return request.put(`/restaurants/${id}`, { name })
}

export function deleteRestaurant(id) {
  return request.delete(`/restaurants/${id}`)
}

export function toggleRestaurant(id, enabled) {
  return request.put(`/restaurants/${id}/toggle`, { enabled })
}
