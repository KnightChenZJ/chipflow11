<template>
  <div class="dashboard" v-loading="loading">
    <section class="hero-card">
      <div>
        <div class="eyebrow">CHIPFLOW MES</div>
        <h1>{{ heroTitle }}</h1>
        <p>{{ heroSubtitle }}</p>
      </div>
      <div class="hero-actions">
        <span v-if="updatedAt">更新于 {{ updatedAt }}</span>
        <el-button :icon="Refresh" @click="load">刷新数据</el-button>
      </div>
    </section>

    <el-alert v-if="error" :title="error" type="error" :closable="false" show-icon />

    <div class="stat-grid">
      <el-card v-for="item in metrics" :key="item.title" shadow="never" class="stat-card">
        <div class="stat-top">
          <span>{{ item.title }}</span>
          <el-icon :size="21" :style="{ color: item.color }"><component :is="item.icon" /></el-icon>
        </div>
        <div class="stat-value">{{ item.value }}</div>
        <div class="muted">{{ item.description }}</div>
      </el-card>
    </div>

    <div v-if="hasRole(['ADMIN', 'PRODUCTION', 'EQUIPMENT'])" class="split-grid">
      <el-card v-if="hasRole(['ADMIN', 'PRODUCTION'])" shadow="never" class="distribution-card">
        <template #header><div class="heading">生产批次状态分布</div></template>
        <div v-if="lotStatuses.length" class="distribution">
          <DashboardChart :options="lotPieOptions">
            <template #center>
              <div class="donut-total"><strong>{{ summary.lotCount }}</strong><span>批次总数</span></div>
            </template>
          </DashboardChart>
          <div class="distribution-legend">
            <div v-for="item in lotStatuses" :key="item.status" class="legend-row">
              <span class="legend-dot" :style="{ background: statusColor(item.status) }"></span>
              <span>{{ lotText(item.status) }}</span>
              <strong>{{ item.totalCount }}</strong>
              <small>{{ percent(item.totalCount, summary.lotCount) }}%</small>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无批次数据" :image-size="65" />
      </el-card>
      <el-card v-if="hasRole(['ADMIN', 'PRODUCTION', 'EQUIPMENT'])" shadow="never" class="distribution-card">
        <template #header>
          <div class="heading">设备运行状态 <small class="muted">共 {{ summary.equipmentCount ?? 0 }} 台</small></div>
        </template>
        <DashboardChart v-if="equipmentStatuses.length" class="equipment-chart" :options="equipmentBarOptions" />
        <el-empty v-else description="暂无设备数据" :image-size="65" />
      </el-card>
    </div>

    <el-card v-if="hasRole(['ADMIN', 'PRODUCTION', 'QUALITY'])" shadow="never">
      <template #header><div class="heading"><span>近七天报工趋势</span><small class="muted">按工序报工统计</small></div></template>
      <DashboardChart :options="trendOptions" :empty="!dailyReports.length" />
    </el-card>

    <el-card v-if="hasRole(['ADMIN', 'PRODUCTION'])" shadow="never">
      <template #header>
        <div class="heading"><span>近期生产批次</span><el-button link type="primary" @click="$router.push('/production-lots')">查看批次</el-button></div>
      </template>
      <el-table :data="recentLots" stripe empty-text="暂无生产批次">
        <el-table-column prop="lotCode" label="批次编号" min-width="165" />
        <el-table-column prop="orderCode" label="工单编号" min-width="165" />
        <el-table-column prop="productName" label="产品" min-width="120" />
        <el-table-column prop="plannedQty" label="计划" width="75" />
        <el-table-column prop="inputQty" label="投入" width="75" />
        <el-table-column prop="goodQty" label="良品" width="75" />
        <el-table-column prop="defectQty" label="不良" width="75" />
        <el-table-column label="状态" width="105">
          <template #default="{ row }"><el-tag :type="tagType(row.status)">{{ lotText(row.status) }}</el-tag></template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card v-if="hasRole(['ADMIN', 'ENGINEER'])" shadow="never">
      <template #header>
        <div class="heading"><span>近期生产工单</span><el-button link type="primary" @click="$router.push('/work-orders')">查看工单</el-button></div>
      </template>
      <el-table :data="recentOrders" stripe empty-text="暂无工单">
        <el-table-column prop="orderCode" label="工单编号" min-width="170" />
        <el-table-column prop="productName" label="产品" min-width="130" />
        <el-table-column prop="plannedQty" label="计划数量" width="100" />
        <el-table-column prop="inputQty" label="投入数量" width="100" />
        <el-table-column prop="goodQty" label="良品数量" width="100" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }"><el-tag :type="tagType(row.status)">{{ orderText(row.status) }}</el-tag></template>
        </el-table-column>
      </el-table>
    </el-card>

    <div v-if="hasRole(['ADMIN', 'PRODUCTION', 'EQUIPMENT', 'QUALITY'])" class="split-grid lower-grid">
      <el-card v-if="hasRole(['ADMIN', 'PRODUCTION', 'EQUIPMENT'])" shadow="never">
        <template #header>
          <div class="heading"><span>设备运行明细</span><el-button link type="primary" @click="$router.push('/equipments')">查看设备</el-button></div>
        </template>
        <el-table :data="equipmentList" stripe empty-text="暂无设备">
          <el-table-column prop="equipmentName" label="设备名称" min-width="140" />
          <el-table-column prop="lineName" label="所属产线" min-width="130" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }"><el-tag :type="row.status === 'FAULT' ? 'danger' : tagType(row.status)">{{ equipmentText(row.status) }}</el-tag></template>
          </el-table-column>
        </el-table>
      </el-card>
      <el-card v-if="hasRole(['ADMIN', 'QUALITY'])" shadow="never">
        <template #header>
          <div class="heading"><span>最新不良芯片</span><el-button link type="primary" @click="$router.push('/chips')">查看追溯</el-button></div>
        </template>
        <el-table :data="recentFailures" stripe empty-text="暂无不良芯片">
          <el-table-column prop="chipCode" label="芯片编码" min-width="165" />
          <el-table-column prop="stepName" label="不良工序" min-width="100" />
          <el-table-column label="发生时间" min-width="155">
            <template #default="{ row }">{{ dateText(row.processedAt) }}</template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <div v-if="hasRole(['ADMIN', 'PRODUCTION', 'QUALITY'])" class="split-grid lower-grid">
      <el-card v-if="hasRole(['ADMIN', 'PRODUCTION'])" shadow="never">
        <template #header>
          <div class="heading"><span>最新报工记录</span><el-button link type="primary" @click="$router.push('/production-reports')">查看报工</el-button></div>
        </template>
        <el-table :data="recentReports" stripe empty-text="暂无报工记录">
          <el-table-column prop="lotCode" label="批次" min-width="155" />
          <el-table-column prop="stepName" label="工序" min-width="105" />
          <el-table-column prop="goodQty" label="良品" width="65" />
          <el-table-column prop="defectQty" label="不良" width="65" />
          <el-table-column label="报工时间" min-width="155">
            <template #default="{ row }">{{ dateText(row.reportedAt) }}</template>
          </el-table-column>
        </el-table>
      </el-card>
      <el-card v-if="hasRole(['ADMIN', 'QUALITY'])" shadow="never">
        <template #header>
          <div class="heading"><span>不良工序分布</span><el-button link type="primary" @click="$router.push('/chips')">芯片追溯</el-button></div>
        </template>
        <p class="muted note">按工序统计出现不合格结果的芯片数</p>
        <el-table :data="failureSteps" stripe empty-text="暂无不良加工记录">
          <el-table-column prop="stepName" label="不良工序" min-width="130" />
          <el-table-column prop="failedCount" label="芯片数量" width="100" />
        </el-table>
      </el-card>
    </div>

    <el-card shadow="never">
      <template #header><div class="heading">快捷入口</div></template>
      <div class="feature-grid">
        <router-link v-for="item in features" :key="item.path" :to="item.path" class="feature">
          <el-icon :size="20"><component :is="item.icon" /></el-icon>{{ item.title }}
        </router-link>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { Box, Operation, Tickets, DataLine, Monitor, SetUp, DocumentChecked, Cpu, User, Refresh, CircleCheck } from '@element-plus/icons-vue'
import { getDashboard } from '../../api/dashboard'
import DashboardChart from '../../components/DashboardChart.vue'
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()
const hasRole = (roles) => userStore.hasAnyRole(roles)

const heroTitle = computed(() => {
  const roles = userStore.roleCodes
  if (roles.includes('ADMIN')) return '运营总览'
  if (roles.includes('ENGINEER')) return '工程工作台'
  if (roles.includes('PRODUCTION')) return '生产工作台'
  if (roles.includes('QUALITY')) return '质量工作台'
  if (roles.includes('EQUIPMENT')) return '设备工作台'
  return '工作台'
})

const heroSubtitle = computed(() => {
  const roles = userStore.roleCodes
  if (roles.includes('ADMIN')) return '查看全局生产进度、设备状态与芯片质量追溯。'
  if (roles.includes('ENGINEER')) return '管理产品主数据、工艺路线与版本发布。'
  if (roles.includes('PRODUCTION')) return '跟踪生产批次、工序任务与生产报工进度。'
  if (roles.includes('QUALITY')) return '监控芯片良率、不良芯片与不良工序分布。'
  if (roles.includes('EQUIPMENT')) return '监控设备运行状态与设备维护情况。'
  return '欢迎使用 ChipFlow 智能制造平台。'
})

const loading = ref(false)
const error = ref('')
const updatedAt = ref('')
const data = ref(null)
const summary = computed(() => data.value?.summary || {})
const lotStatuses = computed(() => data.value?.lotStatuses || [])
const equipmentStatuses = computed(() => data.value?.equipmentStatuses || [])
const recentLots = computed(() => data.value?.recentLots || [])
const recentOrders = computed(() => data.value?.recentOrders || [])
const equipmentList = computed(() => data.value?.equipmentList || [])
const recentFailures = computed(() => data.value?.recentFailures || [])
const dailyReports = computed(() => data.value?.dailyReports || [])
const lotPieOptions = computed(() => ({
  color: lotStatuses.value.map(item => statusColor(item.status)),
  tooltip: { trigger: 'item', formatter: '{b}：{c} 批（{d}%）' },
  series: [donutSeries(lotStatuses.value, lotText)]
}))
const equipmentBarOptions = computed(() => ({
  tooltip: {
    trigger: 'axis',
    axisPointer: { type: 'shadow' },
    formatter: params => {
      const item = equipmentStatuses.value[params[0].dataIndex]
      return item ? equipmentText(item.status) + '：' + item.totalCount + ' 台（' + percent(item.totalCount, summary.value.equipmentCount) + '%）' : ''
    }
  },
  grid: { left: 36, right: 16, top: 24, bottom: 30 },
  xAxis: {
    type: 'category',
    data: equipmentStatuses.value.map(item => equipmentText(item.status)),
    axisTick: { show: false },
    axisLine: { lineStyle: { color: '#cbd5e1' } },
    axisLabel: { color: '#526174' }
  },
  yAxis: {
    type: 'value', minInterval: 1,
    axisLabel: { color: '#718096' },
    splitLine: { lineStyle: { color: '#e1e7f0', type: 'dashed' } }
  },
  series: [{
    type: 'bar', barMaxWidth: 48,
    label: { show: true, position: 'top', color: '#334155', formatter: '{c} 台' },
    data: equipmentStatuses.value.map(item => ({
      value: Number(item.totalCount),
      itemStyle: { color: statusColor(item.status), borderRadius: [6, 6, 0, 0] }
    }))
  }]
}))
const trendOptions = computed(() => ({
  color: ['#0071e3', '#dc5353'],
  tooltip: { trigger: 'axis' },
  legend: { bottom: 0, data: ['良品报工', '不良报工'] },
  grid: { left: 45, right: 24, top: 20, bottom: 55 },
  xAxis: { type: 'category', boundaryGap: false, data: dailyReports.value.map(item => String(item.day).slice(5)) },
  yAxis: { type: 'value', minInterval: 1 },
  series: [
    { name: '良品报工', type: 'line', smooth: true, areaStyle: { opacity: 0.09 }, data: dailyReports.value.map(item => Number(item.goodQty)) },
    { name: '不良报工', type: 'line', smooth: true, data: dailyReports.value.map(item => Number(item.defectQty)) }
  ]
}))
const recentReports = computed(() => data.value?.recentReports || [])
const failureSteps = computed(() => data.value?.failureSteps || [])
const decided = computed(() => Number(summary.value.passedCount || 0) + Number(summary.value.failedCount || 0))
const passRate = computed(() => decided.value ? (Number(summary.value.passedCount) * 100 / decided.value).toFixed(1) + '%' : '—')
const metrics = computed(() => [
  { title: '生产工单', value: summary.value.orderCount ?? '—', description: '全部工单', icon: Tickets, color: '#0071e3' },
  { title: '生产中批次', value: summary.value.activeLotCount ?? '—', description: '批次总数 ' + (summary.value.lotCount ?? '—'), icon: DataLine, color: '#15966c' },
  { title: '芯片档案', value: summary.value.chipCount ?? '—', description: '产品总数 ' + (summary.value.productCount ?? '—') + ' 种', icon: Cpu, color: '#7954c6' },
  { title: '芯片合格率', value: passRate.value, description: '已判定 ' + decided.value + ' 颗，合格 ' + (summary.value.passedCount ?? 0) + ' 颗', icon: CircleCheck, color: '#d68118' }
])
const features = [
  { title: '产品管理', path: '/products', icon: Box },
  { title: '工艺路线', path: '/process-routes', icon: Operation },
  { title: '生产工单', path: '/work-orders', icon: Tickets },
  { title: '生产批次', path: '/production-lots', icon: DataLine },
  { title: '设备管理', path: '/equipments', icon: Monitor },
  { title: '工序任务', path: '/operation-tasks', icon: SetUp },
  { title: '生产报工', path: '/production-reports', icon: DocumentChecked },
  { title: '芯片追溯', path: '/chips', icon: Cpu },
  { title: '用户管理', path: '/users', icon: User }
]
function lotText(s) {
  return ({ CREATED: '待生产', IN_PROGRESS: '生产中', HOLD: '已暂停', COMPLETED: '已完成' })[s] || s
}
function orderText(s) {
  return ({ CREATED: '待生产', IN_PROGRESS: '生产中', COMPLETED: '已完成', CANCELLED: '已取消' })[s] || s
}
function equipmentText(s) {
  return ({ IDLE: '空闲', RUNNING: '运行中', RESERVED: '已预留', MAINTENANCE: '维护中', FAULT: '故障', DISABLED: '已停用' })[s] || s
}
function statusColor(s) {
  return ({ IN_PROGRESS: '#3685e8', RUNNING: '#19a47b', COMPLETED: '#19a47b', HOLD: '#e1a33b', MAINTENANCE: '#e1a33b', FAULT: '#dc5353', RESERVED: '#8262cc', CREATED: '#9aaac0', IDLE: '#9aaac0' })[s] || '#aab6c6'
}
function donutSeries(items, label) {
  return {
    type: 'pie', radius: ['59%', '82%'], center: ['50%', '50%'],
    label: { show: false }, labelLine: { show: false },
    itemStyle: { borderColor: '#f5f8fc', borderWidth: 3, borderRadius: 5 },
    emphasis: { scaleSize: 5 },
    data: items.map(item => ({ name: label(item.status), value: Number(item.totalCount) }))
  }
}
function tagType(s) {
  return ({ IN_PROGRESS: 'primary', RUNNING: 'primary', COMPLETED: 'success', HOLD: 'warning', MAINTENANCE: 'warning', RESERVED: 'warning' })[s] || 'info'
}
function percent(n, total) {
  return total ? Math.round(Number(n) * 100 / Number(total)) : 0
}
function dateText(value) {
  return value ? String(value).replace('T', ' ').slice(0, 19) : '—'
}
async function load() {
  loading.value = true
  error.value = ''
  try {
    data.value = (await getDashboard()).data
    updatedAt.value = new Date().toLocaleTimeString('zh-CN', { hour12: false })
  } catch (e) {
    error.value = e.message || '运营数据加载失败'
  } finally { loading.value = false }
}
onMounted(load)
</script>

<style scoped>
.dashboard { display: flex; flex-direction: column; gap: 18px; }
.hero-card { display: flex; justify-content: space-between; align-items: center; gap: 16px; padding: 25px 30px; border-radius: 20px; border: 1px solid rgba(255,255,255,.85); background: radial-gradient(circle at 85% 20%, rgba(70,175,255,.22), transparent 44%), rgba(255,255,255,.66); box-shadow: 0 16px 44px rgba(45,60,100,.07); }
.eyebrow { color: #0071e3; font-size: 11px; font-weight: 700; letter-spacing: .15em; }
h1 { margin: 6px 0; font-size: 30px; color: #1d1d1f; }
.hero-card p, .muted, .hero-actions span { color: #687588; font-size: 13px; margin: 0; }
.hero-actions { display: flex; align-items: center; gap: 12px; }
.stat-grid { display: grid; grid-template-columns: repeat(4, minmax(0,1fr)); gap: 14px; }
.stat-top, .heading { display: flex; justify-content: space-between; align-items: center; gap: 10px; }
.stat-top { color: #526174; font-size: 14px; font-weight: 600; }
.stat-value { margin: 12px 0 5px; font-size: 30px; font-weight: 700; color: #1d1d1f; }
.heading { font-size: 16px; font-weight: 650; }
.split-grid { display: grid; grid-template-columns: repeat(2, minmax(0,1fr)); gap: 16px; }
.bar-list { display: flex; flex-direction: column; gap: 15px; }
.bar-row { display: grid; grid-template-columns: 65px minmax(40px,1fr) 28px; align-items: center; gap: 12px; font-size: 13px; color: #526174; }
.bar-row strong { text-align: right; color: #27364a; }
.distribution { display: grid; grid-template-columns: minmax(120px, 1fr) minmax(130px, 1fr); align-items: center; gap: 12px; }
.distribution :deep(.chart) { height: 205px; }
.equipment-chart :deep(.chart) { height: 205px; }
.donut-total { display: flex; flex-direction: column; align-items: center; gap: 3px; color: #687588; }
.donut-total strong { color: #22334a; font-size: 27px; line-height: 1.1; font-weight: 700; }
.donut-total span { font-size: 11px; }
.distribution-legend { display: flex; flex-direction: column; gap: 2px; }
.legend-row { display: grid; grid-template-columns: 9px minmax(46px, 1fr) auto 36px; gap: 8px; align-items: center; padding: 10px 0; border-bottom: 1px solid rgba(100,116,139,.12); font-size: 13px; color: #526174; }
.legend-row:last-child { border-bottom: 0; }
.legend-dot { width: 9px; height: 9px; border-radius: 50%; }
.legend-row strong { color: #24364d; font-weight: 650; }
.legend-row small { color: #718096; text-align: right; font-size: 11px; }
.lower-grid { grid-template-columns: 1.65fr 1fr; }
.note { margin-bottom: 10px; }
.feature-grid { display: flex; flex-wrap: wrap; gap: 10px; }
.feature { display: inline-flex; align-items: center; gap: 8px; padding: 10px 14px; border: 1px solid #dbe5f2; border-radius: 10px; color: #1768ba; background: rgba(255,255,255,.6); text-decoration: none; font-size: 13px; font-weight: 600; }
.feature:hover { background: #eaf3ff; }
@media (max-width: 1100px) { .stat-grid { grid-template-columns: repeat(2,minmax(0,1fr)); } .lower-grid { grid-template-columns: 1fr; } }
@media (max-width: 700px) { .split-grid { grid-template-columns: 1fr; } .hero-card, .hero-actions { align-items: flex-start; } .hero-card { flex-direction: column; padding: 20px; } .stat-grid { gap: 8px; } }
@media (max-width: 420px) { .distribution { grid-template-columns: 1fr; gap: 0; } }
</style>
