<template>
  <div class="biz-print">
    <div class="biz-print-toolbar no-print">
      <el-button type="primary" @click="print">打印单据</el-button>
      <slot name="toolbar" />
    </div>
    <div class="biz-print-body">
      <slot />
    </div>
  </div>
</template>

<script setup>
function print() { window.print() }
</script>

<style scoped>
.biz-print-toolbar { margin-bottom: 12px; }
@media print {
  :deep(.no-print), .no-print { display: none !important; }
  .biz-print-body { padding: 0; }
}
</style>
