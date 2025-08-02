import request from './request'

export const taskApi = {
  // 获取任务列表
  getTasks: (params) => {
    return request.get('/tasks', { params })
  },

  // 获取我的任务
  getMyTasks: (params) => {
    return request.get('/tasks/my-tasks', { params })
  },

  // 获取任务详情
  getTaskById: (id) => {
    return request.get(`/tasks/${id}`)
  },

  // 创建任务
  createTask: (data) => {
    return request.post('/tasks', data)
  },

  // 更新任务
  updateTask: (id, data) => {
    return request.put(`/tasks/${id}`, data)
  },

  // 删除任务
  deleteTask: (id) => {
    return request.delete(`/tasks/${id}`)
  },

  // 搜索任务
  searchTasks: (params) => {
    return request.get('/tasks/search', { params })
  },

  // 获取即将到期的任务
  getTasksDueSoon: () => {
    return request.get('/tasks/due-soon')
  },

  // 获取已过期的任务
  getOverdueTasks: () => {
    return request.get('/tasks/overdue')
  }
}
