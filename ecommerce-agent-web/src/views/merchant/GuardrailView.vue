<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Warning, Plus, View } from '@element-plus/icons-vue'
import { getGuardrailRules, saveGuardrailRule, getGuardrailLogs, checkGuardrail } from '@/api/guardrail'

interface GuardrailRule {
  id: number
  ruleCode: string
  ruleName: string
  ruleType: string
  pattern: string
  action: string
  severity: string
  status: number
  createdAt: string
}

interface GuardrailCheckLog {
  id: number
  ruleCode: string
  traceId: string
  inputText: string
  result: string
  phase: string
  createdAt: string
}

const activeTab = ref('rules')
const ruleList = ref<GuardrailRule[]>([])
const checkLogs = ref<GuardrailCheckLog[]>([])
const loading = ref(false)
const logLoading = ref(false)
const logRuleCode = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

const dialogVisible = ref(false)
const formRef = ref()
const form = ref<Partial<GuardrailRule>>({})
const formRules = {
  ruleCode: [{ required: true, message: '请输入规则编码', trigger: 'blur' }],
  ruleName: [{ required: true, message: '请输入规则名称', trigger: 'blur' }],
}

const testDialogVisible = ref(false)
const testForm = ref({ text: '', traceId: '', phase: 'INPUT' })
const testResult = ref<any>(null)
const testLoading = ref(false)

const severityMap: Record<string, { label: string; type: 'success' | 'warning' | 'danger' }> = {
  LOW: { label: '低', type: 'success' },
  MEDIUM: { label: '中', type: 'warning' },
  HIGH: { label: '高', type: 'danger' },
}

const actionMap: Record<string, { label: string; type: 'danger' | 'warning' | 'info' }> = {
  BLOCK: { label: '拦截', type: 'danger' },
  WARN: { label: '告警', type: 'warning' },
  LOG: { label: '仅记录', type: 'info' },
}

const fetchRules = async () => {
  loading.value = true
  try {
    const res = await getGuardrailRules()
    ruleList.value = res.data ?? res
  } catch { /* handled by interceptor */ } finally {
    loading.value = false
  }
}

const fetchLogs = async () => {
  logLoading.value = true
  try {
    const res = await getGuardrailLogs({
      ruleCode: logRuleCode.value || undefined,
      page: currentPage.value,
      size: pageSize.value,
    })
    const pageData = res.data ?? res
    checkLogs.value = pageData.records ?? pageData
    total.value = pageData.total ?? checkLogs.value.length
  } catch { /* handled by interceptor */ } finally {
    logLoading.value = false
  }
}

const handleAdd = () => {
  form.value = { status: 1, severity: 'MEDIUM', action: 'WARN' }
  dialogVisible.value = true
}

const handleEdit = (row: GuardrailRule) => {
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSave = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    await saveGuardrailRule(form.value as Record<string, unknown>)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchRules()
  } catch { /* handled by interceptor */ }
}

const handleTest = async () => {
  testLoading.value = true
  testResult.value = null
  try {
    const res = await checkGuardrail(testForm.value)
    testResult.value = res.data ?? res
  } catch { /* handled by interceptor */ } finally {
    testLoading.value = false
  }
}

onMounted(() => {
  fetchRules()
  fetchLogs()
})
</script>

<template>
  <div class="guardrail-page">
    <div class="page-header">
      <h2>
        <el-icon><Warning /></el-icon>
        安全护栏
      </h2>
      <p class="subtitle">管理内容安全规则与检查日志</p>
    </div>

    <el-tabs v-model="activeTab" @tab-change="(tab: string) => { if (tab === 'logs') fetchLogs() }">
      <el-tab-pane label="规则管理" name="rules">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>规则列表</span>
              <div>
                <el-button @click="testDialogVisible = true">手动测试</el-button>
                <el-button type="primary" :icon="Plus" @click="handleAdd">新增规则</el-button>
              </div>
            </div>
          </template>
          <el-table :data="ruleList" v-loading="loading" stripe>
            <el-table-column prop="ruleCode" label="规则编码" min-width="140" />
            <el-table-column prop="ruleName" label="规则名称" min-width="140" />
            <el-table-column prop="ruleType" label="类型" width="100" />
            <el-table-column label="严重程度" width="100">
              <template #default="{ row }">
                <el-tag :type="severityMap[row.severity]?.type || 'info'" size="small">
                  {{ severityMap[row.severity]?.label || row.severity }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="处置方式" width="100">
              <template #default="{ row }">
                <el-tag :type="actionMap[row.action]?.type || 'info'" size="small">
                  {{ actionMap[row.action]?.label || row.action }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                  {{ row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
                <el-button size="small" @click="logRuleCode = row.ruleCode; activeTab = 'logs'; fetchLogs()">
                  <el-icon><View /></el-icon> 日志
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="检查日志" name="logs">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>检查日志</span>
              <el-select v-model="logRuleCode" placeholder="全部规则" clearable style="width: 200px" @change="fetchLogs">
                <el-option v-for="r in ruleList" :key="r.ruleCode" :label="r.ruleName" :value="r.ruleCode" />
              </el-select>
            </div>
          </template>
          <el-table :data="checkLogs" v-loading="logLoading" stripe>
            <el-table-column prop="traceId" label="追踪 ID" width="120" show-overflow-tooltip />
            <el-table-column prop="ruleCode" label="规则" min-width="120" />
            <el-table-column prop="phase" label="阶段" width="80" />
            <el-table-column label="结果" width="80">
              <template #default="{ row }">
                <el-tag :type="row.result === 'PASS' ? 'success' : 'danger'" size="small">
                  {{ row.result === 'PASS' ? '通过' : '拦截' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="inputText" label="输入文本" min-width="200" show-overflow-tooltip />
            <el-table-column prop="createdAt" label="检查时间" width="170" />
          </el-table>
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="total"
            layout="total, prev, pager, next"
            class="pagination"
            @current-change="fetchLogs"
          />
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 新增/编辑规则对话框 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑规则' : '新增规则'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="规则编码" prop="ruleCode">
          <el-input v-model="form.ruleCode" placeholder="如 sensitive_word_filter" />
        </el-form-item>
        <el-form-item label="规则名称" prop="ruleName">
          <el-input v-model="form.ruleName" placeholder="如 敏感词过滤" />
        </el-form-item>
        <el-form-item label="规则类型">
          <el-input v-model="form.ruleType" placeholder="如 KEYWORD / REGEX / LLM" />
        </el-form-item>
        <el-form-item label="匹配规则">
          <el-input v-model="form.pattern" type="textarea" :rows="3" placeholder="匹配模式（正则或关键词）" />
        </el-form-item>
        <el-form-item label="严重程度">
          <el-select v-model="form.severity" style="width: 100%">
            <el-option label="低" value="LOW" />
            <el-option label="中" value="MEDIUM" />
            <el-option label="高" value="HIGH" />
          </el-select>
        </el-form-item>
        <el-form-item label="处置方式">
          <el-select v-model="form.action" style="width: 100%">
            <el-option label="拦截" value="BLOCK" />
            <el-option label="告警" value="WARN" />
            <el-option label="仅记录" value="LOG" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 手动测试对话框 -->
    <el-dialog v-model="testDialogVisible" title="手动测试" width="560px" destroy-on-close>
      <el-form :model="testForm" label-width="80px">
        <el-form-item label="测试文本">
          <el-input v-model="testForm.text" type="textarea" :rows="4" placeholder="输入要检测的文本" />
        </el-form-item>
        <el-form-item label="追踪 ID">
          <el-input v-model="testForm.traceId" placeholder="可选" />
        </el-form-item>
        <el-form-item label="检测阶段">
          <el-select v-model="testForm.phase" style="width: 100%">
            <el-option label="输入检测" value="INPUT" />
            <el-option label="输出检测" value="OUTPUT" />
          </el-select>
        </el-form-item>
      </el-form>
      <div v-if="testResult" class="test-result">
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="检测结果">
            <el-tag :type="testResult.passed ? 'success' : 'danger'" size="small">
              {{ testResult.passed ? '通过' : '拦截' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item v-if="testResult.matchedRule" label="命中规则">
            {{ testResult.matchedRule }}
          </el-descriptions-item>
          <el-descriptions-item v-if="testResult.reason" label="原因">
            {{ testResult.reason }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="testDialogVisible = false">关闭</el-button>
        <el-button type="primary" :loading="testLoading" @click="handleTest">测试</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.guardrail-page {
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

  .test-result {
    margin-top: 16px;
  }
}
</style>
