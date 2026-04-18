<template>
  <div class="common-layout h-screen flex flex-col">
    <el-container class="h-full overflow-hidden">
      <!-- 侧边栏 -->
      <el-aside 
        :width="isMobile ? (sidebarCollapsed ? '0' : '240px') : (sidebarCollapsed ? '64px' : '240px')" 
        class="bg-[#1e1e2d] text-white transition-all duration-300 overflow-hidden border-r border-gray-800"
        :class="{ 'fixed z-50 h-full': isMobile, 'shadow-2xl': isMobile && !sidebarCollapsed }"
      >
        <div class="p-6 flex items-center justify-between">
          <div class="flex items-center space-x-3">
            <div class="w-8 h-8 bg-blue-500 rounded-lg flex items-center justify-center">
              <el-icon color="white" size="20"><Calendar /></el-icon>
            </div>
            <span class="text-xl font-bold tracking-tight">每日追踪</span>
          </div>
          <el-button v-if="isMobile" circle size="small" @click="sidebarCollapsed = true" class="!text-white !bg-transparent !border-none">
            <el-icon><Close /></el-icon>
          </el-button>
        </div>
        
        <el-menu
          :default-active="route.path"
          class="border-none !bg-transparent"
          router
          text-color="rgba(255,255,255,0.7)"
          active-text-color="#ffffff"
          @select="isMobile && (sidebarCollapsed = true)"
        >
          <el-menu-item index="/plan">
            <el-icon><Calendar /></el-icon>
            <span>每日计划</span>
          </el-menu-item>
          <el-menu-item index="/calendar">
            <el-icon><Memo /></el-icon>
            <span>时光日历</span>
          </el-menu-item>
          <el-menu-item index="/goal">
            <el-icon><Flag /></el-icon>
            <span>目标管理</span>
          </el-menu-item>
          <el-menu-item index="/excerpt">
            <el-icon><Reading /></el-icon>
            <span>每日摘录</span>
          </el-menu-item>
          <el-menu-item index="/accounting">
            <el-icon><Wallet /></el-icon>
            <span>每日记账</span>
          </el-menu-item>
          <el-menu-item index="/summary">
            <el-icon><EditPen /></el-icon>
            <span>每日总结</span>
          </el-menu-item>
          <el-menu-item index="/analytics">
            <el-icon><DataLine /></el-icon>
            <span>数据统计</span>
          </el-menu-item>
          <el-menu-item index="/ai">
            <el-icon><Cpu /></el-icon>
            <span>AI 助手</span>
          </el-menu-item>
          <el-menu-item v-if="userStore.user?.role === 'ADMIN'" index="/admin/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item v-if="userStore.user?.role === 'ADMIN'" index="/admin/config">
            <el-icon><Setting /></el-icon>
            <span>系统配置</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <!-- 遮罩层 -->
      <div v-if="isMobile && !sidebarCollapsed" class="fixed inset-0 bg-black/40 z-40" @click="sidebarCollapsed = true" />

      <el-container class="bg-[#f5f7fa] dark:bg-[#121212] flex flex-col">
        <!-- 顶部导航 -->
        <el-header class="bg-white dark:bg-[#1e1e2d] border-b dark:border-gray-700 flex items-center justify-between px-4 md:px-8 shadow-sm h-16 shrink-0">
          <div class="flex items-center space-x-4">
            <el-button v-if="isMobile" circle size="small" icon="Menu" @click="sidebarCollapsed = false" />
            <h2 class="text-lg font-semibold text-gray-800 dark:text-gray-200">{{ pageTitle }}</h2>
          </div>
          
          <div class="flex items-center space-x-4">
            <el-button 
              circle 
              :icon="themeStore.isDark ? 'Sunny' : 'Moon'" 
              @click="themeStore.toggleDark" 
            />
            
            <el-dropdown trigger="click">
              <div class="flex items-center cursor-pointer space-x-2 outline-none">
                <el-avatar :size="32" :src="userStore.user?.avatar || ''">
                  {{ userStore.user?.nickname?.substring(0, 1) || 'U' }}
                </el-avatar>
                <span class="hidden md:inline text-sm font-medium text-gray-700 dark:text-gray-200">
                  {{ userStore.user?.nickname || '用户' }}
                </span>
                <el-icon class="text-gray-400"><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item icon="User">个人信息</el-dropdown-item>
                  <el-dropdown-item icon="Setting">偏好设置</el-dropdown-item>
                  <el-dropdown-item divided icon="SwitchButton" @click="handleLogout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>

            <el-date-picker
              v-model="dateStore.selectedDate"
              type="date"
              placeholder="选择日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              class="!w-40"
              @change="handleDateChange"
            />
          </div>
        </el-header>

        <!-- 内容区域 -->
        <el-main class="p-4 md:p-8 overflow-auto" :class="{ 'pb-20': isMobile }">
          <div class="max-w-6xl mx-auto">
            <router-view v-slot="{ Component }">
              <transition name="fade" mode="out-in">
                <component :is="Component" />
              </transition>
            </router-view>
          </div>
        </el-main>

        <!-- 底部导航 (Mobile Only) -->
        <div v-if="isMobile" class="fixed bottom-0 left-0 right-0 bg-white dark:bg-[#1e1e2d] border-t dark:border-gray-800 flex justify-around items-center h-16 z-50 shadow-lg px-2">
          <router-link to="/plan" class="flex flex-col items-center space-y-1 transition-colors" :class="{ 'text-blue-500': $route.path === '/plan', 'text-gray-400': $route.path !== '/plan' }">
            <el-icon :size="20"><Calendar /></el-icon>
            <span class="text-[10px]">计划</span>
          </router-link>
          <router-link to="/calendar" class="flex flex-col items-center space-y-1 transition-colors" :class="{ 'text-blue-500': $route.path === '/calendar', 'text-gray-400': $route.path !== '/calendar' }">
            <el-icon :size="20"><Memo /></el-icon>
            <span class="text-[10px]">日历</span>
          </router-link>
          <router-link to="/accounting" class="flex flex-col items-center space-y-1 transition-colors" :class="{ 'text-blue-500': $route.path === '/accounting', 'text-gray-400': $route.path !== '/accounting' }">
            <el-icon :size="20"><Wallet /></el-icon>
            <span class="text-[10px]">账单</span>
          </router-link>
          <router-link to="/ai" class="flex flex-col items-center space-y-1 transition-colors" :class="{ 'text-blue-500': $route.path === '/ai', 'text-gray-400': $route.path !== '/ai' }">
            <el-icon :size="20"><Cpu /></el-icon>
            <span class="text-[10px]">AI</span>
          </router-link>
          <router-link to="/goal" class="flex flex-col items-center space-y-1 transition-colors" :class="{ 'text-blue-500': $route.path === '/goal', 'text-gray-400': $route.path !== '/goal' }">
            <el-icon :size="20"><Flag /></el-icon>
            <span class="text-[10px]">目标</span>
          </router-link>
          <router-link to="/analytics" class="flex flex-col items-center space-y-1 transition-colors" :class="{ 'text-blue-500': $route.path === '/analytics', 'text-gray-400': $route.path !== '/analytics' }">
            <el-icon :size="20"><DataLine /></el-icon>
            <span class="text-[10px]">统计</span>
          </router-link>
          <router-link to="/summary" class="flex flex-col items-center space-y-1 transition-colors" :class="{ 'text-blue-500': $route.path === '/summary', 'text-gray-400': $route.path !== '/summary' }">
            <el-icon :size="20"><EditPen /></el-icon>
            <span class="text-[10px]">总结</span>
          </router-link>
        </div>
      </el-container>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { useDateStore } from '@/stores/date'
import { useThemeStore } from '@/stores/theme'
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const dateStore = useDateStore()
const themeStore = useThemeStore()
const userStore = useUserStore()

const pageTitle = computed(() => route.meta.title || '首页')
const sidebarCollapsed = ref(false)
const isMobile = ref(false)

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

const checkMobile = () => {
  isMobile.value = window.innerWidth < 768
  if (isMobile.value) sidebarCollapsed.value = true
  else sidebarCollapsed.value = false
}

onMounted(() => {
  checkMobile()
  themeStore.updateTheme()
  window.addEventListener('resize', checkMobile)
})

onUnmounted(() => {
  window.removeEventListener('resize', checkMobile)
})

const handleDateChange = (val: string) => {
  dateStore.setDate(val)
}
</script>

<style scoped>
.el-menu-item {
  height: 56px;
  margin: 4px 12px;
  border-radius: 8px;
}

.el-menu-item.is-active {
  background: rgba(64, 158, 255, 0.1) !important;
  font-weight: 600;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
