<template>
  <div class="merchant-register">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">
        <span class="title-emoji">🏪</span>
        商家入驻
      </h1>
      <p class="page-desc">开启您的校园餐饮创业之旅！</p>
    </div>

    <!-- 入驻表单 -->
    <el-card class="register-card">
      <el-form :model="formData" label-width="120px" class="register-form">
        <div class="form-section">
          <h3 class="section-title">
            <span class="section-emoji">👤</span>
            账户信息
          </h3>
          
          <el-form-item label="用户名">
            <el-input v-model="formData.username" placeholder="请输入用户名" />
          </el-form-item>
          
          <el-form-item label="密码">
            <el-input v-model="formData.password" type="password" placeholder="请输入密码" />
          </el-form-item>
          
          <el-form-item label="确认密码">
            <el-input v-model="formData.confirmPassword" type="password" placeholder="请确认密码" />
          </el-form-item>
          
          <el-form-item label="联系电话">
            <el-input v-model="formData.phone" placeholder="请输入联系电话" />
          </el-form-item>
        </div>

        <div class="form-section">
          <h3 class="section-title">
            <span class="section-emoji">🏠</span>
            店铺信息
          </h3>
          
          <el-form-item label="店铺名称">
            <el-input v-model="formData.shopName" placeholder="请输入店铺名称" />
          </el-form-item>
          
          <el-form-item label="法人姓名">
            <el-input v-model="formData.merchantName" placeholder="请输入法人姓名" />
          </el-form-item>
          
          <el-form-item label="店铺分类">
            <el-select v-model="formData.category" placeholder="请选择店铺分类">
              <el-option label="快餐便当" value="fast_food" />
              <el-option label="火锅" value="hot_pot" />
              <el-option label="烧烤" value="barbecue" />
              <el-option label="甜品饮品" value="dessert" />
              <el-option label="西餐" value="western" />
              <el-option label="日韩料理" value="japanese_korean" />
              <el-option label="川菜" value="sichuan" />
              <el-option label="粤菜" value="cantonese" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="店铺地址">
            <el-input v-model="formData.address" placeholder="请输入店铺详细地址" />
          </el-form-item>
          
          <el-form-item label="店铺描述">
            <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请简要描述您的店铺特色" />
          </el-form-item>
        </div>

        <div class="form-section">
          <h3 class="section-title">
            <span class="section-emoji">📜</span>
            资质认证
          </h3>
          
          <el-form-item label="营业执照号">
            <el-input v-model="formData.licenseNo" placeholder="请输入营业执照号" />
          </el-form-item>
          
          <el-form-item label="营业执照照片">
            <el-upload
              class="license-uploader"
              action="/api/upload"
              :show-file-list="false"
              :on-success="handleLicenseUpload"
            >
              <img v-if="formData.licenseImage" :src="formData.licenseImage" class="license-image" />
              <i v-else class="el-icon-plus license-uploader-icon"></i>
            </el-upload>
          </el-form-item>
        </div>

        <div class="agreement-section">
          <el-checkbox v-model="agreed">
            我已阅读并同意
            <a href="#" class="agreement-link">《商家入驻协议》</a>
            和
            <a href="#" class="agreement-link">《平台规则》</a>
          </el-checkbox>
        </div>

        <div class="submit-section">
          <el-button type="primary" @click="submitRegister" class="submit-btn">
            <span class="submit-emoji">✨</span>
            提交入驻申请
          </el-button>
        </div>
      </el-form>
    </el-card>

    <!-- 可爱装饰 -->
    <div class="decorations">
      <span class="floating-emoji">🍔</span>
      <span class="floating-emoji" style="animation-delay: 1s">🍕</span>
      <span class="floating-emoji" style="animation-delay: 2s">🍟</span>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { merchantRegister } from '@/api/user';

const router = useRouter();
const formData = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  phone: '',
  shopName: '',
  merchantName: '',
  category: '',
  address: '',
  description: '',
  licenseNo: '',
  licenseImage: ''
});
const agreed = ref(false);

const handleLicenseUpload = (response) => {
  formData.licenseImage = response.data;
};

const submitRegister = async () => {
  if (!formData.username || !formData.password || !formData.shopName || !formData.merchantName) {
    ElMessage.warning('请填写必填项');
    return;
  }
  
  if (formData.password !== formData.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致');
    return;
  }
  
  if (!agreed.value) {
    ElMessage.warning('请同意入驻协议');
    return;
  }

  try {
    await merchantRegister(formData);
    ElMessage.success('入驻申请提交成功，等待审核');
    setTimeout(() => {
      router.push('/login');
    }, 2000);
  } catch (error) {
    ElMessage.error('注册失败');
  }
};
</script>

<style scoped>
.merchant-register {
  min-height: 100%;
  padding: 20px;
  position: relative;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
}

.page-title {
  font-size: 32px;
  color: #ff6b9d;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 15px;
  margin: 0 0 10px 0;
}

.title-emoji {
  font-size: 40px;
}

.page-desc {
  font-size: 16px;
  color: #999;
  margin: 0;
}

.register-card {
  border-radius: 25px;
  border: 2px solid #ffe4ec;
  padding: 30px;
  max-width: 700px;
  margin: 0 auto;
}

.register-form {
  padding: 20px 0;
}

.form-section {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px dashed #ffe4ec;
}

.section-title {
  font-size: 18px;
  color: #ff6b9d;
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0 0 20px 0;
}

.section-emoji {
  font-size: 22px;
}

.license-uploader {
  border: 2px dashed #ffe4ec;
  border-radius: 15px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.license-uploader:hover {
  border-color: #ff9ec4;
}

.license-uploader-icon {
  font-size: 36px;
  color: #ff9ec4;
}

.license-image {
  width: 100%;
  height: 180px;
  display: block;
  object-fit: cover;
}

.agreement-section {
  margin-bottom: 25px;
}

.agreement-link {
  color: #ff6b9d;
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
  font-size: 40px;
  animation: float 4s ease-in-out infinite;
}

.floating-emoji:nth-child(1) {
  top: 15%;
  right: 8%;
}

.floating-emoji:nth-child(2) {
  top: 40%;
  right: 5%;
}

.floating-emoji:nth-child(3) {
  top: 65%;
  right: 10%;
}

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(15deg); }
}
</style>