<template>
  <div class="login-container">
    <!-- 可爱装饰 -->
    <div class="decorations">
      <div class="decoration decoration-1">🌸</div>
      <div class="decoration decoration-2">🌈</div>
      <div class="decoration decoration-3">⭐</div>
      <div class="decoration decoration-4">🎀</div>
      <div class="decoration decoration-5">🐰</div>
      <div class="decoration decoration-6">🍬</div>
      <div class="decoration decoration-7">💫</div>
      <div class="decoration decoration-8">✨</div>
    </div>
    
    <el-card class="login-card">
      <template #header>
        <div class="header-content">
          <span class="logo-emoji">🍱</span>
          <h2>校园外卖系统</h2>
          <span class="subtitle">美味送到你身边~</span>
        </div>
      </template>
      <el-form :model="loginForm" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入用户名" class="cute-input">
            <template #prefix><span class="emoji-icon">👤</span></template>
          </el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" show-password class="cute-input">
            <template #prefix><span class="emoji-icon">🔑</span></template>
          </el-input>
        </el-form-item>
        <el-form-item label="用户类型" prop="userType">
          <el-select v-model="loginForm.userType" placeholder="请选择用户类型" class="cute-select">
            <el-option label="🎒 学生" :value="1" />
            <el-option label="🍳 商家" :value="2" />
            <el-option label="🛵 骑手" :value="3" />
            <el-option label="👑 管理员" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" :loading="loading" style="width: 100%">
            <span>登录</span>
            <span class="btn-emoji">🚀</span>
          </el-button>
        </el-form-item>
        <el-form-item class="register-link">
          <el-button text @click="$router.push('/register')">
            <span class="link-emoji">🎁</span>
            还没有账号？去注册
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
import { login } from '@/api/user'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: '',
  userType: 1
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  userType: [{ required: true, message: '请选择用户类型', trigger: 'change' }]
}

const handleLogin = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    const res = await login(loginForm)
    userStore.setToken(res.data.token)
    userStore.setUserInfo(res.data.user)
    ElMessage.success('登录成功！🎉')
    router.push('/home')
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #ffd6e6 0%, #ff9ec4 30%, #ff6b9d 70%, #c9b1ff 100%);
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

.decoration-1 { top: 10%; left: 10%; animation-delay: 0s; }
.decoration-2 { top: 20%; right: 15%; animation-delay: 0.5s; }
.decoration-3 { top: 60%; left: 20%; animation-delay: 1s; }
.decoration-4 { top: 80%; right: 25%; animation-delay: 1.5s; }
.decoration-5 { top: 30%; left: 85%; animation-delay: 2s; }
.decoration-6 { top: 70%; left: 5%; animation-delay: 2.5s; }
.decoration-7 { top: 5%; right: 5%; animation-delay: 3s; }
.decoration-8 { top: 90%; left: 50%; animation-delay: 3.5s; }

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(10deg); }
}

.login-card {
  width: 420px;
  background: rgba(255, 255, 255, 0.95) !important;
  backdrop-filter: blur(10px);
  border-radius: 30px !important;
  padding: 30px;
  box-shadow: 0 20px 60px rgba(255, 107, 157, 0.3) !important;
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
  color: #ff6b9d;
  margin: 0;
  font-size: 28px;
  font-weight: bold;
  text-shadow: 2px 2px 4px rgba(255, 107, 157, 0.3);
}

.subtitle {
  display: block;
  font-size: 14px;
  color: #ff9ec4;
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
}

.btn-emoji {
  font-size: 18px;
}

.register-link {
  text-align: center;
}

.register-link .el-button {
  color: #ff6b9d !important;
  font-weight: bold;
  font-size: 14px;
}

.link-emoji {
  margin-right: 5px;
}
</style>