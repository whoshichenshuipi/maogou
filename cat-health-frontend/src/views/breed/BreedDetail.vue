<template>
  <div class="breed-detail-container" v-loading="loading">
    <el-page-header @back="$router.push('/breeds')">
      <template #content>
        <span class="text-large font-600">品种详情</span>
      </template>
    </el-page-header>

    <el-card v-if="breed" class="breed-card" style="margin-top: 20px;">
      <el-row :gutter="30">
        <el-col :span="8">
          <img :src="breed.imageUrl" class="breed-image" :alt="breed.nameZh" />
        </el-col>
        <el-col :span="16">
          <h1>{{ breed.nameZh }}</h1>
          <h3 style="color: #909399;">{{ breed.nameEn }}</h3>
          
          <el-descriptions :column="2" border style="margin-top: 20px;">
            <el-descriptions-item label="饲养难度">
              <el-rate v-model="breed.difficulty" disabled />
            </el-descriptions-item>
            <el-descriptions-item label="平均寿命">
              {{ breed.avgLifespan }}
            </el-descriptions-item>
            <el-descriptions-item label="起源" :span="2">
              {{ breed.origin }}
            </el-descriptions-item>
            <el-descriptions-item label="外貌特征" :span="2">
              {{ breed.appearance }}
            </el-descriptions-item>
            <el-descriptions-item label="性格特点" :span="2">
              {{ breed.personality }}
            </el-descriptions-item>
          </el-descriptions>
          
          <div v-if="diseases.length > 0" style="margin-top: 20px;">
            <h3>⚠️ 相关疾病风险</h3>
            <el-alert
              v-for="disease in diseases"
              :key="disease.id"
              :title="disease.name"
              :type="disease.severity >= 4 ? 'error' : 'warning'"
              style="margin-top: 10px;"
              show-icon
            >
              <p>{{ disease.symptoms }}</p>
              <p><strong>预防措施：</strong>{{ disease.prevention }}</p>
            </el-alert>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { breedApi } from '@/api/breed'
import type { Breed, Disease } from '@/types'
import { ElMessage } from 'element-plus'

const route = useRoute()
const breed = ref<Breed | null>(null)
const diseases = ref<Disease[]>([])
const loading = ref(false)

const loadBreedDetail = async () => {
  loading.value = true
  try {
    const id = Number(route.params.id)
    breed.value = await breedApi.getBreedById(id)
    diseases.value = await breedApi.getBreedDiseases(id)
  } catch (error) {
    ElMessage.error('加载品种详情失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadBreedDetail()
})
</script>

<style scoped lang="scss">
.breed-detail-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;

  .breed-image {
    width: 100%;
    height: auto;
    border-radius: 8px;
  }

  h1 {
    font-size: 32px;
    margin: 0 0 10px 0;
  }
}
</style>
