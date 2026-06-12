<template>
  <el-container>
    <el-header class="header">
      <div class="header-left">
        <span class="logo-emoji">🍱</span>
        <h2>校园外卖系统</h2>
      </div>
      <div class="header-right">
        <span class="username">
          <span class="user-emoji">👋</span>
          {{ userStore.userInfo?.username || userStore.userInfo?.nickname || userStore.userInfo?.name || '用户' }}
        </span>
        <el-button type="danger" size="small" @click="handleLogout" class="logout-btn">
          <span>退出</span>
          <span class="logout-emoji">👋</span>
        </el-button>
      </div>
    </el-header>
    <el-container>
      <el-aside width="220px" class="aside">
        <el-menu :default-active="$route.path" router class="cute-menu">
          <el-menu-item index="/home">
            <span class="menu-emoji">🏠</span>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/dish" v-if="userStore.userInfo?.userType === 2">
            <span class="menu-emoji">🍔</span>
            <span>菜品管理</span>
          </el-menu-item>
          <el-menu-item index="/cart" v-if="userStore.userInfo?.userType === 1">
            <span class="menu-emoji">🛒</span>
            <span>购物车</span>
          </el-menu-item>
          <el-menu-item index="/order">
            <span class="menu-emoji">📋</span>
            <span>订单管理</span>
          </el-menu-item>
          <el-menu-item index="/profile">
            <span class="menu-emoji">👤</span>
            <span>个人中心</span>
          </el-menu-item>
          <el-menu-item index="/address" v-if="userStore.userInfo?.userType === 1">
            <span class="menu-emoji">📍</span>
            <span>收货地址</span>
          </el-menu-item>
        </el-menu>
        <!-- 可爱装饰 -->
        <div class="aside-decoration">
          <span class="decor-emoji">🌸</span>
          <span class="decor-emoji">⭐</span>
          <span class="decor-emoji">🎀</span>
        </div>
      </el-aside>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #ff9ec4 0%, #ff6b9d 100%);
  color: white;
  padding: 0 30px;
  box-shadow: 0 4px 20px rgba(255, 107, 157, 0.3);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-emoji {
  font-size: 32px;
  animation: bounce 2s ease-in-out infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}

.header h2 {
  margin: 0;
  font-size: 24px;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.2);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.username {
  font-size: 16px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-emoji {
  font-size: 20px;
}

.logout-btn {
  border-radius: 20px !important;
  padding: 8px 20px !important;
  display: flex;
  align-items: center;
  gap: 5px;
  background: linear-gradient(135deg, #ffb3ba 0%, #ff6b6b 100%) !important;
}

.logout-emoji {
  font-size: 14px;
}

.aside {
  background: linear-gradient(180deg, #fff5f8 0%, #ffe4ec 100%);
  height: calc(100vh - 60px);
  padding: 20px;
}

.cute-menu {
  background: transparent !important;
  border: none !important;
}

.cute-menu .el-menu-item {
  border-radius: 15px !important;
  margin: 8px 5px !important;
  padding: 15px 20px !important;
  color: #ff6b9d !important;
  font-size: 15px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 12px;
  transition: all 0.3s ease;
}

.cute-menu .el-menu-item:hover {
  background: #ffd6e6 !important;
  transform: translateX(5px);
}

.cute-menu .el-menu-item.is-active {
  background: linear-gradient(135deg, #ff9ec4 0%, #ff6b9d 100%) !important;
  color: white !important;
  box-shadow: 0 4px 15px rgba(255, 107, 157, 0.3);
}

.menu-emoji {
  font-size: 20px;
}

.aside-decoration {
  position: absolute;
  bottom: 30px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 15px;
}

.decor-emoji {
  font-size: 24px;
  animation: float 3s ease-in-out infinite;
}

.decor-emoji:nth-child(2) {
  animation-delay: 1s;
}

.decor-emoji:nth-child(3) {
  animation-delay: 2s;
}

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-10px) rotate(5deg); }
}

.main {
  background: linear-gradient(135deg, #fff5f8 0%, #fff0f5 100%);
  min-height: calc(100vh - 60px);
  padding: 30px;
}
</style>