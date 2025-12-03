<template>
  <div class="medical-records-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <el-page-header @back="goBack">
        <template #content>
          <div class="header-title">
            <span class="avatar">{{ avatar }}</span>
            <div>
              <h1>{{ catName }} 的就诊记录</h1>
              <p class="subtitle">记录就医历史和健康档案</p>
            </div>
          </div>
        </template>
      </el-page-header>
      
      <el-button type="primary" @click="showAddDialog = true">
        <el-icon><Plus /></el-icon>
        添加就诊记录
      </el-button>
    </div>
    
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">🏥</div>
            <div class="stat-info">
              <div class="stat-value">{{ records.length }}</div>
              <div class="stat-label">总就诊次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">💊</div>
            <div class="stat-info">
              <div class="stat-value">{{ medicationCount }}</div>
              <div class="stat-label">用药记录</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">🔬</div>
            <div class="stat-info">
              <div class="stat-value">{{ examinationCount }}</div>
              <div class="stat-label">检查项目</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 就诊记录列表 -->
    <el-card shadow="never" class="records-card">
      <template #header>
        <span>就诊记录</span>
      </template>
      
      <!-- 空状态 -->
      <el-empty v-if="records.length === 0" description="暂无就诊记录">
        <el-button type="primary" @click="showAddDialog = true">添加第一条记录</el-button>
      </el-empty>
      
      <!-- 记录列表 -->
      <el-timeline v-else>
        <el-timeline-item
          v-for="record in records"
          :key="record.id"
          :timestamp="formatDate(record.visitDate)"
          placement="top"
        >
          <el-card shadow="hover" class="record-item">
            <div class="record-header">
              <div class="record-title">
                <h3>{{ record.diagnosis }}</h3>
                <el-tag :type="getSeverityType(record.severity)" size="small">
                  {{ record.severity }}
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
                <span class="label">🏥 医院：</span>
                <span class="value">{{ record.hospital }}</span>
              </div>
              <div class="detail-item">
                <span class="label">👨‍⚕️ 医生：</span>
                <span class="value">{{ record.doctor || '未记录' }}</span>
              </div>
              <div class="detail-item">
                <span class="label">🩺 症状：</span>
                <span class="value">{{ record.symptoms }}</span>
              </div>
              <div class="detail-item" v-if="record.treatment">
                <span class="label">💉 治疗：</span>
                <span class="value">{{ record.treatment }}</span>
              </div>
              <div class="detail-item" v-if="record.medication">
                <span class="label">💊 用药：</span>
                <span class="value">{{ record.medication }}</span>
              </div>
              <div class="detail-item" v-if="record.cost">
                <span class="label">💰 费用：</span>
                <span class="value">¥{{ record.cost }}</span>
              </div>
              <div class="detail-item" v-if="record.followUpDate">
                <span class="label">📅 复诊日期：</span>
                <span class="value">{{ formatDate(record.followUpDate) }}</span>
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
      :title="editingRecord ? '编辑就诊记录' : '添加就诊记录'"
      width="700px"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="就诊日期" prop="visitDate">
          <el-date-picker
            v-model="formData.visitDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="医院名称" prop="hospital">
          <el-input v-model="formData.hospital" placeholder="如：XX宠物医院" />
        </el-form-item>
        
        <el-form-item label="医生姓名">
          <el-input v-model="formData.doctor" placeholder="如：李医生" />
        </el-form-item>
        
        <el-form-item label="症状描述" prop="symptoms">
          <el-input
            v-model="formData.symptoms"
            type="textarea"
            :rows="2"
            placeholder="描述猫咪的症状"
          />
        </el-form-item>
        
        <el-form-item label="诊断结果" prop="diagnosis">
          <el-input v-model="formData.diagnosis" placeholder="医生诊断" />
        </el-form-item>
        
        <el-form-item label="严重程度" prop="severity">
          <el-select v-model="formData.severity" placeholder="请选择" style="width: 100%">
            <el-option label="轻微" value="轻微" />
            <el-option label="一般" value="一般" />
            <el-option label="严重" value="严重" />
            <el-option label="危急" value="危急" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="治疗方案">
          <el-input
            v-model="formData.treatment"
            type="textarea"
            :rows="2"
            placeholder="治疗措施"
          />
        </el-form-item>
        
        <el-form-item label="用药情况">
          <el-input
            v-model="formData.medication"
            type="textarea"
            :rows="2"
            placeholder="药品名称、用量、用法"
          />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="费用">
              <el-input
                v-model.number="formData.cost"
                type="number"
                placeholder="金额"
              >
                <template #prepend>¥</template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="复诊日期">
              <el-date-picker
                v-model="formData.followUpDate"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="备注">
          <el-input
            v-model="formData.notes"
            type="textarea"
            :rows="3"
            placeholder="其他需要记录的信息"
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
import { Plus, Edit, Delete } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const formRef = ref<FormInstance>()

const catId = computed(() => parseInt(route.params.id as string))
const catName = ref('')
const avatar = ref('🐱')
const records = ref<any[]>([])
const showAddDialog = ref(false)
const editingRecord = ref<any>(null)

// 表单数据
const formData = ref({
  visitDate: '',
  hospital: '',
  doctor: '',
  symptoms: '',
  diagnosis: '',
  severity: '一般',
  treatment: '',
  medication: '',
  cost: null as number | null,
  followUpDate: '',
  notes: ''
})

// 验证规则
const rules = {
  visitDate: [{ required: true, message: '请选择就诊日期', trigger: 'change' }],
  hospital: [{ required: true, message: '请输入医院名称', trigger: 'blur' }],
  symptoms: [{ required: true, message: '请描述症状', trigger: 'blur' }],
  diagnosis: [{ required: true, message: '请输入诊断结果', trigger: 'blur' }],
  severity: [{ required: true, message: '请选择严重程度', trigger: 'change' }]
}

// 统计数据
const medicationCount = computed(() => records.value.filter(r => r.medication).length)
const examinationCount = computed(() => records.value.length)

// 获取严重程度类型
const getSeverityType = (severity: string) => {
  const typeMap: any = {
    '轻微': 'success',
    '一般': 'info',
    '严重': 'warning',
    '危急': 'danger'
  }
  return typeMap[severity] || 'info'
}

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

// 加载就诊记录
const loadRecords = () => {
  const key = `medicalRecords_${catId.value}`
  const data = JSON.parse(localStorage.getItem(key) || '[]')
  records.value = data.sort((a: any, b: any) => 
    new Date(b.visitDate).getTime() - new Date(a.visitDate).getTime()
  )
}

// 保存记录
const saveRecord = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate((valid) => {
    if (valid) {
      const key = `medicalRecords_${catId.value}`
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
    visitDate: record.visitDate,
    hospital: record.hospital,
    doctor: record.doctor || '',
    symptoms: record.symptoms,
    diagnosis: record.diagnosis,
    severity: record.severity,
    treatment: record.treatment || '',
    medication: record.medication || '',
    cost: record.cost,
    followUpDate: record.followUpDate || '',
    notes: record.notes || ''
  }
  showAddDialog.value = true
}

// 删除记录
const deleteRecord = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这条就诊记录吗？', '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const key = `medicalRecords_${catId.value}`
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
    visitDate: '',
    hospital: '',
    doctor: '',
    symptoms: '',
    diagnosis: '',
    severity: '一般',
    treatment: '',
    medication: '',
    cost: null,
    followUpDate: '',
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
.medical-records-container {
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
  .medical-records-container {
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
