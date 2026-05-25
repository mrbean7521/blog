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
        <h1>{{ isViewingOthers ? 'TA的粉丝' : '我的粉丝' }}</h1>
        <button class="back-btn" @click="goBack">← 返回</button>
      </div>
      <div class="user-list" v-if="displayList.length > 0">
        <div v-for="user in displayList" :key="user.id" class="user-item">
          <img :src="getAvatarUrl(user.avatar)" class="avatar" @error="imgError" @click="viewUser(user.id)" style="cursor:pointer">
          <div class="user-info" @click="viewUser(user.id)" style="cursor:pointer">
            <div class="nickname">{{ user.authorname || user.username || '用户' + user.id }}</div>
            <div class="bio">{{ user.brief || '暂无简介' }}</div>
          </div>
          <button v-if="!user.isFollowing" class="follow-btn" @click="follow(user.id)">关注</button>
          <button v-else class="following-btn" @click="unfollow(user.id)">已关注</button>
        </div>
      </div>
      <div v-else-if="loading" class="empty">加载中...</div>
      <div v-else class="empty">暂无粉丝</div>

      <div class="pagination" v-if="totalPages > 1">
        <button @click="changePage(1)" :disabled="pageNum === 1">首页</button>
        <button @click="changePage(pageNum - 1)" :disabled="pageNum === 1">上一页</button>
        <span>第 {{ pageNum }} / {{ totalPages }} 页</span>
        <button @click="changePage(pageNum + 1)" :disabled="pageNum === totalPages">下一页</button>
        <button @click="changePage(totalPages)" :disabled="pageNum === totalPages">末页</button>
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
const PAGE_SIZE = 10

const list = ref([])
const loading = ref(true)
const pageNum = ref(1)

// 判断是否查看他人粉丝列表
const isViewingOthers = computed(() => !!route.query.authorId)
// 查看他人的 authorId，如果是自己则用本地存储的
const currentAuthorId = computed(() => route.query.authorId || localStorage.getItem('authorId'))
// 当前登录用户ID（用于判断是否已关注）
const loginAuthorId = localStorage.getItem('authorId')

const displayList = computed(() => {
  const start = (pageNum.value - 1) * PAGE_SIZE
  return list.value.slice(start, start + PAGE_SIZE)
})

const totalPages = computed(() => Math.ceil(list.value.length / PAGE_SIZE))

const loadList = async () => {
  loading.value = true
  try {
    const res = await axios.get(`${API_BASE}/follows/${currentAuthorId.value}/followers`)
    if (res.data.code === 200) {
      const ids = res.data.data || []
      if (ids.length > 0) {
        const userPromises = ids.map(id => axios.get(`${API_BASE}/users/${id}`))
        const userResponses = await Promise.all(userPromises)
        const users = userResponses.map(res => res.data.data).filter(u => u)

        for (const user of users) {
          try {
            const checkRes = await axios.get(`${API_BASE}/follows/check?followId=${loginAuthorId}&followedId=${user.id}`)
            user.isFollowing = checkRes.data.code === 200 && checkRes.data.following
          } catch { user.isFollowing = false }
        }
        list.value = users
      } else {
        list.value = []
      }
    }
  } catch (err) { console.error(err) }
  loading.value = false
}

const getAvatarUrl = (avatar) => {
  if (!avatar) return '/image/default_avatar.jpg'
  if (avatar.startsWith('http')) return avatar
  return `http://localhost:8080${avatar}`
}

const viewUser = (userId) => {
  router.push(`/personal?authorId=${userId}`)
}

const imgError = (e) => { e.target.src = '/image/default_avatar.jpg' }

const follow = async (id) => {
  const authorId = localStorage.getItem('authorId')
  try {
    await axios.post(`${API_BASE}/follows?followId=${authorId}&followedId=${id}`)
    loadList()
  } catch (err) { alert('操作失败') }
}

const unfollow = async (id) => {
  if (!confirm('确定取消关注？')) return
  const authorId = localStorage.getItem('authorId')
  try {
    await axios.delete(`${API_BASE}/follows?followId=${authorId}&followedId=${id}`)
    loadList()
  } catch (err) { alert('操作失败') }
}

const changePage = (page) => { pageNum.value = page }

const goBack = () => router.back()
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
.back-btn { background: #e5e7eb; color: #4b5563; border: none; padding: 0.5rem 1rem; border-radius: 2rem; cursor: pointer; }
.user-list { background: white; border-radius: 1.5rem; overflow: hidden; box-shadow: 0 4px 12px rgba(0,0,0,0.05); }
.user-item { display: flex; align-items: center; padding: 1rem 1.5rem; border-bottom: 1px solid #f0f0f0; }
.user-item .avatar { width: 50px; height: 50px; border-radius: 50%; object-fit: cover; margin-right: 1rem; }
.user-info { flex: 1; }
.nickname { font-weight: 600; color: #1f2937; }
.bio { font-size: 0.8rem; color: #9ca3af; }
.follow-btn { background: #10b981; color: white; border: none; padding: 0.4rem 1rem; border-radius: 2rem; cursor: pointer; }
.following-btn { background: #9ca3af; color: white; border: none; padding: 0.4rem 1rem; border-radius: 2rem; cursor: pointer; }
.empty { text-align: center; padding: 3rem; color: #9ca3af; }
.pagination { margin-top: 1.5rem; display: flex; gap: 0.5rem; align-items: center; justify-content: center; flex-wrap: wrap; }
.pagination button { background: #e2e8f0; border: none; padding: 0.3rem 0.8rem; border-radius: 0.3rem; cursor: pointer; color: #1e293b; }
.pagination button:disabled { opacity: 0.5; cursor: not-allowed; }
.pagination span { font-size: 0.9rem; padding: 0 0.5rem; }
</style>
