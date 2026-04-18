import request from '@/utils/request'
import type { DailyPlan } from '@/types'

const BASE = '/api/plans'

export const planApi = {
  list: (date: string) => request.get<any, DailyPlan[]>(BASE, { params: { date } }),
  create: (data: Partial<DailyPlan>) => request.post<any, DailyPlan>(BASE, data),
  update: (id: number, data: Partial<DailyPlan>) => request.put<any, DailyPlan>(`${BASE}/${id}`, data),
  toggle: (id: number) => request.put<any, void>(`${BASE}/${id}/toggle`),
  remove: (id: number) => request.delete<any, void>(`${BASE}/${id}`),
  reorder: (items: { id: number; sortOrder: number }[]) => request.put<any, void>(`${BASE}/reorder`, items),
  search: (keyword: string) => request.get<any, DailyPlan[]>(`${BASE}/search`, { params: { keyword } }),
}
