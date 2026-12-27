<template>
  <el-select v-model="modelValue" filterable remote reserve-keyword clearable
    placeholder="输入商品名称/拼音码/条码检索"
    :remote-method="search" :loading="loading" @change="onChange">
    <el-option v-for="item in options" :key="item.id"
      :label="item.name + (item.spec ? ' / ' + item.spec : '')"
      :value="item.id" />
  </el-select>
</template>

<script setup>
import { ref } from 'vue'
import { listProduct } from '@/api/biz/baseData'

const props = defineProps({ modelValue: { type: [String, Number], default: null } })
const emit = defineEmits(['update:modelValue', 'select'])
const options = ref([])
const loading = ref(false)

function search(keyword) {
  loading.value = true
  listProduct({ name: keyword, pageNum: 1, pageSize: 50 }).then(res => {
    options.value = res.rows || []
  }).finally(() => { loading.value = false })
}
function onChange(val) {
  emit('update:modelValue', val)
  emit('select', options.value.find(item => item.id === val) || null)
}
search('')
</script>
