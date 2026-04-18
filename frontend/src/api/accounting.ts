import request from '@/utils/request'
import type { DailyAccounting, AccountingListVO } from '@/types'

const BASE = '/api/accounting'

export const accountingApi = {
  list: (date: string) => request.get<any, AccountingListVO>(BASE, { params: { date } }),
  create: (data: Partial<DailyAccounting>) => request.post<any, DailyAccounting>(BASE, data),
  update: (id: number, data: Partial<DailyAccounting>) => request.put<any, DailyAccounting>(`${BASE}/${id}`, data),
  remove: (id: number) => request.delete<any, void>(`${BASE}/${id}`),
}
