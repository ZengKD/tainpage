<template>
  <div class="messages-page">
    <Header />
    <div class="page-container">
      <div class="page-header">
        <h1>消息中心</h1>
      </div>

      <div class="message-list">
        <div 
          v-for="order in orderMessages" 
          :key="order.orderId" 
          class="message-item"
          @click="$router.push(`/order/${order.orderId}`)"
        >
          <div class="message-avatar">
            <span class="avatar-icon">💬</span>
          </div>
          <div class="message-content">
            <div class="message-header">
              <span class="order-title">{{ orderTypeDesc(order.orderType) }} #{{ order.orderId }}</span>
              <span class="message-time">{{ order.lastMsgTime }}</span>
            </div>
            <p class="message-preview">{{ order.lastMsgContent }}</p>
          </div>
          <div v-if="order.unreadCount > 0" class="unread-badge">{{ order.unreadCount }}</div>
        </div>
        <div v-if="orderMessages.length === 0" class="empty-state">
          <span class="empty-icon">💬</span>
          <p>暂无消息</p>
        </div>
      </div>
    </div>
    <Footer />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Header from '@/components/Header.vue'
import Footer from '@/components/Footer.vue'

const orderMessages = ref([])

const orderTypeDesc = (type) => {
  const types = { 1: '外卖取送', 2: '代取快递', 3: '代买商品' }
  return types[type] || '订单'
}

const fetchMessages = async () => {
  try {
    orderMessages.value = [
      {
        orderId: 1,
        orderType: 1,
        lastMsgContent: '您好，我已经到楼下了',
        lastMsgTime: '2024-01-15 12:30',
        unreadCount: 2
      },
      {
        orderId: 2,
        orderType: 2,
        lastMsgContent: '快递已取到，马上送达',
        lastMsgTime: '2024-01-15 11:20',
        unreadCount: 0
      },
      {
        orderId: 3,
        orderType: 3,
        lastMsgContent: '请问需要什么口味的奶茶？',
        lastMsgTime: '2024-01-14 18:45',
        unreadCount: 0
      }
    ]
  } catch (e) {
    console.log('fetch messages error:', e)
  }
}

onMounted(() => {
  fetchMessages()
})
</script>

<style scoped>
.messages-page {
  min-height: 100vh;
}

.page-container {
  padding: 24px;
  max-width: 600px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.message-list {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.message-item {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background 0.3s;
}

.message-item:last-child {
  border-bottom: none;
}

.message-item:hover {
  background: #f8f9fa;
}

.message-avatar {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
}

.avatar-icon {
  font-size: 24px;
}

.message-content {
  flex: 1;
}

.message-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.order-title {
  font-size: 15px;
  font-weight: 500;
  color: #333;
}

.message-time {
  font-size: 12px;
  color: #999;
}

.message-preview {
  font-size: 14px;
  color: #666;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.unread-badge {
  background: #e74c3c;
  color: #fff;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
}

.empty-state {
  text-align: center;
  padding: 60px;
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
</style>