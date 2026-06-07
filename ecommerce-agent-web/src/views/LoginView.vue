<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import {
  ArrowRight,
  Check,
  Connection,
  DataBoard,
  Hide,
  Lock,
  QuestionFilled,
  TrendCharts,
  User as UserIcon,
  View,
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const passwordVisible = ref(false)

const form = reactive({
  username: '',
  password: '',
  remember: true,
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

const formRef = ref()

const handleLogin = async () => {
  try {
    await formRef.value.validate()
    loading.value = true
    await userStore.login(form.username, form.password)
    ElMessage.success('登录成功')
    router.push('/')
  } catch (error: any) {
    ElMessage.error(error.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <section class="login-showcase">
      <div class="showcase-shell">
        <div class="brand-logo">
          <div class="brand-mark">
            <el-icon><DataBoard /></el-icon>
          </div>
          <div>
            <div class="brand-text">智购助手</div>
            <div class="brand-subtext">AI Commerce Console</div>
          </div>
        </div>

        <div class="showcase-copy">
          <div class="eyebrow">商家运营后台</div>
          <h1>订单、售后、工单和 AI 接待，统一在一个工作台。</h1>
          <p>面向真实电商团队的运营控制台，优先处理业务状态、异常队列和服务质量。</p>
        </div>

        <div class="proof-grid">
          <div class="proof-card">
            <span class="proof-label">今日订单</span>
            <strong>1,248</strong>
            <small>较昨日 +12.4%</small>
          </div>
          <div class="proof-card">
            <span class="proof-label">AI 接待解决率</span>
            <strong>86%</strong>
            <small>知识库命中稳定</small>
          </div>
          <div class="proof-card urgent">
            <span class="proof-label">待处理工单</span>
            <strong>12</strong>
            <small>3 个高优先级</small>
          </div>
        </div>

        <div class="operations-preview" aria-hidden="true">
          <div class="preview-topbar">
            <div>
              <span class="preview-title">今日运营概览</span>
              <span class="preview-date">09:30 更新</span>
            </div>
            <span class="live-badge">Live</span>
          </div>
          <div class="preview-body">
            <div class="preview-main">
              <div class="preview-kpis">
                <div>
                  <span>销售额</span>
                  <strong>¥328k</strong>
                </div>
                <div>
                  <span>售后率</span>
                  <strong>2.8%</strong>
                </div>
                <div>
                  <span>响应</span>
                  <strong>412ms</strong>
                </div>
              </div>
              <div class="trend-panel">
                <div class="trend-header">
                  <span>订单趋势</span>
                  <el-icon><TrendCharts /></el-icon>
                </div>
                <div class="bars">
                  <i style="height: 34%"></i>
                  <i style="height: 58%"></i>
                  <i style="height: 42%"></i>
                  <i style="height: 76%"></i>
                  <i style="height: 64%"></i>
                  <i style="height: 88%"></i>
                  <i style="height: 70%"></i>
                </div>
              </div>
              <div class="task-list">
                <div class="task-row">
                  <span class="dot warning"></span>
                  <span>售后退款待审核</span>
                  <strong>5</strong>
                </div>
                <div class="task-row">
                  <span class="dot ai"></span>
                  <span>AI 回复需复核</span>
                  <strong>8</strong>
                </div>
                <div class="task-row">
                  <span class="dot success"></span>
                  <span>商品资料已同步</span>
                  <strong>96%</strong>
                </div>
              </div>
            </div>
            <div class="preview-side">
              <div class="side-title">
                <el-icon><Connection /></el-icon>
                <span>自动化状态</span>
              </div>
              <div class="check-line">
                <el-icon><Check /></el-icon>
                <span>订单查询在线</span>
              </div>
              <div class="check-line">
                <el-icon><Check /></el-icon>
                <span>物流工具在线</span>
              </div>
              <div class="check-line">
                <el-icon><Check /></el-icon>
                <span>风控护栏在线</span>
              </div>
            </div>
          </div>
        </div>

        <div class="showcase-footer">
          <span>面向商家经营、客服接待和 AI 质量治理</span>
          <span>安全审计 · 多角色协作 · 工具调用可追踪</span>
        </div>
      </div>
    </section>

    <main class="login-panel">
      <div class="help-link">
        <el-icon><QuestionFilled /></el-icon>
        <span>帮助中心</span>
      </div>

      <div class="login-box">
        <div class="login-header">
          <span class="form-kicker">Welcome back</span>
          <h2>登录运营控制台</h2>
          <p>使用商家账号进入智购助手后台</p>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          class="login-form"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username" label="用户名 / 手机号">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名或手机号"
              size="large"
              :prefix-icon="UserIcon"
              class="login-input"
            />
          </el-form-item>

          <el-form-item prop="password" label="密码">
            <el-input
              v-model="form.password"
              :type="passwordVisible ? 'text' : 'password'"
              placeholder="请输入密码"
              size="large"
              :prefix-icon="Lock"
              class="login-input"
            >
              <template #suffix>
                <el-icon
                  class="password-icon"
                  @click="passwordVisible = !passwordVisible"
                >
                  <View v-if="passwordVisible" />
                  <Hide v-else />
                </el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item>
            <div class="form-options">
              <el-checkbox v-model="form.remember">记住我</el-checkbox>
              <a href="javascript:;" class="forgot-link">忘记密码？</a>
            </div>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              class="login-btn"
              @click="handleLogin"
            >
              <span>进入控制台</span>
              <el-icon><ArrowRight /></el-icon>
            </el-button>
          </el-form-item>
        </el-form>

        <div class="login-divider">
          <span>没有账号？<a href="javascript:;" class="register-link">去注册</a></span>
        </div>

        <div class="security-notice">
          <el-icon><Lock /></el-icon>
          <span>登录后将记录关键操作审计，保护店铺和客户数据安全。</span>
        </div>
      </div>

      <div class="legal-links">
        <span>© 2026 智购助手</span>
        <a href="javascript:;">用户协议</a>
        <a href="javascript:;">隐私政策</a>
      </div>
    </main>
  </div>
</template>

<style scoped lang="scss">
$ink: #17211b;
$muted: #667085;
$subtle: #8a9484;
$surface: #ffffff;
$border: #d9ded4;
$base: #f6f7f4;
$sidebar: #20352b;
$accent: #d7ff64;
$primary: #2563eb;
$primary-hover: #1d4ed8;
$warning: #d97706;
$success: #16a34a;
$ai: #0f766e;

.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 480px;
  background: $base;
  color: $ink;
}

.login-showcase {
  min-width: 0;
  display: flex;
  padding: 32px;
  background: $base;
}

.showcase-shell {
  width: 100%;
  min-height: calc(100vh - 64px);
  display: flex;
  flex-direction: column;
  padding: 32px;
  border: 1px solid $border;
  border-radius: 12px;
  background: $surface;
}

.brand-logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-mark {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  background: $accent;
  color: $sidebar;
  font-size: 22px;
  box-shadow: inset 0 -1px 0 rgba(23, 33, 27, 0.12);
}

.brand-text {
  font-size: 18px;
  font-weight: 700;
  line-height: 1.2;
  color: $ink;
}

.brand-subtext {
  margin-top: 2px;
  font-size: 12px;
  color: $muted;
}

.showcase-copy {
  max-width: 720px;
  margin-top: 72px;
}

.eyebrow {
  margin-bottom: 12px;
  color: $ai;
  font-size: 13px;
  font-weight: 700;
}

.showcase-copy h1 {
  margin: 0;
  max-width: 690px;
  font-size: 44px;
  line-height: 1.12;
  font-weight: 750;
  color: $ink;
}

.showcase-copy p {
  max-width: 560px;
  margin: 18px 0 0;
  color: $muted;
  font-size: 16px;
  line-height: 1.8;
}

.proof-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  margin-top: 36px;
  max-width: 760px;
}

.proof-card {
  min-height: 112px;
  padding: 16px;
  border: 1px solid $border;
  border-radius: 8px;
  background: #fbfcf8;
}

.proof-label {
  display: block;
  color: $muted;
  font-size: 13px;
}

.proof-card strong {
  display: block;
  margin-top: 12px;
  color: $ink;
  font-size: 30px;
  line-height: 1;
}

.proof-card small {
  display: block;
  margin-top: 10px;
  color: $subtle;
  font-size: 12px;
}

.proof-card.urgent {
  border-color: #f1d3a2;
  background: #fffbeb;
}

.proof-card.urgent strong {
  color: $warning;
}

.operations-preview {
  margin-top: 28px;
  overflow: hidden;
  border: 1px solid $border;
  border-radius: 10px;
  background: $surface;
  box-shadow: 0 18px 45px rgba(23, 33, 27, 0.08);
}

.preview-topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  border-bottom: 1px solid $border;
  background: #fbfcf8;
}

.preview-title {
  display: block;
  font-size: 14px;
  font-weight: 700;
  color: $ink;
}

.preview-date {
  display: block;
  margin-top: 2px;
  color: $subtle;
  font-size: 12px;
}

.live-badge {
  display: inline-flex;
  align-items: center;
  min-height: 24px;
  padding: 0 9px;
  border-radius: 999px;
  background: #dcfce7;
  color: #166534;
  font-size: 12px;
  font-weight: 700;
}

.preview-body {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 210px;
}

.preview-main {
  min-width: 0;
  padding: 16px;
}

.preview-kpis {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
}

.preview-kpis div {
  padding: 12px;
  border: 1px solid $border;
  border-radius: 8px;
  background: #fbfcf8;
}

.preview-kpis span {
  display: block;
  color: $subtle;
  font-size: 12px;
}

.preview-kpis strong {
  display: block;
  margin-top: 8px;
  color: $ink;
  font-size: 20px;
}

.trend-panel {
  margin-top: 12px;
  padding: 14px;
  border: 1px solid $border;
  border-radius: 8px;
}

.trend-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: $muted;
  font-size: 13px;
  font-weight: 600;
}

.bars {
  display: flex;
  align-items: end;
  gap: 8px;
  height: 118px;
  margin-top: 14px;
}

.bars i {
  flex: 1;
  min-width: 12px;
  border-radius: 6px 6px 2px 2px;
  background: $sidebar;
}

.task-list {
  display: grid;
  gap: 8px;
  margin-top: 12px;
}

.task-row {
  display: grid;
  grid-template-columns: 12px minmax(0, 1fr) auto;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border: 1px solid $border;
  border-radius: 8px;
  color: $muted;
  font-size: 13px;
}

.task-row strong {
  color: $ink;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: $muted;
}

.dot.warning {
  background: $warning;
}

.dot.ai {
  background: $ai;
}

.dot.success {
  background: $success;
}

.preview-side {
  padding: 16px;
  border-left: 1px solid $border;
  background: $sidebar;
  color: #f6f7f4;
}

.side-title,
.check-line {
  display: flex;
  align-items: center;
  gap: 8px;
}

.side-title {
  margin-bottom: 18px;
  font-weight: 700;
  font-size: 14px;
}

.check-line {
  padding: 10px 0;
  border-top: 1px solid rgba(255, 255, 255, 0.12);
  color: rgba(246, 247, 244, 0.84);
  font-size: 13px;
}

.showcase-footer {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  margin-top: auto;
  padding-top: 28px;
  color: $subtle;
  font-size: 12px;
}

.login-panel {
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 56px 48px 40px;
  background: $surface;
  border-left: 1px solid $border;
}

.help-link {
  position: absolute;
  top: 28px;
  right: 32px;
  display: flex;
  align-items: center;
  gap: 6px;
  color: $muted;
  font-size: 14px;
  cursor: pointer;
}

.help-link:hover {
  color: $primary;
}

.login-box {
  width: 100%;
  max-width: 392px;
}

.login-header {
  margin-bottom: 34px;
}

.form-kicker {
  color: $ai;
  font-size: 13px;
  font-weight: 700;
}

.login-header h2 {
  margin: 8px 0;
  color: $ink;
  font-size: 28px;
  line-height: 1.25;
  font-weight: 750;
}

.login-header p {
  margin: 0;
  color: $muted;
  font-size: 14px;
}

.login-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: $ink;
  padding-bottom: 8px;
}

.login-form :deep(.el-input__wrapper) {
  box-shadow: 0 0 0 1px $border inset !important;
  border-radius: 8px;
  padding: 0 12px;
  background: #fbfcf8;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px $primary inset !important;
}

.login-form :deep(.el-input__inner) {
  height: 44px;
}

.login-form :deep(.el-input__prefix) {
  color: $subtle;
}

.password-icon {
  cursor: pointer;
  color: $subtle;
}

.password-icon:hover {
  color: $muted;
}

.form-options {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.form-options :deep(.el-checkbox__label) {
  font-size: 14px;
  color: $muted;
}

.forgot-link {
  font-size: 14px;
  color: $primary;
  text-decoration: none;
}

.forgot-link:hover {
  color: $primary-hover;
}

.login-btn {
  width: 100%;
  height: 48px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 8px;
  background: $primary;
  border: none;
}

.login-btn:hover {
  background: $primary-hover;
}

.login-divider {
  text-align: center;
  margin-top: 24px;
  font-size: 14px;
  color: $muted;
}

.register-link {
  color: $primary;
  text-decoration: none;
  font-weight: 500;
}

.register-link:hover {
  color: $primary-hover;
}

.security-notice {
  margin-top: 32px;
  padding: 12px 16px;
  background: #f7faf4;
  border: 1px solid $border;
  border-radius: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: $muted;
  line-height: 1.5;
}

.security-notice .el-icon {
  font-size: 16px;
  color: $success;
  flex-shrink: 0;
}

.legal-links {
  width: 100%;
  max-width: 392px;
  display: flex;
  gap: 12px;
  margin-top: auto;
  padding-top: 32px;
  color: $subtle;
  font-size: 12px;
}

.legal-links a {
  color: $muted;
  text-decoration: none;
}

.legal-links a:hover {
  color: $primary;
}

@media (max-width: 1180px) {
  .login-page {
    grid-template-columns: minmax(0, 1fr) 440px;
  }

  .showcase-copy h1 {
    font-size: 36px;
  }

  .preview-body {
    grid-template-columns: 1fr;
  }

  .preview-side {
    display: none;
  }
}

@media (max-width: 920px) {
  .login-page {
    grid-template-columns: 1fr;
  }

  .login-showcase {
    padding: 18px 18px 0;
  }

  .showcase-shell {
    min-height: auto;
    padding: 24px;
  }

  .showcase-copy {
    margin-top: 40px;
  }

  .showcase-copy h1 {
    font-size: 30px;
  }

  .operations-preview {
    display: none;
  }

  .showcase-footer {
    margin-top: 28px;
    flex-direction: column;
    gap: 6px;
  }

  .login-panel {
    min-height: auto;
    padding: 44px 24px 28px;
    border-left: none;
  }

  .help-link {
    top: 20px;
    right: 24px;
  }
}

@media (max-width: 640px) {
  .proof-grid {
    grid-template-columns: 1fr;
  }

  .login-form :deep(.el-form-item__label) {
    font-size: 13px;
  }
}
</style>
