<template>
  <div class="profile-container">
    <!-- 用户信息卡片 -->
    <el-card class="profile-card">
      <template #header>
        <span class="card-title">👤 个人信息</span>
      </template>
      <div class="user-info">
        <div class="avatar">
          <span class="avatar-emoji">😊</span>
        </div>
        <div class="user-details">
          <h2>{{ userInfo.nickname || '用户' }}</h2>
          <p class="user-type">{{ userTypeText }}</p>
        </div>
      </div>
    </el-card>

    <!-- 信用积分卡片 -->
    <el-card class="credit-card">
      <template #header>
        <span class="card-title">⭐ 信用积分</span>
      </template>
      <div class="credit-content">
        <div class="credit-score">
          <span class="score-value">{{ userInfo.creditScore || 100 }}</span>
          <span class="score-label">分</span>
        </div>
        <div class="credit-level">
          <span class="level-icon">{{ creditLevelIcon }}</span>
          <span class="level-text">{{ creditLevelText }}</span>
        </div>
        <div class="credit-bar">
          <div 
            class="credit-progress" 
            :style="{ width: creditProgress + '%' }"
          ></div>
        </div>
        <div class="credit-range">{{ creditRangeText }}</div>
      </div>
      <div class="credit-rules">
        <h3 class="rules-title">📋 积分规则</h3>
        <ul class="rules-list">
          <li>✅ 每完成一笔订单可获得5积分</li>
          <li>✅ 订单评价可获得3积分</li>
          <li>❌ 取消订单扣除10积分</li>
          <li>❌ 恶意投诉扣除20积分</li>
        </ul>
      </div>
    </el-card>

    <!-- 账户信息卡片 -->
    <el-card class="account-card">
      <template #header>
        <span class="card-title">💰 账户信息</span>
      </template>
      <div class="account-details">
        <div class="account-item">
          <span class="item-icon">💳</span>
          <span class="item-label">账户余额</span>
          <span class="item-value">¥{{ formatBalance(userInfo.balance) }}</span>
        </div>
        <div class="account-item">
          <span class="item-icon">📦</span>
          <span class="item-label">订单总数</span>
          <span class="item-value">{{ userInfo.orderCount || 0 }}</span>
        </div>
        <div class="account-item">
          <span class="item-icon">⭐</span>
          <span class="item-label">好评率</span>
          <span class="item-value">{{ userInfo.ratingRate || 100 }}%</span>
        </div>
      </div>
    </el-card>

    <!-- 操作按钮 -->
    <div class="action-buttons">
      <el-button class="action-btn" @click="$router.push('/recharge')">
        <span class="btn-icon">💸</span>
        <span>充值</span>
      </el-button>
      <el-button class="action-btn" @click="$router.push('/order')">
        <span class="btn-icon">📋</span>
        <span>我的订单</span>
      </el-button>
      <el-button class="action-btn" @click="$router.push('/address')">
        <span class="btn-icon">📍</span>
        <span>收货地址</span>
      </el-button>
    </div>

    <!-- 可爱装饰 -->
    <div class="decorations">
      <div class="float-emoji float-1">✨</div>
      <div class="float-emoji float-2">💫</div>
      <div class="float-emoji float-3">🎀</div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getUserInfo } from '@/api/user'

const userInfo = ref({})

const userTypeText = computed(() => {
  const type = userInfo.value.userType
  if (type === 1) return '👨‍🎓 学生用户'
  if (type === 2) return '🏪 商家用户'
  if (type === 3) return '🛵 骑手用户'
  return '👤 用户'
})

const creditScore = computed(() => userInfo.value.creditScore || 100)

const creditLevelIcon = computed(() => {
  const score = creditScore.value
  if (score >= 200) return '👑'
  if (score >= 150) return '⭐'
  if (score >= 100) return '👍'
  if (score >= 50) return '😊'
  return '😐'
})

const creditLevelText = computed(() => {
  const score = creditScore.value
  if (score >= 200) return '信用极好'
  if (score >= 150) return '信用优秀'
  if (score >= 100) return '信用良好'
  if (score >= 50) return '信用一般'
  return '信用较差'
})

const creditProgress = computed(() => {
  const score = creditScore.value
  if (score >= 200) return 100
  return Math.min((score / 200) * 100, 100)
})

const creditRangeText = computed(() => {
  const score = creditScore.value
  if (score >= 200) return '当前已达到最高等级'
  if (score >= 150) return '再获得50积分升级到最高等级'
  if (score >= 100) return '再获得50积分升级到优秀'
  if (score >= 50) return '再获得50积分升级到良好'
  return '再获得50积分升级到一般'
})

const formatBalance = (balance) => {
  if (!balance) return '0.00'
  if (typeof balance === 'number') {
    return balance.toFixed(2)
  }
  return balance.toString()
}

const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.code === 200 && res.data) {
      userInfo.value = res.data
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-container {
  padding: 30px;
  max-width: 600px;
  margin: 0 auto;
  position: relative;
}

.profile-card,
.credit-card,
.account-card {
  border-radius: 20px !important;
  border: none !important;
  box-shadow: 0 8px 25px rgba(255, 107, 157, 0.15);
  margin-bottom: 20px;
}

.card-title {
  color: #ff6b9d;
  font-weight: bold;
  font-size: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px 0;
}

.avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ff9ec4 0%, #ff6b9d 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-emoji {
  font-size: 40px;
}

.user-details h2 {
  font-size: 24px;
  color: #333;
  margin: 0 0 10px 0;
}

.user-type {
  font-size: 14px;
  color: #666;
}

.credit-content {
  text-align: center;
  padding: 30px 0;
}

.credit-score {
  margin-bottom: 20px;
}

.score-value {
  font-size: 72px;
  font-weight: bold;
  background: linear-gradient(135deg, #ff6b9d 0%, #ff9ec4 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.score-label {
  font-size: 24px;
  color: #666;
  margin-left: 10px;
}

.credit-level {
  margin-bottom: 20px;
}

.level-icon {
  font-size: 36px;
  margin-right: 10px;
}

.level-text {
  font-size: 20px;
  color: #ff6b9d;
  font-weight: bold;
}

.credit-bar {
  width: 100%;
  height: 15px;
  background: #ffe4ec;
  border-radius: 20px;
  overflow: hidden;
  margin-bottom: 10px;
}

.credit-progress {
  height: 100%;
  background: linear-gradient(90deg, #ff6b9d 0%, #ff9ec4 100%);
  border-radius: 20px;
  transition: width 0.5s ease;
}

.credit-range {
  font-size: 14px;
  color: #666;
  margin-bottom: 30px;
}

.credit-rules {
  text-align: left;
  padding-top: 20px;
  border-top: 1px solid #ffe4ec;
}

.rules-title {
  font-size: 16px;
  color: #ff6b9d;
  margin: 0 0 15px 0;
}

.rules-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.rules-list li {
  padding: 8px 0;
  font-size: 14px;
  color: #666;
  border-bottom: 1px dashed #ffe4ec;
}

.rules-list li:last-child {
  border-bottom: none;
}

.account-details {
  padding: 20px 0;
}

.account-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 15px 0;
  border-bottom: 1px dashed #ffe4ec;
}

.account-item:last-child {
  border-bottom: none;
}

.item-icon {
  font-size: 24px;
  margin-right: 10px;
}

.item-label {
  flex: 1;
  font-size: 16px;
  color: #666;
}

.item-value {
  font-size: 18px;
  font-weight: bold;
  color: #ff6b9d;
}

.action-buttons {
  display: flex;
  gap: 15px;
  margin-top: 20px;
}

.action-btn {
  flex: 1;
  padding: 15px;
  border-radius: 15px !important;
  background: linear-gradient(135deg, #fff5f8 0%, #ffe4ec 100%) !important;
  border: 2px solid #ff6b9d !important;
  color: #ff6b9d !important;
  font-weight: bold;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
}

.action-btn:hover {
  background: linear-gradient(135deg, #ff9ec4 0%, #ff6b9d 100%) !important;
  color: white !important;
}

.btn-icon {
  font-size: 24px;
}

.decorations {
  position: absolute;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
}

.float-emoji {
  position: absolute;
  font-size: 32px;
  animation: float 5s ease-in-out infinite;
  opacity: 0.6;
}

.float-1 { top: 15%; right: 10%; animation-delay: 0s; }
.float-2 { bottom: 30%; left: 8%; animation-delay: 2s; }
.float-3 { bottom: 20%; right: 5%; animation-delay: 4s; }

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-15px) rotate(10deg); }
}
</style>
