<template>
  <div class="anatomy-3d-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">
        <span class="title-icon">🔬</span>
        猫咪3D解剖图
      </h1>
      <p class="page-subtitle">交互式查看猫咪身体结构</p>
    </div>
    
    <!-- 3D视图区域 -->
    <div class="viewer-section">
      <el-row :gutter="24">
        <!-- 左侧：3D视图 -->
        <el-col :xs="24" :lg="16">
          <el-card class="viewer-card" shadow="never">
            <!-- 3D查看器 -->
            <div class="viewer-container">
              <Simple3DViewer 
                ref="viewerRef"
                :view-mode="viewMode" 
                :is-rotating="isRotating"
                @part-clicked="handlePartClick"
              />
            </div>
            
            <!-- 使用提示 -->
            <div class="viewer-tips">
              <el-space wrap>
                <el-tag type="info" size="small">🖱️ 拖动旋转</el-tag>
                <el-tag type="info" size="small">🔍 滚轮缩放</el-tag>
                <el-tag type="info" size="small">👆 右键平移</el-tag>
                <el-tag type="success" size="small">👉 点击部位高亮</el-tag>
              </el-space>
            </div>
            
            <!-- 控制面板 -->
            <div class="controls">
              <el-button-group>
                <el-button 
                  :icon="isRotating ? VideoPause : VideoPlay"
                  @click="toggleRotation"
                >
                  {{ isRotating ? '暂停旋转' : '自动旋转' }}
                </el-button>
                <el-button :icon="RefreshLeft" @click="resetView">重置视图</el-button>
              </el-button-group>
              
              <div class="view-modes">
                <span class="mode-label">视图模式：</span>
                <el-radio-group v-model="viewMode" size="small">
                  <el-radio-button label="normal">正常</el-radio-button>
                  <el-radio-button label="xray">透视</el-radio-button>
                  <el-radio-button label="skeleton">骨骼</el-radio-button>
                </el-radio-group>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <!-- 右侧：部位列表 -->
        <el-col :xs="24" :lg="8">
          <el-card class="parts-card" shadow="never">
            <template #header>
              <div class="card-header">
                <span>身体部位</span>
                <el-input
                  v-model="searchText"
                  placeholder="搜索部位..."
                  :prefix-icon="Search"
                  size="small"
                  clearable
                />
              </div>
            </template>
            
            <div class="parts-list">
              <div 
                v-for="part in filteredParts" 
                :key="part.id"
                :data-part-id="part.id"
                class="part-item"
                :class="{ active: selectedPart?.id === part.id }"
                @click="selectPart(part)"
              >
                <div class="part-icon">{{ part.icon }}</div>
                <div class="part-info">
                  <div class="part-name">{{ part.nameZh }}</div>
                  <div class="part-name-en">{{ part.nameEn }}</div>
                </div>
                <el-icon class="part-arrow"><ArrowRight /></el-icon>
              </div>
            </div>
          </el-card>
          
          <!-- 部位详情 -->
          <el-card v-if="selectedPart" class="detail-card" shadow="never">
            <template #header>
              <div class="detail-header">
                <span>{{ selectedPart.icon }} {{ selectedPart.nameZh }}</span>
              </div>
            </template>
            
            <div class="detail-content">
              <div class="detail-item">
                <div class="detail-label">英文名</div>
                <div class="detail-value">{{ selectedPart.nameEn }}</div>
              </div>
              
              <div class="detail-item">
                <div class="detail-label">功能</div>
                <div class="detail-value">{{ selectedPart.function || '暂无描述' }}</div>
              </div>
              
              <div class="detail-item">
                <div class="detail-label">常见疾病</div>
                <div class="detail-value">
                  <el-tag 
                    v-for="disease in selectedPart.commonDiseases" 
                    :key="disease"
                    size="small"
                    class="disease-tag"
                  >
                    {{ disease }}
                  </el-tag>
                  <span v-if="!selectedPart.commonDiseases?.length" class="text-secondary">
                    暂无
                  </span>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <!-- 快速链接 -->
    <div class="quick-links-section">
      <h2 class="section-title">
        <span class="title-icon">🔗</span>
        相关资源
      </h2>
      <el-row :gutter="20">
        <el-col :xs="12" :sm="6">
          <div class="link-card" @click="goTo('/breeds')">
            <div class="link-icon">🐱</div>
            <div class="link-title">品种百科</div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="link-card" @click="goTo('/diseases')">
            <div class="link-icon">💊</div>
            <div class="link-title">疾病知识</div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="link-card">
            <div class="link-icon">📚</div>
            <div class="link-title">护理指南</div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="link-card">
            <div class="link-icon">🏥</div>
            <div class="link-title">健康检查</div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { 
  Search, 
  ArrowRight, 
  VideoPlay, 
  VideoPause, 
  RefreshLeft 
} from '@element-plus/icons-vue'
import Simple3DViewer from '@/components/3D/Simple3DViewer.vue'

const router = useRouter()

const viewerRef = ref()
const viewMode = ref('normal')
const searchText = ref('')
const selectedPart = ref<any>(null)
const isRotating = ref(false)

// 身体部位数据（示例）
const bodyParts = ref([
  {
    id: 0,
    icon: '🐱',
    nameZh: '身体',
    nameEn: 'Body',
    function: '猫咪的主要躯干部位，包含重要的内脏器官',
    commonDiseases: ['内脏疾病', '肌肉损伤']
  },
  {
    id: 1,
    icon: '👁️',
    nameZh: '眼睛',
    nameEn: 'Eyes',
    function: '视觉器官，猫咪拥有优秀的夜视能力',
    commonDiseases: ['结膜炎', '角膜炎', '白内障']
  },
  {
    id: 2,
    icon: '😺',
    nameZh: '头部',
    nameEn: 'Head',
    function: '包含大脑、感官器官的重要部位',
    commonDiseases: ['头部创伤', '脑震荡']
  },
  {
    id: 3,
    icon: '🤍',
    nameZh: '腹部',
    nameEn: 'Belly',
    function: '柔软的腹部，触感温暖，是猫咪的敏感区域',
    commonDiseases: ['胃肠疾病', '腹部肿胀']
  },
  {
    id: 4,
    icon: '👂',
    nameZh: '耳朵',
    nameEn: 'Ears',
    function: '听觉器官，能听到超声波',
    commonDiseases: ['耳螨', '中耳炎', '外耳炎']
  },
  {
    id: 5,
    icon: '👃',
    nameZh: '鼻子',
    nameEn: 'Nose',
    function: '嗅觉器官，嗅觉敏锐',
    commonDiseases: ['鼻炎', '鼻塞']
  },
  {
    id: 6,
    icon: '🦷',
    nameZh: '牙齿',
    nameEn: 'Teeth',
    function: '咀嚼和捕猎工具',
    commonDiseases: ['牙结石', '牙龈炎', '口腔溃疡']
  },
  {
    id: 7,
    icon: '❤️',
    nameZh: '心脏',
    nameEn: 'Heart',
    function: '循环系统核心器官',
    commonDiseases: ['心肌病', '心脏病']
  },
  {
    id: 8,
    icon: '🫁',
    nameZh: '肺部',
    nameEn: 'Lungs',
    function: '呼吸器官',
    commonDiseases: ['肺炎', '哮喘']
  },
  {
    id: 9,
    icon: '🦴',
    nameZh: '骨骼',
    nameEn: 'Skeleton',
    function: '支撑和保护身体',
    commonDiseases: ['骨折', '关节炎']
  },
  {
    id: 10,
    icon: '🐾',
    nameZh: '爪子',
    nameEn: 'Paws',
    function: '行走、攀爬和抓握',
    commonDiseases: ['甲沟炎', '脚垫炎']
  }
])

const filteredParts = computed(() => {
  if (!searchText.value) return bodyParts.value
  
  return bodyParts.value.filter(part => 
    part.nameZh.includes(searchText.value) || 
    part.nameEn.toLowerCase().includes(searchText.value.toLowerCase())
  )
})

const selectPart = (part: any) => {
  selectedPart.value = part
  // 通知3D viewer高亮对应部位
  if (viewerRef.value && part) {
    viewerRef.value.highlightPartByName(part.nameEn)
  }
}

// 处理3D模型部位点击
const handlePartClick = (partData: any) => {
  if (partData) {
    // 查找对应的身体部位数据
    const part = bodyParts.value.find(p => 
      p.nameEn.toLowerCase() === partData.nameEn.toLowerCase() ||
      p.nameZh === partData.name
    )
    
    if (part) {
      selectedPart.value = part
      // 滚动到侧边栏显示该部位信息
      setTimeout(() => {
        const partElement = document.querySelector(`[data-part-id="${part.id}"]`)
        partElement?.scrollIntoView({ behavior: 'smooth', block: 'center' })
      }, 100)
    } else {
      // 如果没找到对应数据，显示基本信息
      selectedPart.value = {
        id: 0,
        icon: '👆',
        nameZh: partData.name,
        nameEn: partData.nameEn,
        function: '点击查看详细信息',
        commonDiseases: []
      }
    }
  } else {
    selectedPart.value = null
  }
}

const toggleRotation = () => {
  isRotating.value = !isRotating.value
}

const resetView = () => {
  viewerRef.value?.resetView()
}

const goTo = (path: string) => {
  router.push(path)
}
</script>

<style scoped lang="scss">
.anatomy-3d-container {
  .page-header {
    margin-bottom: 32px;
    
    .page-title {
      font-size: 28px;
      font-weight: 600;
      color: var(--text-primary);
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 8px;
      
      .title-icon {
        font-size: 32px;
      }
    }
    
    .page-subtitle {
      font-size: 16px;
      color: var(--text-secondary);
      margin: 0;
    }
  }
  
  .viewer-section {
    margin-bottom: 40px;
  }
  
  .viewer-card {
    border-radius: 16px;
    
    .viewer-container {
      height: 500px;
      background: linear-gradient(135deg, #f5f7fa 0%, #e8ebff 100%);
      border-radius: 12px;
      overflow: hidden;
    }
    
    .viewer-tips {
      margin-top: 16px;
      padding: 12px;
      background: var(--bg-primary);
      border-radius: 8px;
      text-align: center;
    }
    
    .controls {
      margin-top: 20px;
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 16px;
      padding-top: 20px;
      border-top: 1px solid var(--border-lighter);
      flex-wrap: wrap;
      
      .view-modes {
        display: flex;
        align-items: center;
        gap: 12px;
        
        .mode-label {
          font-size: 14px;
          font-weight: 500;
          color: var(--text-secondary);
        }
      }
    }
  }
  
  .parts-card,
  .detail-card {
    border-radius: 16px;
    margin-bottom: 20px;
    
    .card-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 16px;
      font-weight: 600;
    }
  }
  
  .parts-list {
    max-height: 400px;
    overflow-y: auto;
    
    .part-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s;
      margin-bottom: 8px;
      
      &:hover {
        background: var(--bg-hover);
      }
      
      &.active {
        background: linear-gradient(90deg, #e8ebff 0%, transparent 100%);
        border-left: 3px solid var(--primary-color);
      }
      
      .part-icon {
        font-size: 24px;
        flex-shrink: 0;
      }
      
      .part-info {
        flex: 1;
        
        .part-name {
          font-size: 14px;
          font-weight: 500;
          color: var(--text-primary);
        }
        
        .part-name-en {
          font-size: 12px;
          color: var(--text-secondary);
        }
      }
      
      .part-arrow {
        color: var(--text-placeholder);
        transition: all 0.3s;
      }
      
      &:hover .part-arrow {
        color: var(--primary-color);
        transform: translateX(4px);
      }
    }
  }
  
  .detail-card {
    .detail-header {
      font-weight: 600;
      font-size: 16px;
    }
    
    .detail-content {
      .detail-item {
        margin-bottom: 20px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .detail-label {
          font-size: 12px;
          color: var(--text-secondary);
          margin-bottom: 8px;
        }
        
        .detail-value {
          font-size: 14px;
          color: var(--text-primary);
          line-height: 1.6;
          
          .disease-tag {
            margin-right: 8px;
            margin-bottom: 8px;
          }
          
          .text-secondary {
            color: var(--text-secondary);
          }
        }
      }
    }
  }
  
  .quick-links-section {
    .section-title {
      font-size: 20px;
      font-weight: 600;
      color: var(--text-primary);
      margin-bottom: 20px;
      display: flex;
      align-items: center;
      gap: 12px;
      
      .title-icon {
        font-size: 24px;
      }
    }
    
    .link-card {
      background: white;
      border-radius: 12px;
      padding: 20px;
      text-align: center;
      cursor: pointer;
      transition: all 0.3s;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
      margin-bottom: 20px;
      
      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
      }
      
      .link-icon {
        font-size: 40px;
        margin-bottom: 12px;
      }
      
      .link-title {
        font-size: 14px;
        font-weight: 500;
        color: var(--text-primary);
      }
    }
  }
}

@media (max-width: 768px) {
  .anatomy-3d-container {
    .page-title {
      font-size: 24px;
    }
    
    .viewer-container {
      height: 400px;
    }
    
    .controls {
      flex-direction: column;
      align-items: stretch;
      
      .view-modes {
        justify-content: center;
      }
    }
  }
}
</style>
