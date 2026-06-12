<template>
  <div id="app">
    <ParticleBackground />
    <router-view />
  </div>
</template>

<script setup>
import ParticleBackground from './components/ParticleBackground.vue'
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

#app {
  font-family: 'Comic Sans MS', 'Chalkboard', 'Marker Felt', '微软雅黑', 'PingFang SC', sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #ff6b9d;
  min-height: 100vh;
}

body {
  min-height: 100vh;
  background: linear-gradient(135deg, #fff5f8 0%, #ffe4ec 50%, #fff0f5 100%);
}

/* 可爱风格滚动条 */
::-webkit-scrollbar {
  width: 12px;
  height: 12px;
}

::-webkit-scrollbar-track {
  background: #ffe4ec;
  border-radius: 20px;
}

::-webkit-scrollbar-thumb {
  background: linear-gradient(180deg, #ff9ec4, #ff6b9d);
  border-radius: 20px;
  border: 3px solid #ffe4ec;
}

::-webkit-scrollbar-thumb:hover {
  background: linear-gradient(180deg, #ff7bae, #ff5a8d);
}

/* 可爱风格按钮 */
.el-button--primary {
  background: linear-gradient(135deg, #ff9ec4 0%, #ff6b9d 100%) !important;
  border: none !important;
  border-radius: 20px !important;
  box-shadow: 0 4px 15px rgba(255, 107, 157, 0.4) !important;
  transition: all 0.3s ease !important;
}

.el-button--primary:hover {
  transform: translateY(-2px) !important;
  box-shadow: 0 6px 20px rgba(255, 107, 157, 0.6) !important;
}

.el-button--success {
  background: linear-gradient(135deg, #a8e6cf 0%, #56ab2f 100%) !important;
  border: none !important;
  border-radius: 20px !important;
  box-shadow: 0 4px 15px rgba(86, 171, 47, 0.4) !important;
}

.el-button--danger {
  background: linear-gradient(135deg, #ffb3ba 0%, #ff6b6b 100%) !important;
  border: none !important;
  border-radius: 20px !important;
  box-shadow: 0 4px 15px rgba(255, 107, 107, 0.4) !important;
}

/* 可爱风格卡片 */
.el-card {
  border-radius: 20px !important;
  box-shadow: 0 8px 30px rgba(255, 107, 157, 0.15) !important;
  border: none !important;
  overflow: hidden !important;
}

.el-card__header {
  background: linear-gradient(135deg, #fff5f8 0%, #ffe4ec 100%) !important;
  border-bottom: 2px solid #ffd6e6 !important;
}

/* 可爱风格输入框 */
.el-input__wrapper {
  border-radius: 20px !important;
  border: 2px solid #ffd6e6 !important;
  transition: all 0.3s ease !important;
}

.el-input__wrapper:focus-within {
  border-color: #ff9ec4 !important;
  box-shadow: 0 0 15px rgba(255, 158, 196, 0.4) !important;
}

/* 可爱风格选择器 */
.el-select .el-input__wrapper {
  border-radius: 20px !important;
}

/* 可爱风格表单标签 */
.el-form-item__label {
  color: #ff6b9d !important;
  font-weight: bold !important;
}

/* 可爱风格菜单 */
.el-menu {
  background: linear-gradient(180deg, #fff5f8 0%, #ffe4ec 100%) !important;
  border-radius: 20px !important;
}

.el-menu-item {
  border-radius: 15px !important;
  margin: 5px 10px !important;
  color: #ff6b9d !important;
}

.el-menu-item.is-active {
  background: linear-gradient(135deg, #ff9ec4 0%, #ff6b9d 100%) !important;
  color: white !important;
}

.el-menu-item:hover {
  background: #ffd6e6 !important;
}
</style>