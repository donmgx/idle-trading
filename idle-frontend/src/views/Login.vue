<template>
  <div class="login-container">
    <el-card class="box-card">
      <h2>闲置交易平台登录</h2>
      <el-form :model="form">
        <el-form-item>
          <el-input v-model="form.username" placeholder="用户名" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码" />
        </el-form-item>
        <el-button type="primary" style="width: 100%" @click="handleLogin">登录</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import request from '../utils/request'
import { useUserStore } from '../stores/user'
import { useRouter } from 'vue-router'

const form = ref({ username: '', password: '' })
const userStore = useUserStore()
const router = useRouter()

const handleLogin = async () => {
  // res 是后端返回的 UserLoginVO 对象: { token: '...', userId: 1, ... }
  const res = await request.post('/users/login', form.value)
  
  // 从 res 对象中取出 token
  if (res && res.token) {
      userStore.setToken(res.token) 
      
      // 登录后获取用户信息
      const user = await request.get('/users/me')
      userStore.setUser(user)
      
      router.push('/')
  } else {
      ElMessage.error("登录失败：未获取到令牌")
  }
}
</script>

<style scoped>
.login-container { display: flex; justify-content: center; align-items: center; height: 100vh; background-color: #f0f2f5; }
.box-card { width: 400px; }
</style>