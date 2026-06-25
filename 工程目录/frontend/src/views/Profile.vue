<template>
  <div class="profile-page">
    <Header />
    <div class="page-container">
      <div class="profile-card">
        <div class="avatar-section">
          <div class="avatar">
            <span class="avatar-icon">👤</span>
          </div>
          <div class="user-info">
            <h2>{{ userInfo?.username || '用户' }}</h2>
            <p>{{ userInfo?.phone || '未绑定手机号' }}</p>
            <div class="credit-info">
              <span class="credit-label">诚信积分</span>
              <span class="credit-value">{{ userInfo?.creditScore || 100 }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="menu-card">
        <div class="menu-item" @click="$router.push('/wallet')">
          <span class="menu-icon">💰</span>
          <span class="menu-text">我的钱包</span>
          <span class="menu-arrow">›</span>
        </div>
        <div class="menu-item" @click="$router.push('/address')">
          <span class="menu-icon">📍</span>
          <span class="menu-text">地址管理</span>
          <span class="menu-arrow">›</span>
        </div>
        <div class="menu-item" @click="$router.push('/orders')">
          <span class="menu-icon">📋</span>
          <span class="menu-text">我的订单</span>
          <span class="menu-arrow">›</span>
        </div>
        <div class="menu-item" @click="$router.push('/messages')">
          <span class="menu-icon">💬</span>
          <span class="menu-text">消息中心</span>
          <span class="menu-arrow">›</span>
        </div>
        <div class="menu-item" @click="$router.push('/notices')">
          <span class="menu-icon">📢</span>
          <span class="menu-text">系统通知</span>
          <span class="menu-arrow">›</span>
        </div>
        <div class="menu-item" @click="showEditProfile = true">
          <span class="menu-icon">✏️</span>
          <span class="menu-text">编辑资料</span>
          <span class="menu-arrow">›</span>
        </div>
        <div class="menu-item" @click="showChangePwd = true">
          <span class="menu-icon">🔒</span>
          <span class="menu-text">修改密码</span>
          <span class="menu-arrow">›</span>
        </div>
        <div class="menu-item" @click="handleWechat">
          <span class="menu-icon">💚</span>
          <span class="menu-text">{{ userInfo?.wechatOpenid ? '解绑微信' : '绑定微信' }}</span>
          <span class="menu-arrow">›</span>
        </div>
      </div>

      <div class="menu-card">
        <div class="menu-item danger" @click="handleLogout">
          <span class="menu-icon">🚪</span>
          <span class="menu-text">退出登录</span>
          <span class="menu-arrow">›</span>
        </div>
      </div>
    </div>
    <Footer />

    <el-dialog v-model="showEditProfile" title="编辑资料" width="400px">
      <el-form :model="editForm" :rules="editRules" ref="editRef">
        <el-form-item label="昵称" prop="username">
          <el-input v-model="editForm.username" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditProfile = false">取消</el-button>
        <el-button type="primary" @click="submitEditProfile">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showChangePwd" title="修改密码" width="400px">
      <el-form :model="pwdForm" :rules="pwdRules" ref="pwdRef">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showChangePwd = false">取消</el-button>
        <el-button type="primary" @click="submitChangePwd">修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import Header from '@/components/Header.vue'
import Footer from '@/components/Footer.vue'
import { useUserStore } from '@/stores/user'
import { updateProfile, updatePassword, bindWechat, unbindWechat } from '@/api/user'

const router = useRouter()
const userStore = useUserStore()

const editRef = ref(null)
const pwdRef = ref(null)
const showEditProfile = ref(false)
const showChangePwd = ref(false)

const userInfo = ref(null)

const editForm = reactive({
  username: '',
  phone: ''
})

const editRules = {
  username: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }]
}

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: (rule, value, callback) => {
      if (value !== pwdForm.newPassword) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }, trigger: 'blur' }
  ]
}

const fetchProfile = async () => {
  try {
    await userStore.fetchProfile()
    userInfo.value = userStore.userInfo
  } catch (e) {
    console.log('fetch profile error:', e)
  }
}

const submitEditProfile = async () => {
  if (!editRef.value) return
  const valid = await editRef.value.validate()
  if (!valid) return
  try {
    await updateProfile({
      username: editForm.username,
      phone: editForm.phone
    })
    ElMessage.success('修改成功')
    showEditProfile.value = false
    await fetchProfile()
  } catch (e) {
    console.log('update profile error:', e)
  }
}

const submitChangePwd = async () => {
  if (!pwdRef.value) return
  const valid = await pwdRef.value.validate()
  if (!valid) return
  try {
    await updatePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码修改成功')
    showChangePwd.value = false
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirmPassword = ''
  } catch (e) {
    console.log('update password error:', e)
  }
}

const handleWechat = async () => {
  try {
    if (userInfo.value?.wechatOpenid) {
      await ElMessageBox.confirm('确定要解绑微信吗？', '提示', { type: 'warning' })
      await unbindWechat()
      ElMessage.success('解绑成功')
    } else {
      await bindWechat({ wechatOpenid: 'wx_' + Date.now() })
      ElMessage.success('绑定成功')
    }
    await fetchProfile()
  } catch (e) {
    if (e !== 'cancel') {
      console.log('wechat bind error:', e)
    }
  }
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
    await userStore.logout()
    router.push('/login')
  } catch (e) {
    if (e !== 'cancel') {
      console.log('logout error:', e)
    }
  }
}

onMounted(() => {
  fetchProfile()
})
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
}

.page-container {
  padding: 24px;
  max-width: 600px;
  margin: 0 auto;
}

.profile-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  padding: 32px;
  margin-bottom: 20px;
  color: #fff;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 20px;
}

.avatar {
  width: 80px;
  height: 80px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-icon {
  font-size: 40px;
}

.user-info h2 {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 8px;
}

.user-info p {
  font-size: 14px;
  opacity: 0.8;
  margin-bottom: 12px;
}

.credit-info {
  display: flex;
  align-items: center;
  gap: 8px;
  background: rgba(255, 255, 255, 0.2);
  padding: 4px 12px;
  border-radius: 20px;
}

.credit-label {
  font-size: 12px;
}

.credit-value {
  font-size: 16px;
  font-weight: bold;
}

.menu-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background 0.3s;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-item:hover {
  background: #f8f9fa;
}

.menu-item.danger {
  color: #e74c3c;
}

.menu-icon {
  font-size: 20px;
  margin-right: 12px;
}

.menu-text {
  flex: 1;
  font-size: 15px;
  color: #333;
}

.menu-arrow {
  font-size: 20px;
  color: #999;
}
</style>