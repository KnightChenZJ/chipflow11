
<template>
  <div class="equipments-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h2>设备管理</h2>
        <p>管理生产设备档案、设备状态、维护及停用恢复</p>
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
          <el-option label="已分配" value="RESERVED" />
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
        <el-table-column prop="equipmentCode" label="设备编号" min-width="130">
          <template #default="{ row }">
            <span class="equipment-code">{{ row.equipmentCode }}</span>
          </template>
        </el-table-column>

        <el-table-column
            prop="equipmentName"
            label="设备名称"
            min-width="140"
        />

        <el-table-column
            prop="equipmentType"
            label="设备类型"
            min-width="110"
        />

        <el-table-column
            prop="manufacturer"
            label="生产厂家"
            min-width="130"
        />

        <el-table-column prop="model" label="设备型号" min-width="110" />

        <el-table-column label="所属生产线" min-width="150">
          <template #default="{ row }">
            {{ getProductionLineName(row.productionLineId) }}
          </template>
        </el-table-column>

        <el-table-column label="设备状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" effect="light">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="最近维护时间" min-width="160">
          <template #default="{ row }">
            {{ formatDate(row.lastMaintenanceAt) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" fixed="right" min-width="240">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button
                  v-if="row.status === 'IDLE'"
                  link
                  type="warning"
                  :disabled="operationLoadingId === row.id"
                  @click="openMaintenanceDialog(row)"
              >
                维护
              </el-button>

              <el-button
                  v-if="row.status === 'MAINTENANCE'"
                  link
                  type="success"
                  :disabled="operationLoadingId === row.id"
                  @click="openCompleteDialog(row)"
              >
                完成维护
              </el-button>

              <el-button
                  v-if="row.status === 'MAINTENANCE'"
                  link
                  type="primary"
                  @click="openHistoryDialog(row)"
              >
                维护历史
              </el-button>

              <el-button
                  v-if="row.status === 'DISABLED'"
                  link
                  type="success"
                  :disabled="operationLoadingId === row.id"
                  @click="handleRestore(row)"
              >
                恢复使用
              </el-button>

              <el-button
                  v-if="row.status === 'IDLE'"
                  link
                  type="danger"
                  :disabled="operationLoadingId === row.id"
                  @click="handleDisable(row)"
              >
                停用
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

    <!-- 新增设备弹窗 -->
    <el-dialog
        v-model="dialogVisible"
        title="新增设备"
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

        <el-form-item label="云端接入">
          <div class="iotda-form-option">
            <el-switch
                v-model="form.registerIotda"
                active-text="注册至华为云 IoTDA"
                inactive-text="仅本地创建"
            />

            <p class="iotda-form-tip">
              开启后，将自动注册至 ChipFlowEquipment 产品并完成设备绑定。
              设备编号将作为 IoTDA Node ID。
            </p>
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button
            type="primary"
            :loading="submitting"
            @click="handleSubmit"
        >
          保存
        </el-button>
      </template>
    </el-dialog>

    <!-- 华为云 IoTDA 注册凭证弹窗 -->
    <el-dialog
        v-model="credentialsDialogVisible"
        title="华为云设备注册成功"
        width="560px"
        destroy-on-close
        @closed="clearCreatedCredentials"
    >
      <el-alert
          title="请立即复制并保存设备密钥。关闭此窗口后，系统不会再次展示该密钥。"
          type="warning"
          :closable="false"
          show-icon
          class="credential-alert"
      />

      <el-descriptions
          v-if="createdCredentials"
          :column="1"
          border
          class="credential-descriptions"
      >
        <el-descriptions-item label="ChipFlow 设备编号">
          {{ createdCredentials.equipmentCode }}
        </el-descriptions-item>

        <el-descriptions-item label="Product ID">
          {{ createdCredentials.productId }}
        </el-descriptions-item>

        <el-descriptions-item label="Device ID">
          {{ createdCredentials.deviceId }}
        </el-descriptions-item>

        <el-descriptions-item label="Node ID">
          {{ createdCredentials.nodeId }}
        </el-descriptions-item>
      </el-descriptions>

      <div
          v-if="createdCredentials"
          class="credential-secret"
      >
        <div class="credential-secret-label">
          Device Secret
        </div>

        <el-input
            :model-value="createdCredentials.deviceSecret"
            type="password"
            show-password
            readonly
        />

        <el-button
            type="primary"
            :icon="CopyDocument"
            @click="copyDeviceSecret"
        >
          复制设备密钥
        </el-button>
      </div>

      <div class="credential-footer-tip">
        Device Secret 用于 Java 模拟设备连接华为云 IoTDA。
        请将其保存在安全位置，不要提交到 GitHub。
      </div>

      <template #footer>
        <el-button @click="credentialsDialogVisible = false">
          关闭
        </el-button>

        <el-button
            type="primary"
            @click="credentialsDialogVisible = false"
        >
          已保存，完成
        </el-button>
      </template>
    </el-dialog>

    <!-- 开始维护弹窗 -->
    <el-dialog
        v-model="maintenanceDialogVisible"
        title="发起设备维护"
        width="560px"
        destroy-on-close
    >
      <div class="dialog-equipment-info" v-if="selectedEquipment">
        <span>{{ selectedEquipment.equipmentCode }}</span>
        <strong>{{ selectedEquipment.equipmentName }}</strong>
      </div>

      <el-form label-width="100px">
        <el-form-item label="维护类型">
          <el-select
              v-model="maintenanceForm.maintenanceType"
              placeholder="请选择维护类型"
              style="width: 100%"
          >
            <el-option label="日常保养" value="日常保养" />
            <el-option label="预防性维护" value="预防性维护" />
            <el-option label="故障检修" value="故障检修" />
            <el-option label="其他维护" value="其他维护" />
          </el-select>
        </el-form-item>

        <el-form-item label="维护原因">
          <el-input
              v-model="maintenanceForm.maintenanceReason"
              type="textarea"
              :rows="3"
              maxlength="500"
              show-word-limit
              placeholder="请填写本次维护原因"
          />
        </el-form-item>

        <el-form-item label="维护内容">
          <el-input
              v-model="maintenanceForm.maintenanceContent"
              type="textarea"
              :rows="4"
              placeholder="请填写计划维护内容（选填）"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="maintenanceDialogVisible = false">
          取消
        </el-button>
        <el-button
            type="warning"
            :loading="submitting"
            @click="handleStartMaintenance"
        >
          确认开始维护
        </el-button>
      </template>
    </el-dialog>

    <!-- 完成维护弹窗 -->
    <el-dialog
        v-model="completeDialogVisible"
        title="完成设备维护"
        width="520px"
        destroy-on-close
    >
      <div class="dialog-equipment-info" v-if="selectedEquipment">
        <span>{{ selectedEquipment.equipmentCode }}</span>
        <strong>{{ selectedEquipment.equipmentName }}</strong>
      </div>

      <el-form label-width="100px">
        <el-form-item label="维护结果">
          <el-input
              v-model="completeForm.maintenanceResult"
              type="textarea"
              :rows="5"
              maxlength="2000"
              show-word-limit
              placeholder="请填写维护结果，确认设备已具备恢复生产条件"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="completeDialogVisible = false">
          取消
        </el-button>
        <el-button
            type="success"
            :loading="submitting"
            @click="handleCompleteMaintenance"
        >
          确认完成
        </el-button>
      </template>
    </el-dialog>

    <!-- 维护历史弹窗 -->
    <el-dialog
        v-model="historyDialogVisible"
        title="设备维护历史"
        width="900px"
        destroy-on-close
    >
      <div class="dialog-equipment-info" v-if="selectedEquipment">
        <span>{{ selectedEquipment.equipmentCode }}</span>
        <strong>{{ selectedEquipment.equipmentName }}</strong>
      </div>

      <el-table
          v-loading="historyLoading"
          :data="maintenanceRecords"
          stripe
          style="width: 100%"
          empty-text="暂无维护记录"
      >
        <el-table-column prop="maintenanceType" label="维护类型" min-width="110" />

        <el-table-column
            prop="maintenanceReason"
            label="维护原因"
            min-width="160"
            show-overflow-tooltip
        />

        <el-table-column
            prop="maintenanceContent"
            label="维护内容"
            min-width="160"
            show-overflow-tooltip
        />

        <el-table-column
            prop="maintenanceResult"
            label="维护结果"
            min-width="160"
            show-overflow-tooltip
        />

        <el-table-column label="维护人员ID" width="110">
          <template #default="{ row }">
            {{ row.maintenanceBy ?? '-' }}
          </template>
        </el-table-column>

        <el-table-column label="开始时间" min-width="160">
          <template #default="{ row }">
            {{ formatDate(row.startedAt) }}
          </template>
        </el-table-column>

        <el-table-column label="完成时间" min-width="160">
          <template #default="{ row }">
            {{ formatDate(row.completedAt) }}
          </template>
        </el-table-column>

        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'COMPLETED' ? 'success' : 'warning'">
              {{ row.status === 'COMPLETED' ? '已完成' : '维护中' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Search,
  Refresh,
  CopyDocument
} from '@element-plus/icons-vue'

import {
  getEquipmentsApi,
  createEquipmentApi,
  deleteEquipmentApi,
  getActiveProductionLinesApi,
  startMaintenanceApi,
  completeMaintenanceApi,
  getMaintenanceRecordsApi,
  disableEquipmentApi,
  restoreEquipmentApi
} from '@/api/equipments'


// 数据
const equipments = ref([])
const productionLines = ref([])

const loading = ref(false)
const submitting = ref(false)
const operationLoadingId = ref(null)

const keyword = ref('')
const statusFilter = ref('')

const dialogVisible = ref(false)
const formRef = ref(null)

// IoTDA 注册凭证弹窗
const credentialsDialogVisible = ref(false)

// 保存本次新注册设备的凭证
const createdCredentials = ref(null)


const maintenanceDialogVisible = ref(false)
const completeDialogVisible = ref(false)
const historyDialogVisible = ref(false)

const historyLoading = ref(false)
const maintenanceRecords = ref([])
const selectedEquipment = ref(null)

const maintenanceForm = ref({
  maintenanceType: '',
  maintenanceReason: '',
  maintenanceContent: ''
})

const completeForm = ref({
  maintenanceResult: ''
})

const emptyForm = () => ({
  equipmentCode: '',
  equipmentName: '',
  equipmentType: '',
  manufacturer: '',
  model: '',
  productionLineId: null,
  registerIotda: false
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
  form.value = emptyForm()
  dialogVisible.value = true
}

// 提交新增设备
// 提交新增设备
async function handleSubmit() {
  if (!formRef.value) return

  // 1. 表单基础校验
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  // 2. 规范化设备编号和名称
  const equipmentCode = form.value.equipmentCode.trim()
  const equipmentName = form.value.equipmentName.trim()

  // 3. 如果开启 IoTDA 注册，额外校验 Node ID
  if (
      form.value.registerIotda &&
      !/^[A-Za-z0-9_-]{4,64}$/.test(equipmentCode)
  ) {
    ElMessage.warning(
        '启用 IoTDA 注册时，设备编号必须为4到64位字母、数字、下划线或中划线'
    )
    return
  }

  submitting.value = true

  try {
    // 4. 组装提交数据
    const data = {
      equipmentCode,
      equipmentName,
      equipmentType: form.value.equipmentType,
      manufacturer: form.value.manufacturer,
      model: form.value.model,
      productionLineId: form.value.productionLineId || null,
      registerIotda: form.value.registerIotda
    }

    // 5. 调用原来的新增设备 API
    const response = await createEquipmentApi(data)

    // request.js 已经解包 Axios response，
    // 此处 response 是后端 ApiResponse 对象
    const result = response?.data

    // 6. 关闭新增设备弹窗
    dialogVisible.value = false

    // 7. 刷新设备列表
    await loadData()

    // 8. 判断是否注册了华为云
    if (result?.iotdaRegistered) {

      createdCredentials.value = result

      credentialsDialogVisible.value = true

      ElMessage.success('设备创建并注册华为云成功')

    } else {

      ElMessage.success('设备新增成功')

    }

  } catch (error) {

    console.error('新增设备失败：', error)

    ElMessage.error(
        error.response?.data?.message ||
        error.message ||
        '设备新增失败'
    )

  } finally {

    submitting.value = false

  }
}

// 复制华为云 Device Secret
async function copyDeviceSecret() {

  const secret = createdCredentials.value?.deviceSecret

  if (!secret) {
    ElMessage.warning('没有可复制的设备密钥')
    return
  }

  try {

    await navigator.clipboard.writeText(secret)

    ElMessage.success('Device Secret 已复制')

  } catch (error) {

    console.error('复制设备密钥失败：', error)

    ElMessage.error('复制失败，请检查浏览器剪贴板权限')

  }
}

// 关闭凭证弹窗后清除敏感信息
function clearCreatedCredentials() {
  createdCredentials.value = null
}

// 打开维护弹窗
function openMaintenanceDialog(row) {
  selectedEquipment.value = row

  maintenanceForm.value = {
    maintenanceType: '',
    maintenanceReason: '',
    maintenanceContent: ''
  }

  maintenanceDialogVisible.value = true
}

// 开始维护
async function handleStartMaintenance() {
  const data = maintenanceForm.value

  if (!data.maintenanceType) {
    ElMessage.warning('请选择维护类型')
    return
  }

  if (!data.maintenanceReason.trim()) {
    ElMessage.warning('请填写维护原因')
    return
  }

  const equipment = selectedEquipment.value
  if (!equipment) return

  submitting.value = true
  operationLoadingId.value = equipment.id

  try {
    await startMaintenanceApi(equipment.id, {
      maintenanceType: data.maintenanceType,
      maintenanceReason: data.maintenanceReason.trim(),
      maintenanceContent: data.maintenanceContent.trim()
    })

    ElMessage.success('设备维护已开始')
    maintenanceDialogVisible.value = false
    await loadData()

  } catch (error) {
    console.error('发起设备维护失败：', error)
    ElMessage.error(
        error.response?.data?.message || '发起维护失败，请检查设备状态和未完成任务'
    )
  } finally {
    submitting.value = false
    operationLoadingId.value = null
  }
}

// 打开完成维护弹窗
function openCompleteDialog(row) {
  selectedEquipment.value = row
  completeForm.value = {
    maintenanceResult: ''
  }
  completeDialogVisible.value = true
}

// 完成维护
async function handleCompleteMaintenance() {
  const result = completeForm.value.maintenanceResult.trim()

  if (!result) {
    ElMessage.warning('请填写维护结果')
    return
  }

  const equipment = selectedEquipment.value
  if (!equipment) return

  submitting.value = true
  operationLoadingId.value = equipment.id

  try {
    await completeMaintenanceApi(equipment.id, {
      maintenanceResult: result
    })

    ElMessage.success('设备维护完成，已恢复闲置状态')
    completeDialogVisible.value = false
    await loadData()

  } catch (error) {
    console.error('完成设备维护失败：', error)
    ElMessage.error(
        error.response?.data?.message || '完成维护失败'
    )
  } finally {
    submitting.value = false
    operationLoadingId.value = null
  }
}

// 查看维护历史
async function openHistoryDialog(row) {
  selectedEquipment.value = row
  maintenanceRecords.value = []
  historyDialogVisible.value = true
  historyLoading.value = true

  try {
    const response = await getMaintenanceRecordsApi(row.id)
    const data = extractData(response)

    maintenanceRecords.value = Array.isArray(data) ? data : []

  } catch (error) {
    console.error('查询维护历史失败：', error)
    ElMessage.error(
        error.response?.data?.message || '查询维护历史失败'
    )
  } finally {
    historyLoading.value = false
  }
}

// 停用设备
async function handleDisable(row) {
  try {
    await ElMessageBox.confirm(
        `确定停用设备「${row.equipmentName}」吗？停用后该设备将不能参与生产任务分配。`,
        '停用确认',
        {
          confirmButtonText: '确认停用',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    operationLoadingId.value = row.id

    await disableEquipmentApi(row.id)

    ElMessage.success('设备已停用')
    await loadData()

  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      console.error('停用设备失败：', error)
      ElMessage.error(
          error.response?.data?.message || '停用失败，请检查设备状态和未完成任务'
      )
    }
  } finally {
    operationLoadingId.value = null
  }
}

// 恢复设备
async function handleRestore(row) {
  try {
    await ElMessageBox.confirm(
        `确定恢复设备「${row.equipmentName}」吗？恢复后设备将回到闲置状态。`,
        '恢复确认',
        {
          confirmButtonText: '确认恢复',
          cancelButtonText: '取消',
          type: 'success'
        }
    )

    operationLoadingId.value = row.id

    await restoreEquipmentApi(row.id)

    ElMessage.success('设备已恢复使用')
    await loadData()

  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      console.error('恢复设备失败：', error)
      ElMessage.error(
          error.response?.data?.message || '恢复设备失败'
      )
    }
  } finally {
    operationLoadingId.value = null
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
  flex-wrap: wrap;
  gap: 2px;
}

.dialog-equipment-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 22px;
  padding: 12px 14px;
  background: #f8fafc;
  border-radius: 8px;
}

.dialog-equipment-info span {
  color: #2563eb;
  font-size: 13px;
}

.dialog-equipment-info strong {
  color: #1e293b;
  font-size: 14px;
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

  .table-card {
    padding: 12px;
  }
}

/* IoTDA 云端注册选项 */
.iotda-form-option {
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 100%;
}

.iotda-form-tip {
  margin: 0;
  color: #94a3b8;
  font-size: 12px;
  line-height: 1.7;
}

/* 云端注册凭证 */
.credential-alert {
  margin-bottom: 20px;
}

.credential-descriptions {
  margin-bottom: 20px;
}

.credential-secret {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 16px;
  border: 1px solid #e5eaf2;
  border-radius: 10px;
  background: #f8fafc;
}

.credential-secret-label {
  color: #64748b;
  font-size: 13px;
  font-weight: 600;
}

.credential-footer-tip {
  margin-top: 16px;
  color: #94a3b8;
  font-size: 12px;
  line-height: 1.7;
}

</style>
