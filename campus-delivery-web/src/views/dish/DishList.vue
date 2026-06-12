<template>
  <div class="dish-container">
    <!-- 可爱装饰 -->
    <div class="decorations">
      <div class="float-emoji float-1">🍔</div>
      <div class="float-emoji float-2">🍕</div>
      <div class="float-emoji float-3">🍟</div>
      <div class="float-emoji float-4">🥤</div>
    </div>
    
    <el-card class="dish-card">
      <template #header>
        <div class="card-header">
          <div class="header-title">
            <span class="title-emoji">🍽️</span>
            <span>菜品列表</span>
          </div>
          <el-button type="primary" @click="handleAdd" class="add-btn">
            <span class="btn-emoji">➕</span>
            <span>添加菜品</span>
          </el-button>
        </div>
      </template>
      <el-table :data="dishList" border class="cute-table">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="菜品名称">
          <template #default="{ row }">
            <span class="dish-name">🍜 {{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="category" label="分类">
          <template #default="{ row }">
            <span class="category-tag">{{ row.category || '未分类' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="价格">
          <template #default="{ row }">
            <span class="price">💰 ¥{{ row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存">
          <template #default="{ row }">
            <span :class="row.stock < 10 ? 'stock-low' : 'stock-normal'">
              📦 {{ row.stock }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="sales" label="销量">
          <template #default="{ row }">
            <span class="sales">🔥 {{ row.sales }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" class="status-tag">
              {{ row.status === 1 ? '✅ 上架' : '⏸️ 下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)" class="action-btn">
              ✏️ 编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)" class="action-btn">
              🗑️ 删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        class="mt-20"
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" class="cute-dialog">
      <div class="dialog-header">
        <span class="dialog-emoji">{{ dialogTitle.includes('添加') ? '✨' : '📝' }}</span>
      </div>
      <el-form :model="dishForm" label-width="80px">
        <el-form-item label="菜品名称">
          <el-input v-model="dishForm.name" placeholder="请输入菜品名称" class="cute-input">
            <template #prefix>🍜</template>
          </el-input>
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="dishForm.category" placeholder="请输入分类" class="cute-input">
            <template #prefix>📁</template>
          </el-input>
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="dishForm.price" :min="0" :precision="2" class="cute-input" />
        </el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="dishForm.stock" :min="0" class="cute-input" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="dishForm.description" type="textarea" placeholder="请输入菜品描述" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="dishForm.status">
            <el-radio :label="1" class="radio-btn">✅ 上架</el-radio>
            <el-radio :label="0" class="radio-btn">⏸️ 下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false" class="cancel-btn">❌ 取消</el-button>
        <el-button type="primary" @click="handleSave" class="save-btn">
          💾 保存
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDishList, addDish, updateDish, deleteDish } from '@/api/dish'

const dishList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('添加菜品')
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const dishForm = reactive({
  id: null,
  name: '',
  category: '',
  price: 0,
  stock: 0,
  description: '',
  status: 1
})

const loadData = async () => {
  const res = await getDishList(pagination)
  dishList.value = res.data.records
  pagination.total = res.data.total
}

const handleAdd = () => {
  Object.keys(dishForm).forEach(key => {
    if (key !== 'status') dishForm[key] = ''
    if (key === 'status') dishForm[key] = 1
  })
  dishForm.id = null
  dialogTitle.value = '添加菜品'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(dishForm, row)
  dialogTitle.value = '编辑菜品'
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    if (dishForm.id) {
      await updateDish(dishForm)
      ElMessage.success('更新成功！🎉')
    } else {
      await addDish(dishForm)
      ElMessage.success('添加成功！✨')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error(error)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该菜品吗？', '提示', { type: 'warning' })
    await deleteDish(row.id)
    ElMessage.success('删除成功！🗑️')
    loadData()
  } catch (error) {
    if (error !== 'cancel') console.error(error)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dish-container {
  padding: 20px;
  position: relative;
}

.decorations {
  position: absolute;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
}

.float-emoji {
  position: absolute;
  font-size: 36px;
  animation: float 6s ease-in-out infinite;
  opacity: 0.4;
}

.float-1 { top: 20%; right: 5%; animation-delay: 0s; }
.float-2 { top: 45%; right: 8%; animation-delay: 1.5s; }
.float-3 { top: 70%; right: 3%; animation-delay: 3s; }
.float-4 { top: 90%; right: 10%; animation-delay: 4.5s; }

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(15deg); }
}

.dish-card {
  border-radius: 20px !important;
  border: none !important;
  box-shadow: 0 8px 25px rgba(255, 107, 157, 0.15);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: bold;
  color: #ff6b9d;
}

.title-emoji {
  font-size: 28px;
}

.add-btn {
  border-radius: 20px !important;
  padding: 10px 25px !important;
  display: flex !important;
  align-items: center !important;
  gap: 8px !important;
  font-weight: bold !important;
}

.btn-emoji {
  font-size: 18px;
}

.cute-table {
  border-radius: 15px !important;
  overflow: hidden;
}

.cute-table .el-table__header {
  background: linear-gradient(135deg, #fff5f8 0%, #ffe4ec 100%);
}

.cute-table .el-table__header th {
  color: #ff6b9d;
  font-weight: bold;
  border-bottom: 2px solid #ffd6e6;
}

.cute-table .el-table__row:hover {
  background: #fff5f8;
}

.dish-name {
  font-weight: bold;
  color: #333;
}

.category-tag {
  background: linear-gradient(135deg, #ffd6e6 0%, #ffb3c6 100%);
  color: #ff6b9d;
  padding: 4px 12px;
  border-radius: 15px;
  font-size: 13px;
}

.price {
  font-weight: bold;
  color: #56ab2f;
}

.stock-low {
  color: #ff6b6b;
  font-weight: bold;
}

.stock-normal {
  color: #56ab2f;
}

.sales {
  color: #ff6b9d;
  font-weight: bold;
}

.status-tag {
  border-radius: 15px !important;
}

.action-btn {
  border-radius: 15px !important;
  margin-right: 5px !important;
}

.mt-20 {
  margin-top: 20px;
  text-align: right;
}

.cute-dialog {
  border-radius: 25px !important;
}

.dialog-header {
  text-align: center;
  margin-bottom: 20px;
}

.dialog-emoji {
  font-size: 48px;
  animation: bounce 2s ease-in-out infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.cute-input {
  border-radius: 15px !important;
}

.radio-btn {
  margin-right: 20px;
}

.cancel-btn {
  border-radius: 15px !important;
  padding: 8px 20px !important;
}

.save-btn {
  border-radius: 15px !important;
  padding: 8px 20px !important;
  font-weight: bold !important;
}
</style>