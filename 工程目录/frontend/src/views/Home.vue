<template>
  <div class="home-page">
    <Header />
    <div class="page-container">
      <div class="hero-section">
        <div class="hero-content">
          <h1>校园跑腿</h1>
          <p>让每一次跑腿都简单高效</p>
          <router-link to="/publish" class="publish-btn">发布订单</router-link>
        </div>
        <div class="hero-stats">
          <div class="stat-item">
            <span class="stat-value">1000+</span>
            <span class="stat-label">活跃用户</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">5000+</span>
            <span class="stat-label">完成订单</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">98%</span>
            <span class="stat-label">好评率</span>
          </div>
        </div>
      </div>

      <div class="section">
        <div class="section-header">
          <h2>🔥 附近待接单</h2>
          <span class="count">共 {{ pendingOrders.length }} 个订单</span>
        </div>
        <div class="order-list">
          <OrderCard 
            v-for="order in pendingOrders" 
            :key="order.orderId" 
            :order="order"
            :show-action="true"
            @grab="handleGrab"
          />
          <div v-if="pendingOrders.length === 0" class="empty-state">
            <span class="empty-icon">📭</span>
            <p>暂无待接单订单</p>
          </div>
        </div>
      </div>

      <div class="section">
        <div class="section-header">
          <h2>📋 我的订单</h2>
          <router-link to="/orders" class="view-all">查看全部 →</router-link>
        </div>
        <div class="order-list">
          <OrderCard 
            v-for="order in myRecentOrders" 
            :key="order.orderId" 
            :order="order"
          />
          <div v-if="myRecentOrders.length === 0" class="empty-state">
            <span class="empty-icon">📝</span>
            <p>暂无订单记录</p>
          </div>
        </div>
      </div>

      <div class="quick-actions">
        <div class="action-card" @click="$router.push('/publish')">
          <span class="action-icon">📦</span>
          <span class="action-text">发布订单</span>
        </div>
        <div class="action-card" @click="$router.push('/orders')">
          <span class="action-icon">📋</span>
          <span class="action-text">我的订单</span>
        </div>
        <div class="action-card" @click="$router.push('/wallet')">
          <span class="action-icon">💰</span>
          <span class="action-text">我的钱包</span>
        </div>
        <div class="action-card" @click="$router.push('/messages')">
          <span class="action-icon">💬</span>
          <span class="action-text">消息中心</span>
        </div>
      </div>
    </div>
    <Footer />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import Header from '@/components/Header.vue'
import Footer from '@/components/Footer.vue'
import OrderCard from '@/components/OrderCard.vue'
import { useOrderStore } from '@/stores/order'

const orderStore = useOrderStore()
const loading = ref(false)

const pendingOrders = computed(() => {
  return orderStore.orders.filter(o => o.orderStatus === 1)
})

const myRecentOrders = computed(() => {
  return orderStore.orders.filter(o => o.orderStatus !== 1).slice(0, 3)
})

const fetchOrders = async () => {
  loading.value = true
  try {
    await orderStore.fetchOrders({ page: 1, size: 20 })
  } catch (e) {
    console.log('fetch orders error:', e)
  } finally {
    loading.value = false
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

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.home-page {
  min-height: 100vh;
}

.page-container {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.hero-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  padding: 40px;
  margin-bottom: 30px;
  color: #fff;
}

.hero-content {
  text-align: center;
  margin-bottom: 30px;
}

.hero-content h1 {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 12px;
}

.hero-content p {
  font-size: 18px;
  opacity: 0.9;
  margin-bottom: 24px;
}

.publish-btn {
  background: #fff;
  color: #667eea;
  padding: 12px 36px;
  border-radius: 30px;
  font-size: 16px;
  font-weight: bold;
  text-decoration: none;
  display: inline-block;
  transition: all 0.3s;
}

.publish-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 8px 20px rgba(255, 255, 255, 0.3);
}

.hero-stats {
  display: flex;
  justify-content: center;
  gap: 80px;
}

.stat-item {
  text-align: center;
}

.stat-value {
  display: block;
  font-size: 32px;
  font-weight: bold;
}

.stat-label {
  font-size: 14px;
  opacity: 0.8;
}

.section {
  margin-bottom: 30px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-header h2 {
  font-size: 20px;
  font-weight: bold;
  color: #333;
}

.count {
  font-size: 14px;
  color: #999;
}

.view-all {
  font-size: 14px;
  color: #667eea;
  text-decoration: none;
}

.view-all:hover {
  text-decoration: underline;
}

.order-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: 16px;
}

.empty-state {
  text-align: center;
  padding: 40px;
  background: #f8f9fa;
  border-radius: 12px;
}

.empty-icon {
  font-size: 48px;
  display: block;
  margin-bottom: 12px;
}

.empty-state p {
  color: #999;
  font-size: 14px;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.action-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.action-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.2);
}

.action-icon {
  font-size: 36px;
  display: block;
  margin-bottom: 12px;
}

.action-text {
  font-size: 14px;
  color: #333;
}
</style>