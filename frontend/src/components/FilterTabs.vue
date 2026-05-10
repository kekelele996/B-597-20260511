<script setup lang="ts">
type FilterType = 'all' | 'active' | 'completed'

interface Props {
  modelValue: FilterType
}

interface Emits {
  (e: 'update:modelValue', value: FilterType): void
}

defineProps<Props>()
const emit = defineEmits<Emits>()

const tabs: { value: FilterType; label: string }[] = [
  { value: 'all', label: '全部' },
  { value: 'active', label: '进行中' },
  { value: 'completed', label: '已完成' }
]
</script>

<template>
  <div class="filter-tabs">
    <button
      v-for="tab in tabs"
      :key="tab.value"
      class="tab-btn"
      :class="{ active: modelValue === tab.value }"
      @click="emit('update:modelValue', tab.value)"
    >
      {{ tab.label }}
    </button>
  </div>
</template>

<style scoped>
.filter-tabs {
  display: flex;
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: 0.25rem;
  border: 1px solid var(--border-color);
}

.tab-btn {
  padding: 0.5rem 1rem;
  font-size: 0.875rem;
  font-weight: 500;
  color: var(--text-secondary);
  background: transparent;
  border-radius: var(--radius-md);
  white-space: nowrap;
}

.tab-btn:hover:not(.active) {
  color: var(--text-primary);
}

.tab-btn.active {
  background: var(--primary-gradient);
  color: white;
  box-shadow: var(--shadow-sm);
}

@media (max-width: 768px) {
  .filter-tabs {
    width: 100%;
  }

  .tab-btn {
    flex: 1;
    text-align: center;
  }
}
</style>
