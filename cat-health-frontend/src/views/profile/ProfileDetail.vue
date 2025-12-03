<template>
  <div class="profile-detail-container">
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state">
      <el-icon class="is-loading" :size="40"><Loading /></el-icon>
      <p>加载中...</p>
    </div>
    
    <!-- 档案不存在 -->
    <div v-else-if="!profile" class="not-found-state">
      <div class="empty-icon">😿</div>
      <h2>档案不存在</h2>
      <p>该猫咪档案可能已被删除</p>
      <el-button type="primary" @click="goBack">返回列表</el-button>
    </div>
    
    <!-- 档案详情 -->
    <div v-else class="detail-content">
      <!-- 页面头部 -->
      <div class="page-header">
        <el-page-header @back="goBack">
          <template #content>
            <div class="header-title">
              <span class="avatar">{{ avatar }}</span>
              <div>
                <h1>{{ profile.name }}</h1>
                <p class="breed-name">{{ profile.breed }}</p>
              </div>
            </div>
          </template>
        </el-page-header>
        
        <div class="header-actions">
          <el-button type="primary" @click="editProfile">
            <el-icon><Edit /></el-icon>
            编辑档案
          </el-button>
          <el-button type="danger" @click="deleteProfile">
            <el-icon><Delete /></el-icon>
            删除档案
          </el-button>
        </div>
      </div>
      
      <!-- 主要信息卡片 -->
      <el-row :gutter="20" class="info-cards">
        <el-col :span="24" :md="12">
          <el-card shadow="hover" class="info-card">
            <template #header>
              <div class="card-header">
                <span class="icon">📝</span>
                <span>基本信息</span>
              </div>
            </template>
            
            <div class="info-list">
              <div class="info-item">
                <span class="label">🐱 名字</span>
                <span class="value">{{ profile.name }}</span>
              </div>
              <div class="info-item">
                <span class="label">🏷️ 品种</span>
                <span class="value">{{ profile.breed }}</span>
              </div>
              <div class="info-item">
                <span class="label">⚧️ 性别</span>
                <span class="value">
                  {{ profile.gender === 'male' ? '🚹 公猫' : '🚺 母猫' }}
                </span>
              </div>
              <div class="info-item">
                <span class="label">✂️ 绝育</span>
                <el-tag :type="profile.neutered ? 'success' : 'info'" size="small">
                  {{ profile.neutered ? '已绝育' : '未绝育' }}
                </el-tag>
              </div>
              <div class="info-item">
                <span class="label">🎂 出生日期</span>
                <span class="value">{{ formatDate(profile.birthDate) }}</span>
              </div>
              <div class="info-item">
                <span class="label">📅 年龄</span>
                <span class="value">{{ age }}</span>
              </div>
              <div class="info-item" v-if="profile.color">
                <span class="label">🎨 毛色</span>
                <span class="value">{{ profile.color }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="24" :md="12">
          <el-card shadow="hover" class="info-card">
            <template #header>
              <div class="card-header">
                <span class="icon">📊</span>
                <span>体征信息</span>
              </div>
            </template>
            
            <div class="info-list">
              <div class="info-item">
                <span class="label">⚖️ 体重</span>
                <span class="value">
                  {{ profile.weight ? `${profile.weight} kg` : '未记录' }}
                </span>
              </div>
              <div class="info-item">
                <span class="label">📏 体长</span>
                <span class="value">
                  {{ profile.length ? `${profile.length} cm` : '未记录' }}
                </span>
              </div>
              <div class="info-item" v-if="profile.markings">
                <span class="label">🔖 特殊标记</span>
                <span class="value">{{ profile.markings }}</span>
              </div>
              <div class="info-item">
                <span class="label">🩺 健康状态</span>
                <el-tag type="success" size="small">健康</el-tag>
              </div>
              <div class="info-item">
                <span class="label">💉 疫苗状态</span>
                <el-tag type="success" size="small">已接种</el-tag>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <!-- 备注信息 -->
      <el-card v-if="profile.notes" shadow="hover" class="notes-card">
        <template #header>
          <div class="card-header">
            <span class="icon">📝</span>
            <span>备注信息</span>
          </div>
        </template>
        <div class="notes-content">
          {{ profile.notes }}
        </div>
      </el-card>
      
      <!-- 其他功能板块 -->
      <el-row :gutter="20" class="feature-cards">
        <el-col :span="24" :md="8">
          <el-card shadow="hover" class="feature-card" @click="goToVaccines">
            <div class="feature-icon">💉</div>
            <h3>疫苗记录</h3>
            <p>管理猫咪的疫苗接种记录</p>
            <el-button text type="primary">查看详情</el-button>
          </el-card>
        </el-col>
        
        <el-col :span="24" :md="8">
          <el-card shadow="hover" class="feature-card" @click="goToMedical">
            <div class="feature-icon">🏥</div>
            <h3>就诊记录</h3>
            <p>记录猫咪的就医历史</p>
            <el-button text type="primary">查看详情</el-button>
          </el-card>
        </el-col>
        
        <el-col :span="24" :md="8">
          <el-card shadow="hover" class="feature-card" @click="goToPhotos">
            <div class="feature-icon">📸</div>
            <h3>照片相册</h3>
            <p>记录猫咪的成长瞬间</p>
            <el-button text type="primary">查看详情</el-button>
          </el-card>
        </el-col>
      </el-row>
      
      <!-- 创建时间 -->
      <div class="footer-info">
        <span>📅 档案创建于：{{ formatDateTime(profile.createdAt) }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { Edit, Delete, Loading } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const loading = ref(true)
const profile = ref<any>(null)

// 计算年龄
const age = computed(() => {
  if (!profile.value?.birthDate) return '-'
  
  const birthDate = new Date(profile.value.birthDate)
  const now = new Date()
  const ageYears = now.getFullYear() - birthDate.getFullYear()
  const ageMonths = now.getMonth() - birthDate.getMonth()
  
  if (ageYears > 0) {
    let ageStr = `${ageYears}岁`
    if (ageMonths > 0) ageStr += `${ageMonths}个月`
    return ageStr
  } else {
    return `${Math.max(1, ageMonths)}个月`
  }
})

// 头像
const avatar = computed(() => {
  return profile.value?.gender === 'male' ? '🐱' : '🐈'
})

// 格式化日期
const formatDate = (dateStr: string) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

// 格式化日期时间
const formatDateTime = (dateStr: string) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 加载档案详情
const loadProfile = () => {
  loading.value = true
  
  setTimeout(() => {
    try {
      const profileId = parseInt(route.params.id as string)
      const data = JSON.parse(localStorage.getItem('catProfiles') || '[]')
      const found = data.find((p: any) => p.id === profileId)
      
      if (found) {
        profile.value = found
      } else {
        profile.value = null
      }
    } catch (error) {
      console.error('加载档案失败:', error)
      profile.value = null
    }
    
    loading.value = false
  }, 300)
}

// 返回
const goBack = () => {
  router.push('/profiles')
}

// 编辑档案
const editProfile = () => {
  router.push(`/profiles/${profile.value.id}/edit`)
}

// 删除档案
const deleteProfile = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要删除「${profile.value.name}」的档案吗？此操作不可恢复。`,
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    // 从localStorage删除
    const data = JSON.parse(localStorage.getItem('catProfiles') || '[]')
    const filtered = data.filter((p: any) => p.id !== profile.value.id)
    localStorage.setItem('catProfiles', JSON.stringify(filtered))
    
    ElMessage.success('删除成功')
    
    // 返回列表
    setTimeout(() => {
      router.push('/profiles')
    }, 500)
  } catch {
    // 用户取消
  }
}

// 跳转到疫苗记录
const goToVaccines = () => {
  router.push(`/profiles/${profile.value.id}/vaccines`)
}

// 跳转到就诊记录
const goToMedical = () => {
  router.push(`/profiles/${profile.value.id}/medical`)
}

// 跳转到照片相册
const goToPhotos = () => {
  router.push(`/profiles/${profile.value.id}/photos`)
}

onMounted(() => {
  loadProfile()
})
</script>

<style scoped lang="scss">
.profile-detail-container {
  .loading-state,
  .not-found-state {
    text-align: center;
    padding: 80px 20px;
    
    .empty-icon {
      font-size: 80px;
      margin-bottom: 20px;
    }
    
    h2 {
      font-size: 24px;
      color: var(--text-primary);
      margin: 0 0 12px 0;
    }
    
    p {
      color: var(--text-secondary);
      margin: 0 0 24px 0;
    }
  }
  
  .detail-content {
    .page-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 24px;
      padding-bottom: 20px;
      border-bottom: 1px solid var(--border-lighter);
      
      .header-title {
        display: flex;
        align-items: center;
        gap: 16px;
        
        .avatar {
          font-size: 48px;
        }
        
        h1 {
          font-size: 28px;
          font-weight: 600;
          color: var(--text-primary);
          margin: 0 0 4px 0;
        }
        
        .breed-name {
          font-size: 16px;
          color: var(--text-secondary);
          margin: 0;
        }
      }
      
      .header-actions {
        display: flex;
        gap: 12px;
      }
    }
    
    .info-cards {
      margin-bottom: 20px;
    }
    
    .info-card {
      margin-bottom: 20px;
      
      .card-header {
        display: flex;
        align-items: center;
        gap: 8px;
        font-weight: 600;
        
        .icon {
          font-size: 20px;
        }
      }
      
      .info-list {
        .info-item {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 12px 0;
          border-bottom: 1px solid var(--border-lighter);
          
          &:last-child {
            border-bottom: none;
          }
          
          .label {
            font-size: 14px;
            color: var(--text-secondary);
          }
          
          .value {
            font-size: 14px;
            font-weight: 500;
            color: var(--text-primary);
          }
        }
      }
    }
    
    .notes-card {
      margin-bottom: 20px;
      
      .notes-content {
        line-height: 1.8;
        color: var(--text-primary);
        white-space: pre-wrap;
      }
    }
    
    .feature-cards {
      margin-bottom: 20px;
      
      .feature-card {
        text-align: center;
        padding: 20px;
        cursor: pointer;
        transition: all 0.3s;
        
        &:hover {
          transform: translateY(-4px);
          box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
        }
        
        .feature-icon {
          font-size: 48px;
          margin-bottom: 12px;
        }
        
        h3 {
          font-size: 18px;
          font-weight: 600;
          color: var(--text-primary);
          margin: 0 0 8px 0;
        }
        
        p {
          font-size: 14px;
          color: var(--text-secondary);
          margin: 0 0 16px 0;
        }
      }
    }
    
    .footer-info {
      text-align: center;
      padding: 20px;
      color: var(--text-secondary);
      font-size: 14px;
    }
  }
}

@media (max-width: 768px) {
  .profile-detail-container {
    .detail-content {
      .page-header {
        flex-direction: column;
        gap: 16px;
        
        .header-actions {
          width: 100%;
          
          button {
            flex: 1;
          }
        }
      }
    }
  }
}
</style>
