<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Shop, Link, Calendar, Check, CircleCheck } from '@element-plus/icons-vue'
import { getShopList } from '@/api/merchant'
import type { Shop as ShopType } from '@/api/merchant'

const shop = ref<ShopType | null>(null)
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    const res = await getShopList()
    shop.value = res.data[0] || null
  } finally {
    loading.value = false
  }
})

const statusMap: Record<string, { label: string; type: 'success' | 'info' | 'danger' }> = {
  active: { label: '营业中', type: 'success' },
  inactive: { label: '已停业', type: 'info' },
  suspended: { label: '已冻结', type: 'danger' },
}
</script>

<template>
  <div class="shop-page">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>店铺信息</span>
          <el-button type="primary" @click="$router.push('/merchant/shop-config')">
            编辑配置
          </el-button>
        </div>
      </template>

      <div v-if="shop" class="shop-content">
        <!-- 店铺基本信息 -->
        <div class="shop-header">
          <div class="shop-logo">
            <el-avatar v-if="shop.logo" :size="80" :src="shop.logo" />
            <el-avatar v-else :size="80" :icon="Shop" />
          </div>
          <div class="shop-meta">
            <h2 class="shop-name">{{ shop.name }}</h2>
            <div class="shop-tags">
              <el-tag :type="statusMap[shop.status]?.type || 'info'" size="small">
                {{ statusMap[shop.status]?.label || shop.status }}
              </el-tag>
              <el-tag type="info" size="small">{{ shop.code }}</el-tag>
            </div>
            <p v-if="shop.description" class="shop-desc">{{ shop.description }}</p>
          </div>
        </div>

        <el-divider />

        <!-- 详细信息 -->
        <div class="detail-grid">
          <div class="detail-item">
            <div class="detail-icon">
              <el-icon><Link /></el-icon>
            </div>
            <div class="detail-info">
              <div class="detail-label">店铺编码</div>
              <div class="detail-value">{{ shop.code }}</div>
            </div>
          </div>

          <div class="detail-item">
            <div class="detail-icon">
              <el-icon><Calendar /></el-icon>
            </div>
            <div class="detail-info">
              <div class="detail-label">创建时间</div>
              <div class="detail-value">{{ new Date(shop.createdAt).toLocaleDateString() }}</div>
            </div>
          </div>

          <div class="detail-item">
            <div class="detail-icon">
              <el-icon><Check /></el-icon>
            </div>
            <div class="detail-info">
              <div class="detail-label">店铺状态</div>
              <div class="detail-value">
                <el-tag :type="statusMap[shop.status]?.type || 'info'" size="small">
                  {{ statusMap[shop.status]?.label || shop.status }}
                </el-tag>
              </div>
            </div>
          </div>

          <div class="detail-item">
            <div class="detail-icon">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="detail-info">
              <div class="detail-label">认证状态</div>
              <div class="detail-value">
                <el-tag type="success" size="small">已认证</el-tag>
              </div>
            </div>
          </div>
        </div>
      </div>

      <el-empty v-else description="暂无店铺信息" />
    </el-card>

    <!-- 快捷配置 -->
    <el-card class="config-summary" v-if="shop">
      <template #header>
        <span>配置摘要</span>
      </template>
      <div class="config-list">
        <div class="config-item">
          <span class="config-label">Agent 服务</span>
          <el-tag type="success" size="small">已启用</el-tag>
        </div>
        <div class="config-item">
          <span class="config-label">自动推荐</span>
          <el-tag type="success" size="small">已开启</el-tag>
        </div>
        <div class="config-item">
          <span class="config-label">售后处理</span>
          <el-tag type="success" size="small">已启用</el-tag>
        </div>
        <div class="config-item">
          <span class="config-label">人工客服</span>
          <el-tag type="success" size="small">已启用</el-tag>
        </div>
      </div>
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.shop-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .shop-content {
    .shop-header {
      display: flex;
      align-items: center;
      gap: 24px;
      padding: 8px 0;

      .shop-meta {
        .shop-name {
          margin: 0 0 8px;
          font-size: 20px;
          font-weight: 600;
          color: $text-primary;
        }

        .shop-tags {
          display: flex;
          gap: 8px;
          margin-bottom: 8px;
        }

        .shop-desc {
          margin: 0;
          font-size: 14px;
          color: $text-regular;
        }
      }
    }

    .detail-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 24px;
      padding: 8px 0;

      .detail-item {
        display: flex;
        align-items: center;
        gap: 12px;

        .detail-icon {
          width: 40px;
          height: 40px;
          border-radius: 10px;
          background: #e6f4ff;
          color: $primary-color;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 18px;
        }

        .detail-info {
          .detail-label {
            font-size: 12px;
            color: $text-secondary;
            margin-bottom: 4px;
          }

          .detail-value {
            font-size: 14px;
            font-weight: 500;
            color: $text-primary;
          }
        }
      }
    }
  }

  .config-summary {
    margin-top: 24px;

    .config-list {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 16px;

      .config-item {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 12px 16px;
        background: $bg-base;
        border-radius: 8px;

        .config-label {
          font-size: 14px;
          color: $text-regular;
        }
      }
    }
  }
}

@media (max-width: 1200px) {
  .shop-page {
    .shop-content .detail-grid {
      grid-template-columns: repeat(2, 1fr);
    }

    .config-summary .config-list {
      grid-template-columns: repeat(2, 1fr);
    }
  }
}
</style>
