<template>
  <div class="plan-view">
    <!-- 顶部状态概览 -->
    <div class="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6">
      <el-card shadow="never" class="!rounded-2xl border-none dark:bg-[#1e1e2d]">
        <div class="text-sm text-gray-500 mb-1">今日任务</div>
        <div class="text-2xl font-bold text-gray-800 dark:text-gray-100">{{ plans.length }}</div>
      </el-card>
      <el-card shadow="never" class="!rounded-2xl border-none dark:bg-[#1e1e2d]">
        <div class="text-sm text-gray-500 mb-1">已完成</div>
        <div class="text-2xl font-bold text-green-500">{{ completedCount }}</div>
      </el-card>
      <el-card shadow="never" class="!rounded-2xl border-none dark:bg-[#1e1e2d]">
        <div class="text-sm text-gray-500 mb-1">完成率</div>
        <div class="text-2xl font-bold text-blue-500">{{ completionRate }}%</div>
      </el-card>
      <el-card shadow="never" class="!rounded-2xl border-none flex items-center justify-between dark:bg-[#1e1e2d]">
        <div>
          <div class="text-sm text-gray-500 mb-1">番茄专注</div>
          <div class="text-2xl font-bold text-orange-500">{{ formatTimer(totalFocusSeconds) }}</div>
        </div>
        <el-button circle icon="Timer" type="warning" @click="showPomodoro = true" />
      </el-card>
    </div>

    <!-- AI 实时建议 -->
    <div v-if="aiTip" class="mb-6 p-4 bg-gradient-to-r from-indigo-50 to-purple-50 dark:from-indigo-900/20 dark:to-purple-900/20 rounded-2xl border border-indigo-100 dark:border-indigo-800 flex items-center space-x-3 shadow-sm">
      <div class="w-8 h-8 bg-indigo-500 rounded-lg flex items-center justify-center shadow-md">
        <el-icon color="white" size="18"><MagicStick /></el-icon>
      </div>
      <p class="text-sm md:text-base text-indigo-700 dark:text-indigo-300 font-medium">
        AI 助手：{{ aiTip }}
      </p>
    </div>

    <el-card shadow="never" class="!border-none !bg-transparent">
      <template #header>
        <div class="flex items-center justify-between flex-wrap gap-4">
          <div class="flex items-center space-x-4">
            <span class="text-xl font-bold">每日清单</span>
            <el-input
              v-model="searchKeyword"
              placeholder="搜索计划..."
              prefix-icon="Search"
              clearable
              class="!w-64"
              @input="handleSearch"
            />
            <el-tooltip content="同步重复任务">
              <el-button circle icon="Refresh" size="small" @click="fetchPlans" />
            </el-tooltip>
          </div>
          <el-button type="primary" size="large" icon="Plus" @click="handleAdd">添加计划</el-button>
        </div>
      </template>
      
      <div class="space-y-4 mt-4">
        <div v-if="loading" class="flex justify-center py-12">
          <el-skeleton :rows="5" animated />
        </div>
        
        <el-empty v-else-if="plans.length === 0" description="今天还没有计划呢，快去添加一个吧！" />
        
        <draggable 
          v-else 
          v-model="displayPlans" 
          item-key="id" 
          handle=".drag-handle"
          @end="handleDragEnd"
          class="space-y-4"
        >
          <template #item="{ element: item }">
            <div 
              class="bg-white dark:bg-[#1e1e2d] rounded-2xl shadow-sm border-l-4 hover:shadow-md transition-all group overflow-hidden"
              :class="[getPriorityClass(item.priority), { 'opacity-75': item.status === 1 }]"
            >
              <div class="p-4 flex items-center">
                <el-icon class="drag-handle cursor-move text-gray-300 mr-2 opacity-0 group-hover:opacity-100 transition-opacity">
                  <Operation />
                </el-icon>
                <el-checkbox 
                  v-model="item.status" 
                  :true-label="1" 
                  :false-label="0"
                  size="large"
                  @change="handleToggle(item)"
                />
                
                <div class="ml-4 flex-grow min-w-0">
                  <div class="flex items-center space-x-2 flex-wrap">
                    <h3 class="font-semibold text-gray-800 dark:text-gray-200 truncate max-w-[250px]" :class="{ 'line-through text-gray-400': item.status === 1 }">
                      {{ item.title }}
                    </h3>
                    
                    <el-tooltip v-if="item.isRecurring" content="重复任务">
                      <el-icon class="text-orange-400"><RefreshRight /></el-icon>
                    </el-tooltip>

                    <div v-if="item.startTime" class="flex items-center text-xs text-blue-600 bg-blue-50 px-2 py-0.5 rounded">
                      <el-icon class="mr-1"><Clock /></el-icon>
                      {{ formatTime(item.startTime) }}{{ item.endTime ? ' - ' + formatTime(item.endTime) : '' }}
                    </div>

                    <el-tag v-if="item.category" size="small" effect="plain" round class="!bg-gray-50 !border-gray-200 !text-gray-500">
                      {{ item.category }}
                    </el-tag>
                    
                    <el-tag :type="getPriorityTagType(item.priority)" size="small" round>
                      {{ getPriorityText(item.priority) }}
                    </el-tag>
                  </div>
                  <p v-if="item.content" class="text-sm text-gray-500 mt-1 truncate">{{ item.content }}</p>
                </div>
                
                <div class="flex items-center space-x-2 opacity-0 group-hover:opacity-100 transition-opacity">
                  <el-tooltip content="番茄钟">
                    <el-button link type="warning" icon="Timer" @click="startFocus(item)" />
                  </el-tooltip>
                  <el-button link type="primary" icon="Edit" @click="handleEdit(item)">编辑</el-button>
                  <el-popconfirm title="确定删除这个计划吗？" @confirm="handleDelete(item.id)">
                    <template #reference>
                      <el-button link type="danger" icon="Delete">删除</el-button>
                    </template>
                  </el-popconfirm>
                  <el-button link @click="toggleExpand(item.id)">
                    <el-icon :class="{ 'rotate-180': expandedId === item.id }" class="transition-transform">
                      <ArrowDown />
                    </el-icon>
                  </el-button>
                </div>
              </div>

              <!-- 子任务与进度条 -->
              <div v-if="hasSubTasks(item)" class="px-4 pb-2">
                <el-progress :percentage="calcProgress(item)" :show-text="false" :stroke-width="4" />
              </div>

              <transition name="el-zoom-in-top">
                <div v-if="expandedId === item.id" class="px-12 pb-6 bg-gray-50/50">
                  <div class="pt-4 space-y-2">
                    <div v-for="sub in parseSubTasks(item.subTasks)" :key="sub.id" class="flex items-center group/sub">
                      <el-checkbox v-model="sub.completed" @change="updateSubTask(item, sub)" />
                      <span class="ml-2 text-sm text-gray-600" :class="{ 'line-through text-gray-400': sub.completed }">
                        {{ sub.title }}
                      </span>
                      <el-button link type="danger" icon="Close" class="ml-auto opacity-0 group-hover/sub:opacity-100" @click="deleteSubTask(item, sub.id)" />
                    </div>
                    <div class="flex items-center mt-4">
                      <el-input v-model="newSubTaskTitle" size="small" placeholder="新增子任务..." @keyup.enter="addSubTask(item)" />
                      <el-button type="primary" size="small" icon="Plus" class="ml-2" @click="addSubTask(item)" />
                    </div>
                  </div>
                </div>
              </transition>
            </div>
          </template>
        </draggable>
      </div>
    </el-card>

    <!-- 编辑/添加弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑计划' : '添加计划'" width="600px" align-center>
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题" required>
          <el-input v-model="form.title" placeholder="要做什么？" />
        </el-form-item>
        
        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="优先级">
            <el-select v-model="form.priority" class="w-full">
              <el-option label="低" :value="1" />
              <el-option label="中" :value="2" />
              <el-option label="高" :value="3" />
            </el-select>
          </el-form-item>
          <el-form-item label="分类">
            <el-input v-model="form.category" placeholder="分类标签" />
          </el-form-item>
        </div>

        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="开始时间">
            <el-time-picker v-model="form.startTime" format="HH:mm" value-format="HH:mm:ss" placeholder="开始" class="w-full" />
          </el-form-item>
          <el-form-item label="结束时间">
            <el-time-picker v-model="form.endTime" format="HH:mm" value-format="HH:mm:ss" placeholder="结束" class="w-full" />
          </el-form-item>
        </div>

        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="重复任务">
            <el-switch v-model="form.isRecurring" :active-value="1" :inactive-value="0" />
          </el-form-item>
          <el-form-item label="重复频率" v-if="form.isRecurring">
            <el-select v-model="form.frequency" class="w-full">
              <el-option label="每日" value="daily" />
              <el-option label="每周" value="weekly" />
              <el-option label="每月" value="monthly" />
            </el-select>
          </el-form-item>
        </div>

        <el-form-item label="详细内容">
          <md-editor v-model="form.content" :theme="themeStore.isDark ? 'dark' : 'light'" language="zh-CN" :toolbars-exclude="['github']" placeholder="支持 Markdown 格式..." class="!h-64" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确认</el-button>
      </template>
    </el-dialog>

    <!-- 番茄钟弹窗 -->
    <el-dialog v-model="showPomodoro" title="番茄专注" width="400px" align-center :close-on-click-modal="false">
      <div class="text-center py-8">
        <div class="text-6xl font-mono font-bold text-orange-500 mb-4">{{ formatTimer(pomodoroLeft) }}</div>
        <p class="text-gray-500 mb-8">{{ activeFocusTask ? '正在专注：' + activeFocusTask.title : '开启专注时光' }}</p>
        
        <div class="flex justify-center space-x-4">
          <el-button v-if="!pomodoroRunning" type="warning" size="large" icon="VideoPlay" @click="startPomodoro">开始专注</el-button>
          <el-button v-else type="info" size="large" icon="VideoPause" @click="pausePomodoro">暂停</el-button>
          <el-button type="danger" size="large" icon="RefreshLeft" @click="resetPomodoro">重置</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted, computed, onUnmounted } from 'vue'
import { planApi } from '@/api/plan'
import { aiApi } from '@/api/ai'
import { useDateStore } from '@/stores/date'
import type { DailyPlan, SubTask } from '@/types'
import { ElMessage } from 'element-plus'
import draggable from 'vuedraggable'
import { MdEditor } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'
import { notificationUtil } from '@/utils/notification'
import { useThemeStore } from '@/stores/theme'

const dateStore = useDateStore()
const themeStore = useThemeStore()
const plans = ref<DailyPlan[]>([])
const searchKeyword = ref('')
const loading = ref(false)
const aiTip = ref('')

const dialogVisible = ref(false)
const submitting = ref(false)
const expandedId = ref<number | null>(null)
const newSubTaskTitle = ref('')

const form = ref<Partial<DailyPlan>>({
  title: '',
  content: '',
  priority: 1,
  category: '工作',
  status: 0,
  startTime: '',
  endTime: '',
  isRecurring: 0,
  frequency: 'daily',
})

const showPomodoro = ref(false)
const pomodoroLeft = ref(parseInt(localStorage.getItem('pomodoroLeft') || String(25 * 60)))
const pomodoroRunning = ref(false)
const totalFocusSeconds = ref(parseInt(localStorage.getItem(`focus_${dateStore.selectedDate}`) || '0'))
const activeFocusTask = ref<DailyPlan | null>(null)
let timer: any = null

const completedCount = computed(() => plans.value.filter(p => p.status === 1).length)
const completionRate = computed(() => plans.value.length ? Math.round((completedCount.value / plans.value.length) * 100) : 0)

const displayPlans = ref<DailyPlan[]>([])

const fetchPlans = async () => {
  loading.value = true
  try {
    const data = await planApi.list(dateStore.selectedDate)
    plans.value = data
    displayPlans.value = [...data]
  } catch (err) { console.error(err) }
  finally { loading.value = false }
}

const fetchAiTip = async () => {
  try {
    const data = await aiApi.getRealtimeTip()
    aiTip.value = data
  } catch (err) { console.error(err) }
}

const handleSearch = async () => {
  if (!searchKeyword.value) {
    fetchPlans()
    return
  }
  loading.value = true
  try {
    const data = await planApi.search(searchKeyword.value)
    displayPlans.value = data
  } catch (err) { console.error(err) }
  finally { loading.value = false }
}

const handleDragEnd = async () => {
  const updates = displayPlans.value.map((item, index) => ({
    id: item.id,
    sortOrder: index
  }))
  try {
    await planApi.reorder(updates)
    ElMessage.success('排序已保存')
  } catch (err) {
    console.error(err)
    ElMessage.error('排序保存失败')
  }
}

onMounted(() => {
  fetchPlans()
  fetchAiTip()
  notificationUtil.requestPermission()
})

watch(() => dateStore.selectedDate, () => {
  fetchPlans()
  fetchAiTip()
})

const hasSubTasks = (item: DailyPlan) => parseSubTasks(item.subTasks).length > 0
const parseSubTasks = (json?: string): SubTask[] => {
  if (!json) return []
  try { return JSON.parse(json) } catch { return [] }
}
const calcProgress = (item: DailyPlan) => {
  const subs = parseSubTasks(item.subTasks)
  if (!subs.length) return 0
  return Math.round((subs.filter(s => s.completed).length / subs.length) * 100)
}
const toggleExpand = (id: number) => expandedId.value = expandedId.value === id ? null : id

const addSubTask = async (item: DailyPlan) => {
  if (!newSubTaskTitle.value) return
  const subs = parseSubTasks(item.subTasks)
  subs.push({ id: Date.now().toString(), title: newSubTaskTitle.value, completed: false })
  item.subTasks = JSON.stringify(subs)
  await planApi.update(item.id, { subTasks: item.subTasks })
  newSubTaskTitle.value = ''
}

const updateSubTask = async (item: DailyPlan, sub: SubTask) => {
  const subs = parseSubTasks(item.subTasks)
  const idx = subs.findIndex(s => s.id === sub.id)
  if (idx !== -1) {
    subs[idx].completed = sub.completed
    item.subTasks = JSON.stringify(subs)
    await planApi.update(item.id, { subTasks: item.subTasks })
  }
}

const deleteSubTask = async (item: DailyPlan, subId: string) => {
  const subs = parseSubTasks(item.subTasks)
  item.subTasks = JSON.stringify(subs.filter(s => s.id !== subId))
  await planApi.update(item.id, { subTasks: item.subTasks })
}

const startFocus = (item: DailyPlan) => { activeFocusTask.value = item; showPomodoro.value = true; startPomodoro() }
const startPomodoro = () => {
  if (timer) clearInterval(timer)
  pomodoroRunning.value = true
  timer = setInterval(() => {
    if (pomodoroLeft.value > 0) {
      pomodoroLeft.value--
      totalFocusSeconds.value++
      localStorage.setItem('pomodoroLeft', String(pomodoroLeft.value))
      localStorage.setItem(`focus_${dateStore.selectedDate}`, String(totalFocusSeconds.value))
    } else {
      clearInterval(timer)
      pomodoroRunning.value = false
      localStorage.removeItem('pomodoroLeft')
      ElMessage.success('专注时间到！休息一下吧 ☕')
      notificationUtil.send('专注时间到！', {
        body: '已经完成了25分钟的专注，休息一下吧 ☕',
        icon: '/favicon.ico'
      })
    }
  }, 1000)
}
const pausePomodoro = () => { pomodoroRunning.value = false; clearInterval(timer) }
const resetPomodoro = () => {
  pausePomodoro()
  pomodoroLeft.value = 25 * 60
  localStorage.setItem('pomodoroLeft', String(pomodoroLeft.value))
}
const formatTimer = (s: number) => `${Math.floor(s/60).toString().padStart(2,'0')}:${(s%60).toString().padStart(2,'0')}`
const formatTime = (t?: string) => t ? t.substring(0, 5) : ''
const getPriorityClass = (p: number) => p === 3 ? 'border-l-red-500' : p === 2 ? 'border-l-orange-400' : 'border-l-blue-400'
const getPriorityTagType = (p: number) => p === 3 ? 'danger' : p === 2 ? 'warning' : 'info'
const getPriorityText = (p: number) => p === 3 ? '高' : p === 2 ? '中' : '低'

const handleAdd = () => {
  form.value = { title: '', content: '', priority: 1, category: '工作', status: 0, startTime: '', endTime: '', isRecurring: 0, frequency: 'daily', planDate: dateStore.selectedDate }
  dialogVisible.value = true
}
const handleEdit = (item: DailyPlan) => { form.value = { ...item }; dialogVisible.value = true }
const handleDelete = async (id: number) => { await planApi.remove(id); ElMessage.success('已删除'); fetchPlans() }
const handleToggle = async (item: DailyPlan) => { await planApi.toggle(item.id); ElMessage.success(item.status === 1 ? '已完成' : '未完成') }
const handleSubmit = async () => {
  if (!form.value.title) return ElMessage.warning('请输入标题')
  submitting.value = true
  try {
    if (form.value.id) await planApi.update(form.value.id, form.value)
    else await planApi.create(form.value)
    dialogVisible.value = false
    fetchPlans()
  } finally { submitting.value = false }
}
onUnmounted(() => { if (timer) clearInterval(timer) })
</script>

<style scoped>
.plan-view {
  animation: fadeIn 0.5s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

@media (max-width: 768px) {
  .plan-view :deep(.el-card__header) {
    padding: 12px !important;
  }
  .plan-view :deep(.el-button--large) {
    padding: 8px 16px !important;
    height: 40px !important;
    font-size: 14px !important;
  }
  .plan-view h3 {
    font-size: 14px !important;
  }
  .plan-view .text-2xl {
    font-size: 18px !important;
  }
}
</style>
