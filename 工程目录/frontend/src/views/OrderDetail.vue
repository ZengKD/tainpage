<template>
  <div class="order-detail-page">
    <Header />
    <div class="page-container">
      <div v-if="order" class="order-detail">
        <div class="detail-header">
          <button @click="$router.back()" class="back-btn">← 返回</button>
          <div class="status-badge" :class="statusClass">{{ orderStatusDesc }}</div>
        </div>

        <div class="order-info-card">
          <div class="card-title">
            <span class="type-icon">{{ orderTypeIcon }}</span>
            <span class="type-text">{{ orderTypeDesc }}</span>
          </div>
          <div class="info-row">
            <span class="label">订单编号</span>
            <span class="value">{{ order.orderId }}</span>
          </div>
          <div class="info-row">
            <span class="label">发布时间</span>
            <span class="value">{{ order.publishDate }}</span>
          </div>
          <div class="info-row">
            <span class="label">期望送达</span>
            <span class="value">{{ order.expectDeliveryTime }}</span>
          </div>
        </div>

        <div class="address-card">
          <div class="address-item">
            <span class="address-label">📍 取件地址</span>
            <span class="address-value">{{ pickupAddress }}</span>
          </div>
          <div class="arrow">↓</div>
          <div class="address-item">
            <span class="address-label">🏠 收货地址</span>
            <span class="address-value">{{ receiveAddress }}</span>
          </div>
        </div>

        <div class="price-card">
          <div class="price-row">
            <span class="label">跑腿赏金</span>
            <span class="value price-highlight">¥{{ order.rewardAmount }}</span>
          </div>
          <div class="price-row">
            <span class="label">打赏金额</span>
            <span class="value">¥{{ order.tipAmount || 0 }}</span>
          </div>
          <div class="price-row">
            <span class="label">服务费</span>
            <span class="value">¥{{ order.serviceFee || 0 }}</span>
          </div>
          <div class="price-row total">
            <span class="label">实付金额</span>
            <span class="value">¥{{ order.actualPay || order.rewardAmount }}</span>
          </div>
        </div>

        <div v-if="order.orderRemark" class="remark-card">
          <span class="remark-label">📝 订单备注</span>
          <span class="remark-value">{{ order.orderRemark }}</span>
        </div>

        <div v-if="order.publisher" class="user-card">
          <div class="user-title">发单人信息</div>
          <div class="user-info">
            <span class="user-icon">👤</span>
            <div class="user-detail">
              <span class="username">{{ order.publisher.username }}</span>
              <span class="phone">{{ order.publisher.phone }}</span>
            </div>
          </div>
        </div>

        <div v-if="order.runner" class="user-card">
          <div class="user-title">骑手信息</div>
          <div class="user-info">
            <span class="user-icon">🏃</span>
            <div class="user-detail">
              <span class="username">{{ order.runner.username }}</span>
              <span class="phone">{{ order.runner.phone }}</span>
            </div>
          </div>
        </div>

        <div v-if="order.acceptList && order.acceptList.length > 0" class="accept-card">
          <div class="accept-title">抢单骑手列表</div>
          <div class="accept-list">
            <div v-for="accept in order.acceptList" :key="accept.acceptId" class="accept-item">
              <span class="accept-user">{{ accept.username }}</span>
              <span class="accept-time">{{ accept.acceptTime }}</span>
              <button 
                v-if="order.orderStatus === 1"
                class="select-btn" 
                @click="handleSelectRunner(accept.userId)"
              >选择</button>
            </div>
          </div>
        </div>

        <div class="chat-card">
          <div class="chat-title">💬 消息沟通</div>
          <div class="message-list">
            <div v-for="msg in messages" :key="msg.msgId" :class="['message-item', { self: isSelfMessage(msg) }]">
              <span class="msg-content">{{ msg.msgContent }}</span>
              <span class="msg-time">{{ msg.sendTime }}</span>
            </div>
          </div>
          <div class="message-input">
            <input v-model="messageText" placeholder="输入消息..." class="input" />
            <button @click="sendMessage" class="send-btn">发送</button>
          </div>
        </div>

        <div class="action-area">
          <button 
            v-if="order.orderStatus === 1" 
            class="action-btn primary" 
            @click="handleGrab"
          >抢单</button>
          <button 
            v-if="order.orderStatus === 1" 
            class="action-btn cancel" 
            @click="handleCancel"
          >取消订单</button>
          <button 
            v-if="order.orderStatus === 2 && isRunner" 
            class="action-btn primary" 
            @click="handlePickup"
          >确认取件</button>
          <button 
            v-if="order.orderStatus === 3 && isRunner" 
            class="action-btn primary" 
            @click="handleDeliver"
          >确认送达</button>
          <button 
            v-if="order.orderStatus === 4 && !isRunner" 
            class="action-btn primary" 
            @click="handleComplete"
          >确认完成</button>
          <button 
            v-if="order.orderStatus === 5 && !isRunner" 
            class="action-btn" 
            @click="showEvaluate = true"
          >评价骑手</button>
        </div>

        <el-dialog v-model="showEvaluate" title="评价骑手" width="400px">
          <el-form :model="evaluateForm" :rules="evaluateRules" ref="evaluateRef">
            <el-form-item label="星级评分" prop="starRating">
              <div class="star-rating">
                <span 
                  v-for="i in 5" 
                  :key="i" 
                  :class="['star', { active: evaluateForm.starRating >= i }]"
                  @click="evaluateForm.starRating = i"
                >★</span>
              </div>
            </el-form-item>
            <el-form-item label="评价内容" prop="commentContent">
              <el-input v-model="evaluateForm.commentContent" type="textarea" placeholder="请输入评价内容" />
            </el-form-item>
            <el-form-item>
              <el-checkbox v-model="evaluateForm.isAnonymous">匿名评价</el-checkbox>
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="showEvaluate = false">取消</el-button>
            <el-button type="primary" @click="submitEvaluate">提交评价</el-button>
          </template>
        </el-dialog>
      </div>
    </div>
    <Footer />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRoute } from 'vue-router'
import Header from '@/components/Header.vue'
import Footer from '@/components/Footer.vue'
import { useOrderStore } from '@/stores/order'
import { useUserStore } from '@/stores/user'
import { acceptOrder, selectRunner, pickupOrder, deliverOrder, completeOrder, cancelOrder } from '@/api/order'
import { sendMessage as apiSendMessage, getMessageList } from '@/api/message'
import { addEvaluate } from '@/api/evaluate'

const route = useRoute()
const orderStore = useOrderStore()
const userStore = useUserStore()

const order = ref(null)
const messages = ref([])
const messageText = ref('')
const showEvaluate = ref(false)
const evaluateRef = ref(null)

const evaluateForm = reactive({
  starRating: 5,
  commentContent: '',
  isAnonymous: 0
})

const evaluateRules = {
  starRating: [{ required: true, message: '请选择星级', trigger: 'change' }]
}

const orderTypeDesc = computed(() => {
  if (!order.value) return ''
  const types = { 1: '外卖取送', 2: '代取快递', 3: '代买商品' }
  return types[order.value.orderType] || '未知类型'
})

const orderTypeIcon = computed(() => {
  if (!order.value) return ''
  const icons = { 1: '🍜', 2: '📦', 3: '🛒' }
  return icons[order.value.orderType] || '📋'
})

const orderStatusDesc = computed(() => {
  if (!order.value) return ''
  const status = {
    1: '待接单',
    2: '已接单',
    3: '已取餐',
    4: '已送达',
    5: '已完成',
    6: '已取消',
    7: '已退款'
  }
  return status[order.value.orderStatus] || '未知状态'
})

const statusClass = computed(() => {
  if (!order.value) return ''
  const classes = {
    1: 'status-pending',
    2: 'status-accepted',
    3: 'status-picked',
    4: 'status-delivered',
    5: 'status-completed',
    6: 'status-canceled',
    7: 'status-refunded'
  }
  return classes[order.value.orderStatus] || ''
})

const pickupAddress = computed(() => {
  if (!order.value) return ''
  if (order.value.pickupAddress) {
    return order.value.pickupAddress.address + (order.value.pickupAddress.detailAddress || '')
  }
  return order.value.pickupAddressName || '未设置'
})

const receiveAddress = computed(() => {
  if (!order.value) return ''
  if (order.value.receiveAddress) {
    return order.value.receiveAddress.address + (order.value.receiveAddress.detailAddress || '')
  }
  return order.value.receiveAddressName || '未设置'
})

const isRunner = computed(() => {
  if (!order.value || !userStore.userInfo) return false
  return order.value.runner?.userId === userStore.userInfo.userId
})

const isSelfMessage = (msg) => {
  if (!userStore.userInfo) return false
  return msg.sender?.userId === userStore.userInfo.userId
}

const fetchOrderDetail = async () => {
  try {
    await orderStore.fetchOrderDetail(route.params.id)
    order.value = orderStore.currentOrder
  } catch (e) {
    console.log('fetch order detail error:', e)
  }
}

const fetchMessages = async () => {
  try {
    const res = await getMessageList(route.params.id)
    messages.value = res.data || []
  } catch (e) {
    console.log('fetch messages error:', e)
  }
}

const handleGrab = async () => {
  try {
    await acceptOrder(route.params.id)
    ElMessage.success('抢单成功')
    await fetchOrderDetail()
  } catch (e) {
    console.log('grab order error:', e)
  }
}

const handleSelectRunner = async (runnerId) => {
  try {
    await selectRunner(route.params.id, { runnerId })
    ElMessage.success('选择骑手成功')
    await fetchOrderDetail()
  } catch (e) {
    console.log('select runner error:', e)
  }
}

const handlePickup = async () => {
  try {
    await pickupOrder(route.params.id)
    ElMessage.success('确认取件成功')
    await fetchOrderDetail()
  } catch (e) {
    console.log('pickup order error:', e)
  }
}

const handleDeliver = async () => {
  try {
    await deliverOrder(route.params.id)
    ElMessage.success('确认送达成功')
    await fetchOrderDetail()
  } catch (e) {
    console.log('deliver order error:', e)
  }
}

const handleComplete = async () => {
  try {
    await completeOrder(route.params.id)
    ElMessage.success('订单完成')
    await fetchOrderDetail()
  } catch (e) {
    console.log('complete order error:', e)
  }
}

const handleCancel = async () => {
  try {
    await ElMessageBox.confirm('确定要取消订单吗？', '提示', { type: 'warning' })
    await cancelOrder(route.params.id, { cancelReason: '用户取消' })
    ElMessage.success('订单已取消')
    await fetchOrderDetail()
  } catch (e) {
    if (e !== 'cancel') {
      console.log('cancel order error:', e)
    }
  }
}

const sendMessage = async () => {
  if (!messageText.value.trim()) return
  try {
    const receiverId = order.value.publisher?.userId === userStore.userInfo.userId 
      ? order.value.runner?.userId 
      : order.value.publisher?.userId
    await apiSendMessage({
      orderId: route.params.id,
      msgType: 1,
      msgContent: messageText.value,
      receiverId
    })
    messageText.value = ''
    await fetchMessages()
  } catch (e) {
    console.log('send message error:', e)
  }
}

const submitEvaluate = async () => {
  if (!evaluateRef.value) return
  const valid = await evaluateRef.value.validate()
  if (!valid) return
  try {
    await addEvaluate({
      orderId: route.params.id,
      starRating: evaluateForm.starRating,
      commentContent: evaluateForm.commentContent,
      isAnonymous: evaluateForm.isAnonymous ? 1 : 0
    })
    ElMessage.success('评价成功')
    showEvaluate.value = false
    await fetchOrderDetail()
  } catch (e) {
    console.log('submit evaluate error:', e)
  }
}

onMounted(() => {
  fetchOrderDetail()
  fetchMessages()
})
</script>

<style scoped>
.order-detail-page {
  min-height: 100vh;
}

.page-container {
  padding: 24px;
  max-width: 600px;
  margin: 0 auto;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.back-btn {
  background: transparent;
  border: none;
  font-size: 16px;
  color: #667eea;
  cursor: pointer;
  padding: 8px 16px;
}

.back-btn:hover {
  background: rgba(102, 126, 234, 0.1);
  border-radius: 8px;
}

.status-badge {
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
}

.status-pending { background: #fff3cd; color: #856404; }
.status-accepted { background: #d1ecf1; color: #0c5460; }
.status-picked { background: #cce5ff; color: #004085; }
.status-delivered { background: #d4edda; color: #155724; }
.status-completed { background: #e8f5e9; color: #2e7d32; }
.status-canceled { background: #f8d7da; color: #721c24; }
.status-refunded { background: #fce4ec; color: #880e4f; }

.order-info-card, .address-card, .price-card, .remark-card, .user-card, .accept-card, .chat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
}

.type-icon {
  font-size: 24px;
}

.type-text {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.info-row:last-child {
  border-bottom: none;
}

.info-row .label {
  color: #999;
  font-size: 14px;
}

.info-row .value {
  color: #333;
  font-size: 14px;
}

.address-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.address-label {
  font-size: 14px;
  color: #999;
}

.address-value {
  font-size: 15px;
  color: #333;
  line-height: 1.4;
}

.arrow {
  text-align: center;
  color: #999;
  font-size: 20px;
  padding: 8px 0;
}

.price-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
}

.price-row .label {
  color: #666;
  font-size: 14px;
}

.price-row .value {
  color: #333;
  font-size: 14px;
}

.price-highlight {
  color: #e74c3c;
  font-weight: bold;
  font-size: 16px;
}

.price-row.total {
  border-top: 1px solid #f0f0f0;
  padding-top: 16px;
  margin-top: 8px;
}

.price-row.total .label {
  font-weight: bold;
  font-size: 16px;
}

.price-row.total .value {
  font-weight: bold;
  font-size: 20px;
  color: #e74c3c;
}

.remark-card {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.remark-label {
  font-size: 14px;
  color: #999;
}

.remark-value {
  font-size: 15px;
  color: #333;
  line-height: 1.5;
}

.user-title {
  font-size: 14px;
  color: #999;
  margin-bottom: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-icon {
  font-size: 36px;
}

.user-detail {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.username {
  font-size: 16px;
  font-weight: 500;
  color: #333;
}

.phone {
  font-size: 14px;
  color: #999;
}

.accept-title {
  font-size: 14px;
  color: #999;
  margin-bottom: 12px;
}

.accept-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.accept-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
}

.accept-user {
  font-size: 15px;
  color: #333;
}

.accept-time {
  font-size: 13px;
  color: #999;
}

.select-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  padding: 6px 16px;
  border-radius: 12px;
  font-size: 13px;
  cursor: pointer;
}

.chat-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 16px;
}

.message-list {
  max-height: 300px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 16px;
}

.message-item {
  max-width: 70%;
}

.message-item.self {
  align-self: flex-end;
}

.message-item.self .msg-content {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border-radius: 16px 16px 0 16px;
}

.msg-content {
  display: inline-block;
  background: #f0f0f0;
  padding: 10px 16px;
  border-radius: 16px 16px 16px 0;
  font-size: 14px;
  line-height: 1.4;
}

.msg-time {
  display: block;
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.message-input {
  display: flex;
  gap: 12px;
}

.message-input .input {
  flex: 1;
  padding: 12px 16px;
  border: 1px solid #ddd;
  border-radius: 24px;
  font-size: 14px;
  outline: none;
}

.message-input .input:focus {
  border-color: #667eea;
}

.send-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  padding: 12px 24px;
  border-radius: 24px;
  font-size: 14px;
  cursor: pointer;
}

.action-area {
  display: flex;
  gap: 12px;
  justify-content: center;
  margin-top: 20px;
}

.action-btn {
  padding: 12px 32px;
  border: 1px solid #ddd;
  background: #fff;
  border-radius: 24px;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.3s;
}

.action-btn.primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
}

.action-btn.cancel {
  border-color: #e74c3c;
  color: #e74c3c;
}

.action-btn:hover {
  transform: scale(1.05);
}

.star-rating {
  display: flex;
  gap: 8px;
}

.star {
  font-size: 32px;
  color: #ddd;
  cursor: pointer;
}

.star.active {
  color: #f39c12;
}
</style>