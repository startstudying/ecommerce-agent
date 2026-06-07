<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Cpu, Tools, DocumentChecked, Warning } from '@element-plus/icons-vue'

interface AgentConfig {
  name: string
  code: string
  description: string
  status: boolean
  maxToolCalls: number
  availableTools: string[]
  availableSkills: string[]
  riskLevel: string
}

const agents = ref<AgentConfig[]>([
  {
    name: '售前导购 Agent',
    code: 'SalesAgent',
    description: '负责商品搜索、推荐、对比、商品详情解释',
    status: true,
    maxToolCalls: 5,
    availableTools: ['ProductTool', 'RagKnowledgeTool', 'KnowledgeTool'],
    availableSkills: ['PRODUCT_TITLE', 'PRODUCT_DETAIL'],
    riskLevel: 'LOW',
  },
  {
    name: '订单 Agent',
    code: 'OrderAgent',
    description: '负责订单草稿、确认订单、订单查询、支付状态',
    status: true,
    maxToolCalls: 5,
    availableTools: ['OrderTool', 'PaymentTool', 'LogisticsTool'],
    availableSkills: ['SESSION_SUMMARY'],
    riskLevel: 'HIGH',
  },
  {
    name: '售后 Agent',
    code: 'AfterSaleAgent',
    description: '负责退款咨询、退货咨询、售后申请、售后进度查询',
    status: true,
    maxToolCalls: 5,
    availableTools: ['AfterSaleTool', 'RagKnowledgeTool'],
    availableSkills: ['AFTER_SALE_REVIEW'],
    riskLevel: 'HIGH',
  },
  {
    name: '知识库 Agent',
    code: 'KnowledgeAgent',
    description: '负责店铺政策问答、商品说明问答、FAQ问答',
    status: true,
    maxToolCalls: 3,
    availableTools: ['RagKnowledgeTool', 'KnowledgeTool'],
    availableSkills: [],
    riskLevel: 'LOW',
  },
  {
    name: '营销 Agent',
    code: 'MarketingAgent',
    description: '负责商品标题生成、详情生成、活动文案、差评分析',
    status: true,
    maxToolCalls: 5,
    availableTools: [],
    availableSkills: ['PRODUCT_TITLE', 'PRODUCT_DETAIL', 'MARKETING_COPY', 'NEGATIVE_REVIEW_REPLY'],
    riskLevel: 'LOW',
  },
  {
    name: '风控 Agent',
    code: 'RiskAgent',
    description: '负责异常订单分析、Prompt Injection检测、高频调用检测',
    status: true,
    maxToolCalls: 3,
    availableTools: [],
    availableSkills: ['ORDER_RISK_ANALYSIS'],
    riskLevel: 'HIGH',
  },
  {
    name: '客服 Agent',
    code: 'CustomerServiceAgent',
    description: '负责人工客服接管建议、会话总结、工单创建建议',
    status: true,
    maxToolCalls: 3,
    availableTools: [],
    availableSkills: ['SESSION_SUMMARY', 'CUSTOMER_SERVICE_REPLY'],
    riskLevel: 'LOW',
  },
])

const getRiskType = (level: string) => {
  switch (level) {
    case 'HIGH': return 'danger'
    case 'MEDIUM': return 'warning'
    default: return 'success'
  }
}

const getRiskLabel = (level: string) => {
  switch (level) {
    case 'HIGH': return '高风险'
    case 'MEDIUM': return '中风险'
    default: return '低风险'
  }
}

const handleStatusChange = (agent: AgentConfig) => {
  ElMessage.success(`${agent.name} 已${agent.status ? '启用' : '禁用'}`)
}
</script>

<template>
  <div class="agent-config-page">
    <div class="page-header">
      <h2>
        <el-icon><Cpu /></el-icon>
        Agent 配置
      </h2>
      <p class="subtitle">管理多 Agent 编排系统中的专业 Agent 配置</p>
    </div>

    <el-row :gutter="16">
      <el-col :span="8" v-for="agent in agents" :key="agent.code">
        <el-card class="agent-card" shadow="hover">
          <div class="agent-header">
            <div class="agent-title">
              <h3>{{ agent.name }}</h3>
              <el-tag :type="getRiskType(agent.riskLevel)" size="small">
                {{ getRiskLabel(agent.riskLevel) }}
              </el-tag>
            </div>
            <el-switch
              v-model="agent.status"
              @change="handleStatusChange(agent)"
              active-text="启用"
              inactive-text="禁用"
            />
          </div>

          <p class="agent-desc">{{ agent.description }}</p>

          <div class="agent-section">
            <div class="section-title">
              <el-icon><Tools /></el-icon>
              <span>可用工具 ({{ agent.availableTools.length }})</span>
            </div>
            <div class="tag-list">
              <el-tag
                v-for="tool in agent.availableTools"
                :key="tool"
                size="small"
                effect="plain"
              >
                {{ tool }}
              </el-tag>
              <span v-if="agent.availableTools.length === 0" class="empty-text">无</span>
            </div>
          </div>

          <div class="agent-section">
            <div class="section-title">
              <el-icon><DocumentChecked /></el-icon>
              <span>可用 Skill ({{ agent.availableSkills.length }})</span>
            </div>
            <div class="tag-list">
              <el-tag
                v-for="skill in agent.availableSkills"
                :key="skill"
                size="small"
                type="success"
                effect="plain"
              >
                {{ skill }}
              </el-tag>
              <span v-if="agent.availableSkills.length === 0" class="empty-text">无</span>
            </div>
          </div>

          <div class="agent-footer">
            <div class="footer-item">
              <el-icon><Warning /></el-icon>
              <span>最大工具调用: {{ agent.maxToolCalls }} 次</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="router-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <h3>
            <el-icon><Cpu /></el-icon>
            路由 Agent (RouterAgent)
          </h3>
        </div>
      </template>
      <p>RouterAgent 负责识别用户意图并分发给对应的专业 Agent。支持以下意图类型：</p>
      <div class="intent-list">
        <el-tag
          v-for="intent in [
            '商品搜索', '商品对比', '下单', '订单查询', '物流查询',
            '售后', '知识问答', '营销文案', '风控检查', '人工服务'
          ]"
          :key="intent"
          class="intent-tag"
          size="large"
        >
          {{ intent }}
        </el-tag>
      </div>
      <el-alert
        type="info"
        :closable="false"
        show-icon
        title="路由规则"
        description="每次用户输入最多调用 1 个专业 Agent，每个 Agent 最多调用 5 次工具，Workflow 总超时 60 秒。"
        style="margin-top: 16px"
      />
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.agent-config-page {
  .page-header {
    margin-bottom: 24px;

    h2 {
      display: flex;
      align-items: center;
      gap: 8px;
      margin: 0 0 8px;
      font-size: 20px;
    }

    .subtitle {
      color: $text-regular;
      margin: 0;
    }
  }

  .agent-card {
    margin-bottom: 16px;
    height: calc(100% - 16px);

    .agent-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 12px;

      .agent-title {
        h3 {
          margin: 0 0 8px;
          font-size: 16px;
        }

        display: flex;
        flex-direction: column;
        gap: 4px;
      }
    }

    .agent-desc {
      color: $text-regular;
      font-size: 13px;
      margin: 0 0 16px;
      line-height: 1.5;
    }

    .agent-section {
      margin-bottom: 12px;

      .section-title {
        display: flex;
        align-items: center;
        gap: 6px;
        font-size: 13px;
        color: $text-primary;
        font-weight: 500;
        margin-bottom: 8px;
      }

      .tag-list {
        display: flex;
        flex-wrap: wrap;
        gap: 6px;

        .empty-text {
          color: $text-secondary;
          font-size: 12px;
        }
      }
    }

    .agent-footer {
      margin-top: 12px;
      padding-top: 12px;
      border-top: 1px solid #eee;

      .footer-item {
        display: flex;
        align-items: center;
        gap: 6px;
        font-size: 12px;
        color: $text-regular;
      }
    }
  }

  .router-card {
    margin-top: 8px;

    .card-header {
      h3 {
        display: flex;
        align-items: center;
        gap: 8px;
        margin: 0;
        font-size: 16px;
      }
    }

    .intent-list {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      margin-top: 12px;

      .intent-tag {
        margin-right: 0;
      }
    }
  }
}
</style>
