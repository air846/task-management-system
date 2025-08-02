<template>
  <div class="profile-page">
    <div class="page-header">
      <h1>个人资料</h1>
    </div>

    <el-row :gutter="20">
      <!-- 基本信息 -->
      <el-col :span="16">
        <div class="profile-card">
          <h2>基本信息</h2>
          <el-form
            ref="profileFormRef"
            :model="profileForm"
            :rules="profileRules"
            label-width="100px"
            size="large"
          >
            <el-form-item label="头像">
              <div class="avatar-section">
                <el-avatar :size="80" :src="profileForm.avatarUrl">
                  {{ user?.username?.charAt(0).toUpperCase() }}
                </el-avatar>
                <div class="avatar-actions">
                  <el-button size="small" @click="uploadAvatar">更换头像</el-button>
                  <p class="avatar-tip">支持 JPG、PNG 格式，文件大小不超过 2MB</p>
                </div>
              </div>
            </el-form-item>

            <el-form-item label="用户名" prop="username">
              <el-input v-model="profileForm.username" disabled />
              <div class="form-tip">用户名不可修改</div>
            </el-form-item>

            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" />
            </el-form-item>

            <el-form-item label="角色">
              <el-tag :type="getRoleType(user?.role)">
                {{ getRoleText(user?.role) }}
              </el-tag>
            </el-form-item>

            <el-form-item>
              <el-button type="primary" :loading="updateLoading" @click="updateProfile">
                保存修改
              </el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 修改密码 -->
        <div class="profile-card">
          <h2>修改密码</h2>
          <el-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordRules"
            label-width="100px"
            size="large"
          >
            <el-form-item label="当前密码" prop="currentPassword">
              <el-input
                v-model="passwordForm.currentPassword"
                type="password"
                placeholder="请输入当前密码"
                show-password
              />
            </el-form-item>

            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="passwordForm.newPassword"
                type="password"
                placeholder="请输入新密码"
                show-password
              />
            </el-form-item>

            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                v-model="passwordForm.confirmPassword"
                type="password"
                placeholder="请再次输入新密码"
                show-password
              />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" :loading="passwordLoading" @click="updatePassword">
                修改密码
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>

      <!-- 统计信息 -->
      <el-col :span="8">
        <div class="stats-card">
          <h2>我的统计</h2>
          <div class="stats-list">
            <div class="stat-item">
              <div class="stat-icon todo">
                <el-icon><Clock /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ userStats.todoTasks || 0 }}</div>
                <div class="stat-label">待办任务</div>
              </div>
            </div>

            <div class="stat-item">
              <div class="stat-icon progress">
                <el-icon><Loading /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ userStats.inProgressTasks || 0 }}</div>
                <div class="stat-label">进行中</div>
              </div>
            </div>

            <div class="stat-item">
              <div class="stat-icon completed">
                <el-icon><Check /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ userStats.completedTasks || 0 }}</div>
                <div class="stat-label">已完成</div>
              </div>
            </div>

            <div class="stat-item">
              <div class="stat-icon total">
                <el-icon><List /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ userStats.totalTasks || 0 }}</div>
                <div class="stat-label">总任务数</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 账户信息 -->
        <div class="account-card">
          <h2>账户信息</h2>
          <div class="account-info">
            <div class="info-item">
              <span class="label">注册时间：</span>
              <span>{{ formatDate(user?.createdAt) }}</span>
            </div>
            <div class="info-item">
              <span class="label">最后更新：</span>
              <span>{{ formatDate(user?.updatedAt) }}</span>
            </div>
            <div class="info-item">
              <span class="label">账户状态：</span>
              <el-tag :type="user?.isActive ? 'success' : 'danger'">
                {{ user?.isActive ? '正常' : '已禁用' }}
              </el-tag>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { userApi } from '@/api/user'
import { ElMessage } from 'element-plus'
import {
  Clock,
  Loading,
  Check,
  List
} from '@element-plus/icons-vue'

const authStore = useAuthStore()

const profileFormRef = ref()
const passwordFormRef = ref()
const updateLoading = ref(false)
const passwordLoading = ref(false)
const userStats = ref({})

const user = computed(() => authStore.user)

const profileForm = reactive({
  username: '',
  email: '',
  avatarUrl: ''
})

const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const profileRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const passwordRules = {
  currentPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const getRoleType = (role) => {
  const types = {
    'ADMIN': 'danger',
    'MANAGER': 'warning',
    'USER': 'info'
  }
  return types[role] || 'info'
}

const getRoleText = (role) => {
  const texts = {
    'ADMIN': '管理员',
    'MANAGER': '项目经理',
    'USER': '普通用户'
  }
  return texts[role] || role
}

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString()
}

const initProfileForm = () => {
  if (user.value) {
    Object.assign(profileForm, {
      username: user.value.username,
      email: user.value.email,
      avatarUrl: user.value.avatarUrl || ''
    })
  }
}

const uploadAvatar = () => {
  ElMessage.info('头像上传功能开发中...')
}

const updateProfile = async () => {
  if (!profileFormRef.value) return

  try {
    await profileFormRef.value.validate()
    updateLoading.value = true

    await userApi.updateUser(user.value.id, {
      email: profileForm.email,
      avatarUrl: profileForm.avatarUrl
    })

    // 更新本地用户信息
    authStore.updateUser({
      email: profileForm.email,
      avatarUrl: profileForm.avatarUrl
    })

    ElMessage.success('个人信息更新成功')
  } catch (error) {
    console.error('更新个人信息失败:', error)
    ElMessage.error('更新个人信息失败')
  } finally {
    updateLoading.value = false
  }
}

const updatePassword = async () => {
  if (!passwordFormRef.value) return

  try {
    await passwordFormRef.value.validate()
    passwordLoading.value = true

    // TODO: 实现修改密码API
    ElMessage.info('修改密码功能需要后端支持')
    
    // 重置表单
    Object.assign(passwordForm, {
      currentPassword: '',
      newPassword: '',
      confirmPassword: ''
    })
    passwordFormRef.value.clearValidate()
  } catch (error) {
    console.error('修改密码失败:', error)
    ElMessage.error('修改密码失败')
  } finally {
    passwordLoading.value = false
  }
}

const fetchUserStats = async () => {
  try {
    // TODO: 实现用户统计API
    userStats.value = {
      todoTasks: 5,
      inProgressTasks: 3,
      completedTasks: 12,
      totalTasks: 20
    }
  } catch (error) {
    console.error('获取用户统计失败:', error)
  }
}

onMounted(() => {
  initProfileForm()
  fetchUserStats()
})
</script>

<style scoped>
.profile-page {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h1 {
  margin: 0;
  color: #333;
}

.profile-card,
.stats-card,
.account-card {
  background: white;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.profile-card h2,
.stats-card h2,
.account-card h2 {
  margin: 0 0 20px 0;
  color: #333;
  font-size: 18px;
  font-weight: 500;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 20px;
}

.avatar-actions p {
  margin: 8px 0 0 0;
  font-size: 12px;
  color: #999;
}

.form-tip {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.stats-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.stat-item {
  display: flex;
  align-items: center;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
}

.stat-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  font-size: 18px;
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

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.account-info {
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
</style>
