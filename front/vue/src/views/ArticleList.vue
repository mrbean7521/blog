<template>
  <div class="list-page">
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
    <div class="content">
      <div class="page-header">
        <h1>{{ isViewingOthers ? 'TA的文章' : '我的文章' }}</h1>
        <button v-if="!isViewingOthers" class="add-btn" @click="goToAdd">➕ 发布新文章</button>
      </div>
      <div class="article-list" v-if="displayList.length > 0">
        <div v-for="item in displayList" :key="item.id" class="article-item">
          <div class="article-info">
            <h3 @click="viewArticle(item.id)">{{ item.title }}</h3>
            <div class="meta">
              <span>📂 {{ getTypeName(item.type) }}</span>
              <span>📅 {{ formatDate(item.pubtime) }}</span>
              <span :class="['status', item.status]">{{ getStatusText(item.status) }}</span>
            </div>
          </div>
          <div class="actions" v-if="!isViewingOthers">
            <button @click="editArticle(item.id)">编辑</button>
            <button class="danger" @click="deleteArticle(item.id)">删除</button>
          </div>
        </div>
      </div>
      <div v-else class="empty">暂无文章</div>

      <div class="pagination" v-if="totalPages > 1">
        <button @click="changePage(1)" :disabled="pageNum === 1">首页</button>
        <button @click="changePage(pageNum - 1)" :disabled="pageNum === 1">上一页</button>
        <span>第 {{ pageNum }} / {{ totalPages }} 页</span>
        <button @click="changePage(pageNum + 1)" :disabled="pageNum === totalPages">下一页</button>
        <button @click="changePage(totalPages)" :disabled="pageNum === totalPages">末页</button>
      </div>

      <div v-if="isViewingOthers" style="text-align:center;margin-top:1rem;">
        <button @click="router.back()" style="padding:0.5rem 1.5rem;background:#667eea;color:white;border:none;border-radius:2rem;cursor:pointer;">← 返回</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const route = useRoute()
const API_BASE = 'http://localhost:8080/api'
const PAGE_SIZE = 8

const list = ref([])
const pageNum = ref(1)

const displayList = computed(() => {
  const start = (pageNum.value - 1) * PAGE_SIZE
  return list.value.slice(start, start + PAGE_SIZE)
})

const totalPages = computed(() => Math.ceil(list.value.length / PAGE_SIZE))

// 判断是否查看他人文章（通过 authorId 参数）
const isViewingOthers = computed(() => !!route.query.authorId)
// 查看他人的 authorId，如果是自己则用本地存储的
const currentAuthorId = computed(() => route.query.authorId || localStorage.getItem('authorId'))

const loadList = async () => {
  try {
    const res = await axios.get(`${API_BASE}/articles/user/${currentAuthorId.value}`)
    if (res.data.code === 200) {
      let articles = res.data.data || []
      // 查看他人文章时，只显示已发布的
      if (isViewingOthers.value) {
        articles = articles.filter(a => a.status === 1)
      }
      list.value = articles
    }
  } catch (err) { console.error(err) }
}

const getTypeName = (type) => ({ tech:'技术分享', life:'生活随笔', notes:'学习笔记', ai:'人工智能', frontend:'前端开发', backend:'后端架构', database:'数据库', devops:'运维部署', reading:'读书笔记', movie:'影视评论' }[type] || type)
const formatDate = (d) => d ? new Date(d).toLocaleDateString() : ''
const getStatusText = (s) => s === 0 ? '审核中' : s === 1 ? '已发布' : '已拒绝'

const viewArticle = (id) => router.push(`/article/${id}`)
const editArticle = (id) => router.push(`/update-article/${id}`)
const goToAdd = () => router.push('/add-article')
const changePage = (page) => { pageNum.value = page }

const deleteArticle = async (id) => {
  if (!confirm('确定删除？')) return
  try {
    await axios.delete(`${API_BASE}/articles/${id}`)
    loadList()
  } catch (err) { alert('删除失败') }
}

const logout = () => { localStorage.clear(); router.push('/login') }

onMounted(() => {
  if (!localStorage.getItem('isLoggedIn')) { router.push('/login'); return }
  loadList()
})
</script>

<style scoped>
.list-page { min-height: 100vh; background: #f5f7fb; }
.navbar { background: white; box-shadow: 0 2px 12px rgba(0,0,0,0.05); padding: 0 2rem; }
.nav-container { max-width: 1200px; margin: 0 auto; display: flex; justify-content: space-between; align-items: center; height: 70px; }
.logo-area { font-size: 1.6rem; font-weight: 700; background: linear-gradient(135deg, #667eea, #764ba2); -webkit-background-clip: text; background-clip: text; color: transparent; text-decoration: none; }
.nav-links { display: flex; gap: 2rem; align-items: center; }
.nav-links a { text-decoration: none; color: #1f2937; font-weight: 500; }
.logout-btn { background: #ef4444; color: white; border: none; padding: 0.5rem 1.2rem; border-radius: 2rem; cursor: pointer; }
.content { max-width: 900px; margin: 2rem auto; padding: 0 1.5rem; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 1.5rem; }
.page-header h1 { color: #1f2937; }
.add-btn { background: #10b981; color: white; border: none; padding: 0.6rem 1.2rem; border-radius: 2rem; cursor: pointer; }
.article-list { background: white; border-radius: 1.5rem; overflow: hidden; box-shadow: 0 4px 12px rgba(0,0,0,0.05); }
.article-item { display: flex; justify-content: space-between; align-items: center; padding: 1.2rem 1.5rem; border-bottom: 1px solid #f0f0f0; }
.article-item h3 { cursor: pointer; color: #1f2937; margin-bottom: 0.3rem; }
.article-item h3:hover { color: #667eea; }
.meta { font-size: 0.8rem; color: #9ca3af; display: flex; gap: 1rem; }
.status { padding: 0.1rem 0.5rem; border-radius: 1rem; font-size: 0.7rem; }
.status[status="0"] { background: #fef3c7; color: #b45309; }
.status[status="1"] { background: #dcfce7; color: #166534; }
.status[status="2"] { background: #fee2e2; color: #b91c1c; }
.actions button { background: #3b82f6; color: white; border: none; padding: 0.4rem 0.8rem; border-radius: 0.4rem; cursor: pointer; margin-left: 0.5rem; }
.actions .danger { background: #ef4444; }
.empty { text-align: center; padding: 3rem; color: #9ca3af; }
.pagination { margin-top: 1.5rem; display: flex; gap: 0.5rem; align-items: center; justify-content: center; flex-wrap: wrap; }
.pagination button { background: #e2e8f0; border: none; padding: 0.3rem 0.8rem; border-radius: 0.3rem; cursor: pointer; color: #1e293b; }
.pagination button:disabled { opacity: 0.5; cursor: not-allowed; }
.pagination span { font-size: 0.9rem; padding: 0 0.5rem; }
</style>
