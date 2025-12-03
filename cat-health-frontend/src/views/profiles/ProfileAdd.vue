<template>
  <div class="profile-form-container">
    <div class="form-header">
      <el-button @click="goBack" circle>
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <h1 class="form-title">
        {{ isEdit ? '编辑猫咪档案' : '添加新猫咪' }}
      </h1>
    </div>

    <el-card class="form-card">
      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-width="120px"
        size="large"
      >
        <el-divider content-position="left">
          <span class="divider-title">🐱 基本信息</span>
        </el-divider>

        <el-form-item label="猫咪名称" prop="name">
          <el-input
            v-model="formData.name"
            placeholder="请输入猫咪的名字"
            maxlength="20"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="品种" prop="breedId">
          <el-select
            v-model="formData.breedId"
            placeholder="选择品种"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="breed in breeds"
              :key="breed.id"
              :label="`${breed.name} (${breed.nameEn})`"
              :value="breed.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="出生日期" prop="birthDate">
          <el-date-picker
            v-model="formData.birthDate"
            type="date"
            placeholder="选择出生日期"
            style="width: 100%"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>

        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="formData.gender">
            <el-radio label="公">♂ 公猫</el-radio>
            <el-radio label="母">♀ 母猫</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="绝育状态" prop="neutered">
          <el-switch
            v-model="formData.neutered"
            active-text="已绝育"
            inactive-text="未绝育"
          />
        </el-form-item>

        <el-form-item label="体重" prop="weight">
          <el-input-number
            v-model="formData.weight"
            :min="0.1"
            :max="30"
            :step="0.1"
            :precision="1"
            style="width: 200px"
          />
          <span style="margin-left: 10px; color: #909399;">kg</span>
        </el-form-item>

        <el-divider content-position="left">
          <span class="divider-title">🎨 外观特征</span>
        </el-divider>

        <el-form-item label="毛色" prop="coatColor">
          <el-input
            v-model="formData.coatColor"
            placeholder="例如：橘色、银渐层、黑色等"
            maxlength="30"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="特殊标记">
          <el-input
            v-model="formData.specialMarks"
            type="textarea"
            :rows="3"
            placeholder="例如：左耳有小缺口、右前爪有白色斑点等"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="照片">
          <div class="photo-upload-area">
            <div class="photo-preview" v-for="(photo, index) in formData.photos" :key="index">
              <img :src="photo" alt="猫咪照片" />
              <div class="photo-remove" @click="removePhoto(index)">
                <el-icon><Close /></el-icon>
              </div>
            </div>
            <div class="photo-add" @click="addPhotoPlaceholder" v-if="formData.photos.length < 6">
              <el-icon><Plus /></el-icon>
              <div>添加照片</div>
            </div>
          </div>
          <div class="form-tip">
            提示：目前仅支持添加照片URL，最多6张
          </div>
        </el-form-item>

        <el-form-item class="form-actions">
          <el-button @click="goBack">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            {{ isEdit ? '保存修改' : '创建档案' }}
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ArrowLeft, Plus, Close } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import request from '@/api/request'

const router = useRouter()
const route = useRoute()
const formRef = ref<FormInstance>()

const isEdit = computed(() => !!route.params.id)
const submitting = ref(false)

interface Breed {
  id: number
  name: string
  nameEn: string
}

const breeds = ref<Breed[]>([])

const formData = reactive({
  name: '',
  breedId: null as number | null,
  birthDate: '',
  gender: '公',
  neutered: false,
  weight: 5.0,
  coatColor: '',
  specialMarks: '',
  photos: [] as string[],
  userId: 1 // 临时写死，实际应该从登录状态获取
})

const rules: FormRules = {
  name: [
    { required: true, message: '请输入猫咪名称', trigger: 'blur' },
    { min: 1, max: 20, message: '名称长度在 1 到 20 个字符', trigger: 'blur' }
  ],
  breedId: [
    { required: true, message: '请选择品种', trigger: 'change' }
  ],
  birthDate: [
    { required: true, message: '请选择出生日期', trigger: 'change' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  weight: [
    { required: true, message: '请输入体重', trigger: 'blur' }
  ],
  coatColor: [
    { required: true, message: '请输入毛色', trigger: 'blur' }
  ]
}

// 加载品种列表
const loadBreeds = async () => {
  try {
    const data: any = await request.get('/breeds')
    breeds.value = Array.isArray(data) ? data : []
  } catch (error) {
    console.error('加载品种列表失败:', error)
    ElMessage.error('加载品种列表失败')
  }
}

// 加载档案详情（编辑模式）
const loadProfile = async () => {
  if (!isEdit.value) return
  
  try {
    const data: any = await request.get(`/profiles/${route.params.id}`)
    Object.assign(formData, data)
  } catch (error) {
    console.error('加载档案失败:', error)
    ElMessage.error('加载档案失败')
    goBack()
  }
}

// 添加照片
const addPhotoPlaceholder = async () => {
  try {
    const { value } = await ElMessageBox.prompt('请输入照片URL', '添加照片', {
      confirmButtonText: '添加',
      cancelButtonText: '取消',
      inputPattern: /^https?:\/\/.+/,
      inputErrorMessage: '请输入有效的URL地址'
    })
    
    if (value) {
      formData.photos.push(value)
    }
  } catch {
    // 用户取消
  }
}

// 移除照片
const removePhoto = (index: number) => {
  formData.photos.splice(index, 1)
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    submitting.value = true
    
    if (isEdit.value) {
      await request.put(`/profiles/${route.params.id}`, formData)
      ElMessage.success('更新成功')
    } else {
      await request.post('/profiles', formData)
      ElMessage.success('创建成功')
    }
    
    goBack()
  } catch (error: any) {
    if (error !== false) { // 不是表单验证错误
      console.error('保存失败:', error)
      ElMessage.error('保存失败，请重试')
    }
  } finally {
    submitting.value = false
  }
}

// 返回
const goBack = () => {
  router.push('/profiles')
}

onMounted(() => {
  loadBreeds()
  loadProfile()
})
</script>

<style scoped lang="scss">
.profile-form-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 40px 20px;
  
  .form-header {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 32px;
    
    .form-title {
      font-size: 28px;
      font-weight: 600;
      color: var(--text-primary);
      margin: 0;
    }
  }
  
  .form-card {
    border-radius: 16px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    
    .divider-title {
      font-size: 16px;
      font-weight: 600;
      color: var(--text-primary);
    }
    
    .photo-upload-area {
      display: flex;
      flex-wrap: wrap;
      gap: 12px;
      
      .photo-preview,
      .photo-add {
        width: 120px;
        height: 120px;
        border-radius: 8px;
        overflow: hidden;
        position: relative;
      }
      
      .photo-preview {
        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }
        
        .photo-remove {
          position: absolute;
          top: 4px;
          right: 4px;
          width: 24px;
          height: 24px;
          background: rgba(0, 0, 0, 0.6);
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          color: white;
          cursor: pointer;
          opacity: 0;
          transition: opacity 0.3s;
        }
        
        &:hover .photo-remove {
          opacity: 1;
        }
      }
      
      .photo-add {
        border: 2px dashed var(--border-color);
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        cursor: pointer;
        color: var(--text-placeholder);
        transition: all 0.3s;
        
        &:hover {
          border-color: var(--primary-color);
          color: var(--primary-color);
        }
        
        .el-icon {
          font-size: 32px;
          margin-bottom: 8px;
        }
        
        div {
          font-size: 14px;
        }
      }
    }
    
    .form-tip {
      margin-top: 8px;
      font-size: 12px;
      color: var(--text-placeholder);
    }
    
    .form-actions {
      margin-top: 32px;
      
      :deep(.el-form-item__content) {
        justify-content: center;
        gap: 16px;
      }
    }
  }
}
</style>
