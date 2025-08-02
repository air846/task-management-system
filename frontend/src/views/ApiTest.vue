<template>
  <div class="api-test-page">
    <div class="page-header">
      <h1>API接口测试</h1>
      <el-button type="primary" @click="runAllTests" :loading="testing">
        <el-icon><VideoPlay /></el-icon>
        运行所有测试
      </el-button>
    </div>

    <div class="test-results">
      <el-card v-for="test in testResults" :key="test.name" class="test-card">
        <template #header>
          <div class="test-header">
            <span>{{ test.name }}</span>
            <el-tag :type="test.status === 'success' ? 'success' : test.status === 'error' ? 'danger' : 'info'">
              {{ test.status === 'success' ? '成功' : test.status === 'error' ? '失败' : '等待' }}
            </el-tag>
          </div>
        </template>
        
        <div class="test-content">
          <p><strong>请求:</strong> {{ test.method }} {{ test.url }}</p>
          <p v-if="test.requestData"><strong>请求数据:</strong></p>
          <pre v-if="test.requestData" class="json-data">{{ JSON.stringify(test.requestData, null, 2) }}</pre>
          
          <p v-if="test.response"><strong>响应:</strong></p>
          <pre v-if="test.response" class="json-data">{{ JSON.stringify(test.response, null, 2) }}</pre>
          
          <p v-if="test.error" class="error-message"><strong>错误:</strong> {{ test.error }}</p>
          <p v-if="test.duration"><strong>耗时:</strong> {{ test.duration }}ms</p>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { authApi } from '@/api/auth'
import { taskApi } from '@/api/task'
import { categoryApi } from '@/api/category'
import { userApi } from '@/api/user'
import { VideoPlay } from '@element-plus/icons-vue'

const testing = ref(false)
const testResults = ref([])

const testCases = [
  {
    name: '健康检查',
    method: 'GET',
    url: '/health/simple',
    test: async () => {
      const response = await fetch('/api/health/simple')
      const data = await response.json()
      return { response: data }
    }
  },
  {
    name: '用户登录测试',
    method: 'POST',
    url: '/auth/login',
    test: async () => {
      const loginData = { username: 'admin', password: 'admin123' }
      const response = await authApi.login(loginData)
      return { requestData: loginData, response: response.data }
    }
  },
  {
    name: '获取分类列表',
    method: 'GET',
    url: '/categories',
    test: async () => {
      const response = await categoryApi.getCategories()
      return { response: response.data }
    }
  },
  {
    name: '获取活跃用户列表',
    method: 'GET',
    url: '/users/active',
    test: async () => {
      const response = await userApi.getActiveUsers()
      return { response: response.data }
    }
  },
  {
    name: '创建测试任务',
    method: 'POST',
    url: '/tasks',
    test: async () => {
      const taskData = {
        title: 'API测试任务',
        description: '这是一个API测试创建的任务',
        status: 'TODO',
        priority: 'MEDIUM',
        progress: 0
      }
      const response = await taskApi.createTask(taskData)
      return { requestData: taskData, response: response.data }
    }
  },
  {
    name: '获取任务列表',
    method: 'GET',
    url: '/tasks',
    test: async () => {
      const response = await taskApi.getTasks({ page: 0, size: 10 })
      return { response: response.data }
    }
  },
  {
    name: '获取我的任务',
    method: 'GET',
    url: '/tasks/my-tasks',
    test: async () => {
      const response = await taskApi.getMyTasks({ type: 'assignee', page: 0, size: 10 })
      return { response: response.data }
    }
  }
]

const runSingleTest = async (testCase) => {
  const startTime = Date.now()
  const result = {
    name: testCase.name,
    method: testCase.method,
    url: testCase.url,
    status: 'pending',
    requestData: null,
    response: null,
    error: null,
    duration: 0
  }

  try {
    const testResult = await testCase.test()
    result.status = 'success'
    result.requestData = testResult.requestData
    result.response = testResult.response
  } catch (error) {
    result.status = 'error'
    result.error = error.response?.data?.message || error.message
    result.response = error.response?.data
  } finally {
    result.duration = Date.now() - startTime
  }

  return result
}

const runAllTests = async () => {
  testing.value = true
  testResults.value = []

  for (const testCase of testCases) {
    const result = await runSingleTest(testCase)
    testResults.value.push(result)
    
    // 添加延迟避免请求过快
    await new Promise(resolve => setTimeout(resolve, 500))
  }

  testing.value = false
}
</script>

<style scoped>
.api-test-page {
  max-width: 1200px;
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

.test-results {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.test-card {
  margin-bottom: 0;
}

.test-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.test-content {
  font-size: 14px;
}

.test-content p {
  margin: 8px 0;
}

.json-data {
  background: #f5f5f5;
  padding: 10px;
  border-radius: 4px;
  font-size: 12px;
  overflow-x: auto;
  max-height: 300px;
  overflow-y: auto;
}

.error-message {
  color: #f56c6c;
}
</style>
