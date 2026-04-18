<template>
  <div class="p-6 max-w-7xl mx-auto">
    <div class="flex justify-between items-center mb-8">
      <div>
        <h1 class="text-3xl font-extrabold text-gray-900 dark:text-white tracking-tight">用户管理</h1>
        <p class="mt-2 text-sm text-gray-500 dark:text-gray-400">管理系统用户信息及权限级别</p>
      </div>
      <el-button type="primary" icon="Refresh" circle @click="loadUsers" />
    </div>

    <el-card shadow="never" class="border-none bg-white/50 dark:bg-gray-800/50 backdrop-blur-xl rounded-2xl overflow-hidden">
      <el-table :data="users" style="width: 100%" v-loading="loading" :header-cell-style="{ background: 'transparent' }">
        <el-table-column label="ID" prop="id" width="80" />
        <el-table-column label="用户">
          <template #default="{ row }">
            <div class="flex items-center space-x-3">
              <el-avatar :size="32" :src="row.avatar">{{ row.username.charAt(0).toUpperCase() }}</el-avatar>
              <div>
                <div class="font-bold text-gray-800 dark:text-gray-200">{{ row.nickname || row.username }}</div>
                <div class="text-xs text-gray-400">@{{ row.username }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="角色" width="150">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'" effect="dark" round size="small">
              {{ row.role === 'ADMIN' ? '超级管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" prop="createTime" width="200">
          <template #default="{ row }">
            <span class="text-gray-500 text-sm">{{ formatDate(row.createTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="right">
          <template #default="{ row }">
            <div class="flex justify-end space-x-2">
              <el-dropdown trigger="click" @command="(cmd) => handleRoleChange(row, cmd)">
                <el-button size="small" :disabled="isSelf(row)">修改角色</el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="USER">设为用户</el-dropdown-item>
                    <el-dropdown-item command="ADMIN">设为管理员</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
              <el-popconfirm title="确定删除该用户吗？此操作不可逆" @confirm="handleDelete(row)">
                <template #reference>
                  <el-button type="danger" plain size="small" icon="Delete" :disabled="isSelf(row)" />
                </template>
              </el-popconfirm>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getUserList, deleteUser, updateUserRole } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const users = ref([])
const loading = ref(false)
const userStore = useUserStore()

const loadUsers = async () => {
  loading.value = true
  try {
    const res: any = await getUserList()
    users.value = res
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const isSelf = (user: any) => {
  return user.id === userStore.user?.id
}

const handleRoleChange = async (user: any, role: string) => {
  try {
    await updateUserRole({ id: user.id, role })
    ElMessage.success('更新成功')
    loadUsers()
  } catch (error) {
    ElMessage.error('更新失败')
  }
}

const handleDelete = async (user: any) => {
  try {
    await deleteUser(user.id)
    ElMessage.success('删除成功')
    loadUsers()
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString()
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
:deep(.el-table) {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
}
</style>
