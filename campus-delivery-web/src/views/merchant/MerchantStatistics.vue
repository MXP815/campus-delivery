<template>
  <div class="merchant-statistics-container">
    <div class="page-header">
      <h2 class="page-title">📊 数据统计</h2>
      <p class="page-subtitle">查看您店铺的经营数据</p>
    </div>
    
    <!-- 时间筛选 -->
    <el-card class="filter-card">
      <div class="filter-bar">
        <el-select v-model="timeRange" class="time-select">
          <el-option label="今日" value="today" />
          <el-option label="本周" value="week" />
          <el-option label="本月" value="month" />
          <el-option label="本季度" value="quarter" />
          <el-option label="本年" value="year" />
        </el-select>
        <div class="date-picker">
          <el-date-picker v-model="startDate" type="date" placeholder="开始日期" />
          <span class="date-separator">至</span>
          <el-date-picker v-model="endDate" type="date" placeholder="结束日期" />
        </div>
        <el-button type="primary" @click="refreshStats">
          🔄 刷新
        </el-button>
      </div>
    </el-card>
    
    <!-- 核心统计 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <template #header>
            <div class="stat-header">
              <span class="stat-emoji">📦</span>
              <span>订单总数</span>
            </div>
          </template>
          <div class="stat-value">{{ statistics.totalOrders }}</div>
          <div class="stat-trend positive">
            <span class="trend-icon">📈</span>
            <span>+12% 较上期</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <template #header>
            <div class="stat-header">
              <span class="stat-emoji">💰</span>
              <span>总收入</span>
            </div>
          </template>
          <div class="stat-value income">¥{{ statistics.totalIncome }}</div>
          <div class="stat-trend positive">
            <span class="trend-icon">📈</span>
            <span>+8% 较上期</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <template #header>
            <div class="stat-header">
              <span class="stat-emoji">⭐</span>
              <span>平均评分</span>
            </div>
          </template>
          <div class="stat-value">{{ statistics.avgRating }}</div>
          <div class="stat-trend positive">
            <span class="trend-icon">✨</span>
            <span>用户好评如潮</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <template #header>
            <div class="stat-header">
              <span class="stat-emoji">👥</span>
              <span>服务用户</span>
            </div>
          </template>
          <div class="stat-value">{{ statistics.servedUsers }}</div>
          <div class="stat-trend positive">
            <span class="trend-icon">👋</span>
            <span>新用户增长中</span>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 图表区域 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="chart-header">
              <span class="chart-icon">📈</span>
              <span>订单趋势</span>
            </div>
          </template>
          <div class="chart-container">
            <div class="bar-chart">
              <div v-for="(item, index) in orderTrend" :key="index" class="bar-item">
                <div class="bar" :style="{ height: item.percent + '%' }">
                  <span class="bar-value">{{ item.count }}</span>
                </div>
                <span class="bar-label">{{ item.label }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="chart-header">
              <span class="chart-icon">💰</span>
              <span>收入趋势</span>
            </div>
          </template>
          <div class="chart-container">
            <div class="line-chart">
              <svg viewBox="0 0 400 200" class="line-svg">
                <defs>
                  <linearGradient id="lineGradient" x1="0%" y1="0%" x2="0%" y2="100%">
                    <stop offset="0%" style="stop-color:#ff6b9d;stop-opacity:0.3" />
                    <stop offset="100%" style="stop-color:#ff6b9d;stop-opacity:0" />
                  </linearGradient>
                </defs>
                <path :d="areaPath" fill="url(#lineGradient)" />
                <path :d="linePath" fill="none" stroke="#ff6b9d" stroke-width="3" />
                <circle v-for="(point, index) in linePoints" :key="index"
                  :cx="point.x" :cy="point.y" r="5" fill="#ff6b9d" />
              </svg>
              <div class="line-labels">
                <span v-for="(item, index) in incomeTrend" :key="index">{{ item.label }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 详情数据 -->
    <el-row :gutter="20" class="detail-row">
      <el-col :span="12">
        <el-card class="detail-card">
          <template #header>
            <div class="detail-header">
              <span class="detail-icon">🍔</span>
              <span>菜品销量排行</span>
            </div>
          </template>
          <div class="rank-list">
            <div v-for="(item, index) in dishRanking" :key="item.id" class="rank-item">
              <span :class="['rank-num', index < 3 ? 'top' : '']">{{ index + 1 }}</span>
              <span class="rank-emoji">{{ item.emoji }}</span>
              <span class="rank-name">{{ item.name }}</span>
              <span class="rank-sales">{{ item.sales }}份</span>
              <span class="rank-revenue">¥{{ item.revenue }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="detail-card">
          <template #header>
            <div class="detail-header">
              <span class="detail-icon">⭐</span>
              <span>评价详情</span>
            </div>
          </template>
          <div class="review-list">
            <div v-for="review in reviews" :key="review.id" class="review-item">
              <div class="review-header">
                <span class="review-name">{{ review.userName }}</span>
                <span class="review-stars">
                  <span v-for="i in 5" :key="i">{{ i <= review.stars ? '⭐' : '☆' }}</span>
                </span>
              </div>
              <div class="review-content">{{ review.content }}</div>
              <div class="review-time">{{ review.time }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMerchantStatistics } from '@/api/merchant'

const timeRange = ref('week')
const startDate = ref('')
const endDate = ref('')

const statistics = ref({
  totalOrders: 0,
  totalIncome: 0,
  avgRating: 0,
  servedUsers: 0
})

const orderTrend = ref([
  { label: '周一', count: 0, percent: 0 },
  { label: '周二', count: 0, percent: 0 },
  { label: '周三', count: 0, percent: 0 },
  { label: '周四', count: 0, percent: 0 },
  { label: '周五', count: 0, percent: 0 },
  { label: '周六', count: 0, percent: 0 },
  { label: '周日', count: 0, percent: 0 }
])

const incomeTrend = ref([
  { label: '周一', amount: 0 },
  { label: '周二', amount: 0 },
  { label: '周三', amount: 0 },
  { label: '周四', amount: 0 },
  { label: '周五', amount: 0 },
  { label: '周六', amount: 0 },
  { label: '周日', amount: 0 }
])

const linePoints = computed(() => {
  const maxAmount = Math.max(...incomeTrend.value.map(i => i.amount), 1)
  return incomeTrend.value.map((item, index) => ({
    x: 30 + (index * (340 / 6)),
    y: 170 - (item.amount / maxAmount * 140)
  }))
})

const linePath = computed(() => {
  if (linePoints.value.length === 0) return ''
  return linePoints.value.map((p, i) => `${i === 0 ? 'M' : 'L'} ${p.x} ${p.y}`).join(' ')
})

const areaPath = computed(() => {
  if (linePoints.value.length === 0) return ''
  const points = linePoints.value
  return `M ${points[0].x} 170 ` +
    points.map(p => `L ${p.x} ${p.y}`).join(' ') +
    ` L ${points[points.length - 1].x} 170 Z`
})

const dishRanking = ref([])

const reviews = ref([])

const loadStatistics = async () => {
  try {
    const res = await getMerchantStatistics({
      timeRange: timeRange.value,
      startDate: startDate.value,
      endDate: endDate.value
    })
    if (res.code === 200 && res.data) {
      const data = res.data
      statistics.value = {
        totalOrders: data.totalOrders || 0,
        totalIncome: data.todayIncome || data.totalIncome || 0,
        avgRating: data.rating || 0,
        servedUsers: data.totalUsers || 0
      }
      
      // 生成模拟趋势数据（实际应从后端获取）
      const days = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
      orderTrend.value = days.map((label, index) => {
        const count = Math.floor(Math.random() * 50) + 20
        return { label, count, percent: (count / 70 * 100) }
      })
      
      incomeTrend.value = days.map(label => ({
        label,
        amount: Math.floor(Math.random() * 1000) + 800
      }))
      
      // 获取菜品销量排行
      dishRanking.value = data.dishRanking || [
        { id: 1, name: '暂无数据', emoji: '🍔', sales: 0, revenue: 0 }
      ]
      
      // 获取评价列表
      reviews.value = data.reviews || [
        { id: 1, userName: '暂无评价', stars: 0, content: '暂无评价', time: '' }
      ]
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
    ElMessage.error('加载统计数据失败')
  }
}

const refreshStats = () => {
  loadStatistics()
}

onMounted(() => {
  loadStatistics()
})
</script>

<style scoped>
.merchant-statistics-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-title {
  font-size: 28px;
  color: #ff6b9d;
  margin: 0;
}

.page-subtitle {
  color: #999;
  margin-top: 5px;
}

.filter-card {
  margin-bottom: 20px;
  border-radius: 15px;
}

.filter-bar {
  display: flex;
  justify-content: flex-start;
  align-items: center;
  gap: 20px;
}

.time-select {
  width: 150px;
}

.date-picker {
  display: flex;
  align-items: center;
  gap: 10px;
}

.date-separator {
  color: #999;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 15px;
  border: none;
  box-shadow: 0 4px 15px rgba(255, 107, 157, 0.1);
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
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  font-size: 13px;
  color: #999;
}

.stat-trend.positive {
  color: #56ab2f;
}

.chart-row {
  margin-bottom: 20px;
}

.chart-card {
  border-radius: 15px;
}

.chart-header {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #ff6b9d;
  font-weight: bold;
}

.chart-icon {
  font-size: 20px;
}

.chart-container {
  padding: 20px;
  height: 250px;
}

.bar-chart {
  display: flex;
  justify-content: space-around;
  align-items: flex-end;
  height: 200px;
}

.bar-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
}

.bar {
  width: 40px;
  background: linear-gradient(180deg, #ff6b9d 0%, #ff9ec4 100%);
  border-radius: 8px 8px 0 0;
  position: relative;
  transition: height 0.5s ease;
}

.bar-value {
  position: absolute;
  top: -25px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 12px;
  font-weight: bold;
  color: #ff6b9d;
}

.bar-label {
  margin-top: 10px;
  font-size: 12px;
  color: #999;
}

.line-chart {
  position: relative;
  height: 200px;
}

.line-svg {
  width: 100%;
  height: 100%;
}

.line-labels {
  display: flex;
  justify-content: space-between;
  padding: 0 30px;
  margin-top: 10px;
  font-size: 12px;
  color: #999;
}

.detail-row {
  margin-bottom: 20px;
}

.detail-card {
  border-radius: 15px;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #ff6b9d;
  font-weight: bold;
}

.detail-icon {
  font-size: 20px;
}

.rank-list {
  padding: 10px 0;
}

.rank-item {
  display: flex;
  align-items: center;
  padding: 12px 10px;
  border-bottom: 1px solid #f5f5f5;
}

.rank-num {
  width: 30px;
  height: 30px;
  line-height: 30px;
  text-align: center;
  border-radius: 50%;
  background: #f5f5f5;
  font-size: 14px;
  font-weight: bold;
  margin-right: 10px;
}

.rank-num.top {
  background: linear-gradient(135deg, #ff6b9d 0%, #ff9ec4 100%);
  color: white;
}

.rank-emoji {
  font-size: 24px;
  margin-right: 10px;
}

.rank-name {
  flex: 1;
  font-weight: bold;
}

.rank-sales {
  color: #999;
  margin-right: 20px;
}

.rank-revenue {
  color: #ff6b9d;
  font-weight: bold;
}

.review-list {
  padding: 10px 0;
}

.review-item {
  padding: 15px 10px;
  border-bottom: 1px solid #f5f5f5;
}

.review-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.review-name {
  font-weight: bold;
}

.review-stars {
  font-size: 14px;
}

.review-content {
  color: #666;
  margin-bottom: 5px;
}

.review-time {
  font-size: 12px;
  color: #999;
}
</style>