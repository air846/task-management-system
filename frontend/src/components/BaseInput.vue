<template>
  <div class="input-wrapper" :class="wrapperClasses">
    <!-- 标签 -->
    <label v-if="label" :for="inputId" class="input-label">
      {{ label }}
      <span v-if="required" class="text-red-500">*</span>
    </label>
    
    <!-- 输入框容器 -->
    <div class="input-container" :class="containerClasses">
      <!-- 前缀图标 -->
      <span v-if="prefixIcon" class="input-prefix">
        <component :is="prefixIcon" />
      </span>
      
      <!-- 输入框 -->
      <input
        :id="inputId"
        ref="inputRef"
        :type="type"
        :value="modelValue"
        :placeholder="placeholder"
        :disabled="disabled"
        :readonly="readonly"
        :maxlength="maxlength"
        :minlength="minlength"
        :max="max"
        :min="min"
        :step="step"
        :autocomplete="autocomplete"
        :class="inputClasses"
        @input="handleInput"
        @change="handleChange"
        @focus="handleFocus"
        @blur="handleBlur"
        @keydown="handleKeydown"
        @keyup="handleKeyup"
        @keypress="handleKeypress"
      />
      
      <!-- 后缀图标 -->
      <span v-if="suffixIcon || showClearButton" class="input-suffix">
        <!-- 清除按钮 -->
        <button
          v-if="showClearButton"
          type="button"
          class="input-clear"
          @click="handleClear"
        >
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
            <path d="M18 6L6 18M6 6l12 12" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </button>
        
        <!-- 后缀图标 -->
        <component v-if="suffixIcon" :is="suffixIcon" />
      </span>
    </div>
    
    <!-- 帮助文本 -->
    <div v-if="helpText || errorMessage" class="input-help">
      <span v-if="errorMessage" class="input-error">{{ errorMessage }}</span>
      <span v-else-if="helpText" class="input-help-text">{{ helpText }}</span>
    </div>
    
    <!-- 字符计数 -->
    <div v-if="showCount && maxlength" class="input-count">
      {{ currentLength }}/{{ maxlength }}
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, nextTick, watch } from 'vue'
import { generateId } from '../utils'

// 定义属性
interface Props {
  modelValue?: string | number
  type?: 'text' | 'password' | 'email' | 'number' | 'tel' | 'url' | 'search'
  label?: string
  placeholder?: string
  disabled?: boolean
  readonly?: boolean
  required?: boolean
  size?: 'small' | 'medium' | 'large'
  maxlength?: number
  minlength?: number
  max?: number | string
  min?: number | string
  step?: number | string
  autocomplete?: string
  prefixIcon?: any
  suffixIcon?: any
  clearable?: boolean
  showCount?: boolean
  helpText?: string
  errorMessage?: string
  validateStatus?: 'success' | 'warning' | 'error'
}

const props = withDefaults(defineProps<Props>(), {
  type: 'text',
  disabled: false,
  readonly: false,
  required: false,
  size: 'medium',
  clearable: false,
  showCount: false,
  autocomplete: 'off'
})

// 定义事件
const emit = defineEmits<{
  'update:modelValue': [value: string | number]
  input: [event: Event]
  change: [event: Event]
  focus: [event: FocusEvent]
  blur: [event: FocusEvent]
  clear: []
  keydown: [event: KeyboardEvent]
  keyup: [event: KeyboardEvent]
  keypress: [event: KeyboardEvent]
}>

// 响应式数据
const inputRef = ref<HTMLInputElement>()
const focused = ref(false)
const inputId = generateId('input')

// 计算属性
const currentLength = computed(() => {
  return String(props.modelValue || '').length
})

const showClearButton = computed(() => {
  return props.clearable && !props.disabled && !props.readonly && props.modelValue
})

const wrapperClasses = computed(() => {
  const classes = ['input-wrapper']
  classes.push(`input-wrapper-${props.size}`)
  if (props.disabled) classes.push('input-wrapper-disabled')
  return classes
})

const containerClasses = computed(() => {
  const classes = ['input-container']
  classes.push(`input-container-${props.size}`)
  
  if (focused.value) classes.push('input-container-focused')
  if (props.disabled) classes.push('input-container-disabled')
  if (props.readonly) classes.push('input-container-readonly')
  if (props.errorMessage) classes.push('input-container-error')
  if (props.validateStatus === 'success') classes.push('input-container-success')
  if (props.validateStatus === 'warning') classes.push('input-container-warning')
  
  return classes
})

const inputClasses = computed(() => {
  const classes = ['input']
  classes.push(`input-${props.size}`)
  return classes
})

// 事件处理
const handleInput = (event: Event) => {
  const target = event.target as HTMLInputElement
  let value: string | number = target.value
  
  if (props.type === 'number') {
    value = target.valueAsNumber || 0
  }
  
  emit('update:modelValue', value)
  emit('input', event)
}

const handleChange = (event: Event) => {
  emit('change', event)
}

const handleFocus = (event: FocusEvent) => {
  focused.value = true
  emit('focus', event)
}

const handleBlur = (event: FocusEvent) => {
  focused.value = false
  emit('blur', event)
}

const handleClear = () => {
  emit('update:modelValue', '')
  emit('clear')
  nextTick(() => {
    inputRef.value?.focus()
  })
}

const handleKeydown = (event: KeyboardEvent) => {
  emit('keydown', event)
}

const handleKeyup = (event: KeyboardEvent) => {
  emit('keyup', event)
}

const handleKeypress = (event: KeyboardEvent) => {
  emit('keypress', event)
}

// 暴露方法
const focus = () => {
  inputRef.value?.focus()
}

const blur = () => {
  inputRef.value?.blur()
}

const select = () => {
  inputRef.value?.select()
}

defineExpose({
  focus,
  blur,
  select,
  inputRef
})
</script>

<style scoped>
/* 输入框包装器 */
.input-wrapper {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

/* 标签样式 */
.input-label {
  font-size: 0.875rem;
  font-weight: 500;
  color: #374151;
  margin-bottom: 0.25rem;
}

/* 输入框容器 */
.input-container {
  position: relative;
  display: flex;
  align-items: center;
  border: 1px solid #d1d5db;
  border-radius: 0.375rem;
  background-color: white;
  transition: all 0.2s ease-in-out;
}

.input-container:hover:not(.input-container-disabled) {
  border-color: #9ca3af;
}

.input-container-focused {
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.input-container-disabled {
  background-color: #f9fafb;
  border-color: #e5e7eb;
  cursor: not-allowed;
}

.input-container-readonly {
  background-color: #f9fafb;
  border-color: #e5e7eb;
}

.input-container-error {
  border-color: #ef4444;
}

.input-container-error.input-container-focused {
  box-shadow: 0 0 0 3px rgba(239, 68, 68, 0.1);
}

.input-container-success {
  border-color: #10b981;
}

.input-container-success.input-container-focused {
  box-shadow: 0 0 0 3px rgba(16, 185, 129, 0.1);
}

.input-container-warning {
  border-color: #f59e0b;
}

.input-container-warning.input-container-focused {
  box-shadow: 0 0 0 3px rgba(245, 158, 11, 0.1);
}

/* 输入框尺寸 */
.input-container-small {
  padding: 0.25rem 0.5rem;
}

.input-container-medium {
  padding: 0.5rem 0.75rem;
}

.input-container-large {
  padding: 0.75rem 1rem;
}

/* 输入框样式 */
.input {
  flex: 1;
  border: none;
  outline: none;
  background: transparent;
  font-size: 0.875rem;
  color: #111827;
}

.input::placeholder {
  color: #9ca3af;
}

.input:disabled {
  cursor: not-allowed;
  color: #6b7280;
}

.input-small {
  font-size: 0.75rem;
}

.input-medium {
  font-size: 0.875rem;
}

.input-large {
  font-size: 1rem;
}

/* 前缀和后缀 */
.input-prefix,
.input-suffix {
  display: flex;
  align-items: center;
  color: #6b7280;
}

.input-prefix {
  margin-right: 0.5rem;
}

.input-suffix {
  margin-left: 0.5rem;
  gap: 0.25rem;
}

/* 清除按钮 */
.input-clear {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0.125rem;
  border: none;
  background: transparent;
  color: #6b7280;
  cursor: pointer;
  border-radius: 0.25rem;
  transition: all 0.2s ease-in-out;
}

.input-clear:hover {
  color: #374151;
  background-color: #f3f4f6;
}

/* 帮助文本 */
.input-help {
  font-size: 0.75rem;
  line-height: 1rem;
}

.input-error {
  color: #ef4444;
}

.input-help-text {
  color: #6b7280;
}

/* 字符计数 */
.input-count {
  font-size: 0.75rem;
  color: #6b7280;
  text-align: right;
}

/* 禁用状态 */
.input-wrapper-disabled {
  opacity: 0.6;
}
</style>