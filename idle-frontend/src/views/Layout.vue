<template>
  <div class="layout-container">
    <div class="header">
      <div class="header-content">
        <div class="logo" @click="$router.push('/')">
          <el-icon :size="28" color="#ff5000"><Goods /></el-icon>
          <span class="logo-text">闲置宝</span>
        </div>

        <div class="search-section">
          <el-input
            v-model="keyword"
            placeholder="搜一下闲置好物..."
            class="search-input"
            @keyup.enter="handleSearch"
          >
            <template #append>
              <el-button :icon="Search" @click="handleSearch" />
            </template>
          </el-input>
        </div>

        <div class="right-section">
          <div class="nav-menu">
            <span class="nav-item" @click="$router.push('/')">首页</span>
            <span class="nav-item" @click="$router.push('/my-orders')">我的订单</span>
            <span class="nav-item publish-btn" @click="$router.push('/publish')">我要发布</span>
          </div>

          <div class="user-info">
            <div v-if="userStore.token" class="user-profile">
               <span class="balance" v-if="userStore.userInfo.balance">
                 余额: <span class="money">¥ {{ (userStore.userInfo.balance || 0) / 100 }}</span>
               </span>
               
               <el-dropdown>
                <span class="el-dropdown-link">
                  <img :src="userStore.userInfo.icon || defaultAvatar" class="avatar"/>
                  <span class="username">{{ userStore.userInfo.username || '用户' }}</span>
                  <el-icon class="el-icon--right"><arrow-down /></el-icon>
                </span>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="$router.push('/my-orders')">个人中心</el-dropdown-item>
                    <el-dropdown-item @click="$router.push('/profile')">修改资料</el-dropdown-item>
                    <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
            
            <div v-else>
              <el-button type="text" @click="$router.push('/login')">登录</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="main-content">
      <router-view />
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useUserStore } from '../stores/user'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Goods, Search, ArrowDown } from '@element-plus/icons-vue'// 引入search图标

const userStore = useUserStore()
const router = useRouter()
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

// 搜索逻辑
const keyword = ref('')
const handleSearch = () => {
  if (keyword.value.trim()) {
    // 跳转到首页，带上 key 参数
    router.push({ path: '/', query: { key: keyword.value } })
  } else {
    // 空搜索，查全部
    router.push({ path: '/' })
  }
}

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
/* 容器样式 */
.layout-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

/* 顶部导航栏 */
.header {
  height: 64px;
  background-color: #fff;
  border-bottom: 1px solid #eef0f5;
  position: sticky;
  top: 0;
  z-index: 999;
  box-shadow: 0 2px 8px rgba(0,0,0,0.02);
}

.header-content {
  width: 1200px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between; /* 两端对齐 */
}

/* Logo */
.logo {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: #ff5000;
  margin-right: 40px;
}
.logo-text {
  margin-left: 8px; 
  font-weight: bold; 
  font-size: 22px;
  letter-spacing: 1px;
}

/* 搜索框样式 */
.search-section {
  flex: 1; /* 占据中间剩余空间 */
  max-width: 500px; /* 限制最大宽度 */
  margin-right: 40px;
}
/* 深度选择器修改 Element Plus 输入框样式 */
:deep(.search-input .el-input__wrapper) {
  border-radius: 20px 0 0 20px;
  padding-left: 15px;
}
:deep(.search-input .el-input-group__append) {
  border-radius: 0 20px 20px 0;
  background-color: #ff5000;
  color: white;
  border: none;
}
:deep(.search-input .el-input-group__append button) {
  color: white; 
}

/* 右侧区域 */
.right-section {
  display: flex;
  align-items: center;
  gap: 30px;
}

.nav-menu {
  display: flex;
  align-items: center;
  gap: 25px;
}

.nav-item {
  cursor: pointer;
  font-size: 15px;
  color: #555;
  transition: color 0.2s;
}
.nav-item:hover {
  color: #ff5000;
}
.publish-btn {
  color: #ff5000;
  font-weight: bold;
}

/* 用户信息 */
.user-info {
  display: flex;
  align-items: center;
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 15px;
}

.balance {
  font-size: 13px;
  color: #666;
  background: #fdfdfd;
  padding: 4px 10px;
  border-radius: 12px;
  border: 1px solid #eee;
}
.money {
  color: #ff5000;
  font-weight: bold;
}

.el-dropdown-link {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
}
.el-dropdown-link:hover {
  background-color: #f9f9f9;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  margin-right: 8px;
  border: 1px solid #eee;
  object-fit: cover;
}

.username {
  font-size: 14px;
  color: #333;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.main-content {
  width: 1200px;
  margin: 20px auto;
  min-height: calc(100vh - 100px);
}
</style>
