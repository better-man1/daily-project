import request from '@/utils/request'
import type { DailyExcerpt } from '@/types'

const BASE = '/api/excerpts'

export const excerptApi = {
  list: (date: string) => request.get<any, DailyExcerpt[]>(BASE, { params: { date } }),
  create: (data: Partial<DailyExcerpt>) => request.post<any, DailyExcerpt>(BASE, data),
  update: (id: number, data: Partial<DailyExcerpt>) => request.put<any, DailyExcerpt>(`${BASE}/${id}`, data),
  remove: (id: number) => request.delete<any, void>(`${BASE}/${id}`),
}
