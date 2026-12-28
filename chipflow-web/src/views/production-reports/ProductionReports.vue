
<template>
  <ModulePage
      title="生产报工管理"
      description="记录生产数量、合格数量、异常情况及工序完成进度"
      :icon="Finished"
      add-text="新增生产报工"
  />
</template>

<script setup>
import ModulePage from '../../components/ModulePage.vue'
import { Finished } from '@element-plus/icons-vue'
</script>
