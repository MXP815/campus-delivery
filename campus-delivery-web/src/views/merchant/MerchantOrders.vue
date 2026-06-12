<template>
  <div class="merchant-orders-container">
    <div class="page-header">
      <h2 class="page-title">📦 订单管理</h2>
      <p class="page-subtitle">管理您店铺的所有订单</p>
    </div>
    
    <!-- 筛选栏 -->
    <el-card class="filter-card">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-select v-model="filterStatus" placeholder="订单状态" class="filter-select">
            <el-option label="全部" value="all" />
            <el-option label="待接单" value="pending" />
            <el-option label="已接单" value="accepted" />
            <el-option label="配送中" value="delivering" />
            <el-option label="已完成" value="completed" />
            <el-option label="已取消" value="cancelled" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-input v-model="filterKeyword" placeholder="搜索订单号或用户" class="filter-input">
            <template #append>
              <el-button @click="searchOrders">🔍</el-button>
            </template>
          </el-input>
        </el-col>
        <el-col :span="6">
          <el-date-picker v-model="filterDate" type="date" placeholder="选择日期" class="filter-date" />
        </el-col>
        <el-col :span="6">
          <el-button type="primary" @click="refreshOrders" class="refresh-btn">
            🔄 刷新
          </el-button>
        </el-col>
      </el-row>
    </el-card>
    
    <!-- 订单列表 -->
    <el-card class="orders-card">
      <template #header>
        <div class="orders-header">
          <span>订单列表</span>
          <span class="orders-count">共 {{ orders.length }} 条记录</span>
        </div>
      </template>
      
      <div v-if="orders.length > 0" class="orders-list">
        <div v-for="order in orders" :key="order.id" class="order-item">
          <div class="order-header">
            <div class="order-info">
              <span class="order-id">订单号: {{ order.orderNo }}</span>
              <span class="order-time">{{ order.createTime }}</span>
            </div>
            <span :class="['order-status', order.status]">{{ getStatusText(order.status) }}</span>
          </div>
          
          <div class="order-content">
            <div class="order-items">
              <div v-for="item in order.items" :key="item.id" class="order-item-row">
                <span class="item-name">{{ item.dishName }}</span>
                <span class="item-price">¥{{ item.price }}</span>
                <span class="item-quantity">x{{ item.quantity }}</span>
              </div>
            </div>
            <div class="order-summary">
              <div class="total-price">
                <span>合计: </span>
                <span class="price-value">¥{{ order.totalAmount }}</span>
              </div>
              <div class="user-info">
                <span class="user-name">👤 {{ order.userName }}</span>
                <span class="user-phone">📱 {{ order.phone }}</span>
              </div>
            </div>
          </div>
          
          <div class="order-actions">
            <el-button v-if="order.status === 'pending'" type="primary" @click="acceptOrder(order.id)">
              ✅ 接单
            </el-button>
            <el-button v-if="order.status === 'accepted'" type="success" @click="startDelivery(order.id)">
              🚴 开始配送
            </el-button>
            <el-button v-if="order.status === 'delivering'" type="success" @click="completeOrder(order.id)">
              ✔️ 确认送达
            </el-button>
            <el-button v-if="order.status === 'pending'" type="danger" @click="rejectOrder(order.id)">
              ❌ 拒绝
            </el-button>
            <el-button type="info" @click="viewOrderDetail(order.id)">
              👁️ 详情
            </el-button>
          </div>
        </div>
      </div>
      
      <div v-else class="empty-state">
        <div class="empty-icon">📭</div>
        <p>暂无订单</p>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getMerchantOrders,
  acceptOrder as acceptOrderApi,
  rejectOrder as rejectOrderApi,
  startDelivery as startDeliveryApi,
  completeOrder as completeOrderApi
} from '@/api/merchant'

const filterStatus = ref('all')
const filterKeyword = ref('')
const filterDate = ref('')

const orders = ref([])

const getStatusText = (status) => {
  const statusMap = {
    0: '待付款',
    1: '待接单',
    2: '已接单',
    3: '待配送',
    4: '配送中',
    5: '已完成',
    6: '已取消',
    7: '待骑手接单',
    pending: '待接单',
    accepted: '已接单',
    delivering: '配送中',
    completed: '已完成',
    cancelled: '已取消'
  }
  return statusMap[status] || status
}

const searchOrders = () => {
  loadOrders()
}

const refreshOrders = () => {
  filterStatus.value = 'all'
  filterKeyword.value = ''
  filterDate.value = ''
  loadOrders()
}

const loadOrders = async () => {
  try {
    const res = await getMerchantOrders({
      status: filterStatus.value,
      keyword: filterKeyword.value,
      date: filterDate.value
    })
    if (res.code === 200 && res.data) {
      orders.value = res.data
    }
  } catch (error) {
    console.error('加载订单失败:', error)
  }
}

const acceptOrder = async (orderId) => {
  try {
    const res = await acceptOrderApi(orderId)
    if (res.code === 200) {
      ElMessage.success('接单成功')
      loadOrders()
    }
  } catch (error) {
    ElMessage.error('接单失败')
  }
}

const rejectOrder = async (orderId) => {
  try {
    const res = await rejectOrderApi(orderId)
    if (res.code === 200) {
      ElMessage.success('已拒绝订单')
      loadOrders()
    }
  } catch (error) {
    ElMessage.error('拒绝失败')
  }
}

const startDelivery = async (orderId) => {
  try {
    const res = await startDeliveryApi(orderId)
    if (res.code === 200) {
      ElMessage.success('已开始配送')
      loadOrders()
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const completeOrder = async (orderId) => {
  try {
    const res = await completeOrderApi(orderId)
    if (res.code === 200) {
      ElMessage.success('订单已完成')
      loadOrders()
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const viewOrderDetail = (orderId) => {
  console.log('查看订单详情:', orderId)
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.merchant-orders-container {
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

.filter-select,
.filter-input,
.filter-date {
  width: 100%;
}

.refresh-btn {
  width: 100%;
}

.orders-card {
  border-radius: 15px;
}

.orders-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
  color: #ff6b9d;
}

.orders-count {
  font-size: 14px;
  color: #999;
}

.orders-list {
  max-height: 600px;
  overflow-y: auto;
}

.order-item {
  border: 1px solid #eee;
  border-radius: 12px;
  padding: 15px;
  margin-bottom: 15px;
  transition: all 0.3s ease;
}

.order-item:hover {
  box-shadow: 0 4px 15px rgba(255, 107, 157, 0.1);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px dashed #eee;
}

.order-info {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.order-id {
  font-weight: bold;
  color: #333;
}

.order-time {
  font-size: 13px;
  color: #999;
}

.order-status {
  padding: 5px 15px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: bold;
}

.order-status.pending {
  background: #fff3cd;
  color: #856404;
}

.order-status.accepted {
  background: #d1ecf1;
  color: #0c5460;
}

.order-status.delivering {
  background: #cce5ff;
  color: #004085;
}

.order-status.completed {
  background: #d4edda;
  color: #155724;
}

.order-status.cancelled {
  background: #f8d7da;
  color: #721c24;
}

.order-content {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
}

.order-items {
  flex: 1;
}

.order-item-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f5f5f5;
}

.item-name {
  flex: 1;
  color: #333;
}

.item-price {
  color: #ff6b9d;
  font-weight: bold;
  margin-right: 15px;
}

.item-quantity {
  color: #999;
}

.order-summary {
  text-align: right;
  margin-left: 30px;
}

.total-price {
  margin-bottom: 10px;
}

.price-value {
  font-size: 24px;
  font-weight: bold;
  color: #ff6b9d;
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 5px;
  font-size: 13px;
  color: #999;
}

.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding-top: 10px;
  border-top: 1px dashed #eee;
}

.order-actions .el-button {
  padding: 8px 20px;
  border-radius: 20px;
}

.empty-state {
  text-align: center;
  padding: 60px 0;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 20px;
}

.empty-state p {
  color: #999;
  font-size: 16px;
}
</style>