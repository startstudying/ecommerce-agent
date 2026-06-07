<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Document, Plus, View, Promotion } from '@element-plus/icons-vue'
import {
  getPromptTemplates,
  savePromptTemplate,
  getPromptVersions,
  savePromptVersion,
  releasePromptVersion,
  renderPrompt,
} from '@/api/prompt-center'

interface PromptTemplate {
  id: number
  templateCode: string
  templateName: string
  category: string
  content: string
  variables: string
  status: number
  createdAt: string
}

interface PromptVersion {
  id: number
  version: number
  content: string
  variables: string
  status: string
  createdAt: string
}

const templateList = ref<PromptTemplate[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const versionDrawerVisible = ref(false)
const renderDialogVisible = ref(false)

const formRef = ref()
const form = ref<Partial<PromptTemplate>>({})
const formRules = {
  templateCode: [{ required: true, message: '请输入模板编码', trigger: 'blur' }],
  templateName: [{ required: true, message: '请输入模板名称', trigger: 'blur' }],
}

const currentTemplate = ref<PromptTemplate | null>(null)
const versionList = ref<PromptVersion[]>([])
const versionForm = ref({ content: '', variables: '' })
const versionLoading = ref(false)

const renderForm = ref({ templateCode: '', variables: '{}' })
const renderResult = ref('')
const renderLoading = ref(false)

const statusMap: Record<number, { label: string; type: 'success' | 'info' }> = {
  1: { label: '启用', type: 'success' },
  0: { label: '禁用', type: 'info' },
}

const versionStatusMap: Record<string, { label: string; type: 'success' | 'info' | 'warning' }> = {
  DRAFT: { label: '草稿', type: 'info' },
  RELEASED: { label: '已发布', type: 'success' },
  DEPRECATED: { label: '已废弃', type: 'warning' },
}

const fetchTemplates = async () => {
  loading.value = true
  try {
    const res = await getPromptTemplates()
    templateList.value = res.data ?? res
  } catch { /* handled by interceptor */ } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  form.value = { status: 1 }
  dialogVisible.value = true
}

const handleEdit = (row: PromptTemplate) => {
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSave = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    await savePromptTemplate(form.value as Record<string, unknown>)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchTemplates()
  } catch { /* handled by interceptor */ }
}

const openVersions = async (row: PromptTemplate) => {
  currentTemplate.value = row
  versionDrawerVisible.value = true
  versionLoading.value = true
  try {
    const res = await getPromptVersions(row.id)
    versionList.value = res.data ?? res
  } catch { /* handled by interceptor */ } finally {
    versionLoading.value = false
  }
}

const handleSaveVersion = async () => {
  if (!currentTemplate.value) return
  try {
    await savePromptVersion(currentTemplate.value.id, versionForm.value)
    ElMessage.success('版本保存成功')
    versionForm.value = { content: '', variables: '' }
    const res = await getPromptVersions(currentTemplate.value.id)
    versionList.value = res.data ?? res
  } catch { /* handled by interceptor */ }
}

const handleRelease = async (versionId: number) => {
  if (!currentTemplate.value) return
  try {
    await releasePromptVersion(currentTemplate.value.id, versionId)
    ElMessage.success('发布成功')
    const res = await getPromptVersions(currentTemplate.value.id)
    versionList.value = res.data ?? res
  } catch { /* handled by interceptor */ }
}

const openRender = (row: PromptTemplate) => {
  renderForm.value = { templateCode: row.templateCode, variables: '{}' }
  renderResult.value = ''
  renderDialogVisible.value = true
}

const handleRender = async () => {
  renderLoading.value = true
  try {
    const vars = JSON.parse(renderForm.value.variables)
    const res = await renderPrompt({ templateCode: renderForm.value.templateCode, variables: vars })
    renderResult.value = res.data ?? res
  } catch {
    ElMessage.error('渲染失败，请检查变量格式')
  } finally {
    renderLoading.value = false
  }
}

onMounted(() => {
  fetchTemplates()
})
</script>

<template>
  <div class="prompt-center-page">
    <div class="page-header">
      <h2>
        <el-icon><Document /></el-icon>
        Prompt 中心
      </h2>
      <p class="subtitle">管理 Prompt 模板、版本与发布</p>
    </div>

    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>模板列表</span>
          <el-button type="primary" :icon="Plus" @click="handleAdd">新增模板</el-button>
        </div>
      </template>
      <el-table :data="templateList" v-loading="loading" stripe>
        <el-table-column prop="templateCode" label="模板编码" min-width="140" />
        <el-table-column prop="templateName" label="模板名称" min-width="140" />
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status]?.type || 'info'" size="small">
              {{ statusMap[row.status]?.label || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" @click="openVersions(row)">
              <el-icon><View /></el-icon> 版本
            </el-button>
            <el-button size="small" @click="openRender(row)">预览</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑模板' : '新增模板'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="模板编码" prop="templateCode">
          <el-input v-model="form.templateCode" placeholder="如 product_title_gen" />
        </el-form-item>
        <el-form-item label="模板名称" prop="templateName">
          <el-input v-model="form.templateName" placeholder="如 商品标题生成" />
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="form.category" placeholder="如 PRODUCT" />
        </el-form-item>
        <el-form-item label="模板内容">
          <el-input v-model="form.content" type="textarea" :rows="8" placeholder="Prompt 模板内容，使用 {{变量名}} 作为占位符" />
        </el-form-item>
        <el-form-item label="变量说明">
          <el-input v-model="form.variables" type="textarea" :rows="3" placeholder='JSON 格式，如 {"productName": "商品名称"}' />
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

    <!-- 版本管理抽屉 -->
    <el-drawer v-model="versionDrawerVisible" :title="`版本管理 - ${currentTemplate?.templateName || ''}`" size="600px" destroy-on-close>
      <div v-loading="versionLoading">
        <el-table :data="versionList" stripe size="small">
          <el-table-column prop="version" label="版本" width="80" />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="versionStatusMap[row.status]?.type || 'info'" size="small">
                {{ versionStatusMap[row.status]?.label || row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" width="170" />
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button v-if="row.status !== 'RELEASED'" type="success" size="small" @click="handleRelease(row.id)">
                <el-icon><Promotion /></el-icon> 发布
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-divider>新增版本</el-divider>
        <el-form label-width="80px">
          <el-form-item label="内容">
            <el-input v-model="versionForm.content" type="textarea" :rows="6" placeholder="新版本内容" />
          </el-form-item>
          <el-form-item label="变量">
            <el-input v-model="versionForm.variables" type="textarea" :rows="2" placeholder="变量 JSON" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSaveVersion">保存版本</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-drawer>

    <!-- 渲染预览对话框 -->
    <el-dialog v-model="renderDialogVisible" title="渲染预览" width="600px" destroy-on-close>
      <el-form label-width="80px">
        <el-form-item label="模板编码">
          <el-input v-model="renderForm.templateCode" disabled />
        </el-form-item>
        <el-form-item label="变量">
          <el-input v-model="renderForm.variables" type="textarea" :rows="4" placeholder='{"key": "value"}' />
        </el-form-item>
      </el-form>
      <div v-if="renderResult" class="render-result">
        <h4>渲染结果</h4>
        <pre>{{ renderResult }}</pre>
      </div>
      <template #footer>
        <el-button @click="renderDialogVisible = false">关闭</el-button>
        <el-button type="primary" :loading="renderLoading" @click="handleRender">渲染</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.prompt-center-page {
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

  .render-result {
    margin-top: 16px;

    h4 {
      margin: 0 0 8px;
      font-size: 14px;
    }

    pre {
      background: $bg-base;
      border: 1px solid -light;
      border-radius: 4px;
      padding: 12px;
      font-size: 13px;
      white-space: pre-wrap;
      margin: 0;
      max-height: 300px;
      overflow: auto;
    }
  }
}
</style>
