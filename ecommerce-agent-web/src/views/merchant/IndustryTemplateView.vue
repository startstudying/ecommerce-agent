<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { MagicStick, Check, View } from '@element-plus/icons-vue'
import { listTemplates, applyTemplate } from '@/api/industry-template'
import type { IndustryTemplate } from '@/api/industry-template'

const loading = ref(false)
const templates = ref<IndustryTemplate[]>([])
const applying = ref<string | null>(null)
const previewVisible = ref(false)
const previewTemplate = ref<IndustryTemplate | null>(null)

const fetchTemplates = async () => {
  loading.value = true
  try {
    const res: any = await listTemplates()
    templates.value = res.data ?? res ?? []
  } catch {
    ElMessage.error('获取行业模板失败')
  } finally {
    loading.value = false
  }
}

const handleApply = async (code: string) => {
  applying.value = code
  try {
    await applyTemplate(code)
    ElMessage.success('模板已应用成功')
  } catch {
    ElMessage.error('应用模板失败')
  } finally {
    applying.value = null
  }
}

const handlePreview = (template: IndustryTemplate) => {
  previewTemplate.value = template
  previewVisible.value = true
}

const parseJsonArray = (json: string | null): any[] => {
  if (!json) return []
  try {
    return JSON.parse(json)
  } catch {
    return []
  }
}

const industryIcons: Record<string, string> = {
  electronics: '📱',
  fashion: '👗',
  food: '🍜',
  furniture: '🏠',
  courses: '📚',
}

onMounted(fetchTemplates)
</script>

<template>
  <div class="industry-template-page" v-loading="loading">
    <header class="page-header">
      <h2>
        <el-icon><MagicStick /></el-icon>
        行业模板
      </h2>
      <p class="desc">选择您的行业，一键配置FAQ、商品字段、Agent话术等模板数据</p>
    </header>

    <div class="template-grid">
      <el-card
        v-for="tpl in templates"
        :key="tpl.id"
        shadow="hover"
        class="template-card"
      >
        <div class="card-header">
          <div class="industry-icon">{{ industryIcons[tpl.industryCode] || '📦' }}</div>
          <h3>{{ tpl.industryName }}</h3>
        </div>

        <div class="card-body">
          <div class="preview-section">
            <div class="section-title">FAQ 模板</div>
            <div v-for="(faq, idx) in parseJsonArray(tpl.faqTemplate).slice(0, 2)" :key="idx" class="faq-preview">
              <div class="faq-q">Q: {{ faq.q }}</div>
              <div class="faq-a">A: {{ faq.a?.slice(0, 40) }}...</div>
            </div>
          </div>

          <div class="preview-section">
            <div class="section-title">商品字段</div>
            <div class="field-tags">
              <el-tag
                v-for="(field, idx) in parseJsonArray(tpl.productFields).slice(0, 5)"
                :key="idx"
                size="small"
                type="info"
              >
                {{ field }}
              </el-tag>
            </div>
          </div>

          <div class="preview-section">
            <div class="section-title">Agent 欢迎语</div>
            <div class="welcome-preview">{{ tpl.agentWelcome?.slice(0, 60) }}...</div>
          </div>
        </div>

        <div class="card-footer">
          <el-button @click="handlePreview(tpl)">
            <el-icon><View /></el-icon>
            预览
          </el-button>
          <el-button
            type="primary"
            :loading="applying === tpl.industryCode"
            @click="handleApply(tpl.industryCode)"
          >
            <el-icon><Check /></el-icon>
            一键应用
          </el-button>
        </div>
      </el-card>
    </div>

    <!-- 预览弹窗 -->
    <el-dialog
      v-model="previewVisible"
      :title="previewTemplate?.industryName + ' - 模板详情'"
      width="700px"
    >
      <div v-if="previewTemplate" class="preview-detail">
        <el-tabs>
          <el-tab-pane label="FAQ 模板">
            <div v-for="(faq, idx) in parseJsonArray(previewTemplate.faqTemplate)" :key="idx" class="faq-item">
              <div class="faq-question">
                <strong>Q{{ idx + 1 }}:</strong> {{ faq.q }}
              </div>
              <div class="faq-answer">
                <strong>A:</strong> {{ faq.a }}
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane label="商品字段">
            <div class="field-list">
              <el-tag
                v-for="(field, idx) in parseJsonArray(previewTemplate.productFields)"
                :key="idx"
                size="large"
                style="margin: 4px;"
              >
                {{ field }}
              </el-tag>
            </div>
          </el-tab-pane>

          <el-tab-pane label="Agent 话术">
            <div class="script-section">
              <h4>欢迎语</h4>
              <p>{{ previewTemplate.agentWelcome }}</p>
            </div>
            <div class="script-section">
              <h4>发货政策</h4>
              <p>{{ previewTemplate.shippingPolicy }}</p>
            </div>
            <div class="script-section">
              <h4>退货政策</h4>
              <p>{{ previewTemplate.returnPolicy }}</p>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.industry-template-page {
  .page-header {
    margin-bottom: 24px;

    h2 {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 20px;
      font-weight: 600;
      margin-bottom: 8px;
    }

    .desc {
      color: $text-secondary;
      font-size: 14px;
    }
  }
}

.template-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.template-card {
  .card-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 16px;

    .industry-icon {
      font-size: 36px;
    }

    h3 {
      font-size: 18px;
      font-weight: 600;
      margin: 0;
    }
  }

  .card-body {
    .preview-section {
      margin-bottom: 12px;

      .section-title {
        font-size: 13px;
        color: $text-secondary;
        margin-bottom: 6px;
        font-weight: 500;
      }
    }

    .faq-preview {
      background: #f9f9f9;
      border-radius: 6px;
      padding: 8px 12px;
      margin-bottom: 6px;
      font-size: 13px;

      .faq-q {
        color: $text-primary;
        font-weight: 500;
      }

      .faq-a {
        color: $text-regular;
        margin-top: 2px;
      }
    }

    .field-tags {
      display: flex;
      flex-wrap: wrap;
      gap: 4px;
    }

    .welcome-preview {
      font-size: 13px;
      color: $text-regular;
      line-height: 1.5;
      background: #f0f9ff;
      padding: 8px 12px;
      border-radius: 6px;
    }
  }

  .card-footer {
    display: flex;
    justify-content: flex-end;
    gap: 8px;
    margin-top: 16px;
    padding-top: 16px;
    border-top: 1px solid #f0f0f0;
  }
}

.preview-detail {
  .faq-item {
    padding: 12px 0;
    border-bottom: 1px solid #f0f0f0;

    &:last-child { border-bottom: none; }

    .faq-question {
      font-size: 15px;
      margin-bottom: 6px;
    }

    .faq-answer {
      font-size: 14px;
      color: $text-regular;
      padding-left: 16px;
    }
  }

  .field-list {
    padding: 12px 0;
  }

  .script-section {
    margin-bottom: 16px;

    h4 {
      font-size: 14px;
      font-weight: 600;
      margin-bottom: 8px;
      color: $primary-color;
    }

    p {
      font-size: 14px;
      color: $text-regular;
      line-height: 1.6;
      background: #f9f9f9;
      padding: 12px;
      border-radius: 6px;
    }
  }
}
</style>
