<template>
  <div class="create-task-page">
    <div class="page-header">
      <h1>创建任务</h1>
      <el-button @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>

    <div class="task-form-container">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        size="large"
      >
        <el-form-item label="任务标题" prop="title">
          <el-input
            v-model="form.title"
            placeholder="请输入任务标题"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="任务描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="6"
            placeholder="请详细描述任务内容、要求和目标"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="任务状态" prop="status">
              <el-select v-model="form.status" style="width: 100%;">
                <el-option label="待办" value="TODO" />
                <el-option label="进行中" value="IN_PROGRESS" />
                <el-option label="待审核" value="REVIEW" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="优先级" prop="priority">
              <el-select v-model="form.priority" style="width: 100%;">
                <el-option label="低" value="LOW" />
                <el-option label="中" value="MEDIUM" />
                <el-option label="高" value="HIGH" />
                <el-option label="紧急" value="URGENT" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="任务分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 100%;" clearable>
                <el-option
                  v-for="category in categories"
                  :key="category.id"
                  :label="category.name"
                  :value="category.id"
                >
                  <span :style="{ color: category.color }">● </span>
                  {{ category.name }}
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分配给" prop="assigneeId">
              <el-select v-model="form.assigneeId" placeholder="选择分配用户" style="width: 100%;" clearable>
                <el-option
                  v-for="user in users"
                  :key="user.id"
                  :label="user.username"
                  :value="user.id"
                >
                  <div style="display: flex; align-items: center;">
                    <el-avatar :size="24" :src="user.avatarUrl" style="margin-right: 8px;">
                      {{ user.username.charAt(0).toUpperCase() }}
                    </el-avatar>
                    <span>{{ user.username }}</span>
                    <span style="color: #999; margin-left: 8px;">({{ user.email }})</span>
                  </div>
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="截止日期" prop="dueDate">
              <el-date-picker
                v-model="form.dueDate"
                type="datetime"
                placeholder="选择截止日期"
                style="width: 100%;"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DDTHH:mm:ss"
                :disabled-date="disabledDate"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="初始进度" prop="progress">
          <el-slider
            v-model="form.progress"
            :max="100"
            show-input
            :format-tooltip="formatTooltip"
          />
        </el-form-item>

        <el-form-item>
          <div class="form-actions">
            <el-button size="large" @click="$router.back()">
              取消
            </el-button>
            <el-button type="primary" size="large" :loading="loading" @click="handleSubmit">
              创建任务
            </el-button>
          </div>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useTaskStore } from '@/stores/task'
import { categoryApi } from '@/api/category'
import { userApi } from '@/api/user'
import { ArrowLeft } from '@element-plus/icons-vue'

const router = useRouter()
const taskStore = useTaskStore()

const formRef = ref()
const loading = ref(false)
const categories = ref([])
const users = ref([])

const form = reactive({
  title: '',
  description: '',
  status: 'TODO',
  priority: 'MEDIUM',
  categoryId: null,
  assigneeId: null,
  dueDate: null,
  progress: 0
})

const rules = {
  title: [
    { required: true, message: '请输入任务标题', trigger: 'blur' },
    { max: 200, message: '标题长度不能超过200个字符', trigger: 'blur' }
  ],
  description: [
    { max: 2000, message: '描述长度不能超过2000个字符', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择任务状态', trigger: 'change' }
  ],
  priority: [
    { required: true, message: '请选择任务优先级', trigger: 'change' }
  ]
}

const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7 // 不能选择昨天之前的日期
}

const formatTooltip = (val) => {
  return `${val}%`
}

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
    loading.value = true

    await taskStore.createTask(form)
    router.push('/tasks')
  } catch (error) {
    console.error('创建任务失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  try {
    const response = await categoryApi.getActiveCategories()
    categories.value = response.data
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const fetchUsers = async () => {
  try {
    const response = await userApi.getActiveUsers()
    users.value = response.data
  } catch (error) {
    console.error('获取用户列表失败:', error)
  }
}

onMounted(() => {
  fetchCategories()
  fetchUsers()
})
</script>

<style scoped>
.create-task-page {
  max-width: 800px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.page-header h1 {
  margin: 0;
  color: #333;
}

.task-form-container {
  background: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  margin-top: 30px;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  color: #333;
}

:deep(.el-textarea__inner) {
  resize: vertical;
}
</style>
