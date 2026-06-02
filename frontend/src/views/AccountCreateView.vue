<template>
  <div>
    <div class="page-header">
      <h1>开户管理</h1>
      <p>填写户名和初始余额，创建一个新的银行账户。</p>
    </div>

    <div class="content-grid">
      <section class="form-card">
        <h2>创建账户</h2>

        <form @submit.prevent="handleCreate">
          <div class="form-group">
            <label>户名</label>
            <input
              v-model="form.username"
              type="text"
              placeholder="请输入户名，例如：张三"
            />
          </div>

          <div class="form-group">
            <label>初始余额</label>
            <input
              v-model="form.initialBalance"
              type="number"
              min="0"
              step="0.01"
              placeholder="请输入初始余额，例如：1000"
            />
          </div>

          <button class="primary-btn" type="submit" :disabled="loading">
            {{ loading ? '创建中...' : '创建账户' }}
          </button>
        </form>

        <p v-if="message" class="message" :class="{ error: isError }">
          {{ message }}
        </p>
      </section>

      <section class="result-card">
        <h2>开户结果</h2>

        <div v-if="createdAccount" class="account-card">
          <div class="account-label">账户号码</div>
          <div class="account-no">{{ createdAccount.accountNo }}</div>

          <div class="info-row">
            <span>户名</span>
            <strong>{{ createdAccount.username }}</strong>
          </div>

          <div class="info-row">
            <span>账户余额</span>
            <strong>¥ {{ formatMoney(createdAccount.balance) }}</strong>
          </div>

          <div class="info-row">
            <span>账户状态</span>
            <strong :class="createdAccount.status === 1 ? 'normal' : 'frozen'">
              {{ createdAccount.status === 1 ? '正常' : '冻结' }}
            </strong>
          </div>
        </div>

        <div v-else class="empty">
          账户创建成功后，这里会显示新账户信息。
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { createAccount } from '@/api/account'

const form = reactive({
  username: '',
  initialBalance: ''
})

const loading = ref(false)
const message = ref('')
const isError = ref(false)
const createdAccount = ref(null)

function formatMoney(value) {
  if (value === null || value === undefined || value === '') {
    return '0.00'
  }

  return Number(value).toFixed(2)
}

async function handleCreate() {
  message.value = ''
  isError.value = false

  if (!form.username.trim()) {
    message.value = '户名不能为空'
    isError.value = true
    return
  }

  if (form.initialBalance !== '' && Number(form.initialBalance) < 0) {
    message.value = '初始余额不能小于 0'
    isError.value = true
    return
  }

  loading.value = true

  try {
    const res = await createAccount({
      username: form.username.trim(),
      initialBalance: form.initialBalance === '' ? 0 : Number(form.initialBalance)
    })

    if (res.code === 200) {
      createdAccount.value = res.data
      message.value = '开户成功'
      isError.value = false

      form.username = ''
      form.initialBalance = ''
    } else {
      message.value = res.message || '开户失败'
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
.result-card {
  background: white;
  border-radius: 22px;
  padding: 28px;
  box-shadow: 0 14px 35px rgba(15, 23, 42, 0.08);
}

.form-card h2,
.result-card h2 {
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

input {
  width: 100%;
  height: 44px;
  border: 1px solid #d1d5db;
  border-radius: 12px;
  padding: 0 14px;
  font-size: 14px;
  outline: none;
}

input:focus {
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
  background: #93c5fd;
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

.account-card {
  background: linear-gradient(135deg, #1e3a8a, #2563eb);
  border-radius: 20px;
  padding: 24px;
  color: white;
}

.account-label {
  font-size: 13px;
  color: #bfdbfe;
  margin-bottom: 8px;
}

.account-no {
  font-size: 24px;
  font-weight: 800;
  margin-bottom: 22px;
  word-break: break-all;
}

.info-row {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  padding: 12px 0;
  border-top: 1px solid rgba(255, 255, 255, 0.18);
}

.info-row span {
  color: #dbeafe;
}

.normal {
  color: #bbf7d0;
}

.frozen {
  color: #fecaca;
}

.empty {
  min-height: 220px;
  border: 1px dashed #cbd5e1;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #6b7280;
  text-align: center;
  padding: 24px;
}
</style>
