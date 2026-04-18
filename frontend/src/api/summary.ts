import request from '@/utils/request'
import type { DailySummary } from '@/types'

const BASE = '/api/summary'

export const summaryApi = {
  get: (date: string) => request.get<any, DailySummary | null>(BASE, { params: { date } }),
  saveOrUpdate: (data: Partial<DailySummary>) => request.post<any, DailySummary>(BASE, data),
  remove: (id: number) => request.delete<any, void>(`${BASE}/${id}`),
  generateDraft: (date: string) => request.get<any, string>(`${BASE}/generate`, { params: { date } }),
}
