<template>
  <div class="vaccine-records-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <el-page-header @back="goBack">
        <template #content>
          <div class="header-title">
            <span class="avatar">{{ avatar }}</span>
            <div>
              <h1>{{ catName }} 的疫苗记录</h1>
              <p class="subtitle">管理疫苗接种历史</p>
            </div>
          </div>
        </template>
      </el-page-header>
      
      <el-button type="primary" @click="showAddDialog = true">
        <el-icon><Plus /></el-icon>
        添加疫苗记录
      </el-button>
    </div>
    
    <!-- 疫苗统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">💉</div>
            <div class="stat-info">
              <div class="stat-value">{{ records.length }}</div>
              <div class="stat-label">总接种次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">✅</div>
            <div class="stat-info">
              <div class="stat-value">{{ completedCount }}</div>
              <div class="stat-label">已完成接种</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">⏰</div>
            <div class="stat-info">
              <div class="stat-value">{{ upcomingCount }}</div>
              <div class="stat-label">待接种提醒</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 疫苗记录列表 -->
    <el-card shadow="never" class="records-card">
      <template #header>
        <div class="card-header">
          <span>疫苗记录</span>
          <el-radio-group v-model="filterType" size="small">
            <el-radio-button label="all">全部</el-radio-button>
            <el-radio-button label="completed">已接种</el-radio-button>
            <el-radio-button label="upcoming">待接种</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      
      <!-- 空状态 -->
      <el-empty v-if="filteredRecords.length === 0" description="暂无疫苗记录">
        <el-button type="primary" @click="showAddDialog = true">添加第一条记录</el-button>
      </el-empty>
      
      <!-- 记录列表 -->
      <el-timeline v-else>
        <el-timeline-item
          v-for="record in filteredRecords"
          :key="record.id"
          :timestamp="formatDate(record.vaccineDate)"
          placement="top"
          :type="record.isCompleted ? 'success' : 'primary'"
          :icon="record.isCompleted ? Check : Clock"
        >
          <el-card shadow="hover" class="record-item">
            <div class="record-header">
              <div class="record-title">
                <h3>{{ record.vaccineName }}</h3>
                <el-tag :type="record.isCompleted ? 'success' : 'warning'" size="small">
                  {{ record.isCompleted ? '已接种' : '待接种' }}
                </el-tag>
              </div>
              <div class="record-actions">
                <el-button size="small" text @click="editRecord(record)">
                  <el-icon><Edit /></el-icon>
                  编辑
                </el-button>
                <el-button size="small" text type="danger" @click="deleteRecord(record.id)">
                  <el-icon><Delete /></el-icon>
                  删除
                </el-button>
              </div>
            </div>
            
            <div class="record-details">
              <div class="detail-item">
                <span class="label">🏥 接种地点：</span>
                <span class="value">{{ record.location || '未记录' }}</span>
              </div>
              <div class="detail-item">
                <span class="label">👨‍⚕️ 兽医：</span>
                <span class="value">{{ record.veterinarian || '未记录' }}</span>
              </div>
              <div class="detail-item">
                <span class="label">📦 批次号：</span>
                <span class="value">{{ record.batchNumber || '未记录' }}</span>
              </div>
              <div class="detail-item" v-if="record.nextDueDate">
                <span class="label">⏰ 下次接种：</span>
                <span class="value">{{ formatDate(record.nextDueDate) }}</span>
              </div>
              <div class="detail-item" v-if="record.notes">
                <span class="label">📝 备注：</span>
                <span class="value">{{ record.notes }}</span>
              </div>
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-card>
    
    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="showAddDialog"
      :title="editingRecord ? '编辑疫苗记录' : '添加疫苗记录'"
      width="600px"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="疫苗名称" prop="vaccineName">
          <el-select
            v-model="formData.vaccineName"
            placeholder="请选择疫苗"
            filterable
            allow-create
            style="width: 100%"
          >
            <el-option label="猫三联疫苗" value="猫三联疫苗" />
            <el-option label="狂犬疫苗" value="狂犬疫苗" />
            <el-option label="猫白血病疫苗" value="猫白血病疫苗" />
            <el-option label="猫杯状病毒疫苗" value="猫杯状病毒疫苗" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="接种日期" prop="vaccineDate">
          <el-date-picker
            v-model="formData.vaccineDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="接种状态" prop="isCompleted">
          <el-radio-group v-model="formData.isCompleted">
            <el-radio :label="true">已接种</el-radio>
            <el-radio :label="false">待接种</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="接种地点">
          <el-input v-model="formData.location" placeholder="如：XX宠物医院" />
        </el-form-item>
        
        <el-form-item label="兽医姓名">
          <el-input v-model="formData.veterinarian" placeholder="如：张医生" />
        </el-form-item>
        
        <el-form-item label="批次号">
          <el-input v-model="formData.batchNumber" placeholder="疫苗批次号" />
        </el-form-item>
        
        <el-form-item label="下次接种">
          <el-date-picker
            v-model="formData.nextDueDate"
            type="date"
            placeholder="选择下次接种日期"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="备注">
          <el-input
            v-model="formData.notes"
            type="textarea"
            :rows="3"
            placeholder="记录接种反应、注意事项等"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="saveRecord">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'
import { Plus, Edit, Delete, Check, Clock } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const formRef = ref<FormInstance>()

const catId = computed(() => parseInt(route.params.id as string))
const catName = ref('')
const avatar = ref('🐱')
const records = ref<any[]>([])
const showAddDialog = ref(false)
const editingRecord = ref<any>(null)
const filterType = ref('all')

// 表单数据
const formData = ref({
  vaccineName: '',
  vaccineDate: '',
  isCompleted: true,
  location: '',
  veterinarian: '',
  batchNumber: '',
  nextDueDate: '',
  notes: ''
})

// 验证规则
const rules = {
  vaccineName: [{ required: true, message: '请输入疫苗名称', trigger: 'blur' }],
  vaccineDate: [{ required: true, message: '请选择接种日期', trigger: 'change' }],
  isCompleted: [{ required: true, message: '请选择接种状态', trigger: 'change' }]
}

// 统计数据
const completedCount = computed(() => records.value.filter(r => r.isCompleted).length)
const upcomingCount = computed(() => records.value.filter(r => !r.isCompleted).length)

// 过滤记录
const filteredRecords = computed(() => {
  if (filterType.value === 'all') return records.value
  if (filterType.value === 'completed') return records.value.filter(r => r.isCompleted)
  return records.value.filter(r => !r.isCompleted)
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

// 加载疫苗记录
const loadRecords = () => {
  const key = `vaccineRecords_${catId.value}`
  const data = JSON.parse(localStorage.getItem(key) || '[]')
  records.value = data.sort((a: any, b: any) => 
    new Date(b.vaccineDate).getTime() - new Date(a.vaccineDate).getTime()
  )
}

// 保存记录
const saveRecord = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate((valid) => {
    if (valid) {
      const key = `vaccineRecords_${catId.value}`
      const data = JSON.parse(localStorage.getItem(key) || '[]')
      
      if (editingRecord.value) {
        // 编辑
        const index = data.findIndex((r: any) => r.id === editingRecord.value.id)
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
        const newRecord = {
          id: Date.now(),
          catId: catId.value,
          ...formData.value,
          createdAt: new Date().toISOString()
        }
        data.push(newRecord)
        ElMessage.success('添加成功')
      }
      
      localStorage.setItem(key, JSON.stringify(data))
      loadRecords()
      showAddDialog.value = false
      resetForm()
    }
  })
}

// 编辑记录
const editRecord = (record: any) => {
  editingRecord.value = record
  formData.value = {
    vaccineName: record.vaccineName,
    vaccineDate: record.vaccineDate,
    isCompleted: record.isCompleted,
    location: record.location || '',
    veterinarian: record.veterinarian || '',
    batchNumber: record.batchNumber || '',
    nextDueDate: record.nextDueDate || '',
    notes: record.notes || ''
  }
  showAddDialog.value = true
}

// 删除记录
const deleteRecord = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这条疫苗记录吗？', '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const key = `vaccineRecords_${catId.value}`
    const data = JSON.parse(localStorage.getItem(key) || '[]')
    const filtered = data.filter((r: any) => r.id !== id)
    localStorage.setItem(key, JSON.stringify(filtered))
    
    loadRecords()
    ElMessage.success('删除成功')
  } catch {
    // 取消
  }
}

// 重置表单
const resetForm = () => {
  editingRecord.value = null
  formData.value = {
    vaccineName: '',
    vaccineDate: '',
    isCompleted: true,
    location: '',
    veterinarian: '',
    batchNumber: '',
    nextDueDate: '',
    notes: ''
  }
  formRef.value?.resetFields()
}

// 返回
const goBack = () => {
  router.push(`/profiles/${catId.value}`)
}

onMounted(() => {
  loadCatInfo()
  loadRecords()
})
</script>

<style scoped lang="scss">
.vaccine-records-container {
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
  
  .records-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    
    .record-item {
      margin-bottom: 12px;
      
      .record-header {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        margin-bottom: 16px;
        
        .record-title {
          display: flex;
          align-items: center;
          gap: 12px;
          
          h3 {
            font-size: 18px;
            font-weight: 600;
            margin: 0;
          }
        }
        
        .record-actions {
          display: flex;
          gap: 8px;
        }
      }
      
      .record-details {
        .detail-item {
          padding: 8px 0;
          font-size: 14px;
          
          .label {
            color: var(--text-secondary);
          }
          
          .value {
            color: var(--text-primary);
            margin-left: 8px;
          }
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .vaccine-records-container {
    .page-header {
      flex-direction: column;
      gap: 16px;
    }
    
    .stats-row {
      .el-col {
        margin-bottom: 12px;
      }
    }
  }
}
</style>
