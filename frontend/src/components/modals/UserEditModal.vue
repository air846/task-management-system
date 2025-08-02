<template>
  <div v-if="isVisible" class="modal-overlay" @click="handleOverlayClick">
    <div class="modal-container" @click.stop>
      <div class="modal-header">
        <h2 class="modal-title">编辑用户</h2>
        <button class="close-btn" @click="closeModal">
          <svg class="icon" viewBox="0 0 24 24">
            <path d="M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z"/>
          </svg>
        </button>
      </div>

      <form @submit.prevent="handleSubmit" class="modal-body">
        <!-- 基本信息 -->
        <div class="form-section">
          <h3 class="section-title">基本信息</h3>
          
          <div class="form-row">
            <div class="form-group">
              <label for="username" class="form-label required">用户名</label>
              <input
                id="username"
                v-model="form.username"
                type="text"
                class="form-input"
                :class="{ 'error': errors.username }"
                placeholder="请输入用户名"
                required
              >
              <span v-if="errors.username" class="error-message">{{ errors.username }}</span>
            </div>
            
            <div class="form-group">
              <label for="email" class="form-label required">邮箱</label>
              <input
                id="email"
                v-model="form.email"
                type="email"
                class="form-input"
                :class="{ 'error': errors.email }"
                placeholder="请输入邮箱地址"
                required
              >
              <span v-if="errors.email" class="error-message">{{ errors.email }}</span>
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="firstName" class="form-label required">姓</label>
              <input
                id="firstName"
                v-model="form.firstName"
                type="text"
                class="form-input"
                :class="{ 'error': errors.firstName }"
                placeholder="请输入姓"
                required
              >
              <span v-if="errors.firstName" class="error-message">{{ errors.firstName }}</span>
            </div>
            
            <div class="form-group">
              <label for="lastName" class="form-label required">名</label>
              <input
                id="lastName"
                v-model="form.lastName"
                type="text"
                class="form-input"
                :class="{ 'error': errors.lastName }"
                placeholder="请输入名"
                required
              >
              <span v-if="errors.lastName" class="error-message">{{ errors.lastName }}</span>
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="phone" class="form-label">手机号</label>
              <input
                id="phone"
                v-model="form.phone"
                type="tel"
                class="form-input"
                :class="{ 'error': errors.phone }"
                placeholder="请输入手机号"
              >
              <span v-if="errors.phone" class="error-message">{{ errors.phone }}</span>
            </div>
            
            <div class="form-group">
              <label for="department" class="form-label">部门</label>
              <select
                id="department"
                v-model="form.departmentId"
                class="form-select"
                :class="{ 'error': errors.departmentId }"
              >
                <option value="">请选择部门</option>
                <option
                  v-for="department in departments"
                  :key="department.id"
                  :value="department.id"
                >
                  {{ department.name }}
                </option>
              </select>
              <span v-if="errors.departmentId" class="error-message">{{ errors.departmentId }}</span>
            </div>
          </div>
        </div>

        <!-- 权限设置 -->
        <div class="form-section">
          <h3 class="section-title">权限设置</h3>
          
          <div class="form-row">
            <div class="form-group">
              <label for="role" class="form-label required">角色</label>
              <select
                id="role"
                v-model="form.role"
                class="form-select"
                :class="{ 'error': errors.role }"
                required
              >
                <option value="">请选择角色</option>
                <option value="admin">管理员</option>
                <option value="moderator">协调员</option>
                <option value="user">普通用户</option>
              </select>
              <span v-if="errors.role" class="error-message">{{ errors.role }}</span>
            </div>
            
            <div class="form-group">
              <label for="status" class="form-label required">状态</label>
              <select
                id="status"
                v-model="form.status"
                class="form-select"
                :class="{ 'error': errors.status }"
                required
              >
                <option value="">请选择状态</option>
                <option value="active">激活</option>
                <option value="inactive">停用</option>
                <option value="pending">待激活</option>
              </select>
              <span v-if="errors.status" class="error-message">{{ errors.status }}</span>
            </div>
          </div>
        </div>

        <!-- 密码设置 -->
        <div class="form-section">
          <h3 class="section-title">密码设置</h3>
          
          <div class="form-group">
            <div class="checkbox-group">
              <label class="checkbox-label">
                <input
                  v-model="form.changePassword"
                  type="checkbox"
                  class="checkbox-input"
                >
                <span class="checkbox-custom"></span>
                <span class="checkbox-text">修改密码</span>
              </label>
            </div>
          </div>

          <div v-if="form.changePassword" class="form-row">
            <div class="form-group">
              <label for="password" class="form-label required">新密码</label>
              <input
                id="password"
                v-model="form.password"
                type="password"
                class="form-input"
                :class="{ 'error': errors.password }"
                placeholder="请输入新密码"
                :required="form.changePassword"
              >
              <span v-if="errors.password" class="error-message">{{ errors.password }}</span>
            </div>
            
            <div class="form-group">
              <label for="confirmPassword" class="form-label required">确认密码</label>
              <input
                id="confirmPassword"
                v-model="form.confirmPassword"
                type="password"
                class="form-input"
                :class="{ 'error': errors.confirmPassword }"
                placeholder="请再次输入新密码"
                :required="form.changePassword"
              >
              <span v-if="errors.confirmPassword" class="error-message">{{ errors.confirmPassword }}</span>
            </div>
          </div>
        </div>

        <!-- 个人信息 -->
        <div class="form-section">
          <h3 class="section-title">个人信息</h3>
          
          <div class="form-group">
            <label for="bio" class="form-label">个人简介</label>
            <textarea
              id="bio"
              v-model="form.bio"
              class="form-textarea"
              :class="{ 'error': errors.bio }"
              placeholder="请输入个人简介"
              rows="3"
            ></textarea>
            <span v-if="errors.bio" class="error-message">{{ errors.bio }}</span>
          </div>
        </div>

        <!-- 账户信息 -->
        <div class="form-section">
          <h3 class="section-title">账户信息</h3>
          
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">创建时间:</span>
              <span class="info-value">{{ formatDate(user?.createdAt) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">最后登录:</span>
              <span class="info-value">{{ formatDate(user?.lastLoginAt) || '从未登录' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">登录次数:</span>
              <span class="info-value">{{ user?.loginCount || 0 }} 次</span>
            </div>
            <div class="info-item">
              <span class="info-label">用户ID:</span>
              <span class="info-value">{{ user?.id }}</span>
            </div>
          </div>
        </div>
      </form>

      <div class="modal-footer">
        <button type="button" class="btn btn-secondary" @click="closeModal">
          取消
        </button>
        <button
          type="submit"
          class="btn btn-primary"
          :disabled="isSubmitting"
          @click="handleSubmit"
        >
          <span v-if="isSubmitting" class="loading-spinner"></span>
          {{ isSubmitting ? '保存中...' : '保存更改' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { useNotificationStore } from '@/stores/notification'
import { formatDate } from '@/utils/date'

// Props
const props = defineProps({
  isVisible: {
    type: Boolean,
    default: false
  },
  user: {
    type: Object,
    default: null
  }
})

// Emits
const emit = defineEmits(['close', 'updated'])

// Stores
const userStore = useUserStore()
const notificationStore = useNotificationStore()

// State
const isSubmitting = ref(false)
const departments = ref([
  { id: 1, name: '技术部' },
  { id: 2, name: '产品部' },
  { id: 3, name: '设计部' },
  { id: 4, name: '运营部' },
  { id: 5, name: '市场部' },
  { id: 6, name: '人事部' },
  { id: 7, name: '财务部' }
])

// Form data
const form = reactive({
  username: '',
  email: '',
  firstName: '',
  lastName: '',
  phone: '',
  departmentId: '',
  role: '',
  status: '',
  changePassword: false,
  password: '',
  confirmPassword: '',
  bio: ''
})

// Form errors
const errors = reactive({})

// Computed
const fullName = computed(() => {
  return `${form.firstName} ${form.lastName}`.trim()
})

// Methods
const resetForm = () => {
  if (props.user) {
    Object.assign(form, {
      username: props.user.username || '',
      email: props.user.email || '',
      firstName: props.user.firstName || '',
      lastName: props.user.lastName || '',
      phone: props.user.phone || '',
      departmentId: props.user.departmentId || '',
      role: props.user.role || '',
      status: props.user.status || '',
      changePassword: false,
      password: '',
      confirmPassword: '',
      bio: props.user.bio || ''
    })
  } else {
    Object.assign(form, {
      username: '',
      email: '',
      firstName: '',
      lastName: '',
      phone: '',
      departmentId: '',
      role: '',
      status: '',
      changePassword: false,
      password: '',
      confirmPassword: '',
      bio: ''
    })
  }
  
  Object.keys(errors).forEach(key => {
    delete errors[key]
  })
}

const validateForm = () => {
  const newErrors = {}

  // 用户名验证
  if (!form.username.trim()) {
    newErrors.username = '请输入用户名'
  } else if (form.username.length < 3) {
    newErrors.username = '用户名至少3个字符'
  } else if (!/^[a-zA-Z0-9_]+$/.test(form.username)) {
    newErrors.username = '用户名只能包含字母、数字和下划线'
  }

  // 邮箱验证
  if (!form.email.trim()) {
    newErrors.email = '请输入邮箱地址'
  } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) {
    newErrors.email = '请输入有效的邮箱地址'
  }

  // 姓名验证
  if (!form.firstName.trim()) {
    newErrors.firstName = '请输入姓'
  }
  if (!form.lastName.trim()) {
    newErrors.lastName = '请输入名'
  }

  // 手机号验证
  if (form.phone && !/^1[3-9]\d{9}$/.test(form.phone)) {
    newErrors.phone = '请输入有效的手机号'
  }

  // 角色验证
  if (!form.role) {
    newErrors.role = '请选择角色'
  }

  // 状态验证
  if (!form.status) {
    newErrors.status = '请选择状态'
  }

  // 密码验证（仅在修改密码时）
  if (form.changePassword) {
    if (!form.password) {
      newErrors.password = '请输入新密码'
    } else if (form.password.length < 6) {
      newErrors.password = '密码至少6个字符'
    }

    // 确认密码验证
    if (!form.confirmPassword) {
      newErrors.confirmPassword = '请确认密码'
    } else if (form.password !== form.confirmPassword) {
      newErrors.confirmPassword = '两次输入的密码不一致'
    }
  }

  // 更新错误状态
  Object.keys(errors).forEach(key => {
    delete errors[key]
  })
  Object.assign(errors, newErrors)

  return Object.keys(newErrors).length === 0
}

const handleSubmit = async () => {
  if (!validateForm()) {
    return
  }

  isSubmitting.value = true

  try {
    // 构建更新数据
    const updateData = {
      username: form.username,
      email: form.email,
      firstName: form.firstName,
      lastName: form.lastName,
      fullName: fullName.value,
      phone: form.phone || null,
      departmentId: form.departmentId || null,
      role: form.role,
      status: form.status,
      bio: form.bio || null
    }

    // 如果修改密码，添加密码字段
    if (form.changePassword) {
      updateData.password = form.password
    }

    // 调用 API 更新用户
    const updatedUser = await userStore.updateUser(props.user.id, updateData)

    // 显示成功通知
    notificationStore.addNotification({
      type: 'success',
      title: '更新成功',
      message: `用户 ${fullName.value} 信息已更新`
    })

    // 触发更新事件
    emit('updated', updatedUser)

    // 关闭模态框
    closeModal()
  } catch (error) {
    console.error('更新用户失败:', error)
    notificationStore.addNotification({
      type: 'error',
      title: '更新失败',
      message: error.message || '更新用户信息时发生错误，请重试'
    })
  } finally {
    isSubmitting.value = false
  }
}

const closeModal = () => {
  resetForm()
  emit('close')
}

const handleOverlayClick = (event) => {
  if (event.target === event.currentTarget) {
    closeModal()
  }
}

// Watch for visibility and user changes
watch(() => props.isVisible, (newValue) => {
  if (newValue) {
    resetForm()
  }
})

watch(() => props.user, () => {
  if (props.isVisible) {
    resetForm()
  }
})

// Watch for password change toggle
watch(() => form.changePassword, (newValue) => {
  if (!newValue) {
    form.password = ''
    form.confirmPassword = ''
    delete errors.password
    delete errors.confirmPassword
  }
})

// Lifecycle
onMounted(() => {
  // 加载部门列表
  // departments.value = await departmentStore.getDepartments()
})
</script>

<style scoped>
/* 模态框样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.modal-container {
  background-color: var(--bg-secondary);
  border-radius: 12px;
  box-shadow: var(--shadow-lg);
  width: 100%;
  max-width: 600px;
  max-height: 90vh;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid var(--border-color);
}

.modal-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.close-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: none;
  color: var(--text-tertiary);
  cursor: pointer;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.close-btn:hover {
  background-color: var(--bg-hover);
  color: var(--text-secondary);
}

.close-btn .icon {
  width: 20px;
  height: 20px;
  fill: currentColor;
}

.modal-body {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
}

.form-section {
  margin-bottom: 32px;
}

.form-section:last-child {
  margin-bottom: 0;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 16px 0;
  padding-bottom: 8px;
  border-bottom: 1px solid var(--border-color);
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 16px;
}

.form-group {
  display: flex;
  flex-direction: column;
}

.form-label {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 6px;
}

.form-label.required::after {
  content: ' *';
  color: var(--danger-color);
}

.form-input,
.form-select,
.form-textarea {
  height: 40px;
  padding: 0 12px;
  border: 1px solid var(--border-color);
  border-radius: 6px;
  background-color: var(--bg-color);
  color: var(--text-primary);
  font-size: 14px;
  transition: all 0.2s ease;
}

.form-textarea {
  height: auto;
  padding: 12px;
  resize: vertical;
  min-height: 80px;
}

.form-input:focus,
.form-select:focus,
.form-textarea:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px var(--primary-color-alpha);
}

.form-input.error,
.form-select.error,
.form-textarea.error {
  border-color: var(--danger-color);
}

.error-message {
  font-size: 12px;
  color: var(--danger-color);
  margin-top: 4px;
}

.checkbox-group {
  margin-bottom: 16px;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 14px;
  color: var(--text-primary);
}

.checkbox-input {
  display: none;
}

.checkbox-custom {
  width: 16px;
  height: 16px;
  border: 2px solid var(--border-color);
  border-radius: 3px;
  background-color: var(--bg-color);
  transition: all 0.2s ease;
  position: relative;
  flex-shrink: 0;
}

.checkbox-input:checked + .checkbox-custom {
  background-color: var(--primary-color);
  border-color: var(--primary-color);
}

.checkbox-input:checked + .checkbox-custom::after {
  content: '';
  position: absolute;
  left: 2px;
  top: -1px;
  width: 8px;
  height: 12px;
  border: solid white;
  border-width: 0 2px 2px 0;
  transform: rotate(45deg);
}

.checkbox-text {
  flex: 1;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  font-weight: 500;
  color: var(--text-secondary);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.info-value {
  font-size: 14px;
  color: var(--text-primary);
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 20px 24px;
  border-top: 1px solid var(--border-color);
  background-color: var(--bg-tertiary);
}

.btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 40px;
  padding: 0 20px;
  border: 1px solid transparent;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  text-decoration: none;
  white-space: nowrap;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-primary {
  background-color: var(--primary-color);
  color: white;
  border-color: var(--primary-color);
}

.btn-primary:hover:not(:disabled) {
  background-color: var(--primary-color-hover);
  border-color: var(--primary-color-hover);
}

.btn-secondary {
  background-color: var(--bg-secondary);
  color: var(--text-secondary);
  border-color: var(--border-color);
}

.btn-secondary:hover {
  background-color: var(--bg-hover);
  color: var(--text-primary);
  border-color: var(--primary-color);
}

.loading-spinner {
  width: 16px;
  height: 16px;
  border: 2px solid transparent;
  border-top: 2px solid currentColor;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .modal-overlay {
    padding: 10px;
  }
  
  .modal-container {
    max-height: 95vh;
  }
  
  .modal-header,
  .modal-footer {
    padding: 16px 20px;
  }
  
  .modal-body {
    padding: 20px;
  }
  
  .form-row {
    grid-template-columns: 1fr;
    gap: 12px;
  }
  
  .info-grid {
    grid-template-columns: 1fr;
    gap: 12px;
  }
  
  .modal-footer {
    flex-direction: column-reverse;
  }
  
  .btn {
    width: 100%;
    justify-content: center;
  }
}

/* 深色模式 */
@media (prefers-color-scheme: dark) {
  .modal-overlay {
    background-color: rgba(0, 0, 0, 0.7);
  }
}

/* 减少动画 */
@media (prefers-reduced-motion: reduce) {
  * {
    animation-duration: 0.01ms !important;
    animation-iteration-count: 1 !important;
    transition-duration: 0.01ms !important;
  }
  
  .loading-spinner {
    animation: none;
  }
}
</style>