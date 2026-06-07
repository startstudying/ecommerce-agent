<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const config = ref({
  // 基本信息
  shopName: '我的店铺',
  shopLogo: '',

  // Agent 配置
  agentEnabled: true,
  agentWelcomeMessage: '你好！我是您的智能购物助手，有什么可以帮您的吗？',
  agentStyle: 'FRIENDLY',
  autoCreateDraft: false,
  autoRecommend: true,
  enableAfterSale: true,

  // 业务政策
  returnPolicy: '支持7天无理由退货，商品需保持原状',
  exchangePolicy: '支持15天换货，质量问题包退换',
  shippingPolicy: '48小时内发货，全国包邮',
  defaultShippingTime: '48小时内发货',

  // 人工客服
  manualServiceEnabled: true,
  manualServiceWechat: '',
  manualServicePhone: '',
  manualServiceHours: '9:00-18:00',
  escalationThreshold: 3,
})

const agentStyles = [
  { value: 'FRIENDLY', label: '友好亲切' },
  { value: 'PROFESSIONAL', label: '专业严谨' },
  { value: 'CONCISE', label: '简洁高效' },
]

const handleSave = () => {
  // TODO: 调用API保存配置
  ElMessage.success('保存成功')
}
</script>

<template>
  <div class="shop-config-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>店铺配置</span>
          <el-button type="primary" @click="handleSave">保存设置</el-button>
        </div>
      </template>

      <el-form :model="config" label-width="140px" class="config-form">
        <!-- 基本信息 -->
        <h3 class="section-title">基本信息</h3>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="店铺名称">
              <el-input v-model="config.shopName" placeholder="请输入店铺名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="店铺Logo">
              <el-upload
                class="avatar-uploader"
                action="/api/upload"
                :show-file-list="false"
                accept="image/*"
              >
                <img v-if="config.shopLogo" :src="config.shopLogo" class="avatar" />
                <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
              </el-upload>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- Agent 配置 -->
        <h3 class="section-title">Agent 配置</h3>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="启用 Agent">
              <el-switch v-model="config.agentEnabled" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="自动推荐商品">
              <el-switch v-model="config.autoRecommend" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="欢迎语">
          <el-input
            v-model="config.agentWelcomeMessage"
            type="textarea"
            :rows="2"
            placeholder="设置用户进入聊天时的欢迎语"
          />
        </el-form-item>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="Agent 风格">
              <el-select v-model="config.agentStyle" style="width: 100%">
                <el-option
                  v-for="style in agentStyles"
                  :key="style.value"
                  :label="style.label"
                  :value="style.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="启用售后">
              <el-switch v-model="config.enableAfterSale" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 业务政策 -->
        <h3 class="section-title">业务政策</h3>
        <el-form-item label="退货政策">
          <el-input
            v-model="config.returnPolicy"
            type="textarea"
            :rows="2"
            placeholder="设置退货政策，将被 Agent 引用"
          />
        </el-form-item>

        <el-form-item label="换货政策">
          <el-input
            v-model="config.exchangePolicy"
            type="textarea"
            :rows="2"
            placeholder="设置换货政策"
          />
        </el-form-item>

        <el-form-item label="发货政策">
          <el-input
            v-model="config.shippingPolicy"
            type="textarea"
            :rows="2"
            placeholder="设置发货政策"
          />
        </el-form-item>

        <!-- 人工客服 -->
        <h3 class="section-title">人工客服</h3>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="启用人工客服">
              <el-switch v-model="config.manualServiceEnabled" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="服务时间">
              <el-time-picker
                v-model="config.manualServiceHours"
                is-range
                range-separator="至"
                start-placeholder="开始"
                end-placeholder="结束"
                format="HH:mm"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="客服微信号">
              <el-input v-model="config.manualServiceWechat" placeholder="选填" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="客服电话">
              <el-input v-model="config.manualServicePhone" placeholder="选填" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.shop-config-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .section-title {
    margin: 32px 0 16px;
    padding-bottom: 12px;
    border-bottom: 1px solid #e8e8e8;
    font-size: 16px;
    color: $text-primary;

    &:first-child {
      margin-top: 0;
    }
  }

  .config-form {
    max-width: 900px;

    :deep(.el-form-item__label) {
      font-weight: 500;
    }
  }

  .avatar-uploader {
    :deep(.el-upload) {
      border: 1px dashed var(--el-border-color);
      border-radius: 6px;
      cursor: pointer;
      position: relative;
      overflow: hidden;
      transition: var(--el-transition-duration-fast);

      &:hover {
        border-color: var(--el-color-primary);
      }
    }

    .avatar {
      width: 120px;
      height: 120px;
      object-fit: cover;
    }

    .avatar-uploader-icon {
      font-size: 28px;
      color: #8c939d;
      width: 120px;
      height: 120px;
      text-align: center;
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }
}
</style>
