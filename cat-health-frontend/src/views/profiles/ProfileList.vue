<template>
  <div class="profile-list-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <h1 class="page-title">
          <span class="title-icon">🐱</span>
          我的猫咪
        </h1>
        <p class="page-subtitle">管理您家猫咪的健康档案</p>
      </div>
      <div class="header-right">
        <el-button type="primary" size="large" @click="goToAdd">
          <el-icon><Plus /></el-icon>
          添加猫咪
        </el-button>
      </div>
    </div>

    <!-- 搜索栏 -->
    <div class="search-section">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索猫咪名称、毛色或特殊标记..."
        clearable
        size="large"
        @input="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
    </div>

    <!-- 猫咪卡片列表 -->
    <div class="profiles-grid" v-loading="loading">
      <div 
        v-for="profile in filteredProfiles"
        :key="profile.id"
        class="profile-card"
        @click="goToDetail(profile.id)"
      >
        <div class="card-image">
          <img 
            :src="profile.photos && profile.photos[0] || '/images/default-cat.jpg'" 
            :alt="profile.name"
            @error="handleImageError"
          />
          <div class="card-badge" v-if="profile.neutered">
            <el-tag type="info" size="small">已绝育</el-tag>
          </div>
        </div>
        
        <div class="card-content">
          <div class="card-header">
            <h3 class="cat-name">{{ profile.name }}</h3>
            <el-tag :type="profile.gender === '公' ? 'primary' : 'danger'" size="small">
              {{ profile.gender === '公' ? '♂' : '♀' }}
            </el-tag>
          </div>
          
          <div class="card-info">
            <div class="info-item">
              <span class="info-icon">🎂</span>
              <span class="info-text">{{ calculateAge(profile.birthDate) }}</span>
            </div>
            <div class="info-item">
              <span class="info-icon">⚖️</span>
              <span class="info-text">{{ profile.weight }}kg</span>
            </div>
            <div class="info-item">
              <span class="info-icon">🎨</span>
              <span class="info-text">{{ profile.coatColor }}</span>
            </div>
          </div>
          
          <div class="card-footer">
            <el-button-group>
              <el-button size="small" @click.stop="goToEdit(profile.id)">
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-button size="small" @click.stop="handleDelete(profile.id)">
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </el-button-group>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div class="empty-state" v-if="filteredProfiles.length === 0 && !loading">
        <div class="empty-icon">😿</div>
        <div class="empty-text">还没有猫咪档案</div>
        <div class="empty-desc">点击右上角按钮添加您的第一只猫咪吧！</div>
        <el-button type="primary" @click="goToAdd" style="margin-top: 20px">
          <el-icon><Plus /></el-icon>
          立即添加
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Plus, Search, Edit, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/api/request'

const router = useRouter()

interface CatProfile {
  id: number
  userId: number
  name: string
  breedId: number
  birthDate: string
  gender: string
  neutered: boolean
  weight: number
  coatColor: string
  specialMarks: string
  photos: string[]
  model3dUrl: string | null
  createdAt: string
  updatedAt: string
}

const loading = ref(false)
const searchKeyword = ref('')
const profiles = ref<CatProfile[]>([])

// 计算年龄
const calculateAge = (birthDate: string) => {
  const birth = new Date(birthDate)
  const now = new Date()
  const ageInMonths = (now.getFullYear() - birth.getFullYear()) * 12 + (now.getMonth() - birth.getMonth())
  
  if (ageInMonths < 12) {
    return `${ageInMonths}个月`
  } else {
    const years = Math.floor(ageInMonths / 12)
    const months = ageInMonths % 12
    return months > 0 ? `${years}岁${months}个月` : `${years}岁`
  }
}

// 过滤后的档案列表
const filteredProfiles = computed(() => {
  if (!searchKeyword.value) {
    return profiles.value
  }
  
  const keyword = searchKeyword.value.toLowerCase()
  return profiles.value.filter(profile => 
    profile.name.toLowerCase().includes(keyword) ||
    (profile.coatColor && profile.coatColor.toLowerCase().includes(keyword)) ||
    (profile.specialMarks && profile.specialMarks.toLowerCase().includes(keyword))
  )
})

// 加载档案列表
const loadProfiles = async () => {
  loading.value = true
  try {
    const data: any = await request.get('/profiles')
    profiles.value = Array.isArray(data) ? data : []
    console.log('📁 加载了', profiles.value.length, '个猫咪档案')
  } catch (error) {
    console.error('加载档案失败:', error)
    ElMessage.error('加载猫咪档案失败')
  } finally {
    loading.value = false
  }
}

// 搜索处理
const handleSearch = () => {
  // 搜索在computed中处理
}

// 图片加载失败处理
const handleImageError = (e: Event) => {
  const img = e.target as HTMLImageElement
  img.src = '/images/default-cat.jpg'
}

// 删除档案
const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这个猫咪档案吗？此操作无法撤销。',
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    await request.delete(`/profiles/${id}`)
    ElMessage.success('删除成功')
    loadProfiles()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 导航
const goToAdd = () => {
  router.push('/profiles/add')
}

const goToEdit = (id: number) => {
  router.push(`/profiles/edit/${id}`)
}

const goToDetail = (id: number) => {
  router.push(`/profiles/${id}`)
}

onMounted(() => {
  loadProfiles()
})
</script>

<style scoped lang="scss">
.profile-list-container {
  padding: 0;
  
  .page-header {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    padding: 40px;
    border-radius: 0 0 24px 24px;
    margin-bottom: 32px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .header-left {
      .page-title {
        font-size: 32px;
        color: white;
        margin-bottom: 8px;
        display: flex;
        align-items: center;
        gap: 12px;
        
        .title-icon {
          font-size: 36px;
        }
      }
      
      .page-subtitle {
        font-size: 16px;
        color: rgba(255, 255, 255, 0.9);
        margin: 0;
      }
    }
  }
  
  .search-section {
    padding: 0 40px;
    margin-bottom: 24px;
  }
  
  .profiles-grid {
    padding: 0 40px 40px;
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
    gap: 24px;
    
    .profile-card {
      background: white;
      border-radius: 16px;
      overflow: hidden;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        transform: translateY(-8px);
        box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
      }
      
      .card-image {
        position: relative;
        height: 200px;
        overflow: hidden;
        
        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
          transition: transform 0.3s;
        }
        
        .card-badge {
          position: absolute;
          top: 12px;
          right: 12px;
        }
      }
      
      &:hover .card-image img {
        transform: scale(1.1);
      }
      
      .card-content {
        padding: 20px;
        
        .card-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 16px;
          
          .cat-name {
            font-size: 20px;
            font-weight: 600;
            color: var(--text-primary);
            margin: 0;
          }
        }
        
        .card-info {
          display: flex;
          flex-direction: column;
          gap: 8px;
          margin-bottom: 16px;
          
          .info-item {
            display: flex;
            align-items: center;
            gap: 8px;
            font-size: 14px;
            color: var(--text-secondary);
            
            .info-icon {
              font-size: 16px;
            }
          }
        }
        
        .card-footer {
          padding-top: 16px;
          border-top: 1px solid var(--border-color);
        }
      }
    }
    
    .empty-state {
      grid-column: 1 / -1;
      text-align: center;
      padding: 80px 20px;
      
      .empty-icon {
        font-size: 80px;
        margin-bottom: 16px;
      }
      
      .empty-text {
        font-size: 20px;
        font-weight: 600;
        color: var(--text-primary);
        margin-bottom: 8px;
      }
      
      .empty-desc {
        font-size: 14px;
        color: var(--text-secondary);
      }
    }
  }
}

@media (max-width: 768px) {
  .profile-list-container {
    .page-header {
      padding: 24px 20px;
      flex-direction: column;
      align-items: flex-start;
      gap: 16px;
      
      .page-title {
        font-size: 24px;
      }
    }
    
    .search-section,
    .profiles-grid {
      padding: 0 20px 20px;
    }
    
    .profiles-grid {
      grid-template-columns: 1fr;
    }
  }
}
</style>
