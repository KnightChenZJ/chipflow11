
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h2>工艺路线管理</h2>
        <p>维护芯片产品生产工艺路线，管理产品与工艺路线的关联关系</p>
      </div>

      <el-button type="primary" @click="openCreateDialog">
        <el-icon><Plus /></el-icon>
        新增工艺路线
      </el-button>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-row">
      <el-card shadow="never" class="stat-card">
        <div class="stat-label">工艺路线总数</div>
        <div class="stat-value">{{ routes.length }}</div>
      </el-card>

      <el-card shadow="never" class="stat-card">
        <div class="stat-label">启用路线</div>
        <div class="stat-value success">{{ activeCount }}</div>
      </el-card>

      <el-card shadow="never" class="stat-card">
        <div class="stat-label">停用路线</div>
        <div class="stat-value muted">{{ inactiveCount }}</div>
      </el-card>
    </div>

    <!-- 工艺路线列表 -->
    <el-card shadow="never" class="table-card">
      <div class="toolbar">
        <el-input
            v-model="keyword"
            placeholder="搜索路线编号或路线名称"
            clearable
            style="width: 300px"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>

        <el-button @click="loadRoutes">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>

      <el-table
          :data="filteredRoutes"
          v-loading="loading"
          stripe
          style="width: 100%"
          empty-text="暂无工艺路线数据"
      >
        <el-table-column prop="id" label="ID" width="75" />

        <el-table-column
            prop="routeCode"
            label="路线编号"
            min-width="145"
        />

        <el-table-column
            prop="routeName"
            label="路线名称"
            min-width="180"
        />

        <el-table-column
            prop="productName"
            label="关联产品"
            min-width="170"
        >
          <template #default="{ row }">
            {{ row.productName || `产品ID：${row.productId}` }}
          </template>
        </el-table-column>

        <el-table-column
            prop="description"
            label="路线描述"
            min-width="200"
            show-overflow-tooltip
        />

        <el-table-column label="状态" width="105">
          <template #default="{ row }">
            <el-tag :type="isActive(row) ? 'success' : 'info'">
              {{ isActive(row) ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column
            prop="createdAt"
            label="创建时间"
            min-width="175"
        />

        <el-table-column
            label="操作"
            width="270"
            fixed="right"
        >
          <template #default="{ row }">



            <el-button
                type="primary"
                link
                @click="openVersionDialog(row)"
            >
              版本管理
            </el-button>

            <el-button
                type="primary"
                link
                @click="openEditDialog(row)"
            >
              编辑
            </el-button>

            <el-button
                v-if="isActive(row)"
                type="danger"
                link
                @click="handleDisable(row)"
            >
              停用
            </el-button>

          </template>
        </el-table-column>
      </el-table>
      <div class="table-footer">
        共 {{ filteredRoutes.length }} 条工艺路线记录
      </div>
    </el-card>

    <!-- 新增 / 编辑工艺路线弹窗 -->
    <el-dialog
        v-model="dialogVisible"
        :title="isEdit ? '编辑工艺路线' : '新增工艺路线'"
        width="560px"
        destroy-on-close
    >
      <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="110px"
      >
        <el-form-item label="路线编号" prop="routeCode">
          <el-input
              v-model="form.routeCode"
              maxlength="50"
              show-word-limit
              placeholder="请输入工艺路线编号"
          />
        </el-form-item>

        <el-form-item label="路线名称" prop="routeName">
          <el-input
              v-model="form.routeName"
              maxlength="100"
              show-word-limit
              placeholder="请输入工艺路线名称"
          />
        </el-form-item>

        <el-form-item label="关联产品" prop="productId">
          <el-select
              v-model="form.productId"
              placeholder="请选择关联产品"
              filterable
              style="width: 100%"
          >
            <el-option
                v-for="item in products"
                :key="item.id"
                :label="`${item.productCode} - ${item.productName}`"
                :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="路线描述" prop="description">
          <el-input
              v-model="form.description"
              type="textarea"
              :rows="4"
              maxlength="500"
              show-word-limit
              placeholder="请输入工艺路线描述"
          />
        </el-form-item>

        <el-form-item
            v-if="isEdit"
            label="路线状态"
            prop="status"
        >
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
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

    <!-- 工艺路线版本管理弹窗 -->
    <el-dialog
        v-model="versionDialogVisible"
        :title="`版本管理 - ${selectedRoute?.routeName || ''}`"
        width="1050px"
        top="5vh"
        destroy-on-close
        class="version-dialog"
    >
      <div class="version-header">
        <div class="route-info">
          <div>
            <span class="info-label">路线编号：</span>
            <strong>{{ selectedRoute?.routeCode }}</strong>
          </div>
          <div>
            <span class="info-label">关联产品：</span>
            <strong>
              {{ selectedRoute?.productName || `产品ID：${selectedRoute?.productId}` }}
            </strong>
          </div>
        </div>

        <el-button
            type="primary"
            @click="openVersionCreateDialog"
        >
          <el-icon><Plus /></el-icon>
          新增版本
        </el-button>
      </div>

      <!-- 版本统计 -->
      <div class="version-stats">
        <div class="version-stat-item">
          <span>全部版本</span>
          <strong>{{ versions.length }}</strong>
        </div>

        <div class="version-stat-item">
          <span>草稿</span>
          <strong class="warning-text">{{ draftCount }}</strong>
        </div>

        <div class="version-stat-item">
          <span>已发布</span>
          <strong class="success-text">{{ releasedCount }}</strong>
        </div>

        <div class="version-stat-item">
          <span>已废弃</span>
          <strong class="muted-text">{{ obsoleteCount }}</strong>
        </div>
      </div>

      <!-- 版本列表 -->
      <el-table
          :data="versions"
          v-loading="versionLoading"
          stripe
          style="width: 100%"
          empty-text="当前工艺路线还没有版本，请创建第一个版本"
      >
        <el-table-column prop="id" label="ID" width="65" />

        <el-table-column
            prop="versionNo"
            label="版本号"
            min-width="110"
        >
          <template #default="{ row }">
            <strong>{{ row.versionNo }}</strong>
          </template>
        </el-table-column>

        <el-table-column label="版本状态" width="110">
          <template #default="{ row }">
            <el-tag :type="getVersionStatusType(row.status)">
              {{ getVersionStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column
            prop="effectiveFrom"
            label="生效时间"
            min-width="165"
        >
          <template #default="{ row }">
            {{ formatDateTime(row.effectiveFrom) }}
          </template>
        </el-table-column>

        <el-table-column
            prop="effectiveTo"
            label="失效时间"
            min-width="165"
        >
          <template #default="{ row }">
            {{ formatDateTime(row.effectiveTo) }}
          </template>
        </el-table-column>

        <el-table-column
            prop="releasedAt"
            label="发布时间"
            min-width="165"
        >
          <template #default="{ row }">
            {{ formatDateTime(row.releasedAt) }}
          </template>
        </el-table-column>

        <el-table-column
            prop="description"
            label="版本说明"
            min-width="180"
            show-overflow-tooltip
        />

        <el-table-column
            label="操作"
            width="270"
            fixed="right"
        >
          <template #default="{ row }">

            <el-button
                type="primary"
                link
                @click="openStepDialog(row)"
            >
              {{ row.status === 'DRAFT' ? '编辑工序' : '查看工序' }}
            </el-button>
            <el-button
                v-if="row.status === 'DRAFT'"
                type="primary"
                link
                @click="openVersionEditDialog(row)"
            >
              编辑
            </el-button>

            <el-button
                v-if="row.status === 'DRAFT'"
                type="success"
                link
                @click="handleReleaseVersion(row)"
            >
              发布
            </el-button>

            <el-button
                v-if="row.status === 'RELEASED'"
                type="danger"
                link
                @click="handleObsoleteVersion(row)"
            >
              废弃
            </el-button>

            <el-tag
                v-if="row.status === 'OBSOLETE'"
                type="info"
                size="small"
            >
              已归档
            </el-tag>
          </template>
        </el-table-column>
      </el-table>

      <div class="version-footer">
        共 {{ versions.length }} 个版本
      </div>

      <template #footer>
        <el-button @click="versionDialogVisible = false">
          关闭
        </el-button>
      </template>



      <!-- 工序管理弹窗 -->
      <el-dialog
          v-model="stepDialogVisible"
          :title="`工序管理 - ${selectedVersion?.versionNo || ''}`"
          width="1000px"
          append-to-body
          destroy-on-close
      >
        <div class="version-header">
          <div>
            <el-tag :type="getVersionStatusType(selectedVersion?.status)">
              {{ getVersionStatusText(selectedVersion?.status) }}
            </el-tag>
            <span class="form-tip">
        {{ selectedVersion?.status === 'DRAFT'
                ? '草稿版本可以新增、修改和删除工序'
                : '已发布或已废弃版本仅允许查看工序' }}
      </span>
          </div>

          <el-button
              v-if="selectedVersion?.status === 'DRAFT'"
              type="primary"
              @click="openStepCreateDialog"
          >
            <el-icon><Plus /></el-icon>
            新增工序
          </el-button>
        </div>

        <el-table
            :data="steps"
            v-loading="stepLoading"
            stripe
            empty-text="当前版本还没有工序"
        >
          <el-table-column prop="sequenceNo" label="顺序" width="75" />

          <el-table-column prop="stepCode" label="工序编号" min-width="120" />

          <el-table-column prop="stepName" label="工序名称" min-width="150" />

          <el-table-column
              prop="standardDurationMinutes"
              label="标准工时（分钟）"
              width="145"
          >
            <template #default="{ row }">
              {{ row.standardDurationMinutes ?? '-' }}
            </template>
          </el-table-column>

          <el-table-column
              prop="requiredEquipmentType"
              label="所需设备类型"
              min-width="140"
          >
            <template #default="{ row }">
              {{ row.requiredEquipmentType || '-' }}
            </template>
          </el-table-column>

          <el-table-column label="质量检查点" width="115">
            <template #default="{ row }">
              <el-tag :type="row.isQualityCheckpoint === 1 ? 'success' : 'info'">
                {{ row.isQualityCheckpoint === 1 ? '是' : '否' }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="130" fixed="right">
            <template #default="{ row }">
              <template v-if="selectedVersion?.status === 'DRAFT'">
                <el-button type="primary" link @click="openStepEditDialog(row)">
                  编辑
                </el-button>
                <el-button type="danger" link @click="handleDeleteStep(row)">
                  删除
                </el-button>
              </template>
              <el-tag v-else type="info" size="small">只读</el-tag>
            </template>
          </el-table-column>
        </el-table>

        <template #footer>
          <el-button @click="stepDialogVisible = false">关闭</el-button>
        </template>
      </el-dialog>

      <!-- 新增 / 编辑工序弹窗 -->
      <el-dialog
          v-model="stepFormVisible"
          :title="stepIsEdit ? '编辑工序' : '新增工序'"
          width="600px"
          append-to-body
          destroy-on-close
      >
        <el-form
            ref="stepFormRef"
            :model="stepForm"
            :rules="stepRules"
            label-width="120px"
        >
          <el-form-item label="工序编号" prop="stepCode">
            <el-input
                v-model="stepForm.stepCode"
                maxlength="50"
                placeholder="请输入工序编号"
            />
          </el-form-item>

          <el-form-item label="工序名称" prop="stepName">
            <el-input
                v-model="stepForm.stepName"
                maxlength="100"
                placeholder="请输入工序名称"
            />
          </el-form-item>

          <el-form-item label="工序顺序" prop="sequenceNo">
            <el-input-number
                v-model="stepForm.sequenceNo"
                :min="1"
                :precision="0"
                style="width: 100%"
            />
          </el-form-item>

          <el-form-item label="标准工时" prop="standardDurationMinutes">
            <el-input-number
                v-model="stepForm.standardDurationMinutes"
                :min="1"
                :precision="0"
                style="width: 100%"
                placeholder="分钟"
            />
          </el-form-item>

          <el-form-item label="所需设备类型" prop="requiredEquipmentType">
            <el-input
                v-model="stepForm.requiredEquipmentType"
                maxlength="50"
                placeholder="例如：贴片机、键合机"
            />
          </el-form-item>

          <el-form-item label="质量检查点" prop="isQualityCheckpoint">
            <el-radio-group v-model="stepForm.isQualityCheckpoint">
              <el-radio :value="1">是</el-radio>
              <el-radio :value="0">否</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="工序描述" prop="description">
            <el-input
                v-model="stepForm.description"
                type="textarea"
                :rows="3"
                maxlength="500"
                show-word-limit
                placeholder="请输入工序说明"
            />
          </el-form-item>
        </el-form>

        <template #footer>
          <el-button @click="stepFormVisible = false">取消</el-button>
          <el-button
              type="primary"
              :loading="stepSaving"
              @click="handleStepSubmit"
          >
            保存工序
          </el-button>
        </template>
      </el-dialog>

    </el-dialog>

    <!-- 新增 / 编辑版本弹窗 -->
    <el-dialog
        v-model="versionFormVisible"
        :title="versionIsEdit ? '编辑工艺路线版本' : '新增工艺路线版本'"
        width="560px"
        append-to-body
        destroy-on-close
    >
      <el-form
          ref="versionFormRef"
          :model="versionForm"
          :rules="versionRules"
          label-width="110px"
      >
        <el-form-item label="版本号" prop="versionNo">
          <el-input
              v-model="versionForm.versionNo"
              maxlength="20"
              show-word-limit
              placeholder="例如：V1.0"
          />
        </el-form-item>

        <el-form-item label="生效时间" prop="effectiveFrom">
          <el-date-picker
              v-model="versionForm.effectiveFrom"
              type="datetime"
              value-format="YYYY-MM-DDTHH:mm:ss"
              placeholder="请选择生效时间"
              style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="失效时间" prop="effectiveTo">
          <el-date-picker
              v-model="versionForm.effectiveTo"
              type="datetime"
              value-format="YYYY-MM-DDTHH:mm:ss"
              placeholder="请选择失效时间"
              style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="版本说明" prop="description">
          <el-input
              v-model="versionForm.description"
              type="textarea"
              :rows="4"
              maxlength="500"
              show-word-limit
              placeholder="请输入本版本的工艺变更说明"
          />
        </el-form-item>

        <el-form-item v-if="versionIsEdit" label="当前状态">
          <el-tag type="warning">草稿</el-tag>
          <span class="form-tip">只有草稿版本允许编辑</span>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="versionFormVisible = false">
          取消
        </el-button>

        <el-button
            type="primary"
            :loading="versionSaving"
            @click="handleVersionSubmit"
        >
          保存版本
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
  getProcessRoutesApi,
  createProcessRouteApi,
  updateProcessRouteApi,
  disableProcessRouteApi
} from '../../api/processRoutes'

import { getProductsApi } from '../../api/products'

import {
  getProcessRouteVersionsApi,
  createProcessRouteVersionApi,
  updateProcessRouteVersionApi,
  releaseProcessRouteVersionApi,
  obsoleteProcessRouteVersionApi
} from '../../api/processRouteVersions'
import {
  getProcessStepsApi,
  createProcessStepApi,
  updateProcessStepApi,
  deleteProcessStepApi
} from '../../api/processSteps'



// ==================== 工艺路线数据 ====================

const routes = ref([])
const products = ref([])

const loading = ref(false)
const saving = ref(false)

const keyword = ref('')

// ==================== 工艺路线表单 ====================

const dialogVisible = ref(false)
const isEdit = ref(false)
const editingId = ref(null)
const formRef = ref(null)

const emptyForm = () => ({
  routeCode: '',
  routeName: '',
  productId: null,
  description: '',
  status: 1
})

const form = ref(emptyForm())

const rules = {
  routeCode: [
    {
      required: true,
      message: '请输入工艺路线编号',
      trigger: 'blur'
    }
  ],
  routeName: [
    {
      required: true,
      message: '请输入工艺路线名称',
      trigger: 'blur'
    }
  ],
  productId: [
    {
      required: true,
      message: '请选择关联产品',
      trigger: 'change'
    }
  ]
}

// ==================== 版本管理数据 ====================

const versionDialogVisible = ref(false)
const versionLoading = ref(false)

const selectedRoute = ref(null)
const versions = ref([])

// ==================== 工序管理数据 ====================

const stepDialogVisible = ref(false)
const stepLoading = ref(false)

const selectedVersion = ref(null)
const steps = ref([])

// ==================== 工序表单数据 ====================

const stepFormVisible = ref(false)
const stepSaving = ref(false)
const stepIsEdit = ref(false)
const editingStepId = ref(null)
const stepFormRef = ref(null)

const emptyStepForm = () => ({
  stepCode: '',
  stepName: '',
  sequenceNo: 1,
  description: '',
  standardDurationMinutes: null,
  requiredEquipmentType: '',
  isQualityCheckpoint: 0
})

const stepForm = ref(emptyStepForm())

const stepRules = {
  stepCode: [
    {
      required: true,
      message: '请输入工序编码',
      trigger: 'blur'
    }
  ],
  stepName: [
    {
      required: true,
      message: '请输入工序名称',
      trigger: 'blur'
    }
  ],
  sequenceNo: [
    {
      required: true,
      message: '请输入工序顺序',
      trigger: 'change'
    }
  ]
}

// ==================== 版本表单 ====================

const versionFormVisible = ref(false)
const versionSaving = ref(false)
const versionIsEdit = ref(false)

const editingVersionId = ref(null)
const versionFormRef = ref(null)

const emptyVersionForm = () => ({
  versionNo: '',
  description: '',
  effectiveFrom: '',
  effectiveTo: ''
})

const versionForm = ref(emptyVersionForm())

const versionRules = {
  versionNo: [
    {
      required: true,
      message: '请输入版本号',
      trigger: 'blur'
    }
  ]
}

// ==================== 通用方法 ====================

function getResponseData(response) {
  if (response?.code !== undefined && response.code !== 200) {
    throw new Error(response.message || '操作失败')
  }

  return response?.data ?? response
}

function isActive(row) {
  return row.status === 1 || row.status === true
}

function formatDateTime(value) {
  if (!value) return '-'

  return String(value).replace('T', ' ')
}

// ==================== 工艺路线统计 ====================

const activeCount = computed(() =>
    routes.value.filter(isActive).length
)

const inactiveCount = computed(() =>
    routes.value.length - activeCount.value
)

// ==================== 版本统计 ====================

const draftCount = computed(() =>
    versions.value.filter(item => item.status === 'DRAFT').length
)

const releasedCount = computed(() =>
    versions.value.filter(item => item.status === 'RELEASED').length
)

const obsoleteCount = computed(() =>
    versions.value.filter(item => item.status === 'OBSOLETE').length
)

// ==================== 搜索 ====================

const filteredRoutes = computed(() => {
  const value = keyword.value.trim().toLowerCase()

  if (!value) return routes.value

  return routes.value.filter(item =>
      String(item.routeCode || '').toLowerCase().includes(value) ||
      String(item.routeName || '').toLowerCase().includes(value) ||
      String(item.productName || '').toLowerCase().includes(value)
  )
})

// ==================== 加载工艺路线 ====================

async function loadRoutes() {
  loading.value = true

  try {
    const response = await getProcessRoutesApi()
    const data = getResponseData(response)

    routes.value = Array.isArray(data) ? data : []
  } catch (error) {
    ElMessage.error(error.message || '工艺路线加载失败')
  } finally {
    loading.value = false
  }
}

// ==================== 加载产品 ====================

async function loadProducts() {
  try {
    const response = await getProductsApi()
    const data = getResponseData(response)

    products.value = Array.isArray(data) ? data : []
  } catch (error) {
    ElMessage.error(error.message || '产品列表加载失败')
  }
}

// ==================== 新增工艺路线 ====================

function openCreateDialog() {
  isEdit.value = false
  editingId.value = null

  form.value = emptyForm()
  dialogVisible.value = true
}

// ==================== 编辑工艺路线 ====================

function openEditDialog(row) {
  isEdit.value = true
  editingId.value = row.id

  form.value = {
    routeCode: row.routeCode ?? '',
    routeName: row.routeName ?? '',
    productId: row.productId ?? null,
    description: row.description ?? '',
    status: row.status ?? 1
  }

  dialogVisible.value = true
}

// ==================== 保存工艺路线 ====================

async function handleSubmit() {
  if (!formRef.value) return

  try {
    await formRef.value.validate()

    saving.value = true

    let data

    if (isEdit.value) {
      data = {
        routeCode: form.value.routeCode,
        routeName: form.value.routeName,
        productId: form.value.productId,
        description: form.value.description,
        status: form.value.status
      }

      await updateProcessRouteApi(editingId.value, data)

      ElMessage.success('工艺路线修改成功')
    } else {
      data = {
        routeCode: form.value.routeCode,
        routeName: form.value.routeName,
        productId: form.value.productId,
        description: form.value.description
      }

      await createProcessRouteApi(data)

      ElMessage.success('工艺路线新增成功')
    }

    dialogVisible.value = false

    await loadRoutes()
  } catch (error) {
    if (error !== false) {
      ElMessage.error(error.message || '保存失败')
    }
  } finally {
    saving.value = false
  }
}

// ==================== 停用工艺路线 ====================

async function handleDisable(row) {
  try {
    await ElMessageBox.confirm(
        `确定停用工艺路线「${row.routeName}」吗？`,
        '停用确认',
        {
          confirmButtonText: '确定停用',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    await disableProcessRouteApi(row.id)

    ElMessage.success('工艺路线停用成功')

    await loadRoutes()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error.message || '停用失败')
    }
  }
}

// ==================== 打开版本管理 ====================

async function openVersionDialog(row) {
  selectedRoute.value = row
  versionDialogVisible.value = true

  await loadVersions(row.id)
}

// ==================== 加载版本列表 ====================

async function loadVersions(routeId) {
  if (!routeId) return

  versionLoading.value = true

  try {
    const response = await getProcessRouteVersionsApi(routeId)
    const data = getResponseData(response)

    versions.value = Array.isArray(data) ? data : []
  } catch (error) {
    versions.value = []
    ElMessage.error(error.message || '版本列表加载失败')
  } finally {
    versionLoading.value = false
  }
}

// ==================== 打开工序管理 ====================

async function openStepDialog(row) {
  selectedVersion.value = row
  steps.value = []
  stepDialogVisible.value = true

  await loadSteps(row.id)
}

// ==================== 加载工序列表 ====================

async function loadSteps(versionId) {
  if (!versionId) return

  stepLoading.value = true

  try {
    const response = await getProcessStepsApi(versionId)
    const data = getResponseData(response)

    steps.value = Array.isArray(data) ? data : []
  } catch (error) {
    steps.value = []
    ElMessage.error(error.message || '工序列表加载失败')
  } finally {
    stepLoading.value = false
  }
}

// ==================== 新增工序 ====================

function openStepCreateDialog() {
  if (selectedVersion.value?.status !== 'DRAFT') {
    ElMessage.warning('只有草稿版本才能新增工序')
    return
  }

  stepIsEdit.value = false
  editingStepId.value = null
  stepForm.value = emptyStepForm()

  stepFormVisible.value = true
}

// ==================== 编辑工序 ====================

function openStepEditDialog(row) {
  if (selectedVersion.value?.status !== 'DRAFT') {
    ElMessage.warning('只有草稿版本才能编辑工序')
    return
  }

  stepIsEdit.value = true
  editingStepId.value = row.id

  stepForm.value = {
    stepCode: row.stepCode ?? '',
    stepName: row.stepName ?? '',
    sequenceNo: row.sequenceNo ?? 1,
    description: row.description ?? '',
    standardDurationMinutes: row.standardDurationMinutes ?? null,
    requiredEquipmentType: row.requiredEquipmentType ?? '',
    isQualityCheckpoint: row.isQualityCheckpoint ?? 0
  }

  stepFormVisible.value = true
}


// ==================== 保存工序 ====================

async function handleStepSubmit() {
  if (!stepFormRef.value || !selectedVersion.value) return

  if (selectedVersion.value.status !== 'DRAFT') {
    ElMessage.warning('只有草稿版本才能修改工序')
    return
  }

  try {
    await stepFormRef.value.validate()

    stepSaving.value = true

    const data = {
      stepCode: stepForm.value.stepCode,
      stepName: stepForm.value.stepName,
      sequenceNo: stepForm.value.sequenceNo,
      description: stepForm.value.description,
      standardDurationMinutes: stepForm.value.standardDurationMinutes,
      requiredEquipmentType: stepForm.value.requiredEquipmentType,
      isQualityCheckpoint: stepForm.value.isQualityCheckpoint
    }

    if (stepIsEdit.value) {
      await updateProcessStepApi(editingStepId.value, data)
      ElMessage.success('工序修改成功')
    } else {
      await createProcessStepApi(selectedVersion.value.id, data)
      ElMessage.success('工序新增成功')
    }

    stepFormVisible.value = false

    await loadSteps(selectedVersion.value.id)
  } catch (error) {
    if (error !== false) {
      ElMessage.error(error.message || '工序保存失败')
    }
  } finally {
    stepSaving.value = false
  }
}


// ==================== 删除工序 ====================

async function handleDeleteStep(row) {
  if (selectedVersion.value?.status !== 'DRAFT') {
    ElMessage.warning('只有草稿版本才能删除工序')
    return
  }

  try {
    await ElMessageBox.confirm(
        `确定删除工序「${row.stepName}」吗？删除后无法恢复。`,
        '删除确认',
        {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    await deleteProcessStepApi(row.id)

    ElMessage.success('工序删除成功')

    await loadSteps(selectedVersion.value.id)
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error.message || '工序删除失败')
    }
  }
}

// ==================== 版本状态显示 ====================

function getVersionStatusText(status) {
  const statusMap = {
    DRAFT: '草稿',
    RELEASED: '已发布',
    OBSOLETE: '已废弃'
  }

  return statusMap[status] || '未知状态'
}

function getVersionStatusType(status) {
  const typeMap = {
    DRAFT: 'warning',
    RELEASED: 'success',
    OBSOLETE: 'info'
  }

  return typeMap[status] || 'info'
}

// ==================== 新增版本 ====================

function openVersionCreateDialog() {
  versionIsEdit.value = false
  editingVersionId.value = null

  versionForm.value = emptyVersionForm()
  versionFormVisible.value = true
}

// ==================== 编辑草稿版本 ====================

function openVersionEditDialog(row) {
  if (row.status !== 'DRAFT') {
    ElMessage.warning('只有草稿版本允许编辑')
    return
  }

  versionIsEdit.value = true
  editingVersionId.value = row.id

  versionForm.value = {
    versionNo: row.versionNo ?? '',
    description: row.description ?? '',
    effectiveFrom: row.effectiveFrom
        ? String(row.effectiveFrom).slice(0, 19)
        : '',
    effectiveTo: row.effectiveTo
        ? String(row.effectiveTo).slice(0, 19)
        : ''
  }

  versionFormVisible.value = true
}

// ==================== 保存版本 ====================

async function handleVersionSubmit() {
  if (!versionFormRef.value || !selectedRoute.value) return

  try {
    await versionFormRef.value.validate()

    const effectiveFrom = versionForm.value.effectiveFrom
    const effectiveTo = versionForm.value.effectiveTo

    if (
        effectiveFrom &&
        effectiveTo &&
        effectiveFrom > effectiveTo
    ) {
      ElMessage.warning('失效时间不能早于生效时间')
      return
    }

    versionSaving.value = true

    const data = {
      versionNo: versionForm.value.versionNo,
      description: versionForm.value.description,
      effectiveFrom: effectiveFrom || null,
      effectiveTo: effectiveTo || null
    }

    if (versionIsEdit.value) {
      await updateProcessRouteVersionApi(
          editingVersionId.value,
          data
      )

      ElMessage.success('版本修改成功')
    } else {
      await createProcessRouteVersionApi(
          selectedRoute.value.id,
          data
      )

      ElMessage.success('版本创建成功')
    }

    versionFormVisible.value = false

    await loadVersions(selectedRoute.value.id)
  } catch (error) {
    if (error !== false) {
      ElMessage.error(error.message || '版本保存失败')
    }
  } finally {
    versionSaving.value = false
  }
}

// ==================== 发布版本 ====================

async function handleReleaseVersion(row) {
  try {
    await ElMessageBox.confirm(
        `确定发布版本「${row.versionNo}」吗？发布后该版本将不能再编辑。`,
        '发布确认',
        {
          confirmButtonText: '确认发布',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    await releaseProcessRouteVersionApi(row.id)

    ElMessage.success('工艺路线版本发布成功')

    await loadVersions(selectedRoute.value.id)
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error.message || '版本发布失败')
    }
  }
}

// ==================== 废弃版本 ====================

async function handleObsoleteVersion(row) {
  try {
    await ElMessageBox.confirm(
        `确定废弃版本「${row.versionNo}」吗？废弃后该版本将不能继续使用。`,
        '废弃确认',
        {
          confirmButtonText: '确认废弃',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    await obsoleteProcessRouteVersionApi(row.id)

    ElMessage.success('工艺路线版本已废弃')

    await loadVersions(selectedRoute.value.id)
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error.message || '版本废弃失败')
    }
  }
}

// ==================== 初始化 ====================

onMounted(async () => {
  await Promise.all([
    loadRoutes(),
    loadProducts()
  ])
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

.stat-value.success {
  color: #21a675;
}

.stat-value.muted {
  color: #8792a5;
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

/* 版本管理区域 */

.version-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 15px;
  margin-bottom: 22px;
}

.route-info {
  display: flex;
  flex-wrap: wrap;
  gap: 12px 28px;
  color: #17243b;
  font-size: 13px;
}

.info-label {
  color: #8792a5;
}

.version-stats {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 20px;
}

.version-stat-item {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 15px 18px;
  background: #f6f8fb;
  border-radius: 8px;
}

.version-stat-item span {
  color: #8792a5;
  font-size: 13px;
}

.version-stat-item strong {
  font-size: 23px;
  color: #17243b;
}

.version-stat-item .warning-text {
  color: #e6a23c;
}

.version-stat-item .success-text {
  color: #21a675;
}

.version-stat-item .muted-text {
  color: #8792a5;
}

.version-footer {
  padding-top: 16px;
  color: #8792a5;
  font-size: 13px;
}

.form-tip {
  margin-left: 10px;
  color: #8792a5;
  font-size: 12px;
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

  .version-header {
    align-items: flex-start;
    flex-direction: column;
  }

  .version-stats {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
