<template>
  <div class="login-page">
    <div class="login-card">
      <div class="brand">
        <div class="brand-icon">B</div>
        <div>
          <h1>银行账户管理系统</h1>
          <p>Bank Account Management System</p>
        </div>
      </div>

      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label>用户名</label>
          <input
            v-model="form.username"
            type="text"
            placeholder="请输入用户名，例如：admin"
          />
        </div>

        <div class="form-group">
          <label>密码</label>
          <input
            v-model="form.password"
            type="password"
            placeholder="请输入密码，例如：123456"
          />
        </div>

        <button class="login-btn" type="submit" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </form>

      <p v-if="message" class="message" :class="{ error: isError }">
        {{ message }}
      </p>

      <div class="tips">
        <p>测试账号：admin</p>
        <p>测试密码：123456</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '@/api/user'

const router = useRouter()

const form = reactive({
  username: '',
  password: ''
})

const loading = ref(false)
const message = ref('')
const isError = ref(false)

async function handleLogin() {
  message.value = ''
  isError.value = false

  if (!form.username.trim()) {
    message.value = '用户名不能为空'
    isError.value = true
    return
  }

  if (!form.password.trim()) {
    message.value = '密码不能为空'
    isError.value = true
    return
  }

  loading.value = true

  try {
    const res = await login({
      username: form.username.trim(),
      password: form.password.trim()
    })

    if (res.code === 200) {
      const userInfo = res.data

      localStorage.setItem('token', userInfo.token)
      localStorage.setItem('userInfo', JSON.stringify(userInfo))

      message.value = '登录成功'
      isError.value = false

      router.push('/dashboard')
    } else {
      message.value = res.message || '登录失败'
      isError.value = true
    }
  } catch (error) {
    message.value = error.message || '请求失败，请检查后端服务是否启动'
    isError.value = true
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background:
    radial-gradient(circle at top left, rgba(37, 99, 235, 0.2), transparent 35%),
    radial-gradient(circle at bottom right, rgba(14, 165, 233, 0.16), transparent 32%),
    #f3f6fb;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}

.login-card {
  width: 430px;
  background: white;
  border-radius: 26px;
  padding: 38px;
  box-shadow: 0 24px 60px rgba(15, 23, 42, 0.14);
}

.brand {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 34px;
}

.brand-icon {
  width: 52px;
  height: 52px;
  border-radius: 17px;
  background: linear-gradient(135deg, #1e3a8a, #2563eb);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  font-weight: 800;
  box-shadow: 0 14px 32px rgba(37, 99, 235, 0.35);
}

.brand h1 {
  margin: 0;
  font-size: 22px;
  color: #1e3a8a;
}

.brand p {
  margin: 5px 0 0;
  color: #6b7280;
  font-size: 13px;
}

.form-group {
  margin-bottom: 18px;
}

label {
  display: block;
  margin-bottom: 8px;
  color: #374151;
  font-weight: 700;
  font-size: 14px;
}

input {
  width: 100%;
  height: 46px;
  border: 1px solid #d1d5db;
  border-radius: 13px;
  padding: 0 14px;
  font-size: 14px;
  outline: none;
}

input:focus {
  border-color: #2563eb;
  box-shadow: 0 0 0 4px rgba(37, 99, 235, 0.12);
}

.login-btn {
  width: 100%;
  height: 46px;
  border: none;
  border-radius: 13px;
  background: #2563eb;
  color: white;
  font-weight: 800;
  cursor: pointer;
  margin-top: 6px;
}

.login-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.message {
  margin-top: 16px;
  color: #16a34a;
  font-weight: 700;
  text-align: center;
}

.message.error {
  color: #dc2626;
}

.tips {
  margin-top: 24px;
  padding: 14px;
  border-radius: 14px;
  background: #f8fafc;
  color: #6b7280;
  font-size: 13px;
}

.tips p {
  margin: 4px 0;
}
</style>
