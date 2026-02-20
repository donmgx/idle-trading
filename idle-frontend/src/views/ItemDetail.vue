<template>
  <div v-if="item" class="detail-container">
    <div class="detail-box">
      <img :src="item.image" class="detail-img"/>
      
      <div class="info">
        <h2 class="title">{{ item.name }}</h2>
        <div class="price-box">
          <span class="currency">¥</span>
          <span class="price">{{ item.price / 100 }}</span>
        </div>
        
        <div class="meta-info">
          <p>成色：<el-tag type="info">{{ item.condition }}% 新</el-tag></p>
          <p>浏览量：{{ item.visitCount || 0 }} 次</p>
          <p>状态：<span :class="'status-' + item.status">{{ statusText }}</span></p>
        </div>

        <div class="desc-box">
          <p class="desc-label">商品描述：</p>
          <p class="desc-content">{{ item.description || '卖家很懒，什么都没写~' }}</p>
        </div>
        
        <div class="btn-group">
           <el-button 
            type="danger" 
            size="large" 
            class="buy-btn"
            @click="openBuyDialog"
            :disabled="item.status !== 1 || isOwnItem"
          >
            {{ isOwnItem ? '这是您发布的商品' : (item.status === 1 ? '立即购买' : '已售出/下架') }}
          </el-button>
          
          <el-button size="large" @click="$router.back()">返回列表</el-button>
        </div>
      </div>
    </div>

    <el-dialog v-model="buyDialogVisible" title="确认订单信息" width="500px">
      <el-form :model="orderForm" label-width="80px">
        <el-form-item label="商品名称">
           <span>{{ item.name }}</span>
        </el-form-item>
        <el-form-item label="交易金额">
           <span style="color: #ff5000; font-weight: bold;">¥ {{ item.price / 100 }}</span>
        </el-form-item>
        
        <el-form-item label="交易地点" required>
          <el-input v-model="orderForm.address" placeholder="例如：图书馆门口 / 二食堂 / 宿舍楼下" />
        </el-form-item>
        
        <el-form-item label="联系电话" required>
          <el-input v-model="orderForm.phone" placeholder="方便卖家联系您" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="buyDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitOrder" :loading="submitting">
            提交订单
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
  
  <div v-else v-loading="true" class="loading-box"></div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '../utils/request'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const item = ref(null)

// 弹窗控制
const buyDialogVisible = ref(false)
const submitting = ref(false)
const orderForm = ref({
  address: '',
  phone: ''
})

const statusText = computed(() => {
  if(!item.value) return ''
  const map = {1:'出售中', 2:'已下架', 3:'已卖出'}
  return map[item.value.status]
})

// 判断是否是自己的商品
const isOwnItem = computed(() => {
  return item.value && userStore.userInfo.id === item.value.sellerId
})

const loadData = async () => {
  try {
    item.value = await request.get(`/items/${route.params.id}`)
  } catch (e) {
    console.error(e)
    ElMessage.error('商品不存在或已删除')
    router.back()
  }
}

// 打开弹窗
const openBuyDialog = () => {
  if (!userStore.token) {
    router.push(`/login?redirect=${route.fullPath}`)
    return
  }
  // 初始化表单
  orderForm.value.address = '' 
  orderForm.value.phone = userStore.userInfo.phone || '' // 如果用户有手机号，自动填入
  buyDialogVisible.value = true
}

// 提交订单
const submitOrder = async () => {
  if (!orderForm.value.address) {
    ElMessage.warning('请输入交易地点')
    return
  }
  if (!orderForm.value.phone) {
    ElMessage.warning('请输入联系电话')
    return
  }

  submitting.value = true
  try {
      // 调用下单接口
      const orderId = await request.post('/orders', {
      paymentType: 3,
      address: orderForm.value.address, 
      phone: orderForm.value.phone,
      
      details: [
        {
          itemId: item.value.id,
          num: 1
        }
      ]
    })
    
    ElMessage.success('下单成功')
    buyDialogVisible.value = false
    // 跳转支付
    router.push({ path: '/pay', query: { orderId } })
    
  } catch (e) {
  } finally {
    submitting.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.detail-container { width: 1000px; margin: 20px auto; background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 12px rgba(0,0,0,0.05); }
.detail-box { display: flex; gap: 40px; }
.detail-img { width: 400px; height: 400px; object-fit: cover; border-radius: 4px; border: 1px solid #f0f0f0; }
.info { flex: 1; display: flex; flex-direction: column; }
.title { font-size: 24px; color: #333; margin-bottom: 20px; font-weight: 600; }
.price-box { background: #fff2e8; padding: 15px; border-radius: 4px; margin-bottom: 20px; }
.currency { color: #ff5000; font-size: 18px; }
.price { color: #ff5000; font-size: 32px; font-weight: bold; margin-left: 4px; }
.meta-info { color: #666; font-size: 14px; line-height: 2; margin-bottom: 20px; }
.status-1 { color: #67c23a; }
.status-2 { color: #909399; }
.status-3 { color: #f56c6c; }
.desc-box { border-top: 1px solid #eee; padding-top: 20px; margin-bottom: 30px; flex: 1; }
.desc-label { font-weight: bold; margin-bottom: 10px; }
.desc-content { color: #666; line-height: 1.6; white-space: pre-wrap; }
.btn-group { margin-top: auto; display: flex; gap: 20px; }
.buy-btn { width: 160px; font-weight: bold; }
.loading-box { height: 400px; }
</style>