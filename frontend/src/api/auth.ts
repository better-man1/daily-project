import request from '@/utils/request'

export const authApi = {
  login: (data: any) => request.post('/api/auth/login', data),
  register: (data: any) => request.post('/api/auth/register', data)
}
