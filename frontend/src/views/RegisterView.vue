<template>
  <div class="login-container flex items-center justify-center min-h-screen bg-[#f5f7fa] dark:bg-[#121212]">
    <div class="login-box w-full max-w-md p-8 bg-white dark:bg-[#1e1e2d] rounded-3xl shadow-2xl transition-all">
      <div class="text-center mb-10">
        <div class="w-16 h-16 bg-green-500 rounded-2xl flex items-center justify-center mx-auto mb-4 shadow-lg shadow-green-500/30">
          <el-icon color="white" size="32"><UserFilled /></el-icon>
        </div>
        <h2 class="text-3xl font-bold text-gray-800 dark:text-gray-100">加入我们</h2>
        <p class="text-gray-500 mt-2">创建一个账号开始追踪您的生活</p>
      </div>

      <el-form :model="form" @keyup.enter="handleRegister">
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
            v-model="form.nickname" 
            placeholder="昵称" 
            prefix-icon="Avatar"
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
        <el-form-item>
          <el-input 
            v-model="confirmPassword" 
            type="password" 
            placeholder="确认密码" 
            prefix-icon="Check"
            show-password
            class="custom-input"
          />
        </el-form-item>

        <el-button 
          type="success" 
          class="w-full !h-12 !rounded-xl !text-lg !font-bold mb-6 mt-4 shadow-lg shadow-green-500/30" 
          :loading="loading" 
          @click="handleRegister"
        >
          立即注册
        </el-button>

        <div class="text-center text-gray-500">
          已有账号？
          <el-link type="primary" :underline="false" @click="router.push('/login')">返回登录</el-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from '@/api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const confirmPassword = ref('')

const form = ref({
  username: '',
  password: '',
  nickname: ''
})

const handleRegister = async () => {
  if (!form.value.username || !form.value.password || !form.value.nickname) {
    return ElMessage.warning('请填写所有必填项')
  }
  if (form.value.password !== confirmPassword.value) {
    return ElMessage.warning('两次填写的密码不一致')
  }
  loading.value = true
  try {
    await authApi.register(form.value)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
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
  border-color: #67c23a;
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
