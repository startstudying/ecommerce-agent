<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Connection, CopyDocument, Check } from '@element-plus/icons-vue'

interface AgentCard {
  name: string
  description: string
  version: string
  url: string
  capabilities: Record<string, any>
  skills: Array<{ id: string; name: string; description: string }>
  inputModes: string[]
  outputModes: string[]
}

const agentCard = ref<AgentCard | null>(null)
const loading = ref(false)
const copied = ref(false)

const agentCardUrl = ref(window.location.origin + '/.well-known/agent.json')

const a2aEnabled = ref(true)

const skills = [
  { id: 'ecommerce.product_recommendation', name: '商品推荐', description: '根据用户需求推荐和对比商品', risk: 'low' },
  { id: 'ecommerce.order_query', name: '订单查询', description: '查询订单状态和订单详情（只读）', risk: 'low' },
  { id: 'ecommerce.logistics_query', name: '物流查询', description: '查询物流状态和轨迹', risk: 'low' },
  { id: 'ecommerce.after_sale_consult', name: '售后咨询', description: '售后政策咨询和售后进度查询（仅建议）', risk: 'medium' },
  { id: 'ecommerce.knowledge_qa', name: '知识库问答', description: '基于店铺知识库回答问题并返回来源', risk: 'low' },
  { id: 'ecommerce.marketing_copy', name: '营销文案', description: '生成商品标题、详情页文案、促销文案', risk: 'low' },
]

const fetchAgentCard = async () => {
  loading.value = true
  try {
    const res = await fetch('/.well-known/agent.json')
    if (res.ok) {
      agentCard.value = await res.json()
    }
  } catch {
    ElMessage.error('获取 Agent Card 失败')
  } finally {
    loading.value = false
  }
}

const copyUrl = async () => {
  try {
    await navigator.clipboard.writeText(agentCardUrl.value)
    copied.value = true
    ElMessage.success('已复制')
    setTimeout(() => { copied.value = false }, 2000)
  } catch {
    ElMessage.error('复制失败')
  }
}

const getRiskColor = (risk: string) => {
  switch (risk) {
    case 'low': return 'success'
    case 'medium': return 'warning'
    case 'high': return 'danger'
    default: return 'info'
  }
}

onMounted(() => {
  fetchAgentCard()
})
</script>

<template>
  <div class="a2a-config-page">
    <div class="page-header">
      <h2>
        <el-icon><Connection /></el-icon>
        A2A Server 配置
      </h2>
      <p class="subtitle">管理 A2A 协议配置，让外部 Agent 可以调用你的电商能力</p>
    </div>

    <!-- A2A 开关 -->
    <el-card shadow="never" class="config-card">
      <template #header>
        <div class="card-header">
          <span>基本配置</span>
        </div>
      </template>

      <el-descriptions :column="1" border>
        <el-descriptions-item label="A2A 服务状态">
          <el-switch v-model="a2aEnabled" active-text="已启用" inactive-text="已禁用" />
        </el-descriptions-item>
        <el-descriptions-item label="Agent Card 地址">
          <div class="url-row">
            <el-input :model-value="agentCardUrl" readonly />
            <el-button :icon="copied ? Check : CopyDocument" @click="copyUrl">
              {{ copied ? '已复制' : '复制' }}
            </el-button>
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="JSON-RPC 入口">
          <el-tag>/a2a</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="鉴权方式">
          <el-tag type="info">Bearer Token</el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- Agent Card 预览 -->
    <el-card shadow="never" class="config-card" v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>Agent Card 预览</span>
          <el-tag v-if="agentCard" type="success" size="small">v{{ agentCard.version }}</el-tag>
        </div>
      </template>

      <div v-if="agentCard" class="agent-card-preview">
        <div class="card-meta">
          <h3>{{ agentCard.name }}</h3>
          <p>{{ agentCard.description }}</p>
        </div>

        <div class="capabilities">
          <h4>能力</h4>
          <el-tag v-for="(val, key) in agentCard.capabilities" :key="key" class="cap-tag" :type="val ? 'success' : 'info'">
            {{ key }}: {{ val ? '支持' : '不支持' }}
          </el-tag>
        </div>
      </div>
      <el-empty v-else description="无法加载 Agent Card" />
    </el-card>

    <!-- 可用 Skill 列表 -->
    <el-card shadow="never" class="config-card">
      <template #header>
        <div class="card-header">
          <span>开放的 Skill 能力</span>
          <el-tag size="small">{{ skills.length }} 个</el-tag>
        </div>
      </template>

      <el-table :data="skills" stripe>
        <el-table-column prop="id" label="Skill ID" min-width="240" />
        <el-table-column prop="name" label="名称" width="120" />
        <el-table-column prop="description" label="说明" min-width="200" />
        <el-table-column label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getRiskColor(row.risk)" size="small">{{ row.risk }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default>
            <el-tag type="success" size="small">开放</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 调用示例 -->
    <el-card shadow="never" class="config-card">
      <template #header>
        <span>调用示例</span>
      </template>

      <div class="code-block">
        <div class="code-label">提交任务 (tasks/send)</div>
        <pre>
curl -X POST {{ agentCardUrl.replace('.well-known/agent.json', 'a2a') }} \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_API_TOKEN" \
  -d '{
    "jsonrpc": "2.0",
    "id": "1",
    "method": "tasks/send",
    "params": {
      "skillId": "ecommerce.knowledge_qa",
      "input": {
        "query": "你们的退货政策是什么？"
      }
    }
  }'</pre>
      </div>

      <div class="code-block">
        <div class="code-label">查询任务 (tasks/get)</div>
        <pre>
curl -X POST {{ agentCardUrl.replace('.well-known/agent.json', 'a2a') }} \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_API_TOKEN" \
  -d '{
    "jsonrpc": "2.0",
    "id": "2",
    "method": "tasks/get",
    "params": {
      "taskId": "TASK_ID_HERE"
    }
  }'</pre>
      </div>
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.a2a-config-page {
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

  .config-card {
    margin-bottom: 16px;

    .card-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
    }
  }

  .url-row {
    display: flex;
    gap: 8px;
    align-items: center;
  }

  .agent-card-preview {
    .card-meta {
      margin-bottom: 16px;

      h3 {
        margin: 0 0 8px;
        font-size: 16px;
      }

      p {
        color: $text-regular;
        margin: 0;
      }
    }

    .capabilities {
      h4 {
        margin: 0 0 8px;
        font-size: 14px;
      }

      .cap-tag {
        margin-right: 8px;
        margin-bottom: 8px;
      }
    }
  }

  .code-block {
    margin-bottom: 16px;

    .code-label {
      font-size: 13px;
      color: $text-regular;
      margin-bottom: 8px;
    }

    pre {
      background: #1e1e1e;
      color: #d4d4d4;
      padding: 16px;
      border-radius: 8px;
      font-size: 12px;
      overflow-x: auto;
      margin: 0;
      line-height: 1.5;
    }
  }
}
</style>
