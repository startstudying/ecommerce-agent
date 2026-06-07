<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Tools, Plus, VideoPlay, Lock } from '@element-plus/icons-vue'
import { getToolList, saveTool, executeTool, disableTool } from '@/api/tool-gateway'

interface ToolDefinition {
  id: number
  toolCode: string
  toolName: string
  description: string
  toolType: string
  endpoint: string
  inputSchema: string
  outputSchema: string
  status: number
  createdAt: string
}

interface ToolExecutionResult {
  success: boolean
  output: string
  error: string
  latencyMs: number
}

const toolList = ref<ToolDefinition[]>([])
const loading = ref(false)

const dialogVisible = ref(false)
const formRef = ref()
const form = ref<Partial<ToolDefinition>>({})
const formRules = {
  toolCode: [{ required: true, message: '请输入工具编码', trigger: 'blur' }],
  toolName: [{ required: true, message: '请输入工具名称', trigger: 'blur' }],
}

const executeDialogVisible = ref(false)
const currentTool = ref<ToolDefinition | null>(null)
const executeInput = ref('')
const executeResult = ref<ToolExecutionResult | null>(null)
const executeLoading = ref(false)

const detailDrawerVisible = ref(false)
const detailTool = ref<ToolDefinition | null>(null)

const statusMap: Record<number, { label: string; type: 'success' | 'info' }> = {
  1: { label: '启用', type: 'success' },
  0: { label: '禁用', type: 'info' },
}

const fetchTools = async () => {
  loading.value = true
  try {
    const res = await getToolList()
    toolList.value = res.data ?? res
  } catch { /* handled by interceptor */ } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  form.value = { status: 1 }
  dialogVisible.value = true
}

const handleEdit = (row: ToolDefinition) => {
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSave = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    await saveTool(form.value as Record<string, unknown>)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchTools()
  } catch { /* handled by interceptor */ }
}

const openDetail = (row: ToolDefinition) => {
  detailTool.value = row
  detailDrawerVisible.value = true
}

const openExecute = (row: ToolDefinition) => {
  currentTool.value = row
  executeInput.value = ''
  executeResult.value = null
  executeDialogVisible.value = true
}

const handleExecute = async () => {
  if (!currentTool.value) return
  executeLoading.value = true
  executeResult.value = null
  try {
    const res = await executeTool(currentTool.value.toolCode, { input: executeInput.value })
    executeResult.value = res.data ?? res
  } catch { /* handled by interceptor */ } finally {
    executeLoading.value = false
  }
}

const handleDisable = async (row: ToolDefinition) => {
  try {
    await ElMessageBox.confirm(`确认禁用工具 "${row.toolName}" 吗？`, '提示', { type: 'warning' })
    await disableTool(row.toolCode)
    ElMessage.success('已禁用')
    fetchTools()
  } catch { /* cancelled or handled */ }
}

onMounted(() => {
  fetchTools()
})
</script>

<template>
  <div class="tool-gateway-page">
    <div class="page-header">
      <h2>
        <el-icon><Tools /></el-icon>
        工具管理
      </h2>
      <p class="subtitle">管理 AI Agent 可调用的工具定义与执行</p>
    </div>

    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>工具列表</span>
          <el-button type="primary" :icon="Plus" @click="handleAdd">新增工具</el-button>
        </div>
      </template>
      <el-table :data="toolList" v-loading="loading" stripe>
        <el-table-column prop="toolCode" label="工具编码" min-width="140" />
        <el-table-column prop="toolName" label="工具名称" min-width="140" />
        <el-table-column prop="toolType" label="类型" width="100" />
        <el-table-column prop="description" label="说明" min-width="200" show-overflow-tooltip />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status]?.type || 'info'" size="small">
              {{ statusMap[row.status]?.label || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" @click="openDetail(row)">详情</el-button>
            <el-button type="success" size="small" @click="openExecute(row)">
              <el-icon><VideoPlay /></el-icon> 执行
            </el-button>
            <el-button v-if="row.status === 1" type="danger" size="small" @click="handleDisable(row)">
              <el-icon><Lock /></el-icon>
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑工具' : '新增工具'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="工具编码" prop="toolCode">
          <el-input v-model="form.toolCode" placeholder="如 product_search" />
        </el-form-item>
        <el-form-item label="工具名称" prop="toolName">
          <el-input v-model="form.toolName" placeholder="如 商品搜索" />
        </el-form-item>
        <el-form-item label="工具类型">
          <el-input v-model="form.toolType" placeholder="如 HTTP / SCRIPT / BUILTIN" />
        </el-form-item>
        <el-form-item label="端点">
          <el-input v-model="form.endpoint" placeholder="工具调用端点" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="工具说明" />
        </el-form-item>
        <el-form-item label="输入 Schema">
          <el-input v-model="form.inputSchema" type="textarea" :rows="4" placeholder="JSON Schema" />
        </el-form-item>
        <el-form-item label="输出 Schema">
          <el-input v-model="form.outputSchema" type="textarea" :rows="4" placeholder="JSON Schema" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 工具详情抽屉 -->
    <el-drawer v-model="detailDrawerVisible" :title="`工具详情 - ${detailTool?.toolName || ''}`" size="560px" destroy-on-close>
      <el-descriptions :column="1" border size="small">
        <el-descriptions-item label="工具编码">{{ detailTool?.toolCode }}</el-descriptions-item>
        <el-descriptions-item label="工具名称">{{ detailTool?.toolName }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ detailTool?.toolType }}</el-descriptions-item>
        <el-descriptions-item label="端点">{{ detailTool?.endpoint || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusMap[detailTool?.status ?? 0]?.type || 'info'" size="small">
            {{ statusMap[detailTool?.status ?? 0]?.label || '未知' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="说明">{{ detailTool?.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailTool?.createdAt }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="detailTool?.inputSchema" style="margin-top: 16px;">
        <h4 style="margin: 0 0 8px; font-size: 14px;">输入 Schema</h4>
        <pre class="schema-block">{{ detailTool.inputSchema }}</pre>
      </div>
      <div v-if="detailTool?.outputSchema" style="margin-top: 16px;">
        <h4 style="margin: 0 0 8px; font-size: 14px;">输出 Schema</h4>
        <pre class="schema-block">{{ detailTool.outputSchema }}</pre>
      </div>
    </el-drawer>

    <!-- 执行工具对话框 -->
    <el-dialog v-model="executeDialogVisible" :title="`执行工具 - ${currentTool?.toolName || ''}`" width="600px" destroy-on-close>
      <el-form label-width="80px">
        <el-form-item label="输入">
          <el-input v-model="executeInput" type="textarea" :rows="6" placeholder="输入参数（JSON 格式）" />
        </el-form-item>
      </el-form>
      <div v-if="executeResult" class="execute-result">
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="执行结果">
            <el-tag :type="executeResult.success ? 'success' : 'danger'" size="small">
              {{ executeResult.success ? '成功' : '失败' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="耗时">{{ executeResult.latencyMs }}ms</el-descriptions-item>
        </el-descriptions>
        <div v-if="executeResult.output" style="margin-top: 12px;">
          <h4 style="margin: 0 0 8px; font-size: 14px;">输出</h4>
          <pre class="schema-block">{{ executeResult.output }}</pre>
        </div>
        <div v-if="executeResult.error" style="margin-top: 12px;">
          <h4 style="margin: 0 0 8px; font-size: 14px; color: #f56c6c;">错误</h4>
          <pre class="schema-block error">{{ executeResult.error }}</pre>
        </div>
      </div>
      <template #footer>
        <el-button @click="executeDialogVisible = false">关闭</el-button>
        <el-button type="primary" :loading="executeLoading" @click="handleExecute">执行</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.tool-gateway-page {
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

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .execute-result {
    margin-top: 16px;
  }

  .schema-block {
    background: $bg-base;
    border: 1px solid -light;
    border-radius: 4px;
    padding: 12px;
    font-size: 12px;
    max-height: 200px;
    overflow: auto;
    margin: 0;
    white-space: pre-wrap;
    word-break: break-all;

    &.error {
      background: #fef0f0;
      border-color: #fde2e2;
      color: $danger-color;
    }
  }
}
</style>
