<template>
  <div class="login-page">
    <div class="login-aurora-blue"></div>
    <div class="login-aurora-purple"></div>

    <div class="login-layout">
      <!-- 左侧品牌介绍（Apple 官网风排版） -->
      <section class="login-copy">
        <div class="brand-logo">
          <div class="logo-icon">
            <el-icon><Cpu /></el-icon>
          </div>
          <span>ChipFlow</span>
        </div>

        <div class="eyebrow">SMART MANUFACTURING PLATFORM</div>

        <h1>
          让芯片制造<br />
          更智能、更透明。
        </h1>

        <p class="subtitle">
          面向芯片制造企业的一体化智能运营管理平台，实现产品主数据、工艺路线、工单批次、设备调度与质量追溯的全流程数字化协同。
        </p>

        <div class="feature-pills">
          <span class="pill-item"><i class="dot"></i>生产执行管理</span>
          <span class="pill-item"><i class="dot"></i>工艺路线版本</span>
          <span class="pill-item"><i class="dot"></i>设备状态联动</span>
          <span class="pill-item"><i class="dot"></i>良率与追溯</span>
        </div>
      </section>

      <!-- 右侧毛玻璃登录卡片 -->
      <section class="login-card">
        <div class="card-header">
          <div class="card-eyebrow">WELCOME BACK</div>
          <h2>欢迎回来</h2>
          <p>登录 ChipFlow，开启智能制造管理工作台</p>
        </div>

        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          class="login-form"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username">
            <label class="form-label">用户名</label>
            <el-input
              v-model="loginForm.username"
              size="large"
              placeholder="请输入用户名"
              :prefix-icon="User"
              clearable
            />
          </el-form-item>

          <el-form-item prop="password">
            <label class="form-label">密码</label>
            <el-input
              v-model="loginForm.password"
              size="large"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <div class="role-quick-login">
            <label class="form-label">角色选择</label>
            <el-select v-model="selectedRole" size="small" placeholder="请选择角色" class="role-select">
              <el-option v-for="role in roles" :key="role.code" :label="role.label" :value="role.code" />
            </el-select>
          </div>
          <div class="form-hint">请使用管理员分配的账号手动登录</div>

          <el-button
            class="login-button"
            type="primary"
            size="large"
            :loading="loading"
            @click="handleLogin"
          >
            {{ loading ? '正在登录...' : '登录工作台' }}
            <el-icon v-if="!loading"><ArrowRight /></el-icon>
          </el-button>
        </el-form>

        <div class="login-footer">© 2026 ChipFlow Smart Manufacturing</div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Cpu, ArrowRight } from '@element-plus/icons-vue'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref(null)
const loading = ref(false)
const selectedRole = ref('')
const roles = [
  { code: 'ADMIN', label: '系统管理员' },
  { code: 'ENGINEER', label: '工程师' },
  { code: 'PRODUCTION', label: '生产人员' },
  { code: 'QUALITY', label: '质量人员' },
  { code: 'EQUIPMENT', label: '设备人员' }
]

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (loading.value) return

  try {
    await loginFormRef.value.validate()
    loading.value = true

    await userStore.login({
      username: loginForm.username,
      password: loginForm.password,
      roleCode: selectedRole.value
    })

    ElMessage.success('登录成功')
    router.push(userStore.defaultHomePath)
  } catch (error) {
    if (error !== false) {
      ElMessage.error(
        error?.message || '登录失败，请检查用户名和密码'
      )
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  position: relative;
  min-height: 100vh;
  padding: 56px 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background: #f5f5f7;
  color: #1d1d1f;
}

.login-aurora-blue,
.login-aurora-purple {
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
  filter: blur(130px);
}

.login-aurora-blue {
  width: 720px;
  height: 720px;
  top: -220px;
  left: -180px;
  background: radial-gradient(
    circle,
    rgba(52, 141, 255, 0.32),
    rgba(52, 141, 255, 0.08) 50%,
    transparent 72%
  );
  animation: loginFloatBlue 20s ease-in-out infinite alternate;
}

.login-aurora-purple {
  width: 680px;
  height: 680px;
  right: -180px;
  bottom: -220px;
  background: radial-gradient(
    circle,
    rgba(150, 92, 255, 0.28),
    rgba(150, 92, 255, 0.08) 50%,
    transparent 72%
  );
  animation: loginFloatPurple 24s ease-in-out infinite alternate-reverse;
}

@keyframes loginFloatBlue {
  0% {
    transform: translate(-4%, -3%) scale(1);
  }
  100% {
    transform: translate(6%, 5%) scale(1.08);
  }
}

@keyframes loginFloatPurple {
  0% {
    transform: translate(4%, 3%) scale(1);
  }
  100% {
    transform: translate(-5%, -4%) scale(1.07);
  }
}

.login-layout {
  position: relative;
  z-index: 1;
  width: min(1120px, 100%);
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(360px, 430px);
  gap: 72px;
  align-items: center;
}

.brand-logo {
  display: inline-flex;
  align-items: center;
  gap: 11px;
  font-size: 21px;
  font-weight: 700;
  letter-spacing: -0.02em;
  color: #1d1d1f;
  margin-bottom: 36px;
}

.logo-icon {
  width: 38px;
  height: 38px;
  border-radius: 12px;
  background: linear-gradient(135deg, #0071e3, #4a9cff);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  box-shadow: 0 10px 26px rgba(0, 113, 227, 0.28);
}

.eyebrow {
  color: #0071e3;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.2em;
  text-transform: uppercase;
  margin-bottom: 16px;
}

.login-copy h1 {
  margin: 0 0 22px;
  font-size: 56px;
  line-height: 1.08;
  font-weight: 700;
  letter-spacing: -0.03em;
  color: #1d1d1f;
}

.subtitle {
  max-width: 540px;
  color: #6e6e73;
  font-size: 17px;
  line-height: 1.75;
  margin: 0 0 32px;
}

.feature-pills {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.pill-item {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 8px 15px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.62);
  border: 1px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 8px 22px rgba(45, 60, 100, 0.06);
  backdrop-filter: blur(18px);
  color: #1d1d1f;
  font-size: 13px;
  font-weight: 600;
}

.dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #0071e3;
}

.login-card {
  padding: 36px 32px 28px;
  border-radius: 24px;
  border: 1px solid rgba(255, 255, 255, 0.78);
  background: rgba(255, 255, 255, 0.62);
  box-shadow:
    0 28px 80px rgba(54, 70, 120, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(30px) saturate(135%);
  -webkit-backdrop-filter: blur(30px) saturate(135%);
}

.card-header {
  margin-bottom: 26px;
}

.card-eyebrow {
  color: #0071e3;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  margin-bottom: 8px;
}

.card-header h2 {
  margin: 0 0 8px;
  font-size: 28px;
  font-weight: 700;
  letter-spacing: -0.02em;
  color: #1d1d1f;
}

.card-header p {
  margin: 0;
  color: #6e6e73;
  font-size: 14px;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.form-label {
  display: block;
  width: 100%;
  margin-bottom: 6px;
  color: #6e6e73;
  font-size: 13px;
  font-weight: 600;
}

.login-form :deep(.el-input__wrapper) {
  height: 48px;
  border-radius: 12px !important;
}

.form-hint {
  margin: 4px 0 20px;
  color: #86868b;
  font-size: 12.5px;
}

.login-button {
  width: 100%;
  height: 48px;
  font-size: 15px;
  font-weight: 600;
  border-radius: 999px !important;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.login-footer {
  margin-top: 22px;
  text-align: center;
  color: #86868b;
  font-size: 12px;
}

@media (prefers-reduced-motion: reduce) {
  .login-aurora-blue,
  .login-aurora-purple {
    animation: none;
  }
}

@media (max-width: 900px) {
  .login-layout {
    grid-template-columns: 1fr;
    gap: 40px;
    max-width: 480px;
  }

  .login-copy h1 {
    font-size: 40px;
  }

  .brand-logo {
    margin-bottom: 22px;
  }
}

@media (max-width: 520px) {
  .login-page {
    padding: 36px 16px;
  }

  .login-copy h1 {
    font-size: 34px;
  }

  .login-card {
    padding: 28px 22px 22px;
  }
}

.role-quick-login { margin-bottom: 12px; }
.role-select { width: 100%; }
.role-select :deep(.el-select__wrapper) { min-height: 34px; border-radius: 9px !important; }

</style>
