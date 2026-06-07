<script setup lang="ts">
defineProps<{
  loading: boolean
  error?: string | null
  empty?: boolean
  emptyText?: string
}>()
</script>

<template>
  <div class="loading-state">
    <el-skeleton v-if="loading" :rows="5" animated />
    <el-result v-else-if="error" icon="error" :title="error" />
    <el-empty v-else-if="empty" :description="emptyText || '暂无数据'" />
    <slot v-else />
  </div>
</template>
