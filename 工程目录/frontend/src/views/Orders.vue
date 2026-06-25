<template>
  <div class="orders-page">
    <Header />
    <div class="page-container">
      <div class="page-header">
        <h1>我的订单</h1>
        <router-link to="/publish" class="publish-btn">发布订单</router-link>
      </div>

      <div class="tabs">
        <button 
          v-for="tab in tabs" 
          :key="tab.value" 
          :class="['tab-btn', { active: activeTab === tab.value }]"
          @click="activeTab = tab.value"
        >
          {{ tab.label }}
          <span v-if="tab.count" class="badge">{{ tab.count }}</span>
        </button>
      </div>

      <div class="order-list">
        <OrderCard 
          v-for="order in filteredOrders" 
          :key="order.orderId" 
          :order="order"
          :show-action="activeTab === 'pending' && order.orderStatus === 1"
          @grab="handleGrab"
        />
        <div v-if="filteredOrders.length === 0" class="empty-state">
          <span class="empty-icon">📭</span>
          <p>暂无订单记录</p>
        </div>
      </div>

      <div v-if="orderStore.orderPage.total > orderStore.orderPage.size" class="pagination">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="orderStore.orderPage.page"
          :page-sizes="[10, 20, 50]"
          :page-size="orderStore.orderPage.size"
          :total="orderStore.orderPage.total"
          layout="total, sizes, prev, pager, next, jumper"
        />
      </div>
    </div>
    <Footer />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import Header from '@/components/Header.vue'
import Footer from '@/components/Footer.vue'
import OrderCard from '@/components/OrderCard.vue'
import { useOrderStore } from '@/stores/order'

const orderStore = useOrderStore()

const activeTab = ref('all')

const tabs = computed(() => [
  { label: '全部', value: 'all', count: null },
  { label: '待接单', value: 'pending', count: orderStore.orders.filter(o => o.orderStatus === 1).length },
  { label: '进行中', value: 'ongoing', count: orderStore.orders.filter(o => [2, 3, 4].includes(o.orderStatus)).length },
  { label: '已完成', value: 'completed', count: orderStore.orders.filter(o => o.orderStatus === 5).length },
  { label: '已取消', value: 'canceled', count: orderStore.orders.filter(o => [6, 7].includes(o.orderStatus)).length }
])

const statusMap = {
  all: [],
  pending: [1],
  ongoing: [2, 3, 4],
  completed: [5],
  canceled: [6, 7]
}

const filteredOrders = computed(() => {
  const status = statusMap[activeTab.value]
  if (status.length === 0) return orderStore.orders
  return orderStore.orders.filter(o => status.includes(o.orderStatus))
})

const fetchOrders = async (params = {}) => {
  try {
    await orderStore.fetchOrders(params)
  } catch (e) {
    console.log('fetch orders error:', e)
  }
}

const handleGrab = async (orderId) => {
  try {
    await orderStore.grabOrder(orderId)
    ElMessage.success('抢单成功')
    await fetchOrders()
  } catch (e) {
    console.log('grab order error:', e)
  }
}

const handleSizeChange = (size) => {
  fetchOrders({ page: 1, size })
}

const handleCurrentChange = (page) => {
  fetchOrders({ page, size: orderStore.orderPage.size })
}

watch(activeTab, () => {
  fetchOrders({ page: 1, size: orderStore.orderPage.size })
})

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.orders-page {
  min-height: 100vh;
}

.page-container {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.publish-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  padding: 10px 24px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
  text-decoration: none;
  transition: all 0.3s;
}

.publish-btn:hover {
  transform: scale(1.05);
}

.tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 24px;
  background: #f8f9fa;
  padding: 8px;
  border-radius: 12px;
}

.tab-btn {
  padding: 10px 24px;
  border: none;
  background: transparent;
  border-radius: 8px;
  font-size: 14px;
  color: #666;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
}

.tab-btn.active {
  background: #fff;
  color: #667eea;
  font-weight: 500;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.badge {
  background: #e74c3c;
  color: #fff;
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 10px;
  margin-left: 4px;
}

.order-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: 16px;
}

.empty-state {
  grid-column: 1 / -1;
  text-align: center;
  padding: 60px;
  background: #f8f9fa;
  border-radius: 12px;
}

.empty-icon {
  font-size: 64px;
  display: block;
  margin-bottom: 16px;
}

.empty-state p {
  color: #999;
  font-size: 16px;
}

.pagination {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}
</style>