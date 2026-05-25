<template>
  <div class="add-user-page">
    <nav class="navbar">
      <div class="nav-container">
        <router-link to="/" class="logo-area">📘 个人博客</router-link>
        <div class="nav-links">
          <router-link to="/">首页</router-link>
          <router-link to="/manage">后台管理</router-link>
          <button class="logout-btn" @click="logout">退出登录</button>
        </div>
      </div>
    </nav>

    <div class="form-container">
      <div class="avatar-section">
        <div class="avatar-wrapper" @click="triggerFileInput">
          <img :src="avatarPreview" alt="头像" class="avatar">
          <div class="avatar-hint">点击上传头像</div>
        </div>
        <input type="file" ref="fileInput" style="display:none" accept="image/jpeg,image/png,image/gif" @change="uploadAvatar">
      </div>

      <h1>新增用户</h1>
      <div class="form-group">
        <label>用户名 *</label>
        <input type="text" v-model="user.username" placeholder="请输入用户名" required>
      </div>
      <div class="form-group">
        <label>昵称</label>
        <input type="text" v-model="user.authorname" placeholder="请输入昵称">
      </div>
      <div class="form-group">
        <label>密码 *</label>
        <input type="password" v-model="user.password" placeholder="请输入密码" required>
      </div>
      <div class="form-group">
        <label>邮箱</label>
        <input type="email" v-model="user.email" placeholder="请输入邮箱">
      </div>
      <div class="form-group">
        <label>性别</label>
        <select v-model="user.sex">
          <option :value="null">未知</option>
          <option :value="1">男</option>
          <option :value="2">女</option>
        </select>
      </div>
      <div class="form-group">
        <label>简介</label>
        <textarea v-model="user.brief" placeholder="用户简介（选填）" rows="3"></textarea>
      </div>
      <div class="form-group">
        <label>权限</label>
        <select v-model="user.permission">
          <option :value="0">普通用户</option>
          <option :value="1">管理员</option>
        </select>
      </div>
      <input type="hidden" v-model="user.avatar">
      <div class="form-actions">
        <button class="cancel-btn" @click="goBack">取消</button>
        <button class="submit-btn" @click="addUser" :disabled="submitting">{{ submitting ? '提交中...' : '提交' }}</button>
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

const user = ref({ username: '', authorname: '', password: '', email: '', sex: null, brief: '', permission: 0, avatar: '/image/default_avatar.jpg' })
const submitting = ref(false)
const fileInput = ref(null)
const avatarPreview = ref('http://localhost:8080/image/default_avatar.jpg')

const triggerFileInput = () => { fileInput.value.click() }

const uploadAvatar = async (e) => {
  const file = e.target.files[0]
  if (!file) return
  if (file.size > 2 * 1024 * 1024) { alert('图片不能超过2MB'); return }
  const formData = new FormData()
  formData.append('avatar', file)
  try {
    const res = await axios.post(`${API_BASE}/upload/image`, formData, { headers: { 'Content-Type': 'multipart/form-data' } })
    if (res.data.code === 200) {
      let imgUrl = res.data.data
      if (!imgUrl.startsWith('http')) imgUrl = `http://localhost:8080${imgUrl}`
      avatarPreview.value = imgUrl
      user.value.avatar = imgUrl
    } else { alert(res.data.msg || '上传失败') }
  } catch (err) { alert('上传失败') }
}

const addUser = async () => {
  if (!user.value.username.trim()) { alert('请输入用户名'); return }
  if (!user.value.password.trim()) { alert('请输入密码'); return }
  submitting.value = true
  try {
    const res = await axios.post(`${API_BASE}/users/register`, {
      username: user.value.username,
      password: user.value.password,
      authorname: user.value.authorname,
      email: user.value.email,
      sex: user.value.sex,
      brief: user.value.brief,
      permission: user.value.permission,
      avatar: user.value.avatar
    })
    if (res.data.code === 200) {
      alert('添加成功')
      router.push('/manage')
    } else {
      alert(res.data.msg || '添加失败')
    }
  } catch (err) { alert('添加失败') }
  finally { submitting.value = false }
}

const goBack = () => router.back()
const logout = () => { localStorage.clear(); router.push('/login') }

onMounted(() => {
  if (!localStorage.getItem('isLoggedIn') || localStorage.getItem('userPermission') != 1) router.push('/login')
})
</script>

<style scoped>
.add-user-page { min-height: 100vh; background: #f5f7fb; }
.navbar { background: white; box-shadow: 0 2px 12px rgba(0,0,0,0.05); padding: 0 2rem; }
.nav-container { max-width: 1200px; margin: 0 auto; display: flex; justify-content: space-between; align-items: center; height: 70px; }
.logo-area { font-size: 1.6rem; font-weight: 700; background: linear-gradient(135deg, #667eea, #764ba2); -webkit-background-clip: text; background-clip: text; color: transparent; text-decoration: none; }
.nav-links { display: flex; gap: 2rem; align-items: center; }
.nav-links a { text-decoration: none; color: #1f2937; font-weight: 500; }
.logout-btn { background: #ef4444; color: white; border: none; padding: 0.5rem 1.2rem; border-radius: 2rem; cursor: pointer; }
.form-container { max-width: 500px; margin: 2rem auto; padding: 2rem; background: white; border-radius: 1.5rem; box-shadow: 0 4px 12px rgba(0,0,0,0.05); }
.avatar-section { display: flex; flex-direction: column; align-items: center; margin-bottom: 1.5rem; }
.avatar-wrapper { position: relative; cursor: pointer; }
.avatar { width: 100px; height: 100px; border-radius: 50%; object-fit: cover; border: 3px solid #fff; box-shadow: 0 4px 10px rgba(0,0,0,0.1); transition: opacity 0.2s; background: #f1f5f9; }
.avatar-wrapper:hover .avatar { opacity: 0.85; }
.avatar-hint { font-size: 0.7rem; color: #6b7280; margin-top: 0.3rem; text-align: center; }
.form-container h1 { margin-bottom: 1.5rem; color: #1f2937; text-align: center; }
.form-group { margin-bottom: 1.2rem; }
.form-group label { display: block; font-weight: 500; margin-bottom: 0.5rem; color: #374151; }
.form-group input, .form-group select, .form-group textarea { width: 100%; padding: 0.8rem; border: 1px solid #e5e7eb; border-radius: 0.8rem; font-size: 1rem; }
.form-group input:focus, .form-group select:focus, .form-group textarea:focus { outline: none; border-color: #667eea; }
.form-actions { display: flex; justify-content: flex-end; gap: 1rem; margin-top: 1.5rem; }
.cancel-btn { background: #e5e7eb; border: none; padding: 0.8rem 1.5rem; border-radius: 2rem; cursor: pointer; color: #4b5563; }
.submit-btn { background: #667eea; border: none; padding: 0.8rem 2rem; border-radius: 2rem; cursor: pointer; color: white; font-weight: 500; }
.submit-btn:disabled { opacity: 0.7; }
</style>
