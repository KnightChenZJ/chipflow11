
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h2>产品管理</h2>
        <p>管理芯片产品基础信息，维护产品编码、名称及规格</p>
      </div>

      <el-button type="primary" @click="openCreateDialog">
        <el-icon><Plus /></el-icon>
        新增产品
      </el-button>
    </div>

    <!-- 产品统计 -->
    <div class="stats-row">
      <el-card shadow="never" class="stat-card">
        <div class="stat-label">产品总数</div>
        <div class="stat-value">{{ products.length }}</div>
      </el-card>

      <el-card shadow="never" class="stat-card">
        <div class="stat-label">正常产品</div>
        <div class="stat-value">{{ activeCount }}</div>
      </el-card>

      <el-card shadow="never" class="stat-card">
        <div class="stat-label">停用产品</div>
        <div class="stat-value">{{ inactiveCount }}</div>
      </el-card>
    </div>

    <!-- 产品列表 -->
    <el-card shadow="never" class="table-card">
      <div class="toolbar">
        <el-input
            v-model="keyword"
            placeholder="搜索产品编号或产品名称"
            clearable
            style="width: 300px"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>

        <el-button @click="loadProducts">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>

      <el-table
          :data="filteredProducts"
          v-loading="loading"
          stripe
          style="width: 100%"
          empty-text="暂无产品数据"
      >
        <el-table-column prop="id" label="ID" width="75" />

        <el-table-column
            prop="productCode"
            label="产品编号"
            min-width="150"
        />

        <el-table-column
            prop="productName"
            label="产品名称"
            min-width="180"
        />

        <el-table-column
            prop="productType"
            label="产品类型"
            min-width="120"
        />

        <el-table-column
            prop="specification"
            label="产品规格"
            min-width="150"
        />
        <el-table-column
            prop="description"
            label="产品描述"
            min-width="180"
            show-overflow-tooltip
        />

        <el-table-column
            prop="unit"
            label="单位"
            width="90"
        />

        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="isActive(row) ? 'success' : 'info'">
              {{ isActive(row) ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button
                type="primary"
                link
                @click="openEditDialog(row)"
            >
              编辑
            </el-button>

            <el-button
                type="danger"
                link
                @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="table-footer">
        共 {{ filteredProducts.length }} 条产品记录
      </div>
    </el-card>

    <!-- 新增 / 编辑弹窗 -->
    <el-dialog
        v-model="dialogVisible"
        :title="isEdit ? '编辑产品' : '新增产品'"
        width="560px"
        destroy-on-close
    >
      <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="100px"
      >
        <el-form-item label="产品编号" prop="productCode">
          <el-input
              v-model="form.productCode"
              placeholder="请输入产品编号"
          />
        </el-form-item>

        <el-form-item label="产品名称" prop="productName">
          <el-input
              v-model="form.productName"
              placeholder="请输入产品名称"
          />
        </el-form-item>

        <el-form-item label="产品类型" prop="productType">
          <el-input
              v-model="form.productType"
              placeholder="请输入产品类型"
          />
        </el-form-item>

        <el-form-item label="产品规格" prop="specification">
          <el-input
              v-model="form.specification"
              placeholder="请输入产品规格"
          />
        </el-form-item>

        <el-form-item label="计量单位" prop="unit">
          <el-input
              v-model="form.unit"
              placeholder="例如：片、箱、批"
          />
        </el-form-item>

        <el-form-item
            v-if="isEdit"
            label="状态"
            prop="status"
        >
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="正常" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>

        <el-form-item label="产品描述" prop="description">
          <el-input
              v-model="form.description"
              type="textarea"
              :rows="3"
              placeholder="请输入产品描述"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">
          取消
        </el-button>

        <el-button
            type="primary"
            :loading="saving"
            @click="handleSubmit"
        >
          保存
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Search,
  Refresh
} from '@element-plus/icons-vue'

import {
  getProductsApi,
  createProductApi,
  updateProductApi,
  deleteProductApi
} from '../../api/products'

const products = ref([])
const loading = ref(false)
const saving = ref(false)
const keyword = ref('')

const dialogVisible = ref(false)
const isEdit = ref(false)
const editingId = ref(null)
const formRef = ref(null)

const emptyForm = () => ({
  productCode: '',
  productName: '',
  productType: '',
  specification: '',
  unit: '',
  status: 1,
  description: ''
})

const form = ref(emptyForm())

const rules = {
  productCode: [
    { required: true, message: '请输入产品编号', trigger: 'blur' }
  ],
  productName: [
    { required: true, message: '请输入产品名称', trigger: 'blur' }
  ]
}

// 兼容不同接口返回的数据格式
function getResponseData(response) {
  if (response?.code !== undefined && response.code !== 200) {
    throw new Error(response.message || '操作失败')
  }

  return response?.data ?? response
}

// 加载产品
async function loadProducts() {
  loading.value = true

  try {
    const response = await getProductsApi()
    const data = getResponseData(response)
    products.value = Array.isArray(data) ? data : []
  } catch (error) {
    ElMessage.error(error.message || '产品数据加载失败')
  } finally {
    loading.value = false
  }
}

// 搜索过滤
const filteredProducts = computed(() => {
  const value = keyword.value.trim().toLowerCase()

  if (!value) return products.value

  return products.value.filter(item =>
      String(item.productCode || '').toLowerCase().includes(value) ||
      String(item.productName || '').toLowerCase().includes(value)
  )
})

// 状态兼容
function isActive(row) {
  return row.status === 1 || row.status === true
}

// 统计
const activeCount = computed(() =>
    products.value.filter(isActive).length
)

const inactiveCount = computed(() =>
    products.value.length - activeCount.value
)

// 打开新增窗口
function openCreateDialog() {
  isEdit.value = false
  editingId.value = null
  form.value = emptyForm()
  dialogVisible.value = true
}

// 打开编辑窗口
function openEditDialog(row) {
  isEdit.value = true
  editingId.value = row.id

  form.value = {
    productCode: row.productCode ?? '',
    productName: row.productName ?? '',
    productType: row.productType ?? '',
    specification: row.specification ?? '',
    unit: row.unit ?? '',
    status: row.status ?? 1,
    description: row.description ?? ''
  }

  dialogVisible.value = true
}

// 新增 / 修改
async function handleSubmit() {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
    saving.value = true

    let data

    if (isEdit.value) {
      // 编辑：提交 ProductUpdateDTO 对应字段
      data = {
        productCode: form.value.productCode,
        productName: form.value.productName,
        productType: form.value.productType,
        specification: form.value.specification,
        unit: form.value.unit,
        status: form.value.status,
        description: form.value.description
      }

      await updateProductApi(editingId.value, data)
      ElMessage.success('产品修改成功')
    } else {
      // 新增：提交 ProductCreateDTO 对应字段
      data = {
        productCode: form.value.productCode,
        productName: form.value.productName,
        productType: form.value.productType,
        specification: form.value.specification,
        unit: form.value.unit,
        description: form.value.description
      }

      await createProductApi(data)
      ElMessage.success('产品新增成功')
    }

    dialogVisible.value = false
    await loadProducts()

  } catch (error) {
    if (error !== false) {
      ElMessage.error(error.message || '保存失败')
    }
  } finally {
    saving.value = false
  }
}

// 删除产品
async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
        `确定删除产品「${row.productName}」吗？`,
        '删除确认',
        {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    await deleteProductApi(row.id)

    ElMessage.success('产品删除成功')
    await loadProducts()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

onMounted(() => {
  loadProducts()
})
</script>

<style scoped>
.page-container {
  width: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 22px;
}

.page-header h2 {
  margin: 0 0 8px;
  font-size: 22px;
  color: #17243b;
}

.page-header p {
  margin: 0;
  color: #8792a5;
  font-size: 13px;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 10px;
}

.stat-label {
  color: #8792a5;
  font-size: 13px;
}

.stat-value {
  margin-top: 12px;
  color: #17243b;
  font-size: 28px;
  font-weight: 600;
}

.table-card {
  border-radius: 10px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.table-footer {
  padding-top: 18px;
  color: #8792a5;
  font-size: 13px;
}

@media (max-width: 760px) {
  .stats-row {
    grid-template-columns: 1fr;
  }

  .page-header {
    align-items: flex-start;
    gap: 12px;
  }

  .toolbar {
    gap: 10px;
  }
}
</style>
