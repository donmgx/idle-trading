<template>
  <div class="publish-box">
    <h3>发布闲置宝贝</h3>
    <el-form label-width="80px">
      <el-form-item label="标题">
        <el-input v-model="form.name" placeholder="例如：99新 iPhone 14" />
      </el-form-item>
      
      <el-form-item label="价格(元)">
        <el-input-number v-model="priceInput" :precision="2" :step="1" />
      </el-form-item>

      <el-form-item label="图片">
        <el-upload
          class="avatar-uploader"
          action="/api/upload/image" 
          :show-file-list="false"
          :headers="headers"
          :on-success="handleUploadSuccess"
          :before-upload="beforeUpload"
        >
          <img v-if="form.image" :src="form.image" class="avatar" />
          <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
        </el-upload>
      </el-form-item>

      <el-form-item label="成色">
        <el-slider v-model="form.condition" :min="1" :max="100" show-input />
      </el-form-item>
      
      <el-form-item label="分类">
         <el-input v-model="form.category" placeholder="例如：手机" />
      </el-form-item>
      
      <el-form-item label="品牌">
         <el-input v-model="form.brand" placeholder="例如：Apple" />
      </el-form-item>

      <el-button type="primary" @click="submit">立即发布</el-button>
    </el-form>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import request from '../utils/request'
import { useUserStore } from '../stores/user'
import { useRouter } from 'vue-router'
import { Plus } from '@element-plus/icons-vue'

const userStore = useUserStore()
const router = useRouter()
const headers = computed(() => ({ authorization: userStore.token }))

const priceInput = ref(0)
const form = ref({
  name: '',
  price: 0,
  image: '',
  category: '',
  brand: '',
  spec: '{}',
  condition: 90
})

const handleUploadSuccess = (res) => {
  // [cite: 69] 后端返回完整 URL
  if(res.code === 200) {
    form.value.image = res.data
  }
}

const submit = async () => {
  // [cite: 77] 价格单位是分，前端输入是元，需要 * 100
  form.value.price = priceInput.value * 100
  // [cite: 71] 提交发布
  await request.post('/items', form.value)
  alert('发布成功')
  router.push('/my-orders') // 跳到我的
}
</script>

<style scoped>
.publish-box { max-width: 600px; margin: 20px auto; padding: 20px; background: #fff; }
.avatar { width: 100px; height: 100px; display: block; }
.avatar-uploader-icon { font-size: 28px; color: #8c939d; width: 100px; height: 100px; text-align: center; border: 1px dashed #d9d9d9; }
</style>