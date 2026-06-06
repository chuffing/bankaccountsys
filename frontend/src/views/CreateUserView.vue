<template>
  <div>
    <div class="page-header">
      <h1>用户管理</h1>
      <p>管理员可以创建不同角色的系统用户，包括管理员、柜员和普通用户。</p>
    </div>

    <div class="content-grid">
      <section class="form-card">
        <h2>创建系统用户</h2>

        <form @submit.prevent="handleCreateUser">
          <div class="form-group">
            <label>登录用户名</label>
            <input
              v-model="form.username"
              type="text"
              placeholder="例如：teller03"
            />
          </div>

          <div class="form-group">
            <label>初始密码</label>
            <input
              v-model="form.password"
              type="password"
              placeholder="例如：123456"
            />
          </div>

          <div class="form-group">
            <label>真实姓名</label>
            <input
              v-model="form.realName"
              type="text"
              placeholder="例如：测试柜员3"
            />
          </div>

          <div class="form-group">
            <label>用户角色</label>
            <select v-model="form.role">
              <option value="">请选择角色</option>
              <option value="ADMIN">管理员 ADMIN</option>
              <option value="TELLER">柜员 TELLER</option>
              <option value="USER">普通用户 USER</option>
            </select>
          </div>

          <button class="primary-btn" type="submit" :disabled="loading">
            {{ loading ? '创建中...' : '创建用户' }}
          </button>
        </form>

        <p v-if="message" class="message" :class="{ error: isError }">
          {{ message }}
        </p>
      </section>

      <section class="tips-card">
        <h2>角色说明</h2>

        <div class="tip-item">
          <h3>ADMIN 管理员</h3>
          <p>可以访问全部功能，包括开户、查询、存取款、转账、冻结/解冻和创建系统用户。</p>
        </div>

        <div class="tip-item">
          <h3>TELLER 柜员</h3>
          <p>可以办理开户、查询、存取款、转账和流水查询，但不能冻结/解冻账户，也不能创建用户。</p>
        </div>

        <div class="tip-item">
          <h3>USER 普通用户</h3>
          <p>只能进行账户查询和交易流水查询，不能办理资金类和管理类操作。</p>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { createUser } from '@/api/user'

const form = reactive({
  username: '',
  password: '',
  realName: '',
  role: ''
})

const loading = ref(false)
const message = ref('')
const isError = ref(false)

function validateForm() {
  if (!form.username.trim()) {
    return '用户名不能为空'
  }

  if (!form.password.trim()) {
    return '密码不能为空'
  }

  if (!form.role) {
    return '请选择用户角色'
  }

  if (!['ADMIN', 'TELLER', 'USER'].includes(form.role)) {
    return '用户角色不合法'
  }

  return ''
}

async function handleCreateUser() {
  message.value = ''
  isError.value = false

  const errorMessage = validateForm()
  if (errorMessage) {
    message.value = errorMessage
    isError.value = true
    return
  }

  loading.value = true

  try {
    const res = await createUser({
      username: form.username.trim(),
      password: form.password.trim(),
      realName: form.realName.trim(),
      role: form.role
    })

    if (res.code === 200) {
      message.value = '用户创建成功'
      isError.value = false

      form.username = ''
      form.password = ''
      form.realName = ''
      form.role = ''
    } else {
      message.value = res.message || '用户创建失败'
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
.page-header {
  background: white;
  border-radius: 22px;
  padding: 28px;
  box-shadow: 0 14px 35px rgba(15, 23, 42, 0.08);
  margin-bottom: 22px;
}

.page-header h1 {
  margin: 0 0 10px;
  color: #1e3a8a;
}

.page-header p {
  margin: 0;
  color: #6b7280;
}

.content-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 22px;
}

.form-card,
.tips-card {
  background: white;
  border-radius: 22px;
  padding: 28px;
  box-shadow: 0 14px 35px rgba(15, 23, 42, 0.08);
}

.form-card h2,
.tips-card h2 {
  margin: 0 0 22px;
  color: #111827;
  font-size: 20px;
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

input,
select {
  width: 100%;
  height: 44px;
  border: 1px solid #d1d5db;
  border-radius: 12px;
  padding: 0 14px;
  font-size: 14px;
  outline: none;
  background: white;
}

input:focus,
select:focus {
  border-color: #2563eb;
  box-shadow: 0 0 0 4px rgba(37, 99, 235, 0.12);
}

.primary-btn {
  width: 100%;
  height: 44px;
  border: none;
  border-radius: 12px;
  background: #2563eb;
  color: white;
  font-weight: 700;
  cursor: pointer;
}

.primary-btn:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.message {
  margin-top: 16px;
  color: #16a34a;
  font-weight: 700;
}

.message.error {
  color: #dc2626;
}

.tip-item {
  padding: 16px 0;
  border-top: 1px solid #e5e7eb;
}

.tip-item:first-of-type {
  border-top: none;
  padding-top: 0;
}

.tip-item h3 {
  margin: 0 0 8px;
  color: #1e3a8a;
  font-size: 16px;
}

.tip-item p {
  margin: 0;
  color: #6b7280;
  line-height: 1.6;
}
</style>
