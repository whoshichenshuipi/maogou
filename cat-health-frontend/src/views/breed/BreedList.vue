<template>
  <div class="breed-list-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">
        <span class="title-icon">🐱</span>
        猫咪品种百科
      </h1>
      <p class="page-subtitle">探索不同品种的可爱猫咪</p>
    </div>
    
    <!-- 搜索和筛选 -->
    <div class="filter-section">
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索品种名称..."
          @input="handleSearch"
          clearable
          size="large"
          class="search-input"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>
      
      <div class="filter-bar">
        <el-space wrap>
          <span class="filter-label">筛选：</span>
          <el-tag
            :type="activeFilter === 'all' ? 'primary' : 'info'"
            :effect="activeFilter === 'all' ? 'dark' : 'plain'"
            @click="filterBreeds('all')"
            class="filter-tag"
          >
            全部 ({{ allBreeds.length }})
          </el-tag>
          <el-tag
            :type="activeFilter === 'easy' ? 'success' : 'info'"
            :effect="activeFilter === 'easy' ? 'dark' : 'plain'"
            @click="filterBreeds('easy')"
            class="filter-tag"
          >
            容易饲养
          </el-tag>
          <el-tag
            :type="activeFilter === 'medium' ? 'warning' : 'info'"
            :effect="activeFilter === 'medium' ? 'dark' : 'plain'"
            @click="filterBreeds('medium')"
            class="filter-tag"
          >
            中等难度
          </el-tag>
          <el-tag
            :type="activeFilter === 'hard' ? 'danger' : 'info'"
            :effect="activeFilter === 'hard' ? 'dark' : 'plain'"
            @click="filterBreeds('hard')"
            class="filter-tag"
          >
            饲养困难
          </el-tag>
        </el-space>
      </div>
    </div>

    <!-- 主要内容区 -->
    <div class="main-content">
      <!-- 品种卡片列表 -->
      <div class="breeds-grid" v-loading="loading">
      <div
        v-for="(breed, index) in breeds"
        :key="breed.id"
        class="breed-card fade-in"
        :style="`animation-delay: ${index * 0.05}s`"
        @click="goToDetail(breed.id)"
      >
        <div class="card-image">
          <div class="cat-placeholder">
            {{ getCatEmoji(index) }}
          </div>
          <div class="image-overlay">
            <el-icon :size="32"><View /></el-icon>
            <span>查看详情</span>
          </div>
        </div>
        
        <div class="card-content">
          <div class="breed-header">
            <h3 class="breed-name">{{ breed.nameZh }}</h3>
            <el-tag :type="getDifficultyType(breed.difficulty)" size="small">
              {{ getDifficultyText(breed.difficulty) }}
            </el-tag>
          </div>
          
          <p class="breed-name-en">{{ breed.nameEn }}</p>
          
          <div class="breed-desc" v-if="breed.description">
            {{ breed.description.substring(0, 60) }}{{ breed.description.length > 60 ? '...' : '' }}
          </div>
          
          <div class="breed-stats">
            <div class="stat-item">
              <span class="stat-icon">💪</span>
              <span class="stat-label">体格</span>
              <el-rate v-model="breed.difficulty" disabled size="small" />
            </div>
          </div>
          
          <div class="breed-footer">
            <div class="breed-tags">
              <el-tag v-if="breed.relatedDiseases && breed.relatedDiseases.length > 0" size="small" type="warning">
                <el-icon><WarningFilled /></el-icon>
                {{ breed.relatedDiseases.length }} 个健康风险
              </el-tag>
            </div>
            <el-icon class="arrow-icon"><ArrowRight /></el-icon>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div class="empty-state" v-if="!loading && breeds.length === 0">
        <div class="empty-icon">🔍</div>
        <div class="empty-text">没有找到匹配的品种</div>
        <div class="empty-description">试试其他搜索词或调整筛选条件</div>
        <el-button type="primary" @click="resetFilters" style="margin-top: 16px">
          重置筛选
        </el-button>
      </div>
    </div>

    <!-- 侧边广告位 -->
    <div class="sidebar-ad">
        <el-card class="ad-card">
          <div class="ad-content">
            <div class="ad-icon">📢</div>
            <div class="ad-text">广告位招租</div>
            <div class="ad-desc">联系我们投放广告</div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { breedApi } from '@/api/breed'
import type { Breed } from '@/types'
import { ElMessage } from 'element-plus'
import { Search, View, ArrowRight, WarningFilled } from '@element-plus/icons-vue'

const router = useRouter()
const breeds = ref<Breed[]>([])
const allBreeds = ref<Breed[]>([])
const searchKeyword = ref('')
const activeFilter = ref('all')
const loading = ref(false)

const catEmojis = ['😺', '😸', '😹', '😻', '😼', '😽', '🙀', '😿']

const loadBreeds = async () => {
  loading.value = true
  try {
    const data = await breedApi.getBreeds()
    breeds.value = data
    allBreeds.value = data
  } catch (error) {
    ElMessage.error('加载品种列表失败')
  } finally {
    loading.value = false
  }
}

const filterBreeds = (type: string) => {
  activeFilter.value = type
  
  if (type === 'all') {
    breeds.value = allBreeds.value
  } else if (type === 'easy') {
    breeds.value = allBreeds.value.filter(b => b.difficulty <= 2)
  } else if (type === 'medium') {
    breeds.value = allBreeds.value.filter(b => b.difficulty === 3)
  } else if (type === 'hard') {
    breeds.value = allBreeds.value.filter(b => b.difficulty >= 4)
  }
  
  // 如果有搜索关键词，应用搜索过滤
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    breeds.value = breeds.value.filter(b => 
      b.nameZh.toLowerCase().includes(keyword) || 
      b.nameEn.toLowerCase().includes(keyword)
    )
  }
}

const resetFilters = () => {
  searchKeyword.value = ''
  activeFilter.value = 'all'
  breeds.value = allBreeds.value
}

const getCatEmoji = (index: number) => {
  return catEmojis[index % catEmojis.length]
}

const getDifficultyType = (difficulty: number) => {
  if (difficulty <= 2) return 'success'
  if (difficulty === 3) return 'warning'
  return 'danger'
}

const getDifficultyText = (difficulty: number) => {
  if (difficulty <= 2) return '容易饲养'
  if (difficulty === 3) return '中等难度'
  return '饲养困难'
}

const handleSearch = () => {
  filterBreeds(activeFilter.value)
}

const goToDetail = (id: number) => {
  router.push(`/breeds/${id}`)
}

onMounted(() => {
  loadBreeds()
})
</script>

<style scoped lang="scss">
.breed-list-container {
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
  
  .filter-section {
    margin-bottom: 32px;
    
    .search-bar {
      margin-bottom: 20px;
      
      .search-input {
        max-width: 600px;
      }
    }
    
    .filter-bar {
      display: flex;
      align-items: center;
      gap: 12px;
      flex-wrap: wrap;
      
      .filter-label {
        font-size: 14px;
        font-weight: 500;
        color: var(--text-secondary);
      }
      
      .filter-tag {
        cursor: pointer;
        transition: all 0.3s;
        
        &:hover {
          transform: translateY(-2px);
        }
      }
    }
  }
  
  .main-content {
    display: flex;
    gap: 24px;
    align-items: flex-start;
  }
  
  .breeds-grid {
    flex: 1;
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 24px;
    margin-bottom: 32px;
  }
  
  .sidebar-ad {
    width: 300px;
    flex-shrink: 0;
    position: sticky;
    top: 20px;
    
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
      
      .ad-content {
        text-align: center;
        padding: 20px;
        
        .ad-icon {
          font-size: 48px;
          margin-bottom: 16px;
          animation: bounce 2s infinite;
        }
        
        .ad-text {
          font-size: 20px;
          font-weight: 600;
          color: #d84315;
          margin-bottom: 8px;
          display: block;
        }
        
        .ad-desc {
          font-size: 13px;
          color: #ff6f00;
        }
      }
    }
  }
  
  .breed-card {
    background: white;
    border-radius: 16px;
    overflow: hidden;
    cursor: pointer;
    transition: all 0.3s;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    
    &:hover {
      transform: translateY(-8px);
      box-shadow: 0 12px 24px rgba(0, 0, 0, 0.12);
      
      .image-overlay {
        opacity: 1;
      }
    }
    
    .card-image {
      position: relative;
      height: 200px;
      background: linear-gradient(135deg, #f5f7fa 0%, #e8ebff 100%);
      display: flex;
      align-items: center;
      justify-content: center;
      overflow: hidden;
      
      .cat-placeholder {
        font-size: 80px;
        animation: float 3s ease-in-out infinite;
      }
      
      .image-overlay {
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background: rgba(102, 126, 234, 0.9);
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        gap: 8px;
        color: white;
        opacity: 0;
        transition: opacity 0.3s;
        
        span {
          font-size: 14px;
          font-weight: 500;
        }
      }
    }
    
    .card-content {
      padding: 20px;
      
      .breed-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-bottom: 8px;
        
        .breed-name {
          font-size: 18px;
          font-weight: 600;
          color: var(--text-primary);
          margin: 0;
        }
      }
      
      .breed-name-en {
        font-size: 14px;
        color: var(--text-secondary);
        margin: 0 0 12px 0;
      }
      
      .breed-desc {
        font-size: 13px;
        color: var(--text-regular);
        line-height: 1.6;
        margin-bottom: 16px;
        min-height: 40px;
      }
      
      .breed-stats {
        margin-bottom: 16px;
        padding: 12px;
        background: var(--bg-primary);
        border-radius: 8px;
        
        .stat-item {
          display: flex;
          align-items: center;
          gap: 8px;
          
          .stat-icon {
            font-size: 16px;
          }
          
          .stat-label {
            font-size: 13px;
            color: var(--text-secondary);
            margin-right: 8px;
          }
        }
      }
      
      .breed-footer {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding-top: 16px;
        border-top: 1px solid var(--border-lighter);
        
        .breed-tags {
          flex: 1;
        }
        
        .arrow-icon {
          font-size: 20px;
          color: var(--text-placeholder);
          transition: all 0.3s;
        }
      }
    }
    
    &:hover .arrow-icon {
      color: var(--primary-color);
      transform: translateX(4px);
    }
  }
  
  .empty-state {
    text-align: center;
    padding: 60px 20px;
    
    .empty-icon {
      font-size: 64px;
      margin-bottom: 16px;
      opacity: 0.5;
    }
    
    .empty-text {
      font-size: 18px;
      font-weight: 500;
      color: var(--text-primary);
      margin-bottom: 8px;
    }
    
    .empty-description {
      font-size: 14px;
      color: var(--text-secondary);
    }
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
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

@media (max-width: 768px) {
  .breed-list-container {
    .page-title {
      font-size: 24px;
    }
    
    .main-content {
      flex-direction: column;
    }
    
    .sidebar-ad {
      width: 100%;
      position: static;
    }
    
    .breeds-grid {
      grid-template-columns: 1fr;
      gap: 16px;
    }
    
    .card-image {
      height: 160px;
      
      .cat-placeholder {
        font-size: 60px;
      }
    }
  }
}
</style>
