import request from '../utils/request'

export function analyzeText(text, ticketTypeId) {
  return request({
    url: '/ai/analyze-text',
    method: 'post',
    params: { text, ticketTypeId }
  })
}

export function analyzeImage(formData) {
  return request({
    url: '/ai/analyze-image',
    method: 'post',
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    data: formData
  })
}

export function analyzeImageWithText(formData) {
  return request({
    url: '/ai/analyze-image-with-text',
    method: 'post',
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    data: formData
  })
}
