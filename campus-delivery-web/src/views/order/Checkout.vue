<template>
  <div class="checkout">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">
        <span class="title-emoji">🛒</span>
        确认订单
      </h1>
    </div>

    <!-- 收货地址 -->
    <el-card class="address-card">
      <div class="card-header">
        <span class="header-emoji">📍</span>
        <span class="header-title">收货地址</span>
        <el-button type="text" @click="showAddressModal = true" class="change-address">
          更换
        </el-button>
      </div>
      
      <div v-if="selectedAddress" class="address-info">
        <div class="address-user">
          <span class="user-name">{{ selectedAddress.name }}</span>
          <span class="user-phone">{{ selectedAddress.phone }}</span>
        </div>
        <div class="address-detail">
          {{ selectedAddress.province }} {{ selectedAddress.city }} {{ selectedAddress.district }} {{ selectedAddress.detail }}
        </div>
      </div>
      
      <div v-else class="no-address">
        <span class="no-address-emoji">📭</span>
        <span>请添加收货地址</span>
        <el-button type="primary" @click="showAddressModal = true">
          添加地址
        </el-button>
      </div>
    </el-card>

    <!-- 商品清单 -->
    <el-card class="goods-card">
      <div class="card-header">
        <span class="header-emoji">🍔</span>
        <span class="header-title">商品清单</span>
      </div>
      
      <div class="goods-list">
        <div v-for="item in cartItems" :key="item.id" class="goods-item">
          <img :src="item.image" :alt="item.name" class="goods-image" />
          <div class="goods-info">
            <span class="goods-name">{{ item.name }}</span>
            <span class="goods-desc">{{ item.description }}</span>
          </div>
          <div class="goods-price">
            <span class="price">¥{{ item.price }}</span>
            <span class="quantity">×{{ item.quantity }}</span>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 订单备注 -->
    <el-card class="remark-card">
      <div class="card-header">
        <span class="header-emoji">📝</span>
        <span class="header-title">订单备注</span>
      </div>
      <el-input 
        v-model="remark" 
        placeholder="选填，如：少辣、尽快送达..."
        class="remark-input"
      />
    </el-card>

    <!-- 支付方式 -->
    <el-card class="payment-card">
      <div class="card-header">
        <span class="header-emoji">💳</span>
        <span class="header-title">支付方式</span>
      </div>
      
      <div class="payment-options">
        <div 
          v-for="payment in paymentMethods" 
          :key="payment.id"
          :class="['payment-option', { 'selected': selectedPayment === payment.id }]"
          @click="selectedPayment = payment.id"
        >
          <span class="payment-emoji">{{ payment.emoji }}</span>
          <span class="payment-name">{{ payment.name }}</span>
          <el-radio :value="payment.id" v-model="selectedPayment" />
        </div>
      </div>
    </el-card>

    <!-- 订单金额 -->
    <el-card class="amount-card">
      <div class="amount-row">
        <span class="amount-label">商品金额</span>
        <span class="amount-value">¥{{ subtotal.toFixed(2) }}</span>
      </div>
      <div class="amount-row">
        <span class="amount-label">配送费</span>
        <span class="amount-value">¥{{ deliveryFee.toFixed(2) }}</span>
      </div>
      <div class="amount-row discount">
        <span class="amount-label">优惠</span>
        <span class="amount-value">-¥{{ discount.toFixed(2) }}</span>
      </div>
      <div class="amount-row total">
        <span class="amount-label">实付金额</span>
        <span class="amount-value">¥{{ totalAmount.toFixed(2) }}</span>
      </div>
    </el-card>

    <!-- 提交订单按钮 -->
    <div class="submit-bar">
      <div class="submit-info">
        <span class="total-label">实付款</span>
        <span class="total-amount">¥{{ totalAmount.toFixed(2) }}</span>
      </div>
      <el-button type="primary" @click="submitOrder" class="submit-btn">
        <span class="submit-emoji">✓</span>
        提交订单
      </el-button>
    </div>

    <!-- 地址选择弹窗 -->
    <el-dialog title="选择收货地址" :visible.sync="showAddressModal" width="500px" class="cute-dialog">
      <div class="address-list">
        <div 
          v-for="address in addressList" 
          :key="address.id"
          :class="['address-option', { 'selected': selectedAddress?.id === address.id }]"
          @click="selectAddress(address)"
        >
          <div v-if="address.isDefault" class="default-tag">
            <span>⭐ 默认</span>
          </div>
          <div class="option-user">
            {{ address.name }} {{ address.phone }}
          </div>
          <div class="option-detail">
            {{ address.province }} {{ address.city }} {{ address.district }} {{ address.detail }}
          </div>
        </div>
      </div>
      <div slot="footer">
        <el-button @click="showAddressModal = false">取消</el-button>
        <el-button type="primary" @click="goToAddressManager">去管理地址</el-button>
      </div>
    </el-dialog>

    <!-- 可爱装饰 -->
    <div class="decorations">
      <span class="floating-emoji">💝</span>
      <span class="floating-emoji" style="animation-delay: 1s">🎁</span>
      <span class="floating-emoji" style="animation-delay: 2s">✨</span>
    </div>
  </div>
</template>

<script setup>import { ref, computed, reactive } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { getCartList, clearCart } from '@/api/cart';
import { getAddressList } from '@/api/address';
import { createOrder } from '@/api/order';
const router = useRouter();
const cartItems = ref([]);
const addressList = ref([]);
const selectedAddress = ref(null);
const showAddressModal = ref(false);
const remark = ref('');
const selectedPayment = ref(1);
const deliveryFee = ref(2.00);
const discount = ref(0.00);
const paymentMethods = [
 { id: 1, name: '微信支付', emoji: '💚' },
 { id: 2, name: '支付宝', emoji: '💙' },
 { id: 3, name: '余额支付', emoji: '💰' }
];
const subtotal = computed(() => {
 return cartItems.value.reduce((sum, item) => sum + (item.price * item.quantity), 0);
});
const totalAmount = computed(() => {
 return subtotal.value + deliveryFee.value - discount.value;
});
const loadCart = async () => {
 try {
 const res = await getCartList();
 cartItems.value = res.data || [];
 }
 catch (error) {
 ElMessage.error('获取购物车失败');
 }
};
const loadAddresses = async () => {
 try {
 const res = await getAddressList();
 addressList.value = res.data || [];
 // 默认选择默认地址或第一个地址
 selectedAddress.value = addressList.value.find(a => a.isDefault) || addressList.value[0] || null;
 }
 catch (error) {
 ElMessage.error('获取地址失败');
 }
};
const selectAddress = (address) => {
 selectedAddress.value = address;
 showAddressModal.value = false;
};
const goToAddressManager = () => {
 showAddressModal.value = false;
 router.push('/address');
};
const submitOrder = async () => {
 if (!selectedAddress.value) {
 ElMessage.warning('请选择收货地址');
 return;
 }
 if (cartItems.value.length === 0) {
 ElMessage.warning('购物车为空');
 return;
 }
 const orderData = {
 addressId: selectedAddress.value.id,
 items: cartItems.value.map(item => ({
 dishId: item.dishId,
 quantity: item.quantity
 })),
 remark: remark.value,
 payType: selectedPayment.value,
 totalAmount: totalAmount.value,
 deliveryFee: deliveryFee.value,
 discountAmount: discount.value
 };
 try {
 const res = await createOrder(orderData);
 await clearCart();
 ElMessage.success('订单提交成功');
 setTimeout(() => {
 router.push('/order');
 }, 1500);
 }
 catch (error) {
 ElMessage.error('提交订单失败');
 }
};
loadCart();
loadAddresses();
</script>

<style scoped>
.checkout {
  min-height: 100%;
  padding: 20px;
  padding-bottom: 120px;
  position: relative;
}

.page-header {
  margin-bottom: 30px;
}

.page-title {
  font-size: 28px;
  color: #ff6b9d;
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 0;
}

.title-emoji {
  font-size: 32px;
}

.address-card, .goods-card, .remark-card, .payment-card, .amount-card {
  border-radius: 20px;
  border: 2px solid #ffe4ec;
  margin-bottom: 20px;
  padding: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
}

.header-emoji {
  font-size: 22px;
}

.header-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.change-address {
  margin-left: auto;
  color: #ff6b9d;
}

.address-info {
  padding: 15px;
  background: #fff5f8;
  border-radius: 15px;
}

.address-user {
  display: flex;
  gap: 15px;
  margin-bottom: 10px;
}

.user-name {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.user-phone {
  font-size: 16px;
  color: #666;
}

.address-detail {
  color: #555;
  line-height: 1.5;
}

.no-address {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px;
  gap: 15px;
}

.no-address-emoji {
  font-size: 48px;
}

.goods-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.goods-item {
  display: flex;
  gap: 15px;
  padding: 15px;
  background: #fff5f8;
  border-radius: 15px;
}

.goods-image {
  width: 80px;
  height: 80px;
  border-radius: 10px;
  object-fit: cover;
}

.goods-info {
  flex: 1;
}

.goods-name {
  display: block;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.goods-desc {
  display: block;
  color: #999;
  font-size: 14px;
}

.goods-price {
  text-align: right;
}

.price {
  display: block;
  font-weight: bold;
  color: #ff6b9d;
}

.quantity {
  display: block;
  color: #999;
  font-size: 14px;
}

.remark-input {
  border-radius: 15px;
  border: 2px solid #ffe4ec;
}

.payment-options {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.payment-option {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #fff5f8;
  border-radius: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.payment-option:hover {
  background: #ffe4ec;
}

.payment-option.selected {
  border-color: #ff6b9d;
  background: #fff0f5;
}

.payment-emoji {
  font-size: 28px;
}

.payment-name {
  flex: 1;
  font-size: 16px;
  color: #333;
}

.amount-row {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
}

.amount-label {
  color: #666;
}

.amount-value {
  font-weight: bold;
  color: #333;
}

.amount-row.discount .amount-value {
  color: #ff6b9d;
}

.amount-row.total {
  margin-top: 10px;
  padding-top: 15px;
  border-top: 2px dashed #ffe4ec;
}

.amount-row.total .amount-label {
  font-size: 18px;
  font-weight: bold;
}

.amount-row.total .amount-value {
  font-size: 24px;
  color: #ff6b9d;
}

.submit-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 15px 30px;
  background: white;
  box-shadow: 0 -5px 20px rgba(0, 0, 0, 0.05);
}

.submit-info {
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.total-label {
  color: #666;
}

.total-amount {
  font-size: 28px;
  font-weight: bold;
  color: #ff6b9d;
}

.submit-btn {
  background: linear-gradient(135deg, #ff9ec4 0%, #ff6b9d 100%);
  border-radius: 30px;
  padding: 15px 40px;
  font-size: 18px;
  font-weight: bold;
  border: none;
  display: flex;
  align-items: center;
  gap: 10px;
}

.submit-emoji {
  font-size: 20px;
}

.cute-dialog {
  border-radius: 20px;
}

.address-list {
  max-height: 400px;
  overflow-y: auto;
}

.address-option {
  padding: 15px;
  margin-bottom: 15px;
  border: 2px solid #ffe4ec;
  border-radius: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
}

.address-option:hover {
  border-color: #ff9ec4;
}

.address-option.selected {
  border-color: #ff6b9d;
  background: #fff0f5;
}

.default-tag {
  position: absolute;
  top: 10px;
  right: 10px;
  background: linear-gradient(135deg, #ffd93d 0%, #ff9500 100%);
  color: white;
  padding: 3px 10px;
  border-radius: 10px;
  font-size: 12px;
}

.option-user {
  font-weight: bold;
  color: #333;
  margin-bottom: 8px;
}

.option-detail {
  color: #666;
  font-size: 14px;
  line-height: 1.5;
}

.decorations {
  position: fixed;
  top: 0;
  right: 0;
  pointer-events: none;
  z-index: 100;
}

.floating-emoji {
  position: absolute;
  font-size: 32px;
  animation: float 4s ease-in-out infinite;
}

.floating-emoji:nth-child(1) {
  top: 18%;
  right: 8%;
}

.floating-emoji:nth-child(2) {
  top: 45%;
  right: 5%;
}

.floating-emoji:nth-child(3) {
  top: 70%;
  right: 10%;
}

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-15px) rotate(10deg); }
}
</style>