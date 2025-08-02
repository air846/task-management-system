<template>
  <div class="layout">
    <!-- 顶部导航 -->
    <div class="layout-header">
      <div class="flex-between" style="width: 100%;">
        <div class="flex" style="align-items: center;">
          <el-icon @click="toggleSidebar" class="menu-icon">
            <Menu />
          </el-icon>
          <h2 style="margin-left: 15px; color: #1890ff;">任务管理系统</h2>
        </div>
        
        <div class="flex" style="align-items: center; gap: 15px;">
          <!-- 通知 -->
          <el-badge :value="notifications.length" :hidden="notifications.length === 0">
            <el-icon size="20">
              <Bell />
            </el-icon>
          </el-badge>
          
          <!-- 用户菜单 -->
          <el-dropdown @command="handleUserCommand">
            <div class="flex" style="align-items: center; cursor: pointer;">
              <el-avatar :size="32" :src="user?.avatarUrl">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span style="margin-left: 8px;">{{ user?.username }}</span>
              <el-icon style="margin-left: 5px;"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人资料</el-dropdown-item>
                <el-dropdown-item command="settings">设置</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </div>

    <!-- 主体内容 -->
    <div class="layout-content">
      <!-- 侧边栏 -->
      <div class="layout-sidebar" :class="{ open: sidebarOpen }">
        <el-menu
          :default-active="$route.path"
          router
          background-color="#001529"
          text-color="#fff"
          active-text-color="#1890ff"
        >
          <el-menu-item index="/">
            <el-icon><House /></el-icon>
            <span>仪表板</span>
          </el-menu-item>
          
          <el-menu-item index="/tasks">
            <el-icon><List /></el-icon>
            <span>任务管理</span>
          </el-menu-item>
          
          <el-menu-item index="/categories">
            <el-icon><Folder /></el-icon>
            <span>分类管理</span>
          </el-menu-item>
          
          <el-menu-item
            v-if="user?.role === 'ADMIN' || user?.role === 'MANAGER'"
            index="/users"
          >
            <el-icon><UserFilled /></el-icon>
            <span>用户管理</span>
          </el-menu-item>

          <el-menu-item
            v-if="user?.role === 'ADMIN'"
            index="/api-test"
          >
            <el-icon><Setting /></el-icon>
            <span>API测试</span>
          </el-menu-item>
        </el-menu>
      </div>

      <!-- 主要内容区域 -->
      <div class="layout-main">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Menu,
  Bell,
  User,
  ArrowDown,
  House,
  List,
  Folder,
  UserFilled,
  Setting
} from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()

const sidebarOpen = ref(false)
const notifications = ref([])

const user = computed(() => authStore.user)

const toggleSidebar = () => {
  sidebarOpen.value = !sidebarOpen.value
}

const handleUserCommand = async (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'settings':
      ElMessage.info('设置功能开发中...')
      break
    case 'logout':
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        authStore.logout()
        router.push('/login')
      } catch {
        // 用户取消
      }
      break
  }
}

onMounted(() => {
  // 获取通知数据
  // TODO: 实现通知功能
})
</script>

<style scoped>
.menu-icon {
  font-size: 20px;
  cursor: pointer;
  color: #666;
}

.menu-icon:hover {
  color: #1890ff;
}

@media (max-width: 768px) {
  .layout-sidebar {
    position: fixed;
    top: 60px;
    left: -200px;
    height: calc(100vh - 60px);
    z-index: 1000;
    transition: left 0.3s ease;
  }

  .layout-sidebar.open {
    left: 0;
  }
}
</style>
