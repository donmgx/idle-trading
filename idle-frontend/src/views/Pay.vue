<template>
  <div class="pay-container">
    <el-card class="pay-card">
      <div class="header">
        <el-icon :size="40" color="#67C23A"><Money /></el-icon>
        <h2>收银台</h2>
      </div>
      
      <div class="order-info">
        <p>订单编号：<span class="code">{{ orderId }}</span></p>
        <p>支付金额：<span class="price">¥ {{ amount / 100 }}</span></p>
      </div>

      <el-divider />

      <div class="payment-select">
        <h3>选择支付方式</h3>
        <el-radio-group v-model="selectedPayType" class="pay-options">
          <el-radio :label="3" border>
            <div class="pay-item">
              <el-icon :size="20" color="#ff5000"><Wallet /></el-icon>
              <span>余额支付</span>
              <span class="balance-tip">(当前余额: ¥{{ userBalance / 100 }})</span>
            </div>
          </el-radio>
          
          <el-radio :label="1" border>
            <div class="pay-item">
              <el-icon :size="20" color="#1677FF"><Platform /></el-icon> <span>支付宝</span>
            </div>
          </el-radio>
        </el-radio-group>
      </div>

      <div class="action-area">
        <div v-if="!payOrderId">
          <el-button type="primary" size="large" @click="createPayOrder" :loading="loading">
            确认支付方式
          </el-button>
        </div>

        <div v-else class="pay-action">
          <div v-if="selectedPayType === 3">
            <el-input 
              v-model="password" 
              type="password" 
              placeholder="请输入支付密码 (默认123)" 
              show-password
              style="margin-bottom: 15px"
            />
            <el-button type="success" size="large" @click="doBalancePay" :loading="paying">
              立即支付
            </el-button>
          </div>

          <div v-if="selectedPayType === 1">
            <el-alert title="支付宝沙箱环境准备中..." type="info" :closable="false" show-icon />
            <el-button type="primary" size="large" @click="doAliPay" style="margin-top: 15px">
              跳转支付宝
            </el-button>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '../utils/request'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import { Money, Wallet, Platform } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const orderId = route.query.orderId
const amount = ref(0)
const payOrderId = ref(null)
const password = ref('')
const loading = ref(false)
const paying = ref(false)

// 默认选3-余额
// 1:支付宝, 2:微信, 3:余额
const selectedPayType = ref(3)

const userBalance = computed(() => userStore.userInfo.balance || 0)

// 1. 加载订单详情,拿金额和卖家ID
const orderDetail = ref({})
const loadOrderDetail = async () => {
  if (!orderId) return
  const res = await request.get(`/orders/${orderId}`)
  orderDetail.value = res
  amount.value = res.totalFee
}

// 2. 生成支付单
const createPayOrder = async () => {
  loading.value = true
  try {
    // 动态判断渠道编码
    let channelCode = 'balance'
    if (selectedPayType.value === 1) channelCode = 'alipay'
    if (selectedPayType.value === 2) channelCode = 'wechat'

    const res = await request.post('/pay-orders', {
      bizOrderNo: orderId,
      amount: amount.value,
      payChannelCode: channelCode, //  动态传参
      payType: selectedPayType.value, // 动态传参
      orderInfo: '闲置交易订单',
      payeeId: orderDetail.value.sellerId 
    })
    
    payOrderId.value = res // 拿到支付单ID
    ElMessage.success('支付单已创建')
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

// 3.1 执行余额支付
const doBalancePay = async () => {
  if (!password.value) return ElMessage.warning('请输入支付密码')
  
  paying.value = true
  try {
    await request.post(`/pay-orders/try/${payOrderId.value}`, {
      pw: password.value
    })
    ElMessage.success('支付成功！')
    router.push('/my-orders')
  } catch (e) {
    // 失败不跳转，留在当前页重试
  } finally {
    paying.value = false
  }
}

// 3.2 执行支付宝支付
const doAliPay = () => {
  ElMessage.warning('抱歉，个人开发者无法申请支付宝接口，仅演示余额支付。')
}

onMounted(loadOrderDetail)
</script>

<style scoped>
.pay-container { padding: 40px; display: flex; justify-content: center; }
.pay-card { width: 600px; padding: 20px; }
.header { text-align: center; margin-bottom: 30px; }
.order-info { text-align: center; line-height: 2; font-size: 16px; }
.price { color: #ff5000; font-size: 24px; font-weight: bold; }
.code { font-weight: bold; }

.payment-select { margin: 30px 0; }
.pay-options { display: flex; flex-direction: column; gap: 15px; width: 100%; }
.pay-item { display: flex; align-items: center; gap: 10px; width: 100%; }
:deep(.el-radio) { width: 100%; margin-right: 0; height: auto; padding: 15px; }
.balance-tip { font-size: 12px; color: #999; margin-left: auto; }

.action-area { margin-top: 30px; text-align: center; }
</style>