
<template>
  <div class="production-lots-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h2>生产批次管理</h2>
        <p>管理生产批次、生产进度及批次状态</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreateDialog">
        创建生产批次
      </el-button>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-label">批次总数</div>
        <div class="stat-value">{{ lots.length }}</div>
        <div class="stat-desc">系统生产批次数量</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">待生产</div>
        <div class="stat-value">{{ countByStatus('CREATED') }}</div>
        <div class="stat-desc">等待启动的批次</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">生产中</div>
        <div class="stat-value">{{ countByStatus('IN_PROGRESS') }}</div>
        <div class="stat-desc">正在执行的批次</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">已暂停</div>
        <div class="stat-value">{{ countByStatus('HOLD') }}</div>
        <div class="stat-desc">暂停生产的批次</div>
      </div>
    </div>

    <!-- 筛选区域 -->
    <div class="content-card filter-card">
      <div class="filter-row">
        <el-input
            v-model="keyword"
            placeholder="搜索批次编号或工单编号"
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
          <el-option label="待生产" value="CREATED" />
          <el-option label="生产中" value="IN_PROGRESS" />
          <el-option label="已暂停" value="HOLD" />
          <el-option label="已完成" value="COMPLETED" />
        </el-select>

        <el-button :icon="Refresh" @click="loadData">刷新</el-button>
      </div>
    </div>

    <!-- 批次列表 -->
    <div class="content-card table-card">
      <div class="card-header">
        <div>
          <h3>生产批次列表</h3>
          <span>共 {{ filteredLots.length }} 条记录</span>
        </div>
      </div>

      <el-table
          v-loading="loading"
          :data="filteredLots"
          stripe
          style="width: 100%"
          empty-text="暂无生产批次数据"
      >
        <el-table-column prop="lotCode" label="批次编号" min-width="190">
          <template #default="{ row }">
            <span class="lot-code">{{ row.lotCode }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="workOrderCode" label="所属工单" min-width="190" />

        <el-table-column prop="plannedQty" label="计划数量" min-width="100" />

        <el-table-column prop="inputQty" label="投入数量" min-width="100" />

        <el-table-column prop="completedQty" label="完成数量" min-width="100" />

        <el-table-column prop="goodQty" label="良品数量" min-width="100" />

        <el-table-column label="超产情况" min-width="130">
          <template #default="{ row }">
            <el-tag
                v-if="getOverproductionQty(row) > 0"
                type="warning"
                effect="light"
            >
              超产 +{{ getOverproductionQty(row) }}
            </el-tag>

            <el-tag
                v-else-if="Number(row.goodQty ?? 0) === Number(row.plannedQty ?? 0)"
                type="success"
                effect="light"
            >
              已达标
            </el-tag>

            <el-tag
                v-else
                type="info"
                effect="light"
            >
              未达标
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="defectQty" label="不良品数量" min-width="110" />

        <el-table-column label="批次状态" min-width="110">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" effect="light">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="创建时间" min-width="170">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" fixed="right" width="270">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button link type="primary" @click="openDetail(row)">
                详情
              </el-button>

              <el-button
                  v-if="row.status === 'CREATED'"
                  link
                  type="primary"
                  @click="openEditDialog(row)"
              >
                编辑
              </el-button>

              <el-button
                  v-if="row.status === 'CREATED'"
                  link
                  type="success"
                  @click="handleStart(row)"
              >
                启动
              </el-button>

              <el-button
                  v-if="row.status === 'IN_PROGRESS'"
                  link
                  type="warning"
                  @click="handleHold(row)"
              >
                暂停
              </el-button>

              <el-button
                  v-if="row.status === 'HOLD'"
                  link
                  type="success"
                  @click="handleResume(row)"
              >
                恢复
              </el-button>

              <el-button
                  v-if="row.status === 'CREATED'"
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

    <!-- 创建批次弹窗 -->
    <el-dialog
        v-model="createVisible"
        title="创建生产批次"
        width="520px"
        destroy-on-close
    >
      <el-form
          ref="createFormRef"
          :model="createForm"
          :rules="formRules"
          label-width="110px"
      >
        <el-form-item label="所属工单" prop="workOrderId">
          <el-select
              v-model="createForm.workOrderId"
              placeholder="请选择生产工单"
              style="width: 100%"
              filterable
              @change="handleWorkOrderChange"
          >
            <el-option
                v-for="order in availableWorkOrders"
                :key="order.id"
                :label="`${order.orderCode}（计划 ${order.plannedQty}）`"
                :value="order.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="批次计划数量" prop="plannedQty">
          <el-input-number
              v-model="createForm.plannedQty"
              :min="1"
              :precision="0"
              :step="10"
              style="width: 100%"
              controls-position="right"
          />
        </el-form-item>

        <div v-if="selectedWorkOrder" class="order-info">
          <div class="info-item">
            <span>工单计划数量</span>
            <strong>{{ selectedWorkOrder.plannedQty }}</strong>
          </div>
          <div class="info-item">
            <span>工单编号</span>
            <strong>{{ selectedWorkOrder.orderCode }}</strong>
          </div>
          <p>注意：批次计划数量不能超过该工单的剩余可分配数量，最终以服务器校验为准。</p>
        </div>
      </el-form>

      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCreate">
          确认创建
        </el-button>
      </template>
    </el-dialog>

    <!-- 编辑批次弹窗 -->
    <el-dialog
        v-model="editVisible"
        title="编辑生产批次"
        width="520px"
        destroy-on-close
    >
      <el-form
          ref="editFormRef"
          :model="editForm"
          :rules="editRules"
          label-width="110px"
      >
        <el-form-item label="批次编号">
          <el-input v-model="editForm.lotCode" disabled />
        </el-form-item>

        <el-form-item label="所属工单">
          <el-input v-model="editForm.workOrderCode" disabled />
        </el-form-item>

        <el-form-item label="计划数量" prop="plannedQty">
          <el-input-number
              v-model="editForm.plannedQty"
              :min="1"
              :precision="0"
              style="width: 100%"
              controls-position="right"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitEdit">
          保存修改
        </el-button>
      </template>
    </el-dialog>

    <!-- 批次详情抽屉 -->
    <el-drawer
        v-model="detailVisible"
        title="生产批次详情"
        size="520px"
    >
      <div v-if="currentLot" class="detail-content">
        <div class="detail-title">
          <div>
            <h3>{{ currentLot.lotCode }}</h3>
            <span>{{ currentLot.workOrderCode }}</span>
          </div>
          <el-tag :type="getStatusType(currentLot.status)">
            {{ getStatusText(currentLot.status) }}
          </el-tag>
        </div>

        <div class="detail-section">
          <h4>批次基本信息</h4>
          <div class="detail-grid">
            <div class="detail-item">
              <span>批次编号</span>
              <strong>{{ currentLot.lotCode }}</strong>
            </div>
            <div class="detail-item">
              <span>所属工单</span>
              <strong>{{ currentLot.workOrderCode || '-' }}</strong>
            </div>
            <div class="detail-item">
              <span>计划数量</span>
              <strong>{{ currentLot.plannedQty ?? 0 }}</strong>
            </div>
            <div class="detail-item">
              <span>批次状态</span>
              <strong>{{ getStatusText(currentLot.status) }}</strong>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4>生产执行数据</h4>
          <div class="detail-grid">
            <div class="detail-item">
              <span>投入数量</span>
              <strong>{{ currentLot.inputQty ?? 0 }}</strong>
            </div>
            <div class="detail-item">
              <span>完成数量</span>
              <strong>{{ currentLot.completedQty ?? 0 }}</strong>
            </div>
            <div class="detail-item">
              <span>良品数量</span>
              <strong>{{ currentLot.goodQty ?? 0 }}</strong>
            </div>
            <div class="detail-item">
              <span>超产数量</span>
              <strong>
                <el-tag
                    v-if="getOverproductionQty(currentLot) > 0"
                    type="warning"
                >
                  超产 +{{ getOverproductionQty(currentLot) }}
                </el-tag>
                <el-tag v-else type="info">
                  {{ getOverproductionQty(currentLot) }}
                </el-tag>
              </strong>
            </div>

            <div class="detail-item">
              <span>不良品数量</span>
              <strong>{{ currentLot.defectQty ?? 0 }}</strong>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4>时间信息</h4>
          <div class="detail-grid">
            <div class="detail-item">
              <span>创建时间</span>
              <strong>{{ formatDate(currentLot.createdAt) }}</strong>
            </div>
            <div class="detail-item">
              <span>开始时间</span>
              <strong>{{ formatDate(currentLot.startedAt) }}</strong>
            </div>
            <div class="detail-item">
              <span>完成时间</span>
              <strong>{{ formatDate(currentLot.completedAt) }}</strong>
            </div>
            <div class="detail-item">
              <span>更新时间</span>
              <strong>{{ formatDate(currentLot.updatedAt) }}</strong>
            </div>
          </div>
        </div>

        <div class="detail-tip">
          实际投入、完成、良品和不良品数量由后续生产执行及质量报工业务更新，不在批次编辑中直接修改。
        </div>
      </div>
    </el-drawer>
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

import request from '../../api/request'

import {
  getProductionLotsApi,
  getProductionLotByIdApi,
  createProductionLotApi,
  updateProductionLotApi,
  startProductionLotApi,
  holdProductionLotApi,
  resumeProductionLotApi,
  deleteProductionLotApi
} from '../../api/productionLots'

// 数据
const lots = ref([])
const workOrders = ref([])
const loading = ref(false)
const submitting = ref(false)

// 筛选
const keyword = ref('')
const statusFilter = ref('')

// 弹窗
const createVisible = ref(false)
const editVisible = ref(false)
const detailVisible = ref(false)

// 表单
const createFormRef = ref(null)
const editFormRef = ref(null)

const createForm = ref({
  workOrderId: null,
  plannedQty: 1
})

const editForm = ref({
  id: null,
  lotCode: '',
  workOrderCode: '',
  plannedQty: 1
})

const currentLot = ref(null)

// 表单校验
const formRules = {
  workOrderId: [
    { required: true, message: '请选择生产工单', trigger: 'change' }
  ],
  plannedQty: [
    { required: true, message: '请输入批次计划数量', trigger: 'blur' },
    { type: 'number', min: 1, message: '计划数量必须大于0', trigger: 'change' }
  ]
}

const editRules = {
  plannedQty: [
    { required: true, message: '请输入批次计划数量', trigger: 'blur' },
    { type: 'number', min: 1, message: '计划数量必须大于0', trigger: 'change' }
  ]
}

// 处理统一响应格式
function getPayload(response) {
  const result = response?.data ?? response

  if (result && typeof result === 'object' && 'code' in result) {
    if (result.code !== 200) {
      throw new Error(result.message || '请求失败')
    }
    return result.data
  }

  return result
}

// 查询数据
async function loadData() {
  loading.value = true

  try {
    const [lotResponse, orderResponse] = await Promise.all([
      getProductionLotsApi(),
      request({
        url: '/work-orders',
        method: 'get'
      })
    ])

    const lotData = getPayload(lotResponse)
    const orderData = getPayload(orderResponse)

    lots.value = Array.isArray(lotData) ? lotData : []
    workOrders.value = Array.isArray(orderData) ? orderData : []
  } catch (error) {
    ElMessage.error(error.message || '生产批次数据加载失败')
  } finally {
    loading.value = false
  }
}

// 可创建批次的工单
const availableWorkOrders = computed(() => {
  return workOrders.value.filter(order =>
      ['CREATED', 'IN_PROGRESS'].includes(order.status)
  )
})

// 当前选择的工单
const selectedWorkOrder = computed(() => {
  return availableWorkOrders.value.find(
      order => order.id === createForm.value.workOrderId
  )
})

// 筛选后的批次
const filteredLots = computed(() => {
  return lots.value.filter(lot => {
    const text = keyword.value.trim().toLowerCase()

    const matchesKeyword =
        !text ||
        lot.lotCode?.toLowerCase().includes(text) ||
        lot.workOrderCode?.toLowerCase().includes(text)

    const matchesStatus =
        !statusFilter.value || lot.status === statusFilter.value

    return matchesKeyword && matchesStatus
  })
})

// 计算批次超产数量
function getOverproductionQty(lot) {
  const goodQty = Number(lot?.goodQty ?? 0)
  const plannedQty = Number(lot?.plannedQty ?? 0)

  return Math.max(0, goodQty - plannedQty)
}

// 状态统计
function countByStatus(status) {
  return lots.value.filter(lot => lot.status === status).length
}

// 状态文本
function getStatusText(status) {
  const map = {
    CREATED: '待生产',
    IN_PROGRESS: '生产中',
    HOLD: '已暂停',
    COMPLETED: '已完成'
  }

  return map[status] || status || '未知'
}

// 状态标签类型
function getStatusType(status) {
  const map = {
    CREATED: 'info',
    IN_PROGRESS: 'success',
    HOLD: 'warning',
    COMPLETED: ''
  }

  return map[status] || 'info'
}

// 时间格式化
function formatDate(value) {
  if (!value) return '-'

  return String(value).replace('T', ' ').substring(0, 19)
}

// 工单变化
function handleWorkOrderChange() {
  createForm.value.plannedQty = 1
}

// 打开创建弹窗
function openCreateDialog() {
  createForm.value = {
    workOrderId: null,
    plannedQty: 1
  }

  createVisible.value = true
}

// 提交创建
async function submitCreate() {
  try {
    await createFormRef.value.validate()

    submitting.value = true

    await createProductionLotApi({
      workOrderId: createForm.value.workOrderId,
      plannedQty: createForm.value.plannedQty
    })

    ElMessage.success('生产批次创建成功')
    createVisible.value = false

    await loadData()
  } catch (error) {
    if (error !== false) {
      ElMessage.error(error.message || '生产批次创建失败')
    }
  } finally {
    submitting.value = false
  }
}

// 打开编辑弹窗
function openEditDialog(row) {
  editForm.value = {
    id: row.id,
    lotCode: row.lotCode,
    workOrderCode: row.workOrderCode,
    plannedQty: row.plannedQty
  }

  editVisible.value = true
}

// 提交编辑
async function submitEdit() {
  try {
    await editFormRef.value.validate()

    submitting.value = true

    await updateProductionLotApi(editForm.value.id, {
      plannedQty: editForm.value.plannedQty
    })

    ElMessage.success('生产批次修改成功')
    editVisible.value = false

    await loadData()
  } catch (error) {
    if (error !== false) {
      ElMessage.error(error.message || '生产批次修改失败')
    }
  } finally {
    submitting.value = false
  }
}

// 查看详情
async function openDetail(row) {
  try {
    const response = await getProductionLotByIdApi(row.id)
    currentLot.value = getPayload(response)
    detailVisible.value = true
  } catch (error) {
    ElMessage.error(error.message || '批次详情加载失败')
  }
}

// 启动生产
async function handleStart(row) {
  try {
    await ElMessageBox.confirm(
        `确定启动批次 ${row.lotCode} 吗？`,
        '启动生产',
        { type: 'warning' }
    )

    await startProductionLotApi(row.id)

    ElMessage.success('批次已启动')
    await loadData()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error.message || '启动失败')
    }
  }
}

// 暂停生产
async function handleHold(row) {
  try {
    await ElMessageBox.confirm(
        `确定暂停批次 ${row.lotCode} 吗？`,
        '暂停生产',
        { type: 'warning' }
    )

    await holdProductionLotApi(row.id)

    ElMessage.success('批次已暂停')
    await loadData()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error.message || '暂停失败')
    }
  }
}

// 恢复生产
async function handleResume(row) {
  try {
    await ElMessageBox.confirm(
        `确定恢复批次 ${row.lotCode} 的生产吗？`,
        '恢复生产',
        { type: 'warning' }
    )

    await resumeProductionLotApi(row.id)

    ElMessage.success('批次已恢复')
    await loadData()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error.message || '恢复失败')
    }
  }
}

// 删除批次
async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
        `确定删除批次 ${row.lotCode} 吗？删除后无法恢复。`,
        '删除生产批次',
        { type: 'warning' }
    )

    await deleteProductionLotApi(row.id)

    ElMessage.success('生产批次删除成功')
    await loadData()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.production-lots-page {
  min-height: 100%;
  padding: 28px 30px;
  background: #f5f7fb;
  color: #25334a;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.page-header h2 {
  margin: 0 0 8px;
  font-size: 23px;
  font-weight: 650;
}

.page-header p {
  margin: 0;
  color: #8793a5;
  font-size: 13px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
  margin-bottom: 22px;
}

.stat-card {
  padding: 22px 24px;
  background: #fff;
  border: 1px solid #edf0f5;
  border-radius: 10px;
}

.stat-label {
  color: #7c899c;
  font-size: 13px;
}

.stat-value {
  margin: 12px 0 7px;
  font-size: 29px;
  font-weight: 650;
  color: #25334a;
}

.stat-desc {
  color: #a0aaba;
  font-size: 12px;
}

.content-card {
  background: #fff;
  border: 1px solid #edf0f5;
  border-radius: 10px;
  margin-bottom: 20px;
}

.filter-card {
  padding: 18px 20px;
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 14px;
}

.search-input {
  width: 310px;
}

.status-select {
  width: 150px;
}

.table-card {
  padding: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.card-header h3 {
  margin: 0 0 7px;
  font-size: 16px;
  font-weight: 600;
}

.card-header span {
  color: #98a2b2;
  font-size: 12px;
}

.lot-code {
  color: #3478d4;
  font-weight: 600;
}

.action-buttons {
  display: flex;
  align-items: center;
  gap: 3px;
  flex-wrap: wrap;
}

.order-info {
  margin: 4px 0 10px 110px;
  padding: 14px;
  background: #f6f8fc;
  border-radius: 6px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 9px;
  font-size: 13px;
}

.info-item span {
  color: #8793a5;
}

.info-item strong {
  color: #34445c;
}

.order-info p {
  margin: 10px 0 0;
  color: #d18b32;
  font-size: 12px;
  line-height: 1.6;
}

.detail-content {
  padding: 0 5px;
}

.detail-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 0 22px;
  border-bottom: 1px solid #edf0f5;
}

.detail-title h3 {
  margin: 0 0 8px;
  font-size: 19px;
}

.detail-title span {
  color: #8793a5;
  font-size: 13px;
}

.detail-section {
  padding: 22px 0;
  border-bottom: 1px solid #edf0f5;
}

.detail-section h4 {
  margin: 0 0 18px;
  font-size: 15px;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.detail-item span {
  color: #8793a5;
  font-size: 12px;
}

.detail-item strong {
  color: #34445c;
  font-size: 14px;
  font-weight: 550;
  word-break: break-word;
}

.detail-tip {
  margin-top: 20px;
  padding: 14px;
  background: #f4f7fc;
  border-radius: 6px;
  color: #7d8da5;
  font-size: 12px;
  line-height: 1.7;
}

@media (max-width: 1000px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 650px) {
  .production-lots-page {
    padding: 18px 14px;
  }

  .page-header {
    align-items: flex-start;
    gap: 12px;
  }

  .stats-grid {
    grid-template-columns: 1fr 1fr;
    gap: 10px;
  }

  .stat-card {
    padding: 16px;
  }

  .filter-row {
    flex-wrap: wrap;
  }

  .search-input,
  .status-select {
    width: 100%;
  }

  .table-card {
    padding: 14px;
  }
}
</style>
