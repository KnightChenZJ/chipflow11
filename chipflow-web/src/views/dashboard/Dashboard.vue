<template>
  <div class="dashboard">
    <section class="hero-card">
      <div class="hero-copy">
        <div class="hero-eyebrow">SMART MANUFACTURING OS</div>
        <h1>欢迎使用 ChipFlow</h1>
        <p>面向芯片制造企业的一体化智能运营管理平台，覆盖产品、工艺路线、工单、批次、设备与报工全流程协同。</p>
      </div>
      <div class="hero-status">
        <span class="status-dot"></span>
        <span>系统运行正常</span>
      </div>
    </section>

    <div class="stat-grid">
      <el-card shadow="never" class="stat-card" v-for="item in statistics" :key="item.title">
        <div class="stat-title">{{ item.title }}</div>
        <div class="stat-value">{{ item.value }}</div>
        <div class="stat-desc">{{ item.desc }}</div>
      </el-card>
    </div>

    <div class="content-grid">
      <el-card shadow="never">
        <template #header>
          <div class="panel-heading"><span>快捷入口</span><small>Core Modules</small></div>
        </template>
        <div class="feature-grid">
          <div v-for="item in features" :key="item.title" class="feature-item" @click="$router.push(item.path)">
            <div class="feature-icon-wrap">
              <el-icon :size="22"><component :is="item.icon" /></el-icon>
            </div>
            <span>{{ item.title }}</span>
          </div>
        </div>
      </el-card>

      <el-card shadow="never">
        <template #header>
          <div class="panel-heading"><span>系统信息</span><small>Runtime</small></div>
        </template>
        <dl class="system-info">
          <div><dt>平台名称</dt><dd>ChipFlow</dd></div>
          <div><dt>后端服务</dt><dd><el-tag type="success" effect="light">已连接</el-tag></dd></div>
          <div><dt>前端框架</dt><dd>Vue 3 + Element Plus</dd></div>
          <div><dt>后端框架</dt><dd>Spring Boot + MyBatis</dd></div>
          <div><dt>界面风格</dt><dd>Light Aurora Glass</dd></div>
        </dl>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { Box, Operation, Tickets, DataLine, Monitor, SetUp, DocumentChecked, Cpu, User } from '@element-plus/icons-vue'

const statistics = [
  { title: '产品总数', value: '—', desc: '芯片产品基础主数据' },
  { title: '生产工单', value: '—', desc: '计划排产与完工状态' },
  { title: '生产批次', value: '—', desc: '批次流转与补产轮次' },
  { title: '芯片档案', value: '—', desc: '全流程质量追溯' }
]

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
</script>

<style scoped>
.dashboard { display: flex; flex-direction: column; gap: 20px; }
.hero-card { position: relative; overflow: hidden; display: flex; justify-content: space-between; align-items: flex-end; gap: 24px; padding: 36px 40px; border-radius: 22px; border: 1px solid rgba(255, 255, 255, 0.78); background: radial-gradient(circle at 86% 20%, rgba(70, 175, 255, 0.22), transparent 44%), radial-gradient(circle at 12% 85%, rgba(185, 125, 255, 0.16), transparent 48%), rgba(255, 255, 255, 0.66); backdrop-filter: blur(28px) saturate(135%); -webkit-backdrop-filter: blur(28px) saturate(135%); box-shadow: 0 20px 54px rgba(45, 60, 100, 0.08), inset 0 1px 0 rgba(255, 255, 255, 0.88); }
.hero-copy { max-width: 640px; }
.hero-eyebrow { color: #0071e3; font-size: 11px; font-weight: 700; letter-spacing: 0.16em; text-transform: uppercase; margin-bottom: 10px; }
.hero-copy h1 { margin: 0 0 12px; font-size: 38px; line-height: 1.1; font-weight: 700; letter-spacing: -0.03em; color: #1d1d1f; }
.hero-copy p { margin: 0; color: #6e6e73; font-size: 15px; line-height: 1.65; }
.hero-status { display: inline-flex; align-items: center; gap: 8px; flex-shrink: 0; padding: 9px 16px; border-radius: 999px; background: rgba(255, 255, 255, 0.78); border: 1px solid rgba(255, 255, 255, 0.9); box-shadow: 0 8px 22px rgba(45, 60, 100, 0.07); color: #1d1d1f; font-size: 13px; font-weight: 600; }
.status-dot { width: 9px; height: 9px; border-radius: 50%; background: #30a46c; box-shadow: 0 0 0 4px rgba(48, 164, 108, 0.14); }
.stat-grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 16px; }
.stat-card:hover { transform: translateY(-3px); box-shadow: var(--cf-glass-shadow-hover) !important; }
.stat-title { color: #6e6e73; font-size: 13px; font-weight: 600; }
.stat-value { margin: 14px 0 8px; color: #1d1d1f; font-size: 32px; font-weight: 700; letter-spacing: -0.02em; }
.stat-desc { color: #86868b; font-size: 12px; }
.content-grid { display: grid; grid-template-columns: 1.55fr 1fr; gap: 18px; }
.panel-heading { display: flex; justify-content: space-between; align-items: center; }
.panel-heading small { color: #86868b; font-size: 12px; font-weight: 500; }
.feature-grid { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 14px; }
.feature-item { display: flex; flex-direction: column; align-items: center; gap: 12px; padding: 22px 12px; border-radius: 14px; border: 1px solid rgba(255, 255, 255, 0.72); background: rgba(255, 255, 255, 0.56); color: #1d1d1f; font-size: 13.5px; font-weight: 600; cursor: pointer; transition: transform 0.28s var(--cf-ease), background 0.25s ease, box-shadow 0.25s ease, color 0.2s ease; }
.feature-icon-wrap { width: 44px; height: 44px; border-radius: 12px; background: rgba(0, 113, 227, 0.09); color: #0071e3; display: flex; align-items: center; justify-content: center; transition: background 0.25s ease, color 0.25s ease, transform 0.25s ease; }
.feature-item:hover { transform: translateY(-3px); background: rgba(255, 255, 255, 0.9); color: #0071e3; box-shadow: 0 14px 32px rgba(0, 113, 227, 0.11); }
.feature-item:hover .feature-icon-wrap { background: #0071e3; color: #fff; transform: scale(1.05); }
.system-info { margin: 0; }
.system-info div { display: flex; justify-content: space-between; align-items: center; gap: 16px; padding: 13px 0; border-bottom: 1px solid rgba(29, 29, 31, 0.06); font-size: 13.5px; }
.system-info div:last-child { border-bottom: 0; }
.system-info dt { color: #6e6e73; }
.system-info dd { margin: 0; color: #1d1d1f; font-weight: 600; text-align: right; }
@media (max-width: 1080px) { .stat-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); } .content-grid { grid-template-columns: 1fr; } }
@media (max-width: 680px) { .hero-card { flex-direction: column; align-items: flex-start; padding: 28px 24px; } .hero-copy h1 { font-size: 30px; } .stat-grid { grid-template-columns: 1fr; } .feature-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); } }
</style>
