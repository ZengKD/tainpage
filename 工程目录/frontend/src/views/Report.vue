<template>
  <div class="report-page">
    <Header />
    <div class="page-container">
      <div class="page-header">
        <button @click="$router.back()" class="back-btn">← 返回</button>
        <h1>举报中心</h1>
      </div>

      <div class="report-card">
        <div class="card-title">提交举报</div>
        <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
          <el-form-item label="举报对象类型" prop="targetType">
            <el-select v-model="form.targetType" placeholder="请选择举报对象类型" size="large">
              <el-option :label="1" :value="1">订单</el-option>
              <el-option :label="2" :value="2">用户骑手</el-option>
              <el-option :label="3" :value="3">评价</el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="被举报对象ID" prop="targetId">
            <el-input v-model="form.targetId" type="number" placeholder="请输入被举报对象ID" size="large" />
          </el-form-item>
          <el-form-item label="举报原因" prop="reportReason">
            <el-input v-model="form.reportReason" type="textarea" placeholder="请详细描述举报原因" :rows="4" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="submitReport" :loading="loading" size="large" style="width: 100%;">
              提交举报
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="report-card">
        <div class="card-title">我的举报记录</div>
        <div class="report-list">
          <div v-for="report in reports" :key="report.reportId" class="report-item">
            <div class="report-info">
              <span class="report-target">{{ targetTypeDesc(report.targetType) }} #{{ report.targetId }}</span>
              <span class="report-status" :class="statusClass(report.handleStatus)">{{ handleStatusDesc(report.handleStatus) }}</span>
            </div>
            <p class="report-reason">{{ report.reportReason }}</p>
            <span class="report-time">{{ report.createTime }}</span>
          </div>
          <div v-if="reports.length === 0" class="empty-state">
            <span class="empty-icon">📝</span>
            <p>暂无举报记录</p>
          </div>
        </div>
      </div>
    </div>
    <Footer />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import Header from '@/components/Header.vue'
import Footer from '@/components/Footer.vue'
import { addReport, getReportList } from '@/api/report'

const formRef = ref(null)
const loading = ref(false)
const reports = ref([])

const form = reactive({
  targetType: '',
  targetId: '',
  reportReason: ''
})

const rules = {
  targetType: [{ required: true, message: '请选择举报对象类型', trigger: 'change' }],
  targetId: [{ required: true, message: '请输入被举报对象ID', trigger: 'blur' }],
  reportReason: [{ required: true, message: '请描述举报原因', trigger: 'blur' }]
}

const targetTypeDesc = (type) => {
  const types = { 1: '订单', 2: '用户骑手', 3: '评价' }
  return types[type] || '未知'
}

const handleStatusDesc = (status) => {
  const statusMap = { 1: '待处理', 2: '已处理', 3: '驳回' }
  return statusMap[status] || '未知'
}

const statusClass = (status) => {
  const classes = { 1: 'status-pending', 2: 'status-handled', 3: 'status-rejected' }
  return classes[status] || ''
}

const submitReport = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate()
  if (!valid) return

  loading.value = true
  try {
    await addReport({
      targetType: form.targetType,
      targetId: form.targetId,
      reportReason: form.reportReason
    })
    ElMessage.success('举报已提交')
    form.targetType = ''
    form.targetId = ''
    form.reportReason = ''
    await fetchReports()
  } catch (e) {
    console.log('submit report error:', e)
  } finally {
    loading.value = false
  }
}

const fetchReports = async () => {
  try {
    const res = await getReportList()
    reports.value = res.data || []
  } catch (e) {
    console.log('fetch reports error:', e)
  }
}

onMounted(() => {
  fetchReports()
})
</script>

<style scoped>
.report-page {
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

.report-card {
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

.report-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.report-item {
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
}

.report-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.report-target {
  font-size: 15px;
  font-weight: 500;
  color: #333;
}

.report-status {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
}

.status-pending { background: #fff3cd; color: #856404; }
.status-handled { background: #d4edda; color: #155724; }
.status-rejected { background: #f8d7da; color: #721c24; }

.report-reason {
  font-size: 14px;
  color: #666;
  line-height: 1.4;
  margin-bottom: 8px;
}

.report-time {
  font-size: 12px;
  color: #999;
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
</style>