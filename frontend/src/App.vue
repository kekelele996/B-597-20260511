<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { memoApi } from './api'
import type { Memo, MemoDTO } from './types/memo'
import MemoCard from './components/MemoCard.vue'
import MemoForm from './components/MemoForm.vue'
import SearchBar from './components/SearchBar.vue'
import FilterTabs from './components/FilterTabs.vue'

const memos = ref<Memo[]>([])
const loading = ref(false)
const error = ref<string | null>(null)
const showForm = ref(false)
const editingMemo = ref<Memo | null>(null)
const searchKeyword = ref('')
const activeFilter = ref<'all' | 'active' | 'completed'>('all')

const stats = computed(() => {
  const total = memos.value.length
  const completed = memos.value.filter(m => m.completed).length
  const active = total - completed
  return { total, completed, active }
})

const fetchMemos = async () => {
  loading.value = true
  error.value = null
  try {
    const params: { completed?: boolean; keyword?: string } = {}
    
    if (activeFilter.value === 'active') {
      params.completed = false
    } else if (activeFilter.value === 'completed') {
      params.completed = true
    }
    
    if (searchKeyword.value.trim()) {
      params.keyword = searchKeyword.value.trim()
    }
    
    memos.value = await memoApi.getAll(params)
  } catch (e) {
    error.value = '获取备忘录失败，请稍后重试'
    console.error(e)
  } finally {
    loading.value = false
  }
}

watch([searchKeyword, activeFilter], () => {
  fetchMemos()
})

const getEmptyTitle = () => {
  if (searchKeyword.value.trim()) {
    return '没有找到匹配的备忘录'
  }
  if (activeFilter.value === 'active') {
    return '没有进行中的备忘录'
  }
  if (activeFilter.value === 'completed') {
    return '没有已完成的备忘录'
  }
  return '还没有备忘录'
}

const getEmptyMessage = () => {
  if (searchKeyword.value.trim()) {
    return '尝试其他关键词'
  }
  if (activeFilter.value === 'active') {
    return '切换到"已完成"标签查看已完成的备忘'
  }
  if (activeFilter.value === 'completed') {
    return '切换到"进行中"标签查看未完成的备忘'
  }
  return '点击上方按钮创建第一条备忘录吧'
}

const handleCreate = async (data: MemoDTO) => {
  try {
    await memoApi.create(data)
    showForm.value = false
    fetchMemos()
  } catch (e) {
    error.value = '创建失败，请重试'
    console.error(e)
  }
}

const handleUpdate = async (data: MemoDTO) => {
  if (!editingMemo.value) return
  try {
    await memoApi.update(editingMemo.value.id, data)
    editingMemo.value = null
    showForm.value = false
    fetchMemos()
  } catch (e) {
    error.value = '更新失败，请重试'
    console.error(e)
  }
}

const handleDelete = async (id: number) => {
  try {
    await memoApi.delete(id)
    fetchMemos()
  } catch (e) {
    error.value = '删除失败，请重试'
    console.error(e)
  }
}

const handleToggle = async (id: number) => {
  try {
    await memoApi.toggle(id)
    fetchMemos()
  } catch (e) {
    error.value = '操作失败，请重试'
    console.error(e)
  }
}

const openEditForm = (memo: Memo) => {
  editingMemo.value = memo
  showForm.value = true
}

const openCreateForm = () => {
  editingMemo.value = null
  showForm.value = true
}

const closeForm = () => {
  showForm.value = false
  editingMemo.value = null
}

onMounted(fetchMemos)
</script>

<template>
  <div class="app">
    <!-- 头部 -->
    <header class="header">
      <div class="header-content">
        <div class="logo">
          <div class="logo-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2" />
              <rect x="9" y="3" width="6" height="4" rx="1" />
              <path d="M9 12h6M9 16h6" />
            </svg>
          </div>
          <div class="logo-text">
            <h1>备忘录</h1>
            <p>记录每一个重要时刻</p>
          </div>
        </div>
        <div class="stats">
          <div class="stat-item">
            <span class="stat-value">{{ stats.total }}</span>
            <span class="stat-label">总计</span>
          </div>
          <div class="stat-item active">
            <span class="stat-value">{{ stats.active }}</span>
            <span class="stat-label">进行中</span>
          </div>
          <div class="stat-item completed">
            <span class="stat-value">{{ stats.completed }}</span>
            <span class="stat-label">已完成</span>
          </div>
        </div>
      </div>
    </header>

    <!-- 工具栏 -->
    <div class="toolbar">
      <SearchBar v-model="searchKeyword" />
      <FilterTabs v-model="activeFilter" />
      <button class="add-btn" @click="openCreateForm">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M12 5v14M5 12h14" />
        </svg>
        <span>新建备忘</span>
      </button>
    </div>

    <!-- 主内容区 -->
    <main class="main">
      <!-- 加载状态 -->
      <div v-if="loading" class="loading">
        <div class="loading-spinner"></div>
        <p>加载中...</p>
      </div>

      <!-- 错误提示 -->
      <div v-else-if="error" class="error-message">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="12" cy="12" r="10" />
          <path d="M12 8v4M12 16h.01" />
        </svg>
        <p>{{ error }}</p>
        <button @click="fetchMemos">重新加载</button>
      </div>

      <!-- 空状态 -->
      <div v-else-if="memos.length === 0" class="empty-state">
        <div class="empty-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
            <path d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2" />
            <rect x="9" y="3" width="6" height="4" rx="1" />
            <path d="M12 11v6M9 14h6" />
          </svg>
        </div>
        <h3>{{ getEmptyTitle() }}</h3>
        <p>{{ getEmptyMessage() }}</p>
      </div>

      <!-- 备忘录列表 -->
      <div v-else class="memo-grid">
        <MemoCard
          v-for="(memo, index) in memos"
          :key="memo.id"
          :memo="memo"
          :style="{ animationDelay: `${index * 0.05}s` }"
          @edit="openEditForm"
          @delete="handleDelete"
          @toggle="handleToggle"
        />
      </div>
    </main>

    <!-- 创建/编辑表单 -->
    <Transition name="modal">
      <MemoForm
        v-if="showForm"
        :memo="editingMemo"
        @submit="editingMemo ? handleUpdate($event) : handleCreate($event)"
        @close="closeForm"
      />
    </Transition>
  </div>
</template>

<style scoped>
.app {
  min-height: 100vh;
  padding-bottom: 4rem;
}

/* 头部样式 */
.header {
  background: linear-gradient(180deg, rgba(15, 15, 35, 0.95) 0%, rgba(15, 15, 35, 0.8) 100%);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid var(--border-color);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 1.5rem 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 1.5rem;
}

.logo {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.logo-icon {
  width: 48px;
  height: 48px;
  background: var(--primary-gradient);
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: var(--shadow-glow);
}

.logo-icon svg {
  width: 28px;
  height: 28px;
  color: white;
}

.logo-text h1 {
  font-family: 'Playfair Display', serif;
  font-size: 1.75rem;
  font-weight: 700;
  background: var(--primary-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.logo-text p {
  font-size: 0.875rem;
  color: var(--text-secondary);
  margin-top: 0.125rem;
}

.stats {
  display: flex;
  gap: 2rem;
}

.stat-item {
  text-align: center;
}

.stat-value {
  display: block;
  font-size: 1.5rem;
  font-weight: 700;
  color: var(--text-primary);
}

.stat-item.active .stat-value {
  color: var(--accent-sky);
}

.stat-item.completed .stat-value {
  color: var(--accent-mint);
}

.stat-label {
  font-size: 0.75rem;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

/* 工具栏 */
.toolbar {
  max-width: 1400px;
  margin: 0 auto;
  padding: 1.5rem 2rem;
  display: flex;
  align-items: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.add-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 1.5rem;
  background: var(--primary-gradient);
  color: white;
  font-size: 0.9375rem;
  font-weight: 500;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-md), var(--shadow-glow);
  margin-left: auto;
}

.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg), 0 0 40px rgba(102, 126, 234, 0.4);
}

.add-btn:active {
  transform: translateY(0);
}

.add-btn svg {
  width: 20px;
  height: 20px;
}

/* 主内容区 */
.main {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 2rem;
}

/* 备忘录网格 */
.memo-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 1.5rem;
}

/* 加载状态 */
.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 6rem 2rem;
  color: var(--text-secondary);
}

.loading-spinner {
  width: 48px;
  height: 48px;
  border: 3px solid var(--border-color);
  border-top-color: var(--primary-color);
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 1rem;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

/* 错误消息 */
.error-message {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 6rem 2rem;
  text-align: center;
}

.error-message svg {
  width: 64px;
  height: 64px;
  color: var(--accent-coral);
  margin-bottom: 1rem;
}

.error-message p {
  color: var(--text-secondary);
  margin-bottom: 1.5rem;
}

.error-message button {
  padding: 0.75rem 1.5rem;
  background: var(--bg-card);
  color: var(--text-primary);
  border-radius: var(--radius-md);
  border: 1px solid var(--border-color);
}

.error-message button:hover {
  background: var(--bg-card-hover);
  border-color: var(--primary-color);
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 6rem 2rem;
  text-align: center;
  animation: fadeIn 0.5s ease;
}

.empty-icon {
  width: 120px;
  height: 120px;
  background: var(--bg-card);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 1.5rem;
  border: 2px dashed var(--border-color);
}

.empty-icon svg {
  width: 60px;
  height: 60px;
  color: var(--text-muted);
}

.empty-state h3 {
  font-size: 1.25rem;
  color: var(--text-primary);
  margin-bottom: 0.5rem;
}

.empty-state p {
  color: var(--text-secondary);
}

/* 模态框动画 */
.modal-enter-active,
.modal-leave-active {
  transition: opacity 0.3s ease;
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .header-content {
    padding: 1rem 1.25rem;
    flex-direction: column;
    align-items: flex-start;
  }

  .stats {
    width: 100%;
    justify-content: space-around;
    padding-top: 1rem;
    border-top: 1px solid var(--border-color);
  }

  .toolbar {
    padding: 1rem 1.25rem;
    flex-direction: column;
    align-items: stretch;
  }

  .add-btn {
    margin-left: 0;
    justify-content: center;
  }

  .main {
    padding: 0 1.25rem;
  }

  .memo-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .logo-text h1 {
    font-size: 1.5rem;
  }

  .stat-value {
    font-size: 1.25rem;
  }
}
</style>
