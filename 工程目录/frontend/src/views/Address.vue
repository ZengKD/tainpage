<template>
  <div class="address-page">
    <Header />
    <div class="page-container">
      <div class="page-header">
        <button @click="$router.back()" class="back-btn">← 返回</button>
        <h1>地址管理</h1>
        <button class="add-btn" @click="showAdd = true">+ 添加</button>
      </div>

      <div class="tabs">
        <button 
          :class="['tab-btn', { active: activeTab === 'all' }]"
          @click="activeTab = 'all'"
        >全部</button>
        <button 
          :class="['tab-btn', { active: activeTab === 'receive' }]"
          @click="activeTab = 'receive'"
        >收货地址</button>
        <button 
          :class="['tab-btn', { active: activeTab === 'pickup' }]"
          @click="activeTab = 'pickup'"
        >取件地址</button>
      </div>

      <div class="address-list">
        <div v-for="addr in filteredAddresses" :key="addr.addressId" class="address-item">
          <div class="address-header">
            <span class="address-type" :class="addr.addressType === 1 ? 'type-receive' : 'type-pickup'">
              {{ addr.addressType === 1 ? '收货地址' : '取件地址' }}
            </span>
            <span v-if="addr.isDefault === 1" class="default-badge">默认</span>
          </div>
          <div class="address-content">
            <p class="address-main">{{ addr.address }}</p>
            <p class="address-detail">{{ addr.detailAddress }}</p>
            <p v-if="addr.contactPhone" class="address-phone">📞 {{ addr.contactPhone }}</p>
          </div>
          <div class="address-actions">
            <button class="action-btn" @click="setDefault(addr.addressId)">设为默认</button>
            <button class="action-btn edit" @click="editAddress(addr)">编辑</button>
            <button class="action-btn delete" @click="deleteAddress(addr.addressId)">删除</button>
          </div>
        </div>
        <div v-if="filteredAddresses.length === 0" class="empty-state">
          <span class="empty-icon">📍</span>
          <p>暂无地址</p>
        </div>
      </div>
    </div>
    <Footer />

    <el-dialog :model-value="showAdd" :title="editingAddress ? '编辑地址' : '添加地址'" width="400px">
      <el-form :model="form" :rules="rules" ref="formRef">
        <el-form-item label="地址类型" prop="addressType">
          <el-select v-model="form.addressType" placeholder="请选择地址类型">
            <el-option :label="1" :value="1">收货地址</el-option>
            <el-option :label="2" :value="2">取件地址</el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="详细地址" prop="detailAddress">
          <el-input v-model="form.detailAddress" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="form.isDefault">设为默认地址</el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="closeDialog">取消</el-button>
        <el-button type="primary" @click="submitAddress">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Header from '@/components/Header.vue'
import Footer from '@/components/Footer.vue'
import { getAddressList, addAddress, updateAddress, deleteAddress as apiDeleteAddress, setDefaultAddress } from '@/api/address'

const formRef = ref(null)
const showAdd = ref(false)
const activeTab = ref('all')
const editingAddress = ref(null)
const addresses = ref([])

const form = reactive({
  addressType: 1,
  address: '',
  detailAddress: '',
  contactPhone: '',
  isDefault: 0
})

const rules = {
  addressType: [{ required: true, message: '请选择地址类型', trigger: 'change' }],
  address: [{ required: true, message: '请输入地址', trigger: 'blur' }]
}

const filteredAddresses = ref([])

const fetchAddresses = async () => {
  try {
    const res = await getAddressList()
    addresses.value = res.data || []
    filterAddresses()
  } catch (e) {
    console.log('fetch addresses error:', e)
  }
}

const filterAddresses = () => {
  if (activeTab.value === 'all') {
    filteredAddresses.value = addresses.value
  } else if (activeTab.value === 'receive') {
    filteredAddresses.value = addresses.value.filter(a => a.addressType === 1)
  } else {
    filteredAddresses.value = addresses.value.filter(a => a.addressType === 2)
  }
}

const editAddress = (addr) => {
  editingAddress.value = addr
  form.addressType = addr.addressType
  form.address = addr.address
  form.detailAddress = addr.detailAddress
  form.contactPhone = addr.contactPhone
  form.isDefault = addr.isDefault === 1
  showAdd.value = true
}

const closeDialog = () => {
  showAdd.value = false
  editingAddress.value = null
  form.addressType = 1
  form.address = ''
  form.detailAddress = ''
  form.contactPhone = ''
  form.isDefault = 0
}

const submitAddress = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate()
  if (!valid) return
  try {
    const data = {
      addressType: form.addressType,
      address: form.address,
      detailAddress: form.detailAddress,
      contactPhone: form.contactPhone,
      isDefault: form.isDefault ? 1 : 0
    }
    if (editingAddress.value) {
      await updateAddress(editingAddress.value.addressId, data)
    } else {
      await addAddress(data)
    }
    ElMessage.success('保存成功')
    closeDialog()
    await fetchAddresses()
  } catch (e) {
    console.log('submit address error:', e)
  }
}

const setDefault = async (id) => {
  try {
    await setDefaultAddress(id)
    ElMessage.success('设置成功')
    await fetchAddresses()
  } catch (e) {
    console.log('set default error:', e)
  }
}

const deleteAddress = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该地址吗？', '提示', { type: 'warning' })
    await apiDeleteAddress(id)
    ElMessage.success('删除成功')
    await fetchAddresses()
  } catch (e) {
    if (e !== 'cancel') {
      console.log('delete address error:', e)
    }
  }
}

watch(activeTab, () => {
  filterAddresses()
})

onMounted(() => {
  fetchAddresses()
})
</script>

<style scoped>
.address-page {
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

.add-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  padding: 8px 20px;
  border-radius: 20px;
  font-size: 14px;
  cursor: pointer;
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
}

.tab-btn.active {
  background: #fff;
  color: #667eea;
  font-weight: 500;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.address-item {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.address-header {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.address-type {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
}

.type-receive {
  background: #d4edda;
  color: #155724;
}

.type-pickup {
  background: #cce5ff;
  color: #004085;
}

.default-badge {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
}

.address-content {
  margin-bottom: 16px;
}

.address-main {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
}

.address-detail {
  font-size: 14px;
  color: #666;
  margin-bottom: 4px;
}

.address-phone {
  font-size: 14px;
  color: #999;
}

.address-actions {
  display: flex;
  gap: 12px;
}

.action-btn {
  padding: 6px 16px;
  border: 1px solid #ddd;
  background: #fff;
  border-radius: 12px;
  font-size: 13px;
  color: #666;
  cursor: pointer;
}

.action-btn.edit {
  border-color: #667eea;
  color: #667eea;
}

.action-btn.delete {
  border-color: #e74c3c;
  color: #e74c3c;
}

.empty-state {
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
</style>