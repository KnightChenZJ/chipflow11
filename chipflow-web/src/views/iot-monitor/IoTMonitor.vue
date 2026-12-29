<template>
  <div class="iot-monitor-page" v-loading="pageLoading">
    <header class="iot-page-header">
      <div>
        <div class="iot-eyebrow">
          <span class="status-dot"></span>
          INDUSTRIAL INTERNET OF THINGS
        </div>
        <h2>物联网监控</h2>
        <p>实时监测生产设备运行状态、遥测数据与异常告警</p>
      </div>

      <div class="header-actions">
        <div class="refresh-indicator">
          <span :class="['refresh-dot', { active: autoRefresh } ]"></span>
          {{ autoRefresh ? '自动刷新已开启' : '自动刷新已暂停' }}
        </div>

        <el-switch
            v-model="autoRefresh"
            active-text="自动刷新"
            inactive-text="手动"
        />

        <el-button
            :icon="Refresh"
            :loading="refreshing"
            @click="loadDashboard"
        >
          刷新数据
        </el-button>
      </div>
    </header>

    <el-alert
        v-if="pageError"
        :title="pageError"
        type="error"
        show-icon
        :closable="false"
        class="page-error"
    />

    <div class="updated-info" v-if="updatedAt">
      <el-icon><Clock /></el-icon>
      最近更新：{{ updatedAt }}
    </div>

    <!-- 统计卡片 -->
    <section class="iot-stat-grid">
      <el-card
          v-for="item in metricCards"
          :key="item.key"
          shadow="never"
          class="iot-stat-card"
      >
        <div class="stat-card-top">
          <span>{{ item.title }}</span>
          <div class="stat-icon" :class="item.colorClass">
            <el-icon :size="21">
              <component :is="item.icon" />
            </el-icon>
          </div>
        </div>

        <div class="stat-number">
          {{ item.value }}
        </div>

        <div class="stat-description">
          {{ item.description }}
        </div>
      </el-card>
    </section>

    <!-- 设备列表与设备实时详情 -->
    <section class="iot-main-grid">
      <el-card shadow="never" class="iot-panel device-panel">
        <template #header>
          <div class="panel-header">
            <div>
              <h3>接入设备</h3>
              <p>IoTDA 已绑定生产设备</p>
            </div>
            <el-tag type="info" effect="plain">
              {{ equipments.length }} 台
            </el-tag>
          </div>
        </template>

        <el-input
            v-model="keyword"
            placeholder="搜索设备编号或名称"
            clearable
            class="device-search"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>

        <div class="device-list" v-if="filteredEquipments.length">
          <button
              v-for="item in filteredEquipments"
              :key="item.equipmentId"
              type="button"
              class="device-item"
              :class="{
              selected: Number(selectedEquipmentId) === Number(item.equipmentId)
            }"
              @click="selectDevice(item)"
          >
            <div class="device-item-main">
              <div class="device-avatar">
                <el-icon><Monitor /></el-icon>
              </div>

              <div class="device-info">
                <strong>{{ item.equipmentName || '未命名设备' }}</strong>
                <span>{{ item.equipmentCode }}</span>
              </div>
            </div>

            <div class="device-item-meta">
              <el-tag
                  :type="iotStatusType(item.iotStatus)"
                  size="small"
                  effect="light"
              >
                {{ iotStatusText(item.iotStatus) }}
              </el-tag>

              <span class="device-last-seen">
                {{ formatRelativeTime(item.lastSeenAt) }}
              </span>
            </div>
          </button>
        </div>

        <el-empty
            v-else
            :description="equipments.length ? '没有匹配的设备' : '暂无已接入设备'"
            :image-size="90"
        />
      </el-card>

      <div class="iot-detail-column">
        <el-card shadow="never" class="iot-panel detail-panel">
          <template #header>
            <div class="panel-header">
              <div>
                <h3>设备实时状态</h3>
                <p>当前选中设备的最新遥测信息</p>
              </div>

              <el-tag
                  v-if="selectedEquipment"
                  :type="iotStatusType(selectedEquipment.iotStatus)"
                  effect="light"
              >
                {{ iotStatusText(selectedEquipment.iotStatus) }}
              </el-tag>
            </div>
          </template>

          <template v-if="selectedEquipment">
            <div class="selected-device-header">
              <div class="selected-device-avatar">
                <el-icon><Cpu /></el-icon>
              </div>

              <div class="selected-device-info">
                <h3>{{ selectedEquipment.equipmentName }}</h3>
                <span>{{ selectedEquipment.equipmentCode }}</span>
                <small>
                  IoTDA Device ID：{{ selectedEquipment.iotDeviceId }}
                </small>
              </div>

              <div class="device-business-status">
                <span>业务状态</span>
                <el-tag :type="businessStatusType(selectedEquipment.businessStatus)">
                  {{ businessStatusText(selectedEquipment.businessStatus) }}
                </el-tag>
              </div>
            </div>

            <div class="realtime-grid">
              <div class="realtime-card temperature-card">
                <div class="realtime-label">
                  <el-icon><Sunny /></el-icon>
                  <span>设备温度</span>
                </div>
                <div class="realtime-value">
                  {{ formatNumber(currentData.temperature) }}
                  <small>°C</small>
                </div>
                <div class="realtime-hint">Temperature</div>
              </div>

              <div class="realtime-card vibration-card">
                <div class="realtime-label">
                  <el-icon><Odometer /></el-icon>
                  <span>设备振动</span>
                </div>
                <div class="realtime-value">
                  {{ formatNumber(currentData.vibration) }}
                  <small>mm/s</small>
                </div>
                <div class="realtime-hint">Vibration</div>
              </div>

              <div class="realtime-card rpm-card">
                <div class="realtime-label">
                  <el-icon><Refresh /></el-icon>
                  <span>设备转速</span>
                </div>
                <div class="realtime-value">
                  {{ currentData.rpm ?? '--' }}
                  <small>RPM</small>
                </div>
                <div class="realtime-hint">Rotation Speed</div>
              </div>

              <div class="realtime-card state-card">
                <div class="realtime-label">
                  <el-icon><Connection /></el-icon>
                  <span>运行状态</span>
                </div>
                <div
                    class="state-value"
                    :class="runningStateClass(currentData.runningState)"
                >
                  {{ runningStateText(currentData.runningState) }}
                </div>
                <div class="realtime-hint">
                  告警代码：{{ currentData.alarmCode ?? '--' }}
                </div>
              </div>
            </div>

            <div class="device-time-info">
              <span>
                最近上报：
                {{ formatDate(selectedEquipment.lastSeenAt) }}
              </span>
              <span>
                数据时间：
                {{ formatDate(currentData.receivedAt) }}
              </span>
            </div>
          </template>

          <el-empty
              v-else
              description="请选择一台已接入 IoTDA 的设备"
              :image-size="100"
          />
        </el-card>

        <!-- 历史趋势 -->
        <el-card shadow="never" class="iot-panel chart-panel">
          <template #header>
            <div class="panel-header chart-header">
              <div>
                <h3>设备运行趋势</h3>
                <p>根据历史遥测数据绘制运行曲线</p>
              </div>

              <el-radio-group
                  v-model="activeMetric"
                  size="small"
                  :disabled="!history.length"
                  @change="renderChart"
              >
                <el-radio-button value="temperature">温度</el-radio-button>
                <el-radio-button value="vibration">振动</el-radio-button>
                <el-radio-button value="rpm">转速</el-radio-button>
              </el-radio-group>
            </div>
          </template>

          <div class="chart-container">
            <div ref="chartRef" class="chart-canvas"></div>

            <el-empty
                v-if="!history.length"
                description="暂无历史遥测数据"
                :image-size="75"
                class="chart-empty"
            />
          </div>
        </el-card>
      </div>
    </section>

    <!-- 告警列表 -->
    <el-card shadow="never" class="iot-panel alarm-panel">
      <template #header>
        <div class="panel-header">
          <div>
            <h3>设备异常告警</h3>
            <p>根据最新遥测数据识别当前异常设备</p>
          </div>

          <el-tag :type="alarms.length ? 'danger' : 'success'">
            {{ alarms.length }} 项异常
          </el-tag>
        </div>
      </template>

      <el-table
          v-if="alarms.length"
          :data="alarms"
          stripe
          empty-text="暂无异常设备"
      >
        <el-table-column
            prop="equipmentCode"
            label="设备编号"
            min-width="155"
        />

        <el-table-column
            prop="equipmentName"
            label="设备名称"
            min-width="150"
        />

        <el-table-column label="运行状态" width="130">
          <template #default="{ row }">
            <el-tag type="danger">
              {{ runningStateText(row.runningState) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="温度" width="110">
          <template #default="{ row }">
            {{ formatNumber(row.temperature) }} °C
          </template>
        </el-table-column>

        <el-table-column label="振动" width="110">
          <template #default="{ row }">
            {{ formatNumber(row.vibration) }} mm/s
          </template>
        </el-table-column>

        <el-table-column label="转速" width="110">
          <template #default="{ row }">
            {{ row.rpm ?? '--' }} RPM
          </template>
        </el-table-column>

        <el-table-column label="告警代码" width="110">
          <template #default="{ row }">
            <el-tag type="danger" effect="plain">
              {{ row.alarmCode ?? '--' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="最近上报时间" min-width="175">
          <template #default="{ row }">
            {{ formatDate(row.receivedAt) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
                link
                type="primary"
                @click="selectDevice(row)"
            >
              查看设备
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty
          v-else
          description="当前没有检测到异常设备"
          :image-size="90"
      />
    </el-card>
  </div>
</template>

<script setup>
import {
  ref,
  computed,
  onMounted,
  onBeforeUnmount,
  nextTick,
  watch
} from 'vue'

import * as echarts from 'echarts'

import {
  Monitor,
  Cpu,
  Sunny,
  Odometer,
  Connection,
  Refresh,
  Clock,
  Search,
  CircleCheck,
  CircleClose,
  VideoPlay,
  WarningFilled
} from '@element-plus/icons-vue'

import {
  getIotOverviewApi,
  getIotEquipmentsApi,
  getIotLatestApi,
  getIotHistoryApi,
  getIotAlarmsApi
} from '../../api/iot'

// 页面数据
const overview = ref({
  totalDevices: 0,
  onlineDevices: 0,
  offlineDevices: 0,
  runningDevices: 0,
  alarmDevices: 0
})

const equipments = ref([])
const alarms = ref([])
const history = ref([])
const latest = ref(null)

const selectedEquipmentId = ref(null)

const keyword = ref('')
const activeMetric = ref('temperature')

const pageLoading = ref(true)
const refreshing = ref(false)
const pageError = ref('')
const autoRefresh = ref(true)
const updatedAt = ref('')

const chartRef = ref(null)

let chartInstance = null
let refreshTimer = null
let destroyed = false

// 当前选择的设备
const selectedEquipment = computed(() => {
  return equipments.value.find(
      item => Number(item.equipmentId) === Number(selectedEquipmentId.value)
  ) || null
})

// 当前设备数据
const currentData = computed(() => {
  return latest.value || selectedEquipment.value || {}
})

// 设备搜索
const filteredEquipments = computed(() => {
  const value = keyword.value.trim().toLowerCase()

  if (!value) return equipments.value

  return equipments.value.filter(item => {
    return (
        String(item.equipmentCode || '').toLowerCase().includes(value) ||
        String(item.equipmentName || '').toLowerCase().includes(value)
    )
  })
})

// 顶部统计卡片
const metricCards = computed(() => [
  {
    key: 'totalDevices',
    title: '接入设备总数',
    value: overview.value.totalDevices ?? 0,
    description: '已绑定 IoTDA 的设备',
    icon: Monitor,
    colorClass: 'blue'
  },
  {
    key: 'onlineDevices',
    title: '在线设备',
    value: overview.value.onlineDevices ?? 0,
    description: '最近 30 秒有数据上报',
    icon: CircleCheck,
    colorClass: 'green'
  },
  {
    key: 'offlineDevices',
    title: '离线设备',
    value: overview.value.offlineDevices ?? 0,
    description: '超过 30 秒未收到数据',
    icon: CircleClose,
    colorClass: 'gray'
  },
  {
    key: 'runningDevices',
    title: '运行设备',
    value: overview.value.runningDevices ?? 0,
    description: '设备上报状态为 RUNNING',
    icon: VideoPlay,
    colorClass: 'cyan'
  },
  {
    key: 'alarmDevices',
    title: '异常设备',
    value: overview.value.alarmDevices ?? 0,
    description: '最新遥测数据存在异常',
    icon: WarningFilled,
    colorClass: 'orange'
  }
])

// 统一解析 ApiResponse
function extractData(response) {
  return response?.data ?? null
}

// 加载总览、设备、告警
async function loadDashboard() {
  if (refreshing.value || destroyed) return

  refreshing.value = true
  pageError.value = ''

  try {
    const [overviewResponse, equipmentResponse, alarmResponse] =
        await Promise.all([
          getIotOverviewApi(),
          getIotEquipmentsApi(),
          getIotAlarmsApi()
        ])

    overview.value = extractData(overviewResponse) || overview.value

    const equipmentData = extractData(equipmentResponse)
    equipments.value = Array.isArray(equipmentData)
        ? equipmentData
        : []

    const alarmData = extractData(alarmResponse)
    alarms.value = Array.isArray(alarmData)
        ? alarmData
        : []

    // 默认选择第一台设备
    const selectedExists = equipments.value.some(
        item => Number(item.equipmentId) === Number(selectedEquipmentId.value)
    )

    if (!selectedExists) {
      selectedEquipmentId.value =
          equipments.value.length
              ? equipments.value[0].equipmentId
              : null
    }

    if (selectedEquipmentId.value) {
      await loadSelectedDevice(selectedEquipmentId.value)
    } else {
      latest.value = null
      history.value = []
      renderChart()
    }

    updatedAt.value = new Date().toLocaleTimeString('zh-CN', {
      hour12: false
    })

  } catch (error) {
    console.error('加载物联网监控数据失败：', error)

    pageError.value =
        error.response?.data?.message ||
        error.message ||
        '加载物联网监控数据失败'

  } finally {
    refreshing.value = false
    pageLoading.value = false
  }
}

// 加载选中设备的最新数据和历史数据
async function loadSelectedDevice(equipmentId) {
  if (!equipmentId) return

  try {
    const [latestResponse, historyResponse] = await Promise.all([
      getIotLatestApi(equipmentId),
      getIotHistoryApi(equipmentId, 100)
    ])

    latest.value = extractData(latestResponse)

    const historyData = extractData(historyResponse)

    history.value = Array.isArray(historyData)
        ? [...historyData].reverse()
        : []

    await nextTick()
    renderChart()

  } catch (error) {
    console.error('加载设备遥测数据失败：', error)
    throw error
  }
}

// 选择设备
async function selectDevice(item) {
  selectedEquipmentId.value = item.equipmentId
  latest.value = null
  history.value = []

  try {
    await loadSelectedDevice(item.equipmentId)
  } catch (error) {
    pageError.value = error.message || '设备数据加载失败'
  }
}

// 在线状态文字
function iotStatusText(status) {
  return status === 'ONLINE' ? '在线' : '离线'
}

// 在线状态颜色
function iotStatusType(status) {
  return status === 'ONLINE' ? 'success' : 'danger'
}

// 业务状态文字
function businessStatusText(status) {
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

// 业务状态颜色
function businessStatusType(status) {
  if (status === 'FAULT') return 'danger'
  if (status === 'RUNNING') return 'primary'
  if (status === 'MAINTENANCE') return 'warning'
  if (status === 'DISABLED') return 'info'
  return 'success'
}

// 实际运行状态
function runningStateText(status) {
  const map = {
    RUNNING: '运行中',
    IDLE: '空闲',
    FAULT: '故障',
    STOPPED: '已停止'
  }

  return map[status] || status || '未知'
}

function runningStateClass(status) {
  if (status === 'FAULT') return 'state-fault'
  if (status === 'RUNNING') return 'state-running'
  return 'state-idle'
}

// 数字格式化
function formatNumber(value) {
  if (value === null || value === undefined || value === '') {
    return '--'
  }

  const number = Number(value)

  return Number.isFinite(number)
      ? number.toFixed(1)
      : '--'
}

// 时间格式化
function formatDate(value) {
  if (!value) return '--'

  return String(value)
      .replace('T', ' ')
      .substring(0, 19)
}

// 相对时间
function formatRelativeTime(value) {
  if (!value) return '暂无上报'

  const timestamp = new Date(
      String(value).replace(' ', 'T')
  ).getTime()

  if (!Number.isFinite(timestamp)) return '--'

  const seconds = Math.max(
      0,
      Math.floor((Date.now() - timestamp) / 1000)
  )

  if (seconds < 5) return '刚刚'
  if (seconds < 60) return `${seconds} 秒前`

  const minutes = Math.floor(seconds / 60)

  if (minutes < 60) return `${minutes} 分钟前`

  return `${Math.floor(minutes / 60)} 小时前`
}

// ECharts 指标配置
const chartMetrics = {
  temperature: {
    name: '温度',
    unit: '°C',
    color: '#2878e8'
  },
  vibration: {
    name: '振动',
    unit: 'mm/s',
    color: '#16a085'
  },
  rpm: {
    name: '转速',
    unit: 'RPM',
    color: '#8b5cf6'
  }
}

// 渲染历史曲线
function renderChart() {
  if (!chartRef.value || destroyed) return

  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
  }

  const config = chartMetrics[activeMetric.value]

  const labels = history.value.map(item => {
    const time = item.receivedAt || item.eventTime || ''
    return String(time).replace('T', ' ').substring(11, 19)
  })

  const values = history.value.map(item => {
    const value = Number(item[activeMetric.value])
    return Number.isFinite(value) ? value : null
  })

  chartInstance.setOption({
    animationDuration: 500,

    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255,255,255,0.96)',
      borderColor: 'rgba(29,29,31,0.08)',
      textStyle: {
        color: '#1d1d1f'
      },
      formatter(params) {
        const point = params?.[0]

        if (!point) return ''

        return `
          <div style="font-weight:600;margin-bottom:5px">
            ${point.axisValue}
          </div>
          <div>
            ${config.name}：
            <strong>${point.value ?? '--'} ${config.unit}</strong>
          </div>
        `
      }
    },

    grid: {
      top: 25,
      left: 48,
      right: 24,
      bottom: 36
    },

    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: labels,
      axisLine: {
        lineStyle: {
          color: '#e6eaf0'
        }
      },
      axisLabel: {
        color: '#8b95a5',
        fontSize: 11
      }
    },

    yAxis: {
      type: 'value',
      scale: true,
      name: config.unit,
      nameTextStyle: {
        color: '#8b95a5'
      },
      splitLine: {
        lineStyle: {
          color: '#edf0f5',
          type: 'dashed'
        }
      },
      axisLabel: {
        color: '#8b95a5',
        fontSize: 11
      }
    },

    series: [
      {
        name: config.name,
        type: 'line',
        smooth: true,
        showSymbol: false,
        connectNulls: false,
        data: values,
        lineStyle: {
          width: 3,
          color: config.color
        },
        itemStyle: {
          color: config.color
        },
        areaStyle: {
          opacity: 0.1,
          color: config.color
        }
      }
    ]
  }, true)
}

// 窗口大小改变时重新计算图表
function handleResize() {
  chartInstance?.resize()
}

// 自动刷新
function startPolling() {
  stopPolling()

  if (!autoRefresh.value) return

  refreshTimer = window.setInterval(() => {
    loadDashboard()
  }, 5000)
}

function stopPolling() {
  if (refreshTimer) {
    window.clearInterval(refreshTimer)
    refreshTimer = null
  }
}

watch(autoRefresh, value => {
  if (value) {
    startPolling()
  } else {
    stopPolling()
  }
})

onMounted(async () => {
  await nextTick()

  if (chartRef.value) {
    chartInstance = echarts.init(chartRef.value)
  }

  window.addEventListener('resize', handleResize)

  await loadDashboard()

  startPolling()
})

onBeforeUnmount(() => {
  destroyed = true

  stopPolling()

  window.removeEventListener('resize', handleResize)

  chartInstance?.dispose()
  chartInstance = null
})
</script>

<style scoped>
.iot-monitor-page {
  width: 100%;
  min-width: 0;
}

.iot-page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
  margin-bottom: 12px;
}

.iot-eyebrow {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
  color: #8792a3;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.14em;
}

.iot-eyebrow .status-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #30a46c;
}

.iot-page-header h2 {
  margin: 0 0 8px;
  color: #1d1d1f;
  font-size: 25px;
  font-weight: 700;
  letter-spacing: -0.04em;
}

.iot-page-header p {
  margin: 0;
  color: #7b8492;
  font-size: 13px;
}

.header-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 16px;
  flex-wrap: wrap;
}

.refresh-indicator {
  display: flex;
  align-items: center;
  gap: 7px;
  color: #778294;
  font-size: 12px;
}

.refresh-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #aab3c0;
}

.refresh-dot.active {
  background: #30a46c;
  box-shadow: 0 0 0 4px rgba(48, 164, 108, 0.1);
}

.updated-info {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 6px;
  margin-bottom: 16px;
  color: #8a93a1;
  font-size: 11px;
}

.page-error {
  margin: 14px 0;
}

.iot-stat-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 18px;
}

.iot-stat-card {
  min-width: 0;
}

.iot-stat-card :deep(.el-card__body) {
  padding: 18px;
}

.stat-card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #778294;
  font-size: 12px;
}

.stat-icon {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 36px;
  height: 36px;
  border-radius: 11px;
}

.stat-icon.blue {
  color: #2878e8;
  background: rgba(40, 120, 232, 0.1);
}

.stat-icon.green {
  color: #30a46c;
  background: rgba(48, 164, 108, 0.1);
}

.stat-icon.gray {
  color: #8892a0;
  background: rgba(136, 146, 160, 0.12);
}

.stat-icon.cyan {
  color: #1597ad;
  background: rgba(21, 151, 173, 0.1);
}

.stat-icon.orange {
  color: #e58a20;
  background: rgba(229, 138, 32, 0.12);
}

.stat-number {
  margin-top: 13px;
  color: #1d1d1f;
  font-size: 30px;
  font-weight: 700;
  letter-spacing: -0.04em;
  font-variant-numeric: tabular-nums;
}

.stat-description {
  margin-top: 7px;
  color: #929baa;
  font-size: 11px;
}

.iot-main-grid {
  display: grid;
  grid-template-columns: minmax(260px, 0.88fr) minmax(0, 2.12fr);
  gap: 18px;
  align-items: start;
  margin-bottom: 18px;
}

.iot-panel {
  min-width: 0;
  margin-bottom: 18px;
}

.iot-panel :deep(.el-card__header) {
  padding: 16px 18px !important;
}

.iot-panel :deep(.el-card__body) {
  padding: 18px;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.panel-header h3 {
  margin: 0 0 6px;
  color: #263247;
  font-size: 15px;
  font-weight: 700;
}

.panel-header p {
  margin: 0;
  color: #97a0ad;
  font-size: 11px;
}

.device-search {
  margin-bottom: 14px;
}

.device-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 490px;
  overflow-y: auto;
  padding-right: 3px;
}

.device-item {
  width: 100%;
  padding: 13px;
  border: 1px solid rgba(29, 29, 31, 0.07);
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.5);
  text-align: left;
  cursor: pointer;
  transition: all 0.22s ease;
}

.device-item:hover {
  border-color: rgba(0, 113, 227, 0.28);
  background: rgba(255, 255, 255, 0.85);
  transform: translateY(-1px);
}

.device-item.selected {
  border-color: rgba(0, 113, 227, 0.5);
  background: rgba(0, 113, 227, 0.055);
  box-shadow: 0 5px 16px rgba(0, 113, 227, 0.07);
}

.device-item-main {
  display: flex;
  align-items: center;
  gap: 11px;
}

.device-avatar,
.selected-device-avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  border-radius: 12px;
  color: #2878e8;
  background: rgba(40, 120, 232, 0.1);
}

.device-avatar {
  width: 36px;
  height: 36px;
  font-size: 18px;
}

.device-info {
  display: flex;
  flex-direction: column;
  gap: 5px;
  min-width: 0;
}

.device-info strong {
  overflow: hidden;
  color: #293449;
  font-size: 12px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.device-info span {
  color: #8f99a8;
  font-size: 10px;
}

.device-item-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-top: 12px;
}

.device-last-seen {
  color: #9aa3b0;
  font-size: 10px;
}

.iot-detail-column {
  min-width: 0;
}

.detail-panel {
  margin-bottom: 18px;
}

.selected-device-header {
  display: flex;
  align-items: center;
  gap: 13px;
  margin-bottom: 20px;
}

.selected-device-avatar {
  width: 48px;
  height: 48px;
  font-size: 24px;
}

.selected-device-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
  flex: 1;
}

.selected-device-info h3 {
  margin: 0;
  color: #263247;
  font-size: 16px;
  font-weight: 700;
}

.selected-device-info span {
  color: #2878e8;
  font-size: 11px;
  font-weight: 600;
}

.selected-device-info small {
  overflow: hidden;
  color: #98a1ae;
  font-size: 10px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.device-business-status {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 6px;
}

.device-business-status span {
  color: #98a1ae;
  font-size: 10px;
}

.realtime-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 10px;
}

.realtime-card {
  min-width: 0;
  padding: 14px;
  border: 1px solid rgba(29, 29, 31, 0.06);
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.56);
}

.realtime-label {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #7f8998;
  font-size: 11px;
}

.temperature-card .realtime-label {
  color: #d18a31;
}

.vibration-card .realtime-label {
  color: #169b80;
}

.rpm-card .realtime-label {
  color: #8261d9;
}

.state-card .realtime-label {
  color: #2878e8;
}

.realtime-value {
  margin-top: 14px;
  color: #263247;
  font-size: 23px;
  font-weight: 700;
  letter-spacing: -0.04em;
  white-space: nowrap;
}

.realtime-value small {
  color: #8d97a5;
  font-size: 10px;
  font-weight: 500;
  letter-spacing: 0;
}

.realtime-hint {
  margin-top: 7px;
  color: #a0a8b4;
  font-size: 10px;
}

.state-value {
  margin-top: 15px;
  font-size: 19px;
  font-weight: 700;
}

.state-running {
  color: #30a46c;
}

.state-idle {
  color: #7f8998;
}

.state-fault {
  color: #d93025;
}

.device-time-info {
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 16px;
  color: #949eab;
  font-size: 10px;
}

.chart-header {
  flex-wrap: wrap;
}

.chart-container {
  position: relative;
  min-height: 300px;
}

.chart-canvas {
  width: 100%;
  height: 300px;
}

.chart-empty {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  pointer-events: none;
  background: rgba(255, 255, 255, 0.55);
}

.alarm-panel {
  margin-bottom: 0;
}

@media (max-width: 1200px) {
  .iot-stat-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .iot-main-grid {
    grid-template-columns: minmax(230px, 0.8fr) minmax(0, 1.7fr);
  }

  .realtime-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 900px) {
  .iot-page-header {
    align-items: flex-start;
    flex-direction: column;
  }

  .header-actions {
    justify-content: flex-start;
  }

  .iot-main-grid {
    grid-template-columns: 1fr;
  }

  .device-list {
    max-height: 300px;
  }
}

@media (max-width: 600px) {
  .iot-stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 10px;
  }

  .iot-stat-card :deep(.el-card__body) {
    padding: 13px;
  }

  .stat-number {
    font-size: 25px;
  }

  .realtime-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .selected-device-header {
    align-items: flex-start;
    flex-wrap: wrap;
  }

  .device-business-status {
    margin-left: auto;
  }

  .iot-panel :deep(.el-card__body) {
    padding: 13px;
  }

  .chart-canvas {
    height: 250px;
  }
}
</style>