<template>
  <div>
    <div class="page-header">
      <h1>交易流水</h1>
      <p>输入账户号码，查询该账户对应的交易流水记录。</p>
    </div>

    <section class="query-card">
      <h2>查询条件</h2>

      <form class="query-form" @submit.prevent="handleQuery">
        <div class="form-group">
          <label>账户号码</label>
          <input
            v-model="accountNo"
            type="text"
            placeholder="请输入账户号码"
          />
        </div>

        <button class="primary-btn" type="submit" :disabled="loading">
          {{ loading ? '查询中...' : '查询流水' }}
        </button>
      </form>

      <p v-if="message" class="message" :class="{ error: isError }">
        {{ message }}
      </p>
    </section>

    <section class="table-card">
      <div class="table-header">
        <h2>流水明细</h2>
        <span v-if="records.length > 0">共 {{ records.length }} 条记录</span>
      </div>

      <div v-if="records.length > 0" class="table-wrapper">
        <table>
          <thead>
          <tr>
            <th>流水ID</th>
            <th>账户号码</th>
            <th>交易类型</th>
            <th>交易金额</th>
            <th>交易后余额</th>
            <th>交易时间</th>
          </tr>
          </thead>

          <tbody>
          <tr v-for="record in records" :key="record.id">
            <td>{{ record.id }}</td>
            <td>{{ record.accountNo }}</td>
            <td>
                <span class="type-tag" :class="getTypeClass(record.type)">
                  {{ formatType(record.type) }}
                </span>
            </td>
            <td>¥ {{ formatMoney(record.amount) }}</td>
            <td>¥ {{ formatMoney(record.balanceAfter) }}</td>
            <td>{{ formatTime(record.createdTime) }}</td>
          </tr>
          </tbody>
        </table>
      </div>

      <div v-else class="empty">
        暂无流水数据。请输入账号并点击“查询流水”。
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { getTransactionRecords } from '@/api/account'

const accountNo = ref('')
const records = ref([])
const loading = ref(false)
const message = ref('')
const isError = ref(false)

function formatMoney(value) {
  if (value === null || value === undefined || value === '') {
    return '0.00'
  }

  return Number(value).toFixed(2)
}

function formatType(type) {
  const typeMap = {
    DEPOSIT: '存款',
    WITHDRAW: '取款',
    TRANSFER_OUT: '转出',
    TRANSFER_IN: '转入'
  }

  return typeMap[type] || type
}

function getTypeClass(type) {
  if (type === 'DEPOSIT' || type === 'TRANSFER_IN') {
    return 'income'
  }

  if (type === 'WITHDRAW' || type === 'TRANSFER_OUT') {
    return 'expense'
  }

  return ''
}

function formatTime(time) {
  if (!time) {
    return '--'
  }

  return String(time).replace('T', ' ')
}

async function handleQuery() {
  message.value = ''
  isError.value = false
  records.value = []

  if (!accountNo.value.trim()) {
    message.value = '账户号码不能为空'
    isError.value = true
    return
  }

  loading.value = true

  try {
    const res = await getTransactionRecords(accountNo.value.trim())

    if (res.code === 200) {
      records.value = res.data || []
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

.query-card,
.table-card {
  background: white;
  border-radius: 22px;
  padding: 28px;
  box-shadow: 0 14px 35px rgba(15, 23, 42, 0.08);
  margin-bottom: 22px;
}

.query-card h2,
.table-card h2 {
  margin: 0 0 22px;
  color: #111827;
  font-size: 20px;
}

.query-form {
  display: grid;
  grid-template-columns: 1fr 160px;
  gap: 16px;
  align-items: end;
}

.form-group {
  margin-bottom: 0;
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

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.table-header span {
  color: #6b7280;
  font-size: 14px;
}

.table-wrapper {
  overflow-x: auto;
}

table {
  width: 100%;
  border-collapse: collapse;
  min-width: 850px;
}

th,
td {
  padding: 14px 12px;
  border-bottom: 1px solid #e5e7eb;
  text-align: left;
  font-size: 14px;
}

th {
  background: #f8fafc;
  color: #475569;
  font-weight: 800;
}

td {
  color: #111827;
}

tr:hover td {
  background: #f9fafb;
}

.type-tag {
  display: inline-block;
  padding: 5px 10px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 700;
  background: #e5e7eb;
  color: #374151;
}

.type-tag.income {
  background: #dcfce7;
  color: #15803d;
}

.type-tag.expense {
  background: #fee2e2;
  color: #b91c1c;
}

.empty {
  min-height: 160px;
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
