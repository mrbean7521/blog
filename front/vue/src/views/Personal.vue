<template>
  <div class="personal-page">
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

    <div class="profile-container">
      <div class="profile-card">
        <div class="avatar-wrapper" @click="triggerFileInput" v-if="isSelf">
          <img :src="avatarUrl" alt="头像" class="avatar">
          <div class="avatar-hint">点击更换头像</div>
        </div>
        <div v-else>
          <img :src="avatarUrl" alt="头像" class="avatar">
        </div>
        <input type="file" ref="fileInput" style="display:none" accept="image/jpeg,image/png,image/gif" @change="uploadAvatar" v-if="isSelf">
        
        <div class="nickname">{{ user.nickname }}</div>
        <div class="bio">{{ user.bio }}</div>

        <div class="stats-row">
          <div class="stat-item" @click="goToUserArticles">
            <div class="stat-number">{{ stats.articleCount }}</div>
            <div class="stat-label">文章</div>
          </div>
          <div class="stat-item" @click="goToFollowList">
            <div class="stat-number">{{ stats.followCount }}</div>
            <div class="stat-label">关注</div>
          </div>
          <div class="stat-item" @click="goToFansList">
            <div class="stat-number">{{ stats.fansCount }}</div>
            <div class="stat-label">粉丝</div>
          </div>
        </div>

        <div class="info-row">
          <span class="info-label">昵称</span>
          <span class="info-value">{{ user.nickname }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">性别</span>
          <span class="info-value">{{ sexText }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">电子邮箱</span>
          <span class="info-value">{{ user.email }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">注册时间</span>
          <span class="info-value">{{ formatDate(user.regtime) }}</span>
        </div>

        <button class="edit-btn" @click="openEditModal" v-if="isSelf">✏️ 修改个人信息</button>
        <button class="edit-btn" @click="toggleFollow" v-if="!isSelf">{{ isFollowed ? '已关注' : '关注' }}</button>
      </div>
    </div>

    <div v-if="showModal" class="modal-mask" @click.self="closeModal">
      <div class="modal-container">
        <h3>编辑个人信息</h3>
        <label>昵称</label>
        <input type="text" v-model="editForm.nickname">
        <label>简介</label>
        <textarea rows="3" v-model="editForm.bio" placeholder="写点什么介绍一下自己吧"></textarea>
        <label>电子邮箱</label>
        <input type="email" v-model="editForm.email">
        <label>性别</label>
        <select v-model="editForm.sex">
          <option :value="0">未知</option>
          <option :value="1">男</option>
          <option :value="2">女</option>
        </select>
        <label>头像URL</label>
        <input type="text" v-model="editForm.avatar" placeholder="输入图片链接">
        <div v-if="editError" class="error-msg">{{ editError }}</div>
        <div class="modal-buttons">
          <button class="cancel-btn" @click="closeModal">取消</button>
          <button class="save-btn" @click="saveProfile">保存</button>
        </div>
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

const user = ref({ nickname: '', bio: '', email: '', sex: 0, avatar: '', regtime: null, articleCount: 0 })
const stats = ref({ articleCount: 0, followCount: 0, fansCount: 0 })
const showModal = ref(false)
const editForm = ref({ nickname: '', bio: '', email: '', sex: 0, avatar: '' })
const editError = ref('')
const fileInput = ref(null)
const isFollowed = ref(false)

const loginAuthorId = localStorage.getItem('authorId')
const targetAuthorId = computed(() => route.query.authorId || loginAuthorId)
const isSelf = computed(() => targetAuthorId.value == loginAuthorId)

const avatarUrl = computed(() => {
  if (!user.value.avatar) return '/image/default_avatar.jpg'
  if (user.value.avatar.startsWith('http')) return user.value.avatar
  return `http://localhost:8080${user.value.avatar}`
})

const sexText = computed(() => ({ 0: '未知', 1: '男', 2: '女' }[user.value.sex] || '未知'))

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${date.getMonth()+1}-${date.getDate()}`
}

const loadUserData = async () => {
  if (!targetAuthorId.value) return
  try {
    const res = await axios.get(`${API_BASE}/users/${targetAuthorId.value}`)
    if (res.data.code === 200) {
      const u = res.data.data
      user.value = {
        nickname: u.authorname || u.username,
        bio: u.brief || '该用户很神秘，什么也没留下',
        email: u.email || '',
        sex: u.sex !== undefined ? u.sex : 0,
        avatar: u.avatar || '/image/default_avatar.jpg',
        regtime: u.regtime,
        articleCount: u.articleCount || 0
      }
      stats.value.articleCount = user.value.articleCount
    }
  } catch (err) { console.error('获取用户信息失败', err) }
}

const loadStats = async () => {
  if (!targetAuthorId.value) return
  try {
    const followRes = await axios.get(`${API_BASE}/follows/${targetAuthorId.value}/count/following`)
    if (followRes.data.code === 200) stats.value.followCount = followRes.data.count !== undefined ? followRes.data.count : 0
    const fansRes = await axios.get(`${API_BASE}/follows/${targetAuthorId.value}/count/followers`)
    if (fansRes.data.code === 200) stats.value.fansCount = fansRes.data.count !== undefined ? fansRes.data.count : 0
  } catch (err) { console.error(err) }
}

const checkFollowStatus = async () => {
  if (!loginAuthorId || isSelf.value) return
  try {
    const res = await axios.get(`${API_BASE}/follows/check?followId=${loginAuthorId}&followedId=${targetAuthorId.value}`)
    if (res.data.code === 200) isFollowed.value = res.data.following
  } catch (err) {}
}

const loadData = async () => {
  await Promise.all([loadUserData(), loadStats(), checkFollowStatus()])
}

const triggerFileInput = () => fileInput.value.click()

const uploadAvatar = async (e) => {
  const file = e.target.files[0]
  if (!file) return
  if (file.size > 2 * 1024 * 1024) { alert('图片不能超过2MB'); return }
  const formData = new FormData()
  formData.append('avatar', file)
  try {
    const res = await axios.post(`${API_BASE}/users/${loginAuthorId}/avatar`, formData, { headers: { 'Content-Type': 'multipart/form-data' } })
    if (res.data.code === 200) {
      const avatarPath = res.data.data
      user.value.avatar = avatarPath
      alert('头像上传成功')
    } else {
      alert(res.data.msg || '上传失败')
    }
  } catch (err) { alert('上传失败') }
}

const openEditModal = () => {
  editForm.value = { nickname: user.value.nickname, bio: user.value.bio, email: user.value.email, sex: user.value.sex, avatar: user.value.avatar }
  showModal.value = true
}

const closeModal = () => { showModal.value = false; editError.value = '' }

const saveProfile = async () => {
  if (!editForm.value.nickname.trim()) { editError.value = '昵称不能为空'; return }
  try {
    const res = await axios.put(`${API_BASE}/users/${loginAuthorId}`, {
      id: loginAuthorId,
      authorname: editForm.value.nickname,
      brief: editForm.value.bio,
      email: editForm.value.email,
      sex: editForm.value.sex,
      avatar: editForm.value.avatar
    })
    if (res.data.code === 200) {
      user.value = { ...user.value, ...editForm.value }
      localStorage.setItem('nickname', editForm.value.nickname)
      closeModal()
    } else {
      editError.value = res.data.msg || '保存失败'
    }
  } catch (err) { editError.value = '保存失败' }
}

const toggleFollow = async () => {
  if (!loginAuthorId) { alert('请先登录'); return }
  if (isFollowed.value) {
    if (!confirm('确定取消关注？')) return
  }
  try {
    if (isFollowed.value) {
      await axios.delete(`${API_BASE}/follows?followId=${loginAuthorId}&followedId=${targetAuthorId.value}`)
      isFollowed.value = false
      stats.value.fansCount--
    } else {
      await axios.post(`${API_BASE}/follows?followId=${loginAuthorId}&followedId=${targetAuthorId.value}`)
      isFollowed.value = true
      stats.value.fansCount++
    }
  } catch (err) { alert('操作失败') }
}

const goToUserArticles = () => router.push(`/article-list?authorId=${targetAuthorId.value}`)
const goToFollowList = () => router.push(`/follow-list?authorId=${targetAuthorId.value}`)
const goToFansList = () => router.push(`/fans-list?authorId=${targetAuthorId.value}`)

const logout = () => {
  localStorage.clear()
  router.push('/login')
}

onMounted(() => {
  if (!localStorage.getItem('isLoggedIn')) {
    router.push('/login')
    return
  }
  loadData()
})
</script>

<style scoped>
.personal-page { min-height: 100vh; background: #f5f7fb; }
.navbar { background: white; box-shadow: 0 2px 12px rgba(0,0,0,0.05); padding: 0 2rem; }
.nav-container { max-width: 1200px; margin: 0 auto; display: flex; justify-content: space-between; align-items: center; height: 70px; }
.logo-area { font-size: 1.6rem; font-weight: 700; background: linear-gradient(135deg, #667eea, #764ba2); -webkit-background-clip: text; background-clip: text; color: transparent; text-decoration: none; }
.nav-links { display: flex; gap: 2rem; align-items: center; }
.nav-links a { text-decoration: none; color: #1f2937; font-weight: 500; }
.nav-links a:hover { color: #667eea; }
.logout-btn { background: #ef4444; color: white; border: none; padding: 0.5rem 1.2rem; border-radius: 2rem; cursor: pointer; }
.profile-container { max-width: 1000px; margin: 3rem auto; padding: 0 1.5rem; }
.profile-card { background: white; border-radius: 2rem; overflow: hidden; box-shadow: 0 10px 25px -5px rgba(0,0,0,0.05); display: flex; flex-direction: column; align-items: center; padding: 2.5rem 2rem; }
.avatar-wrapper { position: relative; cursor: pointer; }
.avatar { width: 120px; height: 120px; border-radius: 50%; object-fit: cover; border: 4px solid #fff; box-shadow: 0 8px 20px rgba(0,0,0,0.1); margin-bottom: 0.5rem; transition: opacity 0.2s; }
.avatar-wrapper:hover .avatar { opacity: 0.85; }
.avatar-hint { font-size: 0.7rem; color: #6b7280; margin-bottom: 1rem; text-align: center; }
.nickname { font-size: 1.8rem; font-weight: 700; color: #1f2937; }
.bio { color: #6b7280; margin: 0.5rem 0 1.5rem; text-align: center; max-width: 500px; font-size: 0.9rem; }
.stats-row { display: flex; justify-content: space-around; width: 100%; margin: 0.5rem 0 1rem; gap: 1rem; }
.stat-item { text-align: center; flex: 1; padding: 0.5rem; background: #f9fafb; border-radius: 1rem; cursor: pointer; transition: 0.2s; }
.stat-item:hover { background: #f3f4f6; transform: translateY(-2px); }
.stat-number { font-size: 1.5rem; font-weight: 700; color: #1f2937; }
.stat-label { font-size: 0.8rem; color: #6b7280; }
.info-row { width: 100%; background: #f9fafb; border-radius: 1.5rem; padding: 1.2rem; margin: 1rem 0; display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; }
.info-label { font-weight: 600; color: #374151; }
.info-value { color: #4b5563; }
.edit-btn { background: linear-gradient(135deg, #667eea, #764ba2); border: none; padding: 0.8rem 2rem; border-radius: 2rem; color: white; font-weight: 600; font-size: 1rem; cursor: pointer; margin-top: 1rem; transition: 0.2s; }
.edit-btn:hover { transform: scale(1.02); box-shadow: 0 8px 16px -6px rgba(102,126,234,0.4); }
.modal-mask { position: fixed; top: 0; left: 0; width: 100%; height: 100%; background-color: rgba(0,0,0,0.5); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-container { background: white; border-radius: 1.5rem; width: 90%; max-width: 450px; padding: 1.8rem; }
.modal-container h3 { margin-bottom: 1rem; }
.modal-container label { display: block; font-weight: 500; margin-top: 0.5rem; }
.modal-container input, .modal-container select, .modal-container textarea { width: 100%; padding: 0.7rem; margin: 0.5rem 0 1rem; border: 1px solid #ddd; border-radius: 1rem; }
.modal-buttons { display: flex; justify-content: flex-end; gap: 1rem; margin-top: 1rem; }
.modal-buttons button { padding: 0.5rem 1.2rem; border-radius: 2rem; border: none; cursor: pointer; }
.cancel-btn { background: #e5e7eb; }
.save-btn { background: #667eea; color: white; }
.error-msg { color: #dc2626; background: #fee2e2; padding: 0.5rem; border-radius: 0.5rem; margin-bottom: 1rem; }
</style>
