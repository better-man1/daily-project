<template>
  <div class="accounting-view">
    <!-- 统计卡片 -->
    <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
      <el-card shadow="never" class="!rounded-2xl border-none">
        <div class="text-sm text-gray-500 mb-1">今日总收入</div>
        <div class="text-2xl font-bold text-green-500">¥ {{ summary.totalIncome.toFixed(2) }}</div>
      </el-card>
      <el-card shadow="never" class="!rounded-2xl border-none">
        <div class="text-sm text-gray-500 mb-1">今日总支出</div>
        <div class="text-2xl font-bold text-red-500">¥ {{ summary.totalExpense.toFixed(2) }}</div>
      </el-card>
      <el-card shadow="never" class="!rounded-2xl border-none">
        <div class="text-sm text-gray-500 mb-1">今日结余</div>
        <div class="text-2xl font-bold text-blue-500">¥ {{ summary.balance.toFixed(2) }}</div>
      </el-card>
    </div>

    <el-card shadow="never" class="!border-none !bg-transparent">
      <template #header>
        <div class="flex items-center justify-between">
          <span class="text-xl font-bold text-gray-800">账单详情</span>
          <el-button type="primary" icon="Plus" @click="handleAdd">新增账单</el-button>
        </div>
      </template>

      <el-table :data="summary.list" v-loading="loading" class="w-full !rounded-xl" header-cell-class-name="bg-gray-50 text-gray-600">
        <el-table-column label="分类" prop="category" width="120">
          <template #default="{ row }">
            <el-tag :type="row.type === 1 ? 'success' : 'danger'" plain rounded>
              {{ row.category }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="金额" prop="amount">
          <template #default="{ row }">
            <span :class="row.type === 1 ? 'text-green-600 font-bold' : 'text-red-600 font-bold'">
              {{ row.type === 1 ? '+' : '-' }}{{ row.amount.toFixed(2) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="150" align="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '修改账单' : '录入账单'" width="450px">
      <el-form :model="form" label-position="top">
        <el-form-item label="收支类型" required>
          <el-radio-group v-model="form.type">
            <el-radio-button :label="1">收入</el-radio-button>
            <el-radio-button :label="2">支出</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="分类" required>
          <el-select v-model="form.category" placeholder="选择分类" class="w-full" filterable allow-create default-first-option>
            <el-option label="餐饮" value="餐饮" />
            <el-option label="交通" value="交通" />
            <el-option label="购物" value="购物" />
            <el-option label="娱乐" value="娱乐" />
            <el-option label="工资" value="工资" />
            <el-option label="投资" value="投资" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额" required>
          <el-input-number v-model="form.amount" :precision="2" :step="10" :min="0" class="!w-full" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" placeholder="想记点什么..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { accountingApi } from '@/api/accounting'
import { useDateStore } from '@/stores/date'
import type { DailyAccounting, AccountingListVO } from '@/types'
import { ElMessage, ElMessageBox } from 'element-plus'

const dateStore = useDateStore()
const loading = ref(false)
const dialogVisible = ref(false)
const submitting = ref(false)

const summary = ref<AccountingListVO>({
  list: [],
  totalIncome: 0,
  totalExpense: 0,
  balance: 0,
})

const form = ref<Partial<DailyAccounting>>({
  type: 2,
  category: '餐饮',
  amount: 0,
  remark: '',
})

const fetchAccounting = async () => {
  loading.value = true
  try {
    summary.value = await accountingApi.list(dateStore.selectedDate)
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}

onMounted(fetchAccounting)
watch(() => dateStore.selectedDate, fetchAccounting)

const handleAdd = () => {
  form.value = { type: 2, category: '餐饮', amount: 0, remark: '', recordDate: dateStore.selectedDate }
  dialogVisible.value = true
}

const handleEdit = (item: DailyAccounting) => {
  form.value = { ...item }
  dialogVisible.value = true
}

const handleDelete = (id: number) => {
  ElMessageBox.confirm('确定要删除这笔账单吗？', '提示', { type: 'warning' }).then(async () => {
    try {
      await accountingApi.remove(id)
      ElMessage.success('已删除')
      fetchAccounting()
    } catch (err) {
      console.error(err)
    }
  })
}

const handleSubmit = async () => {
  if (form.value.amount === 0) return ElMessage.warning('请输入有效金额')
  submitting.value = true
  try {
    if (form.value.id) {
      await accountingApi.update(form.value.id, form.value)
    } else {
      await accountingApi.create(form.value)
    }
    dialogVisible.value = false
    fetchAccounting()
    ElMessage.success('操作成功')
  } catch (err) {
    console.error(err)
  } finally {
    submitting.value = false
  }
}
</script>
