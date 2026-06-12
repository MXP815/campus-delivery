<template>
  <div class="order-review">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">
        <span class="title-emoji">⭐</span>
        订单评价
      </h1>
    </div>

    <!-- 订单信息 -->
    <el-card class="order-card">
      <div class="order-info">
        <div class="order-header">
          <span class="order-no">订单号: {{ orderInfo.orderNo }}</span>
          <span class="order-date">{{ orderInfo.createTime }}</span>
        </div>
        <div class="order-merchant">
          <span class="merchant-emoji">🏪</span>
          <span>{{ orderInfo.merchantName }}</span>
        </div>
      </div>
    </el-card>

    <!-- 评价表单 -->
    <el-card class="review-card">
      <h3 class="review-title">
        <span class="review-emoji">💬</span>
        评价商家
      </h3>
      
      <!-- 商家评分 -->
      <div class="rating-section">
        <label class="rating-label">商家评分</label>
        <div class="star-rating">
          <span 
            v-for="star in 5" 
            :key="star" 
            :class="['star', { 'active': star <= merchantRating }]"
            @click="merchantRating = star"
          >
            ⭐
          </span>
        </div>
      </div>

      <!-- 骑手评分 -->
      <div class="rating-section" v-if="orderInfo.riderName">
        <label class="rating-label">骑手评分</label>
        <div class="star-rating">
          <span 
            v-for="star in 5" 
            :key="star" 
            :class="['star', { 'active': star <= riderRating }]"
            @click="riderRating = star"
          >
            ⭐
          </span>
        </div>
      </div>

      <!-- 评价内容 -->
      <div class="comment-section">
        <label class="comment-label">评价内容</label>
        <el-input 
          v-model="comment" 
          type="textarea" 
          :rows="4" 
          placeholder="分享您的用餐体验..."
          class="comment-input"
        />
      </div>

      <!-- 菜品评价 -->
      <div class="dish-review-section">
        <h4 class="dish-review-title">
          <span class="dish-emoji">🍽️</span>
          菜品评价
        </h4>
        <div class="dish-list">
          <div v-for="item in orderItems" :key="item.id" class="dish-item">
            <img :src="item.image" :alt="item.name" class="dish-image" />
            <div class="dish-info">
              <span class="dish-name">{{ item.name }}</span>
              <span class="dish-price">¥{{ item.price }}</span>
            </div>
            <div class="dish-rating">
              <span 
                v-for="star in 5" 
                :key="star" 
                :class="['small-star', { 'active': star <= (item.rating || 5) }]"
                @click="item.rating = star"
              >
                ⭐
              </span>
            </div>
          </div>
        </div>
      </div>

      <!-- 提交按钮 -->
      <div class="submit-section">
        <el-button type="primary" @click="submitReview" class="submit-btn">
          <span class="submit-emoji">✓</span>
          提交评价
        </el-button>
      </div>
    </el-card>

    <!-- 可爱装饰 -->
    <div class="decorations">
      <span class="floating-emoji">✨</span>
      <span class="floating-emoji" style="animation-delay: 1.5s">🌟</span>
      <span class="floating-emoji" style="animation-delay: 3s">💫</span>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue';
import { useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import { getOrderDetail, submitReview } from '@/api/order';

const route = useRoute();
const orderId = route.params.id;

const orderInfo = reactive({
  orderNo: '',
  createTime: '',
  merchantName: '',
  riderName: ''
});

const orderItems = ref([]);
const merchantRating = ref(5);
const riderRating = ref(5);
const comment = ref('');

const loadOrderDetail = async () => {
  try {
    const res = await getOrderDetail(orderId);
    const data = res.data;
    orderInfo.orderNo = data.orderNo;
    orderInfo.createTime = data.createdAt;
    orderInfo.merchantName = data.merchantName;
    orderInfo.riderName = data.riderName;
    
    orderItems.value = data.items.map(item => ({
      id: item.id,
      name: item.dishName,
      price: item.price,
      image: item.dishImage,
      rating: 5
    }));
  } catch (error) {
    ElMessage.error('获取订单信息失败');
  }
};

const submitReview = async () => {
  if (!comment.value.trim()) {
    ElMessage.warning('请输入评价内容');
    return;
  }

  const reviewData = {
    orderId,
    merchantRating: merchantRating.value,
    riderRating: riderRating.value,
    comment: comment.value,
    itemRatings: orderItems.value.map(item => ({
      dishId: item.id,
      rating: item.rating
    }))
  };

  try {
    await submitReview(reviewData);
    ElMessage.success('评价提交成功');
    setTimeout(() => {
      window.history.back();
    }, 1500);
  } catch (error) {
    ElMessage.error('提交失败');
  }
};

loadOrderDetail();
</script>

<style scoped>
.order-review {
  min-height: 100%;
  padding: 20px;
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

.order-card {
  border-radius: 20px;
  border: 2px solid #ffe4ec;
  margin-bottom: 20px;
}

.order-info {
  padding: 15px 0;
}

.order-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
}

.order-no {
  font-weight: bold;
  color: #333;
}

.order-date {
  color: #999;
  font-size: 14px;
}

.order-merchant {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  color: #666;
}

.merchant-emoji {
  font-size: 20px;
}

.review-card {
  border-radius: 20px;
  border: 2px solid #ffe4ec;
  padding: 30px;
}

.review-title {
  font-size: 20px;
  color: #ff6b9d;
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0 0 25px 0;
}

.review-emoji {
  font-size: 24px;
}

.rating-section {
  margin-bottom: 25px;
}

.rating-label {
  display: block;
  font-size: 16px;
  color: #666;
  margin-bottom: 12px;
}

.star-rating {
  display: flex;
  gap: 15px;
}

.star {
  font-size: 40px;
  cursor: pointer;
  transition: all 0.3s ease;
  opacity: 0.4;
}

.star.active {
  opacity: 1;
  transform: scale(1.1);
}

.star:hover {
  opacity: 0.8;
}

.comment-section {
  margin-bottom: 25px;
}

.comment-label {
  display: block;
  font-size: 16px;
  color: #666;
  margin-bottom: 12px;
}

.comment-input {
  border-radius: 15px;
  border: 2px solid #ffe4ec;
}

.dish-review-section {
  margin-bottom: 30px;
}

.dish-review-title {
  font-size: 18px;
  color: #ff6b9d;
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0 0 20px 0;
}

.dish-emoji {
  font-size: 22px;
}

.dish-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.dish-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #fff5f8;
  border-radius: 15px;
}

.dish-image {
  width: 60px;
  height: 60px;
  border-radius: 10px;
  object-fit: cover;
}

.dish-info {
  flex: 1;
}

.dish-name {
  display: block;
  font-weight: bold;
  color: #333;
}

.dish-price {
  display: block;
  color: #ff6b9d;
  font-size: 14px;
}

.dish-rating {
  display: flex;
  gap: 5px;
}

.small-star {
  font-size: 24px;
  cursor: pointer;
  opacity: 0.4;
  transition: all 0.3s ease;
}

.small-star.active {
  opacity: 1;
}

.submit-section {
  text-align: center;
}

.submit-btn {
  background: linear-gradient(135deg, #ff9ec4 0%, #ff6b9d 100%);
  border-radius: 30px;
  padding: 15px 50px;
  font-size: 18px;
  font-weight: bold;
  border: none;
  display: inline-flex;
  align-items: center;
  gap: 10px;
}

.submit-emoji {
  font-size: 20px;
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
  font-size: 36px;
  animation: float 4s ease-in-out infinite;
}

.floating-emoji:nth-child(1) {
  top: 20%;
  right: 10%;
}

.floating-emoji:nth-child(2) {
  top: 50%;
  right: 5%;
}

.floating-emoji:nth-child(3) {
  top: 75%;
  right: 12%;
}

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(15deg); }
}
</style>