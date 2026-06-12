<template>
  <div class="cart-container">
    <!-- 购物车头部 -->
    <el-card class="cart-header-card">
      <div class="cart-header">
        <span class="cart-icon">🛒</span>
        <h2>我的购物车</h2>
        <span class="cart-count">{{ cartItems.length }} 件商品</span>
      </div>
    </el-card>
    
    <!-- 购物车列表 -->
    <div v-if="cartItems.length > 0" class="cart-list">
      <el-card v-for="item in cartItems" :key="item.id" class="cart-item-card">
        <div class="cart-item">
          <div class="item-image">
            <span class="food-emoji">{{ getFoodEmoji(item.dishName) }}</span>
          </div>
          <div class="item-info">
            <h3>{{ item.dishName }}</h3>
            <p class="item-desc">{{ item.description }}</p>
            <div class="item-price">¥{{ item.price.toFixed(2) }}</div>
          </div>
          <div class="item-control">
            <el-button-group class="quantity-group">
              <el-button size="small" @click="decreaseQuantity(item)">-</el-button>
              <span class="quantity">{{ item.quantity }}</span>
              <el-button size="small" @click="increaseQuantity(item)">+</el-button>
            </el-button-group>
            <div class="item-total">¥{{ (item.price * item.quantity).toFixed(2) }}</div>
            <el-button size="small" type="danger" @click="removeItem(item)" class="remove-btn">
              <span>🗑️</span>
            </el-button>
          </div>
        </div>
      </el-card>
    </div>
    
    <!-- 空购物车 -->
    <div v-else class="empty-cart">
      <div class="empty-emoji">🛒</div>
      <h3>购物车空空如也~</h3>
      <p>快去选购美味的食物吧！</p>
      <el-button type="primary" @click="$router.push('/dish')" class="go-shopping-btn">
        <span>🍔</span> 去逛逛
      </el-button>
    </div>
    
    <!-- 结算区域 -->
    <div v-if="cartItems.length > 0" class="checkout-section">
      <el-card class="checkout-card">
        <div class="checkout-info">
          <div class="checkout-row">
            <span>商品总数:</span>
            <span>{{ totalQuantity }} 件</span>
          </div>
          <div class="checkout-row total-row">
            <span>合计:</span>
            <span class="total-price">¥{{ totalPrice.toFixed(2) }}</span>
          </div>
        </div>
        <el-button type="primary" @click="checkout" class="checkout-btn">
          <span>💳</span> 去结算
        </el-button>
      </el-card>
    </div>
    
    <!-- 可爱装饰 -->
    <div class="decorations">
      <div class="float-emoji float-1">🍟</div>
      <div class="float-emoji float-2">🍕</div>
      <div class="float-emoji float-3">🍩</div>
    </div>
  </div>
</template>

<script setup>import { ref, computed } from 'vue';
import { ElMessage } from 'element-plus';
import { getCartList, updateCartItem, removeCartItem, clearCart } from '@/api/cart';
const cartItems = ref([]);
const loadCart = async () => {
 try {
 const res = await getCartList();
 if (res.code === 200 && res.data) {
 cartItems.value = res.data;
 }
 }
 catch (error) {
 ElMessage.error('获取购物车失败');
 }
};
const totalQuantity = computed(() => {
 return cartItems.value.reduce((sum, item) => sum + item.quantity, 0);
});
const totalPrice = computed(() => {
 return cartItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0);
});
const increaseQuantity = async (item) => {
 item.quantity++;
 await updateCartItem(item.id, item.quantity);
};
const decreaseQuantity = async (item) => {
 if (item.quantity > 1) {
 item.quantity--;
 await updateCartItem(item.id, item.quantity);
 }
};
const removeItem = async (item) => {
 try {
 await removeCartItem(item.id);
 cartItems.value = cartItems.value.filter(i => i.id !== item.id);
 ElMessage.success('已移除');
 }
 catch (error) {
 ElMessage.error('移除失败');
 }
};
const checkout = async () => {
 try {
 // 创建订单逻辑
 ElMessage.success('订单创建成功！');
 await clearCart();
 cartItems.value = [];
 }
 catch (error) {
 ElMessage.error('结算失败');
 }
};
const getFoodEmoji = (name) => {
 const emojis = {
 '饭': '🍚', '面': '🍜', '菜': '🥗', '汤': '🍲',
 '肉': '🥩', '鸡': '🍗', '鱼': '🐟', '虾': '🦐',
 '蛋': '🥚', '饼': '🥞', '包': '🥟', '饺': '🥠',
 '粥': '🥣', '薯': '🍟', '汉堡': '🍔', '披萨': '🍕'
 };
 for (const [key, emoji] of Object.entries(emojis)) {
 if (name.includes(key)) {
 return emoji;
 }
 }
 return '🍽️';
};
loadCart();
</script>

<style scoped>
.cart-container {
  padding: 20px;
  min-height: 100vh;
  background: linear-gradient(135deg, #fff5f8 0%, #ffe4ec 50%, #f0f8ff 100%);
}

.cart-header-card {
  background: linear-gradient(135deg, #ff69b4, #ff85c0);
  border-radius: 20px;
  margin-bottom: 20px;
}

.cart-header {
  display: flex;
  align-items: center;
  color: white;
}

.cart-icon {
  font-size: 32px;
  margin-right: 15px;
}

.cart-header h2 {
  margin: 0;
  flex: 1;
}

.cart-count {
  background: rgba(255, 255, 255, 0.3);
  padding: 5px 15px;
  border-radius: 20px;
  font-size: 14px;
}

.cart-list {
  margin-bottom: 20px;
}

.cart-item-card {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 15px;
  margin-bottom: 15px;
  box-shadow: 0 4px 15px rgba(255, 182, 193, 0.2);
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 15px;
}

.item-image {
  width: 80px;
  height: 80px;
  border-radius: 15px;
  background: linear-gradient(135deg, #fff5f8, #ffe4ec);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
}

.food-emoji {
  font-size: 40px;
}

.item-info {
  flex: 1;
}

.item-info h3 {
  margin: 0 0 5px 0;
  color: #333;
}

.item-desc {
  margin: 0 0 10px 0;
  color: #999;
  font-size: 14px;
}

.item-price {
  color: #ff69b4;
  font-weight: bold;
  font-size: 18px;
}

.item-control {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
}

.quantity-group {
  display: flex;
  align-items: center;
  background: #f5f5f5;
  border-radius: 20px;
}

.quantity-group button {
  width: 35px;
  height: 35px;
  border-radius: 50%;
  padding: 0;
}

.quantity {
  min-width: 40px;
  text-align: center;
  font-weight: bold;
}

.item-total {
  color: #ff69b4;
  font-weight: bold;
  font-size: 18px;
}

.remove-btn {
  border-radius: 50%;
  width: 35px;
  height: 35px;
  padding: 0;
}

.empty-cart {
  text-align: center;
  padding: 80px 20px;
}

.empty-emoji {
  font-size: 80px;
  margin-bottom: 20px;
}

.empty-cart h3 {
  color: #333;
  margin: 0 0 10px 0;
}

.empty-cart p {
  color: #999;
  margin: 0 0 30px 0;
}

.go-shopping-btn {
  border-radius: 50px;
  padding: 12px 40px;
  background: linear-gradient(135deg, #ff69b4, #ff85c0);
  border: none;
  font-weight: bold;
}

.checkout-section {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20px;
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.1);
}

.checkout-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #fff5f8, #fff);
  border-radius: 20px;
}

.checkout-info {
  flex: 1;
}

.checkout-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 5px;
}

.total-row {
  font-weight: bold;
  font-size: 18px;
}

.total-price {
  color: #ff69b4;
  font-size: 24px;
}

.checkout-btn {
  border-radius: 50px;
  padding: 12px 40px;
  background: linear-gradient(135deg, #ff69b4, #ff85c0);
  border: none;
  font-weight: bold;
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
  font-size: 36px;
  animation: float 4s ease-in-out infinite;
}

.float-1 {
  top: 200px;
  right: 80px;
  animation-delay: 0s;
}

.float-2 {
  top: 350px;
  right: 150px;
  animation-delay: 1.5s;
}

.float-3 {
  top: 500px;
  right: 60px;
  animation-delay: 3s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-25px) rotate(15deg);
  }
}
</style>
