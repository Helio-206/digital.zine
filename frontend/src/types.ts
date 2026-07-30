export interface User {
  id: number
  email: string
  name: string
  role: 'reader' | 'admin' | 'editor'
  readerId?: number
  editorOf: number[]
}

export interface Edition {
  id: number
  vol: number
  title: string
  subtitle: string
  description: string
  cover: string
  date: string | null
  dateIso: string
  pages: number
  price: string | null
  isFree: boolean
  magazineId: number
  magazineName: string
  tags: string[]
  overview: string
  status: string
  relatedEditions?: number[]
  technicalMd?: string
}

export interface Article {
  id: number
  title: string
  desc: string
  page: number
  order: number
}

export interface FlipbookData {
  processingState: string
  generatedAt: string
  pages: FlipbookPage[]
}

export interface FlipbookPage {
  order: number
  type: 'cover' | 'content'
}

export interface FlipbookComment {
  id: number
  pageId: number
  user: string
  timeAgo: string
  text: string
  likes: number
  x: number
  y: number
}

export interface Magazine {
  id: number
  name: string
  createdAt: string
}

export interface AuthResponse {
  token: string
  tokenType: string
  expiresIn: number
  user: AuthUser
}

export interface AuthUser {
  id: number
  firstName: string
  lastName: string
  email: string
  role: string
  editorOf: number[]
}

export interface LoginResponse {
  ok: boolean
  user?: User
  message?: string
}
