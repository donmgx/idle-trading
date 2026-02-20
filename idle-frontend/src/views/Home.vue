<template>
  <div class="home-container">
    <div class="goods-list" v-loading="loading">
      <el-card 
        v-for="item in itemList" 
        :key="item.id" 
        class="goods-item"
        shadow="hover"
        @click="toDetail(item.id)"
      >
        <img :src="item.image" class="image" />
        <div class="info">
          <span class="name" v-html="item.name"></span>
          <div class="bottom">
            <span class="price">¥ {{ item.price / 100 }}</span>
            <span class="status-tag" v-if="item.status === 1">出售中</span>
          </div>
        </div>
      </el-card>

      <el-empty 
        v-if="itemList.length === 0 && !loading" 
        description="暂无相关商品，换个词试试？" 
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '../utils/request'

const route = useRoute()
const router = useRouter()

const itemList = ref([]) 
const loading = ref(false)

const loadItems = async () => {
  loading.value = true
  try {
    const keyword = route.query.key
    let res

    if (keyword) {
      // 场景 1: 有关键词 -> 走搜索服务
      res = await request.get('/search/list', {
        params: {
          key: keyword,
          page: 1,
          size: 20
        }
      })
    } else {
      // 场景 2: 无关键词 -> 走商品服务 (看最新)
      res = await request.get('/items/page', {
        params: {
          page: 1,
          size: 20,
          status: 1
        }
      })
    }
    
    // 兼容处理：MyBatisPlus 分页返回 records，搜索服务可能返回 list
    itemList.value = res.list || res.records || []

  } catch (e) {
    console.error("加载失败:", e)
    // 如果是搜索服务挂了，可以不用清空列表，或者给个提示
  } finally {
    loading.value = false
  }
}

// 监听路由变化 (Layout 搜索栏输入回车 -> URL 变了 -> 触发这里)
watch(() => route.query.key, () => {
  loadItems()
})

// 初始化
onMounted(loadItems)

const toDetail = (id) => {
  if (!id) {
    alert("商品ID为空，无法跳转！")
    return
  }
  router.push('/item/' + id)
}
</script>

<style scoped>

.home-container {
  padding: 20px;
  width: 1200px;
  margin: 0 auto;
}

.goods-list { 
  display: flex; 
  flex-wrap: wrap; 
  gap: 20px; 
}

.goods-item { 
  width: 224px;
  cursor: pointer; 
  transition: all 0.3s;
  border: none;
}
.goods-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0,0,0,0.1);
}

.image { 
  width: 100%; 
  height: 224px;
  object-fit: cover; 
  border-radius: 4px;
}

.info {
  padding: 10px 5px;
}

.name {
  font-size: 14px;
  color: #333;
  line-height: 1.4;
  height: 40px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  margin-bottom: 8px;
}

.bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price { 
  color: #ff5000; 
  font-size: 18px; 
  font-weight: bold; 
  font-family: Verdana, sans-serif;
}

.status-tag {
  font-size: 12px;
  color: #67c23a;
  background: #f0f9eb;
  padding: 2px 6px;
  border-radius: 4px;
}
</style>