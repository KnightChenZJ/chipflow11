
<template>
  <header class="topbar">
    <div class="topbar-left">
      <span class="breadcrumb">芯片制造企业智能运营管理平台</span>
    </div>

    <div class="topbar-right">
      <el-tooltip content="消息通知">
        <el-button circle text>
          <el-icon><Bell /></el-icon>
        </el-button>
      </el-tooltip>

      <el-divider direction="vertical" />

      <el-dropdown @command="handleCommand">
        <div class="user-info">
          <el-avatar :size="34">
            {{ avatarText }}
          </el-avatar>

          <span>{{ userStore.realName }}</span>

          <el-icon><ArrowDown /></el-icon>
        </div>

        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="logout">
              退出登录
            </el-dropdown-item>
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

const avatarText = computed(() => {
  return userStore.realName?.charAt(0) || '用'
})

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
.topbar {
  height: 70px;
  background: #fff;
  border-bottom: 1px solid #e8edf5;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 30px;
  position: sticky;
  top: 0;
  z-index: 10;
}

.breadcrumb {
  color: #7c8aa5;
  font-size: 13px;
}

.topbar-right,
.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info {
  cursor: pointer;
  color: #344054;
  font-size: 14px;
  outline: none;
}

@media (max-width: 600px) {
  .topbar {
    padding: 0 15px;
  }
}
</style>
