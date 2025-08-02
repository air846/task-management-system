<template>
  <div class="dashboard">
    <div class="dashboard-header">
      <h1>仪表板</h1>
      <p>欢迎回来，{{ user?.username }}！</p>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon todo">
          <el-icon><Clock /></el-icon>
        </div>
        <div class="stat-content">
          <h3>{{ stats.todoTasks || 0 }}</h3>
          <p>待办任务</p>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon progress">
          <el-icon><Loading /></el-icon>
        </div>
        <div class="stat-content">
          <h3>{{ stats.inProgressTasks || 0 }}</h3>
          <p>进行中</p>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon completed">
          <el-icon><Check /></el-icon>
        </div>
        <div class="stat-content">
          <h3>{{ stats.completedTasks || 0 }}</h3>
          <p>已完成</p>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon total">
          <el-icon><List /></el-icon>
        </div>
        <div class="stat-content">
          <h3>{{ stats.totalTasks || 0 }}</h3>
          <p>总任务数</p>
        </div>
      </div>
    </div>

    <!-- 快速操作 -->
    <div class="quick-actions">
      <h2>快速操作</h2>
      <div class="action-buttons">
        <el-button type="primary" @click="$router.push('/tasks/create')">
          <el-icon><Plus /></el-icon>
          创建任务
        </el-button>
        <el-button @click="$router.push('/tasks')">
          <el-icon><List /></el-icon>
          查看所有任务
        </el-button>
        <el-button @click="$router.push('/categories')">
          <el-icon><Folder /></el-icon>
          管理分类
        </el-button>
      </div>
    </div>

    <!-- 最近任务 -->
    <div class="recent-tasks">
      <div class="card-header">
        <h2>我的最近任务</h2>
        <el-link type="primary" @click="$router.push('/tasks')">查看全部</el-link>
      </div>
      
      <el-table :data="recentTasks" v-loading="loading">
        <el-table-column prop="title" label="任务标题" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="100">
          <template #default="{ row }">
            <el-tag :type="getPriorityType(row.priority)">
              {{ getPriorityText(row.priority) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="dueDate" label="截止日期" width="120">
          <template #default="{ row }">
            {{ formatDate(row.dueDate) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button 
              type="text" 
              size="small" 
              @click="$router.push(`/tasks/${row.id}`)"
            >
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useTaskStore } from '@/stores/task'
import { taskApi } from '@/api/task'
import {
  Clock,
  Loading,
  Check,
  List,
  Plus,
  Folder
} from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()
const taskStore = useTaskStore()

const stats = ref({})
const recentTasks = ref([])
const loading = ref(false)

const user = computed(() => authStore.user)

const getStatusType = (status) => {
  const types = {
    'TODO': '',
    'IN_PROGRESS': 'warning',
    'REVIEW': 'info',
    'COMPLETED': 'success',
    'CANCELLED': 'danger'
  }
  return types[status] || ''
}

const getStatusText = (status) => {
  const texts = {
    'TODO': '待办',
    'IN_PROGRESS': '进行中',
    'REVIEW': '待审核',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return texts[status] || status
}

const getPriorityType = (priority) => {
  const types = {
    'LOW': 'info',
    'MEDIUM': '',
    'HIGH': 'warning',
    'URGENT': 'danger'
  }
  return types[priority] || ''
}

const getPriorityText = (priority) => {
  const texts = {
    'LOW': '低',
    'MEDIUM': '中',
    'HIGH': '高',
    'URGENT': '紧急'
  }
  return texts[priority] || priority
}

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleDateString()
}

const fetchDashboardData = async () => {
  // 检查认证状态
  if (!authStore.isAuthenticated) {
    console.log('用户未登录，跳转到登录页')
    await router.push('/login')
    return
  }

  loading.value = true
  try {
    // 获取我的任务统计
    const response = await taskStore.fetchMyTasks('assignee', { size: 5 })
    recentTasks.value = response.content || []

    // 简单统计（实际项目中应该有专门的统计接口）
    stats.value = {
      totalTasks: response.totalElements || 0,
      todoTasks: recentTasks.value.filter(t => t.status === 'TODO').length,
      inProgressTasks: recentTasks.value.filter(t => t.status === 'IN_PROGRESS').length,
      completedTasks: recentTasks.value.filter(t => t.status === 'COMPLETED').length
    }
  } catch (error) {
    console.error('获取仪表板数据失败:', error)
    // 如果是认证错误，跳转到登录页
    if (error.response?.status === 401 || error.response?.status === 403) {
      console.log('认证失败，跳转到登录页')
      authStore.logout()
      await router.push('/login')
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchDashboardData()
})
</script>

<style scoped>
.dashboard {
  max-width: 1200px;
  margin: 0 auto;
}

.dashboard-header {
  margin-bottom: 30px;
}

.dashboard-header h1 {
  margin: 0 0 10px 0;
  color: #333;
}

.dashboard-header p {
  margin: 0;
  color: #666;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  font-size: 24px;
  color: white;
}

.stat-icon.todo {
  background: #909399;
}

.stat-icon.progress {
  background: #e6a23c;
}

.stat-icon.completed {
  background: #67c23a;
}

.stat-icon.total {
  background: #409eff;
}

.stat-content h3 {
  margin: 0 0 5px 0;
  font-size: 24px;
  color: #333;
}

.stat-content p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.quick-actions {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 30px;
}

.quick-actions h2 {
  margin: 0 0 15px 0;
  color: #333;
}

.action-buttons {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.recent-tasks {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.card-header h2 {
  margin: 0;
  color: #333;
}
</style>
