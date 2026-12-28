
<template>
  <div class="module-page">
    <div class="page-header">
      <div>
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
          <el-icon :size="36"><component :is="icon" /></el-icon>
        </div>
        <h3>{{ title }}</h3>
        <p>{{ description }}</p>
        <el-tag type="info">功能页面已创建</el-tag>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { Plus } from '@element-plus/icons-vue'

defineProps({
  title: {
    type: String,
    required: true
  },
  description: {
    type: String,
    default: ''
  },
  icon: {
    type: [Object, Function],
    default: null
  },
  showAdd: {
    type: Boolean,
    default: true
  },
  addText: {
    type: String,
    default: '新增'
  }
})

function handleAdd() {
  // 后续接入具体模块的新增功能
}
</script>

<style scoped>
.module-page {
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

.module-card {
  min-height: 350px;
  border-radius: 10px;
}

.module-content {
  min-height: 300px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #8491a5;
  text-align: center;
}

.module-icon {
  width: 76px;
  height: 76px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 18px;
  background: #edf4ff;
  color: #409eff;
}

.module-content h3 {
  margin: 20px 0 8px;
  color: #263750;
  font-size: 18px;
}

.module-content p {
  margin: 0 0 18px;
  font-size: 14px;
}
</style>
