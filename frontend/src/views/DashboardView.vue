<template>
  <div>
    <div class="page-header">
      <h1>系统首页</h1>
      <p>欢迎使用银行账户管理系统。你可以通过左侧菜单进入开户、查询、转账和流水管理页面。</p>
    </div>

    <div class="cards">
      <div class="card">
        <h3>账户管理</h3>
        <p>支持创建账户、查询账户信息、冻结和解冻账户。</p>
      </div>

      <div class="card">
        <h3>资金业务</h3>
        <p>支持存款、取款和账户间转账操作。</p>
      </div>

      <div class="card">
        <h3>交易流水</h3>
        <p>支持查询账户对应的交易记录。</p>
      </div>
    </div>
  </div>
</template>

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

.cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
}

.card {
  background: white;
  border-radius: 18px;
  padding: 24px;
  box-shadow: 0 12px 30px rgba(15, 23, 42, 0.06);
}

.card h3 {
  margin: 0 0 10px;
  color: #111827;
}

.card p {
  margin: 0;
  color: #6b7280;
  line-height: 1.6;
}
</style>
