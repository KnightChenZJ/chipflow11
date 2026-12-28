
<template>
  <ModulePage
      title="用户管理"
      description="管理系统用户、账号状态及角色权限"
      :icon="User"
      add-text="新增用户"
  />
</template>

<script setup>
import ModulePage from '../../components/ModulePage.vue'
import { User } from '@element-plus/icons-vue'
</script>
