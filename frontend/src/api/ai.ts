import request from '@/utils/request'

export const aiApi = {
  getDailyInsight: (date: string) => request.get('/api/ai/daily-insight', { params: { date } }),
  getWeeklyReport: () => request.get('/api/ai/weekly-report'),
  getRealtimeTip: () => request.get('/api/ai/realtime-tip')
}
