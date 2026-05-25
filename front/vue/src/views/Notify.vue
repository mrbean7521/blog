<template>
  <div class="notify-page">
    <nav class="navbar">
      <div class="nav-container">
        <router-link to="/" class="logo-area">📘 个人博客</router-link>
        <div class="nav-links">
          <router-link to="/">首页</router-link>
          <router-link to="/personal">个人中心</router-link>
          <button class="logout-btn" @click="logout">退出登录</button>
        </div>
      </div>
    </nav>

    <div class="notify-container">
      <div class="page-header">
        <h1>
          通知中心
          <span v-if="unreadTotal > 0" class="unread-badge">{{ unreadTotal }}条未读</span>
        </h1>
        <div>
          <button class="mark-all-btn" @click="markAllAsRead" v-if="notifyList.length > 0">全部标为已读</button>
          <button class="clear-all-btn" @click="clearAllNotifies" v-if="notifyList.length > 0">清空所有通知</button>
        </div>
      </div>

      <div class="notify-list">
        <div v-if="loading" class="loading">加载中...</div>
        <div v-else-if="notifyList.length === 0" class="empty-state">📭 暂无通知，去逛逛吧～</div>
        <div v-else>
          <div v-for="item in notifyList" :key="item.id" class="notify-item" :class="{ unread: item.isRead === 0 }">
            <div class="notify-icon">{{ getTypeIcon(item.type) }}</div>
            <div class="notify-content" @click="handleNotifyClick(item)">
              <div class="notify-text">{{ item.content }}</div>
              <div class="notify-time">{{ formatDate(item.createTime) }}</div>
            </div>
            <div class="notify-actions">
              <button class="delete-btn" @click.stop="deleteNotify(item.id)" title="删除通知">🗑️</button>
            </div>
          </div>
        </div>

        <div class="pagination" v-if="totalPages > 1">
          <button @click="changePage(1)" :disabled="pageNum === 1">首页</button>
          <button @click="changePage(pageNum - 1)" :disabled="pageNum === 1">上一页</button>
          <span class="page-info">第 {{ pageNum }} / {{ totalPages }} 页</span>
          <button @click="changePage(pageNum + 1)" :disabled="pageNum === totalPages">下一页</button>
          <button @click="changePage(totalPages)" :disabled="pageNum === totalPages">末页</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const API_BASE = 'http://localhost:8080/api'

const notifyList = ref([])
const loading = ref(true)
const unreadTotal = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const totalPages = ref(0)

const currentAuthorId = localStorage.getItem('authorId')

const fetchNotifies = async () => {
  loading.value = true
  try {
    const res = await axios.get(`${API_BASE}/notifies?authorId=${currentAuthorId}&pageNum=${pageNum.value}&pageSize=${pageSize.value}`)
    if (res.data.code === 200) {
      notifyList.value = res.data.data.rows || res.data.data
      total.value = res.data.total
      totalPages.value = Math.ceil(total.value / pageSize.value)
      unreadTotal.value = notifyList.value.filter(n => n.isRead === 0).length
    }
  } catch (err) { console.error('请求通知失败', err) }
  finally { loading.value = false }
}

const markAsRead = async (notifyId) => {
  try {
    const res = await axios.put(`${API_BASE}/notifies/${notifyId}/read`)
    if (res.data.code === 200) {
      const item = notifyList.value.find(n => n.id === notifyId)
      if (item && item.isRead === 0) {
        item.isRead = 1
        unreadTotal.value--
      }
      return true
    }
    return false
  } catch (err) { return false }
}

const handleNotifyClick = async (item) => {
  if (item.isRead === 0) await markAsRead(item.id)
  if (item.articleId) router.push(`/article/${item.articleId}`)
}

const deleteNotify = async (id) => {
  if (!confirm('确定删除该通知？')) return
  try {
    await axios.delete(`${API_BASE}/notifies/${id}`)
    fetchNotifies()
  } catch (err) { alert('删除失败') }
}

const markAllAsRead = async () => {
  for (const item of notifyList.value) {
    if (item.isRead === 0) await markAsRead(item.id)
  }
}

const clearAllNotifies = async () => {
  if (!confirm('确定清空所有通知？')) return
  try {
    await axios.delete(`${API_BASE}/notifies/clear?authorId=${currentAuthorId}`)
    notifyList.value = []
    unreadTotal.value = 0
  } catch (err) { alert('清空失败') }
}

const changePage = (page) => {
  pageNum.value = page
  fetchNotifies()
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getFullYear()}-${d.getMonth()+1}-${d.getDate()} ${d.getHours()}:${d.getMinutes()}`
}

const getTypeIcon = (type) => {
  const icons = { like: '❤️', comment: '💬', follow: '👤', system: '🔔' }
  return icons[type] || '🔔'
}

const logout = () => {
  localStorage.clear()
  router.push('/login')
}

onMounted(() => {
  if (!localStorage.getItem('isLoggedIn')) {
    router.push('/login')
    return
  }
  fetchNotifies()
})
</script>

<style scoped>
.notify-page { min-height: 100vh; background: #f5f7fb; }
.navbar { background: white; box-shadow: 0 2px 12px rgba(0,0,0,0.05); position: sticky; top: 0; z-index: 100; padding: 0 2rem; }
.nav-container { max-width: 1400px; margin: 0 auto; display: flex; justify-content: space-between; align-items: center; height: 70px; }
.logo-area { font-size: 1.6rem; font-weight: 700; background: linear-gradient(135deg, #667eea, #764ba2); -webkit-background-clip: text; background-clip: text; color: transparent; text-decoration: none; }
.nav-links { display: flex; gap: 2rem; align-items: center; }
.nav-links a { text-decoration: none; color: #1f2937; font-weight: 500; transition: color 0.2s; }
.nav-links a:hover { color: #667eea; }
.logout-btn { background: #ef4444; color: white; border: none; padding: 0.5rem 1.2rem; border-radius: 2rem; cursor: pointer; }
.notify-container { max-width: 900px; margin: 2rem auto; padding: 0 1.5rem; }
.page-header { margin-bottom: 1.5rem; display: flex; justify-content: space-between; align-items: baseline; flex-wrap: wrap; gap: 1rem; }
.page-header h1 { font-size: 1.8rem; font-weight: 600; color: #1f2937; }
.unread-badge { background: #ef4444; color: white; padding: 0.2rem 0.6rem; border-radius: 20px; font-size: 0.8rem; margin-left: 0.5rem; }
.mark-all-btn, .clear-all-btn { background: none; border: 1px solid #cbd5e1; padding: 0.4rem 1rem; border-radius: 2rem; color: #4b5563; cursor: pointer; transition: 0.2s; margin-left: 0.5rem; }
.mark-all-btn:hover, .clear-all-btn:hover { background: #f3f4f6; border-color: #9ca3af; }
.clear-all-btn { border-color: #ef4444; color: #ef4444; }
.clear-all-btn:hover { background: #fee2e2; border-color: #dc2626; }
.notify-list { background: white; border-radius: 1.5rem; overflow: hidden; box-shadow: 0 4px 12px rgba(0,0,0,0.03); }
.notify-item { display: flex; align-items: center; justify-content: space-between; padding: 1.2rem 1.5rem; border-bottom: 1px solid #f0f0f0; transition: background 0.2s; }
.notify-item:hover { background: #fafafa; }
.notify-item.unread { background: #fefce8; }
.notify-content { flex: 1; cursor: pointer; }
.notify-icon { font-size: 1.5rem; margin-right: 1rem; flex-shrink: 0; }
.notify-text { font-size: 0.95rem; color: #1f2937; margin-bottom: 0.3rem; word-break: break-word; }
.notify-time { font-size: 0.75rem; color: #9ca3af; }
.notify-actions { display: flex; gap: 0.5rem; flex-shrink: 0; margin-left: 1rem; }
.delete-btn { background: none; border: none; font-size: 1.1rem; cursor: pointer; color: #9ca3af; transition: color 0.2s; }
.delete-btn:hover { color: #ef4444; }
.empty-state { text-align: center; padding: 3rem; color: #9ca3af; }
.loading { text-align: center; padding: 2rem; color: #6b7280; }
.pagination { display: flex; justify-content: center; align-items: center; gap: 0.5rem; margin-top: 1.5rem; flex-wrap: wrap; padding: 1rem; }
.pagination button { background: white; border: 1px solid #e5e7eb; padding: 0.4rem 0.8rem; border-radius: 0.5rem; cursor: pointer; transition: 0.2s; color: #374151; }
.pagination button:hover:not(:disabled) { background: #f3f4f6; border-color: #9ca3af; }
.pagination button:disabled { opacity: 0.5; cursor: not-allowed; }
.pagination .page-info { color: #6b7280; font-size: 0.9rem; padding: 0 0.5rem; }
@media (max-width: 640px) { .notify-item { flex-wrap: wrap; } .notify-icon { margin-bottom: 0.5rem; } }
</style>
