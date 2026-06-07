<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { ChatDotRound, Loading } from '@element-plus/icons-vue'
import { testAgent, submitTestFeedback } from '@/api/agent-test'

interface TestResult {
  answer: string
  traceId: string | null
  toolsCalled: any[]
  knowledgeHits: any[]
  promptUsed: string | null
  inputTokens: number | null
  outputTokens: number | null
  latencyMs: number | null
  modelCode: string | null
  promptTemplateCode: string | null
  promptVersion: number | null
  totalTokens: number | null
  estimatedCost: string | null
  riskLevel: string | null
  traceSteps: any[]
}

const message = ref('')
const loading = ref(false)
const tested = ref(false)
const result = ref<TestResult | null>(null)
const feedbackSubmitting = ref(false)
const feedbackSubmitted = ref(false)

const handleTest = async () => {
  if (!message.value.trim()) {
    ElMessage.warning('请输入测试问题')
    return
  }
  loading.value = true
  tested.value = false
  result.value = null
  feedbackSubmitted.value = false
  try {
    const res: any = await testAgent({ message: message.value.trim() })
    result.value = res.data || null
    tested.value = true
  } catch {
    result.value = null
    tested.value = true
  } finally {
    loading.value = false
  }
}

const handleFeedback = async (feedbackType: string) => {
  if (!result.value?.traceId) {
    ElMessage.warning('无法获取 traceId，无法提交反馈')
    return
  }
  feedbackSubmitting.value = true
  try {
    await submitTestFeedback({
      traceId: result.value.traceId,
      feedbackType,
    })
    feedbackSubmitted.value = true
    ElMessage.success('反馈已提交')
  } catch {
    // error already handled by request interceptor
  } finally {
    feedbackSubmitting.value = false
  }
}
</script>

<template>
  <div class="agent-test-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>Agent 测试台</span>
          <el-tag type="info" size="small">输入问题，查看 Agent 回答和调用详情</el-tag>
        </div>
      </template>

      <div class="test-form">
        <el-input
          v-model="message"
          placeholder="输入测试问题，例如：帮我查一下最近的订单"
          clearable
          :rows="3"
          type="textarea"
          @keyup.ctrl.enter="handleTest"
          style="width: 100%"
        />
        <div class="test-actions">
          <el-button
            type="primary"
            :icon="ChatDotRound"
            :loading="loading"
            @click="handleTest"
          >
            发送测试
          </el-button>
          <span class="hint">Ctrl + Enter 快速发送</span>
        </div>
      </div>
    </el-card>

    <el-card v-if="tested" class="result-card" v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>测试结果</span>
          <span v-if="result?.latencyMs" class="latency">延迟: {{ result.latencyMs }}ms</span>
        </div>
      </template>

      <template v-if="result">
        <!-- Agent 回答 -->
        <div class="section">
          <h4 class="section-title">Agent 回答</h4>
          <div class="answer-box">{{ result.answer }}</div>
        </div>

        <!-- 基本信息 -->
        <div class="section">
          <h4 class="section-title">请求信息</h4>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="Trace ID">
              <el-text type="primary" size="small">{{ result.traceId || '-' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="延迟">
              {{ result.latencyMs ? result.latencyMs + 'ms' : '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="模型">
              {{ result.modelCode || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="Prompt 模板">
              {{ result.promptTemplateCode || '-' }}
              <el-tag v-if="result.promptVersion" size="small" type="info" style="margin-left: 4px">v{{ result.promptVersion }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="总 Tokens">
              {{ result.totalTokens ?? '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="预估费用">
              {{ result.estimatedCost ? '$' + result.estimatedCost : '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="风险等级">
              <el-tag
                v-if="result.riskLevel"
                :type="result.riskLevel === 'HIGH' ? 'danger' : result.riskLevel === 'MEDIUM' ? 'warning' : 'success'"
                size="small"
              >
                {{ result.riskLevel }}
              </el-tag>
              <span v-else>-</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 工具调用 -->
        <div class="section" v-if="result.toolsCalled && result.toolsCalled.length > 0">
          <h4 class="section-title">调用的工具 ({{ result.toolsCalled.length }})</h4>
          <div class="tool-list">
            <el-card
              v-for="(tool, index) in result.toolsCalled"
              :key="index"
              shadow="never"
              class="tool-item"
            >
              <div class="tool-header">
                <el-tag type="primary" size="small">{{ tool.stepName || tool.toolName || '工具 ' + (index + 1) }}</el-tag>
                <span v-if="tool.costMs" class="tool-cost">{{ tool.costMs }}ms</span>
              </div>
              <pre v-if="tool.input" class="tool-json">{{ JSON.stringify(tool.input, null, 2) }}</pre>
              <pre v-if="tool.output" class="tool-json">{{ JSON.stringify(tool.output, null, 2) }}</pre>
            </el-card>
          </div>
        </div>

        <!-- 知识库命中 -->
        <div class="section" v-if="result.knowledgeHits && result.knowledgeHits.length > 0">
          <h4 class="section-title">知识库命中 ({{ result.knowledgeHits.length }})</h4>
          <div class="knowledge-list">
            <el-card
              v-for="(hit, index) in result.knowledgeHits"
              :key="index"
              shadow="never"
              class="knowledge-item"
            >
              <div class="knowledge-header">
                <span>{{ hit.stepName || '知识库检索' }}</span>
              </div>
              <pre v-if="hit.results" class="tool-json">{{ JSON.stringify(hit.results, null, 2) }}</pre>
            </el-card>
          </div>
        </div>

        <!-- Prompt 信息 -->
        <div class="section" v-if="result.promptUsed">
          <h4 class="section-title">使用的 Prompt</h4>
          <div class="prompt-box">{{ result.promptUsed }}</div>
        </div>

        <!-- 链路步骤 -->
        <div class="section" v-if="result.traceSteps && result.traceSteps.length > 0">
          <h4 class="section-title">链路步骤 ({{ result.traceSteps.length }})</h4>
          <el-table :data="result.traceSteps" border size="small" stripe>
            <el-table-column prop="stepIndex" label="#" width="50" />
            <el-table-column prop="stepType" label="类型" width="140" />
            <el-table-column prop="stepName" label="名称" min-width="160" />
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.success ? 'success' : 'danger'" size="small">
                  {{ row.success ? '成功' : '失败' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="耗时" width="100">
              <template #default="{ row }">
                {{ row.costMs ? row.costMs + 'ms' : '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="errorMessage" label="错误" min-width="160" show-overflow-tooltip />
          </el-table>
        </div>

        <!-- 反馈按钮 -->
        <div class="section feedback-section" v-if="!feedbackSubmitted">
          <h4 class="section-title">测试反馈</h4>
          <div class="feedback-actions">
            <el-button
              type="success"
              :loading="feedbackSubmitting"
              @click="handleFeedback('SATISFIED')"
            >
              满意
            </el-button>
            <el-button
              type="danger"
              :loading="feedbackSubmitting"
              @click="handleFeedback('UNSATISFIED')"
            >
              不满意
            </el-button>
            <el-button
              type="warning"
              :loading="feedbackSubmitting"
              @click="handleFeedback('NEED_KNOWLEDGE')"
            >
              需要补充知识库
            </el-button>
            <el-button
              type="info"
              :loading="feedbackSubmitting"
              @click="handleFeedback('NEED_HUMAN')"
            >
              需要人工处理
            </el-button>
          </div>
        </div>
        <div v-else class="feedback-done">
          <el-text type="success">感谢反馈！</el-text>
        </div>
      </template>

      <el-empty v-else description="测试失败，请稍后重试" />
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.agent-test-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .test-form {
    .test-actions {
      margin-top: 12px;
      display: flex;
      align-items: center;
      gap: 16px;

      .hint {
        font-size: 12px;
        color: $text-secondary;
      }
    }
  }

  .result-card {
    margin-top: 24px;

    .latency {
      font-size: 13px;
      color: $primary-color;
      font-weight: 500;
    }

    .section {
      margin-bottom: 20px;

      .section-title {
        margin: 0 0 12px 0;
        font-size: 14px;
        font-weight: 600;
        color: $text-primary;
        border-left: 3px solid $primary-color;
        padding-left: 8px;
      }
    }

    .answer-box {
      background: $bg-base;
      border-radius: 8px;
      padding: 16px;
      font-size: 14px;
      line-height: 1.8;
      color: $text-primary;
      white-space: pre-wrap;
    }

    .prompt-box {
      background: #fdf6ec;
      border-radius: 8px;
      padding: 12px;
      font-size: 13px;
      line-height: 1.6;
      color: $text-regular;
      white-space: pre-wrap;
      max-height: 200px;
      overflow-y: auto;
    }

    .tool-list,
    .knowledge-list {
      display: flex;
      flex-direction: column;
      gap: 8px;

      .tool-item,
      .knowledge-item {
        :deep(.el-card__body) {
          padding: 12px;
        }

        .tool-header,
        .knowledge-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 8px;

          .tool-cost {
            font-size: 12px;
            color: $text-secondary;
          }
        }

        .tool-json {
          background: $bg-base;
          border-radius: 4px;
          padding: 8px;
          font-size: 12px;
          line-height: 1.5;
          color: $text-regular;
          overflow-x: auto;
          margin: 4px 0 0 0;
          max-height: 200px;
          overflow-y: auto;
        }
      }
    }

    .feedback-section {
      border-top: 1px solid #ebeef5;
      padding-top: 16px;

      .feedback-actions {
        display: flex;
        gap: 12px;
        flex-wrap: wrap;
      }
    }

    .feedback-done {
      text-align: center;
      padding: 16px 0;
    }
  }
}
</style>
