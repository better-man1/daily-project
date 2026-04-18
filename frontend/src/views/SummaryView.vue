<template>
  <div class="summary-view">
    <el-card shadow="never" class="!rounded-2xl border-none">
      <template #header>
        <div class="flex items-center justify-between flex-wrap gap-4">
          <span class="text-xl font-bold text-gray-800">每日总结</span>
          <div class="flex items-center space-x-3">
            <el-button icon="MagicStick" @click="handleGenerate" :loading="generating">
              AI 生成草稿
            </el-button>
            <span class="text-sm text-gray-500">今日心情：</span>
            <el-radio-group v-model="form.mood" size="small">
              <el-radio-button value="开心">😊 开心</el-radio-button>
              <el-radio-button value="平淡">😐 平淡</el-radio-button>
              <el-radio-button value="沮丧">😔 沮丧</el-radio-button>
              <el-radio-button value="充实">💪 充实</el-radio-button>
              <el-radio-button value="疲惫">😫 疲惫</el-radio-button>
            </el-radio-group>
          </div>
        </div>
      </template>

      <div class="mt-4">
        <md-editor
          v-model="form.content"
          :theme="themeStore.isDark ? 'dark' : 'light'"
          language="zh-CN"
          placeholder="复盘一下今天吧，有什么收获、遗憾或是想对明天的自己说的话..."
          class="!h-[500px]"
        />
        
        <div class="flex justify-end mt-8">
          <el-button type="primary" size="large" class="px-12" :loading="submitting" @click="handleSave">
            保存总结
          </el-button>
        </div>
      </div>
    </el-card>

    <div class="mt-12 text-center text-gray-400 text-sm">
      <p>每一天的总结都是为了更好的明天 ✨</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { summaryApi } from '@/api/summary'
import { useDateStore } from '@/stores/date'
import type { DailySummary } from '@/types'
import { ElMessage } from 'element-plus'
import { MdEditor } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'
import { useThemeStore } from '@/stores/theme'

const dateStore = useDateStore()
const themeStore = useThemeStore()
const loading = ref(false)
const submitting = ref(false)
const generating = ref(false)

const form = ref<Partial<DailySummary>>({
  content: '',
  mood: '平淡',
  summaryDate: '',
})

const fetchSummary = async () => {
  loading.value = true
  try {
    const data = await summaryApi.get(dateStore.selectedDate)
    if (data) {
      form.value = { ...data }
    } else {
      form.value = { content: '', mood: '平淡', summaryDate: dateStore.selectedDate }
    }
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}

onMounted(fetchSummary)
watch(() => dateStore.selectedDate, fetchSummary)

const handleGenerate = async () => {
  generating.value = true
  try {
    const draft = await summaryApi.generateDraft(dateStore.selectedDate)
    if (form.value.content && form.value.content.trim()) {
      // 如果已有内容，追加到末尾
      form.value.content += '\n\n' + draft
    } else {
      form.value.content = draft
    }
    ElMessage.success('草稿已生成，请编辑完善后保存')
  } catch (err) {
    console.error(err)
    ElMessage.error('生成失败')
  } finally {
    generating.value = false
  }
}

const handleSave = async () => {
  if (!form.value.content) return ElMessage.warning('内容不能为空')
  submitting.value = true
  try {
    await summaryApi.saveOrUpdate({
      ...form.value,
      summaryDate: dateStore.selectedDate
    })
    ElMessage.success('保存成功')
    fetchSummary()
  } catch (err) {
    console.error(err)
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
:deep(.el-textarea__inner) {
  border-radius: 16px;
  padding: 20px;
  border: 1px solid #f0f0f0;
  background-color: #fafafa;
}

:deep(.el-textarea__inner:focus) {
  background-color: #fff;
}
</style>
