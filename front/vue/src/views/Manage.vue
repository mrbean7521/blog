<template>
  <div class="admin-layout">
    <aside class="admin-sidebar">
      <h2>⚙️ 博客管理</h2>
      <ul>
        <li><a @click="currentModule = 'users'" :class="{active: currentModule === 'users'}">👥 用户管理</a></li>
        <li><a @click="currentModule = 'articles'" :class="{active: currentModule === 'articles'}">📝 文章管理</a></li>
        <li><a @click="currentModule = 'comments'" :class="{active: currentModule === 'comments'}">💬 评论管理</a></li>
        <li><router-link to="/">🌐 返回首页</router-link></li>
      </ul>
    </aside>

    <main class="admin-content">
      <div v-if="currentModule === 'users'" class="card">
        <h3>用户管理</h3>
        <div class="search-bar">
          <input type="text" v-model="userSearchKeyword" placeholder="搜索用户名/昵称...">
          <button @click="fetchUsers">搜索</button>
          <button class="add-btn" @click="goToAddUser">➕ 新增用户</button>
          <button class="batch-delete-btn" @click="batchDeleteUsers" :disabled="selectedAuthorIds.length === 0">🗑️ 批量删除</button>
        </div>
        <div v-if="userError" class="error-msg">{{ userError }}</div>
        <div style="overflow-x: auto;">
          <table>
            <thead>
              <tr>
                <th class="checkbox-col"><input type="checkbox" @change="toggleSelectAllUsers" :checked="allUsersSelected"></th>
                <th>ID</th><th>用户名</th><th>昵称</th><th>性别</th><th>邮箱</th><th>头像</th><th>注册时间</th><th>文章数</th><th>关注数</th><th>粉丝数</th><th>状态</th><th>权限</th><th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="user in userList" :key="user.id">
                <td class="checkbox-col"><input type="checkbox" v-model="selectedAuthorIds" :value="user.id"></td>
                <td>{{ user.id }}</td>
                <td>{{ user.username }}</td>
                <td>{{ user.authorname || user.username }}</td>
                <td>{{ user.sex === 1 ? '男' : (user.sex === 2 ? '女' : '未知') }}</td>
                <td>{{ user.email }}</td>
                <td><img :src="getAvatarUrl(user.avatar)" class="avatar-img" @error="imgError"></td>
                <td>{{ formatDate(user.regtime) }}</td>
                <td>{{ user.articleCount || 0 }}</td>
                <td>{{ user.followCount || 0 }}</td>
                <td>{{ user.fansCount || 0 }}</td>
                <td><span :class="['status-badge', user.status === 1 ? 'status-active' : 'status-banned']">{{ user.status === 1 ? '启用' : '封禁' }}</span></td>
                <td>{{ user.permission === 1 ? '管理员' : '普通用户' }}</td>
                <td>
                  <button @click="goToEditUser(user.id)">编辑</button>
                  <button class="warning" @click="toggleUserStatus(user)">{{ user.status === 1 ? '封禁' : '启用' }}</button>
                  <button class="danger" @click="deleteUser(user.id)">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div class="pagination">
          <button @click="changeUserPage(1)" :disabled="userPageNum === 1">首页</button>
          <button @click="changeUserPage(userPageNum - 1)" :disabled="userPageNum === 1">上一页</button>
          <span>第 {{ userPageNum }} / {{ userTotalPages }} 页</span>
          <button @click="changeUserPage(userPageNum + 1)" :disabled="userPageNum === userTotalPages">下一页</button>
          <button @click="changeUserPage(userTotalPages)" :disabled="userPageNum === userTotalPages">末页</button>
        </div>
      </div>

      <div v-if="currentModule === 'articles'" class="card">
        <h3>文章管理</h3>
        <div class="search-bar">
          <input type="text" v-model="articleSearchTitle" placeholder="标题搜索...">
          <select v-model="articleSearchType">
            <option value="">全部分类</option>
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
          <select v-model="articleSearchStatus">
            <option value="">全部状态</option>
            <option value="0">审核中</option>
            <option value="1">已发布</option>
            <option value="2">已拒绝</option>
          </select>
          <button @click="fetchArticles">搜索</button>
          <button class="add-btn" @click="goToAddArticle">➕ 新增文章</button>
          <button class="batch-delete-btn" @click="batchDeleteArticles" :disabled="selectedArticleIds.length === 0">🗑️ 批量删除</button>
        </div>
        <div v-if="articleError" class="error-msg">{{ articleError }}</div>
        <div style="overflow-x: auto;">
          <table>
            <thead>
              <tr>
                <th class="checkbox-col"><input type="checkbox" @change="toggleSelectAllArticles" :checked="allArticlesSelected"></th>
                <th>ID</th><th>标题</th><th>作者ID</th><th>作者名</th><th>类型</th><th>发布时间</th><th>状态</th><th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="article in articleList" :key="article.id">
                <td class="checkbox-col"><input type="checkbox" v-model="selectedArticleIds" :value="article.id"></td>
                <td>{{ article.id }}</td>
                <td><router-link :to="`/article/${article.id}`">{{ article.title }}</router-link></td>
                <td>{{ article.authorId }}</td>
                <td>{{ article.authorname || '未知' }}</td>
                <td>{{ getTypeName(article.type) }}</td>
                <td>{{ formatDate(article.pubtime) }}</td>
                <td>
                  <span v-if="article.status === 0" class="status-badge" style="background:#fef3c7; color:#b45309;">审核中</span>
                  <span v-else-if="article.status === 1" class="status-badge status-active">已发布</span>
                  <span v-else class="status-badge status-banned">已拒绝</span>
                </td>
                <td>
                  <template v-if="article.status === 0">
                    <button class="success" @click="auditArticle(article.id, 1)">通过</button>
                    <button class="danger" @click="auditArticle(article.id, 2)">拒绝</button>
                  </template>
                  <template v-if="article.status === 1">
                    <button class="warning" @click="revertToAudit(article.id)">退回审核</button>
                  </template>
                  <button @click="goToEditArticle(article.id)">编辑</button>
                  <button class="danger" @click="deleteArticle(article.id)">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div class="pagination">
          <button @click="changeArticlePage(1)" :disabled="articlePageNum === 1">首页</button>
          <button @click="changeArticlePage(articlePageNum - 1)" :disabled="articlePageNum === 1">上一页</button>
          <span>第 {{ articlePageNum }} / {{ articleTotalPages }} 页</span>
          <button @click="changeArticlePage(articlePageNum + 1)" :disabled="articlePageNum === articleTotalPages">下一页</button>
          <button @click="changeArticlePage(articleTotalPages)" :disabled="articlePageNum === articleTotalPages">末页</button>
        </div>
      </div>

      <div v-if="currentModule === 'comments'" class="card">
        <h3>评论管理</h3>
        <div class="search-bar">
          <input type="text" v-model="commentSearchArticle" placeholder="所属文章标题...">
          <input type="text" v-model="commentSearchAuthor" placeholder="评论人昵称...">
          <button @click="fetchComments">搜索</button>
          <button class="batch-delete-btn" style="margin-left:auto" @click="batchDeleteComments" :disabled="selectedCommentIds.length === 0">🗑️ 批量删除</button>
        </div>
        <div v-if="commentError" class="error-msg">{{ commentError }}</div>
        <div style="overflow-x: auto;">
          <table>
            <thead>
              <tr>
                <th class="checkbox-col"><input type="checkbox" @change="toggleSelectAllComments" :checked="allCommentsSelected"></th>
                <th>ID</th><th>文章ID</th><th>文章标题</th><th>评论人</th><th>评论内容</th><th>评论时间</th><th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="comment in commentList" :key="comment.id">
                <td class="checkbox-col"><input type="checkbox" v-model="selectedCommentIds" :value="comment.id"></td>
                <td>{{ comment.id }}</td>
                <td>{{ comment.articleId }}</td>
                <td>{{ comment.articleTitle || '未知' }}</td>
                <td>{{ comment.authorName || ('用户' + comment.authorId) }}</td>
                <td class="brief-text">{{ comment.content }}</td>
                <td>{{ formatDate(comment.comtime) }}</td>
                <td>
                  <button class="danger" @click="deleteComment(comment.id)">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div class="pagination">
          <button @click="changeCommentPage(1)" :disabled="commentPageNum === 1">首页</button>
          <button @click="changeCommentPage(commentPageNum - 1)" :disabled="commentPageNum === 1">上一页</button>
          <span>第 {{ commentPageNum }} / {{ commentTotalPages }} 页</span>
          <button @click="changeCommentPage(commentPageNum + 1)" :disabled="commentPageNum === commentTotalPages">下一页</button>
          <button @click="changeCommentPage(commentTotalPages)" :disabled="commentPageNum === commentTotalPages">末页</button>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const API_BASE = 'http://localhost:8080/api'

const currentModule = ref('users')
const userSearchKeyword = ref('')
const userList = ref([])
const userPageNum = ref(1)
const userTotal = ref(0)
const userTotalPages = computed(() => Math.ceil(userTotal.value / 10))
const userError = ref('')
const selectedAuthorIds = ref([])

const articleSearchTitle = ref('')
const articleSearchType = ref('')
const articleSearchStatus = ref('')
const articleList = ref([])
const articlePageNum = ref(1)
const articleTotal = ref(0)
const articleTotalPages = computed(() => Math.ceil(articleTotal.value / 10))
const articleError = ref('')
const selectedArticleIds = ref([])

const commentSearchArticle = ref('')
const commentSearchAuthor = ref('')
const commentList = ref([])
const commentPageNum = ref(1)
const commentTotal = ref(0)
const commentTotalPages = computed(() => Math.ceil(commentTotal.value / 10))
const commentError = ref('')
const selectedCommentIds = ref([])

const allUsersSelected = computed(() => userList.value.length > 0 && selectedAuthorIds.value.length === userList.value.length)
const allArticlesSelected = computed(() => articleList.value.length > 0 && selectedArticleIds.value.length === articleList.value.length)
const allCommentsSelected = computed(() => commentList.value.length > 0 && selectedCommentIds.value.length === commentList.value.length)

const getAvatarUrl = (avatar) => {
  if (!avatar) return '/image/default_avatar.jpg'
  if (avatar.startsWith('http')) return avatar
  return `http://localhost:8080${avatar}`
}

const imgError = (e) => { e.target.src = '/image/default_avatar.jpg' }

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getFullYear()}-${d.getMonth()+1}-${d.getDate()}`
}

const getTypeName = (type) => ({ tech:'技术分享', life:'生活随笔', notes:'学习笔记', ai:'人工智能', frontend:'前端开发', backend:'后端架构', database:'数据库', devops:'运维部署', reading:'读书笔记', movie:'影视评论' }[type] || type)

const fetchUsers = async () => {
  userError.value = ''
  try {
    let url = `${API_BASE}/users?pageNum=${userPageNum.value}&pageSize=10`
    if (userSearchKeyword.value) url += `&keyword=${encodeURIComponent(userSearchKeyword.value)}`
    const res = await axios.get(url)
    if (res.data.code === 200) {
      userList.value = res.data.data.rows || res.data.data
      userTotal.value = res.data.data.total || (res.data.data ? res.data.data.total : 0)
    } else {
      userError.value = res.data.msg || '获取失败'
    }
  } catch (err) { userError.value = '请求失败' }
}

const changeUserPage = (page) => { userPageNum.value = page; fetchUsers() }
const toggleSelectAllUsers = () => {
  if (allUsersSelected.value) selectedAuthorIds.value = []
  else selectedAuthorIds.value = userList.value.map(u => u.id)
}
const goToAddUser = () => router.push('/add-user')
const goToEditUser = (id) => router.push(`/update-user/${id}`)

const toggleUserStatus = async (user) => {
  const newStatus = user.status === 1 ? 0 : 1
  const msg = newStatus === 1 ? '确定启用该用户？' : '确定封禁该用户？'
  if (!confirm(msg)) return
  try {
    await axios.put(`${API_BASE}/users/${user.id}/status?status=${newStatus}`)
    user.status = newStatus
  } catch (err) { alert('操作失败') }
}

const deleteUser = async (id) => {
  if (!confirm('确定删除该用户？')) return
  try {
    await axios.delete(`${API_BASE}/users/${id}`)
    fetchUsers()
  } catch (err) { alert('删除失败') }
}

const batchDeleteUsers = async () => {
  if (!confirm(`确定删除选中的 ${selectedAuthorIds.value.length} 个用户？`)) return
  try {
    await axios.delete('/api/users/batch', { data: selectedAuthorIds.value })
    selectedAuthorIds.value = []
    fetchUsers()
  } catch (err) { alert('批量删除失败') }
}

const fetchArticles = async () => {
  articleError.value = ''
  try {
    let url = `${API_BASE}/articles/admin?pageNum=${articlePageNum.value}&pageSize=10`
    if (articleSearchTitle.value) url += `&title=${encodeURIComponent(articleSearchTitle.value)}`
    if (articleSearchType.value) url += `&type=${articleSearchType.value}`
    if (articleSearchStatus.value !== '') url += `&status=${articleSearchStatus.value}`
    const res = await axios.get(url)
    if (res.data.code === 200) {
      articleList.value = res.data.data.rows || res.data.data
      articleTotal.value = res.data.data ? res.data.data.total : 0
    } else {
      articleError.value = res.data.msg || '获取失败'
    }
  } catch (err) { articleError.value = '请求失败' }
}

const changeArticlePage = (page) => { articlePageNum.value = page; fetchArticles() }
const toggleSelectAllArticles = () => {
  if (allArticlesSelected.value) selectedArticleIds.value = []
  else selectedArticleIds.value = articleList.value.map(a => a.id)
}
const goToAddArticle = () => router.push('/add-article')
const goToEditArticle = (id) => router.push(`/update-article/${id}`)

const auditArticle = async (id, status) => {
  const msg = status === 1 ? '确定通过该文章的审核？' : '确定拒绝该文章？'
  if (!confirm(msg)) return
  try {
    await axios.put(`${API_BASE}/articles/${id}/audit?status=${status}`)
    fetchArticles()
  } catch (err) { alert('操作失败') }
}

const revertToAudit = async (id) => {
  if (!confirm('确定将该文章退回审核？')) return
  try {
    await axios.put(`${API_BASE}/articles/${id}/revert-audit`)
    fetchArticles()
  } catch (err) { alert('操作失败') }
}

const deleteArticle = async (id) => {
  if (!confirm('确定删除该文章？')) return
  try {
    await axios.delete(`${API_BASE}/articles/${id}`)
    fetchArticles()
  } catch (err) { alert('删除失败') }
}

const batchDeleteArticles = async () => {
  if (!confirm(`确定删除选中的 ${selectedArticleIds.value.length} 篇文章？`)) return
  try {
    await axios.delete('/api/articles/batch', { data: selectedArticleIds.value })
    selectedArticleIds.value = []
    fetchArticles()
  } catch (err) { alert('批量删除失败') }
}

const fetchComments = async () => {
  commentError.value = ''
  try {
    let url = `${API_BASE}/comments/admin/list?pageNum=${commentPageNum.value}&pageSize=10`
    if (commentSearchArticle.value) url += `&articleTitle=${encodeURIComponent(commentSearchArticle.value)}`
    if (commentSearchAuthor.value) url += `&authorName=${encodeURIComponent(commentSearchAuthor.value)}`
    const res = await axios.get(url)
    if (res.data.code === 200) {
      commentList.value = res.data.data.rows || res.data.data
      commentTotal.value = res.data.data ? res.data.data.total : 0
    } else {
      commentError.value = res.data.msg || '获取失败'
    }
  } catch (err) { commentError.value = '请求失败' }
}

const changeCommentPage = (page) => { commentPageNum.value = page; fetchComments() }
const toggleSelectAllComments = () => {
  if (allCommentsSelected.value) selectedCommentIds.value = []
  else selectedCommentIds.value = commentList.value.map(c => c.id)
}

const deleteComment = async (id) => {
  if (!confirm('确定删除该评论？')) return
  try {
    await axios.delete(`${API_BASE}/comments/${id}`)
    fetchComments()
  } catch (err) { alert('删除失败') }
}

const batchDeleteComments = async () => {
  if (!confirm(`确定删除选中的 ${selectedCommentIds.value.length} 条评论？`)) return
  try {
    await axios.delete('/api/comments/batch', { data: selectedCommentIds.value })
    selectedCommentIds.value = []
    fetchComments()
  } catch (err) { alert('批量删除失败') }
}

onMounted(() => {
  if (!localStorage.getItem('isLoggedIn') || localStorage.getItem('userPermission') != 1) {
    router.push('/login')
    return
  }
  fetchUsers()
})

watch(currentModule, (newVal) => {
  if (newVal === 'articles') fetchArticles()
  else if (newVal === 'comments') fetchComments()
})
</script>

<style scoped>
.admin-layout { display: flex; min-height: 100vh; background: #f1f5f9; }
.admin-sidebar { width: 260px; background: #1e293b; color: white; padding: 2rem 1rem; }
.admin-sidebar h2 { font-size: 1.3rem; margin-bottom: 2rem; text-align: center; color: #94a3b8; }
.admin-sidebar ul { list-style: none; }
.admin-sidebar li { margin-bottom: 0.8rem; }
.admin-sidebar a { display: block; padding: 0.8rem 1rem; color: #cbd5e1; text-decoration: none; border-radius: 0.5rem; transition: 0.2s; cursor: pointer; }
.admin-sidebar a:hover, .admin-sidebar a.active { background: #334155; color: white; }
.admin-content { flex: 1; padding: 2rem; overflow-x: auto; }
.card { background: white; border-radius: 1rem; padding: 1.5rem; margin-bottom: 2rem; box-shadow: 0 1px 3px rgba(0,0,0,0.1); }
.card h3 { margin-bottom: 1rem; color: #0f172a; }
.search-bar { display: flex; gap: 0.8rem; margin-bottom: 1rem; align-items: center; flex-wrap: wrap; }
.search-bar input, .search-bar select { padding: 0.5rem; border: 1px solid #cbd5e1; border-radius: 0.4rem; }
.search-bar button { background: #3b82f6; color: white; border: none; padding: 0.5rem 1rem; border-radius: 0.4rem; cursor: pointer; }
.add-btn { background: #10b981; margin-left: auto; }
.batch-delete-btn { background: #ef4444; }
table { width: 100%; border-collapse: collapse; min-width: 1200px; }
th, td { padding: 0.75rem; text-align: left; border-bottom: 1px solid #e2e8f0; vertical-align: middle; }
th { background: #f8fafc; font-weight: 600; }
td button { background: #3b82f6; color: white; border: none; padding: 0.3rem 0.7rem; border-radius: 0.3rem; cursor: pointer; margin-right: 0.4rem; font-size: 0.8rem; }
button.danger { background: #ef4444; }
button.warning { background: #f59e0b; }
button.success { background: #10b981; }
button.secondary { background: #6b7280; }
.status-badge { display: inline-block; padding: 0.2rem 0.5rem; border-radius: 1rem; font-size: 0.7rem; font-weight: 600; }
.status-active { background: #dcfce7; color: #166534; }
.status-banned { background: #fee2e2; color: #b91c1c; }
.error-msg { background: #fee2e2; color: #b91c1c; padding: 0.5rem; border-radius: 0.5rem; margin-bottom: 1rem; }
.checkbox-col { width: 40px; text-align: center; }
.avatar-img { width: 32px; height: 32px; border-radius: 50%; object-fit: cover; }
.brief-text { max-width: 200px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.pagination { margin-top: 1rem; display: flex; gap: 0.5rem; align-items: center; flex-wrap: wrap; }
.pagination button { background: #e2e8f0; color: #1e293b; padding: 0.3rem 0.8rem; border: none; border-radius: 0.3rem; cursor: pointer; }
.pagination button:disabled { opacity: 0.5; cursor: not-allowed; }
.pagination span { font-size: 0.9rem; }
</style>
