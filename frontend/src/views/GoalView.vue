<template>
  <div class="goal-view">
    <div class="flex items-center justify-between mb-8">
      <div class="flex items-center space-x-3">
        <div class="w-10 h-10 bg-gradient-to-br from-orange-400 to-red-500 rounded-xl flex items-center justify-center shadow-lg">
          <el-icon color="white" size="24"><Flag /></el-icon>
        </div>
        <div>
          <h2 class="text-2xl font-bold text-gray-800 dark:text-gray-100">目标管理</h2>
          <p class="text-sm text-gray-500">将长远梦想分解为可执行的步骤</p>
        </div>
      </div>
      <el-button type="primary" size="large" icon="Plus" round @click="handleAdd">开启新目标</el-button>
    </div>

    <div v-if="loading" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
      <el-skeleton v-for="i in 3" :key="i" :rows="5" animated class="bg-white dark:bg-[#1e1e2d] p-6 rounded-3xl" />
    </div>

    <el-empty v-else-if="goals.length === 0" description="还没有设定目标，先从一个小目标开始吧！">
      <el-button type="primary" plain @click="handleAdd">立即创建</el-button>
    </el-empty>

    <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
      <el-card 
        v-for="goal in goals" 
        :key="goal.id" 
        shadow="hover" 
        class="!rounded-3xl !border-none transition-all hover:-translate-y-1 relative group"
        :class="{ 'opacity-75': goal.status !== 0 }"
      >
        <div class="flex flex-col h-full">
          <div class="flex justify-between items-start mb-4">
            <el-tag :type="getCategoryType(goal.category)" effect="light" round size="small">
              {{ goal.category }}
            </el-tag>
            <div class="flex items-center space-x-1 opacity-0 group-hover:opacity-100 transition-opacity">
              <el-button link type="primary" icon="Edit" @click="handleEdit(goal)" />
              <el-popconfirm title="确定删除吗？" @confirm="handleDelete(goal.id)">
                <template #reference>
                  <el-button link type="danger" icon="Delete" />
                </template>
              </el-popconfirm>
            </div>
          </div>

          <h3 class="text-xl font-bold text-gray-800 dark:text-gray-200 mb-2">{{ goal.title }}</h3>
          <p class="text-sm text-gray-500 line-clamp-2 mb-6 flex-grow">{{ goal.content || '暂无详细描述' }}</p>

          <div class="space-y-4">
            <div class="flex justify-between items-end">
              <div class="text-xs text-gray-400">
                <el-icon class="mr-1"><Clock /></el-icon>
                截止: {{ goal.deadline || '无期限' }}
              </div>
              <div class="text-sm font-bold" :class="getProgressColor(goal)">
                {{ calcProgress(goal) }}%
              </div>
            </div>
            
            <el-progress 
              :percentage="calcProgress(goal)" 
              :stroke-width="12" 
              :show-text="false"
              :color="getProgressColorHex(goal)"
              class="custom-progress"
            />

            <div v-if="goal.targetValue > 0" class="flex justify-between text-xs font-medium text-gray-500">
              <span>当前: {{ goal.currentValue }} {{ goal.unit }}</span>
              <span>目标: {{ goal.targetValue }} {{ goal.unit }}</span>
            </div>
          </div>

          <div class="mt-6 flex justify-between items-center">
            <el-button-group size="small">
              <el-button icon="Minus" @click="updateProgress(goal, -1)" :disabled="goal.status !== 0" />
              <el-button icon="Plus" @click="updateProgress(goal, 1)" :disabled="goal.status !== 0" />
            </el-button-group>
            
            <el-dropdown v-if="goal.status === 0" trigger="click" @command="(cmd) => handleStatusCommand(goal, cmd)">
              <el-button type="success" plain round size="small">状态管理 <el-icon class="el-icon--right"><ArrowDown /></el-icon></el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="1" icon="CircleCheck">标记完成</el-dropdown-item>
                  <el-dropdown-item command="2" icon="CircleClose">放弃目标</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-tag v-else :type="goal.status === 1 ? 'success' : 'info'" effect="dark" round size="small">
              {{ goal.status === 1 ? '已达标' : '已放弃' }}
            </el-tag>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 添加/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑目标' : '新目标'" width="500px" append-to-body>
      <el-form :model="form" label-width="80px" label-position="top">
        <el-form-item label="目标名称" required>
          <el-input v-model="form.title" placeholder="例如：本月阅读 2 本书" />
        </el-form-item>
        
        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="分类">
            <el-select v-model="form.category" class="w-full">
              <el-option label="学习" value="学习" />
              <el-option label="健康" value="健康" />
              <el-option label="工作" value="工作" />
              <el-option label="生活" value="生活" />
              <el-option label="财务" value="财务" />
            </el-select>
          </el-form-item>
          <el-form-item label="优先级">
            <el-select v-model="form.priority" class="w-full">
              <el-option label="高" :value="3" />
              <el-option label="中" :value="2" />
              <el-option label="低" :value="1" />
            </el-select>
          </el-form-item>
        </div>

        <el-form-item label="截止日期">
          <el-date-picker v-model="form.deadline" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" class="!w-full" />
        </el-form-item>

        <div class="grid grid-cols-3 gap-4">
          <el-form-item label="当前值" class="col-span-1">
            <el-input-number v-model="form.currentValue" :min="0" class="!w-full" controls-position="right" />
          </el-form-item>
          <el-form-item label="目标值" class="col-span-1">
            <el-input-number v-model="form.targetValue" :min="0" class="!w-full" controls-position="right" />
          </el-form-item>
          <el-form-item label="单位" class="col-span-1">
            <el-input v-model="form.unit" placeholder="如:次" />
          </el-form-item>
        </div>

        <el-form-item label="详细描述">
          <el-input v-model="form.content" type="textarea" :rows="3" placeholder="写下实现目标的动力或具体步骤..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { goalApi } from '@/api/goal'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const submitting = ref(false)
const goals = ref<any[]>([])
const dialogVisible = ref(false)
const form = ref<any>({})

const fetchGoals = async () => {
  loading.value = true
  try {
    goals.value = await goalApi.list()
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}

const calcProgress = (goal: any) => {
  if (goal.targetValue <= 0) return goal.status === 1 ? 100 : 0
  const progress = Math.round((goal.currentValue / goal.targetValue) * 100)
  return Math.min(progress, 100)
}

const getProgressColor = (goal: any) => {
  const p = calcProgress(goal)
  if (p >= 100) return 'text-green-500'
  if (p >= 50) return 'text-blue-500'
  return 'text-orange-500'
}

const getProgressColorHex = (goal: any) => {
  const p = calcProgress(goal)
  if (p >= 100) return '#10b981'
  if (p >= 50) return '#3b82f6'
  return '#f59e0b'
}

const getCategoryType = (cat: string) => {
  const map: any = { '学习': 'primary', '健康': 'success', '工作': 'warning', '生活': 'info', '财务': 'danger' }
  return map[cat] || ''
}

const handleAdd = () => {
  form.value = { title: '', category: '学习', priority: 1, targetValue: 0, currentValue: 0, unit: '', status: 0 }
  dialogVisible.value = true
}

const handleEdit = (goal: any) => {
  form.value = { ...goal }
  dialogVisible.value = true
}

const handleDelete = async (id: number) => {
  await goalApi.remove(id)
  ElMessage.success('已删除目标')
  fetchGoals()
}

const updateProgress = async (goal: any, delta: number) => {
  const newVal = goal.currentValue + delta
  if (newVal < 0) return
  await goalApi.update(goal.id, { currentValue: newVal })
  goal.currentValue = newVal
  if (goal.targetValue > 0 && goal.currentValue >= goal.targetValue) {
    ElMessage.success('恭喜你达成了目标！🎉')
  }
}

const handleStatusCommand = async (goal: any, status: string) => {
  const s = parseInt(status)
  await goalApi.update(goal.id, { status: s })
  goal.status = s
  if (s === 1) ElMessage.success('目标已达成！🎇')
}

const handleSubmit = async () => {
  if (!form.value.title) return ElMessage.warning('请输入目标标题')
  submitting.value = true
  try {
    if (form.value.id) {
      await goalApi.update(form.value.id, form.value)
      ElMessage.success('目标已更新')
    } else {
      await goalApi.create(form.value)
      ElMessage.success('新目标已开启，加油！🚀')
    }
    dialogVisible.value = false
    fetchGoals()
  } finally {
    submitting.value = false
  }
}

onMounted(fetchGoals)
</script>

<style scoped>
.goal-view {
  animation: fadeIn 0.5s ease-out;
}

.custom-progress :deep(.el-progress-bar__outer) {
  background-color: rgba(0,0,0,0.05) !important;
}

.dark .custom-progress :deep(.el-progress-bar__outer) {
  background-color: rgba(255,255,255,0.1) !important;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
