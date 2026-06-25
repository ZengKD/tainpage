<template>
  <div class="publish-page">
    <Header />
    <div class="page-container">
      <div class="page-header">
        <button @click="$router.back()" class="back-btn">← 返回</button>
        <h1>发布订单</h1>
        <span></span>
      </div>

      <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
        <div class="form-card">
          <div class="card-title">📋 订单类型</div>
          <div class="type-options">
            <label 
              v-for="type in orderTypes" 
              :key="type.value"
              :class="['type-option', { active: form.orderType === type.value }]"
            >
              <input type="radio" v-model="form.orderType" :value="type.value" />
              <span class="type-icon">{{ type.icon }}</span>
              <span class="type-text">{{ type.label }}</span>
            </label>
          </div>
        </div>

        <div class="form-card">
          <div class="card-title">💰 赏金金额</div>
          <el-form-item prop="rewardAmount">
            <div class="amount-input">
              <span class="currency">¥</span>
              <el-input v-model="form.rewardAmount" type="number" placeholder="请输入赏金金额" size="large" />
            </div>
          </el-form-item>
          <div class="quick-amounts">
            <button 
              v-for="amount in quickAmounts" 
              :key="amount" 
              class="quick-btn"
              @click="form.rewardAmount = amount"
            >¥{{ amount }}</button>
          </div>
        </div>

        <div class="form-card">
          <div class="card-title">📍 取件地址</div>
          <el-form-item prop="pickupAddressId">
            <el-select v-model="form.pickupAddressId" placeholder="请选择取件地址" size="large">
              <el-option v-for="addr in pickupAddresses" :key="addr.addressId" :label="addr.address + addr.detailAddress" :value="addr.addressId" />
            </el-select>
          </el-form-item>
          <div class="add-address" @click="showPickupAdd = true">+ 添加新地址</div>
        </div>

        <div class="form-card">
          <div class="card-title">🏠 收货地址</div>
          <el-form-item prop="receiveAddressId">
            <el-select v-model="form.receiveAddressId" placeholder="请选择收货地址" size="large">
              <el-option v-for="addr in receiveAddresses" :key="addr.addressId" :label="addr.address + addr.detailAddress" :value="addr.addressId" />
            </el-select>
          </el-form-item>
          <div class="add-address" @click="showReceiveAdd = true">+ 添加新地址</div>
        </div>

        <div class="form-card">
          <div class="card-title">⏰ 期望送达时间</div>
          <el-form-item prop="expectDeliveryTime">
            <el-date-picker 
              v-model="form.expectDeliveryTime" 
              type="datetime" 
              placeholder="选择期望送达时间"
              size="large"
              style="width: 100%;"
            />
          </el-form-item>
        </div>

        <div class="form-card">
          <div class="card-title">📝 订单备注</div>
          <el-form-item>
            <el-input v-model="form.orderRemark" type="textarea" placeholder="请输入订单备注（选填）" :rows="3" />
          </el-form-item>
        </div>

        <el-form-item>
          <el-button type="primary" @click="handlePublish" :loading="loading" size="large" style="width: 100%;">
            发布订单
          </el-button>
        </el-form-item>
      </el-form>

      <el-dialog v-model="showPickupAdd" title="添加取件地址" width="400px">
        <el-form :model="pickupForm" :rules="addressRules" ref="pickupRef">
          <el-form-item label="地址" prop="address">
            <el-input v-model="pickupForm.address" placeholder="请输入地址" />
          </el-form-item>
          <el-form-item label="详细地址" prop="detailAddress">
            <el-input v-model="pickupForm.detailAddress" placeholder="请输入详细地址" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showPickupAdd = false">取消</el-button>
          <el-button type="primary" @click="addPickupAddress">添加</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="showReceiveAdd" title="添加收货地址" width="400px">
        <el-form :model="receiveForm" :rules="addressRules" ref="receiveRef">
          <el-form-item label="地址" prop="address">
            <el-input v-model="receiveForm.address" placeholder="请输入地址" />
          </el-form-item>
          <el-form-item label="详细地址" prop="detailAddress">
            <el-input v-model="receiveForm.detailAddress" placeholder="请输入详细地址" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showReceiveAdd = false">取消</el-button>
          <el-button type="primary" @click="addReceiveAddress">添加</el-button>
        </template>
      </el-dialog>
    </div>
    <Footer />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import Header from '@/components/Header.vue'
import Footer from '@/components/Footer.vue'
import { useOrderStore } from '@/stores/order'
import { getAddressList, addAddress } from '@/api/address'

const router = useRouter()
const orderStore = useOrderStore()

const formRef = ref(null)
const pickupRef = ref(null)
const receiveRef = ref(null)
const loading = ref(false)
const showPickupAdd = ref(false)
const showReceiveAdd = ref(false)

const allAddresses = ref([])

const orderTypes = [
  { value: 1, label: '外卖取送', icon: '🍜' },
  { value: 2, label: '代取快递', icon: '📦' },
  { value: 3, label: '代买商品', icon: '🛒' }
]

const quickAmounts = [3, 5, 8, 10, 15]

const form = reactive({
  orderType: 1,
  rewardAmount: '',
  tipAmount: '',
  orderRemark: '',
  expectDeliveryTime: '',
  receiveAddressId: '',
  pickupAddressId: ''
})

const pickupForm = reactive({
  address: '',
  detailAddress: ''
})

const receiveForm = reactive({
  address: '',
  detailAddress: ''
})

const rules = {
  orderType: [{ required: true, message: '请选择订单类型', trigger: 'change' }],
  rewardAmount: [{ required: true, message: '请输入赏金金额', trigger: 'blur' }],
  pickupAddressId: [{ required: true, message: '请选择取件地址', trigger: 'change' }],
  receiveAddressId: [{ required: true, message: '请选择收货地址', trigger: 'change' }],
  expectDeliveryTime: [{ required: true, message: '请选择期望送达时间', trigger: 'change' }]
}

const addressRules = {
  address: [{ required: true, message: '请输入地址', trigger: 'blur' }]
}

const pickupAddresses = ref([])
const receiveAddresses = ref([])

const fetchAddresses = async () => {
  try {
    const res = await getAddressList()
    allAddresses.value = res.data || []
    pickupAddresses.value = allAddresses.value.filter(a => a.addressType === 2)
    receiveAddresses.value = allAddresses.value.filter(a => a.addressType === 1)
  } catch (e) {
    console.log('fetch addresses error:', e)
  }
}

const addPickupAddress = async () => {
  if (!pickupRef.value) return
  const valid = await pickupRef.value.validate()
  if (!valid) return
  try {
    await addAddress({
      addressType: 2,
      address: pickupForm.address,
      detailAddress: pickupForm.detailAddress
    })
    ElMessage.success('添加成功')
    showPickupAdd.value = false
    pickupForm.address = ''
    pickupForm.detailAddress = ''
    await fetchAddresses()
  } catch (e) {
    console.log('add address error:', e)
  }
}

const addReceiveAddress = async () => {
  if (!receiveRef.value) return
  const valid = await receiveRef.value.validate()
  if (!valid) return
  try {
    await addAddress({
      addressType: 1,
      address: receiveForm.address,
      detailAddress: receiveForm.detailAddress
    })
    ElMessage.success('添加成功')
    showReceiveAdd.value = false
    receiveForm.address = ''
    receiveForm.detailAddress = ''
    await fetchAddresses()
  } catch (e) {
    console.log('add address error:', e)
  }
}

const handlePublish = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate()
  if (!valid) return

  loading.value = true
  try {
    await orderStore.createOrder({
      orderType: form.orderType,
      rewardAmount: parseFloat(form.rewardAmount),
      tipAmount: form.tipAmount ? parseFloat(form.tipAmount) : 0,
      orderRemark: form.orderRemark,
      expectDeliveryTime: form.expectDeliveryTime,
      receiveAddressId: form.receiveAddressId,
      pickupAddressId: form.pickupAddressId
    })
    ElMessage.success('发布成功')
    router.push('/orders')
  } catch (e) {
    console.log('publish order error:', e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchAddresses()
})
</script>

<style scoped>
.publish-page {
  min-height: 100vh;
}

.page-container {
  padding: 24px;
  max-width: 600px;
  margin: 0 auto;
}

.page-header {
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

.page-header h1 {
  font-size: 20px;
  font-weight: bold;
  color: #333;
}

.form-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.card-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 16px;
}

.type-options {
  display: flex;
  gap: 12px;
}

.type-option {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px;
  border: 2px solid #eee;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.type-option.active {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.05);
}

.type-option input {
  display: none;
}

.type-icon {
  font-size: 32px;
}

.type-text {
  font-size: 14px;
  color: #333;
}

.amount-input {
  display: flex;
  align-items: center;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 0 16px;
}

.amount-input:focus-within {
  border-color: #667eea;
}

.currency {
  font-size: 18px;
  color: #667eea;
  font-weight: bold;
}

.amount-input :deep(.el-input__wrapper) {
  border: none;
  box-shadow: none;
}

.quick-amounts {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.quick-btn {
  flex: 1;
  padding: 8px;
  border: 1px solid #ddd;
  background: #f8f9fa;
  border-radius: 8px;
  font-size: 14px;
  color: #666;
  cursor: pointer;
  transition: all 0.3s;
}

.quick-btn:hover {
  background: #667eea;
  color: #fff;
  border-color: #667eea;
}

.add-address {
  margin-top: 12px;
  color: #667eea;
  font-size: 14px;
  cursor: pointer;
}

.add-address:hover {
  text-decoration: underline;
}
</style>