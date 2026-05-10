<script setup lang="ts">
import type { Memo } from '../types/memo'

interface Props {
  memo: Memo
}

interface Emits {
  (e: 'edit', memo: Memo): void
  (e: 'delete', id: number): void
  (e: 'toggle', id: number): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()

const formatDate = (dateStr: string) => {
  const date = new Date(dateStr)
  return new Intl.DateTimeFormat('zh-CN', {
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  }).format(date)
}

const handleDelete = () => {
  if (confirm('确定要删除这条备忘录吗？')) {
    emit('delete', props.memo.id)
  }
}
</script>

<template>
  <article 
    class="memo-card"
    :class="{ completed: memo.completed }"
    :style="{ '--card-accent': memo.color }"
  >
    <div class="card-accent"></div>
    
    <div class="card-header">
      <button 
        class="checkbox" 
        :class="{ checked: memo.completed }"
        @click="emit('toggle', memo.id)"
        :title="memo.completed ? '标记为未完成' : '标记为完成'"
      >
        <svg v-if="memo.completed" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3">
          <path d="M5 13l4 4L19 7" />
        </svg>
      </button>
      
      <div class="card-actions">
        <button class="action-btn edit" @click="emit('edit', memo)" title="编辑">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M11 4H4a2 2 0 00-2 2v14a2 2 0 002 2h14a2 2 0 002-2v-7" />
            <path d="M18.5 2.5a2.121 2.121 0 013 3L12 15l-4 1 1-4 9.5-9.5z" />
          </svg>
        </button>
        <button class="action-btn delete" @click="handleDelete" title="删除">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M3 6h18M19 6v14a2 2 0 01-2 2H7a2 2 0 01-2-2V6m3 0V4a2 2 0 012-2h4a2 2 0 012 2v2" />
            <line x1="10" y1="11" x2="10" y2="17" />
            <line x1="14" y1="11" x2="14" y2="17" />
          </svg>
        </button>
      </div>
    </div>
    
    <div class="card-body">
      <h3 class="card-title" :class="{ 'line-through': memo.completed }">
        {{ memo.title }}
      </h3>
      <p v-if="memo.content" class="card-content">
        {{ memo.content }}
      </p>
    </div>
    
    <div class="card-footer">
      <span class="card-date">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="12" cy="12" r="10" />
          <path d="M12 6v6l4 2" />
        </svg>
        {{ formatDate(memo.createdAt) }}
      </span>
      <span v-if="memo.completed" class="badge completed">已完成</span>
      <span v-else class="badge active">进行中</span>
    </div>
  </article>
</template>

<style scoped>
.memo-card {
  position: relative;
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: 1.5rem;
  border: 1px solid var(--border-color);
  transition: all var(--transition-normal);
  animation: fadeIn 0.4s ease backwards;
  overflow: hidden;
}

.memo-card:hover {
  transform: translateY(-4px);
  border-color: rgba(102, 126, 234, 0.3);
  box-shadow: var(--shadow-lg), 0 0 30px rgba(102, 126, 234, 0.1);
}

.memo-card.completed {
  opacity: 0.7;
}

.memo-card.completed:hover {
  opacity: 1;
}

/* 顶部强调色条 */
.card-accent {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: var(--card-accent, var(--primary-gradient));
  border-radius: var(--radius-lg) var(--radius-lg) 0 0;
}

/* 头部 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1rem;
}

.checkbox {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  border: 2px solid var(--border-color);
  background: transparent;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all var(--transition-fast);
  flex-shrink: 0;
}

.checkbox:hover {
  border-color: var(--accent-mint);
  background: rgba(74, 222, 128, 0.1);
}

.checkbox.checked {
  background: var(--accent-mint);
  border-color: var(--accent-mint);
}

.checkbox svg {
  width: 16px;
  height: 16px;
  color: white;
}

.card-actions {
  display: flex;
  gap: 0.5rem;
  opacity: 0;
  transform: translateX(10px);
  transition: all var(--transition-fast);
}

.memo-card:hover .card-actions {
  opacity: 1;
  transform: translateX(0);
}

.action-btn {
  width: 32px;
  height: 32px;
  border-radius: var(--radius-sm);
  background: var(--bg-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-secondary);
}

.action-btn:hover {
  color: var(--text-primary);
}

.action-btn.edit:hover {
  background: rgba(102, 126, 234, 0.2);
  color: var(--primary-color);
}

.action-btn.delete:hover {
  background: rgba(251, 113, 133, 0.2);
  color: var(--accent-coral);
}

.action-btn svg {
  width: 16px;
  height: 16px;
}

/* 主体 */
.card-body {
  margin-bottom: 1rem;
}

.card-title {
  font-size: 1.125rem;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 0.5rem;
  line-height: 1.4;
  transition: all var(--transition-fast);
}

.card-title.line-through {
  text-decoration: line-through;
  color: var(--text-muted);
}

.card-content {
  font-size: 0.9375rem;
  color: var(--text-secondary);
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 底部 */
.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 1rem;
  border-top: 1px solid var(--border-color);
}

.card-date {
  display: flex;
  align-items: center;
  gap: 0.375rem;
  font-size: 0.8125rem;
  color: var(--text-muted);
}

.card-date svg {
  width: 14px;
  height: 14px;
}

.badge {
  font-size: 0.75rem;
  font-weight: 500;
  padding: 0.25rem 0.75rem;
  border-radius: 999px;
}

.badge.active {
  background: rgba(56, 189, 248, 0.15);
  color: var(--accent-sky);
}

.badge.completed {
  background: rgba(74, 222, 128, 0.15);
  color: var(--accent-mint);
}

@media (max-width: 480px) {
  .card-actions {
    opacity: 1;
    transform: translateX(0);
  }
}
</style>
