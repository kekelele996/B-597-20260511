export interface Memo {
  id: number
  title: string
  content: string
  color: string
  completed: boolean
  createdAt: string
  updatedAt: string
}

export interface MemoDTO {
  title: string
  content?: string
  color?: string
  completed?: boolean
}
