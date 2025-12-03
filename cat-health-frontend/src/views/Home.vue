<template>
  <div class="home-container">
    <!-- 欢迎横幅 -->
    <div class="welcome-banner">
      <div class="banner-content">
        <div class="banner-left">
          <h1 class="banner-title">
            <span class="wave-emoji">👋</span>
            欢迎回来，铲屎官！
          </h1>
          <p class="banner-subtitle">让我们一起守护喵星人的健康 🐱💕</p>
          <div class="banner-actions">
            <el-button type="primary" size="large" @click="goTo('/profiles/add')">
              <el-icon><Plus /></el-icon>
              添加我的猫咪
            </el-button>
            <el-button size="large" plain @click="goTo('/breeds')">
              浏览品种
            </el-button>
          </div>
        </div>
        <div class="banner-right">
          <div class="cat-illustration">🐈</div>
        </div>
      </div>
    </div>
    
    <!-- 统计卡片 -->
    <div class="stats-section">
      <el-row :gutter="24">
        <el-col :xs="12" :sm="12" :md="6" v-for="(stat, index) in stats" :key="index">
          <div class="stat-card fade-in" :style="`animation-delay: ${index * 0.1}s`" @click="goTo(stat.link)">
            <div class="stat-icon" :style="`background: ${stat.color}`">
              {{ stat.icon }}
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
            <el-icon class="stat-arrow"><ArrowRight /></el-icon>
          </div>
        </el-col>
      </el-row>
    </div>
    
    <!-- 快速入口 -->
    <div class="quick-access-section">
      <h2 class="section-title">
        <span class="title-icon">⚡</span>
        快速入口
      </h2>
      <el-row :gutter="20">
        <el-col :xs="12" :sm="12" :md="8" :lg="6" v-for="(item, index) in quickAccess" :key="index">
          <div class="quick-card fade-in" :style="`animation-delay: ${index * 0.1}s`" @click="goTo(item.path)">
            <div class="quick-icon" :style="`background: ${item.gradient}`">
              {{ item.icon }}
            </div>
            <div class="quick-title">{{ item.title }}</div>
            <div class="quick-desc">{{ item.desc }}</div>
          </div>
        </el-col>
      </el-row>
    </div>
    
    <!-- 广告位 -->
    <div class="ad-section">
      <el-card class="ad-card">
        <div class="ad-content">
          <div class="ad-icon">📢</div>
          <div class="ad-text">广告位招租</div>
          <div class="ad-desc">联系我们投放广告</div>
        </div>
      </el-card>
    </div>

    <!-- 最近活动 -->
    <div class="recent-section">
      <h2 class="section-title">
        <span class="title-icon">📋</span>
        最近活动
      </h2>
      <el-card class="activities-card">
        <el-timeline>
          <el-timeline-item
            v-for="(activity, index) in recentActivities"
            :key="index"
            :timestamp="activity.time"
            :color="activity.color"
          >
            <div class="activity-content">
              <span class="activity-icon">{{ activity.icon }}</span>
              <span class="activity-text">{{ activity.text }}</span>
            </div>
          </el-timeline-item>
        </el-timeline>
        
        <div class="empty-state" v-if="recentActivities.length === 0">
          <div class="empty-icon">📝</div>
          <div class="empty-text">暂无活动记录</div>
          <div class="empty-description">开始添加您的猫咪档案吧！</div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Plus, ArrowRight } from '@element-plus/icons-vue'
import request from '@/api/request'

const router = useRouter()

const goTo = (path: string) => {
  router.push(path)
}

// 统计数据
const stats = ref([
  {
    icon: '🐱',
    value: '0',
    label: '猫咪品种',
    color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    link: '/breeds'
  },
  {
    icon: '💊',
    value: '0',
    label: '疾病信息',
    color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    link: '/diseases'
  },
  {
    icon: '📁',
    value: '0',
    label: '我的猫咪',
    color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    link: '/profiles'
  },
  {
    icon: '📊',
    value: '0',
    label: '健康记录',
    color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
    link: '/profiles'
  }
])

// 加载统计数据
const loadStats = async () => {
  console.log('🔄 开始加载统计数据...')
  console.log('📍 API Base URL:', import.meta.env.VITE_API_BASE_URL)
  
  // 获取品种数量
  try {
    console.log('📊 正在获取品种数据...')
    const breeds: any = await request.get('/breeds')
    console.log('✅ 品种API响应:', breeds)
    console.log('📝 品种数据类型:', typeof breeds, '是否为数组:', Array.isArray(breeds))
    
    if (Array.isArray(breeds)) {
      stats.value[0].value = breeds.length.toString()
      console.log(`🐱 品种数量已更新: ${breeds.length}`)
    } else {
      console.warn('⚠️ 品种数据不是数组:', breeds)
    }
  } catch (error) {
    console.error('❌ 获取品种数据失败:', error)
  }
  
  // 获取疾病数量
  try {
    console.log('📊 正在获取疾病数据...')
    const diseases: any = await request.get('/diseases')
    console.log('✅ 疾病API响应:', diseases)
    console.log('📝 疾病数据类型:', typeof diseases, '是否为数组:', Array.isArray(diseases))
    
    if (Array.isArray(diseases)) {
      stats.value[1].value = diseases.length.toString()
      console.log(`💊 疾病数量已更新: ${diseases.length}`)
    } else {
      console.warn('⚠️ 疾病数据不是数组:', diseases)
    }
  } catch (error) {
    console.error('❌ 获取疾病数据失败:', error)
  }
  
  // 获取我的猫咪数量
  try {
    console.log('📊 正在获取猫咪档案数据...')
    const profiles: any = await request.get('/profiles')
    console.log('✅ 档案API响应:', profiles)
    
    if (Array.isArray(profiles)) {
      stats.value[2].value = profiles.length.toString()
      stats.value[3].value = profiles.length.toString()
      console.log(`📁 猫咪档案数量: ${profiles.length}`)
    }
  } catch (profileError: any) {
    console.log('📁 档案接口暂未实现（这是正常的）', profileError?.response?.status)
  }
  
  console.log('✅ 统计数据加载完成！')
  console.log('📊 当前统计值:', {
    品种: stats.value[0].value,
    疾病: stats.value[1].value,
    猫咪: stats.value[2].value,
    记录: stats.value[3].value
  })
}

onMounted(() => {
  loadStats()
})

// 快速入口
const quickAccess = ref([
  {
    icon: '🔍',
    title: '品种查询',
    desc: '查找猫咪品种信息',
    path: '/breeds',
    gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
  },
  {
    icon: '🏥',
    title: '疾病百科',
    desc: '了解常见疾病',
    path: '/diseases',
    gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
  },
  {
    icon: '➕',
    title: '添加猫咪',
    desc: '创建健康档案',
    path: '/profiles/add',
    gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)'
  },
  {
    icon: '📸',
    title: '3D解剖',
    desc: '查看身体结构',
    path: '/3d-view',
    gradient: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)'
  }
])

// 最近活动
const recentActivities = ref([
  {
    icon: '🎉',
    text: '欢迎使用猫咪健康管理系统',
    time: '刚刚',
    color: '#667eea'
  },
  {
    icon: '📚',
    text: '系统已加载18个猫咪品种数据',
    time: '刚刚',
    color: '#43e97b'
  },
  {
    icon: '💊',
    text: '系统已加载20条疾病信息',
    time: '刚刚',
    color: '#f5576c'
  },
  {
    icon: '🧬',
    text: '3D解剖模型已加载11个身体部位',
    time: '刚刚',
    color: '#4facfe'
  }
])
</script>

<style scoped lang="scss">
.home-container {
  padding: 0;
  
  // 欢迎横幅
  .welcome-banner {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    padding: 60px 40px;
    border-radius: 0 0 32px 32px;
    margin-bottom: 32px;
    box-shadow: 0 8px 24px rgba(102, 126, 234, 0.2);
    
    .banner-content {
      max-width: 1200px;
      margin: 0 auto;
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 40px;
    }
    
    .banner-left {
      flex: 1;
    }
    
    .banner-title {
      font-size: 42px;
      color: white;
      margin-bottom: 16px;
      display: flex;
      align-items: center;
      gap: 12px;
      
      .wave-emoji {
        display: inline-block;
        animation: wave 2s infinite;
      }
    }
    
    .banner-subtitle {
      font-size: 18px;
      color: rgba(255, 255, 255, 0.9);
      margin-bottom: 32px;
    }
    
    .banner-actions {
      display: flex;
      gap: 16px;
    }
    
    .banner-right {
      .cat-illustration {
        font-size: 120px;
        animation: float 3s ease-in-out infinite;
      }
    }
  }
  
  // 统计卡片
  .stats-section {
    padding: 0 40px;
    margin-bottom: 40px;
    
    .stat-card {
      background: white;
      border-radius: 16px;
      padding: 24px;
      display: flex;
      align-items: center;
      gap: 16px;
      cursor: pointer;
      transition: all 0.3s;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
      position: relative;
      overflow: hidden;
      
      &::before {
        content: '';
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        height: 4px;
        background: linear-gradient(90deg, var(--primary-color), var(--accent-color));
      }
      
      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
      }
      
      .stat-icon {
        width: 64px;
        height: 64px;
        border-radius: 16px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 32px;
        flex-shrink: 0;
      }
      
      .stat-content {
        flex: 1;
        
        .stat-value {
          font-size: 32px;
          font-weight: bold;
          color: var(--text-primary);
          line-height: 1;
          margin-bottom: 8px;
        }
        
        .stat-label {
          font-size: 14px;
          color: var(--text-secondary);
        }
      }
      
      .stat-arrow {
        font-size: 20px;
        color: var(--text-placeholder);
        transition: all 0.3s;
      }
      
      &:hover .stat-arrow {
        color: var(--primary-color);
        transform: translateX(4px);
      }
    }
  }
  
  // 快速入口
  .quick-access-section {
    padding: 0 40px;
    margin-bottom: 40px;
    
    .section-title {
      font-size: 24px;
      font-weight: 600;
      color: var(--text-primary);
      margin-bottom: 24px;
      display: flex;
      align-items: center;
      gap: 12px;
      
      .title-icon {
        font-size: 28px;
      }
    }
    
    .quick-card {
      background: white;
      border-radius: 16px;
      padding: 24px;
      text-align: center;
      cursor: pointer;
      transition: all 0.3s;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
      margin-bottom: 20px;
      
      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
      }
      
      .quick-icon {
        width: 64px;
        height: 64px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 32px;
        margin: 0 auto 16px;
      }
      
      .quick-title {
        font-size: 16px;
        font-weight: 600;
        color: var(--text-primary);
        margin-bottom: 8px;
      }
      
      .quick-desc {
        font-size: 14px;
        color: var(--text-secondary);
      }
    }
  }
  
  // 广告位
  .ad-section {
    padding: 0 40px 32px;
    
    .ad-card {
      border-radius: 16px;
      background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
      border: 2px dashed #ff9a76;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 8px 24px rgba(252, 182, 159, 0.3);
      }
      
      :deep(.el-card__body) {
        padding: 40px;
      }
      
      .ad-content {
        text-align: center;
        
        .ad-icon {
          font-size: 48px;
          margin-bottom: 16px;
          animation: bounce 2s infinite;
        }
        
        .ad-text {
          font-size: 24px;
          font-weight: 600;
          color: #d84315;
          margin-bottom: 8px;
          display: block;
        }
        
        .ad-desc {
          font-size: 14px;
          color: #ff6f00;
        }
      }
    }
  }
  
  // 最近活动
  .recent-section {
    padding: 0 40px 40px;
    
    .section-title {
      font-size: 24px;
      font-weight: 600;
      color: var(--text-primary);
      margin-bottom: 24px;
      display: flex;
      align-items: center;
      gap: 12px;
      
      .title-icon {
        font-size: 28px;
      }
    }
    
    .activities-card {
      border-radius: 16px;
      
      .activity-content {
        display: flex;
        align-items: center;
        gap: 12px;
        
        .activity-icon {
          font-size: 20px;
        }
        
        .activity-text {
          font-size: 14px;
          color: var(--text-regular);
        }
      }
      
      .empty-state {
        text-align: center;
        padding: 60px 20px;
        
        .empty-icon {
          font-size: 64px;
          margin-bottom: 16px;
        }
        
        .empty-text {
          font-size: 18px;
          font-weight: 600;
          color: var(--text-primary);
          margin-bottom: 8px;
        }
        
        .empty-description {
          font-size: 14px;
          color: var(--text-secondary);
        }
      }
    }
  }
}

// 动画
@keyframes wave {
  0%, 100% {
    transform: rotate(0deg);
  }
  25% {
    transform: rotate(20deg);
  }
  75% {
    transform: rotate(-20deg);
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

@keyframes fade-in {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes bounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

.fade-in {
  animation: fade-in 0.6s ease-out forwards;
  opacity: 0;
}

// 响应式
@media (max-width: 768px) {
  .home-container {
    .welcome-banner {
      padding: 40px 20px;
      
      .banner-content {
        flex-direction: column;
        text-align: center;
      }
      
      .banner-title {
        font-size: 32px;
        justify-content: center;
      }
      
      .banner-subtitle {
        font-size: 16px;
      }
      
      .banner-actions {
        justify-content: center;
      }
      
      .cat-illustration {
        font-size: 80px;
      }
    }
    
    .stats-section,
    .quick-access-section,
    .recent-section {
      padding: 0 20px 32px;
    }
    
    .section-title {
      font-size: 20px;
    }
  }
}
</style>
