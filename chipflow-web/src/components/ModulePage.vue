<template>
  <div class="module-page">
    <div class="page-header">
      <div>
        <div class="module-eyebrow">CHIPFLOW MODULE</div>
        <h2>{{ title }}</h2>
        <p>{{ description }}</p>
      </div>
      <el-button v-if="showAdd" type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        {{ addText }}
      </el-button>
    </div>
    <el-card shadow="never" class="module-card">
      <div class="module-content">
        <div class="module-icon">
          <el-icon :size="34"><component :is="icon" /></el-icon>
        </div>
        <h3>{{ title }}</h3>
        <p>{{ description }}</p>
        <el-tag type="info" effect="plain">功能页面已就绪，待接入接口</el-tag>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { Plus } from '@element-plus/icons-vue'

defineProps({
  title: { type: String, required: true },
  description: { type: String, default: '' },
  icon: { type: [Object, Function], default: null },
  showAdd: { type: Boolean, default: true },
  addText: { type: String, default: '新增' }
})

function handleAdd() {}
</script>

<style scoped>
.module-page { width: 100%; }
.page-header { display: flex; justify-content: space-between; align-items: flex-end; gap: 20px; margin-bottom: 24px; }
.module-eyebrow { color: #0071e3; font-size: 11px; font-weight: 700; letter-spacing: 0.14em; text-transform: uppercase; margin-bottom: 8px; }
.page-header h2 { margin: 0 0 6px; color: #1d1d1f; font-size: 32px; line-height: 1.15; font-weight: 700; letter-spacing: -0.025em; }
.page-header p { margin: 0; color: #6e6e73; font-size: 14px; }
.module-card { min-height: 360px; }
.module-content { min-height: 320px; display: flex; flex-direction: column; align-items: center; justify-content: center; color: #6e6e73; text-align: center; }
.module-icon { width: 78px; height: 78px; display: flex; align-items: center; justify-content: center; border-radius: 22px; background: rgba(0, 113, 227, 0.1); color: #0071e3; border: 1px solid rgba(255, 255, 255, 0.78); box-shadow: 0 12px 30px rgba(0, 113, 227, 0.12); }
.module-content h3 { margin: 22px 0 8px; color: #1d1d1f; font-size: 20px; font-weight: 700; }
.module-content p { margin: 0 0 20px; font-size: 14px; max-width: 420px; line-height: 1.6; }
</style>
