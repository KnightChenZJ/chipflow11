<template>
  <header class="topbar">
    <div class="topbar-left">
      <span class="eyebrow-dot"></span>
      <span class="breadcrumb">ChipFlow · 芯片制造企业智能运营管理平台</span>
    </div>
    <div class="topbar-right">
      <el-tooltip content="消息通知">
        <el-button circle text class="icon-btn">
          <el-icon><Bell /></el-icon>
        </el-button>
      </el-tooltip>
      <el-dropdown @command="handleCommand">
        <div class="user-info">
          <el-avatar :size="28" class="user-avatar">{{ avatarText }}</el-avatar>
          <span class="user-name">{{ userStore.realName }}</span>
          <el-icon class="caret"><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const avatarText = computed(() => userStore.realName?.charAt(0) || '用')

const handleCommand = async (command) => {
  if (command === 'logout') {
    try {
      await userStore.logout()
      ElMessage.success('已退出登录')
    } catch {
      ElMessage.warning('退出请求未成功，已清除本地登录状态')
    } finally {
      router.replace('/login')
    }
  }
}
</script>

<style scoped>
.topbar { height: 58px; background: rgba(255, 255, 255, 0.72); backdrop-filter: blur(22px) saturate(135%); -webkit-backdrop-filter: blur(22px) saturate(135%); border-bottom: 1px solid rgba(29, 29, 31, 0.07); display: flex; align-items: center; justify-content: space-between; padding: 0 32px; position: sticky; top: 0; z-index: 15; }
.topbar-left { display: flex; align-items: center; gap: 10px; }
.eyebrow-dot { width: 8px; height: 8px; border-radius: 50%; background: #30a46c; box-shadow: 0 0 0 4px rgba(48, 164, 108, 0.14); }
.breadcrumb { color: #6e6e73; font-size: 13px; font-weight: 500; letter-spacing: -0.01em; }
.topbar-right { display: flex; align-items: center; gap: 10px; }
.icon-btn { color: #515154; }
.user-info { display: flex; align-items: center; gap: 9px; padding: 4px 12px 4px 5px; border-radius: 999px; border: 1px solid rgba(255, 255, 255, 0.78); background: rgba(255, 255, 255, 0.62); box-shadow: 0 4px 14px rgba(45, 60, 100, 0.06); cursor: pointer; color: #1d1d1f; font-size: 13px; font-weight: 600; outline: none; transition: background 0.2s ease, box-shadow 0.2s ease; }
.user-info:hover { background: rgba(255, 255, 255, 0.92); box-shadow: 0 6px 18px rgba(0, 113, 227, 0.1); }
.user-avatar { background: linear-gradient(135deg, #0071e3, #4a9cff); color: #fff; font-size: 12px; font-weight: 700; }
.caret { font-size: 12px; color: #86868b; }
@media (max-width: 600px) { .topbar { padding: 0 16px; } .breadcrumb { display: none; } }
</style>
