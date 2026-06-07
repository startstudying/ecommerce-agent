<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { DataLine, Plus, View, Search } from '@element-plus/icons-vue'
import { getEvalDatasets, createEvalDataset, getEvalDatasetDetail, addEvalSample } from '@/api/eval'

interface EvalDataset {
  id: number
  code: string
  name: string
  description: string
  sampleCount: number
  createdAt: string
}

interface EvalSample {
  id: number
  input: string
  expectedOutput: string
  expectedIntent: string
  expectedTool: string
  expectedAnswerKeywords: string
  tags: string
}

const datasetList = ref<EvalDataset[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const sampleDrawerVisible = ref(false)
const formRef = ref()
const form = ref<Partial<EvalDataset>>({})
const formRules = {
  code: [{ required: true, message: '请输入数据集编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入数据集名称', trigger: 'blur' }],
}

const currentDataset = ref<EvalDataset | null>(null)
const sampleList = ref<EvalSample[]>([])
const sampleLoading = ref(false)
const sampleForm = ref({
  input: '',
  expectedOutput: '',
  expectedIntent: '',
  expectedTool: '',
  expectedDocIds: '',
  expectedAnswerKeywords: '',
  tags: '',
})
const sampleDialogVisible = ref(false)

const searchKeyword = ref('')

const filteredDatasets = computed(() => {
  const kw = searchKeyword.value.trim().toLowerCase()
  if (!kw) return datasetList.value
  return datasetList.value.filter(d =>
    d.code.toLowerCase().includes(kw) ||
    d.name.toLowerCase().includes(kw) ||
    (d.description ?? '').toLowerCase().includes(kw)
  )
})

const fetchDatasets = async () => {
  loading.value = true
  try {
    const res = await getEvalDatasets()
    datasetList.value = res.data ?? res
  } catch { /* handled by interceptor */ } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  form.value = {}
  dialogVisible.value = true
}

const handleSave = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    await createEvalDataset(form.value as Record<string, unknown>)
    ElMessage.success('创建成功')
    dialogVisible.value = false
    fetchDatasets()
  } catch { /* handled by interceptor */ }
}

const openSamples = async (row: EvalDataset) => {
  currentDataset.value = row
  sampleDrawerVisible.value = true
  sampleLoading.value = true
  try {
    const res = await getEvalDatasetDetail(row.code)
    const detail = res.data ?? res
    sampleList.value = detail.samples ?? []
  } catch { /* handled by interceptor */ } finally {
    sampleLoading.value = false
  }
}

const handleAddSample = () => {
  sampleForm.value = {
    input: '',
    expectedOutput: '',
    expectedIntent: '',
    expectedTool: '',
    expectedDocIds: '',
    expectedAnswerKeywords: '',
    tags: '',
  }
  sampleDialogVisible.value = true
}

const handleSaveSample = async () => {
  if (!currentDataset.value) return
  try {
    await addEvalSample(currentDataset.value.code, sampleForm.value)
    ElMessage.success('样本添加成功')
    sampleDialogVisible.value = false
    // 重新加载样本
    const res = await getEvalDatasetDetail(currentDataset.value.code)
    const detail = res.data ?? res
    sampleList.value = detail.samples ?? []
    fetchDatasets()
  } catch { /* handled by interceptor */ }
}

onMounted(() => {
  fetchDatasets()
})
</script>

<template>
  <div class="eval-dataset-page">
    <div class="page-header">
      <h2>
        <el-icon><DataLine /></el-icon>
        评估数据集
      </h2>
      <p class="subtitle">管理评估数据集与测试样本</p>
    </div>

    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>数据集列表</span>
          <el-button type="primary" :icon="Plus" @click="handleAdd">创建数据集</el-button>
        </div>
      </template>
      <el-input v-model="searchKeyword" :prefix-icon="Search" placeholder="搜索数据集..." clearable style="margin-bottom: 16px;" />
      <el-table :data="filteredDatasets" v-loading="loading" stripe>
        <template #empty>
          <el-empty description="暂无测试集" />
        </template>
        <el-table-column prop="code" label="数据集编码" min-width="140" />
        <el-table-column prop="name" label="数据集名称" min-width="140" />
        <el-table-column prop="description" label="说明" min-width="200" show-overflow-tooltip />
        <el-table-column prop="sampleCount" label="样本数" width="100" />
        <el-table-column prop="createdAt" label="创建时间" width="170" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="openSamples(row)">
              <el-icon><View /></el-icon> 样本
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 创建数据集对话框 -->
    <el-dialog v-model="dialogVisible" title="创建数据集" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="数据集编码" prop="code">
          <el-input v-model="form.code" placeholder="如 product_qa_v1" />
        </el-form-item>
        <el-form-item label="数据集名称" prop="name">
          <el-input v-model="form.name" placeholder="如 商品问答 V1" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="数据集说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">创建</el-button>
      </template>
    </el-dialog>

    <!-- 样本管理抽屉 -->
    <el-drawer v-model="sampleDrawerVisible" :title="`样本管理 - ${currentDataset?.name || ''}`" size="700px" destroy-on-close>
      <div v-loading="sampleLoading">
        <div style="margin-bottom: 16px; display: flex; justify-content: flex-end;">
          <el-button type="primary" :icon="Plus" @click="handleAddSample">添加样本</el-button>
        </div>
        <el-table :data="sampleList" stripe size="small">
          <el-table-column type="index" label="#" width="50" />
          <el-table-column prop="input" label="输入" min-width="160" show-overflow-tooltip />
          <el-table-column prop="expectedOutput" label="期望输出" min-width="160" show-overflow-tooltip />
          <el-table-column prop="expectedIntent" label="期望意图" min-width="100" show-overflow-tooltip />
          <el-table-column prop="expectedTool" label="期望工具" min-width="100" show-overflow-tooltip />
          <el-table-column prop="expectedAnswerKeywords" label="期望关键词" min-width="120" show-overflow-tooltip />
          <el-table-column prop="tags" label="标签" width="120" />
        </el-table>
      </div>
    </el-drawer>

    <!-- 添加样本对话框 -->
    <el-dialog v-model="sampleDialogVisible" title="添加样本" width="620px" destroy-on-close>
      <el-form :model="sampleForm" label-width="100px">
        <el-form-item label="输入">
          <el-input v-model="sampleForm.input" type="textarea" :rows="3" placeholder="测试输入" />
        </el-form-item>
        <el-form-item label="期望输出">
          <el-input v-model="sampleForm.expectedOutput" type="textarea" :rows="3" placeholder="期望的输出结果" />
        </el-form-item>
        <el-form-item label="期望意图">
          <el-input v-model="sampleForm.expectedIntent" placeholder="可选，如 product_query" />
        </el-form-item>
        <el-form-item label="期望工具">
          <el-input v-model="sampleForm.expectedTool" placeholder="可选，如 product-query" />
        </el-form-item>
        <el-form-item label="期望文档ID">
          <el-input v-model="sampleForm.expectedDocIds" placeholder="可选，逗号分隔文档ID" />
        </el-form-item>
        <el-form-item label="期望关键词">
          <el-input v-model="sampleForm.expectedAnswerKeywords" placeholder="可选，逗号分隔关键词" />
        </el-form-item>
        <el-form-item label="标签">
          <el-input v-model="sampleForm.tags" placeholder="可选，逗号分隔" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sampleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveSample">添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.eval-dataset-page {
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
}
</style>
