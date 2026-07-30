import { apiFetch } from './http'
import type { Magazine } from '../types'

export async function list(): Promise<Magazine[]> {
  return apiFetch('/magazines') as Promise<Magazine[]>
}

export async function getById(id: number): Promise<Magazine> {
  return apiFetch(`/magazines/${id}`) as Promise<Magazine>
}

export async function create(name: string): Promise<Magazine> {
  return apiFetch('/magazines', { method: 'POST', body: { name } }) as Promise<Magazine>
}

export async function update(id: number, name: string): Promise<Magazine> {
  return apiFetch(`/magazines/${id}`, { method: 'PUT', body: { name } }) as Promise<Magazine>
}

export async function remove(id: number): Promise<void> {
  return apiFetch(`/magazines/${id}`, { method: 'DELETE' })
}
