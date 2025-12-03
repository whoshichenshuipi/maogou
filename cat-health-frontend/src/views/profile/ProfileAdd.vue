<template>
  <div class="profile-add-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <el-page-header @back="goBack">
        <template #content>
          <h1 class="page-title">
            <span class="title-icon">{{ isEditMode ? '✏️' : '➕' }}</span>
            {{ isEditMode ? '编辑猫咪档案' : '添加我的猫咪' }}
          </h1>
        </template>
      </el-page-header>
      <p class="page-subtitle">{{ isEditMode ? '修改你的喵星人档案信息' : '为你的喵星人创建健康档案' }}</p>
    </div>
    
    <!-- 表单 -->
    <el-card class="form-card" shadow="never">
      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-width="120px"
        size="large"
      >
        <!-- 基本信息 -->
        <div class="form-section">
          <h3 class="section-title">
            <span class="section-icon">📝</span>
            基本信息
          </h3>
          
          <el-form-item label="猫咪名字" prop="name">
            <el-input
              v-model="formData.name"
              placeholder="给你的猫咪起个可爱的名字"
              maxlength="20"
              show-word-limit
            >
              <template #prefix>
                <span>🐱</span>
              </template>
            </el-input>
          </el-form-item>
          
          <el-form-item label="品种" prop="breedId">
            <el-select
              v-model="formData.breedId"
              placeholder="请选择品种"
              filterable
              style="width: 100%"
            >
              <el-option
                v-for="breed in breeds"
                :key="breed.id"
                :label="breed.nameZh"
                :value="breed.id"
              >
                <span>{{ breed.nameZh }}</span>
                <span style="color: var(--text-secondary); font-size: 12px; margin-left: 8px">
                  {{ breed.nameEn }}
                </span>
              </el-option>
            </el-select>
          </el-form-item>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="性别" prop="gender">
                <el-radio-group v-model="formData.gender">
                  <el-radio label="male">
                    <span>🚹 公猫</span>
                  </el-radio>
                  <el-radio label="female">
                    <span>🚺 母猫</span>
                  </el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
            
            <el-col :span="12">
              <el-form-item label="是否绝育" prop="neutered">
                <el-switch
                  v-model="formData.neutered"
                  active-text="已绝育"
                  inactive-text="未绝育"
                />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="出生日期" prop="birthDate">
            <el-date-picker
              v-model="formData.birthDate"
              type="date"
              placeholder="选择出生日期"
              style="width: 100%"
              :disabled-date="disabledDate"
            />
          </el-form-item>
          
          <el-form-item label="毛色" prop="color">
            <el-input
              v-model="formData.color"
              placeholder="例如：橘色、白色、三花等"
            >
              <template #prefix>
                <span>🎨</span>
              </template>
            </el-input>
          </el-form-item>
        </div>
        
        <!-- 体征信息 -->
        <div class="form-section">
          <h3 class="section-title">
            <span class="section-icon">📏</span>
            体征信息
          </h3>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="体重 (kg)" prop="weight">
                <el-input-number
                  v-model="formData.weight"
                  :min="0.1"
                  :max="20"
                  :step="0.1"
                  :precision="1"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            
            <el-col :span="12">
              <el-form-item label="体长 (cm)" prop="length">
                <el-input-number
                  v-model="formData.length"
                  :min="10"
                  :max="100"
                  :step="1"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </div>
        
        <!-- 其他信息 -->
        <div class="form-section">
          <h3 class="section-title">
            <span class="section-icon">💬</span>
            其他信息
          </h3>
          
          <el-form-item label="特殊标记">
            <el-input
              v-model="formData.markings"
              placeholder="描述猫咪的特殊标记或特征"
              type="textarea"
              :rows="3"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
          
          <el-form-item label="备注">
            <el-input
              v-model="formData.notes"
              placeholder="记录任何想说的话..."
              type="textarea"
              :rows="4"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
        </div>
        
        <!-- 提交按钮 -->
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="submitting"
            @click="handleSubmit"
          >
            <el-icon><Check /></el-icon>
            {{ isEditMode ? '更新档案' : '保存档案' }}
          </el-button>
          <el-button size="large" @click="handleReset">
            <el-icon><RefreshLeft /></el-icon>
            重置
          </el-button>
          <el-button size="large" plain @click="goBack">
            取消
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 提示卡片 -->
    <el-card class="tips-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span class="header-icon">💡</span>
          <span>温馨提示</span>
        </div>
      </template>
      <ul class="tips-list">
        <li>🐱 请尽可能准确填写猫咪信息，便于后续健康管理</li>
        <li>📅 出生日期会用于计算猫咪年龄和疫苗提醒</li>
        <li>⚖️ 定期更新体重信息，关注猫咪健康状态</li>
        <li>💉 保存后可添加疫苗、驱虫等健康记录</li>
      </ul>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, type FormInstance } from 'element-plus'
import { Check, RefreshLeft } from '@element-plus/icons-vue'
import { breedApi } from '@/api/breed'
import type { Breed } from '@/types'

const router = useRouter()
const route = useRoute()
const formRef = ref<FormInstance>()
const breeds = ref<Breed[]>([])
const submitting = ref(false)

// 是否编辑模式
const isEditMode = computed(() => !!route.params.id)
const editId = computed(() => isEditMode.value ? parseInt(route.params.id as string) : null)

// 表单数据
const formData = ref({
  name: '',
  breedId: null as number | null,
  gender: 'male',
  neutered: false,
  birthDate: '',
  color: '',
  weight: null as number | null,
  length: null as number | null,
  markings: '',
  notes: ''
})

// 表单验证规则
const rules = {
  name: [
    { required: true, message: '请输入猫咪名字', trigger: 'blur' },
    { min: 1, max: 20, message: '名字长度在 1 到 20 个字符', trigger: 'blur' }
  ],
  breedId: [
    { required: true, message: '请选择品种', trigger: 'change' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  birthDate: [
    { required: true, message: '请选择出生日期', trigger: 'change' }
  ]
}

// 禁用未来日期
const disabledDate = (time: Date) => {
  return time.getTime() > Date.now()
}

// 加载品种列表
const loadBreeds = async () => {
  try {
    breeds.value = await breedApi.getBreeds()
  } catch (error) {
    ElMessage.error('加载品种列表失败')
  }
}

// 加载现有档案数据（编辑模式）
const loadProfile = () => {
  if (!isEditMode.value || !editId.value) return
  
  try {
    const data = JSON.parse(localStorage.getItem('catProfiles') || '[]')
    const profile = data.find((p: any) => p.id === editId.value)
    
    if (profile) {
      formData.value = {
        name: profile.name,
        breedId: profile.breedId,
        gender: profile.gender,
        neutered: profile.neutered,
        birthDate: profile.birthDate,
        color: profile.color || '',
        weight: profile.weight,
        length: profile.length,
        markings: profile.markings || '',
        notes: profile.notes || ''
      }
    } else {
      ElMessage.error('档案不存在')
      router.push('/profiles')
    }
  } catch (error) {
    ElMessage.error('加载档案失败')
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate((valid) => {
    if (valid) {
      submitting.value = true
      
      try {
        // 从localStorage获取现有档案
        const existingProfiles = JSON.parse(localStorage.getItem('catProfiles') || '[]')
        
        // 找到对应的品种信息
        const selectedBreed = breeds.value.find(b => b.id === formData.value.breedId)
        
        if (isEditMode.value && editId.value) {
          // 编辑模式 - 更新现有档案
          const index = existingProfiles.findIndex((p: any) => p.id === editId.value)
          if (index !== -1) {
            existingProfiles[index] = {
              ...existingProfiles[index],
              name: formData.value.name,
              breedId: formData.value.breedId,
              breed: selectedBreed?.nameZh || '未知品种',
              gender: formData.value.gender,
              neutered: formData.value.neutered,
              birthDate: formData.value.birthDate,
              color: formData.value.color,
              weight: formData.value.weight,
              length: formData.value.length,
              markings: formData.value.markings,
              notes: formData.value.notes,
              updatedAt: new Date().toISOString()
            }
            
            // 保存到localStorage
            localStorage.setItem('catProfiles', JSON.stringify(existingProfiles))
            
            ElMessage.success({
              message: '✅ 档案更新成功！',
              duration: 2000
            })
            
            submitting.value = false
            
            // 跳转到详情页
            setTimeout(() => {
              router.push(`/profiles/${editId.value}`)
            }, 500)
          }
        } else {
          // 新增模式 - 创建新档案
          const newProfile = {
            id: Date.now(), // 使用时间戳作为ID
            name: formData.value.name,
            breedId: formData.value.breedId,
            breed: selectedBreed?.nameZh || '未知品种',
            gender: formData.value.gender,
            neutered: formData.value.neutered,
            birthDate: formData.value.birthDate,
            color: formData.value.color,
            weight: formData.value.weight,
            length: formData.value.length,
            markings: formData.value.markings,
            notes: formData.value.notes,
            createdAt: new Date().toISOString()
          }
          
          // 添加到数组
          existingProfiles.push(newProfile)
          
          // 保存到localStorage
          localStorage.setItem('catProfiles', JSON.stringify(existingProfiles))
          
          ElMessage.success({
            message: '🎉 猫咪档案创建成功！',
            duration: 2000
          })
          
          submitting.value = false
          
          // 跳转到档案列表
          setTimeout(() => {
            router.push('/profiles')
          }, 500)
        }
      } catch (error) {
        submitting.value = false
        ElMessage.error('保存失败，请重试')
      }
    } else {
      ElMessage.warning('请完善必填信息')
      return false
    }
  })
}

// 重置表单
const handleReset = () => {
  formRef.value?.resetFields()
  ElMessage.info('表单已重置')
}

// 返回
const goBack = () => {
  router.back()
}

onMounted(() => {
  loadBreeds()
  loadProfile()  // 编辑模式下加载现有数据
})
</script>

<style scoped lang="scss">
.profile-add-container {
  max-width: 900px;
  margin: 0 auto;
  
  .page-header {
    margin-bottom: 24px;
    
    .page-title {
      font-size: 24px;
      font-weight: 600;
      color: var(--text-primary);
      display: flex;
      align-items: center;
      gap: 12px;
      margin: 0;
      
      .title-icon {
        font-size: 28px;
      }
    }
    
    .page-subtitle {
      font-size: 14px;
      color: var(--text-secondary);
      margin: 8px 0 0 0;
      padding-left: 40px;
    }
  }
  
  .form-card {
    border-radius: 16px;
    margin-bottom: 24px;
    
    .form-section {
      margin-bottom: 32px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .section-title {
        font-size: 16px;
        font-weight: 600;
        color: var(--text-primary);
        display: flex;
        align-items: center;
        gap: 8px;
        margin: 0 0 20px 0;
        padding-bottom: 12px;
        border-bottom: 2px solid var(--border-lighter);
        
        .section-icon {
          font-size: 20px;
        }
      }
    }
  }
  
  .tips-card {
    border-radius: 16px;
    background: linear-gradient(135deg, #f5f7fa 0%, #e8ebff 100%);
    border: none;
    
    .card-header {
      display: flex;
      align-items: center;
      gap: 8px;
      font-weight: 600;
      color: var(--text-primary);
      
      .header-icon {
        font-size: 20px;
      }
    }
    
    .tips-list {
      list-style: none;
      padding: 0;
      margin: 0;
      
      li {
        padding: 8px 0;
        color: var(--text-regular);
        font-size: 14px;
        line-height: 1.6;
        
        &:not(:last-child) {
          border-bottom: 1px dashed var(--border-lighter);
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .profile-add-container {
    .page-title {
      font-size: 20px;
    }
    
    :deep(.el-form-item__label) {
      width: 100px !important;
    }
  }
}
</style>
