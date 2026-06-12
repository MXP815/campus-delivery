<template>
  <div class="rider-register">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">
        <span class="title-emoji">🛵</span>
        骑手注册
      </h1>
      <p class="page-desc">加入我们，成为校园骑手！</p>
    </div>

    <!-- 注册表单 -->
    <el-card class="register-card">
      <el-form :model="formData" label-width="100px" class="register-form">
        <div class="form-section">
          <h3 class="section-title">
            <span class="section-emoji">👤</span>
            基本信息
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
          
          <el-form-item label="真实姓名">
            <el-input v-model="formData.riderName" placeholder="请输入真实姓名" />
          </el-form-item>
          
          <el-form-item label="联系电话">
            <el-input v-model="formData.phone" placeholder="请输入联系电话" />
          </el-form-item>
        </div>

        <div class="form-section">
          <h3 class="section-title">
            <span class="section-emoji">🆔</span>
            身份信息
          </h3>
          
          <el-form-item label="身份证号">
            <el-input v-model="formData.idCardNo" placeholder="请输入身份证号" />
          </el-form-item>
          
          <el-form-item label="身份证照片">
            <el-upload
              class="avatar-uploader"
              action="/api/upload"
              :show-file-list="false"
              :on-success="handleIdCardUpload"
            >
              <img v-if="formData.idCardImage" :src="formData.idCardImage" class="avatar" />
              <i v-else class="el-icon-plus avatar-uploader-icon"></i>
            </el-upload>
          </el-form-item>
        </div>

        <div class="form-section">
          <h3 class="section-title">
            <span class="section-emoji">🚲</span>
            车辆信息
          </h3>
          
          <el-form-item label="车辆类型">
            <el-select v-model="formData.vehicleType" placeholder="请选择车辆类型">
              <el-option label="电动车" value="electric" />
              <el-option label="自行车" value="bike" />
              <el-option label="摩托车" value="motorcycle" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="车牌号/编号">
            <el-input v-model="formData.vehicleNo" placeholder="请输入车牌号或车辆编号" />
          </el-form-item>
        </div>

        <div class="form-section">
          <h3 class="section-title">
            <span class="section-emoji">📍</span>
            服务区域
          </h3>
          
          <el-form-item label="服务校区">
            <el-select v-model="formData.campus" placeholder="请选择服务校区">
              <el-option label="东校区" value="east" />
              <el-option label="西校区" value="west" />
              <el-option label="南校区" value="south" />
              <el-option label="北校区" value="north" />
            </el-select>
          </el-form-item>
        </div>

        <div class="agreement-section">
          <el-checkbox v-model="agreed">
            我已阅读并同意
            <a href="#" class="agreement-link">《骑手服务协议》</a>
            和
            <a href="#" class="agreement-link">《隐私政策》</a>
          </el-checkbox>
        </div>

        <div class="submit-section">
          <el-button type="primary" @click="submitRegister" class="submit-btn">
            <span class="submit-emoji">🚀</span>
            提交申请
          </el-button>
        </div>
      </el-form>
    </el-card>

    <!-- 可爱装饰 -->
    <div class="decorations">
      <span class="floating-emoji">🌟</span>
      <span class="floating-emoji" style="animation-delay: 1s">💨</span>
      <span class="floating-emoji" style="animation-delay: 2s">⚡</span>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { riderRegister } from '@/api/user';

const router = useRouter();
const formData = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  riderName: '',
  phone: '',
  idCardNo: '',
  idCardImage: '',
  vehicleType: '',
  vehicleNo: '',
  campus: ''
});
const agreed = ref(false);

const handleIdCardUpload = (response) => {
  formData.idCardImage = response.data;
};

const submitRegister = async () => {
  if (!formData.username || !formData.password || !formData.riderName || !formData.phone) {
    ElMessage.warning('请填写必填项');
    return;
  }
  
  if (formData.password !== formData.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致');
    return;
  }
  
  if (!agreed.value) {
    ElMessage.warning('请同意服务协议');
    return;
  }

  try {
    await riderRegister(formData);
    ElMessage.success('申请提交成功，等待审核');
    setTimeout(() => {
      router.push('/login');
    }, 2000);
  } catch (error) {
    ElMessage.error('注册失败');
  }
};
</script>

<style scoped>
.rider-register {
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
  max-width: 600px;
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

.avatar-uploader {
  border: 2px dashed #ffe4ec;
  border-radius: 15px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.avatar-uploader:hover {
  border-color: #ff9ec4;
}

.avatar-uploader-icon {
  font-size: 36px;
  color: #ff9ec4;
}

.avatar {
  width: 100%;
  height: 150px;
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