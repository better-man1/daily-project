// ===== 每日计划 =====
export interface DailyPlan {
  id: number
  title: string
  content?: string
  priority: 1 | 2 | 3 // 1-低, 2-中, 3-高
  category: string
  startTime?: string
  endTime?: string
  subTasks?: string // JSON string of SubTask[]
  isRecurring: number // 0 or 1
  frequency?: string // daily, weekly, monthly
  status: 0 | 1 // 0-未完成, 1-已完成
  planDate: string
  createTime: string
  updateTime: string
}

export interface SubTask {
  id: string
  title: string
  completed: boolean
}

// ===== 每日摘录 =====
export interface DailyExcerpt {
  id: number
  content: string
  source?: string
  author?: string
  excerptDate: string
  createTime: string
  updateTime: string
}

// ===== 每日记账 =====
export interface DailyAccounting {
  id: number
  type: 1 | 2 // 1-收入, 2-支出
  category: string
  amount: number
  remark?: string
  recordDate: string
  createTime: string
  updateTime: string
}

export interface AccountingListVO {
  list: DailyAccounting[]
  totalIncome: number
  totalExpense: number
  balance: number
}

// ===== 每日总结 =====
export interface DailySummary {
  id: number
  content: string
  mood: string
  summaryDate: string
  createTime: string
  updateTime: string
}
