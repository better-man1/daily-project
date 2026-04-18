<template>
  <div class="login-container flex items-center justify-center min-h-screen bg-[#f5f7fa] dark:bg-[#121212]">
    <div class="login-box w-full max-w-md p-8 bg-white dark:bg-[#1e1e2d] rounded-3xl shadow-2xl transition-all">
      <div class="text-center mb-10">
        <div class="w-16 h-16 bg-blue-500 rounded-2xl flex items-center justify-center mx-auto mb-4 shadow-lg shadow-blue-500/30">
          <el-icon color="white" size="32"><Calendar /></el-icon>
        </div>
        <h2 class="text-3xl font-bold text-gray-800 dark:text-gray-100">欢迎回来</h2>
        <p class="text-gray-500 mt-2">登录以同步您的每日追踪记录</p>
      </div>

      <el-form :model="form" @keyup.enter="handleLogin">
        <el-form-item>
          <el-input 
            v-model="form.username" 
            placeholder="用户名" 
            prefix-icon="User"
            class="custom-input"
          />
        </el-form-item>
        <el-form-item>
          <el-input 
            v-model="form.password" 
            type="password" 
            placeholder="密码" 
            prefix-icon="Lock"
            show-password
            class="custom-input"
          />
        </el-form-item>

        <div class="flex items-center justify-between mb-6">
          <el-checkbox v-model="rememberMe">记住我</el-checkbox>
          <el-link type="primary" :underline="false">忘记密码？</el-link>
        </div>

        <el-button 
          type="primary" 
          class="w-full !h-12 !rounded-xl !text-lg !font-bold mb-6 shadow-lg shadow-blue-500/30" 
          :loading="loading" 
          @click="handleLogin"
        >
          立即登录
        </el-button>

        <div class="text-center text-gray-500">
          还没有账号？
          <el-link type="primary" :underline="false" @click="router.push('/register')">立即注册</el-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from '@/api/auth'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const rememberMe = ref(true)

const form = ref({
  username: '',
  password: ''
})

const handleLogin = async () => {
  if (!form.value.username || !form.value.password) {
    return ElMessage.warning('请输入用户名和密码')
  }
  loading.value = true
  try {
    const data: any = await authApi.login(form.value)
    userStore.setUserInfo(data.user, data.token)
    ElMessage.success('登录成功')
    router.push('/plan')
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.custom-input :deep(.el-input__wrapper) {
  border-radius: 12px;
  padding: 8px 12px;
  background-color: #f9fafb;
  border: 1px solid transparent;
  box-shadow: none !important;
}

.dark .custom-input :deep(.el-input__wrapper) {
  background-color: #252538;
}

.custom-input :deep(.el-input__wrapper.is-focus) {
  border-color: #409eff;
  background-color: #fff;
}

.dark .custom-input :deep(.el-input__wrapper.is-focus) {
  background-color: #1e1e2d;
}

.login-box {
  animation: slideUp 0.6s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes slideUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
