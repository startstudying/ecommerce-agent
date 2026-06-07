<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { submitLead } from '@/api/lead'
import type { LeadFormRequest } from '@/api/lead'

const formRef = ref()
const submitting = ref(false)
const submitted = ref(false)

const form = reactive<LeadFormRequest>({
  companyName: '',
  contactName: '',
  contactPhone: '',
  contactEmail: '',
  industry: '',
  monthlyOrders: '',
  currentSolution: '',
  source: 'website',
})

const rules = {
  companyName: [{ required: true, message: '请输入公司名称', trigger: 'blur' }],
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' },
  ],
  contactEmail: [{ type: 'email' as const, message: '请输入正确的邮箱', trigger: 'blur' }],
}

const industryOptions = [
  { label: '数码电子', value: 'electronics' },
  { label: '服饰鞋包', value: 'fashion' },
  { label: '食品生鲜', value: 'food' },
  { label: '家居家装', value: 'furniture' },
  { label: '教育培训', value: 'courses' },
  { label: '其他行业', value: 'other' },
]

const orderOptions = [
  { label: '100单以下', value: 'under_100' },
  { label: '100-500单', value: '100_500' },
  { label: '500-2000单', value: '500_2000' },
  { label: '2000单以上', value: 'over_2000' },
]

const handleSubmit = async () => {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    await submitLead(form)
    submitted.value = true
    ElMessage.success('提交成功！我们会尽快与您联系。')
  } catch {
    ElMessage.error('提交失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="trial-apply-page">
    <div class="apply-container">
      <!-- 头部 -->
      <header class="apply-header">
        <h1>智购云 AI 电商助手</h1>
        <p class="subtitle">免费试用申请，让 AI 为您的店铺赋能</p>
      </header>

      <!-- 特性展示 -->
      <div class="features">
        <div class="feature-item">
          <div class="feature-icon">🤖</div>
          <div class="feature-title">智能客服</div>
          <div class="feature-desc">7x24小时自动回答客户咨询，准确率95%+</div>
        </div>
        <div class="feature-item">
          <div class="feature-icon">📊</div>
          <div class="feature-title">数据分析</div>
          <div class="feature-desc">实时监控运营数据，智能优化建议</div>
        </div>
        <div class="feature-item">
          <div class="feature-icon">🛒</div>
          <div class="feature-title">商品推荐</div>
          <div class="feature-desc">精准推荐商品，提升转化率30%+</div>
        </div>
        <div class="feature-item">
          <div class="feature-icon">🛡️</div>
          <div class="feature-title">安全可控</div>
          <div class="feature-desc">AI护栏+人工接管，风险事件零容忍</div>
        </div>
      </div>

      <!-- 申请表单 -->
      <el-card v-if="!submitted" class="apply-form-card" shadow="never">
        <template #header>
          <h2>申请免费试用</h2>
          <p>填写以下信息，我们将在24小时内与您联系</p>
        </template>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          size="large"
        >
          <el-row :gutter="20">
            <el-col :xs="24" :sm="12">
              <el-form-item label="公司名称" prop="companyName">
                <el-input v-model="form.companyName" placeholder="请输入公司名称" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="所属行业" prop="industry">
                <el-select v-model="form.industry" placeholder="请选择行业" style="width: 100%;">
                  <el-option
                    v-for="item in industryOptions"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :xs="24" :sm="12">
              <el-form-item label="联系人" prop="contactName">
                <el-input v-model="form.contactName" placeholder="请输入联系人姓名" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="联系电话" prop="contactPhone">
                <el-input v-model="form.contactPhone" placeholder="请输入手机号" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :xs="24" :sm="12">
              <el-form-item label="邮箱" prop="contactEmail">
                <el-input v-model="form.contactEmail" placeholder="请输入邮箱（选填）" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="月订单量">
                <el-select v-model="form.monthlyOrders" placeholder="请选择月订单量" style="width: 100%;">
                  <el-option
                    v-for="item in orderOptions"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="当前使用的方案">
            <el-input v-model="form.currentSolution" placeholder="如：自建系统 / 其他SaaS平台 / 无" />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="submitting"
              style="width: 100%;"
              @click="handleSubmit"
            >
              提交试用申请
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 提交成功 -->
      <el-card v-else class="success-card" shadow="never">
        <div class="success-content">
          <div class="success-icon">✅</div>
          <h2>申请已提交</h2>
          <p>感谢您的申请！我们的顾问将在24小时内与您联系，为您开通试用账号。</p>
          <p class="hint">如有紧急需求，可拨打：<strong>400-XXX-XXXX</strong></p>
        </div>
      </el-card>
    </div>
  </div>
</template>

<style scoped lang="scss">
.trial-apply-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 40px 20px;
}

.apply-container {
  max-width: 800px;
  margin: 0 auto;
}

.apply-header {
  text-align: center;
  color: #fff;
  margin-bottom: 40px;

  h1 {
    font-size: 36px;
    font-weight: 700;
    margin-bottom: 12px;
  }

  .subtitle {
    font-size: 18px;
    opacity: 0.9;
  }
}

.features {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 40px;

  .feature-item {
    background: rgba(255, 255, 255, 0.15);
    backdrop-filter: blur(10px);
    border-radius: 12px;
    padding: 24px 16px;
    text-align: center;
    color: #fff;

    .feature-icon {
      font-size: 36px;
      margin-bottom: 12px;
    }

    .feature-title {
      font-size: 16px;
      font-weight: 600;
      margin-bottom: 8px;
    }

    .feature-desc {
      font-size: 12px;
      opacity: 0.85;
      line-height: 1.5;
    }
  }
}

.apply-form-card {
  border-radius: 16px;

  :deep(.el-card__header) {
    text-align: center;
    padding: 24px;

    h2 {
      font-size: 24px;
      font-weight: 600;
      margin-bottom: 8px;
      color: $text-primary;
    }

    p {
      color: $text-secondary;
      font-size: 14px;
    }
  }
}

.success-card {
  border-radius: 16px;

  .success-content {
    text-align: center;
    padding: 40px 20px;

    .success-icon {
      font-size: 64px;
      margin-bottom: 16px;
    }

    h2 {
      font-size: 24px;
      font-weight: 600;
      color: $text-primary;
      margin-bottom: 12px;
    }

    p {
      font-size: 16px;
      color: $text-regular;
      margin-bottom: 8px;
    }

    .hint {
      margin-top: 20px;
      color: $text-secondary;
      font-size: 14px;

      strong {
        color: $primary-color;
      }
    }
  }
}

@media (max-width: 768px) {
  .features {
    grid-template-columns: repeat(2, 1fr);
  }

  .apply-header h1 {
    font-size: 28px;
  }
}
</style>
