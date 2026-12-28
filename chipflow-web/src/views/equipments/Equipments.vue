
<template>
  <div class="equipments-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h2>设备管理</h2>
        <p>管理生产设备档案、设备状态及所属生产线</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreateDialog">
        新增设备
      </el-button>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-label">设备总数</div>
        <div class="stat-value">{{ equipments.length }}</div>
        <div class="stat-desc">系统登记设备数量</div>
      </div>

      <div class="stat-card">
        <div class="stat-label">闲置设备</div>
        <div class="stat-value">{{ countByStatus('IDLE') }}</div>
        <div class="stat-desc">当前处于闲置状态</div>
      </div>

      <div class="stat-card">
        <div class="stat-label">运行中</div>
        <div class="stat-value">{{ countByStatus('RUNNING') }}</div>
        <div class="stat-desc">正在执行生产任务</div>
      </div>

      <div class="stat-card">
        <div class="stat-label">维护中</div>
        <div class="stat-value">{{ countByStatus('MAINTENANCE') }}</div>
        <div class="stat-desc">正在维护的设备</div>
      </div>
    </div>

    <!-- 搜索筛选 -->
    <div class="content-card filter-card">
      <div class="filter-row">
        <el-input
            v-model="keyword"
            placeholder="搜索设备编号或设备名称"
            clearable
            :prefix-icon="Search"
            class="search-input"
        />

        <el-select
            v-model="statusFilter"
            placeholder="全部状态"
            clearable
            class="status-select"
        >
          <el-option label="闲置" value="IDLE" />
          <el-option label="运行中" value="RUNNING" />
          <el-option label="维护中" value="MAINTENANCE" />
          <el-option label="故障" value="FAULT" />
          <el-option label="停用" value="DISABLED" />
        </el-select>

        <el-button :icon="Refresh" @click="loadData">
          刷新
        </el-button>
      </div>
    </div>

    <!-- 设备列表 -->
    <div class="content-card table-card">
      <div class="card-header">
        <div>
          <h3>设备档案列表</h3>
          <span>共 {{ filteredEquipments.length }} 条记录</span>
        </div>
      </div>

      <el-table
          v-loading="loading"
          :data="filteredEquipments"
          stripe
          style="width: 100%"
          empty-text="暂无设备数据"
      >
        <el-table-column
            prop="equipmentCode"
            label="设备编号"
            min-width="140"
        >
          <template #default="{ row }">
            <span class="equipment-code">{{ row.equipmentCode }}</span>
          </template>
        </el-table-column>

        <el-table-column
            prop="equipmentName"
            label="设备名称"
            min-width="150"
        />

        <el-table-column
            prop="equipmentType"
            label="设备类型"
            min-width="120"
        />

        <el-table-column
            prop="manufacturer"
            label="生产厂家"
            min-width="140"
        />

        <el-table-column
            prop="model"
            label="设备型号"
            min-width="120"
        />

        <el-table-column label="所属生产线" min-width="160">
          <template #default="{ row }">
            {{ getProductionLineName(row.productionLineId) }}
          </template>
        </el-table-column>

        <el-table-column label="设备状态" min-width="110">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" effect="light">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="最近维护时间" min-width="170">
          <template #default="{ row }">
            {{ formatDate(row.lastMaintenanceAt) }}
          </template>
        </el-table-column>

        <el-table-column
            label="操作"
            fixed="right"
            width="150"
        >
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button
                  link
                  type="primary"
                  @click="openEditDialog(row)"
              >
                编辑
              </el-button>

              <el-button
                  link
                  type="danger"
                  @click="handleDelete(row)"
              >
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增 / 编辑设备弹窗 -->
    <el-dialog
        v-model="dialogVisible"
        :title="isEdit ? '编辑设备' : '新增设备'"
        width="600px"
        destroy-on-close
    >
      <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="100px"
      >
        <el-form-item label="设备编号" prop="equipmentCode">
          <el-input
              v-model="form.equipmentCode"
              placeholder="请输入设备编号"
              :disabled="isEdit"
          />
        </el-form-item>

        <el-form-item label="设备名称" prop="equipmentName">
          <el-input
              v-model="form.equipmentName"
              placeholder="请输入设备名称"
          />
        </el-form-item>

        <el-form-item label="设备类型">
          <el-input
              v-model="form.equipmentType"
              placeholder="例如：光刻设备、刻蚀设备、检测设备"
          />
        </el-form-item>

        <el-form-item label="生产厂家">
          <el-input
              v-model="form.manufacturer"
              placeholder="请输入生产厂家"
          />
        </el-form-item>

        <el-form-item label="设备型号">
          <el-input
              v-model="form.model"
              placeholder="请输入设备型号"
          />
        </el-form-item>

        <el-form-item label="所属生产线">
          <el-select
              v-model="form.productionLineId"
              placeholder="请选择生产线"
              clearable
              style="width: 100%"
          >
            <el-option
                v-for="line in productionLines"
                :key="line.id"
                :label="`${line.lineCode} - ${line.lineName}`"
                :value="line.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="设备状态">
          <el-select
              v-model="form.status"
              style="width: 100%"
          >
            <el-option label="闲置" value="IDLE" />
            <el-option label="已分配" value="RESERVED" disabled />
            <el-option label="运行中" value="RUNNING" />
            <el-option label="维护中" value="MAINTENANCE" />
            <el-option label="故障" value="FAULT" />
            <el-option label="停用" value="DISABLED" />
          </el-select>
        </el-form-item>

        <el-form-item label="最近维护">
          <el-date-picker
              v-model="form.lastMaintenanceAt"
              type="datetime"
              placeholder="选择最近维护时间"
              value-format="YYYY-MM-DDTHH:mm:ss"
              style="width: 100%"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">
          取消
        </el-button>
        <el-button
            type="primary"
            :loading="submitting"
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
  getEquipmentsApi,
  createEquipmentApi,
  updateEquipmentApi,
  deleteEquipmentApi,
  getActiveProductionLinesApi
} from '@/api/equipments'

// 数据
const equipments = ref([])
const productionLines = ref([])

const loading = ref(false)
const submitting = ref(false)

const keyword = ref('')
const statusFilter = ref('')

const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref(null)

const formRef = ref(null)

const emptyForm = () => ({
  equipmentCode: '',
  equipmentName: '',
  equipmentType: '',
  manufacturer: '',
  model: '',
  productionLineId: null,
  status: 'IDLE',
  lastMaintenanceAt: null
})

const form = ref(emptyForm())

// 表单校验
const rules = {
  equipmentCode: [
    {
      required: true,
      message: '请输入设备编号',
      trigger: 'blur'
    }
  ],
  equipmentName: [
    {
      required: true,
      message: '请输入设备名称',
      trigger: 'blur'
    }
  ]
}

// 兼容 ApiResponse 的 data 包装
function extractData(response) {
  let result = response?.data ?? response

  // 兼容部分项目使用 result 字段的情况
  if (result?.result !== undefined) {
    result = result.result
  }

  return result
}

// 加载设备和生产线
async function loadData() {
  loading.value = true

  try {
    const [equipmentResponse, lineResponse] = await Promise.all([
      getEquipmentsApi(),
      getActiveProductionLinesApi()
    ])

    const equipmentData = extractData(equipmentResponse)
    const lineData = extractData(lineResponse)

    equipments.value = Array.isArray(equipmentData)
        ? equipmentData
        : []

    productionLines.value = Array.isArray(lineData)
        ? lineData
        : []

  } catch (error) {
    console.error('加载设备数据失败：', error)
    ElMessage.error(error.response?.data?.message || '加载设备数据失败')
  } finally {
    loading.value = false
  }
}

// 搜索与筛选
const filteredEquipments = computed(() => {
  return equipments.value.filter(item => {
    const text = keyword.value.trim().toLowerCase()

    const matchKeyword = !text ||
        item.equipmentCode?.toLowerCase().includes(text) ||
        item.equipmentName?.toLowerCase().includes(text)

    const matchStatus = !statusFilter.value ||
        item.status === statusFilter.value

    return matchKeyword && matchStatus
  })
})

// 统计
function countByStatus(status) {
  return equipments.value.filter(item => item.status === status).length
}

// 生产线名称
function getProductionLineName(id) {
  if (!id) return '未分配'

  const line = productionLines.value.find(
      item => Number(item.id) === Number(id)
  )

  return line
      ? `${line.lineCode} - ${line.lineName}`
      : `生产线 #${id}`
}

// 状态文字
function getStatusText(status) {
  const map = {
    IDLE: '闲置',
    RESERVED: '已分配',
    RUNNING: '运行中',
    MAINTENANCE: '维护中',
    FAULT: '故障',
    DISABLED: '停用'
  }

  return map[status] || status || '未知'
}

// 状态颜色
function getStatusType(status) {
  const map = {
    IDLE: 'success',
    RESERVED: 'warning',
    RUNNING: 'primary',
    MAINTENANCE: 'warning',
    FAULT: 'danger',
    DISABLED: 'info'
  }

  return map[status] || 'info'
}

// 时间格式化
function formatDate(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').substring(0, 19)
}

// 打开新增弹窗
function openCreateDialog() {
  isEdit.value = false
  currentId.value = null
  form.value = emptyForm()
  dialogVisible.value = true
}

// 打开编辑弹窗
function openEditDialog(row) {
  isEdit.value = true
  currentId.value = row.id

  form.value = {
    equipmentCode: row.equipmentCode || '',
    equipmentName: row.equipmentName || '',
    equipmentType: row.equipmentType || '',
    manufacturer: row.manufacturer || '',
    model: row.model || '',
    productionLineId: row.productionLineId ?? null,
    status: row.status || 'IDLE',
    lastMaintenanceAt: row.lastMaintenanceAt
        ? String(row.lastMaintenanceAt).replace(' ', 'T').substring(0, 19)
        : null
  }

  dialogVisible.value = true
}

// 提交表单
async function handleSubmit() {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
  } catch {
    return
  }

  submitting.value = true

  try {
    const data = {
      ...form.value,
      productionLineId: form.value.productionLineId || null,
      lastMaintenanceAt: form.value.lastMaintenanceAt || null
    }

    if (isEdit.value) {
      await updateEquipmentApi(currentId.value, data)
      ElMessage.success('设备修改成功')
    } else {
      await createEquipmentApi(data)
      ElMessage.success('设备新增成功')
    }

    dialogVisible.value = false
    await loadData()

  } catch (error) {
    console.error('保存设备失败：', error)
    ElMessage.error(
        error.response?.data?.message || '设备保存失败'
    )
  } finally {
    submitting.value = false
  }
}

// 删除设备
async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
        `确定要删除设备「${row.equipmentName}」吗？`,
        '删除确认',
        {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    await deleteEquipmentApi(row.id)

    ElMessage.success('设备删除成功')
    await loadData()

  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      console.error('删除设备失败：', error)
      ElMessage.error(
          error.response?.data?.message || '设备删除失败'
      )
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.equipments-page {
  width: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-header h2 {
  margin: 0 0 8px;
  font-size: 22px;
  font-weight: 600;
  color: #1e293b;
}

.page-header p {
  margin: 0;
  color: #94a3b8;
  font-size: 13px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
  margin-bottom: 22px;
}

.stat-card {
  padding: 20px;
  background: #fff;
  border: 1px solid #edf0f5;
  border-radius: 10px;
}

.stat-label {
  font-size: 13px;
  color: #64748b;
}

.stat-value {
  margin-top: 12px;
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
}

.stat-desc {
  margin-top: 8px;
  color: #94a3b8;
  font-size: 12px;
}

.content-card {
  background: #fff;
  border: 1px solid #edf0f5;
  border-radius: 10px;
  margin-bottom: 20px;
}

.filter-card {
  padding: 18px;
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 14px;
}

.search-input {
  width: 300px;
}

.status-select {
  width: 160px;
}

.table-card {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
}

.card-header h3 {
  margin: 0 0 8px;
  font-size: 16px;
  color: #1e293b;
}

.card-header span {
  color: #94a3b8;
  font-size: 12px;
}

.equipment-code {
  color: #2563eb;
  font-weight: 600;
}

.action-buttons {
  display: flex;
  align-items: center;
  gap: 4px;
}

@media (max-width: 900px) {
  .stats-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .filter-row {
    flex-wrap: wrap;
  }

  .search-input {
    width: 100%;
  }
}

@media (max-width: 600px) {
  .page-header {
    align-items: flex-start;
    gap: 12px;
  }

  .stats-grid {
    grid-template-columns: 1fr 1fr;
    gap: 10px;
  }

  .stat-card {
    padding: 14px;
  }
}
</style>
