<template>
  <div class="wallet-page">
    <Header />
    <div class="page-container">
      <div class="balance-card">
        <div class="balance-header">
          <span class="balance-label">可用余额</span>
          <span class="balance-value">¥{{ walletStore.balance.toFixed(2) }}</span>
        </div>
        <div class="balance-info">
          <div class="info-item">
            <span class="info-label">冻结金额</span>
            <span class="info-value">¥{{ walletStore.frozenAmount.toFixed(2) }}</span>
          </div>
        </div>
        <div class="balance-actions">
          <button class="action-btn primary" @click="showRecharge = true">充值</button>
          <button class="action-btn" @click="showWithdraw = true">提现</button>
        </div>
      </div>

      <div class="tabs">
        <button 
          :class="['tab-btn', { active: activeTab === 'all' }]"
          @click="activeTab = 'all'"
        >全部流水</button>
        <button 
          :class="['tab-btn', { active: activeTab === 'recharge' }]"
          @click="activeTab = 'recharge'"
        >充值记录</button>
        <button 
          :class="['tab-btn', { active: activeTab === 'consume' }]"
          @click="activeTab = 'consume'"
        >消费记录</button>
        <button 
          :class="['tab-btn', { active: activeTab === 'withdraw' }]"
          @click="activeTab = 'withdraw'"
        >提现记录</button>
      </div>

      <div class="flow-list">
        <div v-for="flow in filteredFlows" :key="flow.flowId" class="flow-item">
          <div class="flow-icon" :class="flowTypeClass(flow.flowType)">
            {{ flowTypeIcon(flow.flowType) }}
          </div>
          <div class="flow-info">
            <span class="flow-type">{{ flow.flowTypeDesc }}</span>
            <span class="flow-time">{{ flow.createTime }}</span>
          </div>
          <div class="flow-amount" :class="flowAmountClass(flow.flowType)">
            {{ flowAmount(flow) }}
          </div>
        </div>
        <div v-if="filteredFlows.length === 0" class="empty-state">
          <span class="empty-icon">📭</span>
          <p>暂无流水记录</p>
        </div>
      </div>

      <div v-if="walletStore.flowPage.total > walletStore.flowPage.size" class="pagination">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="walletStore.flowPage.page"
          :page-sizes="[10, 20, 50]"
          :page-size="walletStore.flowPage.size"
          :total="walletStore.flowPage.total"
          layout="total, sizes, prev, pager, next, jumper"
        />
      </div>
    </div>
    <Footer />

    <el-dialog v-model="showRecharge" title="充值" width="400px">
      <el-form :model="rechargeForm" :rules="rechargeRules" ref="rechargeRef">
        <el-form-item label="充值金额" prop="amount">
          <div class="amount-input">
            <span class="currency">¥</span>
            <el-input v-model="rechargeForm.amount" type="number" placeholder="请输入充值金额" size="large" />
          </div>
        </el-form-item>
        <div class="quick-amounts">
          <button v-for="amount in quickAmounts" :key="amount" class="quick-btn" @click="rechargeForm.amount = amount">¥{{ amount }}</button>
        </div>
        <el-form-item label="支付方式" prop="payType">
          <div class="pay-options">
            <label :class="['pay-option', { active: rechargeForm.payType === 1 }]">
              <input type="radio" v-model="rechargeForm.payType" :value="1" />
              <span class="pay-icon">💚</span>
              <span class="pay-text">微信支付</span>
            </label>
            <label :class="['pay-option', { active: rechargeForm.payType === 2 }]">
              <input type="radio" v-model="rechargeForm.payType" :value="2" />
              <span class="pay-icon">💙</span>
              <span class="pay-text">支付宝</span>
            </label>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRecharge = false">取消</el-button>
        <el-button type="primary" @click="submitRecharge">确认充值</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showWithdraw" title="提现" width="400px">
      <el-form :model="withdrawForm" :rules="withdrawRules" ref="withdrawRef">
        <el-form-item label="提现金额" prop="amount">
          <div class="amount-input">
            <span class="currency">¥</span>
            <el-input v-model="withdrawForm.amount" type="number" placeholder="请输入提现金额" size="large" />
          </div>
          <span class="tip">当前可提现: ¥{{ walletStore.balance.toFixed(2) }}</span>
        </el-form-item>
        <el-form-item label="提现方式" prop="withdrawType">
          <div class="pay-options">
            <label :class="['pay-option', { active: withdrawForm.withdrawType === 1 }]">
              <input type="radio" v-model="withdrawForm.withdrawType" :value="1" />
              <span class="pay-icon">💚</span>
              <span class="pay-text">微信</span>
            </label>
            <label :class="['pay-option', { active: withdrawForm.withdrawType === 2 }]">
              <input type="radio" v-model="withdrawForm.withdrawType" :value="2" />
              <span class="pay-icon">💙</span>
              <span class="pay-text">支付宝</span>
            </label>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showWithdraw = false">取消</el-button>
        <el-button type="primary" @click="submitWithdraw">确认提现</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, reactive, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import Header from '@/components/Header.vue'
import Footer from '@/components/Footer.vue'
import { useWalletStore } from '@/stores/wallet'

const walletStore = useWalletStore()

const rechargeRef = ref(null)
const withdrawRef = ref(null)
const showRecharge = ref(false)
const showWithdraw = ref(false)
const activeTab = ref('all')

const quickAmounts = [10, 20, 50, 100, 200]

const rechargeForm = reactive({
  amount: '',
  payType: 1
})

const rechargeRules = {
  amount: [{ required: true, message: '请输入充值金额', trigger: 'blur' }, { min: 1, message: '最低充值1元', trigger: 'blur' }],
  payType: [{ required: true, message: '请选择支付方式', trigger: 'change' }]
}

const withdrawForm = reactive({
  amount: '',
  withdrawType: 1
})

const withdrawRules = {
  amount: [{ required: true, message: '请输入提现金额', trigger: 'blur' }, { min: 1, message: '最低提现1元', trigger: 'blur' }],
  withdrawType: [{ required: true, message: '请选择提现方式', trigger: 'change' }]
}

const flowTypeMap = {
  1: '充值',
  2: '支付赏金',
  3: '打赏扣款',
  4: '退款',
  5: '骑手结算',
  6: '提现'
}

const flowTypeIcon = (type) => {
  const icons = { 1: '💰', 2: '💸', 3: '🎁', 4: '🔄', 5: '📈', 6: '💳' }
  return icons[type] || '📋'
}

const flowTypeClass = (type) => {
  const classes = {
    1: 'flow-recharge',
    2: 'flow-consume',
    3: 'flow-consume',
    4: 'flow-refund',
    5: 'flow-income',
    6: 'flow-withdraw'
  }
  return classes[type] || ''
}

const flowAmountClass = (type) => {
  if ([1, 4, 5].includes(type)) return 'income'
  return 'expense'
}

const flowAmount = (flow) => {
  if ([1, 4, 5].includes(flow.flowType)) return `+¥${flow.amount.toFixed(2)}`
  return `-¥${flow.amount.toFixed(2)}`
}

const filteredFlows = computed(() => {
  const typeMap = {
    all: [],
    recharge: [1],
    consume: [2, 3],
    withdraw: [6]
  }
  const types = typeMap[activeTab.value]
  if (types.length === 0) return walletStore.flows
  return walletStore.flows.filter(f => types.includes(f.flowType))
})

const fetchBalance = async () => {
  try {
    await walletStore.fetchBalance()
  } catch (e) {
    console.log('fetch balance error:', e)
  }
}

const fetchFlows = async (params = {}) => {
  try {
    await walletStore.fetchFlows(params)
  } catch (e) {
    console.log('fetch flows error:', e)
  }
}

const submitRecharge = async () => {
  if (!rechargeRef.value) return
  const valid = await rechargeRef.value.validate()
  if (!valid) return
  try {
    await walletStore.doRecharge({
      amount: parseFloat(rechargeForm.amount),
      payType: rechargeForm.payType
    })
    ElMessage.success('充值成功')
    showRecharge.value = false
    rechargeForm.amount = ''
  } catch (e) {
    console.log('recharge error:', e)
  }
}

const submitWithdraw = async () => {
  if (!withdrawRef.value) return
  const valid = await withdrawRef.value.validate()
  if (!valid) return
  if (parseFloat(withdrawForm.amount) > walletStore.balance) {
    ElMessage.error('提现金额不能超过可用余额')
    return
  }
  try {
    await walletStore.doWithdraw({
      amount: parseFloat(withdrawForm.amount),
      withdrawType: withdrawForm.withdrawType
    })
    ElMessage.success('提现申请已提交')
    showWithdraw.value = false
    withdrawForm.amount = ''
  } catch (e) {
    console.log('withdraw error:', e)
  }
}

const handleSizeChange = (size) => {
  fetchFlows({ page: 1, size })
}

const handleCurrentChange = (page) => {
  fetchFlows({ page, size: walletStore.flowPage.size })
}

watch(activeTab, () => {
  fetchFlows({ page: 1, size: walletStore.flowPage.size })
})

onMounted(() => {
  fetchBalance()
  fetchFlows()
})
</script>

<style scoped>
.wallet-page {
  min-height: 100vh;
}

.page-container {
  padding: 24px;
  max-width: 600px;
  margin: 0 auto;
}

.balance-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  padding: 32px;
  margin-bottom: 20px;
  color: #fff;
}

.balance-header {
  text-align: center;
  margin-bottom: 24px;
}

.balance-label {
  display: block;
  font-size: 14px;
  opacity: 0.8;
  margin-bottom: 8px;
}

.balance-value {
  font-size: 48px;
  font-weight: bold;
}

.balance-info {
  display: flex;
  justify-content: center;
  margin-bottom: 24px;
}

.info-item {
  text-align: center;
}

.info-label {
  display: block;
  font-size: 12px;
  opacity: 0.7;
  margin-bottom: 4px;
}

.info-value {
  font-size: 16px;
}

.balance-actions {
  display: flex;
  gap: 12px;
}

.action-btn {
  flex: 1;
  padding: 12px;
  border: 1px solid rgba(255, 255, 255, 0.3);
  background: transparent;
  color: #fff;
  border-radius: 24px;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.3s;
}

.action-btn.primary {
  background: #fff;
  color: #667eea;
}

.action-btn:hover {
  transform: scale(1.02);
}

.tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
  background: #f8f9fa;
  padding: 8px;
  border-radius: 12px;
}

.tab-btn {
  flex: 1;
  padding: 10px;
  border: none;
  background: transparent;
  border-radius: 8px;
  font-size: 14px;
  color: #666;
  cursor: pointer;
  transition: all 0.3s;
}

.tab-btn.active {
  background: #fff;
  color: #667eea;
  font-weight: 500;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.flow-list {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.flow-item {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.flow-item:last-child {
  border-bottom: none;
}

.flow-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  margin-right: 16px;
}

.flow-recharge { background: #d4edda; }
.flow-consume { background: #f8d7da; }
.flow-refund { background: #cce5ff; }
.flow-income { background: #d4edda; }
.flow-withdraw { background: #fff3cd; }

.flow-info {
  flex: 1;
}

.flow-type {
  display: block;
  font-size: 15px;
  color: #333;
  margin-bottom: 4px;
}

.flow-time {
  font-size: 12px;
  color: #999;
}

.flow-amount {
  font-size: 16px;
  font-weight: 500;
}

.flow-amount.income {
  color: #27ae60;
}

.flow-amount.expense {
  color: #e74c3c;
}

.empty-state {
  text-align: center;
  padding: 40px;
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

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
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
}

.quick-btn:hover {
  background: #667eea;
  color: #fff;
  border-color: #667eea;
}

.pay-options {
  display: flex;
  gap: 12px;
}

.pay-option {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px;
  border: 2px solid #eee;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.pay-option.active {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.05);
}

.pay-option input {
  display: none;
}

.pay-icon {
  font-size: 24px;
}

.pay-text {
  font-size: 14px;
  color: #333;
}

.tip {
  display: block;
  font-size: 12px;
  color: #999;
  margin-top: 8px;
}
</style>