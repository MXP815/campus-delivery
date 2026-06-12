<template>
  <div class="merchant-dishes-container">
    <div class="page-header">
      <h2 class="page-title">🍔 菜品管理</h2>
      <p class="page-subtitle">管理您店铺的菜品</p>
    </div>
    
    <!-- 操作栏 -->
    <el-card class="action-card">
      <div class="action-bar">
        <div class="left-actions">
          <el-input v-model="searchKeyword" placeholder="搜索菜品" class="search-input" @keyup.enter="searchDishes">
            <template #append>
              <el-button @click="searchDishes">🔍</el-button>
            </template>
          </el-input>
          <el-select v-model="filterCategory" placeholder="选择分类" class="category-select">
            <el-option label="全部" value="all" />
            <el-option label="热销" value="hot" />
            <el-option label="新品" value="new" />
            <el-option label="推荐" value="recommend" />
          </el-select>
        </div>
        <el-button type="primary" @click="showAddModal = true" class="add-btn">
          ➕ 添加菜品
        </el-button>
      </div>
    </el-card>
    
    <!-- 菜品列表 -->
    <el-card class="dishes-card">
      <template #header>
        <div class="dishes-header">
          <span>菜品列表</span>
          <span class="dishes-count">共 {{ dishes.length }} 个菜品</span>
        </div>
      </template>
      
      <div v-if="dishes.length > 0" class="dishes-grid">
        <div v-for="dish in dishes" :key="dish.id" class="dish-card">
          <div class="dish-image">
            <span class="dish-emoji">{{ dish.emoji }}</span>
          </div>
          <div class="dish-info">
            <div class="dish-name">{{ dish.name }}</div>
            <div class="dish-desc">{{ dish.description }}</div>
            <div class="dish-meta">
              <span class="dish-price">¥{{ dish.price }}</span>
              <span :class="['dish-status', dish.status]">{{ dish.status === 'online' ? '在售' : '下架' }}</span>
            </div>
            <div class="dish-tags">
              <span v-if="dish.isHot" class="tag hot">🔥 热销</span>
              <span v-if="dish.isNew" class="tag new">✨ 新品</span>
              <span v-if="dish.isRecommend" class="tag recommend">⭐ 推荐</span>
            </div>
            <div class="dish-stats">
              <span>销量: {{ dish.sales }}</span>
              <span>评分: {{ dish.rating }}</span>
            </div>
          </div>
          <div class="dish-actions">
            <el-button size="small" @click="editDish(dish)">✏️ 编辑</el-button>
            <el-button size="small" :type="dish.status === 'online' ? 'warning' : 'success'" @click="toggleDishStatus(dish)">
              {{ dish.status === 'online' ? '下架' : '上架' }}
            </el-button>
            <el-button size="small" type="danger" @click="deleteDish(dish.id)">🗑️ 删除</el-button>
          </div>
        </div>
      </div>
      
      <div v-else class="empty-state">
        <div class="empty-icon">🍽️</div>
        <p>暂无菜品</p>
        <el-button type="primary" @click="showAddModal = true">添加第一个菜品</el-button>
      </div>
    </el-card>
    
    <!-- 添加/编辑菜品弹窗 -->
    <el-dialog title="添加菜品" :visible.sync="showAddModal" width="500px">
      <el-form :model="formData" label-width="100px" class="dish-form">
        <el-form-item label="菜品名称">
          <el-input v-model="formData.name" placeholder="请输入菜品名称" />
        </el-form-item>
        <el-form-item label="菜品描述">
          <el-input v-model="formData.description" placeholder="请输入菜品描述" type="textarea" />
        </el-form-item>
        <el-form-item label="菜品价格">
          <el-input v-model="formData.price" placeholder="请输入价格" type="number" />
        </el-form-item>
        <el-form-item label="菜品表情">
          <el-select v-model="formData.emoji" placeholder="选择菜品图标">
            <el-option label="🍔 汉堡" value="🍔" />
            <el-option label="🍟 薯条" value="🍟" />
            <el-option label="🍕 披萨" value="🍕" />
            <el-option label="🍗 炸鸡" value="🍗" />
            <el-option label="🍲 汤" value="🍲" />
            <el-option label="🍜 面条" value="🍜" />
            <el-option label="🍣 寿司" value="🍣" />
            <el-option label="🥤 饮料" value="🥤" />
            <el-option label="🍰 蛋糕" value="🍰" />
            <el-option label="🍿 爆米花" value="🍿" />
          </el-select>
        </el-form-item>
        <el-form-item label="标签">
          <el-checkbox-group v-model="formData.tags">
            <el-checkbox label="hot">🔥 热销</el-checkbox>
            <el-checkbox label="new">✨ 新品</el-checkbox>
            <el-checkbox label="recommend">⭐ 推荐</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="formData.status">
            <el-radio label="online">在售</el-radio>
            <el-radio label="offline">下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddModal = false">取消</el-button>
        <el-button type="primary" @click="saveDish">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMerchantDishes, addDish, updateDish, deleteDish as deleteDishApi } from '@/api/merchant'

const searchKeyword = ref('')
const filterCategory = ref('all')
const showAddModal = ref(false)

const formData = reactive({
  id: null,
  name: '',
  description: '',
  price: '',
  stock: 100,
  emoji: '🍔',
  tags: [],
  status: 'online'
})

const dishes = ref([])

const searchDishes = () => {
  loadDishes()
}

const loadDishes = async () => {
  try {
    const res = await getMerchantDishes({
      keyword: searchKeyword.value,
      category: filterCategory.value
    })
    if (res.code === 200 && res.data) {
      dishes.value = res.data.map(dish => ({
        id: dish.id,
        name: dish.name,
        description: dish.description,
        price: dish.price,
        emoji: dish.image || '🍔',
        status: dish.status === 1 ? 'online' : 'offline',
        isHot: dish.isHot,
        isNew: dish.isNew,
        isRecommend: dish.isRecommend,
        sales: dish.sales || 0,
        rating: dish.rating || 5.0
      }))
    }
  } catch (error) {
    console.error('加载菜品失败:', error)
    ElMessage.error('加载菜品失败')
  }
}

const editDish = (dish) => {
  formData.id = dish.id
  formData.name = dish.name
  formData.description = dish.description
  formData.price = dish.price
  formData.emoji = dish.emoji
  formData.status = dish.status
  formData.tags = []
  if (dish.isHot) formData.tags.push('hot')
  if (dish.isNew) formData.tags.push('new')
  if (dish.isRecommend) formData.tags.push('recommend')
  showAddModal.value = true
}

const toggleDishStatus = async (dish) => {
  try {
    const newStatus = dish.status === 'online' ? 'offline' : 'online'
    const res = await updateDish(dish.id, { status: newStatus === 'online' ? 1 : 0 })
    if (res.code === 200) {
      dish.status = newStatus
      ElMessage.success(newStatus === 'online' ? '已上架' : '已下架')
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const deleteDish = async (id) => {
  if (confirm('确定要删除这个菜品吗？')) {
    try {
      const res = await deleteDishApi(id)
      if (res.code === 200) {
        dishes.value = dishes.value.filter(d => d.id !== id)
        ElMessage.success('删除成功')
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }
}

const saveDish = async () => {
  if (!formData.name || !formData.price) {
    ElMessage.warning('请填写完整信息')
    return
  }
  
  const dishData = {
    name: formData.name,
    description: formData.description,
    price: parseFloat(formData.price),
    stock: formData.stock || 100,
    image: formData.emoji,
    status: formData.status === 'online' ? 1 : 0,
    isHot: formData.tags.includes('hot'),
    isNew: formData.tags.includes('new'),
    isRecommend: formData.tags.includes('recommend')
  }
  
  try {
    if (formData.id) {
      const res = await updateDish(formData.id, dishData)
      if (res.code === 200) {
        const dish = dishes.value.find(d => d.id === formData.id)
        if (dish) {
          dish.name = formData.name
          dish.description = formData.description
          dish.price = parseFloat(formData.price)
          dish.emoji = formData.emoji
          dish.status = formData.status
          dish.isHot = formData.tags.includes('hot')
          dish.isNew = formData.tags.includes('new')
          dish.isRecommend = formData.tags.includes('recommend')
        }
        ElMessage.success('修改成功')
      }
    } else {
      const res = await addDish(dishData)
      if (res.code === 200) {
        loadDishes()
        ElMessage.success('添加成功')
      }
    }
  } catch (error) {
    ElMessage.error('保存失败')
  }
  
  resetForm()
  showAddModal.value = false
}

const resetForm = () => {
  formData.id = null
  formData.name = ''
  formData.description = ''
  formData.price = ''
  formData.emoji = '🍔'
  formData.tags = []
  formData.status = 'online'
}

onMounted(() => {
  loadDishes()
})
</script>

<style scoped>
.merchant-dishes-container {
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

.action-card {
  margin-bottom: 20px;
  border-radius: 15px;
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.left-actions {
  display: flex;
  gap: 15px;
}

.search-input {
  width: 250px;
}

.category-select {
  width: 150px;
}

.add-btn {
  border-radius: 20px;
}

.dishes-card {
  border-radius: 15px;
}

.dishes-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
  color: #ff6b9d;
}

.dishes-count {
  font-size: 14px;
  color: #999;
}

.dishes-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.dish-card {
  border: 1px solid #eee;
  border-radius: 15px;
  overflow: hidden;
  transition: all 0.3s ease;
}

.dish-card:hover {
  box-shadow: 0 8px 25px rgba(255, 107, 157, 0.15);
  transform: translateY(-3px);
}

.dish-image {
  background: linear-gradient(135deg, #fff5f8 0%, #ffe4ec 100%);
  padding: 20px;
  text-align: center;
}

.dish-emoji {
  font-size: 64px;
}

.dish-info {
  padding: 15px;
}

.dish-name {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.dish-desc {
  font-size: 13px;
  color: #999;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dish-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.dish-price {
  font-size: 24px;
  font-weight: bold;
  color: #ff6b9d;
}

.dish-status {
  padding: 3px 12px;
  border-radius: 15px;
  font-size: 12px;
}

.dish-status.online {
  background: #d4edda;
  color: #155724;
}

.dish-status.offline {
  background: #f8d7da;
  color: #721c24;
}

.dish-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 10px;
}

.tag {
  padding: 3px 10px;
  border-radius: 10px;
  font-size: 12px;
}

.tag.hot {
  background: #fff3cd;
  color: #856404;
}

.tag.new {
  background: #d1ecf1;
  color: #0c5460;
}

.tag.recommend {
  background: #cce5ff;
  color: #004085;
}

.dish-stats {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #999;
  padding-top: 10px;
  border-top: 1px solid #f5f5f5;
}

.dish-actions {
  display: flex;
  gap: 8px;
  padding: 10px 15px;
  background: #fafafa;
  border-top: 1px solid #eee;
}

.dish-actions .el-button {
  flex: 1;
  border-radius: 15px;
}

.empty-state {
  text-align: center;
  padding: 60px 0;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 20px;
}

.empty-state p {
  color: #999;
  font-size: 16px;
  margin-bottom: 20px;
}

.dish-form {
  padding: 10px;
}
</style>