<template>
  <div class="profile-detail-container" v-loading="loading">
    <!-- 头部导航 -->
    <div class="detail-header">
      <el-button @click="goBack" circle>
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <div class="header-actions">
        <el-button @click="goToEdit">
          <el-icon><Edit /></el-icon>
          编辑
        </el-button>
        <el-button type="danger" @click="handleDelete">
          <el-icon><Delete /></el-icon>
          删除
        </el-button>
      </div>
    </div>

    <div class="detail-content" v-if="profile">
      <!-- 猫咪信息卡片 -->
      <el-card class="profile-card">
        <div class="profile-main">
          <div class="profile-image">
            <el-carousel v-if="profile.photos && profile.photos.length > 0" height="400px">
              <el-carousel-item v-for="(photo, index) in profile.photos" :key="index">
                <img :src="photo" :alt="`${profile.name}的照片${index + 1}`" @error="handleImageError" />
              </el-carousel-item>
            </el-carousel>
            <div v-else class="no-photo">
              <div class="no-photo-icon">📷</div>
              <div>暂无照片</div>
            </div>
          </div>

          <div class="profile-info">
            <div class="info-header">
              <h1 class="cat-name">{{ profile.name }}</h1>
              <el-tag :type="profile.gender === '公' ? 'primary' : 'danger'" size="large">
                {{ profile.gender === '公' ? '♂ 公' : '♀ 母' }}
              </el-tag>
            </div>

            <div class="info-items">
              <div class="info-row">
                <div class="info-label">🎂 年龄</div>
                <div class="info-value">{{ calculateAge(profile.birthDate) }}</div>
              </div>

              <div class="info-row">
                <div class="info-label">🏷️ 品种</div>
                <div class="info-value">{{ getBreedName(profile.breedId) }}</div>
              </div>

              <div class="info-row">
                <div class="info-label">⚖️ 体重</div>
                <div class="info-value">{{ profile.weight }} kg</div>
              </div>

              <div class="info-row">
                <div class="info-label">🎨 毛色</div>
                <div class="info-value">{{ profile.coatColor }}</div>
              </div>

              <div class="info-row">
                <div class="info-label">💉 绝育</div>
                <div class="info-value">
                  <el-tag :type="profile.neutered ? 'success' : 'info'" size="small">
                    {{ profile.neutered ? '已绝育' : '未绝育' }}
                  </el-tag>
                </div>
              </div>

              <div class="info-row" v-if="profile.specialMarks">
                <div class="info-label">📝 特殊标记</div>
                <div class="info-value">{{ profile.specialMarks }}</div>
              </div>

              <div class="info-row">
                <div class="info-label">📅 创建时间</div>
                <div class="info-value">{{ formatDate(profile.createdAt) }}</div>
              </div>

              <div class="info-row">
                <div class="info-label">🔄 更新时间</div>
                <div class="info-value">{{ formatDate(profile.updatedAt) }}</div>
              </div>
            </div>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ArrowLeft, Edit, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/api/request'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const profile = ref<any>(null)
const breeds = ref<any[]>([])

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

// 获取品种名称
const getBreedName = (breedId: number) => {
  const breed = breeds.value.find(b => b.id === breedId)
  return breed ? `${breed.name} (${breed.nameEn})` : '未知品种'
}

// 格式化日期
const formatDate = (dateStr: string) => {
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 图片加载失败
const handleImageError = (e: Event) => {
  const img = e.target as HTMLImageElement
  img.src = '/images/default-cat.jpg'
}

// 加载档案
const loadProfile = async () => {
  loading.value = true
  try {
    const data: any = await request.get(`/profiles/${route.params.id}`)
    profile.value = data
  } catch (error) {
    console.error('加载档案失败:', error)
    ElMessage.error('加载档案失败')
    goBack()
  } finally {
    loading.value = false
  }
}

// 加载品种列表
const loadBreeds = async () => {
  try {
    const data: any = await request.get('/breeds')
    breeds.value = Array.isArray(data) ? data : []
  } catch (error) {
    console.error('加载品种列表失败:', error)
  }
}

// 删除档案
const handleDelete = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这个猫咪档案吗？此操作无法撤销，相关的健康记录也将被删除。',
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    await request.delete(`/profiles/${route.params.id}`)
    ElMessage.success('删除成功')
    goBack()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 导航
const goBack = () => {
  router.push('/profiles')
}

const goToEdit = () => {
  router.push(`/profiles/edit/${route.params.id}`)
}

onMounted(() => {
  loadBreeds()
  loadProfile()
})
</script>

<style scoped lang="scss">
.profile-detail-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
  
  .detail-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    
    .header-actions {
      display: flex;
      gap: 12px;
    }
  }
  
  .detail-content {
    .profile-card {
      margin-bottom: 32px;
      border-radius: 16px;
      
      .profile-main {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 32px;
        
        @media (max-width: 768px) {
          grid-template-columns: 1fr;
        }
        
        .profile-image {
          border-radius: 12px;
          overflow: hidden;
          
          img {
            width: 100%;
            height: 100%;
            object-fit: cover;
          }
          
          .no-photo {
            height: 400px;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            background: var(--bg-color);
            color: var(--text-placeholder);
            
            .no-photo-icon {
              font-size: 80px;
              margin-bottom: 16px;
            }
          }
        }
        
        .profile-info {
          .info-header {
            display: flex;
            align-items: center;
            gap: 16px;
            margin-bottom: 32px;
            
            .cat-name {
              font-size: 36px;
              font-weight: 600;
              color: var(--text-primary);
              margin: 0;
            }
          }
          
          .info-items {
            display: flex;
            flex-direction: column;
            gap: 20px;
            
            .info-row {
              display: flex;
              align-items: center;
              
              .info-label {
                width: 120px;
                font-size: 15px;
                color: var(--text-secondary);
                flex-shrink: 0;
              }
              
              .info-value {
                font-size: 16px;
                color: var(--text-primary);
                font-weight: 500;
              }
            }
          }
        }
      }
    }
  }
}
</style>
