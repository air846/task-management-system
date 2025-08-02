import request from './request'

export const userApi = {
  // 获取用户列表
  getUsers: (params) => {
    return request.get('/users', { params })
  },

  // 获取活跃用户
  getActiveUsers: () => {
    return request.get('/users/active')
  },

  // 获取用户详情
  getUserById: (id) => {
    return request.get(`/users/${id}`)
  },

  // 更新用户信息
  updateUser: (id, data) => {
    return request.put(`/users/${id}`, data)
  },

  // 删除用户
  deleteUser: (id) => {
    return request.delete(`/users/${id}`)
  },

  // 搜索用户
  searchUsers: (params) => {
    return request.get('/users/search', { params })
  }
}
