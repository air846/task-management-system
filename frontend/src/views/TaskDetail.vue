<template>
  <div class="task-detail-page" v-loading="loading">
    <div class="page-header">
      <div class="header-left">
        <el-button @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
        <h1>{{ task?.title }}</h1>
      </div>
      <div class="header-actions">
        <el-button @click="editTask">
          <el-icon><Edit /></el-icon>
          编辑
        </el-button>
        <el-button type="danger" @click="deleteTask">
          <el-icon><Delete /></el-icon>
          删除
        </el-button>
      </div>
    </div>

    <div class="task-content" v-if="task">
      <el-row :gutter="20">
        <!-- 主要内容 -->
        <el-col :span="16">
          <div class="main-content">
            <!-- 任务信息 -->
            <div class="task-info">
              <h2>任务详情</h2>
              <div class="task-description">
                <p v-if="task.description">{{ task.description }}</p>
                <p v-else class="no-description">暂无描述</p>
              </div>
            </div>

            <!-- 进度更新 -->
            <div class="progress-section">
              <h3>任务进度</h3>
              <div class="progress-content">
                <el-progress :percentage="task.progress" :stroke-width="12" />
                <div class="progress-actions">
                  <el-button size="small" @click="updateProgress">更新进度</el-button>
                </div>
              </div>
            </div>

            <!-- 评论区域 -->
            <div class="comments-section">
              <h3>评论 ({{ comments.length }})</h3>
              
              <!-- 添加评论 -->
              <div class="add-comment">
                <el-input
                  v-model="newComment"
                  type="textarea"
                  :rows="3"
                  placeholder="添加评论..."
                  maxlength="1000"
                  show-word-limit
                />
                <div class="comment-actions">
                  <el-button type="primary" @click="addComment" :loading="commentLoading">
                    发表评论
                  </el-button>
                </div>
              </div>

              <!-- 评论列表 -->
              <div class="comments-list">
                <div v-for="comment in comments" :key="comment.id" class="comment-item">
                  <div class="comment-header">
                    <el-avatar :size="32" :src="comment.user?.avatarUrl">
                      {{ comment.user?.username?.charAt(0).toUpperCase() }}
                    </el-avatar>
                    <div class="comment-meta">
                      <span class="username">{{ comment.user?.username }}</span>
                      <span class="time">{{ formatTime(comment.createdAt) }}</span>
                    </div>
                  </div>
                  <div class="comment-content">
                    {{ comment.content }}
                  </div>
                </div>
                <div v-if="comments.length === 0" class="no-comments">
                  暂无评论
                </div>
              </div>
            </div>
          </div>
        </el-col>

        <!-- 侧边栏 -->
        <el-col :span="8">
          <div class="sidebar">
            <!-- 任务状态 -->
            <div class="info-card">
              <h3>任务状态</h3>
              <div class="status-info">
                <el-tag :type="getStatusType(task.status)" size="large">
                  {{ getStatusText(task.status) }}
                </el-tag>
                <el-button size="small" @click="changeStatus" style="margin-left: 10px;">
                  更改状态
                </el-button>
              </div>
            </div>

            <!-- 基本信息 -->
            <div class="info-card">
              <h3>基本信息</h3>
              <div class="info-list">
                <div class="info-item">
                  <span class="label">优先级：</span>
                  <el-tag :type="getPriorityType(task.priority)">
                    {{ getPriorityText(task.priority) }}
                  </el-tag>
                </div>
                <div class="info-item" v-if="task.category">
                  <span class="label">分类：</span>
                  <el-tag :color="task.category.color">
                    {{ task.category.name }}
                  </el-tag>
                </div>
                <div class="info-item">
                  <span class="label">创建者：</span>
                  <span>{{ task.creator?.username }}</span>
                </div>
                <div class="info-item" v-if="task.assignee">
                  <span class="label">分配给：</span>
                  <span>{{ task.assignee.username }}</span>
                </div>
                <div class="info-item">
                  <span class="label">创建时间：</span>
                  <span>{{ formatTime(task.createdAt) }}</span>
                </div>
                <div class="info-item" v-if="task.dueDate">
                  <span class="label">截止时间：</span>
                  <span :class="{ 'overdue': isOverdue(task.dueDate) }">
                    {{ formatTime(task.dueDate) }}
                  </span>
                </div>
                <div class="info-item" v-if="task.completedAt">
                  <span class="label">完成时间：</span>
                  <span>{{ formatTime(task.completedAt) }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 编辑对话框 -->
    <TaskEditDialog
      v-model="editDialogVisible"
      :task="task"
      :categories="categories"
      @success="handleEditSuccess"
    />

    <!-- 进度更新对话框 -->
    <el-dialog v-model="progressDialogVisible" title="更新进度" width="400px">
      <div style="text-align: center;">
        <el-slider
          v-model="newProgress"
          :max="100"
          show-input
          :format-tooltip="formatTooltip"
        />
      </div>
      <template #footer>
        <el-button @click="progressDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmUpdateProgress">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useTaskStore } from '@/stores/task'
import { categoryApi } from '@/api/category'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Edit, Delete } from '@element-plus/icons-vue'
import TaskEditDialog from '@/components/TaskEditDialog.vue'

const route = useRoute()
const router = useRouter()
const taskStore = useTaskStore()

const editDialogVisible = ref(false)
const progressDialogVisible = ref(false)
const newProgress = ref(0)
const newComment = ref('')
const commentLoading = ref(false)
const comments = ref([])
const categories = ref([])

const task = computed(() => taskStore.currentTask)
const loading = computed(() => taskStore.loading)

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

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString()
}

const formatTooltip = (val) => {
  return `${val}%`
}

const isOverdue = (dueDate) => {
  if (!dueDate) return false
  return new Date(dueDate) < new Date()
}

const editTask = () => {
  editDialogVisible.value = true
}

const deleteTask = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要删除任务"${task.value.title}"吗？`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await taskStore.deleteTask(task.value.id)
    router.push('/tasks')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除任务失败:', error)
    }
  }
}

const updateProgress = () => {
  newProgress.value = task.value.progress
  progressDialogVisible.value = true
}

const confirmUpdateProgress = async () => {
  try {
    await taskStore.updateTask(task.value.id, {
      ...task.value,
      progress: newProgress.value
    })
    progressDialogVisible.value = false
    ElMessage.success('进度更新成功')
  } catch (error) {
    console.error('更新进度失败:', error)
  }
}

const changeStatus = async () => {
  const statusOptions = [
    { label: '待办', value: 'TODO' },
    { label: '进行中', value: 'IN_PROGRESS' },
    { label: '待审核', value: 'REVIEW' },
    { label: '已完成', value: 'COMPLETED' },
    { label: '已取消', value: 'CANCELLED' }
  ]

  try {
    const { value } = await ElMessageBox.prompt('选择新状态', '更改任务状态', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputType: 'select',
      inputOptions: statusOptions
    })

    await taskStore.updateTask(task.value.id, {
      ...task.value,
      status: value
    })
    ElMessage.success('状态更新成功')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('更新状态失败:', error)
    }
  }
}

const addComment = async () => {
  if (!newComment.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  try {
    commentLoading.value = true
    // TODO: 实现评论API
    ElMessage.success('评论发表成功')
    newComment.value = ''
  } catch (error) {
    console.error('发表评论失败:', error)
  } finally {
    commentLoading.value = false
  }
}

const handleEditSuccess = () => {
  editDialogVisible.value = false
  fetchTaskDetail()
}

const fetchTaskDetail = async () => {
  const taskId = route.params.id
  await taskStore.fetchTaskById(taskId)
}

const fetchCategories = async () => {
  try {
    const response = await categoryApi.getActiveCategories()
    categories.value = response.data
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

onMounted(() => {
  fetchTaskDetail()
  fetchCategories()
})
</script>

<style scoped>
.task-detail-page {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.header-left h1 {
  margin: 0;
  color: #333;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.main-content {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.task-info {
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.task-info h2 {
  margin: 0 0 15px 0;
  color: #333;
}

.task-description {
  color: #666;
  line-height: 1.6;
}

.no-description {
  color: #999;
  font-style: italic;
}

.progress-section {
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.progress-section h3 {
  margin: 0 0 15px 0;
  color: #333;
}

.progress-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.progress-content .el-progress {
  flex: 1;
}

.comments-section {
  padding: 20px;
}

.comments-section h3 {
  margin: 0 0 20px 0;
  color: #333;
}

.add-comment {
  margin-bottom: 20px;
}

.comment-actions {
  margin-top: 10px;
  text-align: right;
}

.comment-item {
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-header {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.comment-meta {
  margin-left: 10px;
}

.username {
  font-weight: 500;
  color: #333;
  margin-right: 10px;
}

.time {
  color: #999;
  font-size: 12px;
}

.comment-content {
  color: #666;
  line-height: 1.5;
  margin-left: 42px;
}

.no-comments {
  text-align: center;
  color: #999;
  padding: 40px 0;
}

.sidebar {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-card {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.info-card h3 {
  margin: 0 0 15px 0;
  color: #333;
}

.status-info {
  display: flex;
  align-items: center;
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-item {
  display: flex;
  align-items: center;
}

.label {
  font-weight: 500;
  color: #666;
  min-width: 80px;
}

.overdue {
  color: #f56c6c;
  font-weight: bold;
}
</style>
