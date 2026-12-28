
<template>
  <div class="dashboard">
    <div class="welcome">
      <div>
        <h2>欢迎使用 ChipFlow</h2>
        <p>芯片制造企业智能运营管理平台</p>
      </div>
      <el-tag type="success">系统运行中</el-tag>
    </div>

    <div class="stat-grid">
      <el-card shadow="never" v-for="item in statistics" :key="item.title">
        <div class="stat-title">{{ item.title }}</div>
        <div class="stat-value">{{ item.value }}</div>
        <div class="stat-desc">{{ item.desc }}</div>
      </el-card>
    </div>

    <div class="content-grid">
      <el-card shadow="never">
        <template #header>
          <span>系统功能</span>
        </template>

        <div class="feature-grid">
          <div
              v-for="item in features"
              :key="item.title"
              class="feature-item"
              @click="$router.push(item.path)"
          >
            <el-icon :size="25"><component :is="item.icon" /></el-icon>
            <span>{{ item.title }}</span>
          </div>
        </div>
      </el-card>

      <el-card shadow="never">
        <template #header>
          <span>系统信息</span>
        </template>

        <div class="system-info">
          <p><span>平台名称</span><strong>ChipFlow</strong></p>
          <p><span>后端服务</span><el-tag type="success">已连接</el-tag></p>
          <p><span>前端框架</span><strong>Vue 3</strong></p>
          <p><span>后端框架</span><strong>Spring Boot</strong></p>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import {
  Box,
  Operation,
  Tickets,
  DataLine,
  SetUp,
  Cpu,
  User
} from '@element-plus/icons-vue'

const statistics = [
  { title: '产品总数', value: '—', desc: '产品基础信息' },
  { title: '生产工单', value: '—', desc: '生产计划管理' },
  { title: '生产批次', value: '—', desc: '批次执行情况' },
  { title: '芯片档案', value: '—', desc: '芯片追溯管理' }
]

const features = [
  { title: '产品管理', path: '/products', icon: Box },
  { title: '工艺路线', path: '/process-routes', icon: Operation },
  { title: '工单管理', path: '/work-orders', icon: Tickets },
  { title: '生产批次', path: '/production-lots', icon: DataLine },
  { title: '生产任务', path: '/operation-tasks', icon: SetUp },
  { title: '芯片追溯', path: '/chips', icon: Cpu },
  { title: '用户管理', path: '/users', icon: User }
]
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.welcome {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 28px 32px;
  background: linear-gradient(110deg, #17243b, #294d78);
  border-radius: 12px;
  color: white;
}

.welcome h2 {
  margin: 0 0 10px;
  font-size: 24px;
}

.welcome p {
  margin: 0;
  color: #c8d7eb;
  font-size: 14px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.stat-title {
  color: #7c8aa5;
  font-size: 14px;
}

.stat-value {
  margin: 16px 0 8px;
  color: #17243b;
  font-size: 28px;
  font-weight: 700;
}

.stat-desc {
  color: #a0aabd;
  font-size: 12px;
}

.content-grid {
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: 18px;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
}

.feature-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 24px 10px;
  border-radius: 8px;
  background: #f5f7fb;
  color: #415675;
  cursor: pointer;
  transition: 0.2s;
}

.feature-item:hover {
  background: #e8f1ff;
  color: #409eff;
}

.system-info p {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  margin: 0;
  border-bottom: 1px solid #edf0f5;
}

.system-info span {
  color: #8491a5;
}

.system-info strong {
  color: #263750;
}

@media (max-width: 1000px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .content-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 600px) {
  .stat-grid {
    grid-template-columns: 1fr;
  }

  .feature-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
