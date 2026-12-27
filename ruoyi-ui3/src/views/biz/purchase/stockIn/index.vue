<template>
  <div class="app-container">
    <el-alert type="info" :closable="false" show-icon
      title="入库单由到货登记自动生成，不允许手工创建或编辑；入库时按移动加权平均重算 avg_cost 并写库存流水。" />

    <el-form :model="queryParams" :inline="true" v-show="showSearch" label-width="80px" style="margin-top:14px">
      <el-form-item label="入库单号">
        <el-input v-model="queryParams.stockInNo" placeholder="RK..." clearable style="width: 170px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="供应商">
        <el-select v-model="queryParams.supplierId" placeholder="全部" clearable filterable style="width: 180px">
          <el-option v-for="s in supplierOptions" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="入库日期">
        <el-date-picker v-model="dateRange" type="daterange" value-format="YYYY-MM-DD" range-separator="至"
          start-placeholder="开始" end-placeholder="结束" style="width: 240px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="入库单号" prop="stockInNo" width="170" />
      <el-table-column label="关联采购单" prop="purchaseNo" width="170" />
      <el-table-column label="供应商" prop="supplierName" min-width="150" />
      <el-table-column label="入库时间" prop="inTime" width="170" />
      <el-table-column label="操作" width="140" align="center">
        <template #default="{ row }"><el-button link type="primary" @click="handleDetail(row)">查看 / 打印</el-button></template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog title="入库单详情" v-model="open" width="760px" append-to-body>
      <div id="stock-in-print">
        <el-descriptions :column="2" border size="small" v-if="detail">
          <el-descriptions-item label="入库单号">{{ detail.stockInNo }}</el-descriptions-item>
          <el-descriptions-item label="关联采购单">{{ detail.purchaseNo }}</el-descriptions-item>
          <el-descriptions-item label="供应商">{{ detail.supplierName }}</el-descriptions-item>
          <el-descriptions-item label="入库时间">{{ detail.inTime }}</el-descriptions-item>
        </el-descriptions>
        <el-divider content-position="left">入库明细</el-divider>
        <el-table :data="detail.items || []" border size="small" show-summary :summary-method="summaryMethod">
          <el-table-column label="商品" prop="productName" min-width="150" />
          <el-table-column label="库区" prop="areaName" width="120" />
          <el-table-column label="单位" prop="baseUnit" width="80" />
          <el-table-column label="入库数量" prop="inQty" width="120" align="right" />
          <el-table-column label="单位成本" prop="unitCost" width="120" align="right" />
          <el-table-column label="入库金额" prop="amount" width="130" align="right" />
        </el-table>
      </div>
      <template #footer>
        <el-button @click="open = false">关闭</el-button>
        <el-button type="primary" @click="printDetail">打印</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="BizStockIn">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listStockIn, getStockIn } from '@/api/biz/purchase'
import { listSupplier } from '@/api/biz/baseData'

const loading = ref(false)
const showSearch = ref(true)
const total = ref(0)
const list = ref([])
const dateRange = ref([])
const supplierOptions = ref([])
const queryParams = reactive({ pageNum: 1, pageSize: 10, stockInNo: '', supplierId: undefined, params: {} })
const open = ref(false)
const detail = ref(null)

function getList() {
  queryParams.params = dateRange.value && dateRange.value.length === 2
    ? { beginTime: dateRange.value[0], endTime: dateRange.value[1] } : {}
  loading.value = true
  listStockIn(queryParams).then(res => { list.value = res.rows || []; total.value = res.total || 0 }).finally(() => { loading.value = false })
}
function handleQuery() { queryParams.pageNum = 1; getList() }
function resetQuery() {
  Object.assign(queryParams, { stockInNo: '', supplierId: undefined, params: {} }); dateRange.value = []; handleQuery()
}
async function handleDetail(row) {
  const res = await getStockIn(row.id)
  detail.value = res.data
  open.value = true
}
function summaryMethod({ columns, data }) {
  return columns.map((col, index) => {
    if (index === 0) return '合计'
    if (col.property === 'amount') return '¥' + (data || []).reduce((s, r) => s + (Number(r.amount) || 0), 0).toFixed(2)
    if (col.property === 'inQty') return (data || []).reduce((s, r) => s + (Number(r.inQty) || 0), 0).toFixed(3)
    return ''
  })
}
function printDetail() { window.print() }
onMounted(() => {
  listSupplier({ pageSize: 200, status: '0' }).then(res => { supplierOptions.value = res.rows || [] })
  getList()
})
</script>
