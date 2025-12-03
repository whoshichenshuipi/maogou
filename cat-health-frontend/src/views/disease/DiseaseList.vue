<template>
  <div class="disease-list-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <h1 class="page-title">
          <span class="title-icon">💊</span>
          疾病知识库
        </h1>
        <p class="page-subtitle">了解常见猫咪疾病，预防和治疗</p>
      </div>
    </div>

    <!-- 搜索和筛选 -->
    <div class="filter-section">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索疾病名称、症状..."
        clearable
        size="large"
        class="search-input"
        @input="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>

      <el-radio-group v-model="selectedType" @change="handleTypeChange" size="large">
        <el-radio-button value="">全部</el-radio-button>
        <el-radio-button value="遗传性">遗传性</el-radio-button>
        <el-radio-button value="先天性">先天性</el-radio-button>
        <el-radio-button value="传染性">传染性</el-radio-button>
        <el-radio-button value="其他">其他</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 疾病卡片列表 -->
    <div class="diseases-grid" v-loading="loading">
      <el-card 
        v-for="disease in filteredDiseases" 
        :key="disease.id" 
        class="disease-card"
        shadow="hover"
        @click="goToDetail(disease.id)"
      >
        <div class="card-header">
          <h3 class="disease-name">{{ disease.name }}</h3>
          <el-tag :type="getTypeColor(disease.type)" size="small">
            {{ disease.type }}
          </el-tag>
        </div>

        <div class="card-severity">
          <span class="severity-label">严重程度：</span>
          <el-rate v-model="disease.severity" disabled size="small" />
        </div>

        <div class="card-content">
          <div class="info-item">
            <span class="info-icon">🔍</span>
            <span class="info-label">症状：</span>
            <span class="info-text">{{ truncate(disease.symptoms, 60) }}</span>
          </div>

          <div class="info-item">
            <span class="info-icon">💡</span>
            <span class="info-label">预防：</span>
            <span class="info-text">{{ truncate(disease.prevention, 60) }}</span>
          </div>

          <div class="info-item" v-if="disease.treatment">
            <span class="info-icon">💊</span>
            <span class="info-label">治疗：</span>
            <span class="info-text">{{ truncate(disease.treatment, 60) }}</span>
          </div>
        </div>

        <div class="card-footer">
          <el-button type="primary" text size="small">
            查看详情
            <el-icon class="el-icon--right"><ArrowRight /></el-icon>
          </el-button>
        </div>
      </el-card>

      <!-- 空状态 -->
      <div class="empty-state" v-if="filteredDiseases.length === 0 && !loading">
        <div class="empty-icon">🔍</div>
        <div class="empty-text">未找到相关疾病</div>
        <div class="empty-desc">试试其他关键词或筛选条件</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, ArrowRight } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/api/request'

const router = useRouter()

interface Disease {
  id: number
  name: string
  type: string
  severity: number
  symptoms: string
  prevention: string
  treatment?: string
}

const diseases = ref<Disease[]>([])
const selectedType = ref('')
const searchKeyword = ref('')
const loading = ref(false)

// 加载疾病列表
const loadDiseases = async () => {
  loading.value = true
  try {
    const data: any = await request.get('/diseases')
    diseases.value = Array.isArray(data) ? data : []
    console.log('💊 加载了', diseases.value.length, '个疾病')
  } catch (error) {
    console.error('加载疾病列表失败:', error)
    ElMessage.error('加载疾病列表失败')
  } finally {
    loading.value = false
  }
}

// 过滤疾病列表
const filteredDiseases = computed(() => {
  let result = diseases.value

  // 类型筛选
  if (selectedType.value) {
    result = result.filter(d => d.type === selectedType.value)
  }

  // 关键词搜索
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(d =>
      d.name.toLowerCase().includes(keyword) ||
      d.symptoms.toLowerCase().includes(keyword) ||
      (d.treatment && d.treatment.toLowerCase().includes(keyword))
    )
  }

  return result
})

// 截断文本
const truncate = (text: string, length: number) => {
  if (!text) return ''
  return text.length > length ? text.substring(0, length) + '...' : text
}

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

// 搜索处理
const handleSearch = () => {
  // 搜索在computed中处理
}

// 类型变更处理
const handleTypeChange = () => {
  // 筛选在computed中处理
}

// 跳转到详情页
const goToDetail = (id: number) => {
  router.push(`/diseases/${id}`)
}

onMounted(() => {
  loadDiseases()
})
</script>

<style scoped lang="scss">
.disease-list-container {
  padding: 0;
  
  .page-header {
    background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
    padding: 40px;
    border-radius: 0 0 24px 24px;
    margin-bottom: 32px;
    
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
  
  .filter-section {
    padding: 0 40px;
    margin-bottom: 24px;
    display: flex;
    flex-direction: column;
    gap: 16px;
    
    .search-input {
      max-width: 600px;
    }
  }
  
  .diseases-grid {
    padding: 0 40px 40px;
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
    gap: 24px;
    
    .disease-card {
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
      }
      
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        margin-bottom: 16px;
        
        .disease-name {
          font-size: 20px;
          font-weight: 600;
          color: var(--text-primary);
          margin: 0;
          flex: 1;
        }
      }
      
      .card-severity {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 16px;
        padding-bottom: 16px;
        border-bottom: 1px solid var(--border-color);
        
        .severity-label {
          font-size: 14px;
          color: var(--text-secondary);
        }
      }
      
      .card-content {
        display: flex;
        flex-direction: column;
        gap: 12px;
        margin-bottom: 16px;
        
        .info-item {
          display: flex;
          align-items: flex-start;
          gap: 6px;
          font-size: 14px;
          line-height: 1.6;
          
          .info-icon {
            font-size: 16px;
            flex-shrink: 0;
          }
          
          .info-label {
            font-weight: 600;
            color: var(--text-secondary);
            flex-shrink: 0;
          }
          
          .info-text {
            color: var(--text-regular);
            flex: 1;
          }
        }
      }
      
      .card-footer {
        padding-top: 16px;
        border-top: 1px solid var(--border-color);
        text-align: right;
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
  .disease-list-container {
    .page-header {
      padding: 24px 20px;
      
      .page-title {
        font-size: 24px;
      }
    }
    
    .filter-section,
    .diseases-grid {
      padding: 0 20px 20px;
    }
    
    .diseases-grid {
      grid-template-columns: 1fr;
    }
  }
}
</style>
