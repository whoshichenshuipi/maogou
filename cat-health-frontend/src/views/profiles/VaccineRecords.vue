<template>
  <div class="vaccine-records-container">
    <div class="page-header">
      <el-button @click="goBack" circle>
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <h1 class="page-title">💉 疫苗记录</h1>
    </div>

    <el-card class="coming-soon-card">
      <div class="coming-soon">
        <div class="icon">🚧</div>
        <h2>功能开发中</h2>
        <p>疫苗记录功能正在开发中，敬请期待！</p>
        <el-button type="primary" @click="goBack" style="margin-top: 20px">
          返回档案
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { useRouter, useRoute } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const goBack = () => {
  router.push(`/profiles/${route.params.id}`)
}
</script>

<style scoped lang="scss">
.vaccine-records-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
  
  .page-header {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 32px;
    
    .page-title {
      font-size: 28px;
      font-weight: 600;
      color: var(--text-primary);
      margin: 0;
    }
  }
  
  .coming-soon-card {
    border-radius: 16px;
    
    .coming-soon {
      text-align: center;
      padding: 80px 20px;
      
      .icon {
        font-size: 80px;
        margin-bottom: 24px;
      }
      
      h2 {
        font-size: 24px;
        color: var(--text-primary);
        margin-bottom: 12px;
      }
      
      p {
        font-size: 16px;
        color: var(--text-secondary);
      }
    }
  }
}
</style>
