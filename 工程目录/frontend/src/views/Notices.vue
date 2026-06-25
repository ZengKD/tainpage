<template>
  <div class="notices-page">
    <Header />
    <div class="page-container">
      <div class="page-header">
        <button @click="$router.back()" class="back-btn">← 返回</button>
        <h1>系统通知</h1>
        <button class="read-all-btn" @click="markAllRead">全部已读</button>
      </div>

      <div class="notice-list">
        <div 
          v-for="notice in notices" 
          :key="notice.noticeId" 
          :class="['notice-item', { unread: notice.isRead === 0 }]"
          @click="markRead(notice.noticeId)"
        >
          <div class="notice-icon" :class="noticeTypeClass(notice.noticeType)">
            {{ noticeTypeIcon(notice.noticeType) }}
          </div>
          <div class="notice-content">
            <div class="notice-header">
              <span class="notice-title">{{ notice.title }}</span>
              <span class="notice-time">{{ notice.createTime }}</span>
            </div>
            <p class="notice-desc">{{ notice.content }}</p>
          </div>
          <div v-if="notice.isRead === 0" class="unread-dot"></div>
        </div>
        <div v-if="notices.length === 0" class="empty-state">
          <span class="empty-icon">📢</span>
          <p>暂无通知</p>
        </div>
      </div>

      <div v-if="noticePage.total > noticePage.size" class="pagination">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="noticePage.page"
          :page-sizes="[10, 20, 50]"
          :page-size="noticePage.size"
          :total="noticePage.total"
          layout="total, sizes, prev, pager, next, jumper"
        />
      </div>
    </div>
    <Footer />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import Header from '@/components/Header.vue'
import Footer from '@/components/Footer.vue'
import { getNoticeList, markNoticeRead } from '@/api/message'

const notices = ref([])
const noticePage = ref({ total: 0, page: 1, size: 10 })

const noticeTypeIcon = (type) => {
  const icons = { 1: '📦', 2: '📢', 3: '⚠️' }
  return icons[type] || '📋'
}

const noticeTypeClass = (type) => {
  const classes = { 1: 'type-order', 2: 'type-system', 3: 'type-warning' }
  return classes[type] || ''
}

const fetchNotices = async (params = {}) => {
  try {
    const res = await getNoticeList(params)
    notices.value = res.data.list || []
    noticePage.value = {
      total: res.data.total || 0,
      page: res.data.page || 1,
      size: res.data.size || 10
    }
  } catch (e) {
    console.log('fetch notices error:', e)
  }
}

const markRead = async (id) => {
  try {
    await markNoticeRead(id)
    const notice = notices.value.find(n => n.noticeId === id)
    if (notice) notice.isRead = 1
  } catch (e) {
    console.log('mark read error:', e)
  }
}

const markAllRead = async () => {
  try {
    const unreadNotices = notices.value.filter(n => n.isRead === 0)
    for (const notice of unreadNotices) {
      await markNoticeRead(notice.noticeId)
      notice.isRead = 1
    }
    ElMessage.success('全部已读')
  } catch (e) {
    console.log('mark all read error:', e)
  }
}

const handleSizeChange = (size) => {
  fetchNotices({ page: 1, size })
}

const handleCurrentChange = (page) => {
  fetchNotices({ page, size: noticePage.value.size })
}

onMounted(() => {
  fetchNotices()
})
</script>

<style scoped>
.notices-page {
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

.read-all-btn {
  background: #f8f9fa;
  border: none;
  padding: 8px 16px;
  border-radius: 12px;
  font-size: 14px;
  color: #667eea;
  cursor: pointer;
}

.read-all-btn:hover {
  background: #e9ecef;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notice-item {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  display: flex;
  align-items: flex-start;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: background 0.3s;
}

.notice-item:hover {
  background: #f8f9fa;
}

.notice-item.unread {
  background: rgba(102, 126, 234, 0.05);
}

.notice-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  margin-right: 12px;
}

.type-order { background: #d4edda; }
.type-system { background: #cce5ff; }
.type-warning { background: #fff3cd; }

.notice-content {
  flex: 1;
}

.notice-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.notice-title {
  font-size: 15px;
  font-weight: 500;
  color: #333;
}

.notice-time {
  font-size: 12px;
  color: #999;
}

.notice-desc {
  font-size: 14px;
  color: #666;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.unread-dot {
  width: 8px;
  height: 8px;
  background: #e74c3c;
  border-radius: 50%;
  margin-top: 8px;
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

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>