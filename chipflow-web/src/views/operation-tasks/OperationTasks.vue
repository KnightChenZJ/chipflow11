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

        <el-table-column prop="processStepId" label="工序ID" width="100" />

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

        <el-table-column label="操作" fixed="right" width="100">
          <template #default="{ row }">
            <el-button
                link
                type="primary"
                @click="showDetail(row)"
            >
              查看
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

        <el-descriptions-item label="工序ID">
          {{ currentTask.processStepId }}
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'

import {
  getProductionLotsApi,
  getOperationTasksByLotIdApi
} from '../../api/productionLots'

const lots = ref([])
const tasks = ref([])
const selectedLotId = ref(null)
const loading = ref(false)

const detailVisible = ref(false)
const currentTask = ref(null)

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