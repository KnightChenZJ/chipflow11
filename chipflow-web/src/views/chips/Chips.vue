<template>
  <div class="chips-page">
    <div class="page-header">
      <div>
        <h2>芯片追溯管理</h2>
        <p>按芯片编码查询所属工单、生产批次及关联报工记录</p>
      </div>
      <el-button :icon="Plus" @click="openRegister">补登记档案</el-button>
    </div>

    <div class="content-card">
      <div class="toolbar">
        <el-input v-model="keyword" placeholder="搜索芯片编码、批次或工单编号" clearable
                  :prefix-icon="Search" @keyup.enter="search" @clear="search" />
        <el-button type="primary" @click="search">查询</el-button>
        <el-button :icon="Refresh" @click="load">刷新</el-button>
      </div>
      <h3>芯片档案</h3>
      <el-table v-loading="loading" :data="items" stripe empty-text="暂无芯片档案">
        <el-table-column prop="chipCode" label="芯片编码" min-width="160" />
        <el-table-column prop="lotCode" label="生产批次" min-width="150" />
        <el-table-column prop="workOrderCode" label="生产工单" min-width="150" />
        <el-table-column prop="productName" label="产品名称" min-width="130" />
        <el-table-column label="档案状态" width="110">
          <template #default="{ row }"><el-tag>{{ statusText(row.status) }}</el-tag></template>
        </el-table-column>
        <el-table-column label="登记时间" min-width="170">
          <template #default="{ row }">{{ dateText(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }"><el-button link type="primary" @click="openDetail(row)">追溯详情</el-button></template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination v-model:current-page="page" v-model:page-size="size" :total="total"
                       :page-sizes="[20, 50, 100]" layout="total, sizes, prev, pager, next" @change="load" />
      </div>
    </div>

    <el-dialog v-model="registerVisible" title="补登记芯片档案" width="520px" destroy-on-close>
      <el-form label-position="top">
        <el-form-item label="所属生产批次" required>
          <el-select v-model="lotId" filterable placeholder="请选择生产批次" :loading="lotsLoading" style="width: 100%">
            <el-option v-for="lot in lots" :key="lot.id" :value="lot.id"
                       :label="lot.lotCode + ' / ' + lot.workOrderCode" />
          </el-select>
        </el-form-item>
        <el-form-item label="芯片编码" required>
          <el-input v-model="codesText" type="textarea" :rows="8" placeholder="每行输入一个真实芯片编码，最多500个" />
        </el-form-item>
        <div class="hint">本次登记 {{ codes.length }} 颗。编码必须唯一，任一编码重复时整批登记失败。</div>
      </el-form>
      <template #footer>
        <el-button @click="registerVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">确认登记</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="detailVisible" title="芯片追溯详情" size="min(850px, 95vw)">
      <div v-loading="detailLoading">
        <template v-if="detail">
          <el-descriptions title="芯片档案" :column="2" border>
            <el-descriptions-item label="芯片编码">{{ detail.chip.chipCode }}</el-descriptions-item>
            <el-descriptions-item label="档案状态">{{ statusText(detail.chip.status) }}</el-descriptions-item>
            <el-descriptions-item label="生产批次">{{ detail.chip.lotCode }}</el-descriptions-item>
            <el-descriptions-item label="生产工单">{{ detail.chip.workOrderCode }}</el-descriptions-item>
            <el-descriptions-item label="产品名称">{{ detail.chip.productName }}</el-descriptions-item>
            <el-descriptions-item label="登记时间">{{ dateText(detail.chip.createdAt) }}</el-descriptions-item>
            <el-descriptions-item label="工艺路线">{{ detail.workOrder?.routeName || '—' }}</el-descriptions-item>
            <el-descriptions-item label="工艺版本">{{ detail.workOrder?.versionNo || '—' }}</el-descriptions-item>
          </el-descriptions>
          <el-alert v-if="detail.chip.status === 'FAILED'" class="section-title" type="error"
                    :closable="false" show-icon
                    :title="'芯片不合格，工序：' + (detail.chipProcesses.find(p => p.result === 'FAIL')?.stepName || '未记录')" />
          <el-alert v-else-if="!detail.chipProcesses.length" class="section-title" type="info"
                    :closable="false" title="暂无单颗加工结果，质量状态尚未确认" />
          <h3 class="section-title">单颗加工记录</h3>
          <el-table :data="detail.chipProcesses" empty-text="暂无单颗加工记录">
            <el-table-column prop="stepName" label="工序" min-width="110" />
            <el-table-column label="结果" width="85">
              <template #default="{ row }">{{ row.result === 'PASS' ? '合格' : row.result === 'FAIL' ? '不合格' : row.result }}</template>
            </el-table-column>
            <el-table-column prop="equipmentName" label="设备" min-width="110" />
            <el-table-column prop="operatorName" label="操作员" min-width="90" />
            <el-table-column label="加工时间" min-width="165">
              <template #default="{ row }">{{ dateText(row.processedAt) }}</template>
            </el-table-column>
          </el-table>
          <h3 class="section-title">批次关联报工</h3>
          <p class="hint">以下记录属于该芯片所在批次，无法据此确认单颗芯片的加工结果。</p>
          <el-table :data="detail.lotReports" empty-text="暂无批次报工记录">
            <el-table-column prop="reportCode" label="报工编号" min-width="150" />
            <el-table-column prop="stepName" label="工序" min-width="110" />
            <el-table-column prop="equipmentName" label="设备" min-width="110" />
            <el-table-column prop="operatorName" label="操作员" min-width="90" />
            <el-table-column prop="goodQty" label="良品" width="75" />
            <el-table-column prop="defectQty" label="不良" width="75" />
            <el-table-column label="报工时间" min-width="165">
              <template #default="{ row }">{{ dateText(row.reportedAt) }}</template>
            </el-table-column>
          </el-table>
        </template>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { searchChips, getChipDetail, registerChips } from '../../api/chips'
import { getProductionLotsApi } from '../../api/productionLots'

const keyword = ref('')
const items = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(20)
const loading = ref(false)
const registerVisible = ref(false)
const lots = ref([])
const lotsLoading = ref(false)
const lotId = ref(null)
const codesText = ref('')
const saving = ref(false)
const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)
const codes = computed(() => codesText.value.split(/\r?\n/).map(s => s.trim()).filter(Boolean))

function dateText(value) {
  return value ? String(value).replace('T', ' ').slice(0, 19) : '—'
}
function statusText(value) {
    return ({ CREATED: '已登记', IN_PROGRESS: '生产中', COMPLETED: '合格', FAILED: '不合格' })[value] || value || '—'
}
function showError(error) {
  ElMessage.error(error.message || '操作失败')
}
async function load() {
  loading.value = true
  try {
    const res = await searchChips({ keyword: keyword.value.trim(), page: page.value, size: size.value })
    items.value = res.data.items
    total.value = res.data.total
  } catch (error) { showError(error) }
  finally { loading.value = false }
}
function search() {
  page.value = 1
  load()
}
async function openRegister() {
  lotId.value = null
  codesText.value = ''
  registerVisible.value = true
  lotsLoading.value = true
  try {
    const res = await getProductionLotsApi()
    lots.value = res.data
  } catch (error) { showError(error) }
  finally { lotsLoading.value = false }
}
async function submit() {
  if (!lotId.value || !codes.value.length) {
    ElMessage.warning('请选择批次并填写芯片编码')
    return
  }
  if (codes.value.length > 500 || codes.value.some(code => code.length > 100)) {
    ElMessage.warning('每次最多500个编码，每个编码最多100个字符')
    return
  }
  if (new Set(codes.value.map(code => code.toLowerCase())).size !== codes.value.length) {
    ElMessage.warning('本次输入存在重复编码')
    return
  }
  saving.value = true
  try {
    await registerChips({ lotId: lotId.value, chipCodes: codes.value })
    ElMessage.success('芯片登记成功')
    registerVisible.value = false
    keyword.value = ''
    search()
  } catch (error) { showError(error) }
  finally { saving.value = false }
}
async function openDetail(row) {
  detail.value = null
  detailVisible.value = true
  detailLoading.value = true
  try { detail.value = (await getChipDetail(row.id)).data }
  catch (error) { showError(error) }
  finally { detailLoading.value = false }
}
onMounted(load)
</script>

<style scoped>
.chips-page { display: flex; flex-direction: column; gap: 20px; }
.page-header { display: flex; justify-content: space-between; align-items: center; gap: 16px; }
.page-header h2, .page-header p, h3 { margin: 0; }
.page-header p, .hint { color: #64748b; font-size: 14px; margin-top: 6px; }
.content-card { background: var(--el-bg-color); border: 1px solid var(--el-border-color-light); border-radius: 12px; padding: 22px; }
.toolbar { display: flex; gap: 10px; margin-bottom: 24px; }
.toolbar .el-input { max-width: 320px; }
h3 { margin-bottom: 14px; font-size: 17px; }
.pagination { display: flex; justify-content: flex-end; margin-top: 18px; }
.section-title { margin-top: 24px; }
</style>
