import axios from 'axios'
import type { Memo, MemoDTO } from '../types/memo'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

export const memoApi = {
  // 获取所有备忘录
  getAll: async (params?: { completed?: boolean; keyword?: string }): Promise<Memo[]> => {
    const response = await api.get<Memo[]>('/memos', { params })
    return response.data
  },

  // 获取单个备忘录
  getById: async (id: number): Promise<Memo> => {
    const response = await api.get<Memo>(`/memos/${id}`)
    return response.data
  },

  // 创建备忘录
  create: async (data: MemoDTO): Promise<Memo> => {
    const response = await api.post<Memo>('/memos', data)
    return response.data
  },

  // 更新备忘录
  update: async (id: number, data: MemoDTO): Promise<Memo> => {
    const response = await api.put<Memo>(`/memos/${id}`, data)
    return response.data
  },

  // 删除备忘录
  delete: async (id: number): Promise<void> => {
    await api.delete(`/memos/${id}`)
  },

  // 切换完成状态
  toggle: async (id: number): Promise<Memo> => {
    const response = await api.patch<Memo>(`/memos/${id}/toggle`)
    return response.data
  }
}

export default api
