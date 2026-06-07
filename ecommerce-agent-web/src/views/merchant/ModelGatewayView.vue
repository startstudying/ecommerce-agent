<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Cpu, Plus, View } from '@element-plus/icons-vue'
import { getModelList, saveModel, getModelCallLogs } from '@/api/model-gateway'

interface AiModelConfig {
  id: number
  modelCode: string
  modelName: string
  provider: string
  endpoint: string
  status: number
  remark: string
  createdAt: string
}

interface AiModelCallLog {
  id: number
  modelCode: string
  requestId: string
  inputTokens: number
  outputTokens: number
  latencyMs: number
  status: string
  errorMessage: string
  createdAt: string
}

const activeTab = ref('models')
const modelList = ref<AiModelConfig[]>([])
const callLogs = ref<AiModelCallLog[]>([])
const loading = ref(false)
const logLoading = ref(false)
const logModelCode = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

const dialogVisible = ref(false)
const formRef = ref()
const form = ref<Partial<AiModelConfig>>({})
const formRules = {
  modelCode: [{ required: true, message: '请输入模型编码', trigger: 'blur' }],
  modelName: [{ required: true, message: '请输入模型名称', trigger: 'blur' }],
  provider: [{ required: true, message: '请输入供应商', trigger: 'blur' }],
}

const statusMap: Record<number, { label: string; type: 'success' | 'info' }> = {
  1: { label: '启用', type: 'success' },
  0: { label: '禁用', type: 'info' },
}

const logStatusMap: Record<string, { label: string; type: 'success' | 'danger' | 'warning' }> = {
  SUCCESS: { label: '成功', type: 'success' },
  FAILED: { label: '失败', type: 'danger' },
  TIMEOUT: { label: '超时', type: 'warning' },
}

const fetchModels = async () => {
  loading.value = true
  try {
    const res = await getModelList()
    modelList.value = res.data ?? res
  } catch { /* handled by interceptor */ } finally {
    loading.value = false
  }
}

const fetchCallLogs = async () => {
  logLoading.value = true
  try {
    const res = await getModelCallLogs({
      modelCode: logModelCode.value || undefined,
      page: currentPage.value,
      size: pageSize.value,
    })
    const pageData = res.data ?? res
    callLogs.value = pageData.records ?? pageData
    total.value = pageData.total ?? callLogs.value.length
  } catch { /* handled by interceptor */ } finally {
    logLoading.value = false
  }
}

const handleAdd = () => {
  form.value = { status: 1 }
  dialogVisible.value = true
}

const handleEdit = (row: AiModelConfig) => {
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSave = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    await saveModel(form.value as Record<string, unknown>)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchModels()
  } catch { /* handled by interceptor */ }
}

onMounted(() => {
  fetchModels()
  fetchCallLogs()
})
</script>

<template>
  <div class="model-gateway-page">
    <div class="page-header">
      <h2>
        <el-icon><Cpu /></el-icon>
        模型网关
      </h2>
      <p class="subtitle">管理 AI 模型接入配置与调用日志</p>
    </div>

    <el-tabs v-model="activeTab" @tab-change="(tab: string) => { if (tab === 'logs') fetchCallLogs() }">
      <el-tab-pane label="模型配置" name="models">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>模型列表</span>
              <el-button type="primary" :icon="Plus" @click="handleAdd">新增模型</el-button>
            </div>
          </template>
          <el-table :data="modelList" v-loading="loading" stripe>
            <el-table-column prop="modelCode" label="模型编码" min-width="140" />
            <el-table-column prop="modelName" label="模型名称" min-width="140" />
            <el-table-column prop="provider" label="供应商" width="120" />
            <el-table-column prop="endpoint" label="接入端点" min-width="200" show-overflow-tooltip />
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="statusMap[row.status]?.type || 'info'" size="small">
                  {{ statusMap[row.status]?.label || '未知' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
                <el-button size="small" @click="logModelCode = row.modelCode; activeTab = 'logs'; fetchCallLogs()">
                  <el-icon><View /></el-icon> 日志
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="调用日志" name="logs">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>调用日志</span>
              <el-select v-model="logModelCode" placeholder="全部模型" clearable style="width: 200px" @change="fetchCallLogs">
                <el-option v-for="m in modelList" :key="m.modelCode" :label="m.modelName" :value="m.modelCode" />
              </el-select>
            </div>
          </template>
          <el-table :data="callLogs" v-loading="logLoading" stripe>
            <el-table-column prop="requestId" label="请求 ID" width="120" show-overflow-tooltip />
            <el-table-column prop="modelCode" label="模型" min-width="120" />
            <el-table-column prop="inputTokens" label="输入 Token" width="100" />
            <el-table-column prop="outputTokens" label="输出 Token" width="100" />
            <el-table-column prop="latencyMs" label="耗时(ms)" width="100" />
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="logStatusMap[row.status]?.type || 'info'" size="small">
                  {{ logStatusMap[row.status]?.label || row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="errorMessage" label="错误信息" min-width="160" show-overflow-tooltip />
            <el-table-column prop="createdAt" label="调用时间" width="170" />
          </el-table>
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="total"
            layout="total, prev, pager, next"
            class="pagination"
            @current-change="fetchCallLogs"
          />
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑模型' : '新增模型'" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="模型编码" prop="modelCode">
          <el-input v-model="form.modelCode" placeholder="如 gpt-4o" />
        </el-form-item>
        <el-form-item label="模型名称" prop="modelName">
          <el-input v-model="form.modelName" placeholder="如 GPT-4o" />
        </el-form-item>
        <el-form-item label="供应商" prop="provider">
          <el-input v-model="form.provider" placeholder="如 OpenAI" />
        </el-form-item>
        <el-form-item label="接入端点">
          <el-input v-model="form.endpoint" placeholder="API 端点地址" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.model-gateway-page {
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

  .pagination {
    margin-top: 16px;
    justify-content: flex-end;
  }
}
</style>
