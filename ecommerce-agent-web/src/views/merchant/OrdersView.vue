<script setup lang="ts">
import PageHeader from '@/components/common/PageHeader.vue'
</script>

<template>
  <div class="orders-view">
    <PageHeader title="订单管理" subtitle="查看和管理所有订单" />
    <el-empty description="订单管理功能开发中">
      <el-button type="primary" disabled>敬请期待</el-button>
    </el-empty>
  </div>
</template>

<style scoped>
.orders-view {
  min-height: 60vh;
}
</style>
