<template>
  <div>
    <div class="page-header">
      <h1>账户查询</h1>
      <p>输入账户号码，查询账户信息，并进行冻结或解冻操作。</p>
    </div>

    <div class="content-grid">
      <section class="form-card">
        <h2>查询条件</h2>

        <form @submit.prevent="handleQuery">
          <div class="form-group">
            <label>账户号码</label>
            <input
              v-model="accountNo"
              type="text"
              placeholder="请输入账户号码"
            />
          </div>

          <button class="primary-btn" type="submit" :disabled="loading">
            {{ loading ? '查询中...' : '查询账户' }}
          </button>
        </form>

        <p v-if="message" class="message" :class="{ error: isError }">
          {{ message }}
        </p>
      </section>

      <section class="result-card">
        <h2>账户信息</h2>

        <div v-if="account" class="account-card">
          <div class="account-label">账户号码</div>
          <div class="account-no">{{ account.accountNo }}</div>

          <div class="info-row">
            <span>户名</span>
            <strong>{{ account.username }}</strong>
          </div>

          <div class="info-row">
            <span>账户余额</span>
            <strong>¥ {{ formatMoney(account.balance) }}</strong>
          </div>

          <div class="info-row">
            <span>账户状态</span>
            <strong :class="account.status === 1 ? 'normal' : 'frozen'">
              {{ account.status === 1 ? '正常' : '冻结' }}
            </strong>
          </div>

          <div class="action-row">
            <button
              class="warning-btn"
              type="button"
              :disabled="statusLoading || account.status === 0"
              @click="handleFreeze"
            >
              {{ statusLoading ? '处理中...' : '冻结账户' }}
            </button>

            <button
              class="secondary-btn"
              type="button"
              :disabled="statusLoading || account.status === 1"
              @click="handleUnfreeze"
            >
              {{ statusLoading ? '处理中...' : '解冻账户' }}
            </button>
          </div>
        </div>

        <div v-else class="empty">
          查询成功后，这里会显示账户信息。
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { getAccount, freezeAccount, unfreezeAccount } from '@/api/account'

const accountNo = ref('')
const account = ref(null)
const loading = ref(false)
const statusLoading = ref(false)
const message = ref('')
const isError = ref(false)

function formatMoney(value) {
  if (value === null || value === undefined || value === '') {
    return '0.00'
  }

  return Number(value).toFixed(2)
}

async function handleQuery() {
  message.value = ''
  isError.value = false
  account.value = null

  if (!accountNo.value.trim()) {
    message.value = '账户号码不能为空'
    isError.value = true
    return
  }

  loading.value = true

  try {
    const res = await getAccount(accountNo.value.trim())

    if (res.code === 200) {
      account.value = res.data
      message.value = '查询成功'
      isError.value = false
    } else {
      message.value = res.message || '查询失败'
      isError.value = true
    }
  } catch (error) {
    message.value = error.message || '请求失败，请检查后端服务是否启动'
    isError.value = true
  } finally {
    loading.value = false
  }
}

async function handleFreeze() {
  if (!account.value) {
    return
  }

  statusLoading.value = true
  message.value = ''
  isError.value = false

  try {
    const res = await freezeAccount(account.value.accountNo)

    if (res.code === 200) {
      account.value.status = 0
      message.value = '账户冻结成功'
      isError.value = false
    } else {
      message.value = res.message || '账户冻结失败'
      isError.value = true
    }
  } catch (error) {
    message.value = error.message || '请求失败，请检查后端服务是否启动'
    isError.value = true
  } finally {
    statusLoading.value = false
  }
}

async function handleUnfreeze() {
  if (!account.value) {
    return
  }

  statusLoading.value = true
  message.value = ''
  isError.value = false

  try {
    const res = await unfreezeAccount(account.value.accountNo)

    if (res.code === 200) {
      account.value.status = 1
      message.value = '账户解冻成功'
      isError.value = false
    } else {
      message.value = res.message || '账户解冻失败'
      isError.value = true
    }
  } catch (error) {
    message.value = error.message || '请求失败，请检查后端服务是否启动'
    isError.value = true
  } finally {
    statusLoading.value = false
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

.primary-btn,
.warning-btn,
.secondary-btn {
  height: 44px;
  border: none;
  border-radius: 12px;
  font-weight: 700;
  cursor: pointer;
}

.primary-btn {
  width: 100%;
  background: #2563eb;
  color: white;
}

.warning-btn {
  flex: 1;
  background: #f59e0b;
  color: white;
}

.secondary-btn {
  flex: 1;
  background: #e0e7ff;
  color: #3730a3;
}

.primary-btn:disabled,
.warning-btn:disabled,
.secondary-btn:disabled {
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

.action-row {
  display: flex;
  gap: 12px;
  margin-top: 20px;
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
