<template>
  <div>
    <div class="page-header">
      <h1>存取款业务</h1>
      <p>输入账户号码和金额，完成账户存款或取款操作。</p>
    </div>

    <div class="content-grid">
      <section class="form-card">
        <h2>存款</h2>

        <form @submit.prevent="handleDeposit">
          <div class="form-group">
            <label>账户号码</label>
            <input
              v-model="depositForm.accountNo"
              type="text"
              placeholder="请输入存款账户号码"
            />
          </div>

          <div class="form-group">
            <label>存款金额</label>
            <input
              v-model="depositForm.amount"
              type="number"
              min="0.01"
              step="0.01"
              placeholder="请输入存款金额，例如：500"
            />
          </div>

          <button class="primary-btn" type="submit" :disabled="depositLoading">
            {{ depositLoading ? '存款中...' : '确认存款' }}
          </button>
        </form>
      </section>

      <section class="form-card">
        <h2>取款</h2>

        <form @submit.prevent="handleWithdraw">
          <div class="form-group">
            <label>账户号码</label>
            <input
              v-model="withdrawForm.accountNo"
              type="text"
              placeholder="请输入取款账户号码"
            />
          </div>

          <div class="form-group">
            <label>取款金额</label>
            <input
              v-model="withdrawForm.amount"
              type="number"
              min="0.01"
              step="0.01"
              placeholder="请输入取款金额，例如：300"
            />
          </div>

          <button class="danger-btn" type="submit" :disabled="withdrawLoading">
            {{ withdrawLoading ? '取款中...' : '确认取款' }}
          </button>
        </form>
      </section>
    </div>

    <section class="result-card">
      <h2>操作结果</h2>

      <p v-if="message" class="message" :class="{ error: isError }">
        {{ message }}
      </p>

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
      </div>

      <div v-else class="empty">
        存款或取款成功后，这里会显示最新账户信息。
      </div>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { deposit, withdraw } from '@/api/account'

const depositForm = reactive({
  accountNo: '',
  amount: ''
})

const withdrawForm = reactive({
  accountNo: '',
  amount: ''
})

const depositLoading = ref(false)
const withdrawLoading = ref(false)

const message = ref('')
const isError = ref(false)
const account = ref(null)

function formatMoney(value) {
  if (value === null || value === undefined || value === '') {
    return '0.00'
  }

  return Number(value).toFixed(2)
}

function validateForm(form, operationName) {
  if (!form.accountNo.trim()) {
    return `${operationName}账户号码不能为空`
  }

  if (form.amount === '' || Number(form.amount) <= 0) {
    return `${operationName}金额必须大于 0`
  }

  return ''
}

async function handleDeposit() {
  message.value = ''
  isError.value = false
  account.value = null

  const errorMessage = validateForm(depositForm, '存款')
  if (errorMessage) {
    message.value = errorMessage
    isError.value = true
    return
  }

  depositLoading.value = true

  try {
    const res = await deposit(depositForm.accountNo.trim(), {
      amount: Number(depositForm.amount)
    })

    if (res.code === 200) {
      account.value = res.data
      message.value = '存款成功'
      isError.value = false

      depositForm.amount = ''
    } else {
      message.value = res.message || '存款失败'
      isError.value = true
    }
  } catch (error) {
    message.value = error.message || '请求失败，请检查后端服务是否启动'
    isError.value = true
  } finally {
    depositLoading.value = false
  }
}

async function handleWithdraw() {
  message.value = ''
  isError.value = false
  account.value = null

  const errorMessage = validateForm(withdrawForm, '取款')
  if (errorMessage) {
    message.value = errorMessage
    isError.value = true
    return
  }

  withdrawLoading.value = true

  try {
    const res = await withdraw(withdrawForm.accountNo.trim(), {
      amount: Number(withdrawForm.amount)
    })

    if (res.code === 200) {
      account.value = res.data
      message.value = '取款成功'
      isError.value = false

      withdrawForm.amount = ''
    } else {
      message.value = res.message || '取款失败'
      isError.value = true
    }
  } catch (error) {
    message.value = error.message || '请求失败，请检查后端服务是否启动'
    isError.value = true
  } finally {
    withdrawLoading.value = false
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
  margin-bottom: 22px;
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
.danger-btn {
  width: 100%;
  height: 44px;
  border: none;
  border-radius: 12px;
  color: white;
  font-weight: 700;
  cursor: pointer;
}

.primary-btn {
  background: #2563eb;
}

.danger-btn {
  background: #dc2626;
}

.primary-btn:disabled,
.danger-btn:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.message {
  margin-bottom: 18px;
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
  min-height: 150px;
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
