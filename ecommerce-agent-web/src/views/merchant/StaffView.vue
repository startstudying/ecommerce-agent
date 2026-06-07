<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { User, UserFilled, Avatar } from '@element-plus/icons-vue'
import { getStaffList } from '@/api/merchant'
import type { StaffMember } from '@/api/merchant'

const staffList = ref<StaffMember[]>([])
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    const res = await getStaffList()
    staffList.value = res.data
  } finally {
    loading.value = false
  }
})

const roleMap: Record<string, { label: string; type: 'danger' | 'warning' | 'info' }> = {
  OWNER: { label: '店主', type: 'danger' },
  ADMIN: { label: '管理员', type: 'warning' },
  STAFF: { label: '员工', type: 'info' },
}

const statusMap: Record<string, { label: string; type: 'success' | 'info' }> = {
  active: { label: '在职', type: 'success' },
  inactive: { label: '已停用', type: 'info' },
}

const formatDate = (dateStr: string) => {
  return new Date(dateStr).toLocaleDateString()
}
</script>

<template>
  <div class="staff-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>员工管理</span>
          <el-button type="primary">添加员工</el-button>
        </div>
      </template>

      <el-table :data="staffList" v-loading="loading" stripe style="width: 100%">
        <el-table-column label="员工" min-width="200">
          <template #default="{ row }">
            <div class="staff-info">
              <el-avatar :size="40" :icon="Avatar" />
              <div class="staff-meta">
                <div class="staff-name">{{ row.name }}</div>
                <div class="staff-email">{{ row.email }}</div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="角色" width="120">
          <template #default="{ row }">
            <el-tag :type="roleMap[row.role]?.type || 'info'" size="small">
              {{ roleMap[row.role]?.label || row.role }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status]?.type || 'info'" size="small">
              {{ statusMap[row.status]?.label || row.status }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="加入时间" width="140">
          <template #default="{ row }">
            {{ formatDate(row.joinedAt) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small">编辑</el-button>
            <el-button link type="primary" size="small">权限</el-button>
            <el-button
              v-if="row.role !== 'OWNER'"
              link
              :type="row.status === 'active' ? 'danger' : 'success'"
              size="small"
            >
              {{ row.status === 'active' ? '停用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="table-footer">
        <span class="staff-count">共 {{ staffList.length }} 名员工</span>
      </div>
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.staff-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .staff-info {
    display: flex;
    align-items: center;
    gap: 12px;

    .staff-meta {
      .staff-name {
        font-size: 14px;
        font-weight: 500;
        color: $text-primary;
      }

      .staff-email {
        font-size: 12px;
        color: $text-secondary;
        margin-top: 2px;
      }
    }
  }

  .table-footer {
    margin-top: 16px;
    padding-top: 16px;
    border-top: 1px solid #e8e8e8;

    .staff-count {
      font-size: 14px;
      color: $text-regular;
    }
  }
}
</style>
