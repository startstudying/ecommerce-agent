<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  User as UserIcon,
  Goods as GoodsIcon,
  List as OrderIcon,
  Tickets as TicketsIcon,
  Setting as SettingIcon,
  DataBoard as DataBoardIcon,
} from '@element-plus/icons-vue'
import { getUsers, updateUserStatus } from '@/api/user'
import { getAllOrders } from '@/api/order'
import type { User as UserType } from '@/types'

const activeMenu = ref('users')

// 用户管理
const users = ref<UserType[]>([])
const userLoading = ref(false)
const userPage = ref(1)
const userTotal = ref(0)

// 订单管理
const orders = ref([])
const orderLoading = ref(false)
const orderPage = ref(1)
const orderTotal = ref(0)

const fetchUsers = async () => {
  userLoading.value = true
  try {
    const res: any = await getUsers({ page: userPage.value, size: 10 })
    users.value = res.data.list
    userTotal.value = res.data.total
  } catch (error) {
    ElMessage.error('获取用户列表失败')
  } finally {
    userLoading.value = false
  }
}

const fetchOrders = async () => {
  orderLoading.value = true
  try {
    const res: any = await getAllOrders({ page: orderPage.value, size: 10 })
    orders.value = res.data.list
    orderTotal.value = res.data.total
  } catch (error) {
    ElMessage.error('获取订单列表失败')
  } finally {
    orderLoading.value = false
  }
}

const handleUserStatusChange = async (user: UserType) => {
  try {
    await updateUserStatus(user.id, user.status)
    ElMessage.success('状态更新成功')
  } catch (error) {
    ElMessage.error('状态更新失败')
    user.status = user.status === 1 ? 0 : 1
  }
}

onMounted(() => {
  fetchUsers()
  fetchOrders()
})
</script>

<template>
  <div class="admin-view">
    <!-- 头部 -->
    <header class="page-header">
      <el-button text @click="$router.push('/')">
        <el-icon><ArrowLeft /></el-icon>
        返回首页
      </el-button>
      <h2>管理后台</h2>
      <div class="spacer"></div>
    </header>

    <div class="admin-content">
      <!-- 侧边菜单 -->
      <aside class="admin-sidebar">
        <el-menu
          v-model="activeMenu"
          class="admin-menu"
          :default-active="activeMenu"
        >
          <el-menu-item index="users" @click="activeMenu = 'users'">
            <el-icon><UserIcon /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="products" @click="activeMenu = 'products'">
            <el-icon><GoodsIcon /></el-icon>
            <span>商品管理</span>
          </el-menu-item>
          <el-menu-item index="orders" @click="activeMenu = 'orders'">
            <el-icon><OrderIcon /></el-icon>
            <span>订单管理</span>
          </el-menu-item>
          <el-menu-item index="aftersales" @click="activeMenu = 'aftersales'">
            <el-icon><TicketsIcon /></el-icon>
            <span>售后管理</span>
          </el-menu-item>
          <el-menu-item index="agent-logs" @click="$router.push('/admin/agent-logs')">
            <el-icon><SettingIcon /></el-icon>
            <span>工具日志</span>
          </el-menu-item>
          <el-menu-item index="trials" @click="$router.push('/admin/trials')">
            <el-icon><DataBoardIcon /></el-icon>
            <span>试用运营看板</span>
          </el-menu-item>
          <el-menu-item index="alerts" @click="$router.push('/admin/alerts')">
            <el-icon><SettingIcon /></el-icon>
            <span>系统告警</span>
          </el-menu-item>
        </el-menu>
      </aside>

      <!-- 主内容区 -->
      <main class="admin-main">
        <!-- 用户管理 -->
        <div v-if="activeMenu === 'users'" class="admin-panel">
          <div class="panel-header">
            <h3>用户管理</h3>
          </div>
          <el-table :data="users" v-loading="userLoading">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="username" label="用户名" />
            <el-table-column prop="nickname" label="昵称" />
            <el-table-column prop="email" label="邮箱" />
            <el-table-column prop="phone" label="手机号" />
            <el-table-column prop="roles" label="角色">
              <template #default="{ row }">
                <el-tag
                  v-for="role in row.roles"
                  :key="role"
                  size="small"
                  class="role-tag"
                >
                  {{ role }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-switch
                  v-model="row.status"
                  :active-value="1"
                  :inactive-value="0"
                  @change="handleUserStatusChange(row)"
                />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default>
                <el-button link type="primary">编辑</el-button>
                <el-button link type="danger">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-model:current-page="userPage"
            :total="userTotal"
            :page-size="10"
            layout="prev, pager, next"
            class="pagination"
            @change="fetchUsers"
          />
        </div>

        <!-- 商品管理 -->
        <div v-else-if="activeMenu === 'products'" class="admin-panel">
          <div class="panel-header">
            <h3>商品管理</h3>
            <el-button type="primary">新增商品</el-button>
          </div>
          <el-empty description="商品管理功能开发中" />
        </div>

        <!-- 订单管理 -->
        <div v-else-if="activeMenu === 'orders'" class="admin-panel">
          <div class="panel-header">
            <h3>订单管理</h3>
          </div>
          <el-table :data="orders" v-loading="orderLoading">
            <el-table-column prop="orderNo" label="订单号" />
            <el-table-column prop="userId" label="用户ID" width="100" />
            <el-table-column prop="totalAmount" label="订单金额">
              <template #default="{ row }">
                ¥{{ row.totalAmount?.toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <el-tag>{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="创建时间" />
            <el-table-column label="操作" width="150">
              <template #default>
                <el-button link type="primary">详情</el-button>
                <el-button link type="primary">发货</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-model:current-page="orderPage"
            :total="orderTotal"
            :page-size="10"
            layout="prev, pager, next"
            class="pagination"
            @change="fetchOrders"
          />
        </div>

        <!-- 售后管理 -->
        <div v-else-if="activeMenu === 'aftersales'" class="admin-panel">
          <div class="panel-header">
            <h3>售后管理</h3>
          </div>
          <el-empty description="售后管理功能开发中" />
        </div>
      </main>
    </div>
  </div>
</template>

<style scoped lang="scss">
.admin-view {
  min-height: 100vh;
  background: #f5f5f5;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 24px;
  background: #fff;
  border-bottom: 1px solid #e5e5e5;

  h2 {
    margin: 0;
    font-size: 18px;
    font-weight: 500;
  }

  .spacer {
    flex: 1;
  }
}

.admin-content {
  display: flex;
  height: calc(100vh - 64px);
}

.admin-sidebar {
  width: 220px;
  background: #fff;
  border-right: 1px solid #e5e5e5;

  .admin-menu {
    height: 100%;
    border-right: none;
  }
}

.admin-main {
  flex: 1;
  overflow: auto;
  padding: 24px;
}

.admin-panel {
  background: #fff;
  border-radius: 12px;
  padding: 24px;

  .panel-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    h3 {
      margin: 0;
      font-size: 18px;
    }
  }
}

.role-tag {
  margin-right: 8px;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>
