import request from './request'

export const categoryApi = {
  // 获取所有分类
  getCategories: () => {
    return request.get('/categories')
  },

  // 获取活跃分类
  getActiveCategories: () => {
    return request.get('/categories/active')
  },

  // 获取分类详情
  getCategoryById: (id) => {
    return request.get(`/categories/${id}`)
  },

  // 创建分类
  createCategory: (data) => {
    return request.post('/categories', data)
  },

  // 更新分类
  updateCategory: (id, data) => {
    return request.put(`/categories/${id}`, data)
  },

  // 删除分类
  deleteCategory: (id) => {
    return request.delete(`/categories/${id}`)
  },

  // 搜索分类
  searchCategories: (params) => {
    return request.get('/categories/search', { params })
  }
}
