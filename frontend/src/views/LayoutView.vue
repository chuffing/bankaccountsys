<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-icon">B</div>
        <div>
          <h2>银行账户系统</h2>
          <p>Bank Account System</p>
        </div>
      </div>

      <nav class="menu">
        <RouterLink to="/dashboard">系统首页</RouterLink>

        <RouterLink v-if="canManageMoney" to="/account/create">
          开户管理
        </RouterLink>

        <RouterLink to="/account/query">
          账户查询
        </RouterLink>

        <RouterLink v-if="canManageMoney" to="/account/money">
          存取款业务
        </RouterLink>

        <RouterLink v-if="canManageMoney" to="/transfer">
          转账业务
        </RouterLink>

        <RouterLink to="/records">
          交易流水
        </RouterLink>

        <RouterLink v-if="isAdmin" to="/users/create">
          用户管理
        </RouterLink>
      </nav>
    </aside>

    <div class="right-area">
      <header class="topbar">
        <div>
          <h1>银行账户管理后台</h1>
          <p>账户、资金与交易流水管理</p>
        </div>

        <div class="user-box">
          <div class="user-info">
            <span class="real-name">{{ userInfo.realName || userInfo.username || '未知用户' }}</span>
            <span class="role">{{ userInfo.role || 'USER' }}</span>
          </div>

          <button class="logout-btn" @click="handleLogout">
            退出登录
          </button>
        </div>
      </header>

      <main class="main">
        <RouterView />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const userInfo = computed(() => {
  const userInfoStr = localStorage.getItem('userInfo')

  if (!userInfoStr) {
    return {}
  }

  try {
    return JSON.parse(userInfoStr)
  } catch (error) {
    return {}
  }
})

const role = computed(() => userInfo.value.role)

const isAdmin = computed(() => role.value === 'ADMIN')

const isTeller = computed(() => role.value === 'TELLER')

const isUser = computed(() => role.value === 'USER')

const canManageMoney = computed(() => isAdmin.value || isTeller.value)

const canManageAccountStatus = computed(() => isAdmin.value)


function handleLogout() {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  router.push('/login')
}
</script>

<style scoped>
.layout {
  min-height: 100vh;
  display: flex;
  background: #f3f6fb;
}

.sidebar {
  width: 260px;
  background: linear-gradient(180deg, #0f172a, #1e3a8a);
  color: white;
  padding: 26px 22px;
  flex-shrink: 0;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 36px;
}

.brand-icon {
  width: 46px;
  height: 46px;
  border-radius: 15px;
  background: #2563eb;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  font-size: 22px;
  box-shadow: 0 12px 28px rgba(37, 99, 235, 0.35);
}

.brand h2 {
  font-size: 18px;
  margin: 0;
}

.brand p {
  margin: 4px 0 0;
  font-size: 12px;
  color: #bfdbfe;
}

.menu {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.menu a {
  color: #dbeafe;
  text-decoration: none;
  padding: 12px 14px;
  border-radius: 12px;
  transition: 0.2s;
}

.menu a:hover {
  background: rgba(255, 255, 255, 0.1);
}

.menu a.router-link-active {
  background: rgba(255, 255, 255, 0.18);
  color: white;
  font-weight: 700;
}

.right-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.topbar {
  height: 82px;
  background: white;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 30px;
}

.topbar h1 {
  margin: 0;
  font-size: 20px;
  color: #111827;
}

.topbar p {
  margin: 6px 0 0;
  color: #6b7280;
  font-size: 13px;
}

.user-box {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.real-name {
  font-weight: 800;
  color: #111827;
}

.role {
  margin-top: 4px;
  font-size: 12px;
  color: #2563eb;
  background: #dbeafe;
  padding: 3px 8px;
  border-radius: 999px;
}

.logout-btn {
  border: none;
  border-radius: 12px;
  padding: 10px 14px;
  background: #fee2e2;
  color: #dc2626;
  font-weight: 700;
  cursor: pointer;
}

.logout-btn:hover {
  background: #fecaca;
}

.main {
  flex: 1;
  padding: 30px;
  overflow: auto;
}
</style>
