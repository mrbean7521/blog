<template>
  <div class="article-page">
    <div class="container">
      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="error" class="error">{{ error }}</div>
      <div v-else>
        <h1>{{ article.title }}</h1>
        <div class="meta">
          <span>
            ✍️ 作者：<span class="author-link" @click="goToUser(article.authorId)">{{ article.authorname || ('用户' + article.authorId) }}</span>
            <button v-if="article.authorId != currentAuthorId" class="follow-btn" :class="{ followed: isFollowed }" @click="toggleFollow">{{ isFollowed ? '已关注' : '关注' }}</button>
          </span>
          <span>📅 发布于：{{ formatDate(article.pubtime) }}</span>
          <span>👍 点赞数：{{ article.likeCount || 0 }}</span>
          <span>📂 分类：{{ getTypeName(article.type) }}</span>
          <span v-if="article.status !== 1" class="status-badge">{{ article.status === 0 ? '审核中' : '已退回' }}</span>
        </div>
        <div class="content" v-html="article.content"></div>
        <div>
          <button class="like-btn" :class="{ liked: isLiked }" @click="toggleLike">❤️ {{ isLiked ? '已点赞' : '点赞' }}</button>
          <button v-if="canEdit" class="edit-btn" @click="goToEdit">✏️ 编辑文章</button>
        </div>

        <div class="comment-section">
          <div class="comment-title">💬 评论 ({{ totalTopComments }})</div>
          <div class="comment-form" v-if="currentAuthorId">
            <textarea rows="3" v-model="newCommentContent" placeholder="写下你的评论..."></textarea>
            <button @click="submitComment">发表评论</button>
          </div>
          <div v-else class="comment-form" style="text-align:center;">
            请 <router-link to="/login" style="color:#667eea;">登录</router-link> 后评论
          </div>

          <div class="comment-list">
            <div v-for="comment in comments" :key="comment.id">
              <CommentItem :comment="comment" :article-id="articleId" @reply="startReply" @delete="deleteComment"></CommentItem>
            </div>
            <div v-if="comments.length === 0" style="text-align:center; color:#9ca3af;">暂无评论</div>
          </div>
        </div>
        <router-link to="/" class="back-link">← 返回首页</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, defineComponent, h } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const route = useRoute()
const API_BASE = 'http://localhost:8080/api'

const article = ref(null)
const loading = ref(true)
const error = ref('')
const isLiked = ref(false)
const isFollowed = ref(false)
const comments = ref([])
const newCommentContent = ref('')

const id = route.params.id
const currentAuthorId = localStorage.getItem('authorId')
const userPermission = localStorage.getItem('userPermission')

const totalTopComments = computed(() => comments.value.length)

const canEdit = computed(() => {
  if (!article.value) return false
  return (article.value.authorId == currentAuthorId) || (userPermission == 1)
})

const fetchArticle = async () => {
  try {
    const res = await axios.get(`${API_BASE}/articles/${id}`, {
      params: { authorId: currentAuthorId }
    })
    if (res.data.code === 200) {
      article.value = res.data.data
      if (currentAuthorId) {
        try {
          const likeCheck = await axios.get(`${API_BASE}/likes/${id}/check?authorId=${currentAuthorId}`)
          if (likeCheck.data.code === 200) isLiked.value = likeCheck.data.liked
        } catch (e) {}
        if (article.value.authorId != currentAuthorId) {
          try {
            const followCheck = await axios.get(`${API_BASE}/follows/check?followId=${currentAuthorId}&followedId=${article.value.authorId}`)
            if (followCheck.data.code === 200) isFollowed.value = followCheck.data.following
          } catch (e) {}
        }
      }
    } else {
      error.value = res.data.msg || '文章不存在或无权查看'
    }
  } catch (err) {
    console.error(err)
    error.value = '加载失败'
  } finally {
    loading.value = false
  }
}

const fetchComments = async () => {
  try {
    const res = await axios.get(`${API_BASE}/comments/article/${id}`)
    if (res.data.code === 200) {
      let flat = res.data.data
      const map = new Map()
      const roots = []
      flat.forEach(c => { map.set(c.id, { ...c, replies: [] }) })
      flat.forEach(c => {
        const node = map.get(c.id)
        if (c.parentId != null && c.parentId !== 0 && map.has(c.parentId)) {
          map.get(c.parentId).replies.push(node)
        } else {
          roots.push(node)
        }
      })
      comments.value = roots
    }
  } catch (err) { console.error('加载评论失败', err) }
}

const submitComment = async () => {
  if (!newCommentContent.value.trim()) return
  if (!currentAuthorId) { alert('请先登录'); return }
  try {
    const res = await axios.post(`${API_BASE}/comments`, {
      articleId: parseInt(id),
      content: newCommentContent.value,
      parentId: null,
      authorId: parseInt(currentAuthorId)
    })
    if (res.data.code === 200) {
      newCommentContent.value = ''
      await fetchComments()
    } else {
      alert(res.data.msg || '评论失败')
    }
  } catch (err) { alert('评论失败') }
}

const startReply = async ({ parentId, content }) => {
  if (!currentAuthorId) { alert('请先登录'); return }
  if (parentId == null || parentId === 0) { alert('回复失败：无效的父评论ID'); return }
  try {
    const res = await axios.post(`${API_BASE}/comments`, {
      articleId: parseInt(id),
      content: content,
      parentId: parseInt(parentId),
      authorId: parseInt(currentAuthorId)
    })
    if (res.data.code === 200) {
      await fetchComments()
    } else {
      alert(res.data.msg || '回复失败')
    }
  } catch (err) { alert('回复失败') }
}

const deleteComment = async (commentId) => {
  if (!confirm('确定删除这条评论吗？')) return
  try {
    const res = await axios.delete(`${API_BASE}/comments/${commentId}`)
    if (res.data.code === 200) {
      await fetchComments()
    } else {
      alert(res.data.msg || '删除失败')
    }
  } catch (err) { alert('删除失败') }
}

const toggleLike = async () => {
  if (!currentAuthorId) { alert('请先登录'); return }
  try {
    if (isLiked.value) {
      await axios.delete(`${API_BASE}/likes/${id}?authorId=${currentAuthorId}`)
      isLiked.value = false
      article.value.likeCount--
    } else {
      await axios.post(`${API_BASE}/likes/${id}?authorId=${currentAuthorId}`)
      isLiked.value = true
      article.value.likeCount++
    }
  } catch (err) { alert('操作失败') }
}

const toggleFollow = async () => {
  if (!currentAuthorId) { alert('请先登录'); return }
  try {
    if (isFollowed.value) {
      await axios.delete(`${API_BASE}/follows?followId=${currentAuthorId}&followedId=${article.value.authorId}`)
      isFollowed.value = false
    } else {
      await axios.post(`${API_BASE}/follows?followId=${currentAuthorId}&followedId=${article.value.authorId}`)
      isFollowed.value = true
    }
  } catch (err) { alert('操作失败') }
}

const goToUser = (authorId) => router.push(`/personal?authorId=${authorId}`)
const goToEdit = () => router.push(`/update-article/${id}`)

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getFullYear()}-${d.getMonth()+1}-${d.getDate()} ${d.getHours()}:${d.getMinutes()}`
}

const getTypeName = (type) => ({ tech:'技术分享', life:'生活随笔', notes:'学习笔记', ai:'人工智能', frontend:'前端开发', backend:'后端架构', database:'数据库', devops:'运维部署', reading:'读书笔记', movie:'影视评论' }[type] || type)

const CommentItem = defineComponent({
  name: 'CommentItem',
  props: ['comment', 'articleId'],
  emits: ['reply', 'delete'],
  setup(props, { emit }) {
    const showReplyForm = ref(false)
    const replyContent = ref('')
    const visibleRepliesCount = ref(3)
    const isRepliesExpanded = ref(false)

    const displayedReplies = computed(() => {
      if (!props.comment.replies) return []
      return props.comment.replies.slice(0, visibleRepliesCount.value)
    })

    const hasMoreReplies = computed(() => {
      return props.comment.replies && props.comment.replies.length > 3 && !isRepliesExpanded.value
    })

    const showCollapseBtn = computed(() => {
      return props.comment.replies && props.comment.replies.length > 3 && isRepliesExpanded.value
    })

    const canDelete = computed(() => {
      const currentId = localStorage.getItem('authorId')
      return currentId && currentId == props.comment.authorId
    })

    const formatDate = (dateStr) => {
      if (!dateStr) return ''
      const d = new Date(dateStr)
      return `${d.getFullYear()}-${d.getMonth()+1}-${d.getDate()} ${d.getHours()}:${d.getMinutes()}`
    }

    const goToUser = (authorId) => router.push(`/personal?authorId=${authorId}`)

    const toggleReply = () => { showReplyForm.value = !showReplyForm.value }

    const submitReply = () => {
      if (!replyContent.value.trim()) return
      emit('reply', { parentId: props.comment.id, content: replyContent.value })
      replyContent.value = ''
      showReplyForm.value = false
    }

    const cancelReply = () => { showReplyForm.value = false; replyContent.value = '' }

    const expandReplies = () => { 
      visibleRepliesCount.value = props.comment.replies.length
      isRepliesExpanded.value = true
    }
    const collapseReplies = () => { 
      visibleRepliesCount.value = 3
      isRepliesExpanded.value = false
    }

    return () => h('div', { class: 'comment-item' }, [
      h('div', { class: 'comment-header' }, [
        h('span', { class: 'comment-author', onClick: () => goToUser(props.comment.authorId) }, props.comment.authorName || ('用户' + props.comment.authorId)),
        h('span', { class: 'comment-time' }, formatDate(props.comment.comtime))
      ]),
      h('div', { class: 'comment-content' }, props.comment.content),
      h('div', { class: 'comment-actions' }, [
        h('button', { onClick: toggleReply }, '💬 回复'),
        canDelete.value ? h('button', { class: 'delete-btn', onClick: () => emit('delete', props.comment.id) }, '🗑️ 删除') : null
      ]),
      showReplyForm.value ? h('div', { class: 'reply-form' }, [
        h('textarea', { value: replyContent.value, onInput: e => replyContent.value = e.target.value, placeholder: '写下你的回复...' }),
        h('div', { style: 'display: flex; gap: 0.5rem;' }, [
          h('button', { onClick: submitReply }, '提交回复'),
          h('button', { class: 'cancel-reply', onClick: cancelReply }, '取消')
        ])
      ]) : null,
      props.comment.replies && props.comment.replies.length ? h('div', { class: 'comment-reply' }, [
        ...displayedReplies.value.map(reply => h('div', { key: reply.id }, [
          h(CommentItem, { comment: reply, 'article-id': props.articleId, onReply: e => emit('reply', e), onDelete: id => emit('delete', id) })
        ])),
        hasMoreReplies.value ? h('div', { class: 'expand-btn', onClick: expandReplies }, `展开更多回复 (${props.comment.replies.length - 3})`) : null,
        showCollapseBtn.value ? h('div', { class: 'expand-btn', onClick: collapseReplies }, '收起回复') : null
      ]) : null
    ])
  }
})

onMounted(async () => {
  if (!id) { error.value = '无效的文章ID'; loading.value = false; return }
  await fetchArticle()
  if (article.value) await fetchComments()
})
</script>

<style>
.article-page {
  min-height: 100vh;
  background: #f5f7fb;
  padding: 2rem;
}

.container {
  max-width: 900px;
  margin: 0 auto;
  background: white;
  border-radius: 1.5rem;
  padding: 2rem;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

h1 {
  font-size: 2rem;
  margin-bottom: 1rem;
}

.meta {
  color: #6b7280;
  font-size: 0.9rem;
  border-bottom: 1px solid #e5e7eb;
  padding-bottom: 1rem;
  margin-bottom: 1.5rem;
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
  align-items: center;
}

.content {
  line-height: 1.7;
  color: #374151;
}

.content :deep(img) {
  max-width: 100%;
  max-height: 600px;
  width: auto;
  height: auto;
  border-radius: 0.5rem;
  margin: 1rem 0;
  object-fit: contain;
}

.like-btn {
  background: #f3f4f6;
  border: none;
  padding: 0.4rem 1rem;
  border-radius: 2rem;
  cursor: pointer;
  margin-right: 1rem;
}

.like-btn.liked {
  background: #fee2e2;
  color: #dc2626;
}

.edit-btn {
  background: #10b981;
  color: white;
  border: none;
  padding: 0.4rem 1rem;
  border-radius: 2rem;
  cursor: pointer;
}

.follow-btn {
  background: #10b981;
  color: white;
  border: none;
  padding: 0.2rem 0.8rem;
  border-radius: 2rem;
  font-size: 0.8rem;
  cursor: pointer;
  margin-left: 0.5rem;
}

.follow-btn.followed {
  background: #9ca3af;
}

.status-badge {
  background: #fef3c7;
  color: #b45309;
  padding: 0.2rem 0.5rem;
  border-radius: 1rem;
  font-size: 0.7rem;
}

.comment-section {
  margin-top: 2rem;
  border-top: 2px solid #e5e7eb;
  padding-top: 1.5rem;
}

.comment-title {
  font-size: 1.3rem;
  font-weight: 600;
  margin-bottom: 1rem;
}

.comment-form {
  background: #f9fafb;
  border-radius: 1rem;
  padding: 1rem;
  margin-bottom: 1.5rem;
}

.comment-section {
  margin-top: 2rem;
  border-top: 2px solid #e5e7eb;
  padding-top: 1.5rem;
}

.comment-title {
  font-size: 1.3rem;
  font-weight: 600;
  margin-bottom: 1rem;
  color: #1f2937;
}

.comment-form {
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 1rem;
  padding: 1.2rem;
  margin-bottom: 1.5rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.comment-form textarea {
  width: 100%;
  padding: 0.8rem 1rem;
  border: 2px solid #e2e8f0;
  border-radius: 0.75rem;
  resize: vertical;
  font-size: 0.95rem;
  transition: border-color 0.2s, box-shadow 0.2s;
  background: white;
}

.comment-form textarea:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.comment-form button {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  padding: 0.6rem 1.5rem;
  border-radius: 2rem;
  cursor: pointer;
  margin-top: 0.8rem;
  font-weight: 500;
  font-size: 0.9rem;
  transition: transform 0.2s, box-shadow 0.2s;
}

.comment-form button:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.comment-item {
  background: white;
  border-radius: 1rem;
  padding: 1rem 1.2rem;
  margin-bottom: 1rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  border: 1px solid #f0f0f0;
  transition: box-shadow 0.2s;
}

.comment-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.comment-header {
  display: flex;
  align-items: center;
  margin-bottom: 0.5rem;
}

.comment-author {
  font-weight: 600;
  cursor: pointer;
  color: #1f2937;
  font-size: 0.95rem;
  transition: color 0.2s;
}

.comment-author:hover {
  color: #667eea;
}

.comment-time {
  font-size: 0.75rem;
  color: #9ca3af;
  margin-left: 0.8rem;
}

.comment-content {
  margin: 0.5rem 0;
  line-height: 1.6;
  color: #4b5563;
}

.comment-actions {
  display: flex;
  gap: 1rem;
  margin-top: 0.6rem;
  padding-top: 0.6rem;
  border-top: 1px solid #f0f0f0;
}

.comment-actions button {
  background: none;
  border: none;
  color: #9ca3af;
  cursor: pointer;
  font-size: 0.8rem;
  padding: 0.3rem 0.6rem;
  border-radius: 0.5rem;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  gap: 0.3rem;
}

.comment-actions button:hover {
  background: #f3f4f6;
  color: #667eea;
}

.comment-actions .delete-btn:hover {
  color: #ef4444;
  background: #fef2f2;
}

.reply-form {
  margin-top: 0.8rem;
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
  background: #f9fafb;
  padding: 1rem;
  border-radius: 0.75rem;
}

.reply-form textarea {
  flex: 1;
  padding: 0.6rem 0.8rem;
  border-radius: 0.5rem;
  font-size: 0.9rem;
  border: 1px solid #e2e8f0;
  resize: none;
  font-family: inherit;
}

.reply-form textarea:focus {
  outline: none;
  border-color: #667eea;
}

.reply-form button {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  padding: 0.5rem 1rem;
  font-size: 0.85rem;
  border-radius: 1.5rem;
  border: none;
  color: white;
  cursor: pointer;
  transition: all 0.2s;
}

.reply-form button:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(16, 185, 129, 0.3);
}

.cancel-reply {
  background: #9ca3af !important;
}

.cancel-reply:hover {
  background: #6b7280 !important;
  box-shadow: none !important;
  transform: none !important;
}

.comment-reply {
  margin-left: 1.5rem;
  margin-top: 0.8rem;
  padding-left: 1rem;
  border-left: 3px solid #e2e8f0;
}

.expand-btn {
  background: linear-gradient(135deg, #f1f5f9 0%, #e2e8f0 100%);
  border: none;
  padding: 0.4rem 1rem;
  border-radius: 1.5rem;
  font-size: 0.8rem;
  cursor: pointer;
  margin-top: 0.8rem;
  display: inline-block;
  color: #64748b;
  transition: all 0.2s;
  font-weight: 500;
}

.expand-btn:hover {
  background: linear-gradient(135deg, #e2e8f0 0%, #cbd5e1 100%);
  color: #475569;
}

.loading, .error {
  text-align: center;
  padding: 3rem;
}

.error {
  color: #dc2626;
}

.author-link {
  cursor: pointer;
  color: #1f2937;
  font-weight: 500;
}

.author-link:hover {
  text-decoration: underline;
}

.back-link {
  display: inline-block;
  margin-top: 2rem;
  color: #667eea;
  text-decoration: none;
}
</style>
