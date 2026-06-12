<template>
  <div class="order-container">
    <!-- 可爱装饰 -->
    <div class="decorations">
      <div class="float-emoji float-1">📋</div>
      <div class="float-emoji float-2">🛵</div>
      <div class="float-emoji float-3">📦</div>
      <div class="float-emoji float-4">💨</div>
    </div>
    
    <el-card class="order-card">
      <template #header>
        <div class="card-header">
          <div class="header-title">
            <span class="title-emoji">📋</span>
            <span>订单列表</span>
          </div>
          <el-space class="search-bar">
            <el-select v-model="queryParams.status" placeholder="订单状态" clearable @change="loadData" class="cute-select">
              <el-option label="🔄 全部" :value="null" />
              <el-option label="⏳ 待支付" :value="0" />
              <el-option label="💳 已支付" :value="1" />
              <el-option label="✅ 已接单" :value="2" />
              <el-option label="🛵 配送中" :value="3" />
              <el-option label="🎉 已完成" :value="4" />
              <el-option label="❌ 已取消" :value="5" />
            </el-select>
            <el-button type="primary" @click="loadData" class="search-btn">
              🔍 搜索
            </el-button>
          </el-space>
        </div>
      </template>
      <el-table :data="orderList" border class="cute-table">
        <el-table-column prop="orderNo" label="订单号" width="180">
          <template #default="{ row }">
            <span class="order-no">{{ row.orderNo }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="merchantName" label="商家">
          <template #default="{ row }">
            <span class="merchant-name">🍳 {{ row.merchantName }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="金额">
          <template #default="{ row }">
            <span class="amount">💰 ¥{{ row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" class="status-tag">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="deliveryAddress" label="配送地址">
          <template #default="{ row }">
            <span class="address">📍 {{ row.deliveryAddress }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="下单时间" width="180" />
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)" class="action-btn">
              👁️ 详情
            </el-button>
            <el-button type="success" size="small" v-if="row.status === 1 && userType === 2" @click="handleAccept(row)" class="action-btn">
              ✅ 接单
            </el-button>
            <el-button type="warning" size="small" v-if="row.status === 2 && userType === 3" @click="handlePickup(row)" class="action-btn">
              🏃 取餐
            </el-button>
            <el-button type="success" size="small" v-if="row.status === 3 && userType === 3" @click="handleComplete(row)" class="action-btn">
              🎉 完成
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        class="mt-20"
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>

    <el-dialog v-model="detailVisible" title="订单详情" width="600px" class="cute-dialog">
      <div class="dialog-header">
        <span class="dialog-emoji">📋</span>
      </div>
      <el-descriptions :column="2" border v-if="currentOrder" class="detail-descriptions">
        <el-descriptions-item label="订单号">
          <span class="detail-value">{{ currentOrder.orderNo }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusType(currentOrder.status)">
            {{ getStatusText(currentOrder.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="配送地址">
          <span class="detail-value">📍 {{ currentOrder.deliveryAddress }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="订单金额">
          <span class="detail-value amount">💰 ¥{{ currentOrder.totalAmount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="配送费">
          <span class="detail-value">🚚 ¥{{ currentOrder.deliveryFee }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="下单时间">
          <span class="detail-value">{{ currentOrder.createdAt }}</span>
        </el-descriptions-item>
      </el-descriptions>
      <el-divider class="divider">
        <span class="divider-emoji">🍽️</span>
        <span>订单明细</span>
      </el-divider>
      <el-table :data="currentOrder?.items" border size="small" class="items-table">
        <el-table-column prop="dishName" label="菜品">
          <template #default="{ row }">
            <span>🍜 {{ row.dishName }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="单价">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量">
          <template #default="{ row }">×{{ row.quantity }}</template>
        </el-table-column>
        <el-table-column prop="subtotal" label="小计">
          <template #default="{ row }">¥{{ row.subtotal }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getOrderPage, acceptOrder, pickupOrder, completeOrder, cancelOrder } from '@/api/order'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const orderList = ref([])
const detailVisible = ref(false)
const currentOrder = ref(null)
const queryParams = reactive({ status: null })
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const userType = computed(() => userStore.userInfo?.userType)

const loadData = async () => {
  const res = await getOrderPage({ ...queryParams, ...pagination })
  orderList.value = res.data.records
  pagination.total = res.data.total
}

const getStatusType = (status) => {
  const types = { 0: 'info', 1: 'warning', 2: 'primary', 3: 'warning', 4: 'success', 5: 'danger' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 
    0: '⏳ 待支付', 
    1: '💳 已支付', 
    2: '✅ 已接单', 
    3: '🛵 配送中', 
    4: '🎉 已完成', 
    5: '❌ 已取消' 
  }
  return texts[status] || '未知'
}

const handleView = (row) => {
  currentOrder.value = row
  detailVisible.value = true
}

const handleAccept = async (row) => {
  await acceptOrder(row.id)
  ElMessage.success('接单成功！✅')
  loadData()
}

const handlePickup = async (row) => {
  await pickupOrder(row.id)
  ElMessage.success('取餐成功！🏃')
  loadData()
}

const handleComplete = async (row) => {
  await completeOrder(row.id)
  ElMessage.success('订单完成！🎉')
  loadData()
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.order-container {
  padding: 20px;
  position: relative;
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
  font-size: 36px;
  animation: float 6s ease-in-out infinite;
  opacity: 0.4;
}

.float-1 { top: 15%; right: 5%; animation-delay: 0s; }
.float-2 { top: 40%; right: 10%; animation-delay: 2s; }
.float-3 { top: 65%; right: 5%; animation-delay: 4s; }
.float-4 { top: 85%; right: 8%; animation-delay: 1s; }

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(15deg); }
}

.order-card {
  border-radius: 20px !important;
  border: none !important;
  box-shadow: 0 8px 25px rgba(255, 107, 157, 0.15);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: bold;
  color: #ff6b9d;
}

.title-emoji {
  font-size: 28px;
}

.search-bar {
  display: flex;
  align-items: center;
}

.cute-select .el-input__wrapper {
  border-radius: 15px !important;
}

.search-btn {
  border-radius: 15px !important;
  padding: 8px 20px !important;
  font-weight: bold !important;
}

.cute-table {
  border-radius: 15px !important;
  overflow: hidden;
}

.cute-table .el-table__header {
  background: linear-gradient(135deg, #fff5f8 0%, #ffe4ec 100%);
}

.cute-table .el-table__header th {
  color: #ff6b9d;
  font-weight: bold;
  border-bottom: 2px solid #ffd6e6;
}

.cute-table .el-table__row:hover {
  background: #fff5f8;
}

.order-no {
  font-family: monospace;
  font-size: 13px;
  color: #666;
}

.merchant-name {
  font-weight: bold;
  color: #333;
}

.amount {
  font-weight: bold;
  color: #56ab2f;
}

.status-tag {
  border-radius: 15px !important;
}

.address {
  font-size: 13px;
  color: #666;
}

.action-btn {
  border-radius: 15px !important;
  margin-right: 5px !important;
}

.mt-20 {
  margin-top: 20px;
  text-align: right;
}

.cute-dialog {
  border-radius: 25px !important;
}

.dialog-header {
  text-align: center;
  margin-bottom: 20px;
}

.dialog-emoji {
  font-size: 48px;
  animation: bounce 2s ease-in-out infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.detail-descriptions {
  border-radius: 15px !important;
  overflow: hidden;
}

.detail-descriptions .el-descriptions__label {
  background: linear-gradient(135deg, #fff5f8 0%, #ffe4ec 100%);
  color: #ff6b9d;
  font-weight: bold;
}

.detail-value {
  color: #333;
}

.divider {
  margin: 20px 0;
}

.divider-emoji {
  margin-right: 8px;
}

.items-table {
  border-radius: 15px !important;
  overflow: hidden;
}

.items-table .el-table__header th {
  background: #fff5f8;
  color: #ff6b9d;
}
</style>