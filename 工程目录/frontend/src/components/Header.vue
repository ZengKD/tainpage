<template>
  <header class="header">
    <div class="header-content">
      <div class="logo">
        <span class="logo-icon">🏃</span>
        <span class="logo-text">校园跑腿</span>
      </div>
      <div class="nav-items">
        <router-link to="/" class="nav-item" :class="{ active: $route.name === 'Home' }">首页</router-link>
        <router-link to="/orders" class="nav-item" :class="{ active: $route.name === 'Orders' }">订单</router-link>
        <router-link to="/messages" class="nav-item" :class="{ active: $route.name === 'Messages' }">消息</router-link>
        <router-link to="/profile" class="nav-item" :class="{ active: $route.name === 'Profile' }">我的</router-link>
      </div>
    </div>
  </header>
</template>

<script setup>
</script>

<style scoped>
.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 16px 0;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
}

.logo-icon {
  font-size: 28px;
}

.logo-text {
  font-size: 20px;
  font-weight: bold;
  color: #fff;
}

.nav-items {
  display: flex;
  gap: 24px;
}

.nav-item {
  color: rgba(255, 255, 255, 0.9);
  text-decoration: none;
  font-size: 14px;
  padding: 6px 12px;
  border-radius: 20px;
  transition: all 0.3s;
}

.nav-item:hover,
.nav-item.active {
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
}
</style>