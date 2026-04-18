<template>
  <div class="p-6 max-w-7xl mx-auto">
    <div class="mb-8">
      <h1 class="text-3xl font-extrabold text-gray-900 dark:text-white tracking-tight">系统配置</h1>
      <p class="mt-2 text-sm text-gray-500 dark:text-gray-400">管理全局系统行为与核心参数</p>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
      <el-card v-for="config in configs" :key="config.id" shadow="hover" class="border-none rounded-2xl">
        <div class="flex flex-col h-full">
          <div class="flex justify-between items-start mb-4">
            <div class="flex items-center space-x-2">
              <div class="p-2 bg-blue-50 dark:bg-blue-900/30 rounded-lg text-blue-600 dark:text-blue-400">
                <el-icon><Setting /></el-icon>
              </div>
              <span class="font-bold text-gray-800 dark:text-gray-200">{{ config.remark }}</span>
            </div>
            <el-tag size="small" type="info" plain>{{ config.configKey }}</el-tag>
          </div>

          <div class="flex-grow py-4">
            <!-- 针对不同类型的配置显示不同的输入控件 -->
            <template v-if="config.configKey === 'allow_registration'">
              <div class="flex items-center justify-between p-3 bg-gray-50 dark:bg-gray-800/50 rounded-xl">
                <span class="text-sm font-medium">当前状态</span>
                <el-switch 
                  v-model="config.configValue" 
                  active-value="true" 
                  inactive-value="false" 
                  @change="handleUpdate(config)"
                />
              </div>
            </template>
            <template v-else>
              <el-input 
                v-model="config.configValue" 
                placeholder="请输入配置值"
                @blur="handleUpdate(config)"
              >
                <template #append>
                  <el-button icon="Check" @click="handleUpdate(config)" />
                </template>
              </el-input>
            </template>
          </div>

          <div class="mt-4 pt-4 border-t border-gray-100 dark:border-gray-700 text-xs text-gray-400">
            最后更新: {{ formatDate(config.updateTime) }}
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getSystemConfigs, updateSystemConfig } from '@/api/user'
import { ElMessage } from 'element-plus'

const configs = ref([])
const loading = ref(false)

const loadConfigs = async () => {
  loading.value = true
  try {
    const res: any = await getSystemConfigs()
    configs.value = res
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleUpdate = async (config: any) => {
  try {
    await updateSystemConfig(config)
    ElMessage.success('配置已更新')
    loadConfigs()
  } catch (error) {
    ElMessage.error('更新失败')
  }
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString()
}

onMounted(() => {
  loadConfigs()
})
</script>
