<template>
  <div class="analytics-view">
    <div class="flex items-center justify-between mb-8 flex-wrap gap-4">
      <h2 class="text-2xl font-bold text-gray-800">数据统计与复盘</h2>
      <div class="flex items-center space-x-4">
        <el-radio-group v-model="days" @change="fetchData">
          <el-radio-button :value="7">近7天</el-radio-button>
          <el-radio-button :value="30">近30天</el-radio-button>
        </el-radio-group>
        <el-dropdown @command="handleExport">
          <el-button icon="Download">导出数据</el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="plans">导出计划 (CSV)</el-dropdown-item>
              <el-dropdown-item command="accounting">导出账单 (CSV)</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>


    <div v-if="loading" class="flex justify-center py-20">
      <el-loading />
    </div>

    <div v-else class="grid grid-cols-1 md:grid-cols-2 gap-8">
      <!-- 计划完成率趋势 -->
      <el-card shadow="never" class="!rounded-2xl border-none">
        <template #header><span class="font-bold">计划完成率趋势 (%)</span></template>
        <v-chart class="h-[300px]" :option="planOption" autoresize />
      </el-card>

      <!-- 分类分布 -->
      <el-card shadow="never" class="!rounded-2xl border-none">
        <template #header><span class="font-bold">任务分类分布</span></template>
        <v-chart class="h-[300px]" :option="categoryOption" autoresize />
      </el-card>

      <!-- 收支趋势 -->
      <el-card shadow="never" class="!rounded-2xl border-none md:col-span-2">
        <template #header><span class="font-bold">收支趋势统计 (¥)</span></template>
        <v-chart class="h-[400px]" :option="financeOption" autoresize />
      </el-card>

      <!-- 心情分布 -->
      <el-card shadow="never" class="!rounded-2xl border-none">
        <template #header><span class="font-bold">心情记录分布</span></template>
        <v-chart class="h-[300px]" :option="moodOption" autoresize />
      </el-card>

      <!-- 打卡热力图 -->
      <el-card shadow="never" class="!rounded-2xl border-none md:col-span-2">
        <template #header><span class="font-bold">计划打卡热力图 (过去一年)</span></template>
        <v-chart class="h-[250px]" :option="heatmapOption" autoresize />
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, PieChart, BarChart, HeatmapChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  VisualMapComponent,
  CalendarComponent
} from 'echarts/components'
import VChart from 'vue-echarts'
import { statisticsApi } from '@/api/statistics'
import { exportApi } from '@/api/export'
import dayjs from 'dayjs'

// 注册 ECharts 组件
use([
  CanvasRenderer,
  LineChart,
  PieChart,
  BarChart,
  HeatmapChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  VisualMapComponent,
  CalendarComponent
])

const days = ref(7)
const loading = ref(false)
const statsData = ref<any>(null)

const planOption = ref({})
const categoryOption = ref({})
const financeOption = ref({})
const moodOption = ref({})
const heatmapOption = ref({})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await statisticsApi.getSummary(days.value)
    statsData.value = res
    updateCharts()
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}

const updateCharts = () => {
  const data = statsData.value
  if (!data) return

  // 1. 计划趋势
  planOption.value = {
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: data.planTrends.map((d: any) => d.date.substring(5)) },
    yAxis: { type: 'value', max: 100 },
    series: [{
      data: data.planTrends.map((d: any) => d.rate),
      type: 'line',
      smooth: true,
      color: '#409eff',
      areaStyle: { opacity: 0.1 }
    }]
  }

  // 2. 分类分布
  const categories = Object.keys(data.categoryDistribution).map(key => ({
    name: key,
    value: data.categoryDistribution[key]
  }))
  categoryOption.value = {
    tooltip: { trigger: 'item' },
    legend: { bottom: '0' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      data: categories
    }]
  }

  // 3. 财务趋势
  financeOption.value = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['收入', '支出'] },
    xAxis: { type: 'category', data: data.financeTrends.map((d: any) => d.date.substring(5)) },
    yAxis: { type: 'value' },
    series: [
      {
        name: '收入',
        type: 'bar',
        data: data.financeTrends.map((d: any) => d.income),
        color: '#67c23a'
      },
      {
        name: '支出',
        type: 'bar',
        data: data.financeTrends.map((d: any) => d.expense),
        color: '#f56c6c'
      }
    ]
  }

  // 4. 心情分布
  const moods = Object.keys(data.moodDistribution).map(key => ({
    name: key,
    value: data.moodDistribution[key]
  }))
  moodOption.value = {
    tooltip: { trigger: 'item' },
    legend: { bottom: '0' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      data: moods
    }]
  }

  // 5. 热力图
  heatmapOption.value = {
    tooltip: { position: 'top' },
    visualMap: {
      min: 0,
      max: 10,
      type: 'piecewise',
      orient: 'horizontal',
      left: 'center',
      top: 0,
      show: false,
      inRange: { color: ['#ebedf0', '#c6e48b', '#7bc96f', '#239a3b', '#196127'] }
    },
    calendar: {
      top: 30,
      left: 30,
      right: 30,
      cellSize: ['auto', 13],
      range: [dayjs().subtract(1, 'year').format('YYYY-MM-DD'), dayjs().format('YYYY-MM-DD')],
      itemStyle: { borderWidth: 0.5 },
      yearLabel: { show: false },
      dayLabel: { firstDay: 1, nameMap: 'cn' },
      monthLabel: { nameMap: 'cn' }
    },
    series: {
      type: 'heatmap',
      coordinateSystem: 'calendar',
      data: data.heatmapData
    }
  }
}

const handleExport = (type: string) => {
  const endDate = dayjs().format('YYYY-MM-DD')
  const startDate = dayjs().subtract(days.value - 1, 'day').format('YYYY-MM-DD')
  if (type === 'plans') {
    exportApi.exportPlans(startDate, endDate)
  } else if (type === 'accounting') {
    exportApi.exportAccounting(startDate, endDate)
  }
}

onMounted(fetchData)
</script>

<style scoped>
.analytics-view {
  padding-bottom: 40px;
}
</style>
