<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Check, Loading, ArrowRight } from '@element-plus/icons-vue'
import { getOnboardingProgress, completeOnboardingStep } from '@/api/onboarding'

interface OnboardingStep {
  id: number
  stepKey: string
  stepName: string
  completed: number
  completedAt: string | null
}

const router = useRouter()
const steps = ref<OnboardingStep[]>([])
const loading = ref(false)
const completing = ref<string | null>(null)

const completedCount = computed(() => steps.value.filter(s => s.completed === 1).length)
const totalCount = computed(() => steps.value.length)
const progressPercent = computed(() => totalCount.value > 0 ? Math.round((completedCount.value / totalCount.value) * 100) : 0)
const allDone = computed(() => completedCount.value === totalCount.value && totalCount.value > 0)

const stepRoutes: Record<string, string> = {
  shop_info: '/merchant/shop-config',
  agent_config: '/merchant/agents',
  shipping_policy: '/merchant/shop-config',
  return_policy: '/merchant/shop-config',
  add_products: '/merchant/products/import',
  add_faq: '/merchant/knowledge/import',
  test_agent: '/merchant/agent/test',
}

const stepIcons: Record<string, string> = {
  shop_info: '店铺',
  agent_config: 'Agent',
  shipping_policy: '发货',
  return_policy: '退货',
  add_products: '商品',
  add_faq: 'FAQ',
  test_agent: '测试',
}

const fetchProgress = async () => {
  loading.value = true
  try {
    const res: any = await getOnboardingProgress()
    steps.value = res.data || []
  } catch {
    ElMessage.error('获取引导进度失败')
  } finally {
    loading.value = false
  }
}

const goToStep = (step: OnboardingStep) => {
  const route = stepRoutes[step.stepKey]
  if (route) {
    router.push(route)
  }
}

const markComplete = async (step: OnboardingStep) => {
  if (step.completed === 1) return
  completing.value = step.stepKey
  try {
    await completeOnboardingStep(step.stepKey)
    step.completed = 1
    step.completedAt = new Date().toISOString()
    ElMessage.success(`"${step.stepName}" 已完成`)
  } catch {
    ElMessage.error('操作失败')
  } finally {
    completing.value = null
  }
}

onMounted(() => {
  fetchProgress()
})
</script>

<template>
  <div class="onboarding-page">
    <div class="page-header">
      <h2>商户引导</h2>
      <p class="subtitle">完成以下步骤，快速启动您的智能电商助手</p>
    </div>

    <!-- 进度条 -->
    <el-card shadow="never" class="progress-card">
      <div class="progress-info">
        <span class="progress-text">完成进度：{{ completedCount }} / {{ totalCount }}</span>
        <el-tag v-if="allDone" type="success" size="small">全部完成</el-tag>
      </div>
      <el-progress
        :percentage="progressPercent"
        :stroke-width="12"
        :color="allDone ? '#67c23a' : '#409eff'"
      />
    </el-card>

    <!-- 步骤列表 -->
    <div class="steps-list" v-loading="loading">
      <el-card
        v-for="(step, index) in steps"
        :key="step.id"
        shadow="hover"
        class="step-card"
        :class="{ completed: step.completed === 1, current: step.completed !== 1 && (index === 0 || steps[index - 1]?.completed === 1) }"
      >
        <div class="step-content">
          <div class="step-left">
            <div class="step-number" :class="{ done: step.completed === 1 }">
              <el-icon v-if="step.completed === 1"><Check /></el-icon>
              <span v-else>{{ index + 1 }}</span>
            </div>
            <div class="step-info">
              <h4>{{ step.stepName }}</h4>
              <p v-if="step.completedAt" class="step-time">
                完成于 {{ step.completedAt.replace('T', ' ').substring(0, 19) }}
              </p>
            </div>
          </div>
          <div class="step-actions">
            <el-button
              v-if="step.completed !== 1"
              type="primary"
              size="small"
              :icon="ArrowRight"
              @click="goToStep(step)"
            >
              前往设置
            </el-button>
            <el-button
              v-if="step.completed !== 1"
              size="small"
              :loading="completing === step.stepKey"
              @click="markComplete(step)"
            >
              标记完成
            </el-button>
            <el-tag v-else type="success" size="small">已完成</el-tag>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 完成提示 -->
    <el-card v-if="allDone" shadow="never" class="done-card">
      <div class="done-content">
        <el-icon :size="48" color="#67c23a"><Check /></el-icon>
        <h3>恭喜！您已完成所有引导步骤</h3>
        <p>您的智能电商助手已准备就绪，开始接待客户吧！</p>
        <el-button type="primary" @click="router.push('/merchant/dashboard')">
          进入数据概览
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.onboarding-page {
  max-width: 800px;
  margin: 0 auto;

  .page-header {
    margin-bottom: 24px;

    h2 {
      margin: 0 0 8px;
      font-size: 20px;
    }

    .subtitle {
      color: $text-regular;
      margin: 0;
    }
  }

  .progress-card {
    margin-bottom: 24px;

    .progress-info {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;

      .progress-text {
        font-size: 14px;
        color: $text-primary;
      }
    }
  }

  .steps-list {
    display: flex;
    flex-direction: column;
    gap: 12px;

    .step-card {
      transition: all 0.3s;

      &.current {
        border-color: $primary-color;
      }

      &.completed {
        opacity: 0.8;
      }

      .step-content {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .step-left {
          display: flex;
          align-items: center;
          gap: 16px;

          .step-number {
            width: 36px;
            height: 36px;
            border-radius: 50%;
            background: #e6f1fc;
            color: $primary-color;
            display: flex;
            align-items: center;
            justify-content: center;
            font-weight: bold;
            font-size: 16px;

            &.done {
              background: #e1f3d8;
              color: $success-color;
            }
          }

          .step-info {
            h4 {
              margin: 0;
              font-size: 15px;
            }

            .step-time {
              margin: 4px 0 0;
              font-size: 12px;
              color: $text-secondary;
            }
          }
        }

        .step-actions {
          display: flex;
          gap: 8px;
          align-items: center;
        }
      }
    }
  }

  .done-card {
    margin-top: 24px;

    .done-content {
      text-align: center;
      padding: 20px 0;

      h3 {
        margin: 16px 0 8px;
        font-size: 18px;
      }

      p {
        color: $text-regular;
        margin-bottom: 20px;
      }
    }
  }
}
</style>
