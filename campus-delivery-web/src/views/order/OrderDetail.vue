<template>
  <div class="order-detail-container">
    <!-- 返回按钮 -->
    <div class="back-section">
      <el-button @click="goBack" class="back-btn">
        <span>←</span> 返回列表
      </el-button>
    </div>
    
    <!-- 订单信息卡片 -->
    <el-card class="order-info-card">
      <template #header>
        <div class="card-header">
          <span class="header-emoji">📋</span>
          <span>订单详情</span>
        </div>
      </template>
      
      <div class="order-info">
        <div class="order-no">
          <span class="label">订单编号:</span>
          <span class="value">{{ orderDetail.orderNo }}</span>
        </div>
        <div class="order-status">
          <span class="label">订单状态:</span>
          <el-tag :type="statusType" class="status-tag">{{ statusText }}</el-tag>
        </div>
        <div class="order-time">
          <span class="label">下单时间:</span>
          <span class="value">{{ orderDetail.createdAt }}</span>
        </div>
      </div>
    </el-card>
    
    <!-- 配送信息 -->
    <el-card class="delivery-card">
      <template #header>
        <div class="card-header">
          <span class="header-emoji">📍</span>
          <span>配送信息</span>
        </div>
      </template>
      
      <div class="delivery-info">
        <div class="info-row">
          <span class="info-icon">👤</span>
          <span>{{ orderDetail.userName }}</span>
        </div>
        <div class="info-row">
          <span class="info-icon">📞</span>
          <span>{{ orderDetail.phone }}</span>
        </div>
        <div class="info-row">
          <span class="info-icon">🏠</span>
          <span>{{ orderDetail.address }}</span>
        </div>
      </div>
    </el-card>
    
    <!-- 商品列表 -->
    <el-card class="items-card">
      <template #header>
        <div class="card-header">
          <span class="header-emoji">🍔</span>
          <span>商品清单</span>
        </div>
      </template>
      
      <div class="items-list">
        <div v-for="item in orderDetail.items" :key="item.id" class="item-row">
          <div class="item-name">{{ item.dishName }}</div>
          <div class="item-quantity">x{{ item.quantity }}</div>
          <div class="item-price">¥{{ (item.price * item.quantity).toFixed(2) }}</div>
        </div>
      </div>
      
      <div class="total-section">
        <div class="total-row">
          <span>商品小计:</span>
          <span>¥{{ orderDetail.totalAmount.toFixed(2) }}</span>
        </div>
        <div class="total-row">
          <span>配送费:</span>
          <span>¥{{ orderDetail.deliveryFee.toFixed(2) }}</span>
        </div>
        <div class="total-row final">
          <span>实付金额:</span>
          <span class="final-price">¥{{ orderDetail.payAmount.toFixed(2) }}</span>
        </div>
      </div>
    </el-card>
    
    <!-- 订单操作 -->
    <div class="action-section">
      <el-button v-if="canCancel" type="danger" @click="cancelOrder" class="action-btn danger">
        <span>❌</span> 取消订单
      </el-button>
      <el-button v-if="canPay" type="primary" @click="payOrder" class="action-btn primary">
        <span>💳</span> 去支付
      </el-button>
      <el-button v-if="canAccept" type="success" @click="acceptOrder" class="action-btn success">
        <span>✅</span> 确认接单
      </el-button>
      <el-button v-if="canPickup" type="warning" @click="pickupOrder" class="action-btn warning">
        <span>🏃</span> 已取餐
      </el-button>
      <el-button v-if="canComplete" type="success" @click="completeOrder" class="action-btn success">
        <span>🎉</span> 完成订单
      </el-button>
    </div>
    
    <!-- 可爱装饰 -->
    <div class="decorations">
      <div class="float-emoji float-1">✨</div>
      <div class="float-emoji float-2">⭐</div>
      <div class="float-emoji float-3">💫</div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElTag } from 'element-plus'
import { useRoute } from 'vue-router'
import { getOrderById, cancelOrder as cancelApi, payOrder as payApi, acceptOrder as acceptApi, pickupOrder as pickupApi, completeOrder as completeApi } from '@/api/order'

const route = useRoute()
const orderId = route.params.id

const orderDetail = ref({
  orderNo: '',
  status: 0,
  createdAt: '',
  userName: '',
  phone: '',
  address: '',
  totalAmount: 0,
  deliveryFee: 0,
  payAmount: 0,
  items: []
})

const statusText = computed(() => {
  const statusMap = {
    0: '待支付',
    1: '待接单',
    2: '已接单',
    3: '配送中',
    4: '已完成',
    5: '已取消'
  }
  return statusMap[orderDetail.value.status] || '未知'
})

const statusType = computed(() => {
  const typeMap = {
    0: 'warning',
    1: 'info',
    2: 'primary',
    3: 'success',
    4: 'success',
    5: 'danger'
  }
  return typeMap[orderDetail.value.status] || 'default'
})

const canCancel = computed(() => {
  return orderDetail.value.status === 0 || orderDetail.value.status === 1
})

const canPay = computed(() => {
  return orderDetail.value.status === 0
})

const canAccept = computed(() => {
  return orderDetail.value.status === 1
})

const canPickup = computed(() => {
  return orderDetail.value.status === 2
})

const canComplete = computed(() => {
  return orderDetail.value.status === 3
})

const loadOrderDetail = async () => {
  try {
    const res = await getOrderById(orderId)
    if (res.code === 200 && res.data) {
      orderDetail.value = res.data
    }
  } catch (error) {
    ElMessage.error('获取订单详情失败')
  }
}

const goBack = () => {
  window.history.back()
}

const cancelOrder = async () => {
  try {
    const res = await cancelApi(orderId)
    if (res.code === 200) {
      ElMessage.success('订单已取消')
      orderDetail.value.status = 5
    }
  } catch (error) {
    ElMessage.error('取消失败')
  }
}

const payOrder = async () => {
  try {
    const res = await payApi(orderId)
    if (res.code === 200) {
      ElMessage.success('支付成功')
      orderDetail.value.status = 1
    }
  } catch (error) {
    ElMessage.error('支付失败')
  }
}

const acceptOrder = async () => {
  try {
    const res = await acceptApi(orderId)
    if (res.code === 200) {
      ElMessage.success('已接单')
      orderDetail.value.status = 2
    }
  } catch (error) {
    ElMessage.error('接单失败')
  }
}

const pickupOrder = async () => {
  try {
    const res = await pickupApi(orderId)
    if (res.code === 200) {
      ElMessage.success('已取餐')
      orderDetail.value.status = 3
    }
  } catch (error) {
    ElMessage.error('取餐失败')
  }
}

const completeOrder = async () => {
  try {
    const res = await completeApi(orderId)
    if (res.code === 200) {
      ElMessage.success('订单完成')
      orderDetail.value.status = 4
    }
  } catch (error) {
    ElMessage.error('完成失败')
  }
}

onMounted(() => {
  loadOrderDetail()
})
</script>

<style scoped>
.order-detail-container {
  padding: 20px;
  min-height: 100vh;
  background: linear-gradient(135deg, #fff5f8 0%, #ffe4ec 50%, #f0f8ff 100%);
}

.back-section {
  margin-bottom: 20px;
}

.back-btn {
  border-radius: 50px;
  padding: 10px 25px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid #ffb6c1;
}

.order-info-card, .delivery-card, .items-card {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 20px;
  margin-bottom: 20px;
  box-shadow: 0 4px 15px rgba(255, 182, 193, 0.2);
}

.card-header {
  display: flex;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
  color: #ff69b4;
}

.header-emoji {
  font-size: 24px;
  margin-right: 10px;
}

.order-info {
  padding: 15px;
}

.order-no, .order-status, .order-time {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}

.order-no:last-child {
  margin-bottom: 0;
}

.label {
  color: #999;
}

.value {
  font-weight: bold;
  color: #333;
}

.status-tag {
  border-radius: 20px;
  padding: 4px 15px;
}

.delivery-info {
  padding: 15px;
}

.info-row {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.info-row:last-child {
  margin-bottom: 0;
}

.info-icon {
  font-size: 20px;
  margin-right: 12px;
}

.items-list {
  padding: 15px;
}

.item-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px dashed #eee;
}

.item-row:last-child {
  border-bottom: none;
}

.item-name {
  flex: 1;
}

.item-quantity {
  color: #999;
  margin-right: 20px;
}

.item-price {
  font-weight: bold;
  color: #ff69b4;
}

.total-section {
  padding: 15px;
  background: #fafafa;
  border-radius: 15px;
  margin-top: 10px;
}

.total-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.total-row.final {
  font-size: 18px;
  font-weight: bold;
  padding-top: 10px;
  border-top: 1px solid #eee;
}

.final-price {
  color: #ff69b4;
  font-size: 24px;
}

.action-section {
  display: flex;
  gap: 15px;
  flex-wrap: wrap;
  padding-bottom: 30px;
}

.action-btn {
  border-radius: 50px;
  padding: 12px 30px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 8px;
}

.action-btn.primary {
  background: linear-gradient(135deg, #ff69b4, #ff85c0);
  border: none;
}

.action-btn.success {
  background: linear-gradient(135deg, #52c41a, #73d13d);
  border: none;
}

.action-btn.warning {
  background: linear-gradient(135deg, #ffc107, #ffd54f);
  border: none;
  color: #333;
}

.action-btn.danger {
  background: linear-gradient(135deg, #ff4d4f, #ff7875);
  border: none;
}

.decorations {
  position: fixed;
  top: 0;
  right: 0;
  pointer-events: none;
  z-index: 100;
}

.float-emoji {
  position: absolute;
  font-size: 32px;
  animation: float 4s ease-in-out infinite;
}

.float-1 {
  top: 180px;
  right: 100px;
  animation-delay: 0s;
}

.float-2 {
  top: 320px;
  right: 50px;
  animation-delay: 1.5s;
}

.float-3 {
  top: 460px;
  right: 130px;
  animation-delay: 3s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-20px) rotate(10deg);
  }
}
</style>
