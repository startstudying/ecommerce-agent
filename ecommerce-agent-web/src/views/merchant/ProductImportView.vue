<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { UploadFilled, Download } from '@element-plus/icons-vue'
import { previewImport, confirmImport } from '@/api/product-import'

interface ImportRow {
  rowNumber: number
  productName: string
  categoryName: string
  price: number | null
  stock: number | null
  description: string
  sellingPoints: string
  imageUrl: string
  skuName: string
  errors: string[]
  valid?: boolean
}

interface ImportResult {
  totalRows: number
  validRows: number
  invalidRows: number
  importedCount: number
  rows: ImportRow[]
}

const step = ref(0) // 0=upload, 1=preview, 2=done
const loading = ref(false)
const selectedFile = ref<File | null>(null)
const previewResult = ref<ImportResult | null>(null)
const confirmResult = ref<ImportResult | null>(null)

const validRows = computed(() => previewResult.value?.rows.filter(r => r.errors.length === 0) || [])
const invalidRows = computed(() => previewResult.value?.rows.filter(r => r.errors.length > 0) || [])

const handleFileChange = (file: any) => {
  const raw = file.raw as File
  if (raw.size > 5 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过 5MB')
    return
  }
  selectedFile.value = raw
}

const handlePreview = async () => {
  if (!selectedFile.value) {
    ElMessage.warning('请先选择 CSV 文件')
    return
  }
  loading.value = true
  try {
    const res: any = await previewImport(selectedFile.value)
    previewResult.value = res.data
    step.value = 1
  } catch {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}

const handleConfirm = async () => {
  if (!previewResult.value) return
  const toImport = previewResult.value.rows.filter(r => r.errors.length === 0)
  if (toImport.length === 0) {
    ElMessage.warning('没有可导入的数据')
    return
  }
  loading.value = true
  try {
    const res: any = await confirmImport(toImport)
    confirmResult.value = res.data
    step.value = 2
    ElMessage.success(`成功导入 ${res.data.importedCount} 条商品`)
  } catch {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  step.value = 0
  selectedFile.value = null
  previewResult.value = null
  confirmResult.value = null
}

const downloadErrorReport = () => {
  if (!previewResult.value) return
  const errorRows = previewResult.value.rows.filter(r => r.errors.length > 0)
  if (errorRows.length === 0) {
    ElMessage.warning('没有错误数据')
    return
  }
  const header = '行号,商品名称,价格,库存,错误信息'
  const csvRows = errorRows.map(r => {
    const errors = r.errors.join('; ')
    return `${r.rowNumber},"${(r.productName || '').replace(/"/g, '""')}",${r.price ?? ''},${r.stock ?? ''},"${errors.replace(/"/g, '""')}"`
  })
  const bom = '\uFEFF'
  const blob = new Blob([bom + header + '\n' + csvRows.join('\n') + '\n'], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = 'import_errors.csv'
  a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('错误报告已下载')
}

const downloadTemplate = () => {
  const header = 'productName,categoryName,price,stock,description,sellingPoints,imageUrl,skuName'
  const example = '示例商品,数码配件,99.90,100,这是一段商品描述,核心卖点1;核心卖点2,https://example.com/img.jpg,默认规格'
  const blob = new Blob([header + '\n' + example + '\n'], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = 'product-import-template.csv'
  a.click()
  URL.revokeObjectURL(url)
}
</script>

<template>
  <div class="product-import">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>商品 CSV 导入</span>
          <el-button :icon="Download" @click="downloadTemplate">下载模板</el-button>
        </div>
      </template>

      <!-- Step 0: Upload -->
      <div v-if="step === 0" class="upload-section">
        <el-upload
          drag
          accept=".csv"
          :auto-upload="false"
          :limit="1"
          :on-change="handleFileChange"
        >
          <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
          <div class="el-upload__text">将 CSV 文件拖到此处，或<em>点击上传</em></div>
          <template #tip>
            <div class="el-upload__tip">仅支持 .csv 文件，最大 5MB，最多 1000 行</div>
          </template>
        </el-upload>
        <div style="margin-top: 16px; text-align: center">
          <el-button type="primary" :loading="loading" @click="handlePreview">
            解析预览
          </el-button>
        </div>
      </div>

      <!-- Step 1: Preview -->
      <div v-if="step === 1 && previewResult">
        <el-descriptions :column="3" border style="margin-bottom: 16px">
          <el-descriptions-item label="总行数">{{ previewResult.totalRows }}</el-descriptions-item>
          <el-descriptions-item label="校验通过">
            <el-tag type="success">{{ previewResult.validRows }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="校验失败">
            <el-tag type="danger">{{ previewResult.invalidRows }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <el-table :data="previewResult.rows" border max-height="480" style="width: 100%">
          <el-table-column prop="rowNumber" label="#" width="50" />
          <el-table-column prop="productName" label="商品名称" min-width="140" />
          <el-table-column prop="categoryName" label="分类" width="100" />
          <el-table-column prop="price" label="价格" width="80" />
          <el-table-column prop="stock" label="库存" width="70" />
          <el-table-column prop="description" label="描述" min-width="140" show-overflow-tooltip />
          <el-table-column prop="sellingPoints" label="卖点" min-width="120" show-overflow-tooltip />
          <el-table-column prop="skuName" label="SKU" width="90" />
          <el-table-column label="校验结果" width="180">
            <template #default="{ row }">
              <div v-if="row.errors.length === 0">
                <el-tag type="success" size="small">通过</el-tag>
              </div>
              <div v-else>
                <el-tag v-for="(err, i) in row.errors" :key="i" type="danger" size="small" style="margin: 2px">
                  {{ err }}
                </el-tag>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div style="margin-top: 16px; text-align: center">
          <el-button @click="handleReset">重新上传</el-button>
          <el-button
            v-if="invalidRows.length > 0"
            type="warning"
            :icon="Download"
            @click="downloadErrorReport"
          >
            下载错误报告 ({{ invalidRows.length }} 条)
          </el-button>
          <el-button
            type="primary"
            :loading="loading"
            :disabled="validRows.length === 0"
            @click="handleConfirm"
          >
            确认导入 ({{ validRows.length }} 条)
          </el-button>
        </div>
      </div>

      <!-- Step 2: Done -->
      <div v-if="step === 2 && confirmResult" class="done-section">
        <el-result icon="success" title="导入完成">
          <template #sub-title>
            <p>共 {{ confirmResult.totalRows }} 行，成功导入 {{ confirmResult.importedCount }} 条商品</p>
            <p v-if="confirmResult.invalidRows > 0" style="color: #f56c6c">
              {{ confirmResult.invalidRows }} 行校验失败未导入
            </p>
          </template>
          <template #extra>
            <el-button type="primary" @click="handleReset">继续导入</el-button>
          </template>
        </el-result>
      </div>
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.product-import {
  max-width: 1200px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.upload-section {
  max-width: 500px;
  margin: 0 auto;
  padding: 24px 0;
}

.done-section {
  padding: 40px 0;
}
</style>
