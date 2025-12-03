import request from './request'
import type { Breed, Disease } from '@/types'

export const breedApi = {
  // 获取品种列表
  getBreeds: (keyword?: string) => {
    return request.get<Breed[]>('/breeds', {
      params: { keyword }
    })
  },

  // 获取品种详情
  getBreedById: (id: number) => {
    return request.get<Breed>(`/breeds/${id}`)
  },

  // 获取品种关联疾病
  getBreedDiseases: (id: number) => {
    return request.get<Disease[]>(`/breeds/${id}/diseases`)
  },

  // 创建品种
  createBreed: (data: Partial<Breed>) => {
    return request.post<Breed>('/breeds', data)
  },

  // 更新品种
  updateBreed: (id: number, data: Partial<Breed>) => {
    return request.put<Breed>(`/breeds/${id}`, data)
  },

  // 删除品种
  deleteBreed: (id: number) => {
    return request.delete(`/breeds/${id}`)
  }
}
