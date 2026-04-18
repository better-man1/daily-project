import request from '@/utils/request'

export function getUserList() {
  return request({
    url: '/api/users/list',
    method: 'get'
  })
}

export function deleteUser(id: number) {
  return request({
    url: `/api/users/${id}`,
    method: 'delete'
  })
}

export function updateUserRole(data: any) {
  return request({
    url: '/api/users/role',
    method: 'put',
    data
  })
}

export function getSystemConfigs() {
  return request({
    url: '/api/users/configs',
    method: 'get'
  })
}

export function updateSystemConfig(data: any) {
  return request({
    url: '/api/users/configs',
    method: 'put',
    data
  })
}
