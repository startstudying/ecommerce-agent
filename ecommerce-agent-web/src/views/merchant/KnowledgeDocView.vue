<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Upload, RefreshRight, Delete } from '@element-plus/icons-vue'
import { listDocuments, uploadDocument, deleteDocument, reindexDocument } from '@/api/knowledge'
import type { DocumentItem } from '@/api/knowledge'

const documents = ref<DocumentItem[]>([])
const loading = ref(false)
const uploadLoading = ref(false)
const uploadRef = ref<any>(null)

const statusMap: Record<string, { label: string; type: '' | 'success' | 'warning' | 'danger' | 'info' }> = {
  UPLOADED: { label: '已上传', type: 'info' },
  PARSING: { label: '解析中', type: '' },
  INDEXING: { label: '索引中', type: 'warning' },
  ACTIVE: { label: '可用', type: 'success' },
  FAILED: { label: '失败', type: 'danger' },
  DISABLED: { label: '已禁用', type: 'info' },
  DELETED: { label: '已删除', type: 'info' },
}

const formatFileSize = (size: number): string => {
  if (size < 1024) return `${size} B`
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(2)} KB`
  return `${(size / (1024 * 1024)).toFixed(2)} MB`
}

const loadDocuments = async () => {
  loading.value = true
  try {
    const res: any = await listDocuments()
    documents.value = res.data || []
  } finally {
    loading.value = false
  }
}

const handleUpload = async (options: any) => {
  uploadLoading.value = true
  try {
    const res: any = await uploadDocument(1, options.file)
    if (res.code === 200 || res.code === 0 || res.success === true) {
      ElMessage.success('上传成功')
      loadDocuments()
    }
  } catch (err) {
    // error handled by request interceptor
  } finally {
    uploadLoading.value = false
    if (uploadRef.value) {
      uploadRef.value.clearFiles()
    }
  }
}

const handleReindex = async (doc: DocumentItem) => {
  try {
    await ElMessageBox.confirm(`确定要重新索引文档「${doc.docName}」吗？`, '提示', { type: 'warning' })
    const res: any = await reindexDocument(doc.id)
    if (res.code === 200 || res.code === 0 || res.success === true) {
      ElMessage.success('重新索引已启动')
      loadDocuments()
    }
  } catch {
    // cancelled
  }
}

const handleDelete = async (doc: DocumentItem) => {
  try {
    await ElMessageBox.confirm(`确定要删除文档「${doc.docName}」吗？删除后不可恢复。`, '提示', { type: 'warning' })
    const res: any = await deleteDocument(doc.id)
    if (res.code === 200 || res.code === 0 || res.success === true) {
      ElMessage.success('删除成功')
      loadDocuments()
    }
  } catch {
    // cancelled
  }
}

onMounted(() => {
  loadDocuments()
})
</script>

<template>
  <div class="knowledge-doc-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>知识库文档</span>
          <el-upload
            ref="uploadRef"
            action="#"
            :auto-upload="true"
            :http-request="handleUpload"
            :show-file-list="false"
            accept=".txt,.md"
            :disabled="uploadLoading"
          >
            <el-button type="primary" :loading="uploadLoading" :icon="Upload">
              上传文档
            </el-button>
          </el-upload>
        </div>
      </template>

      <el-table v-loading="loading" :data="documents" style="width: 100%">
        <el-table-column prop="docName" label="文档名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="fileType" label="类型" width="80" />
        <el-table-column label="大小" width="100">
          <template #default="{ row }">
            {{ formatFileSize(row.fileSize) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status]?.type || 'info'" size="small">
              {{ statusMap[row.status]?.label || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="chunkCount" label="分块数" width="90" />
        <el-table-column label="创建时间" width="170">
          <template #default="{ row }">
            {{ new Date(row.createdAt).toLocaleString() }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              :icon="RefreshRight"
              @click="handleReindex(row)"
            >
              重新索引
            </el-button>
            <el-button
              link
              type="danger"
              :icon="Delete"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && documents.length === 0" description="暂无文档" />
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.knowledge-doc-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
