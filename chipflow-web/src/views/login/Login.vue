
<template>
  <div class="login-page">
    <!-- 左侧品牌区域 -->
    <section class="login-brand">
      <div class="brand-content">
        <div class="brand-logo">
          <div class="logo-icon">
            <el-icon><Cpu /></el-icon>
          </div>
          <span>Chip<span class="logo-highlight">Flow</span></span>
        </div>

        <div class="brand-intro">
          <div class="intro-tag">SMART MANUFACTURING PLATFORM</div>
          <h1>让芯片制造<br />更加智能、高效</h1>
          <p>
            面向芯片制造企业的一体化智能运营管理平台，
            实现生产流程数字化、工艺管理标准化和制造过程透明化。
          </p>

          <div class="brand-features">
            <div class="feature-item">
              <span class="feature-dot"></span>
              <span>生产执行管理</span>
            </div>
            <div class="feature-item">
              <span class="feature-dot"></span>
              <span>工艺路线管理</span>
            </div>
            <div class="feature-item">
              <span class="feature-dot"></span>
              <span>质量追溯分析</span>
            </div>
          </div>
        </div>

        <div class="brand-footer">
          <span>CHIPFLOW SMART MANUFACTURING</span>
          <span>© 2026 ChipFlow</span>
        </div>
      </div>
    </section>

    <!-- 右侧登录区域 -->
    <section class="login-panel">
      <div class="login-container">
        <div class="welcome-text">
          <div class="welcome-label">WELCOME BACK</div>
          <h2>欢迎回来</h2>
          <p>登录 ChipFlow，开启智能制造管理之旅</p>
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

          <div class="form-extra">
            <span>请使用管理员分配的账号登录</span>
          </div>

          <el-button
              class="login-button"
              type="primary"
              size="large"
              :loading="loading"
              @click="handleLogin"
          >
            {{ loading ? '正在登录...' : '登 录' }}
            <el-icon v-if="!loading"><ArrowRight /></el-icon>
          </el-button>
        </el-form>

        <div class="login-bottom">
          <span>登录即表示你同意平台的使用规范</span>
        </div>
      </div>
    </section>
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
      password: loginForm.password
    })

    ElMessage.success('登录成功')
    router.push('/dashboard')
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
/* ===== 页面整体 ===== */
.login-page {
  min-height: 100vh;
  display: flex;
  overflow: hidden;
  position: relative;
  background:
      radial-gradient(
          ellipse at 75% 15%,
          rgba(112, 151, 255, 0.09),
          transparent 40%
      ),
      linear-gradient(120deg, #f3f6fc, #ffffff 65%);
}

/* ===== 左侧品牌区域 ===== */
.login-brand {
  width: 52%;
  min-height: 100vh;
  flex-shrink: 0;
  position: relative;
  isolation: isolate;
  overflow: visible;
  display: flex;
  align-items: center;
  background:
      radial-gradient(
          circle at 15% 20%,
          rgba(76, 145, 255, 0.24),
          transparent 35%
      ),
      radial-gradient(
          circle at 80% 85%,
          rgba(74, 112, 211, 0.2),
          transparent 40%
      ),
      linear-gradient(135deg, #17243b 0%, #203d64 55%, #254b78 100%);
  color: #ffffff;
}

/* 左侧光影 */
.login-brand::before {
  content: "";
  position: absolute;
  inset: 0;
  z-index: -1;
  background:
      radial-gradient(
          ellipse at 20% 80%,
          rgba(52, 130, 255, 0.2),
          transparent 45%
      ),
      radial-gradient(
          ellipse at 80% 15%,
          rgba(104, 160, 255, 0.15),
          transparent 40%
      );
  animation: ambientFlow 9s ease-in-out infinite alternate;
}

/* 右侧边缘柔化 */
.login-brand::after {
  content: "";
  position: absolute;
  z-index: 1;
  top: -10%;
  right: -100px;
  width: 200px;
  height: 120%;
  pointer-events: none;
  background: linear-gradient(
      90deg,
      rgba(37, 75, 120, 0.7),
      rgba(37, 75, 120, 0.25),
      rgba(255, 255, 255, 0)
  );
  filter: blur(28px);
}

.brand-content {
  width: 100%;
  max-width: 680px;
  margin: 0 auto;
  padding: 60px 9%;
  position: relative;
  z-index: 2;
}

/* Logo */
.brand-logo {
  display: flex;
  align-items: center;
  gap: 13px;
  font-size: 27px;
  font-weight: 750;
  letter-spacing: -0.8px;
}

.logo-icon {
  width: 43px;
  height: 43px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 13px;
  font-size: 25px;
  color: #ffffff;
  background: linear-gradient(135deg, #4b9bff, #7169ee);
  box-shadow: 0 8px 25px rgba(48, 126, 255, 0.35);
}

.logo-highlight {
  color: #69b4ff;
}

/* 品牌介绍 */
.brand-intro {
  margin-top: 125px;
  max-width: 490px;
  animation: fadeUp 0.8s ease both;
}

.intro-tag {
  display: inline-block;
  padding: 8px 13px;
  border: 1px solid rgba(138, 187, 255, 0.25);
  border-radius: 30px;
  color: #9ecbff;
  background: rgba(87, 148, 225, 0.12);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 1.8px;
}

.brand-intro h1 {
  margin: 27px 0 22px;
  font-size: clamp(34px, 4vw, 48px);
  line-height: 1.45;
  letter-spacing: 2px;
  font-weight: 750;
}

.brand-intro p {
  max-width: 440px;
  color: rgba(230, 240, 255, 0.72);
  font-size: 15px;
  line-height: 2;
  letter-spacing: 0.3px;
}

/* 品牌功能 */
.brand-features {
  display: flex;
  flex-wrap: wrap;
  gap: 23px;
  margin-top: 45px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 9px;
  color: rgba(239, 246, 255, 0.85);
  font-size: 13px;
}

.feature-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #64b3ff;
  box-shadow: 0 0 12px rgba(100, 179, 255, 0.8);
}

/* 左侧底部 */
.brand-footer {
  position: absolute;
  left: 9%;
  right: 9%;
  bottom: 35px;
  display: flex;
  justify-content: space-between;
  color: rgba(218, 232, 255, 0.42);
  font-size: 10px;
  letter-spacing: 1px;
}

/* ===== 右侧登录区域 ===== */
.login-panel {
  flex: 1;
  min-width: 0;
  min-height: 100vh;
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 7%;
  background:
      radial-gradient(
          ellipse at 10% 20%,
          rgba(105, 155, 255, 0.055),
          transparent 45%
      ),
      radial-gradient(
          ellipse at 90% 90%,
          rgba(120, 145, 240, 0.045),
          transparent 45%
      ),
      #ffffff;
}

.login-container {
  width: 100%;
  max-width: 390px;
  animation: fadeUp 0.7s ease both;
}

/* 欢迎文字 */
.welcome-text {
  margin-bottom: 42px;
}

.welcome-label {
  margin-bottom: 13px;
  color: #668de0;
  font-size: 11px;
  font-weight: 750;
  letter-spacing: 2.5px;
}

.welcome-text h2 {
  margin: 0;
  color: #17243b;
  font-size: 32px;
  font-weight: 750;
  letter-spacing: 1px;
}

.welcome-text p {
  margin-top: 13px;
  color: #8a96aa;
  font-size: 14px;
}

/* 表单 */
.login-form {
  width: 100%;
}

.login-form :deep(.el-form-item) {
  display: block;
  margin-bottom: 25px;
}

.form-label {
  display: block;
  margin-bottom: 11px;
  color: #35435a;
  font-size: 13px;
  font-weight: 650;
}

.login-form :deep(.el-input__wrapper) {
  min-height: 48px;
  padding: 0 15px;
  border-radius: 10px;
  background: #f7f9fc;
  box-shadow: 0 0 0 1px #e9edf4 inset;
  transition: all 0.25s ease;
}

.login-form :deep(.el-input__wrapper:hover) {
  background: #ffffff;
  box-shadow: 0 0 0 1px #b9c9e7 inset;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  background: #ffffff;
  box-shadow:
      0 0 0 1px #638de0 inset,
      0 0 0 4px rgba(99, 141, 224, 0.1);
}

.login-form :deep(.el-input__inner) {
  color: #26364f;
  font-size: 14px;
}

.login-form :deep(.el-input__inner::placeholder) {
  color: #b1bac9;
}

.login-form :deep(.el-input__prefix-inner) {
  color: #8b9bb5;
  font-size: 17px;
}

/* 表单提示 */
.form-extra {
  margin: 2px 0 27px;
  color: #9ba6b7;
  font-size: 12px;
}

/* 登录按钮 */
.login-button {
  width: 100%;
  height: 49px;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
  border: none;
  border-radius: 10px;
  background: linear-gradient(110deg, #397ee8, #587de9, #716de9);
  box-shadow: 0 8px 20px rgba(77, 119, 224, 0.23);
  color: #ffffff;
  font-size: 15px;
  font-weight: 650;
  letter-spacing: 3px;
  transition: all 0.25s ease;
}

.login-button:hover {
  transform: translateY(-2px);
  background: linear-gradient(110deg, #478af1, #668af0, #817af0);
  box-shadow: 0 12px 25px rgba(77, 119, 224, 0.32);
}

.login-button:active {
  transform: translateY(0);
}

/* 登录底部 */
.login-bottom {
  margin-top: 38px;
  text-align: center;
  color: #aab3c1;
  font-size: 12px;
}

/* ===== 动画 ===== */
@keyframes fadeUp {
  from {
    opacity: 0;
    transform: translateY(18px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes ambientFlow {
  0% {
    opacity: 0.65;
    transform: scale(1);
  }

  100% {
    opacity: 1;
    transform: scale(1.06);
  }
}

/* ===== 响应式布局 ===== */
@media (max-width: 1000px) {
  .login-brand {
    width: 46%;
  }

  .brand-content {
    padding-left: 8%;
    padding-right: 8%;
  }

  .brand-intro h1 {
    font-size: 36px;
  }

  .brand-features {
    gap: 14px;
  }

  .login-panel {
    padding: 35px 6%;
  }
}

@media (max-width: 760px) {
  .login-page {
    min-height: 100vh;
  }

  .login-brand {
    display: none;
  }

  .login-panel {
    min-height: 100vh;
    padding: 35px 25px;
  }

  .login-container {
    max-width: 420px;
  }

  .welcome-text {
    margin-bottom: 35px;
  }
}

@media (prefers-reduced-motion: reduce) {
  *,
  *::before,
  *::after {
    animation-duration: 0.01ms !important;
    animation-iteration-count: 1 !important;
    transition-duration: 0.01ms !important;
  }
}
.login-page {
  background: red !important;
}
</style>
