import request from '@/utils/request'

export const goalApi = {
  list: () => request.get('/api/goals'),
  create: (data: any) => request.post('/api/goals', data),
  update: (id: number, data: any) => request.put(`/api/goals/${id}`, data),
  remove: (id: number) => request.delete(`/api/goals/${id}`)
}
