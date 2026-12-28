
  <template>
    <div class="production-reports-page">
      <!-- 页面标题 -->
      <div class="page-header">
        <div>
          <h2>生产报工管理</h2>
          <p>执行工序开工、生产数量登记及完工确认</p>
        </div>

        <el-button type="primary" :icon="Refresh" @click="refreshData">
          刷新数据
        </el-button>
      </div>

      <!-- 统计卡片 -->
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-label">工序任务总数</div>
          <div class="stat-value">{{ tasks.length }}</div>
          <div class="stat-desc">当前批次的工序任务</div>
        </div>

        <div class="stat-card">
          <div class="stat-label">待开工</div>
          <div class="stat-value">{{ countStatus('READY') }}</div>
          <div class="stat-desc">等待开始执行</div>
        </div>

        <div class="stat-card">
          <div class="stat-label">生产执行中</div>
          <div class="stat-value">{{ countStatus('IN_PROGRESS') }}</div>
          <div class="stat-desc">正在进行生产报工</div>
        </div>

        <div class="stat-card">
          <div class="stat-label">已完成</div>
          <div class="stat-value">{{ countStatus('COMPLETED') }}</div>
          <div class="stat-desc">已经完成的工序任务</div>
        </div>
      </div>

      <!-- 批次选择 -->
      <div class="content-card filter-card">
        <div class="filter-row">
          <div class="filter-label">生产批次：</div>

          <el-select
              v-model="selectedLotId"
              placeholder="请选择生产批次"
              filterable
              clearable
              style="width: 320px"
              @change="handleLotChange"
          >
            <el-option
                v-for="lot in lots"
                :key="lot.id"
                :label="`${lot.lotCode}（${getLotStatusText(lot.status)}）`"
                :value="lot.id"
            />
          </el-select>

          <el-button :icon="Refresh" @click="loadTasks">
            查询任务
          </el-button>
        </div>
      </div>

      <!-- 工序任务列表 -->
      <div class="content-card table-card">
        <div class="card-header">
          <div>
            <h3>工序任务列表</h3>
            <span>共 {{ tasks.length }} 条记录</span>
          </div>
        </div>

        <el-table
            v-loading="loading"
            :data="tasks"
            stripe
            style="width: 100%"
            empty-text="请选择生产批次查看工序任务"
        >
          <el-table-column prop="taskCode" label="任务编号" min-width="175" />

          <el-table-column prop="sequenceNo" label="工序顺序" width="90" />

          <el-table-column prop="stepName" label="工序名称" min-width="130" />

          <el-table-column prop="plannedQty" label="计划数量" width="100" />

          <el-table-column prop="inputQty" label="投入数量" width="100" />

          <el-table-column prop="completedQty" label="完成数量" width="100" />

          <el-table-column prop="goodQty" label="合格数量" width="100" />

          <el-table-column prop="defectQty" label="不良数量" width="100" />

          <el-table-column label="设备" min-width="130">
            <template #default="{ row }">
              {{ getEquipmentText(row) }}
            </template>
          </el-table-column>

          <el-table-column label="任务状态" width="115">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="操作" fixed="right" width="230">
            <template #default="{ row }">
              <div class="action-buttons">
                <el-button
                    v-if="row.status === 'READY'"
                    link
                    type="success"
                    :disabled="!row.equipmentId"
                    @click="handleStart(row)"
                >
                  开工
                </el-button>

                <el-button
                    v-if="row.status === 'IN_PROGRESS'"
                    link
                    type="primary"
                    @click="openReportDialog(row, false)"
                >
                  阶段报工
                </el-button>

                <el-button
                    v-if="row.status === 'IN_PROGRESS'"
                    link
                    type="success"
                    @click="openReportDialog(row, true)"
                >
                  完工报工
                </el-button>

                <el-button
                    link
                    type="info"
                    @click="openHistory(row)"
                >
                  报工记录
                </el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>


      <!-- 报工弹窗 -->
      <el-dialog
          v-model="reportVisible"
          :title="reportForm.finished ? '完工确认' : '阶段报工'"
          width="560px"
          destroy-on-close
      >
        <div v-if="currentTask" class="task-info">
          <div>
            <span>任务编号</span>
            <strong>{{ currentTask.taskCode }}</strong>
          </div>
          <div>
            <span>工序名称</span>
            <strong>{{ currentTask.stepName }}</strong>
          </div>
          <div>
            <span>已累计完成</span>
            <strong>{{ currentTask.completedQty || 0 }}</strong>
          </div>
        </div>

        <el-form
            ref="reportFormRef"
            :model="reportForm"
            :rules="reportRules"
            label-width="110px"
        >
          <!-- 阶段报工 -->
          <template v-if="!reportForm.finished">
            <el-form-item label="本次投入数量" prop="inputQty">
              <el-input-number
                  v-model="reportForm.inputQty"
                  :min="0"
                  :precision="0"
                  :step="1"
                  controls-position="right"
                  style="width: 100%"
              />
            </el-form-item>

            <el-form-item label="本次完成数量" prop="completedQty">
              <el-input-number
                  v-model="reportForm.completedQty"
                  :min="0"
                  :precision="0"
                  :step="1"
                  controls-position="right"
                  style="width: 100%"
              />
            </el-form-item>

            <el-form-item label="本次合格数量" prop="goodQty">
              <el-input-number
                  v-model="reportForm.goodQty"
                  :min="0"
                  :precision="0"
                  :step="1"
                  controls-position="right"
                  style="width: 100%"
              />
            </el-form-item>

            <el-form-item label="本次不良数量" prop="defectQty">
              <el-input-number
                  v-model="reportForm.defectQty"
                  :min="0"
                  :precision="0"
                  :step="1"
                  controls-position="right"
                  style="width: 100%"
              />
            </el-form-item>

            <el-form-item label="班次">
              <el-select
                  v-model="reportForm.shiftCode"
                  placeholder="请选择班次"
                  clearable
                  style="width: 100%"
              >
                <el-option label="白班" value="DAY" />
                <el-option label="夜班" value="NIGHT" />
              </el-select>
            </el-form-item>

            <el-form-item label="备注">
              <el-input
                  v-model="reportForm.remarks"
                  type="textarea"
                  :rows="3"
                  maxlength="500"
                  show-word-limit
                  placeholder="请输入生产情况或异常说明"
              />
            </el-form-item>
          </template>

          <!-- 完工确认 -->
          <template v-else>
            <el-divider content-position="left">
              工序累计生产数据
            </el-divider>

            <div class="completion-summary">
              <div class="summary-item">
                <span>累计投入</span>
                <strong>{{ currentTask?.inputQty ?? 0 }}</strong>
              </div>

              <div class="summary-item">
                <span>累计完成</span>
                <strong>{{ currentTask?.completedQty ?? 0 }}</strong>
              </div>

              <div class="summary-item">
                <span>累计合格</span>
                <strong>{{ currentTask?.goodQty ?? 0 }}</strong>
              </div>

              <div class="summary-item">
                <span>累计不良</span>
                <strong>{{ currentTask?.defectQty ?? 0 }}</strong>
              </div>
            </div>

            <el-alert
                title="确认后将结束当前工序任务，并释放对应设备。"
                type="warning"
                :closable="false"
                show-icon
            />
          </template>
        </el-form>

        <template #footer>
          <el-button @click="reportVisible = false">
            取消
          </el-button>

          <el-button
              type="primary"
              :loading="submitting"
              @click="submitReport"
          >
            确认提交
          </el-button>
        </template>
      </el-dialog>

      <!-- 报工历史 -->
      <el-drawer
          v-model="historyVisible"
          title="工序报工记录"
          size="650px"
      >
        <div v-if="historyTask" class="history-header">
          <h3>{{ historyTask.taskCode }}</h3>
          <span>{{ historyTask.stepName }}</span>
        </div>

        <el-table
            v-loading="historyLoading"
            :data="historyRecords"
            stripe
            style="width: 100%"
            empty-text="暂无报工记录"
        >
          <el-table-column prop="reportCode" label="报工编号" min-width="175" />

          <el-table-column prop="inputQty" label="投入" width="75" />

          <el-table-column prop="completedQty" label="完成" width="75" />

          <el-table-column prop="goodQty" label="合格" width="75" />

          <el-table-column prop="defectQty" label="不良" width="75" />

          <el-table-column label="班次" width="85">
            <template #default="{ row }">
              {{ getShiftText(row.shiftCode) }}
            </template>
          </el-table-column>

          <el-table-column label="报工时间" min-width="165">
            <template #default="{ row }">
              {{ formatDate(row.reportedAt) }}
            </template>
          </el-table-column>

          <el-table-column label="备注" min-width="120">
            <template #default="{ row }">
              {{ row.remarks || '-' }}
            </template>
          </el-table-column>
        </el-table>
      </el-drawer>
    </div>
  </template>

  <script setup>
  import { ref, onMounted } from 'vue'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { Refresh } from '@element-plus/icons-vue'

  import { getProductionLotsApi } from '../../api/productionLots'

  import {
    getOperationTasksByLotIdApi
  } from '../../api/productionLots'

  import {
    getProductionReportsByTaskIdApi,
    startProductionTaskApi,
    submitProductionReportApi,
    completeProductionTaskApi
  } from '../../api/productionReports'

  // 基础数据
  const lots = ref([])
  const tasks = ref([])
  const selectedLotId = ref(null)

  const loading = ref(false)
  const submitting = ref(false)

  // 报工弹窗
  const reportVisible = ref(false)
  const reportFormRef = ref(null)
  const currentTask = ref(null)

  const reportForm = ref({
    inputQty: 0,
    completedQty: 0,
    goodQty: 0,
    defectQty: 0,
    shiftCode: '',
    remarks: '',
    finished: false
  })

  // 报工历史
  const historyVisible = ref(false)
  const historyLoading = ref(false)
  const historyTask = ref(null)
  const historyRecords = ref([])

  // 表单校验
  const reportRules = {
    inputQty: [
      { required: true, message: '请输入投入数量', trigger: 'blur' }
    ],
    completedQty: [
      { required: true, message: '请输入完成数量', trigger: 'blur' }
    ],
    goodQty: [
      { required: true, message: '请输入合格数量', trigger: 'blur' }
    ],
    defectQty: [
      { required: true, message: '请输入不良数量', trigger: 'blur' }
    ]
  }

  // 统一读取响应数据
  function getPayload(response) {
    return response?.data ?? response
  }

  // 查询生产批次
  async function loadLots() {
    try {
      const response = await getProductionLotsApi()
      const data = getPayload(response)

      lots.value = Array.isArray(data) ? data : []
    } catch (error) {
      ElMessage.error(error.message || '获取生产批次失败')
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
      const response = await getOperationTasksByLotIdApi(
          selectedLotId.value
      )

      const data = getPayload(response)
      tasks.value = Array.isArray(data) ? data : []
    } catch (error) {
      ElMessage.error(error.message || '获取工序任务失败')
    } finally {
      loading.value = false
    }
  }

  // 选择批次
  function handleLotChange() {
    tasks.value = []
    loadTasks()
  }

  // 刷新数据
  async function refreshData() {
    await loadLots()
    await loadTasks()
  }

  // 统计状态
  function countStatus(status) {
    return tasks.value.filter(
        task => task.status === status
    ).length
  }

  // 状态文本
  function getStatusText(status) {
    const map = {
      PENDING: '待执行',
      READY: '待开工',
      IN_PROGRESS: '执行中',
      COMPLETED: '已完成'
    }

    return map[status] || status || '未知'
  }

  // 状态标签
  function getStatusType(status) {
    const map = {
      PENDING: 'info',
      READY: 'success',
      IN_PROGRESS: 'warning',
      COMPLETED: ''
    }

    return map[status] || 'info'
  }

  // 批次状态
  function getLotStatusText(status) {
    const map = {
      CREATED: '待生产',
      IN_PROGRESS: '生产中',
      HOLD: '已暂停',
      COMPLETED: '已完成'
    }

    return map[status] || status || '未知'
  }

  // 设备信息
  function getEquipmentText(row) {
    return row.equipmentId
        ? `设备 ID：${row.equipmentId}`
        : '未分配设备'
  }

  // 时间格式化
  function formatDate(value) {
    if (!value) return '-'

    return String(value).replace('T', ' ').substring(0, 19)
  }

  // 班次文本
  function getShiftText(value) {
    const map = {
      DAY: '白班',
      NIGHT: '夜班'
    }

    return map[value] || value || '-'
  }

  // 开始工序任务
  async function handleStart(row) {
    if (!row.equipmentId) {
      ElMessage.warning('该任务尚未分配设备，不能开工')
      return
    }

    try {
      await ElMessageBox.confirm(
          `确定开始执行工序任务 ${row.taskCode} 吗？`,
          '工序开工确认',
          { type: 'warning' }
      )

      await startProductionTaskApi(row.id)

      ElMessage.success('工序开工成功')

      await loadTasks()
    } catch (error) {
      if (error !== 'cancel' && error !== 'close') {
        ElMessage.error(
            error.response?.data?.message || error.message || '工序开工失败'
        )
      }
    }
  }

  // 打开报工弹窗
  function openReportDialog(row, finished) {
    currentTask.value = row

    reportForm.value = {
      inputQty: 0,
      completedQty: 0,
      goodQty: 0,
      defectQty: 0,
      shiftCode: '',
      remarks: '',
      finished
    }

    reportVisible.value = true
  }


  // 提交阶段报工或确认完工
  async function submitReport() {
    if (!currentTask.value) return

    try {
      submitting.value = true

      // 完工确认：不再提交数量
      if (reportForm.value.finished) {
        await ElMessageBox.confirm(
            `确定完成工序任务 ${currentTask.value.taskCode} 吗？`,
            '完工确认',
            { type: 'warning' }
        )

        await completeProductionTaskApi(currentTask.value.id)

        ElMessage.success('工序完工成功')

      } else {
        // 阶段报工：校验本次数量
        await reportFormRef.value.validate()

        const {
          inputQty,
          completedQty,
          goodQty,
          defectQty
        } = reportForm.value

        if (
            inputQty < 0 ||
            completedQty < 0 ||
            goodQty < 0 ||
            defectQty < 0
        ) {
          ElMessage.warning('生产数量不能为负数')
          return
        }

        if (completedQty > inputQty) {
          ElMessage.warning('完成数量不能超过本次投入数量')
          return
        }

        if (goodQty + defectQty !== completedQty) {
          ElMessage.warning('合格数量与不良数量之和必须等于完成数量')
          return
        }

        await submitProductionReportApi({
          operationTaskId: currentTask.value.id,
          inputQty,
          completedQty,
          goodQty,
          defectQty,
          shiftCode: reportForm.value.shiftCode,
          remarks: reportForm.value.remarks
        })

        ElMessage.success('阶段报工成功')
      }

      reportVisible.value = false

      // 刷新任务数据
      await loadTasks()

    } catch (error) {
      if (
          error !== false &&
          error !== 'cancel' &&
          error !== 'close'
      ) {
        ElMessage.error(
            error.response?.data?.message ||
            error.message ||
            '操作失败'
        )
      }
    } finally {
      submitting.value = false
    }
  }


  // 查看报工历史
  async function openHistory(row) {
    historyTask.value = row
    historyRecords.value = []
    historyVisible.value = true
    historyLoading.value = true

    try {
      const response = await getProductionReportsByTaskIdApi(row.id)
      const data = getPayload(response)

      historyRecords.value = Array.isArray(data) ? data : []
    } catch (error) {
      ElMessage.error(error.message || '报工记录加载失败')
    } finally {
      historyLoading.value = false
    }
  }

  onMounted(async () => {
    await loadLots()
  })
  </script>

  <style scoped>
  .production-reports-page {
    width: 100%;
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
    margin-bottom: 20px;
    background: #fff;
    border: 1px solid #edf0f5;
    border-radius: 10px;
  }

  .filter-card {
    padding: 18px 20px;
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

  .action-buttons {
    display: flex;
    align-items: center;
    gap: 3px;
    flex-wrap: wrap;
  }

  .task-info {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 16px;
    margin-bottom: 24px;
    padding: 16px;
    background: #f5f7fb;
    border-radius: 8px;
  }

  .task-info div {
    display: flex;
    flex-direction: column;
    gap: 7px;
  }

  .task-info span {
    color: #8793a5;
    font-size: 12px;
  }

  .task-info strong {
    color: #34445c;
    font-size: 14px;
  }

  .history-header {
    margin-bottom: 22px;
    padding-bottom: 16px;
    border-bottom: 1px solid #edf0f5;
  }

  .history-header h3 {
    margin: 0 0 8px;
    color: #25334a;
    font-size: 18px;
  }

  .history-header span {
    color: #8793a5;
    font-size: 13px;
  }

  .completion-summary {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 14px;
    margin-bottom: 22px;
  }

  .summary-item {
    display: flex;
    flex-direction: column;
    gap: 10px;
    padding: 18px;
    background: #f5f7fb;
    border: 1px solid #edf0f5;
    border-radius: 8px;
  }

  .summary-item span {
    color: #8793a5;
    font-size: 13px;
  }

  .summary-item strong {
    color: #25334a;
    font-size: 25px;
    font-weight: 650;
  }

  @media (max-width: 1000px) {
    .stats-grid {
      grid-template-columns: repeat(2, 1fr);
    }
  }

  @media (max-width: 650px) {
    .production-reports-page {
      padding: 18px 14px;
    }

    .page-header {
      align-items: flex-start;
      gap: 12px;
    }

    .stats-grid {
      grid-template-columns: repeat(2, 1fr);
      gap: 10px;
    }

    .stat-card {
      padding: 16px;
    }

    .filter-row {
      flex-wrap: wrap;
    }

    .filter-label {
      width: 100%;
    }

    .table-card {
      padding: 14px;
    }
  }
  </style>
