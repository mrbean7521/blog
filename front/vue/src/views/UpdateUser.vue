<template>
  <div class="update-user-page">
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
          <img :src="avatarUrl" alt="头像" class="avatar">
          <div class="avatar-hint">点击更换头像</div>
        </div>
        <input type="file" ref="fileInput" style="display:none" accept="image/jpeg,image/png,image/gif" @change="uploadAvatar">
      </div>

      <h1>编辑用户</h1>
      <div class="form-group">
        <label>用户名</label>
        <input type="text" v-model="user.username" disabled>
      </div>
      <div class="form-group">
        <label>昵称</label>
        <input type="text" v-model="user.authorname" placeholder="请输入昵称">
      </div>
      <div class="form-group">
        <label>新密码（不修改请留空）</label>
        <input type="password" v-model="user.password" placeholder="请输入新密码">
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
        <textarea v-model="user.brief" placeholder="用户简介" rows="3"></textarea>
      </div>
      <div class="form-group">
        <label>权限</label>
        <select v-model="user.permission">
          <option :value="0">普通用户</option>
          <option :value="1">管理员</option>
        </select>
      </div>
      <div class="form-actions">
        <button class="cancel-btn" @click="goBack">取消</button>
        <button class="submit-btn" @click="updateUser" :disabled="submitting">{{ submitting ? '保存中...' : '保存' }}</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const route = useRoute()
const API_BASE = 'http://localhost:8080/api'

const user = ref({ id: '', username: '', authorname: '', password: '', email: '', sex: null, brief: '', permission: 0 })
const submitting = ref(false)
const fileInput = ref(null)

const avatarUrl = computed(() => {
  if (!user.value.avatar) return 'http://localhost:8080/image/default_avatar.jpg'
  if (user.value.avatar.startsWith('http')) return user.value.avatar
  return `http://localhost:8080${user.value.avatar}`
})

const loadUser = async () => {
  try {
    const res = await axios.get(`${API_BASE}/users/${route.params.id}`)
    if (res.data.code === 200) {
      const u = res.data.data
      user.value = {
        id: u.id,
        username: u.username,
        authorname: u.authorname || '',
        password: '',
        email: u.email || '',
        sex: u.sex !== undefined ? u.sex : null,
        brief: u.brief || '',
        permission: u.permission || 0,
        avatar: u.avatar || ''
      }
    }
  } catch (err) { alert('加载失败') }
}

const triggerFileInput = () => { fileInput.value.click() }

const uploadAvatar = async (e) => {
  const file = e.target.files[0]
  if (!file) return
  if (file.size > 2 * 1024 * 1024) { alert('图片不能超过2MB'); return }
  const formData = new FormData()
  formData.append('avatar', file)
  try {
    const res = await axios.post(`${API_BASE}/users/${user.value.id}/avatar`, formData, { headers: { 'Content-Type': 'multipart/form-data' } })
    if (res.data.code === 200) {
      user.value.avatar = res.data.data
      alert('头像更新成功')
    } else { alert(res.data.msg || '上传失败') }
  } catch (err) { alert('上传失败') }
}

const updateUser = async () => {
  submitting.value = true
  try {
    const data = { 
      id: user.value.id, 
      authorname: user.value.authorname, 
      permission: user.value.permission, 
      email: user.value.email,
      sex: user.value.sex,
      brief: user.value.brief
    }
    if (user.value.password) data.password = user.value.password
    const res = await axios.put(`${API_BASE}/users/${user.value.id}`, data)
    if (res.data.code === 200) {
      alert('保存成功')
      router.push('/manage')
    } else {
      alert(res.data.msg || '保存失败')
    }
  } catch (err) { alert('保存失败') }
  finally { submitting.value = false }
}

const goBack = () => router.back()
const logout = () => { localStorage.clear(); router.push('/login') }

onMounted(() => {
  if (!localStorage.getItem('isLoggedIn') || localStorage.getItem('userPermission') != 1) { router.push('/login'); return }
  loadUser()
})
</script>

<style scoped>
.update-user-page { min-height: 100vh; background: #f5f7fb; }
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
.form-group input:disabled { background: #f3f4f6; color: #9ca3af; }
.form-actions { display: flex; justify-content: flex-end; gap: 1rem; margin-top: 1.5rem; }
.cancel-btn { background: #e5e7eb; border: none; padding: 0.8rem 1.5rem; border-radius: 2rem; cursor: pointer; color: #4b5563; }
.submit-btn { background: #667eea; border: none; padding: 0.8rem 2rem; border-radius: 2rem; cursor: pointer; color: white; font-weight: 500; }
.submit-btn:disabled { opacity: 0.7; }
</style>
