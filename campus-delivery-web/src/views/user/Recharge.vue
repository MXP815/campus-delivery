<template>
  <div class="recharge-container">
    <!-- 标题 -->
    <div class="recharge-header">
      <div class="header-emoji">💰</div>
      <h1>账户充值</h1>
      <p class="balance-info">当前余额: <span class="balance">¥{{ balance }}</span></p>
    </div>
    
    <!-- 充值金额选择 -->
    <el-card class="recharge-card">
      <template #header>
        <span class="card-title">💵 选择充值金额</span>
      </template>
      <div class="amount-grid">
        <div 
          v-for="amount in amounts" 
          :key="amount"
          :class="['amount-item', { active: selectedAmount === amount }]"
          @click="selectAmount(amount)"
        >
          <span class="amount-value">¥{{ amount }}</span>
        </div>
      </div>
    </el-card>
    
    <!-- 自定义金额 -->
    <el-card class="recharge-card">
      <template #header>
        <span class="card-title">✏️ 自定义金额</span>
      </template>
      <el-input 
        v-model="customAmount"
        type="number"
        placeholder="请输入充值金额"
        class="custom-input"
        @input="onCustomInput"
      />
    </el-card>
    
    <!-- 充值方式 -->
    <el-card class="recharge-card">
      <template #header>
        <span class="card-title">💳 支付方式</span>
      </template>
      <div class="payment-methods">
        <div 
          v-for="method in paymentMethods" 
          :key="method.id"
          :class="['payment-item', { active: selectedPayment === method.id }]"
          @click="selectPayment(method.id)"
        >
          <span class="payment-icon">{{ method.icon }}</span>
          <span class="payment-name">{{ method.name }}</span>
        </div>
      </div>
    </el-card>
    
    <!-- 充值按钮 -->
    <el-button 
      type="primary" 
      class="recharge-btn"
      :disabled="!canRecharge"
      @click="handleRecharge"
    >
      <span class="btn-icon">💸</span>
      <span>确认充值 ¥{{ finalAmount }}</span>
    </el-button>
    
    <!-- 可爱装饰 -->
    <div class="decorations">
      <div class="float-emoji float-1">✨</div>
      <div class="float-emoji float-2">💫</div>
      <div class="float-emoji float-3">🎀</div>
      <div class="float-emoji float-4">🌟</div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserInfo, recharge } from '@/api/user'

const balance = ref('0.00')
const amounts = [10, 20, 50, 100, 200, 500]
const selectedAmount = ref(50)
const customAmount = ref('')
const selectedPayment = ref('wechat')

const paymentMethods = [
  { id: 'wechat', name: '微信支付', icon: '💚' },
  { id: 'alipay', name: '支付宝', icon: '💙' },
  { id: 'card', name: '银行卡', icon: '🏦' }
]

const finalAmount = computed(() => {
  if (customAmount.value && parseFloat(customAmount.value) > 0) {
    return parseFloat(customAmount.value)
  }
  return selectedAmount.value
})

const canRecharge = computed(() => {
  return finalAmount.value > 0
})

const selectAmount = (amount) => {
  selectedAmount.value = amount
  customAmount.value = ''
}

const onCustomInput = () => {
  if (customAmount.value) {
    selectedAmount.value = null
  }
}

const selectPayment = (method) => {
  selectedPayment.value = method
}

const handleRecharge = async () => {
  try {
    const res = await recharge(finalAmount.value)
    if (res.code === 200) {
      ElMessage.success('充值成功！')
      balance.value = res.data.toFixed(2)
      selectedAmount.value = 50
      customAmount.value = ''
    } else {
      ElMessage.error(res.message || '充值失败')
    }
  } catch (error) {
    console.error('充值失败:', error)
    ElMessage.error('充值失败，请稍后重试')
  }
}

const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.code === 200 && res.data) {
      balance.value = (res.data.balance || 0).toFixed(2)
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
.recharge-container {
  padding: 30px;
  max-width: 600px;
  margin: 0 auto;
  position: relative;
}

.recharge-header {
  text-align: center;
  margin-bottom: 30px;
}

.header-emoji {
  font-size: 80px;
  animation: bounce 2s ease-in-out infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-15px); }
}

.recharge-header h1 {
  font-size: 32px;
  color: #ff6b9d;
  margin: 20px 0 10px;
}

.balance-info {
  font-size: 18px;
  color: #666;
}

.balance {
  color: #56ab2f;
  font-weight: bold;
  font-size: 24px;
}

.recharge-card {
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

.amount-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
  padding: 20px 0;
}

.amount-item {
  text-align: center;
  padding: 20px;
  background: linear-gradient(135deg, #fff5f8 0%, #ffe4ec 100%);
  border-radius: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.amount-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(255, 107, 157, 0.2);
}

.amount-item.active {
  background: linear-gradient(135deg, #ff9ec4 0%, #ff6b9d 100%);
  border-color: #ff6b9d;
}

.amount-item.active .amount-value {
  color: white;
}

.amount-value {
  font-size: 24px;
  font-weight: bold;
  color: #ff6b9d;
}

.custom-input {
  width: 100%;
  padding: 15px;
  font-size: 18px;
}

.payment-methods {
  display: flex;
  gap: 20px;
  padding: 20px 0;
}

.payment-item {
  flex: 1;
  text-align: center;
  padding: 25px 15px;
  background: linear-gradient(135deg, #fff5f8 0%, #ffe4ec 100%);
  border-radius: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.payment-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(255, 107, 157, 0.2);
}

.payment-item.active {
  background: linear-gradient(135deg, #ff9ec4 0%, #ff6b9d 100%);
  border-color: #ff6b9d;
}

.payment-item.active .payment-icon,
.payment-item.active .payment-name {
  color: white;
}

.payment-icon {
  font-size: 36px;
  display: block;
  margin-bottom: 10px;
}

.payment-name {
  font-size: 14px;
  color: #ff6b9d;
}

.recharge-btn {
  width: 100%;
  padding: 20px;
  font-size: 20px;
  font-weight: bold;
  border-radius: 20px !important;
  background: linear-gradient(135deg, #56ab2f 0%, #a8e063 100%) !important;
  border: none !important;
  color: white !important;
  margin-top: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.recharge-btn:hover:not(:disabled) {
  transform: translateY(-3px);
  box-shadow: 0 8px 25px rgba(86, 171, 47, 0.4);
}

.recharge-btn:disabled {
  opacity: 0.6;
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

.float-1 { top: 10%; left: 5%; animation-delay: 0s; }
.float-2 { top: 30%; right: 10%; animation-delay: 1.5s; }
.float-3 { bottom: 30%; left: 8%; animation-delay: 3s; }
.float-4 { bottom: 15%; right: 5%; animation-delay: 4.5s; }

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-15px) rotate(10deg); }
}
</style>
