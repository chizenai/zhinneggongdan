import request from '../utils/request'

export function getAllTicketTypes() {
  return request({
    url: '/ticket-type/all',
    method: 'get'
  })
}

export function getTicketTypeList(params) {
  return request({
    url: '/ticket-type/list',
    method: 'get',
    params
  })
}

export function getTicketType(id) {
  return request({
    url: '/ticket-type/' + id,
    method: 'get'
  })
}

export function createTicketType(data) {
  return request({
    url: '/ticket-type',
    method: 'post',
    data
  })
}

export function updateTicketType(data) {
  return request({
    url: '/ticket-type',
    method: 'put',
    data
  })
}

export function deleteTicketType(id) {
  return request({
    url: '/ticket-type/' + id,
    method: 'delete'
  })
}
