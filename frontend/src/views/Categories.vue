<template>
  <div class="categories-page">
    <div class="page-header">
      <h1>分类管理</h1>
      <el-button type="primary" @click="createCategory">
        <el-icon><Plus /></el-icon>
        创建分类
      </el-button>
    </div>

    <!-- 分类列表 -->
    <div class="categories-grid">
      <div
        v-for="category in categories"
        :key="category.id"
        class="category-card"
        :style="{ borderLeftColor: category.color }"
      >
        <div class="category-header">
          <div class="category-info">
            <div class="category-color" :style="{ backgroundColor: category.color }"></div>
            <div class="category-details">
              <h3>{{ category.name }}</h3>
              <p>{{ category.description || '暂无描述' }}</p>
            </div>
          </div>
          <div class="category-actions">
            <el-dropdown @command="(command) => handleCommand(command, category)">
              <el-button type="text">
                <el-icon><MoreFilled /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="edit">编辑</el-dropdown-item>
                  <el-dropdown-item command="delete" style="color: #f56c6c;">删除</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
        
        <div class="category-stats">
          <div class="stat-item">
            <span class="stat-label">任务数量</span>
            <span class="stat-value">{{ category.taskCount || 0 }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">状态</span>
            <el-tag :type="category.isActive ? 'success' : 'danger'" size="small">
              {{ category.isActive ? '启用' : '禁用' }}
            </el-tag>
          </div>
        </div>
        
        <div class="category-footer">
          <span class="create-time">创建于 {{ formatDate(category.createdAt) }}</span>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="categories.length === 0" class="empty-state">
        <el-empty description="暂无分类">
          <el-button type="primary" @click="createCategory">创建第一个分类</el-button>
        </el-empty>
      </div>
    </div>

    <!-- 创建/编辑分类对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑分类' : '创建分类'"
      width="500px"
      @close="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="80px"
      >
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>

        <el-form-item label="分类描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入分类描述（可选）"
          />
        </el-form-item>

        <el-form-item label="分类颜色" prop="color">
          <div class="color-picker-container">
            <el-color-picker v-model="form.color" />
            <span class="color-preview" :style="{ backgroundColor: form.color }">
              {{ form.color }}
            </span>
          </div>
        </el-form-item>

        <el-form-item label="状态" prop="isActive">
          <el-switch
            v-model="form.isActive"
            active-text="启用"
            inactive-text="禁用"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="loading" @click="handleSubmit">
            {{ isEdit ? '更新' : '创建' }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { categoryApi } from '@/api/category'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, MoreFilled } from '@element-plus/icons-vue'

const categories = ref([])
const dialogVisible = ref(false)
const loading = ref(false)
const formRef = ref()
const currentCategory = ref(null)

const isEdit = computed(() => !!currentCategory.value)

const form = reactive({
  name: '',
  description: '',
  color: '#409EFF',
  isActive: true
})

const rules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { max: 100, message: '分类名称长度不能超过100个字符', trigger: 'blur' }
  ],
  description: [
    { max: 500, message: '分类描述长度不能超过500个字符', trigger: 'blur' }
  ],
  color: [
    { required: true, message: '请选择分类颜色', trigger: 'change' }
  ]
}

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleDateString()
}

const fetchCategories = async () => {
  try {
    const response = await categoryApi.getCategories()
    categories.value = response.data
  } catch (error) {
    console.error('获取分类列表失败:', error)
    ElMessage.error('获取分类列表失败')
  }
}

const createCategory = () => {
  currentCategory.value = null
  resetForm()
  dialogVisible.value = true
}

const editCategory = (category) => {
  currentCategory.value = category
  Object.assign(form, {
    name: category.name,
    description: category.description || '',
    color: category.color,
    isActive: category.isActive
  })
  dialogVisible.value = true
}

const deleteCategory = async (category) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除分类"${category.name}"吗？删除后该分类下的任务将不再关联此分类。`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await categoryApi.deleteCategory(category.id)
    ElMessage.success('分类删除成功')
    await fetchCategories()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除分类失败:', error)
      ElMessage.error('删除分类失败')
    }
  }
}

const handleCommand = (command, category) => {
  switch (command) {
    case 'edit':
      editCategory(category)
      break
    case 'delete':
      deleteCategory(category)
      break
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
    loading.value = true

    if (isEdit.value) {
      await categoryApi.updateCategory(currentCategory.value.id, form)
      ElMessage.success('分类更新成功')
    } else {
      await categoryApi.createCategory(form)
      ElMessage.success('分类创建成功')
    }

    dialogVisible.value = false
    await fetchCategories()
  } catch (error) {
    console.error('保存分类失败:', error)
    ElMessage.error('保存分类失败')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  Object.assign(form, {
    name: '',
    description: '',
    color: '#409EFF',
    isActive: true
  })
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

onMounted(() => {
  fetchCategories()
})
</script>

<style scoped>
.categories-page {
  max-width: 1200px;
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

.categories-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.category-card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  border-left: 4px solid;
  padding: 20px;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.category-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.category-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
}

.category-info {
  display: flex;
  align-items: flex-start;
  flex: 1;
}

.category-color {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  margin-right: 12px;
  margin-top: 4px;
  flex-shrink: 0;
}

.category-details h3 {
  margin: 0 0 5px 0;
  color: #333;
  font-size: 16px;
  font-weight: 500;
}

.category-details p {
  margin: 0;
  color: #666;
  font-size: 14px;
  line-height: 1.4;
}

.category-stats {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
  padding: 10px 0;
  border-top: 1px solid #f0f0f0;
  border-bottom: 1px solid #f0f0f0;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-label {
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 16px;
  font-weight: 500;
  color: #333;
}

.category-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.create-time {
  font-size: 12px;
  color: #999;
}

.empty-state {
  grid-column: 1 / -1;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 300px;
}

.color-picker-container {
  display: flex;
  align-items: center;
  gap: 10px;
}

.color-preview {
  padding: 4px 8px;
  border-radius: 4px;
  color: white;
  font-size: 12px;
  font-weight: 500;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.3);
}

.dialog-footer {
  text-align: right;
}

@media (max-width: 768px) {
  .categories-grid {
    grid-template-columns: 1fr;
  }
  
  .category-card {
    margin-bottom: 15px;
  }
}
</style>
