
<template>
  <ModulePage
      title="芯片追溯管理"
      description="查询芯片档案、生产批次、工艺流程及质量追溯信息"
      :icon="Cpu"
      add-text="新增芯片档案"
  />
</template>

<script setup>
import ModulePage from '../../components/ModulePage.vue'
import { Cpu } from '@element-plus/icons-vue'
</script>
