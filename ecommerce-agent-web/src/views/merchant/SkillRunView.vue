<script setup lang="ts">
import { ref, reactive, watch, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Promotion, CopyDocument, ArrowLeft, MagicStick } from '@element-plus/icons-vue'
import { getSkillDetail, runSkill, submitFeedback } from '@/api/skill'

// --------------- 类型定义 ---------------

interface SkillDetail {
  id: number
  skillCode: string
  skillName: string
  description: string
  category: string
  riskLevel: string
  status: number
}

interface FormField {
  key: string
  label: string
  type: 'input' | 'textarea' | 'select' | 'number'
  placeholder?: string
  required?: boolean
  options?: { label: string; value: string }[]
  rows?: number
}

interface SkillFormConfig {
  title: string
  description: string
  fields: FormField[]
}

interface RunResult {
  success: boolean
  data?: Record<string, any>
  output?: string
  message?: string
  executionTime?: number
  tokenUsed?: number
  runLogId?: number
}

// --------------- 8 种 Skill 表单配置 ---------------

const skillFormConfigs: Record<string, SkillFormConfig> = {
  'product-title-generator': {
    title: '商品标题生成',
    description: '根据商品信息智能生成吸引眼球的商品标题',
    fields: [
      { key: 'productName', label: '商品名称', type: 'input', placeholder: '请输入商品名称', required: true },
      {
        key: 'category',
        label: '商品类目',
        type: 'select',
        required: true,
        options: [
          { label: '服装服饰', value: '服装服饰' },
          { label: '数码电子', value: '数码电子' },
          { label: '家居日用', value: '家居日用' },
          { label: '美妆个护', value: '美妆个护' },
          { label: '食品饮料', value: '食品饮料' },
          { label: '母婴玩具', value: '母婴玩具' },
          { label: '运动户外', value: '运动户外' },
          { label: '图书文具', value: '图书文具' },
          { label: '其他', value: '其他' },
        ],
      },
      { key: 'sellingPoints', label: '核心卖点', type: 'textarea', placeholder: '请输入商品核心卖点，用逗号分隔', rows: 3 },
      { key: 'targetUser', label: '目标用户', type: 'input', placeholder: '例：年轻女性、宝妈群体' },
      {
        key: 'style',
        label: '标题风格',
        type: 'select',
        options: [
          { label: '促销风格', value: '促销' },
          { label: '专业风格', value: '专业' },
          { label: '简约风格', value: '简约' },
          { label: '幽默风格', value: '幽默' },
        ],
      },
      { key: 'count', label: '生成数量', type: 'number', placeholder: '默认 5' },
    ],
  },
  'product-detail-writer': {
    title: '商品详情撰写',
    description: '生成专业且有吸引力的商品详情描述',
    fields: [
      { key: 'productName', label: '商品名称', type: 'input', placeholder: '请输入商品名称', required: true },
      {
        key: 'category',
        label: '商品类目',
        type: 'select',
        required: true,
        options: [
          { label: '服装服饰', value: '服装服饰' },
          { label: '数码电子', value: '数码电子' },
          { label: '家居日用', value: '家居日用' },
          { label: '美妆个护', value: '美妆个护' },
          { label: '食品饮料', value: '食品饮料' },
          { label: '母婴玩具', value: '母婴玩具' },
          { label: '运动户外', value: '运动户外' },
          { label: '图书文具', value: '图书文具' },
          { label: '其他', value: '其他' },
        ],
      },
      { key: 'sellingPoints', label: '核心卖点', type: 'textarea', placeholder: '请输入商品核心卖点', rows: 3, required: true },
      { key: 'specifications', label: '规格参数', type: 'textarea', placeholder: '请输入规格参数，如尺寸、材质、重量等', rows: 3 },
      { key: 'targetUser', label: '目标用户', type: 'input', placeholder: '例：年轻女性、宝妈群体' },
    ],
  },
  'customer-service-reply': {
    title: '客服话术生成',
    description: '根据用户问题智能生成专业客服回复',
    fields: [
      { key: 'question', label: '用户问题', type: 'textarea', placeholder: '请输入用户的咨询内容', required: true, rows: 4 },
      { key: 'orderId', label: '订单ID', type: 'input', placeholder: '选填，关联订单以提供更精准回复' },
      {
        key: 'scene',
        label: '场景',
        type: 'select',
        options: [
          { label: '售前咨询', value: '售前咨询' },
          { label: '售后问题', value: '售后问题' },
          { label: '物流查询', value: '物流查询' },
          { label: '投诉', value: '投诉' },
        ],
      },
      {
        key: 'tone',
        label: '语气风格',
        type: 'select',
        options: [
          { label: '专业', value: '专业' },
          { label: '亲切', value: '亲切' },
          { label: '正式', value: '正式' },
        ],
      },
    ],
  },
  'after-sale-review': {
    title: '售后审核建议',
    description: '分析售后申请并提供审核建议',
    fields: [
      { key: 'orderId', label: '订单ID', type: 'input', placeholder: '请输入订单ID', required: true },
      {
        key: 'afterSaleType',
        label: '售后类型',
        type: 'select',
        required: true,
        options: [
          { label: '退款', value: '退款' },
          { label: '退货', value: '退货' },
          { label: '换货', value: '换货' },
        ],
      },
      { key: 'reason', label: '申请原因', type: 'input', placeholder: '请输入售后原因', required: true },
      { key: 'description', label: '问题描述', type: 'textarea', placeholder: '详细描述问题情况', rows: 4 },
      { key: 'evidence', label: '证据文本', type: 'textarea', placeholder: '选填，如聊天记录、图片描述等', rows: 3 },
    ],
  },
  'order-risk-check': {
    title: '订单风险检测',
    description: '检测订单是否存在异常风险',
    fields: [
      { key: 'orderId', label: '订单ID', type: 'input', placeholder: '请输入订单ID', required: true },
      { key: 'userId', label: '用户ID', type: 'input', placeholder: '选填，补充用户信息以提高检测精度' },
    ],
  },
  'comment-analysis': {
    title: '评价分析',
    description: '分析用户评价情感并提取关键信息',
    fields: [
      { key: 'content', label: '评价内容', type: 'textarea', placeholder: '请输入用户评价内容', required: true, rows: 4 },
      { key: 'productId', label: '商品ID', type: 'input', placeholder: '选填，关联商品以获取更多信息' },
    ],
  },
  'promotion-copywriter': {
    title: '营销文案生成',
    description: '为各类促销活动生成吸引人的营销文案',
    fields: [
      { key: 'productName', label: '商品名称', type: 'input', placeholder: '请输入商品名称', required: true },
      {
        key: 'activityType',
        label: '活动类型',
        type: 'select',
        required: true,
        options: [
          { label: '限时折扣', value: '限时折扣' },
          { label: '满减', value: '满减' },
          { label: '新品上市', value: '新品上市' },
          { label: '节日促销', value: '节日促销' },
        ],
      },
      { key: 'discountInfo', label: '优惠信息', type: 'input', placeholder: '如：满199减50、8折优惠', required: true },
      { key: 'targetUser', label: '目标用户', type: 'input', placeholder: '例：年轻女性、宝妈群体' },
      {
        key: 'channel',
        label: '投放渠道',
        type: 'select',
        options: [
          { label: '短信', value: '短信' },
          { label: '站内信', value: '站内信' },
          { label: '海报', value: '海报' },
          { label: '社交媒体', value: '社交媒体' },
        ],
      },
    ],
  },
  'conversation-summary': {
    title: '会话总结',
    description: '自动生成客服会话的结构化总结',
    fields: [
      { key: 'sessionId', label: '会话ID', type: 'input', placeholder: '请输入会话ID', required: true },
    ],
  },
}

// --------------- 状态 ---------------

const route = useRoute()
const router = useRouter()

const skillCode = computed(() => route.params.skillCode as string)
const skillDetail = ref<SkillDetail | null>(null)
const formConfig = computed(() => skillFormConfigs[skillCode.value] || null)
const formData = reactive<Record<string, any>>({})
const loading = ref(false)
const detailLoading = ref(false)
const hasResult = ref(false)
const result = ref<RunResult | null>(null)
const feedbackRating = ref(0)
const feedbackText = ref('')
const feedbackSubmitting = ref(false)

// --------------- 初始化表单 ---------------

const initFormData = () => {
  // 清空旧数据
  Object.keys(formData).forEach((key) => delete formData[key])
  // 按配置初始化
  if (formConfig.value) {
    formConfig.value.fields.forEach((field) => {
      formData[field.key] = field.type === 'number' ? undefined : ''
    })
  }
}

// 监听 skillCode 变化重新初始化
watch(
  () => skillCode.value,
  () => {
    initFormData()
    hasResult.value = false
    result.value = null
    feedbackRating.value = 0
    feedbackText.value = ''
    fetchSkillDetail()
  },
  { immediate: false }
)

// --------------- API 调用 ---------------

const fetchSkillDetail = async () => {
  detailLoading.value = true
  try {
    const res = await getSkillDetail(skillCode.value)
    skillDetail.value = res.data ?? res
  } catch {
    // 静默处理，不影响表单使用
  } finally {
    detailLoading.value = false
  }
}

const buildInputParams = (): Record<string, any> => {
  const params: Record<string, any> = {}
  if (!formConfig.value) return params
  formConfig.value.fields.forEach((field) => {
    const val = formData[field.key]
    if (val !== undefined && val !== '') {
      if (field.type === 'number' && val !== undefined) {
        params[field.key] = Number(val)
      } else {
        params[field.key] = val
      }
    }
  })
  return params
}

const validateForm = (): boolean => {
  if (!formConfig.value) return false
  for (const field of formConfig.value.fields) {
    if (field.required) {
      const val = formData[field.key]
      if (val === undefined || val === null || val === '') {
        ElMessage.warning(`请填写「${field.label}」`)
        return false
      }
    }
  }
  return true
}

const handleRun = async () => {
  if (!validateForm()) return

  loading.value = true
  hasResult.value = false
  result.value = null
  feedbackRating.value = 0
  feedbackText.value = ''

  try {
    const input = buildInputParams()
    const res = await runSkill(skillCode.value, input)
    const data = res.data ?? res
    result.value = {
      success: data.success ?? true,
      data: data.data,
      output: data.output ?? data.result ?? data.content,
      message: data.message,
      executionTime: data.executionTime ?? data.execution_time,
      tokenUsed: data.tokenUsed ?? data.token_used,
      runLogId: data.runLogId ?? data.run_log_id,
    }
    hasResult.value = true
    ElMessage.success('执行完成')
  } catch (err: any) {
    result.value = {
      success: false,
      message: err?.message || '执行失败，请稍后重试',
    }
    hasResult.value = true
  } finally {
    loading.value = false
  }
}

const handleCopyResult = () => {
  if (!result.value) return
  const textToCopy = result.value.output
    || (result.value.data ? JSON.stringify(result.value.data, null, 2) : '')
    || result.value.message
    || ''
  if (!textToCopy) {
    ElMessage.warning('暂无可复制的内容')
    return
  }
  navigator.clipboard.writeText(textToCopy).then(
    () => ElMessage.success('已复制到剪贴板'),
    () => ElMessage.error('复制失败')
  )
}

const handleFeedback = async () => {
  if (feedbackRating.value === 0) {
    ElMessage.warning('请先评分')
    return
  }
  const runLogId = result.value?.runLogId
  if (!runLogId) {
    ElMessage.warning('暂无可关联的执行记录')
    return
  }
  feedbackSubmitting.value = true
  try {
    await submitFeedback({
      runLogId,
      rating: feedbackRating.value,
      feedback: feedbackText.value || undefined,
    })
    ElMessage.success('感谢您的反馈')
  } catch {
    // 静默处理
  } finally {
    feedbackSubmitting.value = false
  }
}

const handleBack = () => {
  router.push('/merchant/skills')
}

// --------------- 工具函数 ---------------

const renderResultValue = (value: any): string => {
  if (value === null || value === undefined) return '-'
  if (typeof value === 'object') return JSON.stringify(value, null, 2)
  return String(value)
}

const isObjectResult = (value: any): boolean => {
  return typeof value === 'object' && value !== null && !Array.isArray(value)
}

const isArrayResult = (value: any): boolean => {
  return Array.isArray(value)
}

// --------------- 生命周期 ---------------

onMounted(() => {
  initFormData()
  fetchSkillDetail()
})
</script>

<template>
  <div class="skill-run-page">
    <!-- 顶部信息栏 -->
    <div class="page-header">
      <div class="header-left">
        <el-button text :icon="ArrowLeft" @click="handleBack">返回列表</el-button>
        <el-divider direction="vertical" />
        <el-icon :size="18" style="color: #409eff"><MagicStick /></el-icon>
        <span class="skill-title">{{ formConfig?.title || skillCode }}</span>
        <el-tag v-if="skillDetail" size="small" type="info" style="margin-left: 8px">
          {{ skillDetail.category }}
        </el-tag>
      </div>
    </div>

    <!-- 主体区域：左右布局 -->
    <div class="main-layout">
      <!-- 左侧：表单区域 -->
      <div class="form-panel">
        <el-card v-loading="detailLoading">
          <template #header>
            <div class="panel-header">
              <span class="panel-title">参数配置</span>
              <span class="panel-desc">{{ formConfig?.description }}</span>
            </div>
          </template>

          <el-form
            v-if="formConfig"
            :model="formData"
            label-width="100px"
            label-position="top"
            class="skill-form"
          >
            <el-form-item
              v-for="field in formConfig.fields"
              :key="field.key"
              :label="field.label"
              :required="field.required"
            >
              <!-- 输入框 -->
              <el-input
                v-if="field.type === 'input'"
                v-model="formData[field.key]"
                :placeholder="field.placeholder"
                clearable
              />

              <!-- 文本域 -->
              <el-input
                v-else-if="field.type === 'textarea'"
                v-model="formData[field.key]"
                type="textarea"
                :rows="field.rows || 4"
                :placeholder="field.placeholder"
                resize="vertical"
              />

              <!-- 下拉选择 -->
              <el-select
                v-else-if="field.type === 'select'"
                v-model="formData[field.key]"
                :placeholder="field.placeholder || '请选择'"
                clearable
                style="width: 100%"
              >
                <el-option
                  v-for="opt in field.options"
                  :key="opt.value"
                  :label="opt.label"
                  :value="opt.value"
                />
              </el-select>

              <!-- 数字输入 -->
              <el-input-number
                v-else-if="field.type === 'number'"
                v-model="formData[field.key]"
                :min="1"
                :max="20"
                :placeholder="field.placeholder"
                controls-position="right"
                style="width: 100%"
              />
            </el-form-item>

            <el-form-item>
              <el-button
                type="primary"
                :icon="Promotion"
                :loading="loading"
                style="width: 100%"
                size="large"
                @click="handleRun"
              >
                {{ loading ? '执行中...' : '开始执行' }}
              </el-button>
            </el-form-item>
          </el-form>

          <el-empty v-else description="未知的 Skill 类型" />
        </el-card>
      </div>

      <!-- 右侧：结果展示区域 -->
      <div class="result-panel">
        <el-card v-if="hasResult && result" v-loading="loading">
          <template #header>
            <div class="panel-header">
              <span class="panel-title">执行结果</span>
              <div class="result-actions">
                <el-tag :type="result.success ? 'success' : 'danger'" size="small">
                  {{ result.success ? '执行成功' : '执行失败' }}
                </el-tag>
                <el-button
                  text
                  size="small"
                  :icon="CopyDocument"
                  @click="handleCopyResult"
                >
                  复制
                </el-button>
              </div>
            </div>
          </template>

          <!-- 执行信息 -->
          <div class="result-meta" v-if="result.executionTime || result.tokenUsed">
            <el-descriptions :column="2" size="small" border>
              <el-descriptions-item v-if="result.executionTime" label="执行耗时">
                {{ result.executionTime }}ms
              </el-descriptions-item>
              <el-descriptions-item v-if="result.tokenUsed" label="Token 消耗">
                {{ result.tokenUsed }}
              </el-descriptions-item>
            </el-descriptions>
          </div>

          <!-- 结果内容 -->
          <div class="result-content">
            <!-- 错误消息 -->
            <el-alert
              v-if="!result.success && result.message"
              :title="result.message"
              type="error"
              :closable="false"
              show-icon
              style="margin-bottom: 16px"
            />

            <!-- 纯文本输出 -->
            <div v-if="result.output && !result.data" class="output-text">
              <pre>{{ result.output }}</pre>
            </div>

            <!-- 结构化数据输出 -->
            <div v-if="result.data" class="output-structured">
              <!-- 对象类型 -->
              <template v-if="isObjectResult(result.data)">
                <div v-for="(value, key) in result.data" :key="key" class="data-item">
                  <div class="data-label">{{ key }}</div>
                  <div v-if="isObjectResult(value) || isArrayResult(value)" class="data-value code-block">
                    <pre>{{ renderResultValue(value) }}</pre>
                  </div>
                  <div v-else class="data-value">{{ renderResultValue(value) }}</div>
                </div>
              </template>

              <!-- 数组类型 -->
              <template v-else-if="isArrayResult(result.data)">
                <div v-for="(item, index) in result.data" :key="index" class="array-item">
                  <div class="array-index">#{{ index + 1 }}</div>
                  <div v-if="isObjectResult(item)" class="array-content">
                    <div v-for="(val, k) in item" :key="k" class="data-item">
                      <span class="data-label">{{ k }}:</span>
                      <span class="data-value">{{ renderResultValue(val) }}</span>
                    </div>
                  </div>
                  <div v-else class="array-content">
                    {{ renderResultValue(item) }}
                  </div>
                </div>
              </template>

              <!-- 其他类型 -->
              <template v-else>
                <div class="output-text">
                  <pre>{{ renderResultValue(result.data) }}</pre>
                </div>
              </template>
            </div>

            <!-- 兜底消息 -->
            <el-empty
              v-if="!result.output && !result.data && !result.message"
              description="暂无输出内容"
              :image-size="80"
            />
          </div>

          <!-- 反馈区域 -->
          <div class="feedback-section">
            <el-divider content-position="left">结果反馈</el-divider>
            <div class="feedback-form">
              <div class="feedback-row">
                <span class="feedback-label">满意度评分：</span>
                <el-rate v-model="feedbackRating" show-text :texts="['很差', '较差', '一般', '满意', '非常满意']" />
              </div>
              <div class="feedback-row">
                <el-input
                  v-model="feedbackText"
                  type="textarea"
                  :rows="2"
                  placeholder="选填：对本次结果的反馈意见"
                  resize="none"
                  style="flex: 1"
                />
              </div>
              <div class="feedback-row">
                <el-button
                  type="primary"
                  size="small"
                  :loading="feedbackSubmitting"
                  @click="handleFeedback"
                >
                  提交反馈
                </el-button>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 空状态 -->
        <el-card v-else-if="!loading" class="empty-result-card">
          <el-empty description="填写参数并点击「开始执行」查看结果">
            <template #image>
              <el-icon :size="64" color="#c0c4cc"><Promotion /></el-icon>
            </template>
          </el-empty>
        </el-card>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.skill-run-page {
  .page-header {
    display: flex;
    align-items: center;
    margin-bottom: 20px;

    .header-left {
      display: flex;
      align-items: center;
      gap: 8px;

      .skill-title {
        font-size: 18px;
        font-weight: 600;
        color: $text-primary;
      }
    }
  }

  .main-layout {
    display: flex;
    gap: 20px;
    align-items: flex-start;

    .form-panel {
      flex: 0 0 480px;
      min-width: 0;

      .panel-header {
        display: flex;
        flex-direction: column;
        gap: 4px;

        .panel-title {
          font-size: 15px;
          font-weight: 600;
          color: $text-primary;
        }

        .panel-desc {
          font-size: 13px;
          color: $text-secondary;
        }
      }

      .skill-form {
        :deep(.el-form-item__label) {
          font-weight: 500;
          color: $text-primary;
        }
      }
    }

    .result-panel {
      flex: 1;
      min-width: 0;

      .panel-header {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .panel-title {
          font-size: 15px;
          font-weight: 600;
          color: $text-primary;
        }

        .result-actions {
          display: flex;
          align-items: center;
          gap: 12px;
        }
      }

      .result-meta {
        margin-bottom: 16px;
      }

      .result-content {
        .output-text {
          background: #f8f9fa;
          border-radius: 8px;
          padding: 16px;
          border: 1px solid #ebeef5;

          pre {
            margin: 0;
            white-space: pre-wrap;
            word-break: break-word;
            font-size: 14px;
            line-height: 1.7;
            color: $text-primary;
            font-family: 'Courier New', Courier, monospace;
          }
        }

        .output-structured {
          .data-item {
            padding: 10px 0;
            border-bottom: 1px dashed #ebeef5;

            &:last-child {
              border-bottom: none;
            }

            .data-label {
              font-size: 13px;
              font-weight: 600;
              color: #606266;
              margin-bottom: 4px;
            }

            .data-value {
              font-size: 14px;
              color: $text-primary;
              line-height: 1.6;

              &.code-block {
                background: #f8f9fa;
                border-radius: 6px;
                padding: 10px 12px;
                border: 1px solid #ebeef5;
                margin-top: 4px;

                pre {
                  margin: 0;
                  white-space: pre-wrap;
                  word-break: break-word;
                  font-size: 13px;
                  font-family: 'Courier New', Courier, monospace;
                }
              }
            }
          }

          .array-item {
            display: flex;
            gap: 12px;
            padding: 12px;
            margin-bottom: 8px;
            background: #fafbfc;
            border-radius: 8px;
            border: 1px solid #ebeef5;

            .array-index {
              font-size: 13px;
              font-weight: 600;
              color: $primary-color;
              min-width: 32px;
            }

            .array-content {
              flex: 1;
              font-size: 14px;
              color: $text-primary;
              line-height: 1.6;

              .data-item {
                padding: 2px 0;
                border-bottom: none;

                .data-label {
                  display: inline;
                  font-weight: 500;
                  color: #606266;
                  margin-right: 4px;
                }

                .data-value {
                  display: inline;
                }
              }
            }
          }
        }
      }

      .feedback-section {
        margin-top: 8px;

        .feedback-form {
          display: flex;
          flex-direction: column;
          gap: 12px;

          .feedback-row {
            display: flex;
            align-items: center;
            gap: 8px;

            .feedback-label {
              font-size: 14px;
              color: #606266;
              white-space: nowrap;
            }
          }
        }
      }
    }

    .empty-result-card {
      :deep(.el-card__body) {
        display: flex;
        align-items: center;
        justify-content: center;
        min-height: 400px;
      }
    }
  }

  // 响应式：移动端上下排列
  @media (max-width: 768px) {
    .main-layout {
      flex-direction: column;

      .form-panel {
        flex: none;
        width: 100%;
      }

      .result-panel {
        width: 100%;
      }
    }
  }
}
</style>
