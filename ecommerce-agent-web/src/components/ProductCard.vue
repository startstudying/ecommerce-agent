<script setup lang="ts">
import { computed } from 'vue'
import { Star, ShoppingCart, Document, ArrowRight, Search } from '@element-plus/icons-vue'
import type { Product } from '@/types'

const props = defineProps<{
  product: Product | Product[]
}>()

const emit = defineEmits<{
  click: [product: Product]
  addToCart: [product: Product]
  createOrder: [product: Product]
}>()

// 如果是数组，取第一个产品
const singleProduct = computed(() => {
  return Array.isArray(props.product) ? props.product[0] : props.product
})

</script>

<template>
  <div class="product-recommendation">
    <div class="recommendation-header">
      <span class="assistant-answer">好的！已为你筛选 300 元以内高性价比键盘，综合销量、评价和性能，推荐以下 3 款：</span>
    </div>

    <div class="product-cards-row">
      <div
        v-for="p in Array.isArray(product) ? product : [product]"
        :key="p.id"
        class="product-card"
        @click="emit('click', p)"
      >
        <div class="product-image">
          <img :src="p.mainImage || p.images?.[0] || '/placeholder.png'" :alt="p.name" />
        </div>

        <div class="product-info">
          <h4 class="product-name">{{ p.name }}</h4>
          <p class="product-subtitle">{{ p.description || '机械键盘' }}</p>

          <div class="product-tags">
            <span class="tag category">{{ p.categoryName || '机械键盘' }}</span>
            <span class="tag stock">有货</span>
          </div>

          <div class="product-price-row">
            <span class="current-price">¥{{ p.price }}</span>
            <span v-if="p.originalPrice" class="original-price">¥{{ p.originalPrice }}</span>
          </div>

          <div class="product-rating">
            <span class="rating-stars">
              <template v-for="i in 5" :key="i">
                <el-icon v-if="i <= Math.floor(p.rating || 4.5)"><Star /></el-icon>
                <el-icon v-else class="empty"><Star /></el-icon>
              </template>
            </span>
            <span class="rating-score">{{ p.rating || '4.8' }}</span>
            <span class="rating-count">{{ (p.sales || 21000) > 10000 ? `${Math.floor((p.sales || 21000)/1000)/10}万+` : p.sales }} 评价</span>
          </div>

          <el-button type="primary" class="detail-btn">查看详情</el-button>

          <div class="product-actions">
            <el-button class="action-btn" @click.stop="emit('addToCart', p)">
              <el-icon><ShoppingCart /></el-icon>
              加入购物车
            </el-button>
            <el-button class="action-btn" @click.stop="emit('createOrder', p)">
              <el-icon><Document /></el-icon>
              生成订单
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <div class="follow-up-hint">
      <span>如果需要更安静的办公键盘，或者无线连接的款式，也可以告诉我你的偏好哦~</span>
    </div>

    <div class="user-follow-up">
      <div class="user-message">
        <span>预算 300 元以内，要无线连接，静音一点</span>
      </div>
    </div>

    <div class="thinking-flow">
      <div class="flow-item completed">
        <div class="flow-icon"><el-icon><ShoppingCart /></el-icon></div>
        <div class="flow-text">
          <div class="flow-title">正在分析需求</div>
          <div class="flow-status">已完成</div>
        </div>
      </div>
      <div class="flow-arrow">
        <el-icon><ArrowRight /></el-icon>
      </div>
      <div class="flow-item completed">
        <div class="flow-icon green"><el-icon><Search /></el-icon></div>
        <div class="flow-text">
          <div class="flow-title">正在查询商品</div>
          <div class="flow-status">已完成</div>
        </div>
      </div>
      <div class="flow-arrow">
        <el-icon><ArrowRight /></el-icon>
      </div>
      <div class="flow-item active">
        <div class="flow-icon purple"><el-icon><Document /></el-icon></div>
        <div class="flow-text">
          <div class="flow-title">正在生成推荐结果</div>
          <div class="flow-status">进行中</div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.product-recommendation {
  width: 100%;
}

.recommendation-header {
  margin-bottom: 16px;

  .assistant-answer {
    font-size: 14px;
    color: $text-primary;
    line-height: 1.6;
  }
}

.product-cards-row {
  display: flex;
  gap: 16px;
  overflow-x: auto;
  padding-bottom: 8px;
}

.product-card {
  flex: 0 0 280px;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
  cursor: pointer;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  }
}

.product-image {
  width: 100%;
  height: 180px;
  background: #f5f5f5;
  overflow: hidden;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.product-info {
  padding: 16px;
}

.product-name {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0 0 4px;
  line-height: 1.4;
}

.product-subtitle {
  font-size: 13px;
  color: $text-regular;
  margin: 0 0 12px;
}

.product-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;

  .tag {
    padding: 4px 10px;
    border-radius: 4px;
    font-size: 12px;

    &.category {
      background: #e6f4ff;
      color: $primary-color;
    }

    &.stock {
      background: #f6ffed;
      color: #52c41a;
    }
  }
}

.product-price-row {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 12px;

  .current-price {
    font-size: 20px;
    font-weight: 600;
    color: #ff4d4f;
  }

  .original-price {
    font-size: 13px;
    color: $text-secondary;
    text-decoration: line-through;
  }
}

.product-rating {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;

  .rating-stars {
    display: flex;
    gap: 2px;
    color: #faad14;

    .empty {
      color: #e8e8e8;
    }
  }

  .rating-score {
    font-size: 13px;
    font-weight: 500;
    color: #ff4d4f;
  }

  .rating-count {
    font-size: 12px;
    color: $text-secondary;
  }
}

.detail-btn {
  width: 100%;
  margin-bottom: 12px;
  border-radius: 6px;
}

.product-actions {
  display: flex;
  gap: 8px;

  .action-btn {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 4px;
    font-size: 12px;

    .el-icon {
      font-size: 14px;
    }
  }
}

.follow-up-hint {
  margin-top: 16px;
  padding: 12px 16px;
  background: #f6ffed;
  border-radius: 8px;
  font-size: 13px;
  color: #52c41a;
}

.user-follow-up {
  margin-top: 12px;
  display: flex;
  justify-content: flex-end;

  .user-message {
    background: $primary-color;
    color: #fff;
    padding: 10px 16px;
    border-radius: 12px 12px 4px 12px;
    font-size: 13px;
    max-width: 80%;
  }
}

.thinking-flow {
  margin-top: 16px;
  padding: 16px;
  background: #f8fafc;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20px;

  .flow-item {
    display: flex;
    align-items: center;
    gap: 8px;

    &.completed {
      .flow-icon {
        background: $primary-color;
        color: #fff;
      }

      .flow-status {
        color: #52c41a;
      }
    }

    &.active {
      .flow-icon {
        background: #722ed1;
        color: #fff;
      }

      .flow-status {
        color: #722ed1;
      }
    }
  }

  .flow-icon {
    width: 32px;
    height: 32px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;

    &.green {
      background: #52c41a;
    }
  }

  .flow-text {
    .flow-title {
      font-size: 13px;
      color: $text-primary;
    }

    .flow-status {
      font-size: 11px;
      margin-top: 2px;
    }
  }

  .flow-arrow {
    color: #ccc;
  }
}
</style>
