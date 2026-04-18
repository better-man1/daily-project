<template>
  <div class="ai-view">
    <div class="flex items-center space-x-3 mb-8">
      <div class="w-10 h-10 bg-gradient-to-br from-indigo-500 to-purple-600 rounded-xl flex items-center justify-center shadow-lg">
        <el-icon color="white" size="24"><Cpu /></el-icon>
      </div>
      <div>
        <h2 class="text-2xl font-bold text-gray-800 dark:text-gray-100">AI 智能助手</h2>
        <p class="text-sm text-gray-500">基于您的日常数据进行深度分析与建议</p>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
      <!-- 左侧：每日洞察卡片 -->
      <div class="lg:col-span-2 space-y-6">
        <el-card shadow="never" class="!rounded-3xl border-none relative overflow-hidden group">
          <div class="absolute top-0 right-0 p-8 opacity-10 group-hover:scale-110 transition-transform">
            <el-icon size="120"><MagicStick /></el-icon>
          </div>
          
          <div class="relative z-10">
            <div class="flex items-center justify-between mb-6">
              <span class="text-lg font-bold text-gray-700 dark:text-gray-200">今日执行力报告</span>
              <el-tag :type="getScoreType(dailyInsight?.score)" effect="dark" round>
                得分: {{ dailyInsight?.score || 0 }}
              </el-tag>
            </div>

            <div v-if="loading" class="py-12 flex justify-center">
              <el-skeleton :rows="3" animated />
            </div>
            
            <div v-else class="space-y-4">
              <div v-for="(insight, index) in dailyInsight?.insights" :key="index" class="flex items-start space-x-3">
                <el-icon class="mt-1 text-indigo-500"><CircleCheckFilled /></el-icon>
                <p class="text-gray-600 dark:text-gray-400 leading-relaxed">{{ insight }}</p>
              </div>
              
              <div class="mt-8 p-4 bg-indigo-50 dark:bg-indigo-900/20 rounded-2xl border border-indigo-100 dark:border-indigo-800">
                <div class="flex items-center space-x-2 text-indigo-600 dark:text-indigo-400 mb-2">
                  <el-icon><InfoFilled /></el-icon>
                  <span class="font-bold">AI 建议</span>
                </div>
                <p class="text-gray-700 dark:text-gray-300">{{ dailyInsight?.suggestion }}</p>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 周报概要 -->
        <el-card shadow="never" class="!rounded-3xl border-none">
          <template #header>
            <div class="flex items-center justify-between">
              <span class="font-bold">本周回顾</span>
              <el-button link type="primary" @click="fetchWeeklyReport">重新生成</el-button>
            </div>
          </template>
          
          <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
            <div class="p-4 bg-gray-50 dark:bg-gray-800/50 rounded-2xl text-center">
              <div class="text-sm text-gray-500 mb-1">平均完成率</div>
              <div class="text-2xl font-bold text-blue-500">{{ weeklyReport?.completionRate }}%</div>
            </div>
            <div class="p-4 bg-gray-50 dark:bg-gray-800/50 rounded-2xl text-center">
              <div class="text-sm text-gray-500 mb-1">主要支出</div>
              <div class="text-xl font-bold text-orange-500">{{ weeklyReport?.topExpenseCategory }}</div>
            </div>
            <div class="p-4 bg-gray-50 dark:bg-gray-800/50 rounded-2xl text-center">
              <div class="text-sm text-gray-500 mb-1">本周状态</div>
              <div class="text-lg font-bold text-green-500">稳步提升</div>
            </div>
          </div>
          
          <div class="mt-6 text-gray-600 dark:text-gray-400 italic text-sm">
            "{{ weeklyReport?.summary }} {{ weeklyReport?.advice }}"
          </div>
        </el-card>
      </div>

      <!-- 右侧：AI 助手引导 -->
      <div class="space-y-6">
        <el-card shadow="never" class="!rounded-3xl border-none bg-gradient-to-br from-indigo-600 to-purple-700 text-white">
          <h3 class="text-xl font-bold mb-4">智能助手能为你做些什么？</h3>
          <ul class="space-y-4 opacity-90 text-sm">
            <li class="flex items-center space-x-2">
              <el-icon><Check /></el-icon>
              <span>自动分析每日计划执行情况</span>
            </li>
            <li class="flex items-center space-x-2">
              <el-icon><Check /></el-icon>
              <span>监控异常开支并给予理财建议</span>
            </li>
            <li class="flex items-center space-x-2">
              <el-icon><Check /></el-icon>
              <span>根据心情波动提供关怀提示</span>
            </li>
            <li class="flex items-center space-x-2">
              <el-icon><Check /></el-icon>
              <span>生成可视化的周报与月报</span>
            </li>
          </ul>
        </el-card>

        <el-card shadow="never" class="!rounded-3xl border-none text-center py-8">
          <el-empty :image-size="80" description="更多高级 AI 功能研发中...">
            <template #image>
              <el-icon size="60" color="#409eff"><Rocket /></el-icon>
            </template>
            <el-button type="primary" plain round>订阅更新</el-button>
          </el-empty>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { aiApi } from '@/api/ai'
import { useDateStore } from '@/stores/date'

const dateStore = useDateStore()
const loading = ref(false)
const dailyInsight = ref<any>(null)
const weeklyReport = ref<any>(null)

const fetchData = async () => {
  loading.value = true
  try {
    dailyInsight.value = await aiApi.getDailyInsight(dateStore.selectedDate)
    if (!weeklyReport.value) {
      fetchWeeklyReport()
    }
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}

const fetchWeeklyReport = async () => {
  try {
    weeklyReport.value = await aiApi.getWeeklyReport()
  } catch (err) {
    console.error(err)
  }
}

const getScoreType = (score: number) => {
  if (score >= 90) return 'success'
  if (score >= 60) return 'warning'
  return 'danger'
}

onMounted(fetchData)
watch(() => dateStore.selectedDate, fetchData)
</script>

<style scoped>
.ai-view {
  animation: fadeIn 0.5s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
