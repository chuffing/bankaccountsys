<template>
  <div>
    <div class="page-header">
      <h1>转账业务</h1>
      <p>输入转出账户、转入账户和金额，完成账户间转账。</p>
    </div>

    <div class="content-grid">
      <section class="form-card">
        <h2>转账信息</h2>

        <form @submit.prevent="handleTransfer">
          <div class="form-group">
            <label>转出账户</label>
            <input
              v-model="form.fromAccountNo"
              type="text"
              placeholder="请输入转出账户号码"
            />
          </div>

          <div class="form-group">
            <label>转入账户</label>
            <input
              v-model="form.toAccountNo"
              type="text"
              placeholder="请输入转入账户号码"
            />
          </div>

          <div class="form-group">
            <label>转账金额</label>
            <input
              v-model="form.amount"
              type="number"
              min="0.01"
              step="0.01"
              placeholder="请输入转账金额，例如：200"
            />
          </div>

          <button class="primary-btn" type="submit" :disabled="loading">
            {{ loading ? '转账中...' : '确认转账' }}
          </button>
        </form>

        <p v-if="message" class="message" :class="{ error: isError }">
          {{ message }}
        </p>
      </section>

      <section class="tips-card">
        <h2>业务说明</h2>

        <div class="tip-item">
          <h3>1. 转账涉及两个账户</h3>
          <p>转出账户余额减少，转入账户余额增加。</p>
        </div>

        <div class="tip-item">
          <h3>2. 后端需要事务控制</h3>
          <p>如果中间任何一步失败，整个转账操作都应该回滚，避免只扣款但未到账。</p>
        </div>

        <div class="tip-item">
          <h3>3. 冻结账户不能转账</h3>
          <p>如果账户处于冻结状态，后端应拒绝转账操作。</p>
        </div>
      </section>
    </div>

    <section class="result-card">
      <h2>操作结果</h2>

      <div v-if="result" class="success-box">
        <div class="success-title">转账成功</div>

        <div class="info-row">
          <span>转出账户</span>
          <strong>{{ result.fromAccountNo || form.fromAccountNo }}</strong>
        </div>

        <div class="info-row">
          <span>转入账户</span>
          <strong>{{ result.toAccountNo || form.toAccountNo }}</strong>
        </div>

        <div class="info-row">
          <span>转账金额</span>
          <strong>¥ {{ formatMoney(result.amount || form.amount) }}</strong>
        </div>
      </div>

      <div v-else class="empty">
        转账成功后，这里会显示转账结果。
      </div>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { transfer } from '@/api/account'

const form = reactive({
  fromAccountNo: '',
  toAccountNo: '',
  amount: ''
})

const loading = ref(false)
const message = ref('')
const isError = ref(false)
const result = ref(null)

function formatMoney(value) {
  if (value === null || value === undefined || value === '') {
    return '0.00'
  }

  return Number(value).toFixed(2)
}

function validateForm() {
  if (!form.fromAccountNo.trim()) {
    return '转出账户不能为空'
  }

  if (!form.toAccountNo.trim()) {
    return '转入账户不能为空'
  }

  if (form.fromAccountNo.trim() === form.toAccountNo.trim()) {
    return '转出账户和转入账户不能相同'
  }

  if (form.amount === '' || Number(form.amount) <= 0) {
    return '转账金额必须大于 0'
  }

  return ''
}

async function handleTransfer() {
  message.value = ''
  isError.value = false
  result.value = null

  const errorMessage = validateForm()
  if (errorMessage) {
    message.value = errorMessage
    isError.value = true
    return
  }

  loading.value = true

  try {
    const transferData = {
      fromAccountNo: form.fromAccountNo.trim(),
      toAccountNo: form.toAccountNo.trim(),
      amount: Number(form.amount)
    }

    const res = await transfer(transferData)

    if (res.code === 200) {
      result.value = transferData
      message.value = '转账成功'
      isError.value = false

      form.amount = ''
    } else {
      message.value = res.message || '转账失败'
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
  margin-bottom: 22px;
}

.form-card,
.tips-card,
.result-card {
  background: white;
  border-radius: 22px;
  padding: 28px;
  box-shadow: 0 14px 35px rgba(15, 23, 42, 0.08);
}

.form-card h2,
.tips-card h2,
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

.success-box {
  background: linear-gradient(135deg, #1e3a8a, #2563eb);
  border-radius: 20px;
  padding: 24px;
  color: white;
}

.success-title {
  font-size: 24px;
  font-weight: 800;
  margin-bottom: 18px;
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
