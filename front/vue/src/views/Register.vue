<template>
  <div class="register-page">
    <div class="register-container">
      <div class="register-card">
        <div class="logo">📝 ✨</div>
        <h2>创建新账号</h2>
        <div class="sub">加入个人博客，记录你的思考</div>

        <div v-if="errorMsg" class="error-msg">{{ errorMsg }}</div>
        <div v-if="successMsg" class="success-msg">{{ successMsg }}</div>

        <form @submit.prevent="handleRegister">
          <div class="input-group">
            <input type="text" v-model="form.username" placeholder="用户名 (3-20位字母数字)" required>
          </div>
          <div class="input-group">
            <div class="password-wrapper">
              <input :type="showPassword ? 'text' : 'password'" v-model="form.password" placeholder="密码 (6-15位，包含字母和数字)" required>
              <span class="toggle-password" @click="showPassword = !showPassword">
                {{ showPassword ? '👁️' : '👁️‍🗨️' }}
              </span>
            </div>
          </div>
          <div class="input-group">
            <div class="password-wrapper">
              <input :type="showConfirmPwd ? 'text' : 'password'" v-model="form.confirmPwd" placeholder="确认密码" required>
              <span class="toggle-password" @click="showConfirmPwd = !showConfirmPwd">
                {{ showConfirmPwd ? '👁️' : '👁️‍🗨️' }}
              </span>
            </div>
          </div>
          <div class="input-group">
            <input type="email" v-model="form.email" placeholder="电子邮箱（可不填）">
          </div>
          <div class="input-group">
            <div class="captcha-row">
              <input type="text" v-model="form.captcha" placeholder="验证码" required>
              <div class="captcha-code" @click="refreshCaptcha">{{ captchaCode }}</div>
            </div>
          </div>

          <button type="submit" class="register-btn" :disabled="loading">
            {{ loading ? '注册中...' : '立即注册' }}
          </button>
        </form>

        <div class="login-hint">
          已有账号？ <span class="login-link" @click="toLogin">去登录</span>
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

const form = ref({
  username: '',
  email: '',
  password: '',
  confirmPwd: '',
  captcha: ''
})
const loading = ref(false)
const errorMsg = ref('')
const successMsg = ref('')
const showPassword = ref(false)
const showConfirmPwd = ref(false)
const captchaCode = ref('')

const generateCaptcha = () => {
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz0123456789'
  let code = ''
  for (let i = 0; i < 4; i++) {
    code += chars.charAt(Math.floor(Math.random() * chars.length))
  }
  captchaCode.value = code
}

const refreshCaptcha = () => {
  generateCaptcha()
}

generateCaptcha()

const handleRegister = async () => {
  errorMsg.value = ''
  successMsg.value = ''

  const username = form.value.username.trim()
  const email = form.value.email.trim()
  const password = form.value.password
  const confirm = form.value.confirmPwd
  const captcha = form.value.captcha.trim()

  if (!username || !password || !confirm || !captcha) {
    errorMsg.value = '用户名、密码、确认密码和验证码均为必填项'
    return
  }
  if (username.length < 3 || username.length > 20) {
    errorMsg.value = '用户名长度需在3-20位之间'
    return
  }
  if (!/^[a-zA-Z0-9_]+$/.test(username)) {
    errorMsg.value = '用户名只能包含字母、数字和下划线'
    return
  }
  if (email && !/^\S+@\S+\.\S+$/.test(email)) {
    errorMsg.value = '请输入有效的邮箱地址'
    return
  }
  if (password.length < 6 || password.length > 15) {
    errorMsg.value = '密码长度需在6-15位之间'
    return
  }
  if (!/^(?=.*[a-zA-Z])(?=.*\d).{6,15}$/.test(password)) {
    errorMsg.value = '密码需6-15位，且包含字母和数字'
    return
  }
  if (password !== confirm) {
    errorMsg.value = '两次输入的密码不一致'
    return
  }
  if (captcha.toLowerCase() !== captchaCode.value.toLowerCase()) {
    errorMsg.value = '验证码错误'
    refreshCaptcha()
    return
  }

  loading.value = true

  try {
    const response = await axios.post(`${API_BASE}/users/register`, {
      username: username,
      password: password,
      email: email || undefined
    })
    const result = response.data
    if (result.code === 200) {
      successMsg.value = '注册成功！2秒后跳转登录页...'
      setTimeout(() => {
        router.push('/login')
      }, 2000)
    } else {
      errorMsg.value = result.msg
    }
  } catch (err) {
    console.error('注册请求失败:', err)
    if (err.response) {
      errorMsg.value = err.response.data?.msg || `请求失败 (${err.response.status})`
    } else if (err.request) {
      errorMsg.value = '无法连接到服务器，请检查后端是否运行'
    } else {
      errorMsg.value = '请求配置错误'
    }
  } finally {
    loading.value = false
  }
}

const toLogin = () => router.push('/login')
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1.5rem;
}

.register-container {
  width: 100%;
  max-width: 480px;
}

.register-card {
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(4px);
  border-radius: 2rem;
  padding: 2.5rem 2rem;
  box-shadow: 0 25px 45px rgba(0,0,0,0.2);
  transition: transform 0.2s;
}

.register-card:hover {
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

.error-msg, .success-msg {
  padding: 0.7rem 1rem;
  border-radius: 1rem;
  font-size: 0.85rem;
  margin-bottom: 1.5rem;
}

.error-msg {
  background-color: #fee2e2;
  color: #b91c1c;
  border-left: 4px solid #ef4444;
}

.success-msg {
  background-color: #e0f2fe;
  color: #0369a1;
  border-left: 4px solid #0ea5e9;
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

.captcha-row {
  display: flex;
  gap: 0.8rem;
  align-items: center;
}

.captcha-row input {
  flex: 1;
}

.captcha-code {
  background: #f3f4f6;
  border-radius: 2rem;
  padding: 0.7rem 1rem;
  font-size: 1.2rem;
  font-weight: bold;
  letter-spacing: 4px;
  text-align: center;
  cursor: pointer;
  user-select: none;
  border: 1px dashed #9ca3af;
  transition: 0.2s;
}

.captcha-code:hover {
  background: #e5e7eb;
}

.register-btn {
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
  margin-top: 0.5rem;
  margin-bottom: 1.5rem;
}

.register-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.register-btn:not(:disabled):hover {
  transform: scale(1.02);
  box-shadow: 0 10px 20px -5px rgba(102,126,234,0.4);
}

.login-hint {
  text-align: center;
  font-size: 0.9rem;
  color: #4b5563;
}

.login-link {
  color: #667eea;
  cursor: pointer;
  font-weight: 500;
}
</style>
