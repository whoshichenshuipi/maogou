<template>
  <div class="disease-detail-container" v-loading="loading">
    <!-- 头部导航 -->
    <div class="detail-header">
      <el-button @click="goBack" circle>
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
    </div>

    <div class="detail-content" v-if="disease">
      <!-- 疾病标题卡片 -->
      <el-card class="title-card">
        <div class="title-section">
          <h1 class="disease-name">{{ disease.name }}</h1>
          <div class="title-meta">
            <el-tag :type="getTypeColor(disease.type)" size="large">
              {{ disease.type }}
            </el-tag>
            <div class="severity-box">
              <span class="severity-label">严重程度：</span>
              <el-rate v-model="disease.severity" disabled />
            </div>
          </div>
        </div>
      </el-card>

      <!-- 详细信息 -->
      <el-row :gutter="24">
        <!-- 左侧主要内容 -->
        <el-col :xs="24" :lg="16">
          <el-card class="info-card" v-if="disease.symptoms">
            <template #header>
              <div class="card-header">
                <span class="card-icon">🔍</span>
                <span class="card-title">主要症状</span>
              </div>
            </template>
            <p class="info-text">{{ disease.symptoms }}</p>
          </el-card>

          <el-card class="info-card" v-if="disease.treatment">
            <template #header>
              <div class="card-header">
                <span class="card-icon">💊</span>
                <span class="card-title">治疗方法</span>
              </div>
            </template>
            <p class="info-text">{{ disease.treatment }}</p>
          </el-card>

          <el-card class="info-card" v-if="disease.prevention">
            <template #header>
              <div class="card-header">
                <span class="card-icon">💡</span>
                <span class="card-title">预防措施</span>
              </div>
            </template>
            <p class="info-text">{{ disease.prevention }}</p>
          </el-card>
        </el-col>

        <!-- 右侧信息栏 -->
        <el-col :xs="24" :lg="8">
          <el-card class="side-card">
            <template #header>
              <div class="card-header">
                <span class="card-icon">📋</span>
                <span class="card-title">疾病信息</span>
              </div>
            </template>
            
            <div class="info-list">
              <div class="info-item">
                <span class="info-label">疾病类型</span>
                <el-tag :type="getTypeColor(disease.type)">{{ disease.type }}</el-tag>
              </div>
              
              <div class="info-item">
                <span class="info-label">严重程度</span>
                <el-rate v-model="disease.severity" disabled size="small" />
              </div>
              
              <div class="info-item" v-if="disease.affectedBreeds && disease.affectedBreeds.length > 0">
                <span class="info-label">易感品种</span>
                <div class="breeds-list">
                  <el-tag 
                    v-for="breedId in disease.affectedBreeds" 
                    :key="breedId"
                    size="small"
                    style="margin: 4px;"
                  >
                    {{ getBreedName(breedId) }}
                  </el-tag>
                </div>
              </div>
            </div>
          </el-card>

          <el-card class="tips-card">
            <template #header>
              <div class="card-header">
                <span class="card-icon">⚠️</span>
                <span class="card-title">重要提示</span>
              </div>
            </template>
            
            <el-alert
              title="就医建议"
              type="warning"
              :closable="false"
              show-icon
            >
              <p>如果您的猫咪出现相关症状，请及时咨询专业兽医，不要自行用药。</p>
            </el-alert>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/api/request'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const disease = ref<any>(null)
const breeds = ref<any[]>([])

// 获取类型颜色
const getTypeColor = (type: string) => {
  const colorMap: Record<string, string> = {
    '遗传性': 'danger',
    '先天性': 'warning',
    '传染性': 'info',
    '其他': ''
  }
  return colorMap[type] || ''
}

// 获取品种名称
const getBreedName = (breedId: number) => {
  const breed = breeds.value.find(b => b.id === breedId)
  return breed ? breed.name : `品种${breedId}`
}

// 加载疾病详情
const loadDisease = async () => {
  loading.value = true
  try {
    const data: any = await request.get(`/diseases/${route.params.id}`)
    disease.value = data
  } catch (error) {
    console.error('加载疾病详情失败:', error)
    ElMessage.error('加载疾病详情失败')
    goBack()
  } finally {
    loading.value = false
  }
}

// 加载品种列表（用于显示易感品种名称）
const loadBreeds = async () => {
  try {
    const data: any = await request.get('/breeds')
    breeds.value = Array.isArray(data) ? data : []
  } catch (error) {
    console.error('加载品种列表失败:', error)
  }
}

// 返回
const goBack = () => {
  router.push('/diseases')
}

onMounted(() => {
  loadBreeds()
  loadDisease()
})
</script>

<style scoped lang="scss">
.disease-detail-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 40px 20px;
  
  .detail-header {
    margin-bottom: 24px;
  }
  
  .detail-content {
    .title-card {
      margin-bottom: 24px;
      background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
      border: none;
      
      :deep(.el-card__body) {
        padding: 40px;
      }
      
      .title-section {
        .disease-name {
          font-size: 36px;
          font-weight: 700;
          color: white;
          margin: 0 0 20px 0;
        }
        
        .title-meta {
          display: flex;
          align-items: center;
          gap: 24px;
          
          .severity-box {
            display: flex;
            align-items: center;
            gap: 8px;
            
            .severity-label {
              color: rgba(255, 255, 255, 0.9);
              font-size: 16px;
            }
          }
        }
      }
    }
    
    .info-card {
      margin-bottom: 24px;
      border-radius: 12px;
      
      .card-header {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 18px;
        font-weight: 600;
        
        .card-icon {
          font-size: 24px;
        }
      }
      
      .info-text {
        font-size: 16px;
        line-height: 1.8;
        color: var(--text-regular);
        margin: 0;
      }
    }
    
    .side-card {
      margin-bottom: 24px;
      border-radius: 12px;
      
      .card-header {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 18px;
        font-weight: 600;
        
        .card-icon {
          font-size: 24px;
        }
      }
      
      .info-list {
        display: flex;
        flex-direction: column;
        gap: 20px;
        
        .info-item {
          display: flex;
          flex-direction: column;
          gap: 8px;
          
          .info-label {
            font-size: 14px;
            font-weight: 600;
            color: var(--text-secondary);
          }
          
          .breeds-list {
            display: flex;
            flex-wrap: wrap;
          }
        }
      }
    }
    
    .tips-card {
      border-radius: 12px;
      
      .card-header {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 18px;
        font-weight: 600;
        
        .card-icon {
          font-size: 24px;
        }
      }
      
      p {
        margin: 0;
        line-height: 1.6;
      }
    }
  }
}

@media (max-width: 768px) {
  .disease-detail-container {
    padding: 20px 16px;
    
    .title-card {
      :deep(.el-card__body) {
        padding: 24px 20px;
      }
      
      .title-section {
        .disease-name {
          font-size: 24px;
        }
        
        .title-meta {
          flex-direction: column;
          align-items: flex-start;
          gap: 12px;
        }
      }
    }
  }
}
</style>
