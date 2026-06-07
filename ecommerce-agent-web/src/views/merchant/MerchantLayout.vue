<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Histogram,
  Goods,
  Document,
  Service,
  ChatDotRound,
  Setting,
  User,
  OfficeBuilding,
  Money,
  Fold,
  Expand,
  Bell,
  ArrowDown,
  Shop,
  DataLine,
  Search,
  Cpu,
  List,
  MagicStick,
  Connection,
  Monitor,
  Warning,
  Tools,
  DataBoard,
  Upload,
} from '@element-plus/icons-vue'

const router = useRouter()
const isCollapse = ref(false)
const shopName = ref('我的店铺')

const menuItems = [
  { path: '/merchant/dashboard', title: '数据概览', icon: Histogram },
]

const handleLogout = () => {
  localStorage.removeItem('token')
  router.push('/login')
  ElMessage.success('已退出登录')
}

onMounted(() => {
  // 加载店铺信息
  const savedShopName = localStorage.getItem('shopName')
  if (savedShopName) {
    shopName.value = savedShopName
  }
})
</script>

<template>
  <div class="merchant-layout">
    <!-- 左侧侧边栏 -->
    <aside class="sidebar" :class="{ collapsed: isCollapse }">
      <div class="logo">
        <span v-if="!isCollapse" style="font-size:18px;font-weight:bold;color:#fff;">智购云</span>
        <span v-else>智</span>
      </div>

      <el-menu
        :default-active="$route.path"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        background-color="#001529"
        text-color="#fff"
        active-text-color="#409eff"
      >
        <!-- 1. 数据概览 -->
        <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path">
          <el-icon>
            <component :is="item.icon" />
          </el-icon>
          <template #title>{{ item.title }}</template>
        </el-menu-item>

        <!-- 2. 店铺与配置 -->
        <el-sub-menu index="group-shop">
          <template #title>
            <el-icon><Shop /></el-icon>
            <span>店铺与配置</span>
          </template>
          <el-menu-item index="/merchant/shop">
            <el-icon><Shop /></el-icon>
            <span>店铺管理</span>
          </el-menu-item>
          <el-menu-item index="/merchant/shop-config">
            <el-icon><Setting /></el-icon>
            <span>店铺配置</span>
          </el-menu-item>
          <el-menu-item index="/merchant/industry-templates">
            <el-icon><MagicStick /></el-icon>
            <span>行业模板</span>
          </el-menu-item>
        </el-sub-menu>

        <!-- 3. 商品与交易 -->
        <el-sub-menu index="group-commerce">
          <template #title>
            <el-icon><Goods /></el-icon>
            <span>商品与交易</span>
          </template>
          <el-menu-item index="/merchant/products">
            <el-icon><Goods /></el-icon>
            <span>商品管理</span>
          </el-menu-item>
          <el-menu-item index="/merchant/products/import">
            <el-icon><Upload /></el-icon>
            <span>商品导入</span>
          </el-menu-item>
          <el-menu-item index="/merchant/orders">
            <el-icon><Document /></el-icon>
            <span>订单管理</span>
          </el-menu-item>
          <el-menu-item index="/merchant/after-sales">
            <el-icon><Service /></el-icon>
            <span>售后管理</span>
          </el-menu-item>
          <el-menu-item index="/merchant/tickets">
            <el-icon><Service /></el-icon>
            <span>工单管理</span>
          </el-menu-item>
        </el-sub-menu>

        <!-- 4. 知识库 -->
        <el-sub-menu index="group-knowledge">
          <template #title>
            <el-icon><OfficeBuilding /></el-icon>
            <span>知识库</span>
          </template>
          <el-menu-item index="/merchant/knowledge">
            <el-icon><OfficeBuilding /></el-icon>
            <span>知识库</span>
          </el-menu-item>
          <el-menu-item index="/merchant/knowledge-docs">
            <el-icon><Document /></el-icon>
            <span>知识库文档</span>
          </el-menu-item>
          <el-menu-item index="/merchant/knowledge-test">
            <el-icon><Search /></el-icon>
            <span>检索测试</span>
          </el-menu-item>
          <el-menu-item index="/merchant/knowledge/import">
            <el-icon><Upload /></el-icon>
            <span>知识库导入</span>
          </el-menu-item>
        </el-sub-menu>

        <!-- 5. Agent 管理 -->
        <el-sub-menu index="group-agent">
          <template #title>
            <el-icon><ChatDotRound /></el-icon>
            <span>Agent 管理</span>
          </template>
          <el-menu-item index="/merchant/agent-sessions">
            <el-icon><ChatDotRound /></el-icon>
            <span>Agent 会话</span>
          </el-menu-item>
          <el-menu-item index="/merchant/agents">
            <el-icon><Cpu /></el-icon>
            <span>Agent 配置</span>
          </el-menu-item>
          <el-menu-item index="/merchant/agent/test">
            <el-icon><ChatDotRound /></el-icon>
            <span>Agent 测试台</span>
          </el-menu-item>
          <el-menu-item index="/merchant/workflows">
            <el-icon><List /></el-icon>
            <span>Workflow 日志</span>
          </el-menu-item>
          <el-menu-item index="/merchant/staff">
            <el-icon><User /></el-icon>
            <span>员工管理</span>
          </el-menu-item>
        </el-sub-menu>

        <!-- 6. AI Skill -->
        <el-sub-menu index="skill-group">
          <template #title>
            <el-icon><MagicStick /></el-icon>
            <span>AI Skill</span>
          </template>
          <el-menu-item index="/merchant/skills">
            <el-icon><MagicStick /></el-icon>
            <span>Skill 中心</span>
          </el-menu-item>
          <el-menu-item index="/merchant/skills/logs">
            <el-icon><Document /></el-icon>
            <span>执行日志</span>
          </el-menu-item>
        </el-sub-menu>

        <!-- 7. AI 中台 -->
        <el-sub-menu index="ai-platform-group">
          <template #title>
            <el-icon><Monitor /></el-icon>
            <span>AI 中台</span>
          </template>
          <el-menu-item index="/merchant/ai/overview">
            <el-icon><DataBoard /></el-icon>
            <span>运营总览</span>
          </el-menu-item>
          <el-menu-item index="/merchant/ai/models">
            <el-icon><Cpu /></el-icon>
            <span>模型网关</span>
          </el-menu-item>
          <el-menu-item index="/merchant/ai/prompts">
            <el-icon><Document /></el-icon>
            <span>Prompt 中心</span>
          </el-menu-item>
          <el-menu-item index="/merchant/ai/guardrails">
            <el-icon><Warning /></el-icon>
            <span>安全护栏</span>
          </el-menu-item>
          <el-menu-item index="/merchant/ai/evals/datasets">
            <el-icon><DataLine /></el-icon>
            <span>评估系统</span>
          </el-menu-item>
          <el-menu-item index="/merchant/ai/tools">
            <el-icon><Tools /></el-icon>
            <span>工具管理</span>
          </el-menu-item>
          <el-menu-item index="/merchant/ai/traces">
            <el-icon><DataLine /></el-icon>
            <span>链路追踪</span>
          </el-menu-item>
          <el-menu-item index="/merchant/ai/feedback">
            <el-icon><ChatDotRound /></el-icon>
            <span>用户反馈</span>
          </el-menu-item>
          <el-menu-item index="/merchant/ai/costs">
            <el-icon><Money /></el-icon>
            <span>成本分析</span>
          </el-menu-item>
          <el-menu-item index="/merchant/ai/quality">
            <el-icon><Histogram /></el-icon>
            <span>质量看板</span>
          </el-menu-item>
        </el-sub-menu>

        <!-- 8. 账户与服务 -->
        <el-sub-menu index="group-account">
          <template #title>
            <el-icon><Money /></el-icon>
            <span>账户与服务</span>
          </template>
          <el-menu-item index="/merchant/usage">
            <el-icon><DataLine /></el-icon>
            <span>用量统计</span>
          </el-menu-item>
          <el-menu-item index="/merchant/billing">
            <el-icon><Money /></el-icon>
            <span>套餐与用量</span>
          </el-menu-item>
          <el-menu-item index="/merchant/feedback">
            <el-icon><ChatDotRound /></el-icon>
            <span>反馈建议</span>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
    </aside>

    <!-- 右侧内容区 -->
    <div class="main-container">
      <!-- 顶部导航栏 -->
      <header class="header">
        <div class="header-left">
          <el-button text @click="isCollapse = !isCollapse">
            <el-icon :size="20">
              <Fold v-if="!isCollapse" />
              <Expand v-else />
            </el-icon>
          </el-button>
          <span class="shop-name">{{ shopName }}</span>
        </div>

        <div class="header-right">
          <el-badge :value="3" class="notice-badge">
            <el-icon :size="20"><Bell /></el-icon>
          </el-badge>

          <el-dropdown>
            <div class="user-info">
              <el-avatar :size="32" :icon="User" />
              <span>管理员</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>个人中心</el-dropdown-item>
                <el-dropdown-item>修改密码</el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <!-- 主内容区 -->
      <main class="main-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<style scoped lang="scss">
.merchant-layout {
  display: flex;
  height: 100vh;

  .sidebar {
    width: 200px;
    background: #001529;
    transition: width 0.3s;

    &.collapsed {
      width: 64px;
    }

    .logo {
      height: 64px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      font-size: 24px;
      font-weight: bold;
      border-bottom: 1px solid rgba(255,255,255,0.1);

      img {
        height: 40px;
      }
    }

    :deep(.el-menu) {
      border-right: none;

      .el-sub-menu__title:hover,
      .el-menu-item:hover {
        background-color: rgba(255, 255, 255, 0.08) !important;
      }

      .el-menu-item.is-active {
        background-color: rgba(64, 158, 255, 0.15) !important;
      }
    }
  }

  .main-container {
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;

    .header {
      height: 64px;
      background: #fff;
      box-shadow: 0 1px 4px rgba(0,0,0,0.1);
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 0 24px;

      .header-left {
        display: flex;
        align-items: center;
        gap: 16px;

        .shop-name {
          font-size: 16px;
          font-weight: 500;
          color: $text-primary;
        }
      }

      .header-right {
        display: flex;
        align-items: center;
        gap: 24px;

        .notice-badge {
          cursor: pointer;
        }

        .user-info {
          display: flex;
          align-items: center;
          gap: 8px;
          cursor: pointer;

          span {
            font-size: 14px;
            color: $text-primary;
          }
        }
      }
    }

    .main-content {
      flex: 1;
      overflow-y: auto;
      background: $bg-base;
      padding: 24px;
    }
  }
}
</style>
