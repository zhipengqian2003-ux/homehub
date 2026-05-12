import request from './request'

export function lotteryRestaurant() {
  return request.get('/lottery/restaurant')
}

export function lotteryDish(restaurantId) {
  const params = restaurantId ? { restaurantId } : {}
  return request.get('/lottery/dish', { params })
}
