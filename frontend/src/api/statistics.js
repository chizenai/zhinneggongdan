import request from '../utils/request'

export function getDashboardData() {
  return request({
    url: '/statistics/dashboard',
    method: 'get'
  })
}

export function getScreenData() {
  return request({
    url: '/statistics/screen',
    method: 'get'
  })
}
