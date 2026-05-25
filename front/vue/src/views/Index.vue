<template>
  <div class="index-page">
    <nav class="navbar">
      <div class="nav-container">
        <div class="logo-area">📘 个人博客</div>
        <div class="nav-links">
          <router-link to="/">首页</router-link>
          <router-link to="/personal">个人中心</router-link>
          <button class="notify-btn" @click="goToNotify">
            🔔
            <span v-if="unreadCount > 0" class="notify-badge">{{ unreadCount > 99 ? '99+' : unreadCount }}</span>
          </button>
          <button class="logout-btn" @click="logout">退出登录</button>
        </div>
      </div>
    </nav>

    <div class="main-layout">
      <aside class="sidebar">
        <h3>📂 文章分类</h3>
        <ul>
          <li><a @click="setCategory('all')" :class="{active: currentCategory === 'all'}">📄 全部文章</a></li>
          <li><a @click="setCategory('tech')" :class="{active: currentCategory === 'tech'}">💻 技术分享</a></li>
          <li><a @click="setCategory('life')" :class="{active: currentCategory === 'life'}">🌿 生活随笔</a></li>
          <li><a @click="setCategory('notes')" :class="{active: currentCategory === 'notes'}">📘 学习笔记</a></li>
          <li><a @click="setCategory('ai')" :class="{active: currentCategory === 'ai'}">🤖 人工智能</a></li>
          <li><a @click="setCategory('frontend')" :class="{active: currentCategory === 'frontend'}">🎨 前端开发</a></li>
          <li><a @click="setCategory('backend')" :class="{active: currentCategory === 'backend'}">⚙️ 后端架构</a></li>
          <li><a @click="setCategory('database')" :class="{active: currentCategory === 'database'}">🗄️ 数据库</a></li>
          <li><a @click="setCategory('devops')" :class="{active: currentCategory === 'devops'}">🚀 运维部署</a></li>
          <li><a @click="setCategory('reading')" :class="{active: currentCategory === 'reading'}">📚 读书笔记</a></li>
          <li><a @click="setCategory('movie')" :class="{active: currentCategory === 'movie'}">🎬 影视评论</a></li>
        </ul>
      </aside>

      <main class="content-area">
        <div class="search-bar">
          <input type="text" v-model="searchKeyword" placeholder="搜索文章标题或简介..." @keyup.enter="searchArticles">
          <button @click="searchArticles">🔍 搜索</button>
        </div>
        
        <div v-if="loadingArticles" style="text-align:center; padding:2rem;">加载中...</div>
        <div v-else>
          <div class="article-list">
            <div v-for="article in articles" :key="article.id" class="article-card" @click="viewArticle(article.id)">
              <h3>{{ article.title }}</h3>
              <p>{{ article.brief }}</p>
              <div class="article-meta">
                <span>✍️ {{ article.authorname || '匿名' }}</span>
                <span>📅 {{ formatDate(article.pubtime) }}</span>
                <span>📂 {{ getTypeName(article.type) }}</span>
                <span>❤️ {{ article.likeCount || 0 }}</span>
              </div>
            </div>
            <div v-if="articles.length === 0" style="text-align:center; color:#9ca3af; padding:2rem;">暂无文章</div>
          </div>
          
          <div class="pagination" v-if="totalPages > 1">
            <button @click="changePage(1)" :disabled="pageNum === 1">首页</button>
            <button @click="changePage(pageNum - 1)" :disabled="pageNum === 1">上一页</button>
            <span>第 {{ pageNum }} / {{ totalPages }} 页</span>
            <button @click="changePage(pageNum + 1)" :disabled="pageNum === totalPages">下一页</button>
            <button @click="changePage(totalPages)" :disabled="pageNum === totalPages">末页</button>
          </div>
        </div>
      </main>

      <aside class="profile-card">
        <img :src="avatarUrl" alt="头像" class="avatar">
        <div class="nickname">{{ user.nickname }}</div>
        <div class="bio">{{ user.bio }}</div>
        <div class="stats-row">
          <div class="stat-item" @click="goToUserArticles"><div class="stat-number">{{ stats.articleCount }}</div><div class="stat-label">文章</div></div>
          <div class="stat-item" @click="goToFollowList"><div class="stat-number">{{ stats.followCount }}</div><div class="stat-label">关注</div></div>
          <div class="stat-item" @click="goToFansList"><div class="stat-number">{{ stats.fansCount }}</div><div class="stat-label">粉丝</div></div>
        </div>
        <router-link to="/personal" class="manage-link">✏️ 编辑个人资料</router-link>
        <button v-if="isAdmin" class="admin-btn" @click="goToAdmin">⚙️ 后台管理</button>
        <button class="publish-btn" @click="goToPublish">📝 发布文章</button>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const API_BASE = 'http://localhost:8080/api'
const PAGE_SIZE = 8

const user = ref({ nickname: '', bio: '', avatar: '/image/default_avatar.jpg', permission: 0 })
const stats = ref({ articleCount: 0, followCount: 0, fansCount: 0 })
const unreadCount = ref(0)
const searchKeyword = ref('')
const currentCategory = ref('all')
const articles = ref([])
const loadingArticles = ref(true)
const pageNum = ref(1)
const total = ref(0)

const authorId = localStorage.getItem('authorId')
const isAdmin = computed(() => localStorage.getItem('userPermission') == 1)
const totalPages = computed(() => Math.ceil(total.value / PAGE_SIZE))

const avatarUrl = computed(() => {
  if (!user.value.avatar) return '/image/default_avatar.jpg'
  if (user.value.avatar.startsWith('http')) return user.value.avatar
  return `http://localhost:8080${user.value.avatar}`
})

const fetchArticles = async () => {
  loadingArticles.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: PAGE_SIZE }
    if (searchKeyword.value.trim()) params.title = searchKeyword.value
    if (currentCategory.value !== 'all') params.type = currentCategory.value
    const res = await axios.get(`${API_BASE}/articles`, { params })
    if (res.data.code === 200) {
      articles.value = res.data.data.rows || res.data.data
      total.value = res.data.data.total || articles.value.length
    }
  } catch (err) { console.error(err) }
  finally { loadingArticles.value = false }
}

const changePage = (page) => {
  if (page < 1 || page > totalPages.value) return
  pageNum.value = page
  fetchArticles()
}

const searchArticles = () => {
  pageNum.value = 1
  fetchArticles()
}

const setCategory = (category) => {
  currentCategory.value = category
  pageNum.value = 1
  fetchArticles()
}

const loadUserStats = async () => {
  if (!authorId) return
  try {
    const followRes = await axios.get(`${API_BASE}/follows/${authorId}/count/following`)
    if (followRes.data.code === 200) stats.value.followCount = followRes.data.count !== undefined ? followRes.data.count : 0
    const fansRes = await axios.get(`${API_BASE}/follows/${authorId}/count/followers`)
    if (fansRes.data.code === 200) stats.value.fansCount = fansRes.data.count !== undefined ? fansRes.data.count : 0
    const userRes = await axios.get(`${API_BASE}/users/${authorId}`)
    if (userRes.data.code === 200) {
      stats.value.articleCount = userRes.data.data.articleCount || 0
      user.value.nickname = userRes.data.data.authorname || userRes.data.data.username
      user.value.bio = userRes.data.data.brief || '这个人很懒，什么都没写~'
      user.value.avatar = userRes.data.data.avatar || '/image/default_avatar.jpg'
      user.value.permission = userRes.data.data.permission || 0
    }
  } catch (err) { console.warn(err) }
}

const fetchUnreadCount = async () => {
  if (!authorId) return
  try {
    const res = await axios.get(`${API_BASE}/notifies/unread/count?authorId=${authorId}`)
    if (res.data.code === 200) unreadCount.value = res.data.count || res.data.data
  } catch (err) { console.warn(err) }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

const getTypeName = (type) => {
  const types = { tech: '技术分享', life: '生活随笔', notes: '学习笔记', ai: '人工智能', frontend: '前端开发', backend: '后端架构', database: '数据库', devops: '运维部署', reading: '读书笔记', movie: '影视评论' }
  return types[type] || type
}

const viewArticle = (id) => router.push(`/article/${id}`)
const goToNotify = () => router.push('/notify')
const goToPublish = () => router.push('/add-article')
const goToAdmin = () => router.push('/manage')
const goToUserArticles = () => router.push('/article-list')
const goToFollowList = () => router.push('/follow-list')
const goToFansList = () => router.push('/fans-list')

const logout = () => {
  localStorage.clear()
  router.push('/login')
}

onMounted(() => {
  if (!localStorage.getItem('isLoggedIn')) {
    router.push('/login')
    return
  }
  fetchArticles()
  loadUserStats()
  fetchUnreadCount()
})
</script>

<style scoped>
.index-page {
  min-height: 100vh;
  background: #f5f7fb;
}

.navbar {
  background: white;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
  position: sticky;
  top: 0;
  z-index: 100;
  padding: 0 2rem;
}

.nav-container {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 70px;
}

.logo-area {
  font-size: 1.6rem;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea, #764ba2);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.nav-links {
  display: flex;
  gap: 2rem;
  align-items: center;
}

.nav-links a {
  text-decoration: none;
  color: #1f2937;
  font-weight: 500;
  transition: color 0.2s;
}

.nav-links a:hover {
  color: #667eea;
}

.notify-btn {
  position: relative;
  background: none;
  border: none;
  font-size: 1.2rem;
  cursor: pointer;
  color: #1f2937;
}

.notify-badge {
  position: absolute;
  top: -8px;
  right: -12px;
  background: #ef4444;
  color: white;
  font-size: 0.7rem;
  font-weight: bold;
  padding: 2px 6px;
  border-radius: 20px;
  min-width: 18px;
  text-align: center;
}

.logout-btn {
  background: #ef4444;
  color: white;
  border: none;
  padding: 0.5rem 1.2rem;
  border-radius: 2rem;
  font-weight: 500;
  cursor: pointer;
  transition: 0.2s;
}

.logout-btn:hover {
  background: #dc2626;
}

.main-layout {
  max-width: 1400px;
  margin: 2rem auto;
  padding: 0 2rem;
  display: flex;
  gap: 2rem;
}

.sidebar {
  width: 240px;
  flex-shrink: 0;
  background: white;
  border-radius: 1.5rem;
  padding: 1.5rem 1rem;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
  height: fit-content;
  position: sticky;
  top: 90px;
}

.sidebar h3 {
  font-size: 1rem;
  color: #6b7280;
  margin-bottom: 1rem;
  padding-left: 0.5rem;
}

.sidebar a {
  display: block;
  padding: 0.6rem 1rem;
  border-radius: 1rem;
  text-decoration: none;
  color: #374151;
  transition: all 0.2s;
  font-weight: 500;
  cursor: pointer;
}

.sidebar a:hover, .sidebar a.active {
  background: #f3f4f6;
  color: #667eea;
}

.content-area {
  flex: 1;
  background: white;
  border-radius: 1.5rem;
  padding: 1.8rem;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

.search-bar {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 2rem;
}

.search-bar input {
  flex: 1;
  padding: 0.8rem 1.2rem;
  border: 1px solid #e5e7eb;
  border-radius: 2rem;
  font-size: 0.9rem;
  outline: none;
}

.search-bar button {
  background: #667eea;
  border: none;
  padding: 0 1.5rem;
  border-radius: 2rem;
  color: white;
  font-weight: 500;
  cursor: pointer;
}

.article-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.article-card {
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 1rem;
  cursor: pointer;
  transition: 0.2s;
}

.article-card:hover {
  background: #fafafa;
  padding-left: 0.5rem;
}

.article-card h3 {
  font-size: 1.3rem;
  margin-bottom: 0.5rem;
  color: #1f2937;
}

.article-card p {
  color: #6b7280;
  line-height: 1.5;
}

.article-meta {
  font-size: 0.8rem;
  color: #9ca3af;
  margin-top: 0.5rem;
  display: flex;
  flex-wrap: wrap;
  gap: 0.8rem;
}

.profile-card {
  width: 260px;
  flex-shrink: 0;
  background: white;
  border-radius: 1.5rem;
  padding: 1.5rem;
  text-align: center;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
  height: fit-content;
  position: sticky;
  top: 90px;
}

.profile-card .avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 0.8rem;
  border: 3px solid #667eea;
}

.profile-card .nickname {
  font-size: 1.2rem;
  font-weight: 600;
  color: #1f2937;
}

.profile-card .bio {
  font-size: 0.8rem;
  color: #6b7280;
  margin: 0.5rem 0;
}

.stats-row {
  display: flex;
  justify-content: space-around;
  margin: 1rem 0;
  gap: 0.5rem;
}

.stat-item {
  text-align: center;
  cursor: pointer;
  flex: 1;
  transition: 0.2s;
}

.stat-item:hover {
  transform: translateY(-2px);
}

.stat-number {
  font-size: 1.2rem;
  font-weight: 700;
  color: #1f2937;
}

.stat-label {
  font-size: 0.7rem;
  color: #6b7280;
}

.profile-card .manage-link {
  display: inline-block;
  margin-top: 0.8rem;
  background: #f3f4f6;
  padding: 0.4rem 1rem;
  border-radius: 2rem;
  text-decoration: none;
  font-size: 0.8rem;
  color: #667eea;
}

.publish-btn {
  background: #10b981;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 2rem;
  font-weight: 500;
  cursor: pointer;
  margin-top: 1rem;
  width: 100%;
}

.admin-btn {
  background: #8b5cf6;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 2rem;
  font-weight: 500;
  cursor: pointer;
  margin-top: 0.5rem;
  width: 100%;
}

.pagination {
  margin-top: 1.5rem;
  display: flex;
  gap: 0.5rem;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
}

.pagination button {
  background: #e2e8f0;
  border: none;
  padding: 0.3rem 0.8rem;
  border-radius: 0.3rem;
  cursor: pointer;
  color: #1e293b;
}

.pagination button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pagination span {
  font-size: 0.9rem;
}

@media (max-width: 1000px) {
  .sidebar, .profile-card { display: none; }
}
</style>
