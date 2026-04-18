import request from '@/utils/request'

const BASE_URL = 'http://localhost:8090'

export const exportApi = {
  exportPlans: (startDate: string, endDate: string) => {
    window.open(`${BASE_URL}/api/export/plans?startDate=${startDate}&endDate=${endDate}`)
  },
  exportAccounting: (startDate: string, endDate: string) => {
    window.open(`${BASE_URL}/api/export/accounting?startDate=${startDate}&endDate=${endDate}`)
  },
}
