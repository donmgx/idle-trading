<template>
  <div class="user-info-box">
    <h3>编辑个人资料</h3>
    <el-form label-width="80px">
      <el-form-item label="头像">
        <el-upload
          class="avatar-uploader"
          action="/api/upload/image" 
          :show-file-list="false"
          :headers="headers"
          :on-success="handleAvatarSuccess"
        >
          <img v-if="form.icon" :src="form.icon" class="avatar" />
          <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
        </el-upload>
      </el-form-item>

      <el-form-item label="昵称">
        <el-input v-model="form.nickname" />
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="save">保存修改</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import request from '../utils/request'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const userStore = useUserStore()
const headers = computed(() => ({ authorization: userStore.token }))
const form = ref({ icon: '', nickname: '' })

// 回显当前信息
onMounted(async () => {
  // 重新拉取一次最新的用户信息，确保数据是最新的,不要只依赖 userStore ,它可能是旧缓存
  const res = await request.get('/users/me') 
  
  // 赋值给 form
  form.value.nickname = res.nickname || res.username
  form.value.icon = res.icon || '' 
})

const handleAvatarSuccess = (response) => {
  
  // 如果 response 是字符串 (URL)，直接用
  if (typeof response === 'string') {
      form.value.icon = response
  } 
  // 如果 response 是对象 (有可能拦截器没剥离干净)，尝试取 data
  else if (response && response.data) {
      form.value.icon = response.data
  }
}

const save = async () => {
  await request.put('/users', form.value)
  ElMessage.success('修改成功')
  // 更新本地 Store
  const newUser = await request.get('/users/me')
  userStore.setUser(newUser)
}
</script>

<style scoped>
.user-info-box { max-width: 500px; margin: 50px auto; padding: 30px; background: #fff; }
.avatar { width: 100px; height: 100px; border-radius: 50%; display: block; }
.avatar-uploader-icon { font-size: 28px; color: #8c939d; width: 100px; height: 100px; text-align: center; border: 1px dashed #d9d9d9; border-radius: 50%; }
</style>