<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import type { Memo, MemoDTO } from '../types/memo'

interface Props {
  memo?: Memo | null
}

interface Emits {
  (e: 'submit', data: MemoDTO): void
  (e: 'close'): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()

const title = ref('')
const content = ref('')
const color = ref('#667eea')

const colors = [
  '#667eea', // 紫色
  '#fb7185', // 珊瑚红
  '#4ade80', // 薄荷绿
  '#fbbf24', // 琥珀黄
  '#38bdf8', // 天空蓝
  '#a78bfa', // 淡紫
  '#f472b6', // 粉色
  '#22d3ee', // 青色
]

const isEdit = computed(() => !!props.memo)
const isValid = computed(() => title.value.trim().length > 0)

const handleSubmit = () => {
  if (!isValid.value) return
  
  emit('submit', {
    title: title.value.trim(),
    content: content.value.trim(),
    color: color.value
  })
}

const handleOverlayClick = (e: MouseEvent) => {
  if (e.target === e.currentTarget) {
    emit('close')
  }
}

onMounted(() => {
  if (props.memo) {
    title.value = props.memo.title
    content.value = props.memo.content || ''
    color.value = props.memo.color || '#667eea'
  }
})
</script>

<template>
  <div class="modal-overlay" @click="handleOverlayClick">
    <div class="modal-content">
      <div class="modal-header">
        <h2>{{ isEdit ? '编辑备忘录' : '新建备忘录' }}</h2>
        <button class="close-btn" @click="emit('close')">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M18 6L6 18M6 6l12 12" />
          </svg>
        </button>
      </div>
      
      <form @submit.prevent="handleSubmit" class="modal-form">
        <div class="form-group">
          <label for="title">标题 <span class="required">*</span></label>
          <input
            id="title"
            v-model="title"
            type="text"
            placeholder="输入备忘录标题..."
            maxlength="200"
            autofocus
          />
          <span class="char-count">{{ title.length }}/200</span>
        </div>
        
        <div class="form-group">
          <label for="content">内容</label>
          <textarea
            id="content"
            v-model="content"
            placeholder="输入备忘录内容..."
            rows="5"
          ></textarea>
        </div>
        
        <div class="form-group">
          <label>标签颜色</label>
          <div class="color-picker">
            <button
              v-for="c in colors"
              :key="c"
              type="button"
              class="color-option"
              :class="{ active: color === c }"
              :style="{ backgroundColor: c }"
              @click="color = c"
            >
              <svg v-if="color === c" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3">
                <path d="M5 13l4 4L19 7" />
              </svg>
            </button>
          </div>
        </div>
        
        <div class="form-actions">
          <button type="button" class="btn-cancel" @click="emit('close')">
            取消
          </button>
          <button type="submit" class="btn-submit" :disabled="!isValid">
            {{ isEdit ? '保存修改' : '创建备忘' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<style scoped>
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.7);
  backdrop-filter: blur(8px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1rem;
  z-index: 1000;
  animation: fadeIn 0.2s ease;
}

.modal-content {
  width: 100%;
  max-width: 520px;
  background: var(--bg-secondary);
  border-radius: var(--radius-xl);
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-lg);
  animation: scaleIn 0.3s ease;
  overflow: hidden;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem 1.5rem 0;
}

.modal-header h2 {
  font-size: 1.375rem;
  font-weight: 600;
  background: var(--primary-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.close-btn {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-sm);
  background: transparent;
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-btn:hover {
  background: var(--bg-card);
  color: var(--text-primary);
}

.close-btn svg {
  width: 20px;
  height: 20px;
}

.modal-form {
  padding: 1.5rem;
}

.form-group {
  margin-bottom: 1.25rem;
  position: relative;
}

.form-group label {
  display: block;
  font-size: 0.875rem;
  font-weight: 500;
  color: var(--text-secondary);
  margin-bottom: 0.5rem;
}

.required {
  color: var(--accent-coral);
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 0.875rem 1rem;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  color: var(--text-primary);
  font-size: 1rem;
  transition: all var(--transition-fast);
}

.form-group input::placeholder,
.form-group textarea::placeholder {
  color: var(--text-muted);
}

.form-group input:focus,
.form-group textarea:focus {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.2);
}

.form-group textarea {
  resize: vertical;
  min-height: 120px;
}

.char-count {
  position: absolute;
  right: 0.75rem;
  bottom: 0.625rem;
  font-size: 0.75rem;
  color: var(--text-muted);
}

.color-picker {
  display: flex;
  gap: 0.75rem;
  flex-wrap: wrap;
}

.color-option {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 3px solid transparent;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all var(--transition-fast);
}

.color-option:hover {
  transform: scale(1.15);
}

.color-option.active {
  border-color: var(--text-primary);
  transform: scale(1.15);
}

.color-option svg {
  width: 18px;
  height: 18px;
  color: white;
}

.form-actions {
  display: flex;
  gap: 1rem;
  margin-top: 1.5rem;
  padding-top: 1.5rem;
  border-top: 1px solid var(--border-color);
}

.btn-cancel,
.btn-submit {
  flex: 1;
  padding: 0.875rem 1.5rem;
  font-size: 1rem;
  font-weight: 500;
  border-radius: var(--radius-md);
}

.btn-cancel {
  background: var(--bg-card);
  color: var(--text-secondary);
  border: 1px solid var(--border-color);
}

.btn-cancel:hover {
  background: var(--bg-card-hover);
  color: var(--text-primary);
}

.btn-submit {
  background: var(--primary-gradient);
  color: white;
  box-shadow: var(--shadow-sm), var(--shadow-glow);
}

.btn-submit:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md), 0 0 30px rgba(102, 126, 234, 0.4);
}

.btn-submit:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

@media (max-width: 480px) {
  .modal-content {
    max-height: 90vh;
    overflow-y: auto;
  }

  .form-actions {
    flex-direction: column;
  }
}
</style>
