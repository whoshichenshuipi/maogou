<template>
  <div class="photo-album-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <el-page-header @back="goBack">
        <template #content>
          <div class="header-title">
            <span class="avatar">{{ avatar }}</span>
            <div>
              <h1>{{ catName }} 的照片相册</h1>
              <p class="subtitle">记录成长的每一个瞬间</p>
            </div>
          </div>
        </template>
      </el-page-header>
      
      <el-button type="primary" @click="showUploadDialog = true">
        <el-icon><Plus /></el-icon>
        上传照片
      </el-button>
    </div>
    
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">📸</div>
            <div class="stat-info">
              <div class="stat-value">{{ photos.length }}</div>
              <div class="stat-label">照片总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">❤️</div>
            <div class="stat-info">
              <div class="stat-value">{{ favoriteCount }}</div>
              <div class="stat-label">收藏照片</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">📅</div>
            <div class="stat-info">
              <div class="stat-value">{{ latestDate }}</div>
              <div class="stat-label">最新更新</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 照片网格 -->
    <el-card shadow="never" class="photos-card">
      <template #header>
        <div class="card-header">
          <span>照片集</span>
          <el-radio-group v-model="viewMode" size="small">
            <el-radio-button label="grid">网格</el-radio-button>
            <el-radio-button label="list">列表</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      
      <!-- 空状态 -->
      <el-empty v-if="photos.length === 0" description="还没有上传照片">
        <el-button type="primary" @click="showUploadDialog = true">上传第一张照片</el-button>
      </el-empty>
      
      <!-- 网格视图 -->
      <div v-else-if="viewMode === 'grid'" class="photo-grid">
        <div
          v-for="photo in photos"
          :key="photo.id"
          class="photo-item"
          @click="viewPhoto(photo)"
        >
          <div class="photo-wrapper">
            <div class="photo-placeholder">
              <span class="placeholder-icon">{{ photo.emoji }}</span>
              <div class="photo-overlay">
                <el-icon :size="40" class="view-icon"><ZoomIn /></el-icon>
              </div>
            </div>
            <div class="photo-actions">
              <el-button
                :icon="photo.isFavorite ? 'StarFilled' : 'Star'"
                size="small"
                circle
                @click.stop="toggleFavorite(photo.id)"
              />
              <el-button
                icon="Delete"
                size="small"
                circle
                type="danger"
                @click.stop="deletePhoto(photo.id)"
              />
            </div>
          </div>
          <div class="photo-info">
            <p class="photo-title">{{ photo.title }}</p>
            <p class="photo-date">{{ formatDate(photo.date) }}</p>
          </div>
        </div>
      </div>
      
      <!-- 列表视图 -->
      <el-table v-else :data="photos" style="width: 100%">
        <el-table-column label="照片" width="100">
          <template #default="{ row }">
            <div class="table-photo-placeholder">
              <span>{{ row.emoji }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="date" label="拍摄日期" width="150">
          <template #default="{ row }">
            {{ formatDate(row.date) }}
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button size="small" text @click="viewPhoto(row)">
              <el-icon><View /></el-icon>
              查看
            </el-button>
            <el-button size="small" text @click="editPhoto(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button size="small" text type="danger" @click="deletePhoto(row.id)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 上传/编辑对话框 -->
    <el-dialog
      v-model="showUploadDialog"
      :title="editingPhoto ? '编辑照片' : '上传照片'"
      width="500px"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="照片" prop="emoji">
          <el-select v-model="formData.emoji" placeholder="选择一个表情代替照片">
            <el-option label="😸 微笑猫" value="😸" />
            <el-option label="😺 开心猫" value="😺" />
            <el-option label="😻 爱心眼猫" value="😻" />
            <el-option label="😼 调皮猫" value="😼" />
            <el-option label="😽 亲亲猫" value="😽" />
            <el-option label="🙀 惊讶猫" value="🙀" />
            <el-option label="😿 哭泣猫" value="😿" />
            <el-option label="😾 生气猫" value="😾" />
            <el-option label="🐱 猫脸" value="🐱" />
            <el-option label="🐈 猫" value="🐈" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="标题" prop="title">
          <el-input v-model="formData.title" placeholder="给照片起个标题" />
        </el-form-item>
        
        <el-form-item label="拍摄日期" prop="date">
          <el-date-picker
            v-model="formData.date"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="描述">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="记录这一刻的故事..."
          />
        </el-form-item>
        
        <el-form-item label="收藏">
          <el-switch v-model="formData.isFavorite" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showUploadDialog = false">取消</el-button>
        <el-button type="primary" @click="savePhoto">保存</el-button>
      </template>
    </el-dialog>
    
    <!-- 查看照片对话框 -->
    <el-dialog
      v-model="showViewDialog"
      :title="viewingPhoto?.title"
      width="600px"
    >
      <div v-if="viewingPhoto" class="photo-detail">
        <div class="large-photo-placeholder">
          <span class="large-emoji">{{ viewingPhoto.emoji }}</span>
        </div>
        <div class="photo-meta">
          <p><strong>📅 拍摄日期：</strong>{{ formatDate(viewingPhoto.date) }}</p>
          <p v-if="viewingPhoto.description">
            <strong>📝 描述：</strong>{{ viewingPhoto.description }}
          </p>
          <p>
            <strong>❤️ 收藏：</strong>
            <el-tag :type="viewingPhoto.isFavorite ? 'danger' : 'info'" size="small">
              {{ viewingPhoto.isFavorite ? '已收藏' : '未收藏' }}
            </el-tag>
          </p>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showViewDialog = false">关闭</el-button>
        <el-button type="primary" @click="editPhoto(viewingPhoto)">编辑</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'
import { Plus, Edit, Delete, View, ZoomIn } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const formRef = ref<FormInstance>()

const catId = computed(() => parseInt(route.params.id as string))
const catName = ref('')
const avatar = ref('🐱')
const photos = ref<any[]>([])
const showUploadDialog = ref(false)
const showViewDialog = ref(false)
const editingPhoto = ref<any>(null)
const viewingPhoto = ref<any>(null)
const viewMode = ref('grid')

// 表单数据
const formData = ref({
  emoji: '😸',
  title: '',
  date: '',
  description: '',
  isFavorite: false
})

// 验证规则
const rules = {
  emoji: [{ required: true, message: '请选择表情', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  date: [{ required: true, message: '请选择日期', trigger: 'change' }]
}

// 统计数据
const favoriteCount = computed(() => photos.value.filter(p => p.isFavorite).length)
const latestDate = computed(() => {
  if (photos.value.length === 0) return '-'
  const latest = photos.value[0]
  return formatDate(latest.date)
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

// 加载猫咪信息
const loadCatInfo = () => {
  const profiles = JSON.parse(localStorage.getItem('catProfiles') || '[]')
  const profile = profiles.find((p: any) => p.id === catId.value)
  if (profile) {
    catName.value = profile.name
    avatar.value = profile.gender === 'male' ? '🐱' : '🐈'
  }
}

// 加载照片
const loadPhotos = () => {
  const key = `photoAlbum_${catId.value}`
  const data = JSON.parse(localStorage.getItem(key) || '[]')
  photos.value = data.sort((a: any, b: any) => 
    new Date(b.date).getTime() - new Date(a.date).getTime()
  )
}

// 保存照片
const savePhoto = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate((valid) => {
    if (valid) {
      const key = `photoAlbum_${catId.value}`
      const data = JSON.parse(localStorage.getItem(key) || '[]')
      
      if (editingPhoto.value) {
        // 编辑
        const index = data.findIndex((p: any) => p.id === editingPhoto.value.id)
        if (index !== -1) {
          data[index] = {
            ...data[index],
            ...formData.value,
            updatedAt: new Date().toISOString()
          }
        }
        ElMessage.success('更新成功')
      } else {
        // 新增
        const newPhoto = {
          id: Date.now(),
          catId: catId.value,
          ...formData.value,
          createdAt: new Date().toISOString()
        }
        data.push(newPhoto)
        ElMessage.success('上传成功')
      }
      
      localStorage.setItem(key, JSON.stringify(data))
      loadPhotos()
      showUploadDialog.value = false
      resetForm()
    }
  })
}

// 查看照片
const viewPhoto = (photo: any) => {
  viewingPhoto.value = photo
  showViewDialog.value = true
}

// 编辑照片
const editPhoto = (photo: any) => {
  showViewDialog.value = false
  editingPhoto.value = photo
  formData.value = {
    emoji: photo.emoji,
    title: photo.title,
    date: photo.date,
    description: photo.description || '',
    isFavorite: photo.isFavorite
  }
  showUploadDialog.value = true
}

// 切换收藏
const toggleFavorite = (id: number) => {
  const key = `photoAlbum_${catId.value}`
  const data = JSON.parse(localStorage.getItem(key) || '[]')
  const index = data.findIndex((p: any) => p.id === id)
  
  if (index !== -1) {
    data[index].isFavorite = !data[index].isFavorite
    localStorage.setItem(key, JSON.stringify(data))
    loadPhotos()
    
    ElMessage.success(data[index].isFavorite ? '已收藏' : '取消收藏')
  }
}

// 删除照片
const deletePhoto = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这张照片吗？', '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const key = `photoAlbum_${catId.value}`
    const data = JSON.parse(localStorage.getItem(key) || '[]')
    const filtered = data.filter((p: any) => p.id !== id)
    localStorage.setItem(key, JSON.stringify(filtered))
    
    loadPhotos()
    ElMessage.success('删除成功')
  } catch {
    // 取消
  }
}

// 重置表单
const resetForm = () => {
  editingPhoto.value = null
  formData.value = {
    emoji: '😸',
    title: '',
    date: '',
    description: '',
    isFavorite: false
  }
  formRef.value?.resetFields()
}

// 返回
const goBack = () => {
  router.push(`/profiles/${catId.value}`)
}

onMounted(() => {
  loadCatInfo()
  loadPhotos()
})
</script>

<style scoped lang="scss">
.photo-album-container {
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
        font-size: 24px;
        font-weight: 600;
        margin: 0 0 4px 0;
      }
      
      .subtitle {
        font-size: 14px;
        color: var(--text-secondary);
        margin: 0;
      }
    }
  }
  
  .stats-row {
    margin-bottom: 20px;
    
    .stat-card {
      .stat-content {
        display: flex;
        align-items: center;
        gap: 16px;
        
        .stat-icon {
          font-size: 40px;
        }
        
        .stat-info {
          .stat-value {
            font-size: 32px;
            font-weight: 600;
            color: var(--el-color-primary);
            line-height: 1;
            margin-bottom: 8px;
          }
          
          .stat-label {
            font-size: 14px;
            color: var(--text-secondary);
          }
        }
      }
    }
  }
  
  .photos-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    
    .photo-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
      gap: 20px;
      
      .photo-item {
        cursor: pointer;
        transition: transform 0.3s;
        
        &:hover {
          transform: translateY(-4px);
          
          .photo-overlay {
            opacity: 1;
          }
        }
        
        .photo-wrapper {
          position: relative;
          
          .photo-placeholder {
            width: 100%;
            aspect-ratio: 1;
            background: linear-gradient(135deg, #f5f7fa 0%, #e8ebff 100%);
            border-radius: 12px;
            display: flex;
            align-items: center;
            justify-content: center;
            position: relative;
            overflow: hidden;
            
            .placeholder-icon {
              font-size: 64px;
            }
            
            .photo-overlay {
              position: absolute;
              inset: 0;
              background: rgba(0, 0, 0, 0.4);
              display: flex;
              align-items: center;
              justify-content: center;
              opacity: 0;
              transition: opacity 0.3s;
              
              .view-icon {
                color: white;
              }
            }
          }
          
          .photo-actions {
            position: absolute;
            top: 8px;
            right: 8px;
            display: flex;
            gap: 8px;
            opacity: 0;
            transition: opacity 0.3s;
          }
          
          &:hover .photo-actions {
            opacity: 1;
          }
        }
        
        .photo-info {
          padding: 12px 4px;
          
          .photo-title {
            font-size: 14px;
            font-weight: 500;
            margin: 0 0 4px 0;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }
          
          .photo-date {
            font-size: 12px;
            color: var(--text-secondary);
            margin: 0;
          }
        }
      }
    }
    
    .table-photo-placeholder {
      width: 60px;
      height: 60px;
      background: linear-gradient(135deg, #f5f7fa 0%, #e8ebff 100%);
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 32px;
    }
  }
  
  .photo-detail {
    .large-photo-placeholder {
      width: 100%;
      aspect-ratio: 4/3;
      background: linear-gradient(135deg, #f5f7fa 0%, #e8ebff 100%);
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 20px;
      
      .large-emoji {
        font-size: 120px;
      }
    }
    
    .photo-meta {
      p {
        margin: 12px 0;
        line-height: 1.8;
        
        strong {
          color: var(--text-secondary);
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .photo-album-container {
    .page-header {
      flex-direction: column;
      gap: 16px;
    }
    
    .stats-row {
      .el-col {
        margin-bottom: 12px;
      }
    }
    
    .photo-grid {
      grid-template-columns: repeat(auto-fill, minmax(150px, 1fr)) !important;
    }
  }
}
</style>
