<template>
  <aside class="sidebar">
    <router-link :to="defaultHomePath" class="logo">
      <div class="logo-icon">C</div>
      <span>ChipFlow</span>
    </router-link>

    <div v-if="hasRole(['ADMIN', 'ENGINEER'])" class="menu-title">运营管理</div>

    <router-link v-if="hasRole(['ADMIN'])" to="/dashboard" class="menu-item">
      <el-icon class="menu-icon"><Odometer /></el-icon>
      <span>运营总览</span>
    </router-link>

    <router-link v-if="hasRole(['ADMIN', 'ENGINEER'])" to="/products" class="menu-item">
      <el-icon class="menu-icon"><Box /></el-icon>
      <span>产品管理</span>
    </router-link>

    <router-link v-if="hasRole(['ADMIN', 'ENGINEER'])" to="/process-routes" class="menu-item">
      <el-icon class="menu-icon"><Operation /></el-icon>
      <span>工艺路线</span>
    </router-link>

    <router-link v-if="hasRole(['ADMIN'])" to="/work-orders" class="menu-item">
      <el-icon class="menu-icon"><Tickets /></el-icon>
      <span>生产工单</span>
    </router-link>

    <div v-if="hasRole(['ADMIN', 'PRODUCTION', 'EQUIPMENT'])" class="menu-title">生产执行</div>

    <router-link v-if="hasRole(['ADMIN', 'PRODUCTION'])" to="/production-lots" class="menu-item">
      <el-icon class="menu-icon"><DataLine /></el-icon>
      <span>生产批次</span>
    </router-link>

    <router-link v-if="hasRole(['ADMIN', 'EQUIPMENT'])" to="/equipments" class="menu-item">
      <el-icon class="menu-icon"><Monitor /></el-icon>
      <span>设备管理</span>
    </router-link>

    <router-link
        v-if="hasRole(['ADMIN', 'EQUIPMENT'])"
        to="/iot-monitor"
        class="menu-item"
    >
      <el-icon class="menu-icon"><TrendCharts /></el-icon>
      <span>物联网监控</span>
    </router-link>


    <router-link v-if="hasRole(['ADMIN', 'PRODUCTION'])" to="/operation-tasks" class="menu-item">
      <el-icon class="menu-icon"><SetUp /></el-icon>
      <span>工序任务</span>
    </router-link>

    <router-link v-if="hasRole(['ADMIN', 'PRODUCTION'])" to="/production-reports" class="menu-item">
      <el-icon class="menu-icon"><DocumentChecked /></el-icon>
      <span>生产报工</span>
    </router-link>

    <div v-if="hasRole(['ADMIN', 'QUALITY'])" class="menu-title">质量与追溯</div>

    <router-link v-if="hasRole(['ADMIN', 'QUALITY'])" to="/chips" class="menu-item">
      <el-icon class="menu-icon"><Cpu /></el-icon>
      <span>芯片追溯</span>
    </router-link>

    <div v-if="hasRole(['ADMIN'])" class="menu-title">系统管理</div>

    <router-link v-if="hasRole(['ADMIN'])" to="/users" class="menu-item">
      <el-icon class="menu-icon"><User /></el-icon>
      <span>用户管理</span>
    </router-link>
  </aside>
</template>

<script setup>
import {
  Odometer,
  Box,
  Operation,
  Tickets,
  DataLine,
  Monitor,
  TrendCharts,
  SetUp,
  DocumentChecked,
  Cpu,
  User
} from '@element-plus/icons-vue'
import { computed } from 'vue'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const hasRole = (roles) => userStore.hasAnyRole(roles)
const defaultHomePath = computed(() => userStore.defaultHomePath)
</script>
