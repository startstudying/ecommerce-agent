<script setup lang="ts">
import PageHeader from '@/components/common/PageHeader.vue'
</script>

<template>
  <div class="products-view">
    <PageHeader title="商品管理" subtitle="管理店铺中的所有商品" />
    <el-empty description="商品管理功能开发中">
      <el-button type="primary" disabled>敬请期待</el-button>
    </el-empty>
  </div>
</template>

<style scoped>
.products-view {
  min-height: 60vh;
}
</style>
