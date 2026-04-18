<template>
  <div class="calendar-view">
    <div class="flex items-center justify-between mb-8">
      <div class="flex items-center space-x-3">
        <div class="w-10 h-10 bg-indigo-500 rounded-xl flex items-center justify-center shadow-lg">
          <el-icon color="white" size="24"><Calendar /></el-icon>
        </div>
        <div>
          <h2 class="text-2xl font-bold text-gray-800 dark:text-gray-100">时光日历</h2>
          <p class="text-sm text-gray-500">回顾您的每一天</p>
        </div>
      </div>
      
      <div class="flex items-center space-x-4">
        <el-radio-group v-model="currentView" size="large">
          <el-radio-button label="month">月视图</el-radio-button>
          <el-radio-button label="list" disabled>列表视图</el-radio-button>
        </el-radio-group>
        <el-button type="primary" round icon="Check" @click="goToToday">今天</el-button>
      </div>
    </div>

    <el-card shadow="never" class="!rounded-3xl border-none calendar-card">
      <el-calendar v-model="selectedDate" ref="calendarRef">
        <template #header="{ date }">
          <div class="flex items-center space-x-4">
            <span class="text-xl font-bold text-gray-700 dark:text-gray-200">{{ date }}</span>
            <el-button-group>
              <el-button size="small" icon="ArrowLeft" @click="selectMonth('prev')" />
              <el-button size="small" icon="ArrowRight" @click="selectMonth('next')" />
            </el-button-group>
          </div>
        </template>
        
        <template #date-cell="{ data }">
          <div class="h-full w-full p-2 flex flex-col justify-between group cursor-pointer" @click="handleDateClick(data.day)">
            <div class="flex justify-between items-start">
              <span :class="{ 'font-bold text-indigo-600': data.isSelected }" class="text-sm">
                {{ data.day.split('-').slice(-1)[0] }}
              </span>
              <div v-if="getActivity(data.day) && getActivity(data.day).mood" class="text-lg">
                {{ getMoodEmoji(getActivity(data.day).mood) }}
              </div>
            </div>
            
            <div class="mt-auto">
              <div v-if="getActivity(data.day) && getActivity(data.day).completionRate !== null" class="space-y-1">
                <div class="flex justify-between text-[10px] text-gray-400">
                  <span>{{ getActivity(data.day).totalTasks }} 项</span>
                  <span>{{ getActivity(data.day).completionRate }}%</span>
                </div>
                <el-progress 
                  :percentage="getActivity(data.day).completionRate" 
                  :show-text="false" 
                  :stroke-width="3"
                  :color="getProgressColor(getActivity(data.day).completionRate)"
                  class="!mb-1"
                />
              </div>
              <div v-else class="h-4 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity">
                <el-icon class="text-gray-300"><Plus /></el-icon>
              </div>
            </div>
          </div>
        </template>
      </el-calendar>
    </el-card>

    <!-- 底部状态说明 -->
    <div class="mt-8 grid grid-cols-2 md:grid-cols-4 gap-6">
      <div class="flex items-center space-x-3 bg-white dark:bg-[#1e1e2d] p-4 rounded-2xl">
        <div class="w-3 h-3 rounded-full bg-green-500"></div>
        <span class="text-sm text-gray-600 dark:text-gray-400">执行力优秀 (>=80%)</span>
      </div>
      <div class="flex items-center space-x-3 bg-white dark:bg-[#1e1e2d] p-4 rounded-2xl">
        <div class="w-3 h-3 rounded-full bg-blue-500"></div>
        <span class="text-sm text-gray-600 dark:text-gray-400">执行力良好 (50-79%)</span>
      </div>
      <div class="flex items-center space-x-3 bg-white dark:bg-[#1e1e2d] p-4 rounded-2xl">
        <div class="w-3 h-3 rounded-full bg-orange-400"></div>
        <span class="text-sm text-gray-600 dark:text-gray-400">执行力一般 (<50%)</span>
      </div>
      <div class="flex items-center space-x-3 bg-white dark:bg-[#1e1e2d] p-4 rounded-2xl">
        <div class="w-3 h-3 rounded-full bg-gray-200"></div>
        <span class="text-sm text-gray-600 dark:text-gray-400">暂无计划</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useDateStore } from '@/stores/date'
import { statisticsApi } from '@/api/statistics'
import dayjs from 'dayjs'

const router = useRouter()
const dateStore = useDateStore()
const selectedDate = ref(new Date(dateStore.selectedDate))
const currentView = ref('month')
const activities = ref<any[]>([])
const calendarRef = ref()

const activityMap = computed(() => {
  const map: any = {}
  activities.value.forEach(a => {
    map[a.date] = a
  })
  return map
})

const fetchMonthlyActivity = async () => {
  const month = dayjs(selectedDate.value).format('YYYY-MM')
  try {
    const data = await statisticsApi.getMonthlyActivity(month)
    activities.value = data
  } catch (err) {
    console.error(err)
  }
}

const getActivity = (day: string) => activityMap.value[day]

const getMoodEmoji = (mood: string) => {
  const map: any = {
    '开心': '😊',
    '平静': '😐',
    '疲惫': '😫',
    '沮丧': '😔',
    '焦虑': '😰',
    '充实': '💪'
  }
  return map[mood] || '📝'
}

const getProgressColor = (rate: number) => {
  if (rate >= 80) return '#10b981'
  if (rate >= 50) return '#3b82f6'
  return '#fbbf24'
}

const handleDateClick = (day: string) => {
  dateStore.setDate(day)
  router.push('/plan')
}

const goToToday = () => {
  selectedDate.value = new Date()
  dateStore.setDate(dayjs().format('YYYY-MM-DD'))
}

const selectMonth = (val: string) => {
  if (!calendarRef.value) return
  calendarRef.value.selectDate(val === 'prev' ? 'prev-month' : 'next-month')
}

onMounted(fetchMonthlyActivity)

watch(selectedDate, (newVal) => {
  const newMonth = dayjs(newVal).format('YYYY-MM')
  const oldMonth = dayjs(activities.value[0]?.date).format('YYYY-MM')
  if (newMonth !== oldMonth) {
    fetchMonthlyActivity()
  }
})
</script>

<style scoped>
.calendar-view {
  animation: fadeIn 0.5s ease-out;
}

.calendar-card :deep(.el-calendar-table .el-calendar-day) {
  padding: 0;
  height: 100px;
  transition: all 0.3s;
}

.calendar-card :deep(.el-calendar-table .el-calendar-day:hover) {
  background-color: rgba(99, 102, 241, 0.05);
}

.calendar-card :deep(.el-calendar-table td.is-selected) {
  background-color: rgba(99, 102, 241, 0.1);
}

.calendar-card :deep(.el-calendar__header) {
  display: none; /* 使用自定义 Header */
}

@media (max-width: 768px) {
  .calendar-card :deep(.el-calendar-table .el-calendar-day) {
    height: 80px;
  }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
