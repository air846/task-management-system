<template>
  <div class="tasks-page">
    <div class="page-header">
      <h1>任务管理</h1>
      <el-button type="primary" @click="$router.push('/tasks/create')">
        <el-icon><Plus /></el-icon>
        创建任务
      </el-button>
    </div>

    <!-- 筛选器 -->
    <div class="filters">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索任务标题或描述"
            prefix-icon="Search"
            @input="handleSearch"
            clearable
          />
        </el-col>
        <el-col :span="4">
          <el-select v-model="filters.status" placeholder="状态" @change="fetchTasks" clearable>
            <el-option label="待办" value="TODO" />
            <el-option label="进行中" value="IN_PROGRESS" />
            <el-option label="待审核" value="REVIEW" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-select v-model="filters.priority" placeholder="优先级" @change="fetchTasks" clearable>
            <el-option label="低" value="LOW" />
            <el-option label="中" value="MEDIUM" />
            <el-option label="高" value="HIGH" />
            <el-option label="紧急" value="URGENT" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-select v-model="filters.categoryId" placeholder="分类" @change="fetchTasks" clearable>
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-radio-group v-model="taskType" @change="handleTaskTypeChange">
            <el-radio-button label="all">全部任务</el-radio-button>
            <el-radio-button label="assignee">我的任务</el-radio-button>
            <el-radio-button label="creator">我创建的</el-radio-button>
          </el-radio-group>
        </el-col>
      </el-row>
    </div>

    <!-- 任务列表 -->
    <div class="task-list">
      <el-table
        :data="tasks"
        v-loading="loading"
        @row-click="handleRowClick"
        style="cursor: pointer;"
      >
        <el-table-column prop="title" label="任务标题" min-width="200">
          <template #default="{ row }">
            <div class="task-title">
              <span>{{ row.title }}</span>
              <el-tag v-if="row.category" :color="row.category.color" size="small" style="margin-left: 8px;">
                {{ row.category.name }}
              </el-tag>
            </div>
          </template>
        </el-table-column>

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

        <el-table-column prop="assignee" label="分配给" width="120">
          <template #default="{ row }">
            <span>{{ row.assignee?.username || '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="creator" label="创建者" width="120">
          <template #default="{ row }">
            <span>{{ row.creator?.username || '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="dueDate" label="截止日期" width="120">
          <template #default="{ row }">
            <span :class="{ 'overdue': isOverdue(row.dueDate) }">
              {{ formatDate(row.dueDate) }}
            </span>
          </template>
        </el-table-column>

        <el-table-column prop="progress" label="进度" width="100">
          <template #default="{ row }">
            <el-progress :percentage="row.progress" :stroke-width="6" />
          </template>
        </el-table-column>

        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="text" size="small" @click.stop="editTask(row)">
              编辑
            </el-button>
            <el-button type="text" size="small" @click.stop="viewTask(row.id)">
              查看
            </el-button>
            <el-button 
              type="text" 
              size="small" 
              style="color: #f56c6c;"
              @click.stop="deleteTask(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <!-- 编辑任务对话框 -->
    <TaskEditDialog
      v-model="editDialogVisible"
      :task="currentTask"
      :categories="categories"
      @success="handleEditSuccess"
    />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useTaskStore } from '@/stores/task'
import { categoryApi } from '@/api/category'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import TaskEditDialog from '@/components/TaskEditDialog.vue'

const router = useRouter()
const taskStore = useTaskStore()

const searchKeyword = ref('')
const taskType = ref('all')
const editDialogVisible = ref(false)
const currentTask = ref(null)
const categories = ref([])

const filters = reactive({
  status: '',
  priority: '',
  categoryId: ''
})

const tasks = computed(() => taskStore.tasks)
const loading = computed(() => taskStore.loading)
const pagination = computed(() => taskStore.pagination)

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

const isOverdue = (dueDate) => {
  if (!dueDate) return false
  return new Date(dueDate) < new Date()
}

const fetchTasks = async () => {
  const params = {
    ...filters,
    page: pagination.value.current - 1,
    size: pagination.value.size
  }

  if (taskType.value === 'all') {
    await taskStore.fetchTasks(params)
  } else {
    await taskStore.fetchMyTasks(taskType.value, params)
  }
}

const handleSearch = async () => {
  if (searchKeyword.value.trim()) {
    await taskStore.searchTasks(searchKeyword.value, {
      ...filters,
      page: 0,
      size: pagination.value.size
    })
  } else {
    await fetchTasks()
  }
}

const handleTaskTypeChange = () => {
  pagination.value.current = 1
  fetchTasks()
}

const handleSizeChange = (size) => {
  pagination.value.size = size
  pagination.value.current = 1
  fetchTasks()
}

const handleCurrentChange = (page) => {
  pagination.value.current = page
  fetchTasks()
}

const handleRowClick = (row) => {
  router.push(`/tasks/${row.id}`)
}

const editTask = (task) => {
  currentTask.value = { ...task }
  editDialogVisible.value = true
}

const viewTask = (id) => {
  router.push(`/tasks/${id}`)
}

const deleteTask = async (task) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除任务"${task.title}"吗？`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await taskStore.deleteTask(task.id)
    await fetchTasks()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除任务失败:', error)
    }
  }
}

const handleEditSuccess = () => {
  editDialogVisible.value = false
  fetchTasks()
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
  fetchTasks()
  fetchCategories()
})
</script>

<style scoped>
.tasks-page {
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h1 {
  margin: 0;
  color: #333;
}

.filters {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.task-list {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.task-title {
  display: flex;
  align-items: center;
}

.overdue {
  color: #f56c6c;
  font-weight: bold;
}

.pagination {
  padding: 20px;
  text-align: right;
  border-top: 1px solid #f0f0f0;
}
</style>
