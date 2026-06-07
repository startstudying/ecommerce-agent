<script setup lang="ts">
import { ref } from 'vue'
import { Check, Star } from '@element-plus/icons-vue'

// 套餐列表
const plans = ref([
  {
    id: 1,
    code: 'BASIC',
    name: '基础版',
    description: '适合初创电商店铺',
    priceMonthly: 99,
    priceYearly: 999,
    maxAgentChats: 1000,
    maxTokens: 1000000,
    maxShops: 1,
    maxStaff: 3,
    maxProducts: 100,
    features: [
      '每月 1000 次 Agent 对话',
      '基础商品推荐',
      '订单查询',
      '基础数据分析',
      '邮件支持',
    ],
    recommended: false,
  },
  {
    id: 2,
    code: 'PROFESSIONAL',
    name: '专业版',
    description: '适合成长期电商',
    priceMonthly: 299,
    priceYearly: 2999,
    maxAgentChats: 10000,
    maxTokens: 10000000,
    maxShops: 3,
    maxStaff: 10,
    maxProducts: 1000,
    features: [
      '每月 10000 次 Agent 对话',
      '自动创建订单草稿',
      '售后处理',
      '高级数据分析',
      '人工客服接管',
      '标准客服支持',
    ],
    recommended: true,
  },
  {
    id: 3,
    code: 'ENTERPRISE',
    name: '企业版',
    description: '适合大型电商企业',
    priceMonthly: 999,
    priceYearly: 9999,
    maxAgentChats: 100000,
    maxTokens: 100000000,
    maxShops: 10,
    maxStaff: 50,
    maxProducts: 10000,
    features: [
      '无限 Agent 对话',
      '多店铺管理',
      '私有部署选项',
      '自定义模型',
      '高级风控',
      '专属客服',
      'SLA保障',
    ],
    recommended: false,
  },
])

const billingCycle = ref('monthly')
const currentPlan = ref('PROFESSIONAL')
const currentPlanExpire = ref('2024-12-31')

// 用量统计
const usageStats = ref({
  agentChatsUsed: 680,
  agentChatsLimit: 10000,
  tokensUsed: 1250000,
  tokensLimit: 10000000,
  productsUsed: 24,
  productsLimit: 1000,
  storageUsed: 2.5,
  storageLimit: 100,
})

const formatNumber = (num: number) => {
  if (num >= 1000000) return (num / 1000000).toFixed(0) + 'M'
  if (num >= 1000) return (num / 1000).toFixed(0) + 'K'
  return num.toString()
}

const getPercentage = (used: number, limit: number) => {
  return Math.min(100, Math.round((used / limit) * 100))
}
</script>

<template>
  <div class="billing-page">
    <!-- 当前套餐信息 -->
    <el-card class="current-plan">
      <div class="plan-header">
        <div>
          <h2>当前套餐: {{ currentPlan === 'BASIC' ? '基础版' : currentPlan === 'PROFESSIONAL' ? '专业版' : '企业版' }}</h2>
          <p class="expire-text">到期时间: {{ currentPlanExpire }}</p>
        </div>
        <el-button type="primary" size="large">续费/升级</el-button>
      </div>

      <div class="usage-overview">
        <div class="usage-item">
          <div class="usage-header">
            <span>Agent 对话</span>
            <span>{{ usageStats.agentChatsUsed }} / {{ formatNumber(usageStats.agentChatsLimit) }}</span>
          </div>
          <el-progress :percentage="getPercentage(usageStats.agentChatsUsed, usageStats.agentChatsLimit)" :stroke-width="8" />
        </div>
        <div class="usage-item">
          <div class="usage-header">
            <span>Token 消耗</span>
            <span>{{ formatNumber(usageStats.tokensUsed) }} / {{ formatNumber(usageStats.tokensLimit) }}</span>
          </div>
          <el-progress :percentage="getPercentage(usageStats.tokensUsed, usageStats.tokensLimit)" :stroke-width="8" status="success" />
        </div>
        <div class="usage-item">
          <div class="usage-header">
            <span>商品数量</span>
            <span>{{ usageStats.productsUsed }} / {{ usageStats.productsLimit }}</span>
          </div>
          <el-progress :percentage="getPercentage(usageStats.productsUsed, usageStats.productsLimit)" :stroke-width="8" status="warning" />
        </div>
        <div class="usage-item">
          <div class="usage-header">
            <span>存储空间</span>
            <span>{{ usageStats.storageUsed }}GB / {{ usageStats.storageLimit }}GB</span>
          </div>
          <el-progress :percentage="getPercentage(usageStats.storageUsed, usageStats.storageLimit)" :stroke-width="8" />
        </div>
      </div>
    </el-card>

    <!-- 套餐选择 -->
    <div class="pricing-section">
      <div class="pricing-header">
        <h2>选择适合您的套餐</h2>
        <el-radio-group v-model="billingCycle" size="large">
          <el-radio-button label="monthly">月付</el-radio-button>
          <el-radio-button label="yearly">
            年付
            <el-tag type="success" size="small" class="discount-tag">省2个月</el-tag>
          </el-radio-button>
        </el-radio-group>
      </div>

      <div class="plans-grid">
        <el-card
          v-for="plan in plans"
          :key="plan.id"
          class="plan-card"
          :class="{ recommended: plan.recommended, current: plan.code === currentPlan }"
        >
          <div v-if="plan.recommended" class="recommend-badge">
            <el-icon><Star /></el-icon> 推荐
          </div>
          <div v-if="plan.code === currentPlan" class="current-badge">当前套餐</div>

          <div class="plan-header">
            <h3>{{ plan.name }}</h3>
            <p class="description">{{ plan.description }}</p>
          </div>

          <div class="price">
            <span class="currency">¥</span>
            <span class="amount">{{ billingCycle === 'monthly' ? plan.priceMonthly : plan.priceYearly }}</span>
            <span class="period">/ {{ billingCycle === 'monthly' ? '月' : '年' }}</span>
          </div>

          <div class="limits">
            <div class="limit-item">
              <span class="label">Agent 对话</span>
              <span class="value">{{ formatNumber(plan.maxAgentChats) }}/月</span>
            </div>
            <div class="limit-item">
              <span class="label">Token 额度</span>
              <span class="value">{{ formatNumber(plan.maxTokens) }}/月</span>
            </div>
            <div class="limit-item">
              <span class="label">店铺数量</span>
              <span class="value">{{ plan.maxShops }} 个</span>
            </div>
            <div class="limit-item">
              <span class="label">员工账号</span>
              <span class="value">{{ plan.maxStaff }} 人</span>
            </div>
            <div class="limit-item">
              <span class="label">商品数量</span>
              <span class="value">{{ plan.maxProducts }} 个</span>
            </div>
          </div>

          <div class="features">
            <div v-for="feature in plan.features" :key="feature" class="feature-item">
              <el-icon class="check-icon"><Check /></el-icon>
              <span>{{ feature }}</span>
            </div>
          </div>

          <el-button
            type="primary"
            size="large"
            class="subscribe-btn"
            :plain="plan.code === currentPlan"
            :disabled="plan.code === currentPlan"
          >
            {{ plan.code === currentPlan ? '当前套餐' : '立即订阅' }}
          </el-button>
        </el-card>
      </div>
    </div>

    <!-- API 用量说明 -->
    <el-card class="api-usage-info">
      <template #header>
        <span>用量说明</span>
      </template>
      <div class="info-list">
        <div class="info-item">
          <h4>Agent 对话次数</h4>
          <p>每次用户与 Agent 的交互计为一次对话。系统会根据套餐额度进行限制，超出后可以选择升级套餐或等待下月重置。</p>
        </div>
        <div class="info-item">
          <h4>Token 消耗</h4>
          <p>调用 AI 模型产生的 Token 消耗。包括输入（prompt）和输出（completion）Token。不同模型的 Token 单价不同。</p>
        </div>
        <div class="info-item">
          <h4>存储空间</h4>
          <p>商品图片、用户上传的文件等占用的存储空间。超出后可能会导致新图片上传失败。</p>
        </div>
      </div>
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.billing-page {
  .current-plan {
    margin-bottom: 24px;

    .plan-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 24px;

      h2 {
        margin: 0 0 8px;
        font-size: 20px;
      }

      .expire-text {
        margin: 0;
        color: $text-secondary;
        font-size: 14px;
      }
    }

    .usage-overview {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 24px;

      .usage-item {
        .usage-header {
          display: flex;
          justify-content: space-between;
          margin-bottom: 8px;
          font-size: 14px;
          color: $text-regular;
        }
      }
    }
  }

  .pricing-section {
    margin-bottom: 24px;

    .pricing-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 24px;

      h2 {
        margin: 0;
        font-size: 20px;
      }

      .discount-tag {
        margin-left: 8px;
      }
    }

    .plans-grid {
      display: grid;
      grid-template-columns: repeat(3, 1fr);
      gap: 24px;

      .plan-card {
        position: relative;

        &.recommended {
          border-color: $primary-color;
          box-shadow: 0 4px 12px rgba(22, 119, 255, 0.15);
        }

        &.current {
          background: #f6ffed;
        }

        .recommend-badge {
          position: absolute;
          top: 0;
          right: 20px;
          background: $primary-color;
          color: #fff;
          padding: 4px 12px;
          border-radius: 0 0 8px 8px;
          font-size: 12px;
          display: flex;
          align-items: center;
          gap: 4px;
        }

        .current-badge {
          position: absolute;
          top: 12px;
          right: 12px;
          background: #52c41a;
          color: #fff;
          padding: 2px 8px;
          border-radius: 4px;
          font-size: 12px;
        }

        .plan-header {
          text-align: center;
          margin-bottom: 20px;

          h3 {
            margin: 0 0 8px;
            font-size: 18px;
          }

          .description {
            margin: 0;
            color: $text-secondary;
            font-size: 14px;
          }
        }

        .price {
          text-align: center;
          margin-bottom: 24px;

          .currency {
            font-size: 20px;
            color: $text-primary;
          }

          .amount {
            font-size: 36px;
            font-weight: 600;
            color: $text-primary;
          }

          .period {
            color: $text-secondary;
          }
        }

        .limits {
          margin-bottom: 20px;
          padding: 16px;
          background: $bg-base;
          border-radius: 8px;

          .limit-item {
            display: flex;
            justify-content: space-between;
            padding: 8px 0;
            border-bottom: 1px dashed #e0e0e0;

            &:last-child {
              border-bottom: none;
            }

            .label {
              color: $text-regular;
              font-size: 14px;
            }

            .value {
              font-weight: 500;
              font-size: 14px;
            }
          }
        }

        .features {
          margin-bottom: 24px;

          .feature-item {
            display: flex;
            align-items: center;
            gap: 8px;
            padding: 6px 0;
            font-size: 14px;

            .check-icon {
              color: #52c41a;
            }
          }
        }

        .subscribe-btn {
          width: 100%;
        }
      }
    }
  }

  .api-usage-info {
    .info-list {
      display: grid;
      gap: 20px;

      .info-item {
        h4 {
          margin: 0 0 8px;
          font-size: 16px;
        }

        p {
          margin: 0;
          color: $text-regular;
          font-size: 14px;
          line-height: 1.6;
        }
      }
    }
  }
}

@media (max-width: 1200px) {
  .billing-page {
    .current-plan .usage-overview {
      grid-template-columns: repeat(2, 1fr);
    }

    .pricing-section .plans-grid {
      grid-template-columns: 1fr;
    }
  }
}
</style>
