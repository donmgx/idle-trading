<template>
  <div class="order-container">
    <el-tabs v-model="activeTab" @tab-change="loadData">
      <el-tab-pane label="我买到的" name="buy"></el-tab-pane>
      <el-tab-pane label="我卖出的" name="sell"></el-tab-pane>
      <el-tab-pane label="我发布的" name="my-items"></el-tab-pane>
    </el-tabs>

    <div v-for="item in list" :key="item.id" class="order-item">
      <div class="header">
        <span v-if="activeTab === 'my-items'">发布时间：{{ item.createTime || '未知' }}</span>
        <span v-else>订单号：{{ item.id }}</span>
        
        <span class="status">{{ getStatusText(item) }}</span>
      </div>

      <div class="content">
        <img :src="item.itemImage || item.image" class="thumb"/>
        
        <div class="details">
          <div class="title">{{ item.itemName || item.name }}</div>
          <div class="price">¥ {{ (item.totalFee || item.price) / 100 }}</div>
          
          <div v-if="activeTab !== 'my-items'" class="gray">
            {{ activeTab === 'buy' ? '卖家' : '买家' }}：{{ item.nickName }}
          </div>
        </div>
        
        <div class="actions">
          <template v-if="activeTab === 'buy'">
             <el-button v-if="item.status === 1" type="primary" size="small" @click="toPay(item.id)">去支付</el-button>
             <el-button v-if="item.status === 2" type="warning" size="small" @click="handleRefund(item.id)">退款</el-button>
             <el-button v-if="item.status === 3" type="success" size="small" @click="handleConfirm(item.id)">确认收货</el-button>
          </template>

          <template v-if="activeTab === 'sell'">
             <el-button v-if="item.status === 2" type="primary" size="small" @click="handleDelivery(item.id)">去发货</el-button>
             <el-button v-if="item.status === 3" type="info" size="small" disabled>等待收货</el-button>
             <el-button v-if="item.status === 4" type="success" size="small" disabled>交易完成</el-button>
          </template>

          <template v-if="activeTab === 'my-items'">
             <el-button v-if="item.status === 1" type="danger" size="small" @click="updateStatus(item.id, 2)">下架</el-button>
             <el-button v-if="item.status === 2" type="success" size="small" @click="updateStatus(item.id, 1)">上架</el-button>
             <el-button type="info" size="small" @click="$router.push('/item/' + item.id)">查看</el-button>
          </template>
        </div>
      </div>
    </div>
    <el-empty v-if="list.length === 0" description="暂无数据" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../utils/request'
import { useRouter } from 'vue-router'
// 导入 ElMessageBox
import { ElMessage, ElMessageBox } from 'element-plus'

const activeTab = ref('buy')
const list = ref([])
const router = useRouter()

// 状态字典
const getStatusText = (item) => {
  if (activeTab.value === 'my-items') {
    const map = { 1: '出售中', 2: '已下架', 3: '已卖出' }
    return map[item.status] || '未知状态'
  }
  const map = { 1: '待付款', 2: '已付款', 3: '已发货', 4: '交易成功', 5: '已取消' }
  return map[item.status] || '未知'
}

const loadData = async () => {
  list.value = []
  let url = ''
  if (activeTab.value === 'buy') url = '/orders/buy'
  else if (activeTab.value === 'sell') url = '/orders/sell'
  else url = '/items/my'

  try {
    const res = await request.get(url, { params: { page: 1, size: 20 } })
    
    if (activeTab.value === 'my-items') {
        list.value = Array.isArray(res) ? res : (res.data || [])
    } else {
        list.value = res.list || res.records || []
    }
  } catch (e) {
    console.error("加载失败", e)
  }
}

// 卖家发货
const handleDelivery = async (id) => {
  try {
    await ElMessageBox.confirm('确认已将商品交付给买家吗？', '发货确认', {
      confirmButtonText: '确认发货',
      cancelButtonText: '取消',
      type: 'info',
    })
    
    // 调用后端发货接口
    await request.put(`/orders/${id}/delivery`)
    ElMessage.success('发货成功')
    loadData()
  } catch (e) {
    // 取消或失败
  }
}

const updateStatus = async (id, status) => {
  await request.put(`/items/status/${id}/${status}`)
  ElMessage.success('操作成功')
  loadData()
}

const toPay = (orderId) => { router.push({ path: '/pay', query: { orderId } }) }

const handleRefund = async (id) => {
  await request.put(`/orders/${id}/refund`)
  ElMessage.success('退款成功')
  loadData()
}

const handleConfirm = async (id) => {
  await request.put(`/orders/${id}/confirm`)
  ElMessage.success('交易完成')
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.order-item { border: 1px solid #eee; margin-bottom: 20px; padding: 10px; background: #fff; border-radius: 4px; }
.header { border-bottom: 1px solid #eee; padding-bottom: 10px; display: flex; justify-content: space-between; background: #f9f9f9; padding: 10px; }
.content { display: flex; margin-top: 10px; gap: 15px; padding: 0 10px; }
.thumb { width: 80px; height: 80px; object-fit: cover; border-radius: 4px; }
.details { flex: 1; }
.title { font-size: 14px; font-weight: bold; margin-bottom: 5px; }
.price { color: #ff5000; font-weight: bold; }
.gray { color: #999; font-size: 12px; margin-top: 5px; }
.actions { margin-left: auto; display: flex; flex-direction: column; gap: 8px; justify-content: center; }
.status { color: #ff5000; font-weight: bold; }
</style>