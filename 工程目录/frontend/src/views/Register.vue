<template>
  <div class="register-page">
    <div class="register-container">
      <div class="register-header">
        <div class="logo">
          <span class="logo-icon">🏃</span>
          <span class="logo-text">校园跑腿</span>
        </div>
        <p class="slogan">注册成为新用户</p>
      </div>
      <div class="register-form">
        <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
          <el-form-item label="昵称" prop="username">
            <el-input v-model="form.username" placeholder="请输入昵称" size="large">
              <template #prefix><span>👤</span></template>
            </el-input>
          </el-form-item>
          <el-form-item label="登录账号" prop="loginName">
            <el-input v-model="form.loginName" placeholder="请设置登录账号" size="large">
              <template #prefix><span>📝</span></template>
            </el-input>
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号" size="large">
              <template #prefix><span>📱</span></template>
            </el-input>
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" placeholder="请设置密码（6-20位）" size="large" show-password>
              <template #prefix><span>🔑</span></template>
            </el-input>
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" size="large" show-password>
              <template #prefix><span>🔑</span></template>
            </el-input>
          </el-form-item>
          <el-form-item label="学校" prop="schoolId">
            <el-select v-model="form.schoolId" placeholder="请选择学校" size="large">
              <el-option v-for="school in schoolList" :key="school.schoolId" :label="school.schoolName" :value="school.schoolId" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleRegister" :loading="loading" size="large" style="width: 100%;">
              注 册
            </el-button>
          </el-form-item>
        </el-form>
        <div class="register-footer">
          <span>已有账号？</span>
          <router-link to="/login" class="login-link">立即登录</router-link>
        </div>
      </div>
    </div>
    <div class="register-bg"></div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getSchoolList } from '@/api/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const schoolList = ref([])

const form = reactive({
  username: '',
  loginName: '',
  phone: '',
  password: '',
  confirmPassword: '',
  schoolId: ''
})

const rules = {
  username: [
    { required: true, message: '请输入昵称', trigger: 'blur' }
  ],
  loginName: [
    { required: true, message: '请设置登录账号', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请设置密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: (rule, value, callback) => {
      if (value !== form.password) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }, trigger: 'blur' }
  ],
  schoolId: [
    { required: true, message: '请选择学校', trigger: 'change' }
  ]
}

const handleRegister = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate()
  if (!valid) return

  loading.value = true
  try {
    const data = {
      username: form.username,
      loginName: form.loginName,
      phone: form.phone,
      password: form.password,
      schoolId: form.schoolId
    }
    await userStore.register(data)
    ElMessage.success('注册成功')
    router.push('/login')
  } catch (e) {
    console.log('register error:', e)
  } finally {
    loading.value = false
  }
}

const fetchSchools = async () => {
  try {
    const res = await getSchoolList()
    schoolList.value = res.data || []
  } catch (e) {
    console.log('fetch schools error:', e)
  }
}

onMounted(() => {
  fetchSchools()
})
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
  overflow: hidden;
}

.register-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  z-index: -1;
}

.register-bg::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 60%);
  animation: rotate 20s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.register-container {
  background: #fff;
  border-radius: 20px;
  padding: 40px;
  width: 450px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  z-index: 1;
}

.register-header {
  text-align: center;
  margin-bottom: 24px;
}

.logo {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.logo-icon {
  font-size: 40px;
}

.logo-text {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.slogan {
  color: #999;
  font-size: 14px;
}

.register-footer {
  text-align: center;
  margin-top: 16px;
}

.register-footer span {
  color: #999;
  font-size: 14px;
}

.login-link {
  color: #f5576c;
  text-decoration: none;
  font-size: 14px;
  margin-left: 4px;
}

.login-link:hover {
  text-decoration: underline;
}
</style>