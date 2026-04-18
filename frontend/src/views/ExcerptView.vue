<template>
  <div class="excerpt-view">
    <div class="flex items-center justify-between mb-8">
      <h2 class="text-2xl font-bold text-gray-800">每日摘录</h2>
      <el-button type="primary" size="large" icon="Plus" @click="handleAdd">记录新摘录</el-button>
    </div>

    <div v-if="loading" class="flex justify-center py-12">
      <el-skeleton :rows="3" animated />
    </div>

    <el-empty v-else-if="excerpts.length === 0" description="记录下触动你的那些文字吧" />

    <div v-else class="grid grid-cols-1 md:grid-cols-2 gap-6">
      <div v-for="item in excerpts" :key="item.id" 
        class="bg-white p-6 rounded-2xl shadow-sm border border-gray-100 hover:shadow-md transition-all group relative">
        <div class="absolute top-4 right-4 opacity-0 group-hover:opacity-100 transition-opacity">
          <el-button link type="primary" icon="Edit" @click="handleEdit(item)" />
          <el-button link type="danger" icon="Delete" @click="handleDelete(item.id)" />
        </div>
        
        <el-icon size="24" class="text-blue-500 mb-4 opacity-30"><ChatLineSquare /></el-icon>
        
        <p class="text-lg leading-relaxed text-gray-700 italic font-serif">
          "{{ item.content }}"
        </p>
        
        <div class="mt-6 pt-4 border-t border-gray-50 flex flex-wrap items-center text-sm text-gray-500 gap-4">
          <span v-if="item.author" class="font-medium">— {{ item.author }}</span>
          <span v-if="item.source" class="text-xs px-2 py-0.5 bg-gray-100 rounded">《{{ item.source }}》</span>
        </div>
      </div>
    </div>

    <!-- 弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑摘录' : '新增摘录'" width="500px">
      <el-form :model="form" label-position="top">
        <el-form-item label="摘录内容" required>
          <el-input v-model="form.content" type="textarea" :rows="5" placeholder="那一刻想到了什么？" />
        </el-form-item>
        <el-form-item label="原作者">
          <el-input v-model="form.author" placeholder="作者" />
        </el-form-item>
        <el-form-item label="来源">
          <el-input v-model="form.source" placeholder="书名、文章或出处" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存记录</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { excerptApi } from '@/api/excerpt'
import { useDateStore } from '@/stores/date'
import type { DailyExcerpt } from '@/types'
import { ElMessage, ElMessageBox } from 'element-plus'

const dateStore = useDateStore()
const excerpts = ref<DailyExcerpt[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const submitting = ref(false)

const form = ref<Partial<DailyExcerpt>>({
  content: '',
  author: '',
  source: '',
})

const fetchExcerpts = async () => {
  loading.value = true
  try {
    excerpts.value = await excerptApi.list(dateStore.selectedDate)
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}

onMounted(fetchExcerpts)
watch(() => dateStore.selectedDate, fetchExcerpts)

const handleAdd = () => {
  form.value = { content: '', author: '', source: '', excerptDate: dateStore.selectedDate }
  dialogVisible.value = true
}

const handleEdit = (item: DailyExcerpt) => {
  form.value = { ...item }
  dialogVisible.value = true
}

const handleDelete = (id: number) => {
  ElMessageBox.confirm('确定要删除这条摘录吗？', '提示', { type: 'warning' }).then(async () => {
    try {
      await excerptApi.remove(id)
      ElMessage.success('已删除')
      fetchExcerpts()
    } catch (err) {
      console.error(err)
    }
  })
}

const handleSubmit = async () => {
  if (!form.value.content) return ElMessage.warning('内容不能为空')
  submitting.value = true
  try {
    if (form.value.id) {
      await excerptApi.update(form.value.id, form.value)
    } else {
      await excerptApi.create(form.value)
    }
    dialogVisible.value = false
    fetchExcerpts()
    ElMessage.success('操作成功')
  } catch (err) {
    console.error(err)
  } finally {
    submitting.value = false
  }
}
</script>
