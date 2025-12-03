/**
 * 品种类型
 */
export interface Breed {
  id: number
  nameZh: string
  nameEn: string
  origin: string
  appearance: string
  personality: string
  difficulty: number
  avgLifespan: string
  imageUrl: string
  relatedDiseases: number[]
  createdAt: string
  updatedAt: string
}

/**
 * 疾病类型
 */
export interface Disease {
  id: number
  name: string
  type: '先天性' | '遗传性' | '传染性' | '其他'
  symptoms: string
  causes: string
  treatment: string
  prevention: string
  highRiskBreeds: number[]
  severity: number
  reference?: string
  createdAt: string
  updatedAt: string
}

/**
 * 猫咪档案类型
 */
export interface CatProfile {
  id: number
  userId: number
  name: string
  breedId: number
  birthDate: string
  gender: '公' | '母'
  neutered: boolean
  weight: number
  coatColor: string
  specialMarks: string
  photos: string[]
  model3dUrl?: string
  createdAt: string
  updatedAt: string
}

/**
 * 健康记录类型
 */
export interface HealthRecord {
  id: number
  profileId: number
  recordType: string
  recordDate: string
  content: string
  hospital: string
  doctor?: string
  cost: number
  attachments: string[]
  nextReminder?: string
  createdAt: string
}

/**
 * 身体部位类型
 */
export interface BodyPart {
  id: string
  name: string
  position: {
    x: number
    y: number
    z: number
  }
  description: string
  commonDiseases: string[]
  careTips: string
  healthIndicators: string[]
}
