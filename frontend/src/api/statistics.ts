import request from '@/utils/request'

export const statisticsApi = {
  getSummary: (days: number = 7) => request.get<any, any>('/api/statistics/summary', { params: { days } }),
  getMonthlyActivity: (month: string) => request.get<any, any>('/api/statistics/monthly-activity', { params: { month } })
}
