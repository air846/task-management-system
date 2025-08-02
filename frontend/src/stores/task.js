import { defineStore } from 'pinia'
import { ref } from 'vue'
import { taskApi } from '@/api/task'
import { ElMessage } from 'element-plus'

export const useTaskStore = defineStore('task', () => {
  const tasks = ref([])
  const currentTask = ref(null)
  const loading = ref(false)
  const pagination = ref({
    current: 1,
    size: 10,
    total: 0
  })

  // 获取任务列表
  const fetchTasks = async (params = {}) => {
    loading.value = true
    try {
      const response = await taskApi.getTasks({
        page: pagination.value.current - 1,
        size: pagination.value.size,
        ...params
      })
      
      tasks.value = response.data.content
      pagination.value.total = response.data.totalElements
      
      return response.data
    } catch (error) {
      ElMessage.error('获取任务列表失败')
      throw error
    } finally {
      loading.value = false
    }
  }

  // 获取我的任务
  const fetchMyTasks = async (type = 'assignee', params = {}) => {
    loading.value = true
    try {
      const response = await taskApi.getMyTasks({
        type,
        page: pagination.value.current - 1,
        size: pagination.value.size,
        ...params
      })
      
      tasks.value = response.data.content
      pagination.value.total = response.data.totalElements
      
      return response.data
    } catch (error) {
      ElMessage.error('获取我的任务失败')
      throw error
    } finally {
      loading.value = false
    }
  }

  // 获取任务详情
  const fetchTaskById = async (id) => {
    loading.value = true
    try {
      const response = await taskApi.getTaskById(id)
      currentTask.value = response.data
      return response.data
    } catch (error) {
      ElMessage.error('获取任务详情失败')
      throw error
    } finally {
      loading.value = false
    }
  }

  // 创建任务
  const createTask = async (taskData) => {
    try {
      const response = await taskApi.createTask(taskData)
      ElMessage.success('任务创建成功')
      return response.data
    } catch (error) {
      ElMessage.error('任务创建失败')
      throw error
    }
  }

  // 更新任务
  const updateTask = async (id, taskData) => {
    try {
      const response = await taskApi.updateTask(id, taskData)
      ElMessage.success('任务更新成功')
      
      // 更新本地数据
      const index = tasks.value.findIndex(task => task.id === id)
      if (index !== -1) {
        tasks.value[index] = response.data
      }
      
      if (currentTask.value && currentTask.value.id === id) {
        currentTask.value = response.data
      }
      
      return response.data
    } catch (error) {
      ElMessage.error('任务更新失败')
      throw error
    }
  }

  // 删除任务
  const deleteTask = async (id) => {
    try {
      await taskApi.deleteTask(id)
      ElMessage.success('任务删除成功')
      
      // 从本地数据中移除
      const index = tasks.value.findIndex(task => task.id === id)
      if (index !== -1) {
        tasks.value.splice(index, 1)
      }
      
      return true
    } catch (error) {
      ElMessage.error('任务删除失败')
      throw error
    }
  }

  // 搜索任务
  const searchTasks = async (keyword, params = {}) => {
    loading.value = true
    try {
      const response = await taskApi.searchTasks({
        keyword,
        page: pagination.value.current - 1,
        size: pagination.value.size,
        ...params
      })
      
      tasks.value = response.data.content
      pagination.value.total = response.data.totalElements
      
      return response.data
    } catch (error) {
      ElMessage.error('搜索任务失败')
      throw error
    } finally {
      loading.value = false
    }
  }

  // 重置状态
  const resetState = () => {
    tasks.value = []
    currentTask.value = null
    loading.value = false
    pagination.value = {
      current: 1,
      size: 10,
      total: 0
    }
  }

  return {
    tasks,
    currentTask,
    loading,
    pagination,
    fetchTasks,
    fetchMyTasks,
    fetchTaskById,
    createTask,
    updateTask,
    deleteTask,
    searchTasks,
    resetState
  }
})
