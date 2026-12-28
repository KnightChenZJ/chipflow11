<template>
  <div class="operation-tasks-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h2>工序任务管理</h2>
        <p>查看生产批次下的工序任务、执行进度及生产情况</p>
      </div>

      <el-button type="primary" :icon="Refresh" @click="loadTasks">
        刷新任务
      </el-button>
    </div>

    <!-- 批次筛选 -->
    <el-card shadow="never" class="filter-card">
      <div class="filter-row">
        <span class="filter-label">生产批次：</span>

        <el-select
            v-model="selectedLotId"
            placeholder="请选择生产批次"
            clearable
            filterable
            style="width: 320px"
            @change="loadTasks"
        >
          <el-option
              v-for="lot in lots"
              :key="lot.id"
              :label="lot.lotCode"
              :value="lot.id"
          />
        </el-select>

        <el-button @click="resetFilter">重置</el-button>

        <el-button
            v-if="canGenerateTasks"
            type="success"
            :loading="generating"
            @click="generateMissingTasks"
        >
          补生成任务
        </el-button>
      </div>
    </el-card>

    <!-- 统计卡片 -->
    <div class="statistics">
      <el-card shadow="never" class="stat-card">
        <div class="stat-label">任务总数</div>
        <div class="stat-value">{{ tasks.length }}</div>
      </el-card>

      <el-card shadow="never" class="stat-card">
        <div class="stat-label">待执行</div>
        <div class="stat-value pending">
          {{ countStatus('PENDING') }}
        </div>
      </el-card>

      <el-card shadow="never" class="stat-card">
        <div class="stat-label">执行中</div>
        <div class="stat-value processing">
          {{ countStatus('IN_PROGRESS') }}
        </div>
      </el-card>

      <el-card shadow="never" class="stat-card">
        <div class="stat-label">已完成</div>
        <div class="stat-value completed">
          {{ countStatus('COMPLETED') }}
        </div>
      </el-card>
    </div>

    <!-- 工序任务表格 -->
    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="table-header">
          <span>工序任务列表</span>
          <span class="table-count">共 {{ tasks.length }} 条记录</span>
        </div>
      </template>

      <el-table
          :data="tasks"
          v-loading="loading"
          stripe
          style="width: 100%"
          empty-text="请选择生产批次查看工序任务"
      >
        <el-table-column prop="taskCode" label="任务编号" min-width="190" />

        <el-table-column prop="sequenceNo" label="工序顺序" width="100" />

        <el-table-column prop="stepName" label="工序名称" min-width="150" />

        <el-table-column prop="plannedQty" label="计划数量" width="110" />

        <el-table-column prop="inputQty" label="投入数量" width="110" />

        <el-table-column prop="completedQty" label="完成数量" width="110" />

        <el-table-column prop="goodQty" label="合格数量" width="110" />

        <el-table-column prop="defectQty" label="不良数量" width="110" />

        <el-table-column label="任务状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>


        <el-table-column label="操作" fixed="right" width="180">
          <template #default="{ row }">
            <el-button
                link
                type="primary"
                @click="showDetail(row)"
            >
              查看
            </el-button>

            <el-button
                v-if="row.status === 'READY' || row.status === 'PENDING'"
                link
                type="success"
                @click="openAssignDialog(row)"
            >
              分配设备
            </el-button>
          </template>
        </el-table-column>

      </el-table>
    </el-card>

    <!-- 任务详情 -->
    <el-dialog
        v-model="detailVisible"
        title="工序任务详情"
        width="550px"
    >
      <el-descriptions
          v-if="currentTask"
          :column="2"
          border
      >
        <el-descriptions-item label="任务编号">
          {{ currentTask.taskCode }}
        </el-descriptions-item>

        <el-descriptions-item label="工序顺序">
          {{ currentTask.sequenceNo }}
        </el-descriptions-item>

        <el-descriptions-item label="工序名称">
          {{ currentTask.stepName || '未知工序' }}
        </el-descriptions-item>

        <el-descriptions-item label="任务状态">
          {{ getStatusText(currentTask.status) }}
        </el-descriptions-item>

        <el-descriptions-item label="计划数量">
          {{ currentTask.plannedQty }}
        </el-descriptions-item>

        <el-descriptions-item label="投入数量">
          {{ currentTask.inputQty }}
        </el-descriptions-item>

        <el-descriptions-item label="完成数量">
          {{ currentTask.completedQty }}
        </el-descriptions-item>

        <el-descriptions-item label="合格数量">
          {{ currentTask.goodQty }}
        </el-descriptions-item>

        <el-descriptions-item label="不良数量">
          {{ currentTask.defectQty }}
        </el-descriptions-item>

        <el-descriptions-item label="设备ID">
          {{ currentTask.equipmentId || '未分配' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>


    <!-- 设备分配弹窗 -->
    <el-dialog
        v-model="equipmentDialogVisible"
        title="分配生产设备"
        width="600px"
    >
      <div v-if="assigningTask" class="assign-task-info">
        <span>当前任务：</span>
        <strong>{{ assigningTask.taskCode }}</strong>
        <span class="assign-step">
      {{ assigningTask.stepName }}
    </span>
      </div>

      <el-form label-width="90px">
        <el-form-item label="选择设备">
          <el-select
              v-model="selectedEquipmentId"
              placeholder="请选择空闲设备"
              filterable
              style="width: 100%"
              :loading="equipmentLoading"
              clearable
          >
            <el-option
                v-for="equipment in availableEquipments"
                :key="equipment.id"
                :label="`${equipment.equipmentCode} - ${equipment.equipmentName}`"
                :value="equipment.id"
            >
              <div class="equipment-option">
            <span>
              {{ equipment.equipmentCode }} -
              {{ equipment.equipmentName }}
            </span>
                <el-tag type="success" size="small">
                  空闲
                </el-tag>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button
            @click="equipmentDialogVisible = false"
        >
          取消
        </el-button>

        <el-button
            type="primary"
            :loading="assigning"
            @click="submitAssignEquipment"
        >
          确认分配
        </el-button>
      </template>
    </el-dialog>


  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'

import { getEquipmentsApi } from '../../api/equipments'
import { assignEquipmentApi } from '../../api/operationTasks'

import {
  getProductionLotsApi,
  getOperationTasksByLotIdApi,
  generateMissingOperationTasksApi
} from '../../api/productionLots'

const lots = ref([])
const tasks = ref([])
const selectedLotId = ref(null)
const loading = ref(false)

// 当前选中的生产批次
const selectedLot = computed(() => {
  return lots.value.find(
      lot => lot.id === selectedLotId.value
  )
})

// 是否正在补生成任务
const generating = ref(false)

// 是否显示补生成按钮
const canGenerateTasks = computed(() => {
  return selectedLot.value?.status === 'IN_PROGRESS'
      && tasks.value.length === 0
      && !!selectedLotId.value
})

const detailVisible = ref(false)
const currentTask = ref(null)

// 设备分配弹窗
const equipmentDialogVisible = ref(false)

// 设备列表
const equipments = ref([])

// 当前正在分配设备的任务
const assigningTask = ref(null)

// 当前选择的设备 ID
const selectedEquipmentId = ref(null)

// 设备列表加载状态
const equipmentLoading = ref(false)

// 设备分配提交状态
const assigning = ref(false)

// 只展示空闲设备
const availableEquipments = computed(() => {
  return equipments.value.filter(
      equipment => equipment.status === 'IDLE'
  )
})

// 查询全部生产批次
async function loadLots() {
  try {
    const res = await getProductionLotsApi()
    lots.value = res.data || []
  } catch (error) {
    ElMessage.error('获取生产批次失败')
  }
}

// 查询工序任务
async function loadTasks() {
  if (!selectedLotId.value) {
    tasks.value = []
    return
  }

  loading.value = true

  try {
    const res = await getOperationTasksByLotIdApi(
        selectedLotId.value
    )

    tasks.value = res.data || []
  } catch (error) {
    ElMessage.error('获取工序任务失败')
  } finally {
    loading.value = false
  }
}

// 为当前生产批次补生成工序任务
async function generateMissingTasks() {
  if (!selectedLotId.value) {
    ElMessage.warning('请先选择生产批次')
    return
  }

  generating.value = true

  try {
    await generateMissingOperationTasksApi(selectedLotId.value)

    ElMessage.success('工序任务补生成成功')

    // 重新查询任务列表
    await loadTasks()
  } catch (error) {
    ElMessage.error(
        error.response?.data?.message || '补生成工序任务失败'
    )
  } finally {
    generating.value = false
  }
}

// 重置筛选
function resetFilter() {
  selectedLotId.value = null
  tasks.value = []
}

// 统计任务状态
function countStatus(status) {
  return tasks.value.filter(
      task => task.status === status
  ).length
}

// 状态文字
function getStatusText(status) {
  const map = {
    PENDING: '待执行',
    READY: '可执行',
    IN_PROGRESS: '执行中',
    COMPLETED: '已完成',
    HOLD: '已暂停'
  }

  return map[status] || status
}

// 状态标签类型
function getStatusType(status) {
  const map = {
    PENDING: 'info',
    READY: 'success',
    IN_PROGRESS: 'warning',
    COMPLETED: 'success',
    HOLD: 'danger'
  }

  return map[status] || 'info'
}

// 查看详情
function showDetail(row) {
  currentTask.value = row
  detailVisible.value = true
}


// 加载设备列表
async function loadEquipments() {
  equipmentLoading.value = true

  try {
    const res = await getEquipmentsApi()
    equipments.value = res.data || []
  } catch (error) {
    ElMessage.error('获取设备列表失败')
  } finally {
    equipmentLoading.value = false
  }
}

// 打开设备分配弹窗
async function openAssignDialog(row) {
  assigningTask.value = row
  selectedEquipmentId.value = row.equipmentId || null

  equipmentDialogVisible.value = true

  await loadEquipments()
}

// 提交设备分配
async function submitAssignEquipment() {
  if (!assigningTask.value) {
    return
  }

  if (!selectedEquipmentId.value) {
    ElMessage.warning('请选择设备')
    return
  }

  assigning.value = true

  try {
    await assignEquipmentApi(
        assigningTask.value.id,
        selectedEquipmentId.value
    )

    ElMessage.success('设备分配成功')

    equipmentDialogVisible.value = false

    // 刷新工序任务列表
    await loadTasks()
  } catch (error) {
    ElMessage.error(
        error.response?.data?.message || '设备分配失败'
    )
  } finally {
    assigning.value = false
  }
}


onMounted(() => {
  loadLots()
})
</script>

<style scoped>
.operation-tasks-page {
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
  color: #17243b;
  font-size: 22px;
}

.page-header p {
  margin: 0;
  color: #8491a5;
  font-size: 14px;
}

.filter-card,
.table-card,
.stat-card {
  border-radius: 10px;
  margin-bottom: 20px;
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 14px;
}

.filter-label {
  color: #526178;
  font-size: 14px;
}

.statistics {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-card {
  margin-bottom: 20px;
}

.stat-label {
  color: #8491a5;
  font-size: 14px;
}

.stat-value {
  margin-top: 12px;
  font-size: 28px;
  font-weight: 600;
  color: #17243b;
}

.pending {
  color: #909399;
}

.processing {
  color: #e6a23c;
}

.completed {
  color: #67c23a;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #17243b;
  font-weight: 600;
}

.table-count {
  color: #8491a5;
  font-size: 13px;
  font-weight: normal;
}

.assign-task-info {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 24px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 6px;
  color: #606266;
}

.assign-task-info strong {
  color: #17243b;
}

.assign-step {
  color: #8491a5;
}

.equipment-option {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

@media (max-width: 768px) {
  .statistics {
    grid-template-columns: repeat(2, 1fr);
  }

  .filter-row {
    flex-wrap: wrap;
  }

  .page-header {
    align-items: flex-start;
    gap: 12px;
  }
}
</style>