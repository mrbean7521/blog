<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-card">
        <div class="logo">📖 ✨</div>
        <h2>欢迎回来</h2>
        <div class="sub">登录你的个人博客</div>

        <div v-if="errorMsg" class="error-msg">{{ errorMsg }}</div>

        <form @submit.prevent="handleLogin">
          <div class="input-group">
            <input type="text" v-model="username" placeholder="用户名" autocomplete="username" required>
          </div>
          <div class="input-group">
            <div class="password-wrapper">
              <input :type="showPassword ? 'text' : 'password'" v-model="password" placeholder="密码" autocomplete="current-password" required>
              <span class="toggle-password" @click="showPassword = !showPassword">
                {{ showPassword ? '👁️' : '👁️‍🗨️' }}
              </span>
            </div>
          </div>

          <div class="options">
            <label class="remember">
              <input type="checkbox" v-model="remember"> 记住我
            </label>
          </div>

          <button type="submit" class="login-btn" :disabled="loading">
            {{ loading ? '登录中...' : '登 录' }}
          </button>
        </form>

        <div class="register-hint">
          还没有账号？ <span class="register-link" @click="toRegister">立即注册</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const API_BASE = 'http://localhost:8080/api'

const username = ref('')
const password = ref('')
const remember = ref(false)
const loading = ref(false)
const errorMsg = ref('')
const showPassword = ref(false)

const handleLogin = async () => {
  if (!username.value.trim() || !password.value.trim()) {
    errorMsg.value = '用户名和密码不能为空'
    return
  }
  loading.value = true
  errorMsg.value = ''

  try {
    const params = new URLSearchParams()
    params.append('username', username.value)
    params.append('password', password.value)
    const response = await axios.post(`${API_BASE}/login`, params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
    })
    const result = response.data
    if (result.code === 200) {
      const user = result.data
      localStorage.setItem('isLoggedIn', 'true')
      localStorage.setItem('username', user.username)
      localStorage.setItem('authorId', user.id)
      localStorage.setItem('userPermission', user.permission)
      const nickname = user.authorname || user.nickname || user.username
      localStorage.setItem('nickname', nickname)
      localStorage.setItem('userProfile', JSON.stringify({
        nickname: nickname,
        email: user.email,
        avatar: user.avatar || '/image/default_avatar.jpg',
        sex: user.sex,
        regtime: user.regtime,
        permission: user.permission,
        brief: user.brief || '该用户很神秘，什么也没留下'
      }))
      if (remember.value) {
        localStorage.setItem('rememberUser', username.value)
      } else {
        localStorage.removeItem('rememberUser')
      }
      router.push('/')
    } else {
      errorMsg.value = result.msg || '登录失败，请检查用户名或密码'
    }
  } catch (error) {
    console.error(error)
    errorMsg.value = '无法连接到服务器，请检查后端是否运行'
  } finally {
    loading.value = false
  }
}

const toRegister = () => router.push('/register')
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1.5rem;
}

.login-container {
  width: 100%;
  max-width: 440px;
}

.login-card {
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(4px);
  border-radius: 2rem;
  padding: 2.5rem 2rem;
  box-shadow: 0 25px 45px rgba(0,0,0,0.2);
  transition: transform 0.2s;
}

.login-card:hover {
  transform: translateY(-3px);
}

.logo {
  text-align: center;
  font-size: 3rem;
  margin-bottom: 0.5rem;
}

h2 {
  text-align: center;
  font-weight: 600;
  font-size: 1.8rem;
  color: #1f2937;
  margin-bottom: 0.3rem;
}

.sub {
  text-align: center;
  color: #6b7280;
  margin-bottom: 2rem;
  font-size: 0.9rem;
}

.error-msg {
  background-color: #fee2e2;
  color: #b91c1c;
  padding: 0.7rem 1rem;
  border-radius: 1rem;
  font-size: 0.85rem;
  margin-bottom: 1.5rem;
  border-left: 4px solid #ef4444;
}

.input-group {
  margin-bottom: 1.4rem;
}

.input-group input {
  width: 100%;
  padding: 0.9rem 1.2rem;
  font-size: 1rem;
  border: 1.5px solid #e5e7eb;
  border-radius: 2rem;
  outline: none;
  transition: 0.2s;
  background: #f9fafb;
}

.input-group input:focus {
  border-color: #667eea;
  background: white;
  box-shadow: 0 0 0 3px rgba(102,126,234,0.2);
}

.password-wrapper {
  position: relative;
  width: 100%;
}

.password-wrapper input {
  width: 100%;
  padding: 0.9rem 3rem 0.9rem 1.2rem;
  font-size: 1rem;
  border: 1.5px solid #e5e7eb;
  border-radius: 2rem;
  outline: none;
  transition: 0.2s;
  background: #f9fafb;
}

.password-wrapper input:focus {
  border-color: #667eea;
  background: white;
  box-shadow: 0 0 0 3px rgba(102,126,234,0.2);
}

.toggle-password {
  position: absolute;
  right: 1rem;
  top: 50%;
  transform: translateY(-50%);
  cursor: pointer;
  font-size: 1.2rem;
  color: #6b7280;
  user-select: none;
}

.options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 1rem 0 1.8rem;
  font-size: 0.9rem;
}

.remember {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  color: #4b5563;
}

.login-btn {
  width: 100%;
  background: linear-gradient(to right, #667eea, #764ba2);
  border: none;
  padding: 0.9rem;
  font-size: 1rem;
  font-weight: 600;
  color: white;
  border-radius: 2rem;
  cursor: pointer;
  transition: 0.2s;
  margin-bottom: 1.5rem;
}

.login-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.login-btn:not(:disabled):hover {
  transform: scale(1.02);
  box-shadow: 0 10px 20px -5px rgba(102,126,234,0.4);
}

.register-hint {
  text-align: center;
  font-size: 0.9rem;
  color: #4b5563;
}

.register-link {
  color: #667eea;
  cursor: pointer;
  font-weight: 500;
}
</style>
