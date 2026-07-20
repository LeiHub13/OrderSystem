import request from './request'

export function getMenu() {
  return request('/api/menu')
}
