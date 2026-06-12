<template>
  <div class="register-container">
    <!-- 可爱装饰 -->
    <div class="decorations">
      <div class="decoration decoration-1">🎈</div>
      <div class="decoration decoration-2">💝</div>
      <div class="decoration decoration-3">🍭</div>
      <div class="decoration decoration-4">🦄</div>
      <div class="decoration decoration-5">⭐</div>
      <div class="decoration decoration-6">🎀</div>
      <div class="decoration decoration-7">🌸</div>
      <div class="decoration decoration-8">🌈</div>
    </div>
    
    <el-card class="register-card">
      <template #header>
        <div class="header-content">
          <span class="logo-emoji">🎁</span>
          <h2>用户注册</h2>
          <span class="subtitle">加入我们的大家庭~</span>
        </div>
      </template>
      <el-form :model="registerForm" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="registerForm.username" placeholder="请输入用户名" class="cute-input">
            <template #prefix><span class="emoji-icon">👤</span></template>
          </el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" show-password class="cute-input">
            <template #prefix><span class="emoji-icon">🔑</span></template>
          </el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="registerForm.confirmPassword" type="password" placeholder="请确认密码" show-password class="cute-input">
            <template #prefix><span class="emoji-icon">🔐</span></template>
          </el-input>
        </el-form-item>
        <el-form-item label="用户类型" prop="userType">
          <el-select v-model="registerForm.userType" placeholder="请选择用户类型" class="cute-select">
            <el-option label="🎒 学生" :value="1" />
            <el-option label="🍳 商家" :value="2" />
            <el-option label="🛵 骑手" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="registerForm.phone" placeholder="请输入手机号" maxlength="11" class="cute-input">
            <template #prefix><span class="emoji-icon">📱</span></template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleRegister" :loading="loading" style="width: 100%">
            <span>注册</span>
            <span class="btn-emoji">💖</span>
          </el-button>
        </el-form-item>
        <el-form-item class="login-link">
          <el-button text @click="$router.push('/login')">
            <span class="link-emoji">✨</span>
            已有账号？去登录
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '@/api/user'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  userType: 1,
  phone: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const validatePhone = (rule, value, callback) => {
  const phoneReg = /^1[3-9]\d{9}$/
  if (!value) {
    callback(new Error('请输入手机号'))
  } else if (!phoneReg.test(value)) {
    callback(new Error('手机号格式不正确'))
  } else {
    callback()
  }
}

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '密码至少6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请确认密码', trigger: 'blur' }, { validator: validateConfirmPassword, trigger: 'blur' }],
  userType: [{ required: true, message: '请选择用户类型', trigger: 'change' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }, { validator: validatePhone, trigger: 'blur' }]
}

const handleRegister = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    await register(registerForm)
    ElMessage.success('注册成功！🎉')
    router.push('/login')
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #c9b1ff 0%, #a855f7 30%, #ff6b9d 70%, #ffd6e6 100%);
  position: relative;
  overflow: hidden;
}

.decorations {
  position: absolute;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.decoration {
  position: absolute;
  font-size: 32px;
  animation: float 4s ease-in-out infinite;
}

.decoration-1 { top: 15%; left: 5%; animation-delay: 0s; }
.decoration-2 { top: 35%; right: 10%; animation-delay: 0.6s; }
.decoration-3 { top: 55%; left: 15%; animation-delay: 1.2s; }
.decoration-4 { top: 75%; right: 20%; animation-delay: 1.8s; }
.decoration-5 { top: 25%; left: 80%; animation-delay: 2.4s; }
.decoration-6 { top: 45%; left: 5%; animation-delay: 3s; }
.decoration-7 { top: 65%; right: 5%; animation-delay: 3.6s; }
.decoration-8 { top: 85%; left: 40%; animation-delay: 0.3s; }

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(10deg); }
}

.register-card {
  width: 420px;
  background: rgba(255, 255, 255, 0.95) !important;
  backdrop-filter: blur(10px);
  border-radius: 30px !important;
  padding: 30px;
  box-shadow: 0 20px 60px rgba(168, 85, 247, 0.3) !important;
  animation: bounceIn 0.6s ease-out;
}

@keyframes bounceIn {
  0% { transform: scale(0.8); opacity: 0; }
  50% { transform: scale(1.05); }
  100% { transform: scale(1); opacity: 1; }
}

.header-content {
  text-align: center;
}

.logo-emoji {
  font-size: 48px;
  display: block;
  margin-bottom: 10px;
  animation: bounce 2s ease-in-out infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.header-content h2 {
  color: #a855f7;
  margin: 0;
  font-size: 28px;
  font-weight: bold;
  text-shadow: 2px 2px 4px rgba(168, 85, 247, 0.3);
}

.subtitle {
  display: block;
  font-size: 14px;
  color: #c9b1ff;
  margin-top: 5px;
}

.emoji-icon {
  font-size: 18px;
}

.cute-input .el-input__wrapper {
  border-radius: 25px !important;
  padding: 12px 20px !important;
}

.cute-select .el-input__wrapper {
  border-radius: 25px !important;
  padding: 12px 20px !important;
}

.el-button--primary {
  padding: 14px !important;
  font-size: 16px !important;
  font-weight: bold !important;
  display: flex !important;
  justify-content: center !important;
  align-items: center !important;
  gap: 8px !important;
  background: linear-gradient(135deg, #a855f7 0%, #ff6b9d 100%) !important;
}

.btn-emoji {
  font-size: 18px;
}

.login-link {
  text-align: center;
}

.login-link .el-button {
  color: #a855f7 !important;
  font-weight: bold;
  font-size: 14px;
}

.link-emoji {
  margin-right: 5px;
}
</style>