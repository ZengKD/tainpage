<template>
  <div class="order-card" @click="goDetail">
    <div class="card-header">
      <span class="order-type">{{ orderTypeDesc }}</span>
      <span class="order-status" :class="statusClass">{{ orderStatusDesc }}</span>
    </div>
    <div class="card-body">
      <div class="order-info">
        <div class="address-row">
          <span class="address-icon">📍</span>
          <span class="address-text">{{ pickupAddress }}</span>
        </div>
        <div class="arrow">→</div>
        <div class="address-row">
          <span class="address-icon">🏠</span>
          <span class="address-text">{{ receiveAddress }}</span>
        </div>
      </div>
      <div class="order-meta">
        <div class="price">
          <span class="price-label">赏金</span>
          <span class="price-value">¥{{ rewardAmount }}</span>
        </div>
        <div class="time">
          <span class="time-label">期望送达</span>
          <span class="time-value">{{ expectDeliveryTime }}</span>
        </div>
      </div>
    </div>
    <div class="card-footer">
      <span class="publish-time">发布于 {{ publishDate }}</span>
      <span v-if="orderRemark" class="remark">{{ orderRemark }}</span>
    </div>
    <div v-if="showAction" class="action-area">
      <button class="grab-btn" @click.stop="handleGrab">抢单</button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'

const props = defineProps({
  order: {
    type: Object,
    required: true
  },
  showAction: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['grab'])

const router = useRouter()

const orderTypeDesc = computed(() => {
  const types = { 1: '外卖取送', 2: '代取快递', 3: '代买商品' }
  return types[props.order.orderType] || '未知类型'
})

const orderStatusDesc = computed(() => {
  const status = {
    1: '待接单',
    2: '已接单',
    3: '已取餐',
    4: '已送达',
    5: '已完成',
    6: '已取消',
    7: '已退款'
  }
  return status[props.order.orderStatus] || '未知状态'
})

const statusClass = computed(() => {
  const classes = {
    1: 'status-pending',
    2: 'status-accepted',
    3: 'status-picked',
    4: 'status-delivered',
    5: 'status-completed',
    6: 'status-canceled',
    7: 'status-refunded'
  }
  return classes[props.order.orderStatus] || ''
})

const pickupAddress = computed(() => {
  if (props.order.pickupAddress) {
    return props.order.pickupAddress.address + (props.order.pickupAddress.detailAddress || '')
  }
  return props.order.pickupAddressName || '未设置'
})

const receiveAddress = computed(() => {
  if (props.order.receiveAddress) {
    return props.order.receiveAddress.address + (props.order.receiveAddress.detailAddress || '')
  }
  return props.order.receiveAddressName || '未设置'
})

const goDetail = () => {
  router.push(`/order/${props.order.orderId}`)
}

const handleGrab = () => {
  emit('grab', props.order.orderId)
}
</script>

<style scoped>
.order-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
}

.order-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.order-type {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.order-status {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.status-pending { background: #fff3cd; color: #856404; }
.status-accepted { background: #d1ecf1; color: #0c5460; }
.status-picked { background: #cce5ff; color: #004085; }
.status-delivered { background: #d4edda; color: #155724; }
.status-completed { background: #e8f5e9; color: #2e7d32; }
.status-canceled { background: #f8d7da; color: #721c24; }
.status-refunded { background: #fce4ec; color: #880e4f; }

.card-body {
  margin-bottom: 12px;
}

.order-info {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.address-row {
  display: flex;
  align-items: flex-start;
  gap: 4px;
  flex: 1;
}

.address-icon {
  font-size: 14px;
}

.address-text {
  font-size: 14px;
  color: #333;
  line-height: 1.4;
}

.arrow {
  font-size: 16px;
  color: #999;
  margin-top: 8px;
}

.order-meta {
  display: flex;
  justify-content: space-between;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed #eee;
}

.price {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.price-label {
  font-size: 12px;
  color: #999;
}

.price-value {
  font-size: 18px;
  font-weight: bold;
  color: #e74c3c;
}

.time {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.time-label {
  font-size: 12px;
  color: #999;
}

.time-value {
  font-size: 13px;
  color: #666;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px dashed #eee;
}

.publish-time {
  font-size: 12px;
  color: #999;
}

.remark {
  font-size: 12px;
  color: #666;
  background: #f8f9fa;
  padding: 4px 8px;
  border-radius: 4px;
  max-width: 60%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.action-area {
  position: absolute;
  bottom: 16px;
  right: 16px;
}

.grab-btn {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: #fff;
  border: none;
  padding: 8px 20px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.grab-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(245, 87, 108, 0.4);
}
</style>