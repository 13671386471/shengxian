<template>
  <div class="app-container">
    <el-alert type="warning" :closable="false" show-icon
      title="实际入库 = 到货 − 损耗 − 拒收；提交即生成入库单并回写库存，提交后不可直接修改/删除（纠错走报损单）。接口幂等 ARRIVAL。" />

    <el-form :model="queryParams" :inline="true" v-show="showSearch" label-width="80px" style="margin-top:14px">
      <el-form-item label="到货单号">
        <el-input v-model="queryParams.arrivalNo" placeholder="DH..." clearable style="width: 170px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="质检结果">
        <el-select v-model="queryParams.qualityResult" placeholder="全部" clearable style="width: 140px">
          <el-option v-for="(v, k) in qualityMap" :key="k" :label="v" :value="k" />
        </el-select>
      </el-form-item>
      <el-form-item label="到货日期">
        <el-date-picker v-model="dateRange" type="daterange" value-format="YYYY-MM-DD" range-separator="至"
          start-placeholder="开始" end-placeholder="结束" style="width: 240px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['biz:arrival:add']">登记到货（分批）</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="到货单号" prop="arrivalNo" width="165" />
      <el-table-column label="关联采购单" prop="purchaseNo" width="165" />
      <el-table-column label="商品" prop="productName" min-width="130" />
      <el-table-column label="入库库区" prop="areaName" width="110" />
      <el-table-column label="到货数" prop="arrivalQty" width="100" align="right" />
      <el-table-column label="损耗数" prop="lossQty" width="95" align="right" />
      <el-table-column label="质检" width="100" align="center">
        <template #default="{ row }"><el-tag :type="row.qualityResult === 'REJECT' || row.qualityResult === 'UNQUALIFIED' ? 'danger' : 'success'" size="small">{{ qualityMap[row.qualityResult] || row.qualityResult }}</el-tag></template>
      </el-table-column>
      <el-table-column label="拒收数" prop="rejectQty" width="95" align="right" />
      <el-table-column label="实际入库" prop="inQty" width="105" align="right" />
      <el-table-column label="单位成本" prop="unitCost" width="100" align="right" />
      <el-table-column label="到货时间" prop="arrivalTime" width="160" />
      <el-table-column label="操作" width="130" align="center" fixed="right">
        <template #default="{ row }"><el-button link type="primary" @click="handleDetail(row)">查看入库单</el-button></template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 到货登记 -->
    <el-dialog title="到货登记（分批）" v-model="open" width="720px" append-to-body>
      <el-alert type="warning" :closable="false" show-icon title="数量一律按基本单位录入；让步接收视同合格入库、不折价；拒收时入库必须为 0。" />
      <el-form ref="formRef" :model="form" :rules="rules" label-width="130px" style="margin-top:14px">
        <el-form-item label="采购单" prop="purchaseId">
          <el-select v-model="form.purchaseId" filterable placeholder="选择待到货采购单" style="width: 100%" @change="onOrderChange">
            <el-option v-for="o in orderOptions" :key="o.id" :label="o.orderNo + ' · ' + (o.supplierName || '')" :value="o.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="采购明细" prop="purchaseItemId">
          <el-select v-model="form.purchaseItemId" filterable placeholder="先选采购单" style="width: 100%" @change="onItemChange">
            <el-option v-for="i in itemOptions" :key="i.id"
              :label="(i.productName || i.productId) + ' · 剩余 ' + formatQty(i.remainBaseQty) + ' ' + (i.baseUnit || '')" :value="i.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="入库库区" prop="areaId">
          <el-select v-model="form.areaId" placeholder="请选择" style="width: 100%">
            <el-option v-for="a in areaOptions" :key="a.id" :label="a.name" :value="a.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="到货数量（基本）" prop="arrivalQty">
          <el-input-number v-model="form.arrivalQty" :min="0" :precision="3" :controls="false" style="width: 220px" />
          <span class="tip" v-if="currentItem">剩余可到货 {{ formatQty(currentItem.remainBaseQty) }} {{ currentItem.baseUnit || '' }}</span>
        </el-form-item>
        <el-form-item label="损耗数量">
          <el-input-number v-model="form.lossQty" :min="0" :precision="3" :controls="false" style="width: 220px" />
        </el-form-item>
        <el-form-item label="损耗原因">
          <el-select v-model="form.lossReason" filterable allow-create default-first-option placeholder="有损耗时必填" style="width: 100%">
            <el-option v-for="r in lossReasons" :key="r" :label="r" :value="r" />
          </el-select>
        </el-form-item>
        <el-form-item label="损耗承担方">
          <el-select v-model="form.lossBearer" clearable placeholder="有损耗时必填" style="width: 220px">
            <el-option label="采购成本 COST" value="COST" />
            <el-option label="供应商承担 SUPPLIER" value="SUPPLIER" />
          </el-select>
        </el-form-item>
        <el-form-item label="质检结果" prop="qualityResult">
          <el-select v-model="form.qualityResult" style="width: 220px">
            <el-option v-for="(v, k) in qualityMap" :key="k" :label="v" :value="k" />
          </el-select>
        </el-form-item>
        <el-form-item label="拒收数量">
          <el-input-number v-model="form.rejectQty" :min="0" :precision="3" :controls="false" style="width: 220px" />
        </el-form-item>
        <el-form-item label="拒收原因">
          <el-input v-model="form.rejectReason" placeholder="选填" />
        </el-form-item>
        <el-form-item label="实际入库（自动）">
          <el-input :model-value="formatQty(inQty)" readonly style="width: 220px" />
          <span class="tip">= 到货 − 损耗 − 拒收</span>
        </el-form-item>
        <el-form-item label="到货时间">
          <el-date-picker v-model="form.arrivalTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="默认当前时间" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="open = false">取消</el-button>
        <el-button type="primary" @click="submitForm">提交并生成入库单</el-button>
      </template>
    </el-dialog>

    <!-- 入库单详情 -->
    <el-dialog title="入库单详情" v-model="detailOpen" width="700px" append-to-body>
      <el-descriptions :column="2" border size="small" v-if="detail.stockIn">
        <el-descriptions-item label="入库单号">{{ detail.stockIn.stockInNo }}</el-descriptions-item>
        <el-descriptions-item label="关联采购单">{{ detail.stockIn.purchaseNo }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detail.stockIn.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="入库时间">{{ detail.stockIn.inTime }}</el-descriptions-item>
      </el-descriptions>
      <el-divider content-position="left">入库明细</el-divider>
      <el-table :data="detail.stockIn?.items || []" border size="small">
        <el-table-column label="商品" prop="productName" min-width="140" />
        <el-table-column label="库区" prop="areaName" width="120" />
        <el-table-column label="入库数量" prop="inQty" width="120" align="right" />
        <el-table-column label="单位成本" prop="unitCost" width="120" align="right" />
        <el-table-column label="入库金额" prop="amount" width="120" align="right" />
      </el-table>
      <template #footer><el-button @click="detailOpen = false">关闭</el-button><el-button type="primary" @click="printDetail">打印</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup name="BizArrival">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listArrival, submitArrival, getArrival, getStockIn, listPurchase, purchaseItems } from '@/api/biz/purchase'
import { listArea } from '@/api/biz/baseData'
import { formatQty, requestNo } from '@/utils/biz/format'

const qualityMap = { QUALIFIED: '合格', UNQUALIFIED: '不合格', CONCESSION: '让步接收', REJECT: '拒收' }
const lossReasons = ['腐烂变质', '运输挤压', '称重损耗', '过期报废']

const loading = ref(false)
const showSearch = ref(true)
const total = ref(0)
const list = ref([])
const dateRange = ref([])
const areaOptions = ref([])
const orderOptions = ref([])
const itemOptions = ref([])
const queryParams = reactive({ pageNum: 1, pageSize: 10, arrivalNo: '', qualityResult: '', params: {} })

const open = ref(false)
const formRef = ref()
const form = reactive({ purchaseId: undefined, purchaseItemId: undefined, areaId: undefined, arrivalQty: 0, lossQty: 0,
  lossReason: '', lossBearer: '', qualityResult: 'QUALIFIED', rejectQty: 0, rejectReason: '', arrivalTime: '', inQty: undefined })
const rules = {
  purchaseId: [{ required: true, message: '请选择采购单', trigger: 'change' }],
  purchaseItemId: [{ required: true, message: '请选择采购明细', trigger: 'change' }],
  areaId: [{ required: true, message: '请选择入库库区', trigger: 'change' }],
  arrivalQty: [{ required: true, message: '请填写到货数量', trigger: 'blur' }],
  qualityResult: [{ required: true, message: '请选择质检结果', trigger: 'change' }]
}
const detailOpen = ref(false)
const detail = reactive({ stockIn: null })

const currentItem = computed(() => itemOptions.value.find(i => i.id === form.purchaseItemId))
const inQty = computed(() => (Number(form.arrivalQty) || 0) - (Number(form.lossQty) || 0) - (Number(form.rejectQty) || 0))

function getList() {
  queryParams.params = dateRange.value && dateRange.value.length === 2
    ? { beginTime: dateRange.value[0], endTime: dateRange.value[1] } : {}
  loading.value = true
  listArrival(queryParams).then(res => { list.value = res.rows || []; total.value = res.total || 0 }).finally(() => { loading.value = false })
}
function handleQuery() { queryParams.pageNum = 1; getList() }
function resetQuery() {
  Object.assign(queryParams, { arrivalNo: '', qualityResult: '', params: {} }); dateRange.value = []; handleQuery()
}
function resetForm() {
  Object.assign(form, { purchaseId: undefined, purchaseItemId: undefined, areaId: undefined, arrivalQty: 0,
    lossQty: 0, lossReason: '', lossBearer: '', qualityResult: 'QUALIFIED', rejectQty: 0, rejectReason: '', arrivalTime: '', inQty: undefined })
}
async function handleAdd() {
  resetForm()
  const [a, b] = await Promise.all([
    listPurchase({ pageSize: 100, status: 'WAIT_ARRIVAL' }),
    listPurchase({ pageSize: 100, status: 'PARTIAL_ARRIVAL' })
  ])
  orderOptions.value = [...(a.rows || []), ...(b.rows || [])]
  open.value = true
}
async function onOrderChange(id) {
  form.purchaseItemId = undefined
  const res = await purchaseItems(id)
  itemOptions.value = (res.data || []).filter(i => Number(i.remainBaseQty) > 0)
}
function onItemChange(id) {
  const it = itemOptions.value.find(i => i.id === id)
  if (it) form.arrivalQty = Number(it.remainBaseQty)
}
function submitForm() {
  formRef.value.validate(valid => {
    if (!valid) return
    if (inQty.value < 0) { ElMessage.warning('损耗 + 拒收不能超过到货数量'); return }
    if ((form.qualityResult === 'REJECT' || form.qualityResult === 'UNQUALIFIED') && inQty.value !== 0) {
      ElMessage.warning('拒收/不合格时实际入库必须为 0'); return
    }
    const payload = {
      requestNo: requestNo('ARRIVAL'), purchaseItemId: form.purchaseItemId, areaId: form.areaId,
      arrivalQty: form.arrivalQty, lossQty: form.lossQty, lossReason: form.lossReason,
      lossBearer: form.lossBearer, qualityResult: form.qualityResult, rejectQty: form.rejectQty,
      rejectReason: form.rejectReason, inQty: inQty.value, arrivalTime: form.arrivalTime || undefined
    }
    submitArrival(payload).then(res => {
      ElMessage.success('到货登记成功，生成入库单 ' + (res.data?.stockInId ? '#' + res.data.stockInId : ''))
      open.value = false; getList()
    })
  })
}
async function handleDetail(row) {
  const ar = await getArrival(row.id)
  const stockInId = ar.data?.stockInId
  if (!stockInId) { ElMessage.info('该到货记录未生成入库单'); return }
  const res = await getStockIn(stockInId)
  detail.stockIn = res.data
  detailOpen.value = true
}
function printDetail() { window.print() }
onMounted(() => {
  listArea({ pageSize: 100, status: '0' }).then(res => { areaOptions.value = res.rows || [] })
  getList()
})
</script>

<style scoped>
.tip { margin-left: 10px; color: #909399; font-size: 12px; }
</style>
