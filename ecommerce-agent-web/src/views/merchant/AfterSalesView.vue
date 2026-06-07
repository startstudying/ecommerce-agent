<script setup lang="ts">
import PageHeader from '@/components/common/PageHeader.vue'
</script>

<template>
  <div class="after-sales-view">
    <PageHeader title="售后管理" subtitle="处理退款、退货和换货申请" />
    <el-empty description="售后管理功能开发中">
      <el-button type="primary" disabled>敬请期待</el-button>
    </el-empty>
  </div>
</template>

<style scoped>
.after-sales-view {
  min-height: 60vh;
}
</style>
