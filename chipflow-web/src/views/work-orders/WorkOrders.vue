
<template>
  <div class="work-orders-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h2>生产工单</h2>
        <p>管理生产计划、工单执行及生产任务安排</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">
        新增工单
      </el-button>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon blue"><el-icon><Tickets /></el-icon></div>
        <div>
          <div class="stat-label">工单总数</div>
          <div class="stat-value">{{ orders.length }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon orange"><el-icon><Clock /></el-icon></div>
        <div>
          <div class="stat-label">待生产</div>
          <div class="stat-value">{{ countStatus('CREATED') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon green"><el-icon><VideoPlay /></el-icon></div>
        <div>
          <div class="stat-label">生产中</div>
          <div class="stat-value">{{ countStatus('IN_PROGRESS') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon purple"><el-icon><CircleCheck /></el-icon></div>
        <div>
          <div class="stat-label">已完成</div>
          <div class="stat-value">{{ countStatus('COMPLETED') }}</div>
        </div>
      </div>
    </div>

    <!-- 搜索区域 -->
    <div class="filter-card">
      <div class="filter-left">
        <el-input
            v-model="keyword"
            placeholder="搜索工单编号、产品名称"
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
          <el-option label="已完成" value="COMPLETED" />
          <el-option label="已取消" value="CANCELLED" />
        </el-select>
      </div>
      <el-button :icon="Refresh" @click="loadOrders">刷新</el-button>
    </div>

    <!-- 工单表格 -->
    <div class="table-card">
      <div class="table-title">
        <div>
          <h3>工单列表</h3>
          <span>共 {{ filteredOrders.length }} 条记录</span>
        </div>
      </div>

      <el-table
          v-loading="loading"
          :data="pagedOrders"
          stripe
          style="width: 100%"
          empty-text="暂无生产工单"
      >
        <el-table-column prop="orderCode" label="工单编号" min-width="145" fixed />
        <el-table-column prop="productName" label="产品名称" min-width="130" />
        <el-table-column prop="routeName" label="工艺路线" min-width="130" />
        <el-table-column prop="versionNo" label="工艺版本" width="100" />
        <el-table-column prop="productionLineName" label="生产线" min-width="120" />

        <el-table-column label="计划数量" width="100" align="right">
          <template #default="{ row }">
            {{ row.plannedQty ?? 0 }}
          </template>
        </el-table-column>

        <el-table-column label="已投入" width="90" align="right">
          <template #default="{ row }">
            {{ row.inputQty ?? 0 }}
          </template>
        </el-table-column>

        <el-table-column label="已完成" width="90" align="right">
          <template #default="{ row }">
            {{ row.completedQty ?? 0 }}
          </template>
        </el-table-column>

        <!-- 良品数量 -->
        <el-table-column label="良品数量" width="100" align="right">
          <template #default="{ row }">
            {{ row.goodQty ?? 0 }}
          </template>
        </el-table-column>

        <!-- 不良数量 -->
        <el-table-column label="不良数量" width="100" align="right">
          <template #default="{ row }">
            {{ row.defectQty ?? 0 }}
          </template>
        </el-table-column>

        <!-- 超产良品 -->
        <el-table-column label="超产良品" width="100" align="right">
          <template #default="{ row }">
            <el-tag
                v-if="Number(row.overproductionQty || 0) > 0"
                type="success"
                effect="light"
            >
              +{{ row.overproductionQty }}
            </el-tag>
            <span v-else>0</span>
          </template>
        </el-table-column>

        <el-table-column label="计划开始时间" min-width="165">
          <template #default="{ row }">
            {{ formatDate(row.plannedStartAt) }}
          </template>
        </el-table-column>

        <el-table-column label="工单状态" width="105" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" effect="light">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="230" fixed="right">
          <template #default="{ row }">
            <div class="actions">
              <el-button link type="primary" @click="openDetail(row)">详情</el-button>
              <el-button
                  v-if="row.status === 'CREATED'"
                  link
                  type="primary"
                  @click="openEdit(row)"
              >编辑</el-button>
              <el-button
                  v-if="row.status === 'CREATED'"
                  link
                  type="success"
                  @click="startOrder(row)"
              >开始生产</el-button>
              <el-button
                  v-if="row.status === 'CREATED'"
                  link
                  type="danger"
                  @click="cancelOrder(row)"
              >取消</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="filteredOrders.length"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            background
        />
      </div>
    </div>

    <!-- 新建/编辑工单 -->
    <el-dialog
        v-model="formVisible"
        :title="editing ? '编辑生产工单' : '新增生产工单'"
        width="650px"
        destroy-on-close
        @closed="resetForm"
    >
      <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="115px"
          class="order-form"
      >
        <el-form-item label="产品" prop="productId">
          <el-select
              v-model="form.productId"
              placeholder="请选择产品"
              filterable
              style="width: 100%"
              :disabled="editing"
              @change="handleProductChange"
          >
            <el-option
                v-for="item in products"
                :key="item.id"
                :label="`${item.productCode} - ${item.productName}`"
                :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="工艺路线" prop="routeId">
          <el-select
              v-model="form.routeId"
              placeholder="请先选择产品"
              style="width: 100%"
              :disabled="!form.productId || editing"
              @change="handleRouteChange"
          >
            <el-option
                v-for="item in availableRoutes"
                :key="item.id"
                :label="`${item.routeCode} - ${item.routeName}`"
                :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="工艺版本" prop="routeVersionId">
          <el-select
              v-model="form.routeVersionId"
              placeholder="请选择已发布版本"
              style="width: 100%"
              :disabled="!form.routeId"
          >
            <el-option
                v-for="item in availableVersions"
                :key="item.id"
                :label="`${item.versionNo}（已发布）`"
                :value="item.id"
            />
          </el-select>
          <div class="field-tip">仅显示已发布的工艺版本，最终有效期由后端校验。</div>
        </el-form-item>

        <el-form-item label="生产线" prop="productionLineId">
          <el-select
              v-model="form.productionLineId"
              placeholder="请选择生产线"
              style="width: 100%"
          >
            <el-option
                v-for="item in productionLines"
                :key="item.id"
                :label="item.lineName || item.productionLineName || item.lineCode"
                :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="计划生产数量" prop="plannedQty">
          <el-input-number
              v-model="form.plannedQty"
              :min="1"
              :precision="0"
              controls-position="right"
              style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="计划开始时间" prop="plannedStartAt">
          <el-date-picker
              v-model="form.plannedStartAt"
              type="datetime"
              value-format="YYYY-MM-DDTHH:mm:ss"
              placeholder="选择计划开始时间"
              style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="计划结束时间">
          <el-date-picker
              v-model="form.plannedEndAt"
              type="datetime"
              value-format="YYYY-MM-DDTHH:mm:ss"
              placeholder="选择计划结束时间（可选）"
              style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="工单描述">
          <el-input
              v-model="form.description"
              type="textarea"
              :rows="3"
              maxlength="500"
              show-word-limit
              placeholder="请输入工单描述"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">
          {{ editing ? '保存修改' : '创建工单' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 工单详情 -->
    <el-drawer v-model="detailVisible" title="工单详情" size="560px">
      <div v-if="detail" class="detail-content">
        <div class="detail-header">
          <div>
            <div class="detail-code">{{ detail.orderCode }}</div>
            <div class="detail-subtitle">生产工单</div>
          </div>
          <el-tag :type="statusType(detail.status)" size="large">
            {{ statusText(detail.status) }}
          </el-tag>
        </div>

        <el-divider />

        <div class="detail-grid">
          <div class="detail-item">
            <span>产品名称</span>
            <strong>{{ detail.productName || '-' }}</strong>
          </div>
          <div class="detail-item">
            <span>产品编号</span>
            <strong>{{ detail.productCode || '-' }}</strong>
          </div>
          <div class="detail-item">
            <span>工艺路线</span>
            <strong>{{ detail.routeName || '-' }}</strong>
          </div>
          <div class="detail-item">
            <span>工艺版本</span>
            <strong>{{ detail.versionNo || '-' }}</strong>
          </div>
          <div class="detail-item">
            <span>生产线</span>
            <strong>{{ detail.productionLineName || '-' }}</strong>
          </div>
          <div class="detail-item">
            <span>计划生产数量</span>
            <strong>{{ detail.plannedQty ?? 0 }}</strong>
          </div>
          <div class="detail-item">
            <span>已投入数量</span>
            <strong>{{ detail.inputQty ?? 0 }}</strong>
          </div>
          <div class="detail-item">
            <span>已完成数量</span>
            <strong>{{ detail.completedQty ?? 0 }}</strong>
          </div>
          <div class="detail-item">
            <span>合格数量</span>
            <strong>{{ detail.goodQty ?? 0 }}</strong>
          </div>
          <div class="detail-item">
            <span>累计超产良品</span>
            <strong>
              <el-tag
                  v-if="Number(detail.overproductionQty || 0) > 0"
                  type="success"
              >
                +{{ detail.overproductionQty }}
              </el-tag>
              <span v-else>0</span>
            </strong>
          </div>
          <div class="detail-item">
            <span>不合格数量</span>
            <strong>{{ detail.defectQty ?? 0 }}</strong>
          </div>
          <div class="detail-item">
            <span>计划开始时间</span>
            <strong>{{ formatDate(detail.plannedStartAt) }}</strong>
          </div>
          <div class="detail-item">
            <span>计划结束时间</span>
            <strong>{{ formatDate(detail.plannedEndAt) }}</strong>
          </div>
          <div class="detail-item">
            <span>实际开始时间</span>
            <strong>{{ formatDate(detail.actualStartAt) }}</strong>
          </div>
          <div class="detail-item">
            <span>实际结束时间</span>
            <strong>{{ formatDate(detail.actualEndAt) }}</strong>
          </div>
        </div>


        <el-divider />

        <!-- 生产批次明细 -->
        <div class="description-title">生产批次明细</div>

        <el-table
            :data="productionLots"
            stripe
            border
            size="small"
            style="width: 100%"
            empty-text="该工单暂无生产批次"
        >
          <el-table-column
              prop="lotCode"
              label="批次编号"
              min-width="145"
          />

          <el-table-column
              label="计划数量"
              width="90"
              align="right"
          >
            <template #default="{ row }">
              {{ row.plannedQty ?? 0 }}
            </template>
          </el-table-column>

          <el-table-column
              label="实际良品"
              width="90"
              align="right"
          >
            <template #default="{ row }">
              {{ row.goodQty ?? 0 }}
            </template>
          </el-table-column>

          <el-table-column
              label="超产数量"
              width="90"
              align="right"
          >
            <template #default="{ row }">
              <el-tag
                  v-if="Math.max(0, Number(row.goodQty || 0) - Number(row.plannedQty || 0)) > 0"
                  type="success"
                  effect="light"
              >
                +{{ Math.max(0, Number(row.goodQty || 0) - Number(row.plannedQty || 0)) }}
              </el-tag>
              <span v-else>0</span>
            </template>
          </el-table-column>

          <el-table-column
              label="批次状态"
              width="100"
              align="center"
          >
            <template #default="{ row }">
              <el-tag :type="statusType(row.status)" effect="light">
                {{ statusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>

        <el-divider />

        <!-- 工单描述 -->
        <div class="description-title">工单描述</div>
        <p class="detail-description">{{ detail.description || '暂无描述' }}</p>

      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus, Search, Refresh, Tickets, Clock,
  VideoPlay, CircleCheck
} from '@element-plus/icons-vue'

// 当前文件位于 src/views 的子目录时使用 ../../api/request
import request from '../../api/request'

const loading = ref(false)
const submitting = ref(false)
const orders = ref([])
const products = ref([])
const routes = ref([])
const productionLines = ref([])
const availableVersions = ref([])

const keyword = ref('')
const statusFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)

const formVisible = ref(false)
const detailVisible = ref(false)
const editing = ref(false)
const editingId = ref(null)
const formRef = ref(null)
const detail = ref(null)
// 当前工单所属的生产批次
const productionLots = ref([])

const emptyForm = () => ({
  productId: null,
  routeId: null,
  routeVersionId: null,
  productionLineId: null,
  plannedQty: 1,
  plannedStartAt: '',
  plannedEndAt: '',
  description: ''
})

const form = reactive(emptyForm())

const rules = {
  productId: [{ required: true, message: '请选择产品', trigger: 'change' }],
  routeId: [{ required: true, message: '请选择工艺路线', trigger: 'change' }],
  routeVersionId: [{ required: true, message: '请选择工艺版本', trigger: 'change' }],
  productionLineId: [{ required: true, message: '请选择生产线', trigger: 'change' }],
  plannedQty: [{ required: true, message: '请输入计划生产数量', trigger: 'change' }],
  plannedStartAt: [{ required: true, message: '请选择计划开始时间', trigger: 'change' }]
}

// 兼容 Axios 原始响应和项目响应拦截器
function getPayload(response) {
  let result = response?.data ?? response
  if (result && typeof result === 'object' && 'code' in result) {
    if (result.code !== 200) {
      throw new Error(result.message || '请求失败')
    }
    return result.data
  }
  return result
}

async function getData(url) {
  const response = await request.get(url)
  return getPayload(response)
}

async function sendData(method, url, data) {
  const response = method === 'post'
      ? await request.post(url, data)
      : await request.put(url, data)
  return getPayload(response)
}

// 工单列表
async function loadOrders() {
  loading.value = true
  try {
    const data = await getData('/work-orders')
    orders.value = Array.isArray(data) ? data : []
  } catch (error) {
    ElMessage.error(error.message || '工单列表加载失败')
  } finally {
    loading.value = false
  }
}

// 初始化下拉数据
async function loadBaseData() {
  try {
    const [productData, routeData, lineData] = await Promise.all([
      getData('/products'),
      getData('/process-routes'),
      getData('/production-lines/active')
    ])

    products.value = Array.isArray(productData) ? productData : []
    routes.value = Array.isArray(routeData) ? routeData : []
    productionLines.value = Array.isArray(lineData) ? lineData : []
  } catch (error) {
    ElMessage.error(error.message || '基础数据加载失败')
  }
}

// 根据当前产品筛选工艺路线
const availableRoutes = computed(() => {
  return routes.value.filter(route =>
      Number(route.productId) === Number(form.productId) &&
      route.status !== 'DISABLED' &&
      route.status !== 'INACTIVE'
  )
})

async function handleProductChange() {
  form.routeId = null
  form.routeVersionId = null
  availableVersions.value = []
}

async function handleRouteChange(routeId) {
  form.routeVersionId = null
  availableVersions.value = []

  if (!routeId) return

  try {
    const data = await getData(`/process-routes/${routeId}/versions`)
    availableVersions.value = (Array.isArray(data) ? data : [])
        .filter(item => item.status === 'RELEASED')
  } catch (error) {
    ElMessage.error(error.message || '工艺版本加载失败')
  }
}

// 新建
function openCreate() {
  editing.value = false
  editingId.value = null
  Object.assign(form, emptyForm())
  availableVersions.value = []
  formVisible.value = true
}

// 编辑
async function openEdit(row) {
  editing.value = true
  editingId.value = row.id
  Object.assign(form, emptyForm())

  try {
    const data = await getData(`/work-orders/${row.id}`)
    const version = await getData(`/process-route-versions/${data.routeVersionId}`)

    Object.assign(form, {
      productId: data.productId,
      routeId: version.routeId,
      routeVersionId: data.routeVersionId,
      productionLineId: data.productionLineId,
      plannedQty: data.plannedQty,
      plannedStartAt: data.plannedStartAt,
      plannedEndAt: data.plannedEndAt,
      description: data.description || ''
    })

    await handleRouteChange(version.routeId)
    form.routeVersionId = data.routeVersionId
    formVisible.value = true
  } catch (error) {
    ElMessage.error(error.message || '工单信息加载失败')
  }
}

// 提交表单
async function submitForm() {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
    submitting.value = true

    const payload = {
      productId: form.productId,
      routeVersionId: form.routeVersionId,
      productionLineId: form.productionLineId,
      plannedQty: form.plannedQty,
      plannedStartAt: form.plannedStartAt,
      plannedEndAt: form.plannedEndAt || null,
      description: form.description || null
    }

    if (editing.value) {
      await sendData('put', `/work-orders/${editingId.value}`, payload)
      ElMessage.success('工单修改成功')
    } else {
      await sendData('post', '/work-orders', payload)
      ElMessage.success('工单创建成功')
    }

    formVisible.value = false
    await loadOrders()
  } catch (error) {
    if (error !== false) {
      ElMessage.error(error.message || '操作失败，请检查填写内容')
    }
  } finally {
    submitting.value = false
  }
}

// 开始生产
async function startOrder(row) {
  try {
    await ElMessageBox.confirm(
        `确定开始工单 ${row.orderCode} 的生产吗？`,
        '开始生产',
        { type: 'warning', confirmButtonText: '确认开始', cancelButtonText: '取消' }
    )

    await sendData('put', `/work-orders/${row.id}/start`)
    ElMessage.success('工单已开始生产')
    await loadOrders()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error.message || '启动工单失败')
    }
  }
}

// 取消工单
async function cancelOrder(row) {
  try {
    await ElMessageBox.confirm(
        `确定取消工单 ${row.orderCode} 吗？取消后不能恢复。`,
        '取消工单',
        { type: 'warning', confirmButtonText: '确认取消', cancelButtonText: '返回' }
    )

    await sendData('put', `/work-orders/${row.id}/cancel`)
    ElMessage.success('工单已取消')
    await loadOrders()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error.message || '取消工单失败')
    }
  }
}

// 查看详情，同时加载工单所属批次
async function openDetail(row) {
  try {
    const [orderData, lotData] = await Promise.all([
      getData(`/work-orders/${row.id}`),
      getData(`/production-lots/work-order/${row.id}`),
      loadOrders()
    ])

    detail.value = orderData
    productionLots.value = Array.isArray(lotData) ? lotData : []

    detailVisible.value = true
  } catch (error) {
    ElMessage.error(error.message || '工单详情加载失败')
  }
}

// 重置表单
function resetForm() {
  formRef.value?.clearValidate()
}

// 统计
function countStatus(status) {
  return orders.value.filter(item => item.status === status).length
}

// 搜索和筛选
const filteredOrders = computed(() => {
  return orders.value.filter(item => {
    const text = keyword.value.trim().toLowerCase()
    const matchesKeyword = !text ||
        String(item.orderCode || '').toLowerCase().includes(text) ||
        String(item.productName || '').toLowerCase().includes(text)

    const matchesStatus = !statusFilter.value ||
        item.status === statusFilter.value

    return matchesKeyword && matchesStatus
  })
})

const pagedOrders = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredOrders.value.slice(start, start + pageSize.value)
})

function statusText(status) {
  const map = {
    CREATED: '待生产',
    IN_PROGRESS: '生产中',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  }
  return map[status] || status || '未知'
}

function statusType(status) {
  const map = {
    CREATED: 'warning',
    IN_PROGRESS: 'primary',
    COMPLETED: 'success',
    CANCELLED: 'info'
  }
  return map[status] || 'info'
}

function formatDate(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 16)
}

onMounted(async () => {
  await Promise.all([loadOrders(), loadBaseData()])
})
</script>

<style scoped>
.work-orders-page {
  padding: 28px 30px;
  min-height: 100%;
  background: #f5f7fb;
  color: #25334a;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}

.page-header h2 {
  margin: 0;
  font-size: 23px;
  font-weight: 700;
  color: #17243b;
}

.page-header p {
  margin: 9px 0 0;
  color: #8a96a8;
  font-size: 13px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
  margin-bottom: 22px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 22px;
  background: #fff;
  border: 1px solid #edf0f5;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(30, 50, 80, 0.025);
}

.stat-icon {
  width: 46px;
  height: 46px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  font-size: 22px;
}

.stat-icon.blue {
  color: #4389ee;
  background: #edf5ff;
}

.stat-icon.orange {
  color: #e9a23b;
  background: #fff6e9;
}

.stat-icon.green {
  color: #32ad83;
  background: #eaf8f2;
}

.stat-icon.purple {
  color: #8870e8;
  background: #f2efff;
}

.stat-label {
  margin-bottom: 8px;
  color: #8995a7;
  font-size: 13px;
}

.stat-value {
  color: #24334b;
  font-size: 25px;
  font-weight: 700;
}

.filter-card,
.table-card {
  padding: 20px;
  background: #fff;
  border: 1px solid #edf0f5;
  border-radius: 10px;
}

.filter-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 15px;
  margin-bottom: 18px;
}

.filter-left {
  display: flex;
  gap: 12px;
}

.search-input {
  width: 270px;
}

.status-select {
  width: 140px;
}

.table-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
}

.table-title h3 {
  margin: 0 0 7px;
  color: #25334a;
  font-size: 16px;
}

.table-title span {
  color: #9aa5b5;
  font-size: 12px;
}

.actions {
  display: flex;
  align-items: center;
  gap: 4px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  padding-top: 22px;
}

.order-form {
  padding: 8px 15px 0 0;
}

.field-tip {
  width: 100%;
  margin-top: 5px;
  color: #9aa5b5;
  font-size: 12px;
  line-height: 1.5;
}

.detail-content {
  padding: 0 8px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.detail-code {
  color: #24334b;
  font-size: 20px;
  font-weight: 700;
}

.detail-subtitle {
  margin-top: 7px;
  color: #98a3b3;
  font-size: 12px;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 25px 18px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 9px;
  min-width: 0;
}

.detail-item span {
  color: #98a3b3;
  font-size: 12px;
}

.detail-item strong {
  color: #34435a;
  font-size: 14px;
  font-weight: 600;
  overflow-wrap: anywhere;
}

.description-title {
  margin-bottom: 12px;
  color: #34435a;
  font-size: 14px;
  font-weight: 650;
}

.detail-description {
  color: #7f8b9d;
  font-size: 13px;
  line-height: 1.8;
  white-space: pre-wrap;
}

@media (max-width: 1100px) {
  .stats-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .work-orders-page {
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
    padding: 14px;
    gap: 10px;
  }

  .filter-card,
  .filter-left {
    align-items: stretch;
    flex-direction: column;
  }

  .search-input,
  .status-select {
    width: 100%;
  }

  .table-card {
    padding: 12px;
  }

  .pagination {
    overflow-x: auto;
    justify-content: flex-start;
  }
}
</style>
