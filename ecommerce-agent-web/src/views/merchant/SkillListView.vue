<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Cpu } from '@element-plus/icons-vue'
import { getAllSkills } from '@/api/skill'

interface SkillDefinitionResponse {
  id: number
  skillCode: string
  skillName: string
  description: string
  category: string
  riskLevel: string
  status: number
  sortOrder: number
}

const router = useRouter()
const skillList = ref<SkillDefinitionResponse[]>([])
const loading = ref(false)
const categoryFilter = ref('')

const categoryOptions = [
  { label: '全部分类', value: '' },
  { label: '商品', value: 'PRODUCT' },
  { label: '客服', value: 'SERVICE' },
  { label: '订单', value: 'ORDER' },
  { label: '营销', value: 'MARKETING' },
  { label: '分析', value: 'ANALYSIS' },
]

const categoryMap: Record<string, { label: string; color: string }> = {
  PRODUCT: { label: '商品', color: '#409eff' },
  SERVICE: { label: '客服', color: '#409eff' },
  ORDER: { label: '订单', color: '#67c23a' },
  MARKETING: { label: '营销', color: '#722ed1' },
  ANALYSIS: { label: '分析', color: '#909399' },
}

const riskLevelMap: Record<string, { label: string; type: 'success' | 'warning' | 'danger' }> = {
  LOW: { label: '低', type: 'success' },
  MEDIUM: { label: '中', type: 'warning' },
  HIGH: { label: '高', type: 'danger' },
}

const filteredSkills = computed(() => {
  if (!categoryFilter.value) return skillList.value
  return skillList.value.filter((s) => s.category === categoryFilter.value)
})

const fetchSkills = async () => {
  loading.value = true
  try {
    const res = await getAllSkills()
    skillList.value = res.data ?? res
  } finally {
    loading.value = false
  }
}

const handleRun = (skillCode: string) => {
  router.push(`/merchant/skills/run/${skillCode}`)
}

const handleViewLogs = (skillCode: string) => {
  router.push({ path: '/merchant/skills/logs', query: { skillCode } })
}

onMounted(() => {
  fetchSkills()
})
</script>

<template>
  <div class="skill-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-icon :size="20" style="color: #409eff; margin-right: 8px"><Cpu /></el-icon>
            <span>AI Skill 中心</span>
          </div>
          <div class="header-right">
            <el-select
              v-model="categoryFilter"
              placeholder="按分类筛选"
              clearable
              style="width: 160px"
            >
              <el-option
                v-for="item in categoryOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </div>
        </div>
      </template>

      <el-table :data="filteredSkills" v-loading="loading" stripe style="width: 100%">
        <el-table-column label="Skill 名称" prop="skillName" min-width="160" />

        <el-table-column label="分类" width="100">
          <template #default="{ row }">
            <el-tag
              :color="categoryMap[row.category]?.color + '18'"
              :style="{ color: categoryMap[row.category]?.color, borderColor: categoryMap[row.category]?.color + '40' }"
              size="small"
            >
              {{ categoryMap[row.category]?.label || row.category }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="说明" prop="description" min-width="240" show-overflow-tooltip />

        <el-table-column label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag :type="riskLevelMap[row.riskLevel]?.type || 'info'" size="small">
              {{ riskLevelMap[row.riskLevel]?.label || row.riskLevel }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleRun(row.skillCode)">
              立即使用
            </el-button>
            <el-button size="small" @click="handleViewLogs(row.skillCode)">
              查看日志
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="table-footer">
        <span class="skill-count">共 {{ filteredSkills.length }} 个 Skill</span>
      </div>
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.skill-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .header-left {
      display: flex;
      align-items: center;
      font-size: 16px;
      font-weight: 500;
      color: $text-primary;
    }
  }

  .table-footer {
    margin-top: 16px;
    padding-top: 16px;
    border-top: 1px solid #e8e8e8;

    .skill-count {
      font-size: 14px;
      color: $text-regular;
    }
  }
}
</style>
