<template>
  <div class="merchant-settings-container">
    <div class="page-header">
      <h2 class="page-title">🎨 店铺设置</h2>
      <p class="page-subtitle">管理您店铺的基本信息</p>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="12">
        <!-- 店铺信息 -->
        <el-card class="settings-card">
          <template #header>
            <div class="card-header">
              <span class="card-icon">🏠</span>
              <span>店铺信息</span>
            </div>
          </template>
          
          <el-form :model="shopInfo" label-width="100px" class="settings-form">
            <el-form-item label="店铺名称">
              <el-input v-model="shopInfo.shopName" placeholder="请输入店铺名称" />
            </el-form-item>
            <el-form-item label="店铺图标">
              <el-select v-model="shopInfo.emoji" placeholder="选择店铺图标">
                <el-option label="🍔 汉堡店" value="🍔" />
                <el-option label="🍕 披萨店" value="🍕" />
                <el-option label="🍗 炸鸡店" value="🍗" />
                <el-option label="🍲 火锅店" value="🍲" />
                <el-option label="🍜 面馆" value="🍜" />
                <el-option label="🍣 寿司店" value="🍣" />
                <el-option label="🥤 饮品店" value="🥤" />
                <el-option label="🍰 甜品店" value="🍰" />
              </el-select>
            </el-form-item>
            <el-form-item label="店铺分类">
              <el-select v-model="shopInfo.category" placeholder="选择分类">
                <el-option label="快餐" value="快餐" />
                <el-option label="火锅" value="火锅" />
                <el-option label="烧烤" value="烧烤" />
                <el-option label="寿司" value="寿司" />
                <el-option label="面食" value="面食" />
                <el-option label="饮品" value="饮品" />
                <el-option label="甜点" value="甜点" />
              </el-select>
            </el-form-item>
            <el-form-item label="店铺描述">
              <el-input v-model="shopInfo.description" placeholder="请输入店铺描述" type="textarea" :rows="3" />
            </el-form-item>
            <el-form-item label="配送时间">
              <el-input v-model="shopInfo.deliveryTime" placeholder="如：20-30分钟" />
            </el-form-item>
            <el-form-item label="配送范围">
              <el-input v-model="shopInfo.deliveryRange" placeholder="如：3公里" />
            </el-form-item>
            <el-form-item label="配送费">
              <el-input v-model="shopInfo.deliveryFee" placeholder="配送费" type="number" />
            </el-form-item>
            <el-form-item label="起送价">
              <el-input v-model="shopInfo.minOrderAmount" placeholder="起送价格" type="number" />
            </el-form-item>
          </el-form>
        </el-card>
        
        <!-- 营业设置 -->
        <el-card class="settings-card">
          <template #header>
            <div class="card-header">
              <span class="card-icon">⏰</span>
              <span>营业时间</span>
            </div>
          </template>
          
          <div class="business-hours">
            <div v-for="(day, index) in businessDays" :key="index" class="day-item">
              <span class="day-name">{{ day.name }}</span>
              <el-switch v-model="day.enabled" active-color="#ff6b9d" />
              <div v-if="day.enabled" class="time-inputs">
                <el-time-picker v-model="day.startTime" format="HH:mm" placeholder="开始时间" />
                <span class="time-separator">-</span>
                <el-time-picker v-model="day.endTime" format="HH:mm" placeholder="结束时间" />
              </div>
              <span v-else class="closed-text">休息</span>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <!-- 联系信息 -->
        <el-card class="settings-card">
          <template #header>
            <div class="card-header">
              <span class="card-icon">📞</span>
              <span>联系信息</span>
            </div>
          </template>
          
          <el-form :model="contactInfo" label-width="100px" class="settings-form">
            <el-form-item label="联系人">
              <el-input v-model="contactInfo.contactName" placeholder="联系人姓名" />
            </el-form-item>
            <el-form-item label="联系电话">
              <el-input v-model="contactInfo.phone" placeholder="联系电话" />
            </el-form-item>
            <el-form-item label="店铺地址">
              <el-input v-model="contactInfo.address" placeholder="店铺详细地址" type="textarea" :rows="3" />
            </el-form-item>
          </el-form>
        </el-card>
        
        <!-- 服务设置 -->
        <el-card class="settings-card">
          <template #header>
            <div class="card-header">
              <span class="card-icon">✨</span>
              <span>服务设置</span>
            </div>
          </template>
          
          <div class="service-options">
            <div v-for="option in serviceOptions" :key="option.key" class="service-item">
              <div class="service-info">
                <span class="service-icon">{{ option.icon }}</span>
                <div>
                  <span class="service-name">{{ option.name }}</span>
                  <span class="service-desc">{{ option.description }}</span>
                </div>
              </div>
              <el-switch v-model="option.enabled" active-color="#ff6b9d" />
            </div>
          </div>
        </el-card>
        
        <!-- 操作按钮 -->
        <div class="action-buttons">
          <el-button type="primary" size="large" @click="saveSettings" class="save-btn">
            💾 保存设置
          </el-button>
          <el-button size="large" @click="resetSettings" class="reset-btn">
            🔄 重置
          </el-button>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getShopInfo, updateShopInfo } from '@/api/merchant'

// 默认设置值
const defaultShopInfo = {
  shopName: '',
  emoji: '🍔',
  category: '快餐',
  description: '',
  deliveryTime: '20-30分钟',
  deliveryRange: '3公里',
  deliveryFee: 5,
  minOrderAmount: 15
}

const defaultContactInfo = {
  contactName: '',
  phone: '',
  address: ''
}

const defaultBusinessDays = [
  { name: '周一', enabled: true, startTime: '09:00', endTime: '21:00' },
  { name: '周二', enabled: true, startTime: '09:00', endTime: '21:00' },
  { name: '周三', enabled: true, startTime: '09:00', endTime: '21:00' },
  { name: '周四', enabled: true, startTime: '09:00', endTime: '21:00' },
  { name: '周五', enabled: true, startTime: '09:00', endTime: '22:00' },
  { name: '周六', enabled: true, startTime: '09:00', endTime: '22:00' },
  { name: '周日', enabled: false, startTime: '', endTime: '' }
]

const defaultServiceOptions = [
  { key: 'takeout', name: '外卖服务', description: '支持外卖配送', icon: '🛵', enabled: true },
  { key: 'dinein', name: '堂食服务', description: '支持到店用餐', icon: '🍽️', enabled: true },
  { key: 'packaging', name: '环保包装', description: '使用环保材料包装', icon: '♻️', enabled: true },
  { key: 'coupon', name: '优惠券', description: '支持使用优惠券', icon: '🎫', enabled: true },
  { key: 'member', name: '会员系统', description: '支持会员积分', icon: '👑', enabled: true },
  { key: 'review', name: '评价系统', description: '支持用户评价', icon: '⭐', enabled: true }
]

// 当前设置值
const shopInfo = reactive({ ...defaultShopInfo })
const contactInfo = reactive({ ...defaultContactInfo })
const businessDays = ref(JSON.parse(JSON.stringify(defaultBusinessDays)))
const serviceOptions = ref(JSON.parse(JSON.stringify(defaultServiceOptions)))

// 保存原始数据用于重置
let originalShopInfo = {}
let originalContactInfo = {}
let originalBusinessDays = []
let originalServiceOptions = []

const saveSettings = async () => {
  try {
    const res = await updateShopInfo({
      shopName: shopInfo.shopName,
      address: contactInfo.address,
      category: shopInfo.category,
      description: shopInfo.description,
      avatar: shopInfo.emoji
    })
    if (res.code === 200) {
      ElMessage.success('设置保存成功！')
      // 更新原始数据
      saveOriginalData()
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败，请稍后重试')
  }
}

const resetSettings = () => {
  // 重置店铺信息
  Object.keys(originalShopInfo).forEach(key => {
    shopInfo[key] = originalShopInfo[key]
  })
  
  // 重置联系信息
  Object.keys(originalContactInfo).forEach(key => {
    contactInfo[key] = originalContactInfo[key]
  })
  
  // 重置营业时间
  businessDays.value = JSON.parse(JSON.stringify(originalBusinessDays))
  
  // 重置服务设置
  serviceOptions.value = JSON.parse(JSON.stringify(originalServiceOptions))
  
  ElMessage.info('已重置为初始设置')
}

const saveOriginalData = () => {
  originalShopInfo = { ...shopInfo }
  originalContactInfo = { ...contactInfo }
  originalBusinessDays = JSON.parse(JSON.stringify(businessDays.value))
  originalServiceOptions = JSON.parse(JSON.stringify(serviceOptions.value))
}

const loadShopInfo = async () => {
  try {
    const res = await getShopInfo()
    if (res.code === 200 && res.data) {
      const data = res.data
      shopInfo.shopName = data.shopName || '我的店铺'
      shopInfo.category = data.category || '快餐'
      shopInfo.description = data.description || '欢迎光临我的店铺'
      shopInfo.emoji = data.avatar || '🍔'
      contactInfo.address = data.address || ''
      contactInfo.contactName = data.merchantName || ''
    }
  } catch (error) {
    console.error('加载店铺信息失败:', error)
    ElMessage.error('加载店铺信息失败，使用默认设置')
  }
}

onMounted(() => {
  loadShopInfo().then(() => {
    saveOriginalData()
  })
})
</script>

<style scoped>
.merchant-settings-container {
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

.settings-card {
  margin-bottom: 20px;
  border-radius: 15px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #ff6b9d;
  font-weight: bold;
}

.card-icon {
  font-size: 20px;
}

.settings-form {
  padding: 10px;
}

.business-hours {
  padding: 10px;
}

.day-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f5f5f5;
}

.day-name {
  width: 60px;
  font-weight: bold;
}

.time-inputs {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
}

.time-separator {
  color: #999;
}

.closed-text {
  flex: 1;
  text-align: right;
  color: #999;
  font-style: italic;
}

.service-options {
  padding: 10px;
}

.service-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 0;
  border-bottom: 1px solid #f5f5f5;
}

.service-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.service-icon {
  font-size: 28px;
}

.service-name {
  display: block;
  font-weight: bold;
  margin-bottom: 3px;
}

.service-desc {
  display: block;
  font-size: 13px;
  color: #999;
}

.action-buttons {
  display: flex;
  gap: 15px;
}

.save-btn {
  flex: 1;
  border-radius: 20px;
  padding: 15px;
  font-size: 16px;
}

.reset-btn {
  flex: 1;
  border-radius: 20px;
  padding: 15px;
  font-size: 16px;
}
</style>