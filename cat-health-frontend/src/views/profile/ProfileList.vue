<template>
  <div class="profile-list-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">
        <span class="title-icon">📁</span>
        我的猫咪
      </h1>
      <el-button type="primary" size="large" @click="goToAdd">
        <el-icon><Plus /></el-icon>
        添加猫咪
      </el-button>
    </div>
    
    <p class="page-subtitle">管理您的猫咪健康档案</p>
    
    <!-- 空状态 -->
    <div class="empty-state" v-if="profiles.length === 0">
      <div class="empty-illustration">
        <div class="cat-icon">🐱</div>
        <div class="paw-prints">
          <span>🐾</span>
          <span>🐾</span>
          <span>🐾</span>
        </div>
      </div>
      <h2 class="empty-title">还没有添加猫咪档案</h2>
      <p class="empty-description">
        点击上方按钮，为您的喵星人创建第一份健康档案吧！
      </p>
      <el-button type="primary" size="large" @click="goToAdd">
        <el-icon><Plus /></el-icon>
        立即添加
      </el-button>
      
      <!-- 功能预览 -->
      <div class="features-preview">
        <div class="feature-item">
          <span class="feature-icon">📝</span>
          <span class="feature-text">详细档案</span>
        </div>
        <div class="feature-item">
          <span class="feature-icon">💉</span>
          <span class="feature-text">疫苗记录</span>
        </div>
        <div class="feature-item">
          <span class="feature-icon">📊</span>
          <span class="feature-text">健康跟踪</span>
        </div>
        <div class="feature-item">
          <span class="feature-icon">🔔</span>
          <span class="feature-text">提醒服务</span>
        </div>
      </div>
    </div>
    
    <!-- 档案列表 -->
    <div class="profiles-grid" v-else>
      <div 
        v-for="(profile, index) in profiles" 
        :key="profile.id"
        class="profile-card fade-in"
        :style="`animation-delay: ${index * 0.1}s`"
        @click="goToDetail(profile.id)"
      >
        <div class="card-header">
          <div class="avatar">
            {{ profile.avatar }}
          </div>
          <div class="header-info">
            <h3 class="profile-name">{{ profile.name }}</h3>
            <p class="profile-breed">{{ profile.breed }}</p>
          </div>
          <el-tag :type="profile.gender === 'male' ? 'primary' : 'danger'" size="small">
            {{ profile.gender === 'male' ? '♂' : '♀' }}
          </el-tag>
        </div>
        
        <div class="card-body">
          <div class="info-row">
            <span class="label">🎂 年龄</span>
            <span class="value">{{ profile.age }}</span>
          </div>
          <div class="info-row">
            <span class="label">⚖️ 体重</span>
            <span class="value">{{ profile.weight }} kg</span>
          </div>
          <div class="info-row">
            <span class="label">💉 疫苗</span>
            <span class="value">{{ profile.vaccineStatus }}</span>
          </div>
          <div class="info-row">
            <span class="label">🩺 健康</span>
            <el-tag :type="profile.healthStatus" size="small">
              {{ profile.healthText }}
            </el-tag>
          </div>
        </div>
        
        <div class="card-footer">
          <el-button size="small" text @click.stop="editProfile(profile.id)">
            <el-icon><Edit /></el-icon>
            编辑
          </el-button>
          <el-button size="small" text type="danger" @click.stop="deleteProfile(profile.id)">
            <el-icon><Delete /></el-icon>
            删除
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'

const router = useRouter()

// 档案数据
const profiles = ref<any[]>([])

// 加载档案列表
const loadProfiles = () => {
  try {
    const data = JSON.parse(localStorage.getItem('catProfiles') || '[]')
    // 处理数据，添加显示所需的字段
    profiles.value = data.map((profile: any) => {
      // 计算年龄
      const birthDate = new Date(profile.birthDate)
      const now = new Date()
      const ageYears = now.getFullYear() - birthDate.getFullYear()
      const ageMonths = now.getMonth() - birthDate.getMonth()
      let age = ''
      if (ageYears > 0) {
        age = `${ageYears}岁`
        if (ageMonths > 0) age += `${ageMonths}个月`
      } else {
        age = `${Math.max(1, ageMonths)}个月`
      }
      
      // 设置头像（根据性别）
      const avatar = profile.gender === 'male' ? '🐱' : '🐈'
      
      // 疫苗状态（暂时模拟）
      const vaccineStatus = '已接种'
      
      // 健康状态
      const healthStatus = 'success'
      const healthText = '健康'
      
      return {
        ...profile,
        avatar,
        age,
        weight: profile.weight || '-',
        vaccineStatus,
        healthStatus,
        healthText
      }
    })
  } catch (error) {
    console.error('加载档案失败:', error)
    profiles.value = []
  }
}

// 页面加载时获取数据
onMounted(() => {
  loadProfiles()
})

const goToAdd = () => {
  router.push('/profiles/add')
}

const goToDetail = (id: number) => {
  router.push(`/profiles/${id}`)
}

const editProfile = (id: number) => {
  router.push(`/profiles/${id}/edit`)
}

const deleteProfile = async (id: number) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这个猫咪档案吗？此操作不可恢复。',
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    // 从localStorage删除
    const data = JSON.parse(localStorage.getItem('catProfiles') || '[]')
    const filtered = data.filter((p: any) => p.id !== id)
    localStorage.setItem('catProfiles', JSON.stringify(filtered))
    
    // 重新加载列表
    loadProfiles()
    
    ElMessage.success('删除成功')
  } catch {
    // 用户取消
  }
}
</script>

<style scoped lang="scss">
.profile-list-container {
  .page-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 16px;
    
    .page-title {
      font-size: 28px;
      font-weight: 600;
      color: var(--text-primary);
      display: flex;
      align-items: center;
      gap: 12px;
      margin: 0;
      
      .title-icon {
        font-size: 32px;
      }
    }
  }
  
  .page-subtitle {
    font-size: 16px;
    color: var(--text-secondary);
    margin: 0 0 32px 0;
  }
  
  .empty-state {
    text-align: center;
    padding: 80px 20px;
    
    .empty-illustration {
      position: relative;
      margin-bottom: 32px;
      
      .cat-icon {
        font-size: 120px;
        animation: float 3s ease-in-out infinite;
      }
      
      .paw-prints {
        display: flex;
        gap: 20px;
        justify-content: center;
        margin-top: 20px;
        
        span {
          font-size: 32px;
          opacity: 0.3;
          animation: fade 2s ease-in-out infinite;
          
          &:nth-child(2) {
            animation-delay: 0.3s;
          }
          
          &:nth-child(3) {
            animation-delay: 0.6s;
          }
        }
      }
    }
    
    .empty-title {
      font-size: 24px;
      font-weight: 600;
      color: var(--text-primary);
      margin: 0 0 12px 0;
    }
    
    .empty-description {
      font-size: 16px;
      color: var(--text-secondary);
      margin: 0 0 32px 0;
      line-height: 1.6;
    }
    
    .features-preview {
      display: flex;
      justify-content: center;
      gap: 32px;
      margin-top: 48px;
      flex-wrap: wrap;
      
      .feature-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 8px;
        
        .feature-icon {
          font-size: 32px;
          padding: 16px;
          background: var(--bg-primary);
          border-radius: 12px;
        }
        
        .feature-text {
          font-size: 14px;
          color: var(--text-secondary);
        }
      }
    }
  }
  
  .profiles-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
    gap: 24px;
  }
  
  .profile-card {
    background: white;
    border-radius: 16px;
    padding: 24px;
    cursor: pointer;
    transition: all 0.3s;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    
    &:hover {
      transform: translateY(-8px);
      box-shadow: 0 12px 24px rgba(0, 0, 0, 0.12);
    }
    
    .card-header {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 20px;
      padding-bottom: 16px;
      border-bottom: 1px solid var(--border-lighter);
      
      .avatar {
        width: 60px;
        height: 60px;
        font-size: 36px;
        display: flex;
        align-items: center;
        justify-content: center;
        background: linear-gradient(135deg, #f5f7fa 0%, #e8ebff 100%);
        border-radius: 12px;
      }
      
      .header-info {
        flex: 1;
        
        .profile-name {
          font-size: 18px;
          font-weight: 600;
          color: var(--text-primary);
          margin: 0 0 4px 0;
        }
        
        .profile-breed {
          font-size: 14px;
          color: var(--text-secondary);
          margin: 0;
        }
      }
    }
    
    .card-body {
      margin-bottom: 16px;
      
      .info-row {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 8px 0;
        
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
    
    .card-footer {
      display: flex;
      gap: 8px;
      padding-top: 16px;
      border-top: 1px solid var(--border-lighter);
    }
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-20px);
  }
}

@keyframes fade {
  0%, 100% {
    opacity: 0.1;
  }
  50% {
    opacity: 0.5;
  }
}

@media (max-width: 768px) {
  .profile-list-container {
    .page-header {
      flex-direction: column;
      align-items: flex-start;
      gap: 16px;
    }
    
    .page-title {
      font-size: 24px;
    }
    
    .profiles-grid {
      grid-template-columns: 1fr;
    }
    
    .empty-state {
      padding: 40px 20px;
      
      .cat-icon {
        font-size: 80px !important;
      }
    }
  }
}
</style>
