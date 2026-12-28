
<template>
  <aside class="sidebar">
    <div class="logo">
      <div class="logo-icon">C</div>
      <span>ChipFlow</span>
    </div>

    <div class="menu-title">运营管理</div>

    <router-link to="/dashboard" class="menu-item">
      <span class="menu-icon">▦</span>
      运营总览
    </router-link>

    <router-link to="/products" class="menu-item">
      <span class="menu-icon">▣</span>
      产品管理
    </router-link>

    <router-link to="/process-routes" class="menu-item">
      <span class="menu-icon">⌘</span>
      工艺路线
    </router-link>

    <router-link to="/work-orders" class="menu-item">
      <span class="menu-icon">▤</span>
      生产工单
    </router-link>

    <div class="menu-title">生产执行</div>

    <router-link to="/production-lots" class="menu-item">
      <span class="menu-icon">▧</span>
      生产批次
    </router-link>

    <router-link to="/equipments" class="menu-item">
      <span class="menu-icon">⚙</span>
      设备管理
    </router-link>

    <router-link to="/operation-tasks" class="menu-item">
      <span class="menu-icon">☷</span>
      工序任务
    </router-link>

    <router-link to="/production-reports" class="menu-item">
      <span class="menu-icon">▤</span>
      生产报工
    </router-link>

    <div class="menu-title">质量与追溯</div>

    <router-link to="/chips" class="menu-item">
      <span class="menu-icon">◇</span>
      芯片追溯
    </router-link>

    <div class="menu-title">系统管理</div>

    <router-link to="/users" class="menu-item">
      <span class="menu-icon">♙</span>
      用户管理
    </router-link>
  </aside>
</template>
