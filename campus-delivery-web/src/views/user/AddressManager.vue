<template>
  <div class="address-manager">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">
        <span class="title-emoji">📍</span>
        收货地址管理
      </h1>
      <el-button type="primary" @click="showAddModal = true" class="add-btn">
        <span class="btn-emoji">➕</span>
        添加新地址
      </el-button>
    </div>

    <!-- 地址列表 -->
    <div class="address-list">
      <div v-if="addressList.length === 0" class="empty-state">
        <span class="empty-emoji">📭</span>
        <p>还没有收货地址哦~</p>
        <el-button type="primary" @click="showAddModal = true">
          立即添加
        </el-button>
      </div>
      
      <div v-else class="address-grid">
        <el-card 
          v-for="address in addressList" 
          :key="address.id"
          :class="['address-card', { 'default-address': address.isDefault }]"
        >
          <div class="address-header">
            <div class="address-tag" v-if="address.isDefault">
              <span class="tag-emoji">⭐</span>
              默认地址
            </div>
            <div class="address-actions">
              <el-button icon="el-icon-edit" size="small" @click="editAddress(address)" class="action-btn"></el-button>
              <el-button icon="el-icon-delete" size="small" @click="deleteAddress(address.id)" class="action-btn delete-btn"></el-button>
            </div>
          </div>
          
          <div class="address-content">
            <div class="address-user">
              <span class="user-name">{{ address.name }}</span>
              <span class="user-phone">{{ address.phone }}</span>
            </div>
            <div class="address-detail">
              <span class="address-emoji">🏠</span>
              {{ address.province }} {{ address.city }} {{ address.district }} {{ address.detail }}
            </div>
          </div>
          
          <div class="address-footer">
            <el-button 
              v-if="!address.isDefault" 
              size="small" 
              @click="setDefault(address.id)"
              class="default-btn"
            >
              <span>设为默认</span>
              <span class="btn-emoji">⭐</span>
            </el-button>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 添加/编辑地址弹窗 -->
    <el-dialog 
      :title="editAddressData ? '编辑地址' : '添加新地址'" 
      :visible.sync="showAddModal"
      width="450px"
      class="cute-dialog"
    >
      <el-form :model="formData" label-width="80px" class="address-form">
        <el-form-item label="收货人">
          <el-input v-model="formData.name" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="formData.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="所在地区">
          <el-select v-model="formData.province" placeholder="请选择省份" class="province-select">
            <el-option label="北京市" value="北京市" />
            <el-option label="上海市" value="上海市" />
            <el-option label="广东省" value="广东省" />
            <el-option label="浙江省" value="浙江省" />
            <el-option label="江苏省" value="江苏省" />
          </el-select>
          <el-select v-model="formData.city" placeholder="请选择城市" class="city-select">
            <el-option label="北京市" value="北京市" />
            <el-option label="上海市" value="上海市" />
            <el-option label="广州市" value="广州市" />
            <el-option label="深圳市" value="深圳市" />
            <el-option label="杭州市" value="杭州市" />
            <el-option label="南京市" value="南京市" />
          </el-select>
          <el-select v-model="formData.district" placeholder="请选择区/县" class="district-select">
            <el-option label="朝阳区" value="朝阳区" />
            <el-option label="海淀区" value="海淀区" />
            <el-option label="天河区" value="天河区" />
            <el-option label="福田区" value="福田区" />
          </el-select>
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="formData.detail" placeholder="请输入详细地址" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="formData.isDefault">设为默认地址</el-checkbox>
        </el-form-item>
      </el-form>
      
      <div slot="footer" class="dialog-footer">
        <el-button @click="showAddModal = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">保存</el-button>
      </div>
    </el-dialog>

    <!-- 可爱装饰 -->
    <div class="decorations">
      <span class="floating-emoji">🌸</span>
      <span class="floating-emoji" style="animation-delay: 1s">🎀</span>
      <span class="floating-emoji" style="animation-delay: 2s">💝</span>
    </div>
  </div>
</template>

<script setup>import { ref, reactive } from 'vue';
import { ElMessage } from 'element-plus';
import { getAddressList, addAddress, updateAddress, deleteAddress as deleteAddressApi, setDefaultAddress } from '@/api/address';
const addressList = ref([]);
const showAddModal = ref(false);
const editAddressData = ref(null);
const formData = reactive({
 name: '',
 phone: '',
 province: '',
 city: '',
 district: '',
 detail: '',
 isDefault: false
});
const loadAddresses = async () => {
 try {
   const res = await getAddressList();
   addressList.value = res.data || [];
 }
 catch (error) {
   console.warn('后端地址接口暂未实现，使用模拟数据');
   addressList.value = [
     {
       id: 1,
       name: '张三',
       phone: '13800138000',
       province: '北京市',
       city: '北京市',
       district: '朝阳区',
       detail: 'xx路xx号',
       isDefault: true
     },
     {
       id: 2,
       name: '李四',
       phone: '13900139000',
       province: '上海市',
       city: '上海市',
       district: '浦东新区',
       detail: 'yy路yy号',
       isDefault: false
     }
   ];
 }
};
const editAddress = (address) => {
 editAddressData.value = address;
 formData.name = address.name;
 formData.phone = address.phone;
 formData.province = address.province;
 formData.city = address.city;
 formData.district = address.district;
 formData.detail = address.detail;
 formData.isDefault = address.isDefault;
 showAddModal.value = true;
};
const saveAddress = async () => {
 if (!formData.name || !formData.phone || !formData.detail) {
   ElMessage.warning('请填写完整信息');
   return;
 }
 try {
   if (editAddressData.value) {
     await updateAddress(editAddressData.value.id, formData);
     ElMessage.success('地址更新成功');
   }
   else {
     await addAddress(formData);
     ElMessage.success('地址添加成功');
   }
   showAddModal.value = false;
   resetForm();
   loadAddresses();
 }
 catch (error) {
   console.warn('后端接口暂未实现，使用本地模拟');
   if (editAddressData.value) {
     const index = addressList.value.findIndex(a => a.id === editAddressData.value.id);
     if (index !== -1) {
       addressList.value[index] = { ...editAddressData.value, ...formData };
     }
     ElMessage.success('地址更新成功（本地）');
   }
   else {
     const newAddress = {
       id: Date.now(),
       ...formData
     };
     addressList.value.push(newAddress);
     ElMessage.success('地址添加成功（本地）');
   }
   showAddModal.value = false;
   resetForm();
 }
};

const deleteAddress = async (id) => {
 try {
   await deleteAddressApi(id);
   ElMessage.success('删除成功');
   loadAddresses();
 }
 catch (error) {
   console.warn('后端接口暂未实现，使用本地模拟');
   const index = addressList.value.findIndex(a => a.id === id);
   if (index !== -1) {
     addressList.value.splice(index, 1);
     ElMessage.success('删除成功（本地）');
   }
 }
};

const setDefault = async (id) => {
 try {
   await setDefaultAddress(id);
   ElMessage.success('设置成功');
   loadAddresses();
 }
 catch (error) {
   console.warn('后端接口暂未实现，使用本地模拟');
   addressList.value.forEach(addr => {
     addr.isDefault = (addr.id === id);
   });
   ElMessage.success('设置成功（本地）');
 }
};
const resetForm = () => {
 editAddressData.value = null;
 formData.name = '';
 formData.phone = '';
 formData.province = '';
 formData.city = '';
 formData.district = '';
 formData.detail = '';
 formData.isDefault = false;
};
loadAddresses();
</script>

<style scoped>
.address-manager {
  min-height: 100%;
  padding: 20px;
  position: relative;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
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

.add-btn {
  background: linear-gradient(135deg, #ff9ec4 0%, #ff6b9d 100%);
  border-radius: 25px;
  padding: 10px 25px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 8px;
  border: none;
}

.btn-emoji {
  font-size: 18px;
}

.address-list {
  min-height: 400px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 0;
}

.empty-emoji {
  font-size: 80px;
  margin-bottom: 20px;
}

.empty-state p {
  font-size: 18px;
  color: #999;
  margin-bottom: 20px;
}

.address-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.address-card {
  border-radius: 20px;
  padding: 20px;
  border: 2px solid #ffe4ec;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.address-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 30px rgba(255, 107, 157, 0.2);
}

.default-address {
  border-color: #ff6b9d;
  background: linear-gradient(135deg, #fff5f8 0%, #fff0f5 100%);
}

.address-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.address-tag {
  background: linear-gradient(135deg, #ffd93d 0%, #ff9500 100%);
  color: white;
  padding: 5px 12px;
  border-radius: 15px;
  font-size: 12px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 5px;
}

.tag-emoji {
  font-size: 14px;
}

.address-actions {
  display: flex;
  gap: 10px;
}

.action-btn {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff0f5;
  border: none;
  transition: all 0.3s ease;
}

.action-btn:hover {
  background: #ffd6e6;
}

.delete-btn:hover {
  background: #ffcccc;
  color: #ff4d4d;
}

.address-content {
  margin-bottom: 15px;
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
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 15px;
  color: #555;
  line-height: 1.6;
}

.address-emoji {
  font-size: 16px;
  margin-top: 2px;
}

.address-footer {
  padding-top: 15px;
  border-top: 1px dashed #ffe4ec;
}

.default-btn {
  background: linear-gradient(135deg, #ffe4ec 0%, #ffd6e6 100%);
  color: #ff6b9d;
  border: none;
  border-radius: 20px;
  padding: 8px 20px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 8px;
}

.default-btn:hover {
  background: linear-gradient(135deg, #ffd6e6 0%, #ff9ec4 100%);
}

.cute-dialog {
  border-radius: 20px;
}

.address-form {
  padding: 20px 0;
}

.province-select, .city-select, .district-select {
  width: calc(33.33% - 10px);
  display: inline-block;
  margin-right: 10px;
}

.district-select {
  margin-right: 0;
}

.dialog-footer {
  text-align: right;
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
  top: 15%;
  right: 8%;
}

.floating-emoji:nth-child(2) {
  top: 35%;
  right: 5%;
}

.floating-emoji:nth-child(3) {
  top: 60%;
  right: 10%;
}

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-15px) rotate(10deg); }
}
</style>