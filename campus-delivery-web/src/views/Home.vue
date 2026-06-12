<template>
  <div class="home-container">
    <!-- 欢迎信息 -->
    <div class="welcome-card">
      <div class="welcome-content">
        <span class="welcome-emoji">🌟</span>
        <h1>{{ welcomeTitle }}</h1>
        <p>{{ welcomeMessage }}</p>
      </div>
    </div>
    
    <!-- 学生首页 -->
    <template v-if="userType === 1">
      <!-- 统计卡片 -->
      <el-row :gutter="20" class="stats-row">
        <el-col :span="6">
          <el-card class="stat-card clickable" @click="$router.push('/order')">
            <template #header>
              <div class="stat-header">
                <span class="stat-emoji">📦</span>
                <span>我的订单</span>
              </div>
            </template>
            <div class="stat-value">{{ myStats.orderCount }}</div>
            <div class="stat-trend">
              <span class="trend-icon">📋</span>
              <span>查看全部订单</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card clickable" @click="$router.push('/recharge')">
            <template #header>
              <div class="stat-header">
                <span class="stat-emoji">💳</span>
                <span>账户余额</span>
              </div>
            </template>
            <div class="stat-value income">¥{{ formatBalance(myStats.balance) }}</div>
            <div class="stat-trend">
              <span class="trend-icon">💰</span>
              <span>去充值</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card clickable" @click="$router.push('/profile')">
            <template #header>
              <div class="stat-header">
                <span class="stat-emoji">⭐</span>
                <span>信用积分</span>
              </div>
            </template>
            <div class="stat-value">{{ myStats.creditScore }}</div>
            <div class="stat-trend">
              <span class="trend-icon">✨</span>
              <span>查看详情</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card clickable" @click="$router.push('/cart')">
            <template #header>
              <div class="stat-header">
                <span class="stat-emoji">🛒</span>
                <span>购物车</span>
              </div>
            </template>
            <div class="stat-value">{{ myStats.cartCount }}</div>
            <div class="stat-trend">
              <span class="trend-icon">🛍️</span>
              <span>去结算</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <!-- 快捷操作 -->
      <el-card class="action-card">
        <template #header>
          <div class="action-header">
            <span class="action-emoji">🚀</span>
            <span>快捷操作</span>
          </div>
        </template>
        <el-space wrap class="action-buttons">
          <el-button type="primary" @click="$router.push('/order')" class="action-btn">
            <span class="btn-icon">📋</span>
            <span>我的订单</span>
          </el-button>
          <el-button type="success" @click="$router.push('/dish')" class="action-btn">
            <span class="btn-icon">🍔</span>
            <span>去点餐</span>
          </el-button>
          <el-button type="warning" @click="$router.push('/cart')" class="action-btn">
            <span class="btn-icon">🛒</span>
            <span>购物车</span>
          </el-button>
          <el-button type="info" @click="$router.push('/address')" class="action-btn">
            <span class="btn-icon">📍</span>
            <span>收货地址</span>
          </el-button>
        </el-space>
      </el-card>
      
      <!-- 推荐商家 -->
      <el-card class="recommend-card">
        <template #header>
          <div class="action-header">
            <span class="action-emoji">🍽️</span>
            <span>热门商家</span>
          </div>
        </template>
        <el-row :gutter="20">
          <el-col :span="6" v-for="merchant in hotMerchants" :key="merchant.id">
            <div class="merchant-card" @click="goToMerchant(merchant.id)">
              <div class="merchant-avatar">{{ merchant.emoji }}</div>
              <div class="merchant-name">{{ merchant.name }}</div>
              <div class="merchant-info">
                <span class="merchant-rating">⭐ {{ merchant.rating }}</span>
                <span class="merchant-delivery">{{ merchant.deliveryTime }}分钟</span>
              </div>
            </div>
          </el-col>
        </el-row>
      </el-card>
    </template>
    
    <!-- 商家首页 -->
    <template v-else-if="userType === 2">
      <!-- 统计卡片 -->
      <el-row :gutter="20" class="stats-row">
        <el-col :span="6">
          <el-card class="stat-card clickable" @click="$router.push('/merchant/orders')">
            <template #header>
              <div class="stat-header">
                <span class="stat-emoji">📦</span>
                <span>今日订单</span>
              </div>
            </template>
            <div class="stat-value">{{ merchantStats.todayOrders }}</div>
            <div class="stat-trend">
              <span class="trend-icon">📈</span>
              <span>+12% 较昨日</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card clickable" @click="$router.push('/merchant/statistics')">
            <template #header>
              <div class="stat-header">
                <span class="stat-emoji">💰</span>
                <span>今日收入</span>
              </div>
            </template>
            <div class="stat-value income">¥{{ merchantStats.todayIncome }}</div>
            <div class="stat-trend">
              <span class="trend-icon">📈</span>
              <span>+8% 较昨日</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card clickable" @click="$router.push('/merchant/statistics')">
            <template #header>
              <div class="stat-header">
                <span class="stat-emoji">🌟</span>
                <span>店铺评分</span>
              </div>
            </template>
            <div class="stat-value">{{ merchantStats.rating }}</div>
            <div class="stat-trend">
              <span class="trend-icon">⭐</span>
              <span>基于 {{ merchantStats.reviewCount }} 评价</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card clickable" @click="$router.push('/merchant/dishes')">
            <template #header>
              <div class="stat-header">
                <span class="stat-emoji">🍔</span>
                <span>在售菜品</span>
              </div>
            </template>
            <div class="stat-value">{{ merchantStats.dishCount }}</div>
            <div class="stat-trend">
              <span class="trend-icon">🎯</span>
              <span>点击管理</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <!-- 快捷操作 -->
      <el-card class="action-card">
        <template #header>
          <div class="action-header">
            <span class="action-emoji">🚀</span>
            <span>店铺管理</span>
          </div>
        </template>
        <el-space wrap class="action-buttons">
          <el-button type="primary" @click="$router.push('/merchant/orders')" class="action-btn">
            <span class="btn-icon">📋</span>
            <span>订单管理</span>
          </el-button>
          <el-button type="success" @click="$router.push('/merchant/dishes')" class="action-btn">
            <span class="btn-icon">🍔</span>
            <span>菜品管理</span>
          </el-button>
          <el-button type="warning" @click="$router.push('/merchant/statistics')" class="action-btn">
            <span class="btn-icon">📊</span>
            <span>数据统计</span>
          </el-button>
          <el-button type="info" @click="$router.push('/merchant/settings')" class="action-btn">
            <span class="btn-icon">🎨</span>
            <span>店铺设置</span>
          </el-button>
        </el-space>
      </el-card>
    </template>
    
    <!-- 骑手首页 -->
    <template v-else-if="userType === 3">
      <!-- 统计卡片 -->
      <el-row :gutter="20" class="stats-row">
        <el-col :span="6">
          <el-card class="stat-card">
            <template #header>
              <div class="stat-header">
                <span class="stat-emoji">📦</span>
                <span>今日配送</span>
              </div>
            </template>
            <div class="stat-value">{{ riderStats.todayOrders }}</div>
            <div class="stat-trend">
              <span class="trend-icon">📈</span>
              <span>今日目标: 30单</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <template #header>
              <div class="stat-header">
                <span class="stat-emoji">💰</span>
                <span>今日收入</span>
              </div>
            </template>
            <div class="stat-value income">¥{{ riderStats.todayIncome }}</div>
            <div class="stat-trend">
              <span class="trend-icon">💵</span>
              <span>平均每单 ¥6.5</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <template #header>
              <div class="stat-header">
                <span class="stat-emoji">⭐</span>
                <span>服务评分</span>
              </div>
            </template>
            <div class="stat-value">{{ riderStats.rating }}</div>
            <div class="stat-trend">
              <span class="trend-icon">✨</span>
              <span>非常棒！继续保持</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <template #header>
              <div class="stat-header">
                <span class="stat-emoji">🚴</span>
                <span>待接单</span>
              </div>
            </template>
            <div class="stat-value">{{ riderStats.pendingOrders }}</div>
            <div class="stat-trend">
              <span class="trend-icon">⚡</span>
              <span>快去接单吧</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <!-- 快捷操作 -->
      <el-card class="action-card">
        <template #header>
          <div class="action-header">
            <span class="action-emoji">🚀</span>
            <span>骑手中心</span>
          </div>
        </template>
        <el-space wrap class="action-buttons">
          <el-button type="primary" @click="$router.push('/order')" class="action-btn">
            <span class="btn-icon">📋</span>
            <span>我的订单</span>
          </el-button>
          <el-button type="success" class="action-btn" @click="acceptOrder">
            <span class="btn-icon">✅</span>
            <span>接单大厅</span>
          </el-button>
          <el-button type="warning" class="action-btn">
            <span class="btn-icon">📊</span>
            <span>收入统计</span>
          </el-button>
          <el-button type="info" class="action-btn">
            <span class="btn-icon">🎨</span>
            <span>个人设置</span>
          </el-button>
        </el-space>
      </el-card>
    </template>
    
    <!-- 可爱装饰 -->
    <div class="decorations">
      <div class="float-emoji float-1">🌸</div>
      <div class="float-emoji float-2">⭐</div>
      <div class="float-emoji float-3">💫</div>
      <div class="float-emoji float-4">🎀</div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { getUserInfo } from '@/api/user'
import { getHomeStats, getHotMerchants, acceptOrder as apiAcceptOrder } from '@/api/home'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()

const userType = ref(1)
const userId = ref(null)

const stats = ref({
  todayOrders: 0,
  todayIncome: 0,
  totalUsers: 0,
  totalOrders: 0
})

const myStats = ref({
  orderCount: 0,
  balance: '0.00',
  creditScore: 100,
  cartCount: 0
})

const merchantStats = ref({
  rating: 4.8,
  reviewCount: 128,
  dishCount: 25
})

const riderStats = ref({
  todayOrders: 0,
  todayIncome: 0,
  rating: 5.0,
  pendingOrders: 0
})

const hotMerchants = ref([])

const welcomeTitle = computed(() => {
  const hour = new Date().getHours()
  if (hour < 12) return '早上好~'
  if (hour < 18) return '下午好~'
  return '晚上好~'
})

const welcomeMessage = computed(() => {
  const hour = new Date().getHours()
  if (hour < 12) return '今天也要好好吃饭哦！🍳'
  if (hour < 18) return '忙碌了一天，来份美食放松一下吧~ 🍔'
  return '夜深了，记得吃点夜宵补充能量！🌙'
})

const goToMerchant = (id) => {
  console.log('Go to merchant:', id)
}

const formatBalance = (balance) => {
  if (!balance) return '0.00'
  if (typeof balance === 'number') {
    return balance.toFixed(2)
  }
  return balance.toString()
}

const acceptOrder = () => {
  // TODO: 跳转到接单大厅页面
  console.log('Go to order acceptance')
}

const loadHomeStats = async () => {
  try {
    const res = await getHomeStats()
    if (res.code === 200 && res.data) {
      const data = res.data
      
      if (userType.value === 1) {
        myStats.value.orderCount = data.orderCount || 0
        myStats.value.balance = (data.balance || 0).toString()
        myStats.value.creditScore = data.creditScore || 100
        myStats.value.cartCount = data.cartCount || 0
      } else if (userType.value === 2) {
        merchantStats.value.todayOrders = data.todayOrders || 0
        merchantStats.value.todayIncome = data.todayIncome || 0
        merchantStats.value.rating = data.rating || 5.0
        merchantStats.value.reviewCount = data.reviewCount || 0
        merchantStats.value.dishCount = data.dishCount || 0
      } else if (userType.value === 3) {
        riderStats.value.todayOrders = data.todayOrders || 0
        riderStats.value.todayIncome = data.todayIncome || 0
        riderStats.value.rating = data.rating || 5.0
        riderStats.value.pendingOrders = data.pendingOrders || 0
      }
    }
  } catch (error) {
    console.error('加载首页统计失败:', error)
  }
}

const loadHotMerchants = async () => {
  try {
    const res = await getHotMerchants(4)
    if (res.code === 200 && res.data) {
      hotMerchants.value = res.data.map(m => ({
        id: m.id,
        name: m.shopName || m.merchantName,
        emoji: getMerchantEmoji(m.category),
        rating: (m.rating || 5.0).toFixed(1),
        deliveryTime: m.deliveryTime || 20
      }))
    }
  } catch (error) {
    console.error('加载热门商家失败:', error)
  }
}

const getMerchantEmoji = (category) => {
  const emojis = {
    '快餐': '🍔',
    '火锅': '🍲',
    '烧烤': '🍢',
    '寿司': '🍣',
    '面食': '🍜',
    '饮品': '🥤',
    '甜点': '🍰'
  }
  return emojis[category] || '🍽️'
}

const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.code === 200 && res.data) {
      userType.value = res.data.user.userType || 1
      userId.value = res.data.user.id
      if (res.data.balance !== undefined) {
        myStats.value.balance = res.data.balance.toString()
      }
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

onMounted(() => {
  loadUserInfo()
  loadHomeStats()
  loadHotMerchants()
})
</script>

<style scoped>
.home-container {
  padding: 20px;
  position: relative;
}

.welcome-card {
  background: linear-gradient(135deg, #ff9ec4 0%, #ff6b9d 100%) !important;
  border-radius: 25px !important;
  padding: 30px;
  margin-bottom: 20px;
  box-shadow: 0 8px 30px rgba(255, 107, 157, 0.3);
  border: none !important;
}

.welcome-content {
  text-align: center;
  color: white;
}

.welcome-emoji {
  font-size: 64px;
  display: block;
  animation: bounce 2s ease-in-out infinite;
  margin-bottom: 10px;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.welcome-content h1 {
  font-size: 32px;
  margin: 0;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.2);
}

.welcome-content p {
  font-size: 16px;
  margin-top: 5px;
  opacity: 0.9;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 20px !important;
  border: none !important;
  box-shadow: 0 8px 25px rgba(255, 107, 157, 0.15);
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 35px rgba(255, 107, 157, 0.25);
}

.stat-card.clickable {
  cursor: pointer;
}

.stat-card.clickable:hover {
  transform: translateY(-5px) scale(1.02);
  box-shadow: 0 15px 40px rgba(255, 107, 157, 0.3);
}

.stat-header {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #ff6b9d;
  font-weight: bold;
}

.stat-emoji {
  font-size: 24px;
}

.stat-value {
  font-size: 36px;
  font-weight: bold;
  text-align: center;
  padding: 20px 0 10px;
  color: #ff6b9d;
}

.stat-value.income {
  color: #56ab2f;
}

.stat-trend {
  text-align: center;
  color: #999;
  font-size: 13px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
}

.trend-icon {
  font-size: 14px;
}

.action-card {
  border-radius: 20px !important;
  border: none !important;
  box-shadow: 0 8px 25px rgba(255, 107, 157, 0.15);
}

.action-header {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #ff6b9d;
  font-weight: bold;
}

.action-emoji {
  font-size: 24px;
}

.action-buttons {
  padding: 20px 0;
}

.action-btn {
  border-radius: 20px !important;
  padding: 15px 30px !important;
  font-size: 16px !important;
  font-weight: bold !important;
  display: flex !important;
  align-items: center !important;
  gap: 10px !important;
  transition: all 0.3s ease !important;
}

.action-btn:hover {
  transform: translateY(-3px);
}

.btn-icon {
  font-size: 20px;
}

.recommend-card {
  border-radius: 20px !important;
  border: none !important;
  box-shadow: 0 8px 25px rgba(255, 107, 157, 0.15);
  margin-top: 20px;
}

.merchant-card {
  text-align: center;
  padding: 20px;
  background: linear-gradient(135deg, #fff5f8 0%, #ffe4ec 100%);
  border-radius: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.merchant-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(255, 107, 157, 0.2);
}

.merchant-avatar {
  font-size: 48px;
  margin-bottom: 10px;
}

.merchant-name {
  font-weight: bold;
  color: #ff6b9d;
  margin-bottom: 8px;
}

.merchant-info {
  display: flex;
  justify-content: center;
  gap: 10px;
  font-size: 12px;
  color: #999;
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

.float-1 { top: 15%; right: 8%; animation-delay: 0s; }
.float-2 { top: 40%; right: 5%; animation-delay: 1.5s; }
.float-3 { top: 65%; right: 10%; animation-delay: 3s; }
.float-4 { top: 85%; right: 3%; animation-delay: 4.5s; }

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-15px) rotate(10deg); }
}
</style>