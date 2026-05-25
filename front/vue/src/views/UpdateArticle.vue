<template>
  <div class="update-article-page">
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

    <div class="form-container">
      <h1>编辑文章</h1>
      <div class="form-group">
        <label>标题</label>
        <input type="text" v-model="article.title" placeholder="请输入文章标题" required>
      </div>
      <div class="form-group">
        <label>分类</label>
        <select v-model="article.type">
          <option value="tech">💻 技术分享</option>
          <option value="life">🌿 生活随笔</option>
          <option value="notes">📘 学习笔记</option>
          <option value="ai">🤖 人工智能</option>
          <option value="frontend">🎨 前端开发</option>
          <option value="backend">⚙️ 后端架构</option>
          <option value="database">🗄️ 数据库</option>
          <option value="devops">🚀 运维部署</option>
          <option value="reading">📚 读书笔记</option>
          <option value="movie">🎬 影视评论</option>
        </select>
      </div>
      <div class="form-group">
        <label>简介</label>
        <textarea v-model="article.brief" placeholder="请输入文章简介" rows="2"></textarea>
      </div>
      <div class="form-group">
        <label>内容</label>
        <div class="editor-toolbar">
          <button type="button" class="editor-btn" @click="triggerImageUpload">📷 上传图片</button>
          <input type="file" ref="imageInput" style="display:none" accept="image/jpeg,image/png,image/gif" @change="uploadImage">
          <span class="helper-text">点击按钮上传图片，图片将插入到光标位置</span>
        </div>
        <div ref="editorRef" class="editor-content" contenteditable="true" @input="updateContent" @keyup="saveCursorPosition" @mouseup="saveCursorPosition" v-html="article.content"></div>
      </div>
      <div class="form-actions">
        <button class="cancel-btn" @click="goBack">取消</button>
        <button class="submit-btn" @click="updateArticle" :disabled="submitting">{{ submitting ? '保存中...' : '保存修改' }}</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const route = useRoute()
const API_BASE = 'http://localhost:8080/api'

const article = ref({ id: '', title: '', type: 'tech', brief: '', content: '' })
const submitting = ref(false)
const editorRef = ref(null)
const imageInput = ref(null)
let savedRange = null

const loadArticle = async () => {
  try {
    const res = await axios.get(`${API_BASE}/articles/${route.params.id}`)
    if (res.data.code === 200) {
      article.value = res.data.data
      await nextTick()
      if (editorRef.value) {
        editorRef.value.innerHTML = article.value.content
      }
    }
  } catch (err) { alert('加载失败') }
}

const updateContent = () => {
  article.value.content = editorRef.value.innerHTML
}

const saveCursorPosition = () => {
  const selection = window.getSelection()
  if (selection.rangeCount > 0) {
    savedRange = selection.getRangeAt(0).cloneRange()
  }
}

const triggerImageUpload = () => {
  imageInput.value.click()
}

const uploadImage = async (event) => {
  const file = event.target.files[0]
  if (!file) return
  if (file.size > 2 * 1024 * 1024) { alert('图片不能超过2MB'); return }
  const formData = new FormData()
  formData.append('image', file)
  try {
    const res = await axios.post(`${API_BASE}/upload/image`, formData, { headers: { 'Content-Type': 'multipart/form-data' } })
    if (res.data.code === 200) {
      let imgUrl = res.data.data
      if (!imgUrl.startsWith('http')) {
        imgUrl = `http://localhost:8080${imgUrl}`
      }
      const img = document.createElement('img')
      img.src = imgUrl
      img.style.maxWidth = '100%'
      img.style.maxHeight = '400px'
      img.style.borderRadius = '0.5rem'
      img.style.margin = '0.5rem 0'
      img.style.objectFit = 'contain'
      
      if (savedRange) {
        savedRange.deleteContents()
        savedRange.insertNode(img)
        savedRange.setStartAfter(img)
        savedRange.collapse(true)
        const selection = window.getSelection()
        selection.removeAllRanges()
        selection.addRange(savedRange)
      } else {
        editorRef.value.appendChild(img)
      }
      updateContent()
    } else {
      alert(res.data.msg || '上传失败')
    }
  } catch (err) { alert('上传失败') }
  event.target.value = ''
}

const updateArticle = async () => {
  if (!article.value.title.trim()) { alert('请输入文章标题'); return }
  if (!article.value.content.trim()) { alert('请输入文章内容'); return }
  submitting.value = true
  try {
    const authorId = localStorage.getItem('authorId')
    const res = await axios.put(`${API_BASE}/articles/${article.value.id}?authorId=${authorId}`, {
      id: article.value.id,
      title: article.value.title,
      type: article.value.type,
      brief: article.value.brief,
      content: article.value.content
    })
    if (res.data.code === 200) {
      alert('保存成功')
      router.push('/personal')
    } else {
      alert(res.data.msg || '保存失败')
    }
  } catch (err) { alert('保存失败') }
  finally { submitting.value = false }
}

const goBack = () => router.back()
const logout = () => { localStorage.clear(); router.push('/login') }

onMounted(() => {
  if (!localStorage.getItem('isLoggedIn')) { router.push('/login'); return }
  loadArticle()
})
</script>

<style scoped>
.update-article-page { min-height: 100vh; background: #f5f7fb; }
.navbar { background: white; box-shadow: 0 2px 12px rgba(0,0,0,0.05); padding: 0 2rem; }
.nav-container { max-width: 1200px; margin: 0 auto; display: flex; justify-content: space-between; align-items: center; height: 70px; }
.logo-area { font-size: 1.6rem; font-weight: 700; background: linear-gradient(135deg, #667eea, #764ba2); -webkit-background-clip: text; background-clip: text; color: transparent; text-decoration: none; }
.nav-links { display: flex; gap: 2rem; align-items: center; }
.nav-links a { text-decoration: none; color: #1f2937; font-weight: 500; }
.logout-btn { background: #ef4444; color: white; border: none; padding: 0.5rem 1.2rem; border-radius: 2rem; cursor: pointer; }
.form-container { max-width: 900px; margin: 2rem auto; padding: 2rem; background: white; border-radius: 1.5rem; box-shadow: 0 4px 12px rgba(0,0,0,0.05); }
.form-container h1 { margin-bottom: 1.5rem; color: #1f2937; }
.form-group { margin-bottom: 1.2rem; }
.form-group label { display: block; font-weight: 500; margin-bottom: 0.5rem; color: #374151; }
.form-group input, .form-group select, .form-group textarea { width: 100%; padding: 0.8rem; border: 1px solid #e5e7eb; border-radius: 0.8rem; font-size: 1rem; }
.form-group input:focus, .form-group select:focus, .form-group textarea:focus { outline: none; border-color: #667eea; }
.editor-toolbar { margin-bottom: 0.5rem; display: flex; align-items: center; gap: 1rem; flex-wrap: wrap; }
.editor-btn { background: #f3f4f6; border: 1px solid #e5e7eb; padding: 0.5rem 1rem; border-radius: 0.5rem; cursor: pointer; transition: 0.2s; }
.editor-btn:hover { background: #e5e7eb; }
.helper-text { font-size: 0.8rem; color: #6c757d; }
.editor-content { min-height: 300px; padding: 1rem; border: 1px solid #e5e7eb; border-radius: 0.8rem; font-size: 1rem; line-height: 1.6; overflow-y: auto; }
.editor-content:focus { outline: none; border-color: #667eea; }
.editor-content:empty:before { content: attr(placeholder); color: #9ca3af; }
.editor-content img { max-width: 100%; max-height: 400px; width: auto; height: auto; border-radius: 0.5rem; margin: 0.5rem 0; object-fit: contain; }
.form-actions { display: flex; justify-content: flex-end; gap: 1rem; margin-top: 1.5rem; }
.cancel-btn { background: #e5e7eb; border: none; padding: 0.8rem 1.5rem; border-radius: 2rem; cursor: pointer; color: #4b5563; }
.submit-btn { background: #667eea; border: none; padding: 0.8rem 2rem; border-radius: 2rem; cursor: pointer; color: white; font-weight: 500; }
.submit-btn:disabled { opacity: 0.7; }
</style>
