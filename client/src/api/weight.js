import request from './request'

export function getWeights() {
  return request.get('/weights')
}

export function addWeight(weight, recordDate) {
  return request.post('/weights', { weight, record_date: recordDate })
}

export function deleteWeight(id) {
  return request.delete(`/weights/${id}`)
}
