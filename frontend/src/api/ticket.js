import request from '../utils/request'

export function getTicketList(params) {
  return request({
    url: '/ticket/list',
    method: 'get',
    params
  })
}

export function getTicket(id) {
  return request({
    url: '/ticket/' + id,
    method: 'get'
  })
}

export function createTicket(data) {
  return request({
    url: '/ticket',
    method: 'post',
    data
  })
}

export function updateTicket(data) {
  return request({
    url: '/ticket',
    method: 'put',
    data
  })
}

export function deleteTicket(id) {
  return request({
    url: '/ticket/' + id,
    method: 'delete'
  })
}

export function takeTicket(id) {
  return request({
    url: '/ticket/take/' + id,
    method: 'post'
  })
}

export function completeTicket(id, handleContent) {
  return request({
    url: '/ticket/complete/' + id,
    method: 'post',
    params: { handleContent }
  })
}

export function closeTicket(id) {
  return request({
    url: '/ticket/close/' + id,
    method: 'post'
  })
}

export function getTicketRecords(id) {
  return request({
    url: '/ticket/' + id + '/records',
    method: 'get'
  })
}

export function getMyTickets(params) {
  return request({
    url: '/ticket/my',
    method: 'get',
    params
  })
}

export function getMyHandleTickets(params) {
  return request({
    url: '/ticket/my-handle',
    method: 'get',
    params
  })
}
