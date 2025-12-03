<template>
  <div class="main-layout">
    <!-- 顶部导航栏 -->
    <el-header class="app-header">
      <div class="header-content">
        <div class="logo-section">
          <span class="logo-icon">🐱</span>
          <h1 class="app-title">猫咪健康管家</h1>
        </div>
        
        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          :ellipsis="false"
          class="header-menu"
          @select="handleMenuSelect"
        >
          <el-menu-item index="/">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/breeds">
            <el-icon><Reading /></el-icon>
            <span>品种百科</span>
          </el-menu-item>
          <el-menu-item index="/diseases">
            <el-icon><DocumentCopy /></el-icon>
            <span>疾病知识库</span>
          </el-menu-item>
          <el-menu-item index="/profiles">
            <el-icon><Files /></el-icon>
            <span>我的猫咪</span>
          </el-menu-item>
          <el-menu-item index="/3d-view">
            <el-icon><View /></el-icon>
            <span>3D解剖</span>
          </el-menu-item>
        </el-menu>
        
        <div class="header-actions">
          <el-avatar :size="32" class="user-avatar">
            <img src="https://api.dicebear.com/7.x/bottts/svg?seed=felix" alt="avatar" />
          </el-avatar>
        </div>
      </div>
    </el-header>
    
    <!-- 主内容区域 -->
    <el-container class="main-container">
      <!-- 侧边栏 -->
      <el-aside :width="isCollapse ? '64px' : '200px'" class="app-aside">
        <div class="aside-toggle" @click="isCollapse = !isCollapse">
          <el-icon><Expand v-if="isCollapse" /><Fold v-else /></el-icon>
        </div>
        
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          class="aside-menu"
          @select="handleMenuSelect"
        >
          <el-menu-item index="/">
            <el-icon><HomeFilled /></el-icon>
            <template #title>首页概览</template>
          </el-menu-item>
          
          <el-menu-item index="/breeds">
            <el-icon><Reading /></el-icon>
            <span>品种百科</span>
          </el-menu-item>
          
          <el-menu-item index="/diseases">
            <el-icon><DocumentCopy /></el-icon>
            <span>疾病百科</span>
          </el-menu-item>
          
          <el-sub-menu index="profiles">
            <template #title>
              <el-icon><Files /></el-icon>
              <span>档案管理</span>
            </template>
            <el-menu-item index="/profiles">我的猫咪</el-menu-item>
            <el-menu-item index="/profiles/add">添加猫咪</el-menu-item>
          </el-sub-menu>
          
          <el-menu-item index="/3d-view">
            <el-icon><View /></el-icon>
            <template #title>3D解剖图</template>
          </el-menu-item>
        </el-menu>
      </el-aside>
      
      <!-- 内容区域 -->
      <el-main class="app-main">
        <div class="content-wrapper">
          <router-view v-slot="{ Component }">
            <transition name="fade-slide" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </div>
        
        <!-- 页脚 -->
        <footer class="app-footer">
          <p>猫咪健康管家 🐾</p>
        </footer>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  HomeFilled,
  Reading,
  DocumentCopy,
  Files,
  View,
  Expand,
  Fold
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const isCollapse = ref(false)

const activeMenu = computed(() => route.path)

const handleMenuSelect = (index: string) => {
  router.push(index)
}
</script>

<style scoped lang="scss">
.main-layout {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.app-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  padding: 0 24px;
  height: 64px;
  display: flex;
  align-items: center;
  position: relative;
  z-index: 1000;
  
  .header-content {
    width: 100%;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  
  .logo-section {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .logo-icon {
      font-size: 32px;
      animation: bounce 2s infinite;
    }
    
    .app-title {
      margin: 0;
      font-size: 20px;
      font-weight: 600;
      color: white;
      text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
    }
  }
  
  .header-menu {
    flex: 1;
    margin: 0 40px;
    background: transparent;
    border: none;
    
    :deep(.el-menu-item) {
      color: rgba(255, 255, 255, 0.9);
      border-bottom: 2px solid transparent;
      
      &:hover {
        background: rgba(255, 255, 255, 0.1);
        color: white;
      }
      
      &.is-active {
        color: white;
        border-bottom-color: white;
        background: rgba(255, 255, 255, 0.15);
      }
    }
  }
  
  .header-actions {
    display: flex;
    align-items: center;
    gap: 20px;
    
    .notification-badge {
      cursor: pointer;
      color: white;
      transition: transform 0.3s;
      
      &:hover {
        transform: scale(1.1);
      }
    }
    
    .user-avatar {
      cursor: pointer;
      border: 2px solid white;
      transition: transform 0.3s;
      
      &:hover {
        transform: scale(1.1);
      }
    }
  }
}

.main-container {
  flex: 1;
  overflow: hidden;
}

.app-aside {
  background: white;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.05);
  transition: width 0.3s;
  position: relative;
  
  .aside-toggle {
    height: 40px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    color: #909399;
    transition: all 0.3s;
    
    &:hover {
      background: #f5f7fa;
      color: #667eea;
    }
  }
  
  .aside-menu {
    border: none;
    height: calc(100% - 40px);
    
    :deep(.el-menu-item),
    :deep(.el-sub-menu__title) {
      &:hover {
        background: linear-gradient(90deg, #f0f2ff 0%, transparent 100%);
        color: #667eea;
      }
    }
    
    :deep(.el-menu-item.is-active) {
      background: linear-gradient(90deg, #e8ebff 0%, transparent 100%);
      color: #667eea;
      border-right: 3px solid #667eea;
    }
  }
}

.app-main {
  background: #f5f7fa;
  padding: 24px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  
  .content-wrapper {
    flex: 1;
    min-height: calc(100vh - 188px);
  }
  
  .app-footer {
    margin-top: 24px;
    padding: 20px 0;
    text-align: center;
    color: #909399;
    border-top: 1px solid #e4e7ed;
    
    p {
      margin: 0;
      font-size: 14px;
    }
  }
}

// 页面切换动画
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateX(20px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

// 弹跳动画
@keyframes bounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-5px);
  }
}
</style>
