<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="采购单号">
        <el-input v-model="queryParams.orderNo" placeholder="CG..." clearable style="width: 180px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="供应商">
        <el-select v-model="queryParams.supplierId" placeholder="全部" clearable filterable style="width: 180px">
          <el-option v-for="s in supplierOptions" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 150px">
          <el-option v-for="(v, k) in statusMap" :key="k" :label="v" :value="k" />
        </el-select>
      </el-form-item>
      <el-form-item label="下单时间">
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
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['biz:purchase:list']">新建采购单</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button plain icon="Edit" @click="$router.push('/biz/purchase/arrival')">到货登记</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="采购单号" prop="orderNo" width="170" />
      <el-table-column label="供应商" prop="supplierName" min-width="140" />
      <el-table-column label="下单时间" prop="orderTime" width="160" />
      <el-table-column label="状态" width="130" align="center">
        <template #default="{ row }">
          <el-tag :type="statusTag[row.status] || 'info'">{{ statusMap[row.status] || row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="采购金额" width="120" align="right">
        <template #default="{ row }">{{ formatAmount(row.totalAmount) }}</template>
      </el-table-column>
      <el-table-column label="到货进度" width="160" align="center">
        <template #default="{ row }">
          <span>到货 {{ formatQty(row.totalArrivedBaseQty) }} / 入库 {{ formatQty(row.totalInBaseQty) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="290" align="center" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
          <el-button link type="primary" @click="handleUpdate(row)" v-hasPermi="['biz:purchase:list']"
            :disabled="row.status !== 'WAIT_ARRIVAL'">编辑</el-button>
          <el-button link type="warning" @click="handleClose(row)" v-hasPermi="['biz:purchase:close']"
            :disabled="!['WAIT_ARRIVAL', 'PARTIAL_ARRIVAL'].includes(row.status)">关闭剩余</el-button>
          <el-button link type="danger" @click="handleDelete(row)" v-hasPermi="['biz:purchase:list']"
            :disabled="row.status !== 'WAIT_ARRIVAL'">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 新建 / 编辑采购单 -->
    <el-dialog :title="title" v-model="open" width="900px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" inline>
        <el-form-item label="供应商" prop="supplierId">
          <el-select v-model="form.supplierId" filterable placeholder="请选择" style="width: 220px">
            <el-option v-for="s in supplierOptions" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="下单时间">
          <el-date-picker v-model="form.orderTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="默认当前时间" style="width: 220px" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" placeholder="选填" style="width: 220px" />
        </el-form-item>
      </el-form>
      <el-divider content-position="left">采购明细（单位与换算率由商品档案带出，保存后快照固化）</el-divider>
      <el-form :model="line" inline>
        <el-form-item label="商品">
          <el-select v-model="line.productId" filterable placeholder="请选择商品" style="width: 220px" @change="onProductChange">
            <el-option v-for="p in productOptions" :key="p.id" :label="p.name + (p.spec ? ' / ' + p.spec : '')" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="录入单位">
          <el-select v-model="line.unit" style="width: 100px">
            <el-option v-for="u in unitOptions" :key="u" :label="u" :value="u" />
          </el-select>
        </el-form-item>
        <el-form-item label="数量">
          <el-input-number v-model="line.orderQty" :min="0" :precision="3" :controls="false" style="width: 110px" />
        </el-form-item>
        <el-form-item label="采购单价">
          <el-input-number v-model="line.purchasePrice" :min="0" :precision="2" :controls="false" style="width: 110px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" plain icon="Plus" @click="addLine">添加明细</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="form.items" border size="small" max-height="260">
        <el-table-column label="商品" min-width="160">
          <template #default="{ row }">{{ productName(row.productId) }}</template>
        </el-table-column>
        <el-table-column label="单位" prop="unit" width="90" />
        <el-table-column label="换算率" width="100" align="right">
          <template #default="{ row }">{{ convertRateOf(row.productId, row.unit) }}</template>
        </el-table-column>
        <el-table-column label="数量" prop="orderQty" width="100" align="right" />
        <el-table-column label="单价" prop="purchasePrice" width="100" align="right" />
        <el-table-column label="金额" width="110" align="right">
          <template #default="{ row }">{{ formatAmount((row.orderQty || 0) * (row.purchasePrice || 0)) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="80" align="center">
          <template #default="{ $index }"><el-button link type="danger" @click="form.items.splice($index, 1)">移除</el-button></template>
        </el-table-column>
      </el-table>
      <div style="text-align:right;margin-top:10px">合计：<b>{{ formatAmount(totalOfLines) }}</b></div>
      <template #footer>
        <el-button @click="open = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情 -->
    <el-dialog title="采购单详情" v-model="detailOpen" width="820px" append-to-body>
      <el-descriptions :column="3" border size="small" v-if="detail.order">
        <el-descriptions-item label="采购单号">{{ detail.order.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detail.order.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statusMap[detail.order.status] }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ detail.order.orderTime }}</el-descriptions-item>
        <el-descriptions-item label="采购金额">{{ formatAmount(detail.order.totalAmount) }}</el-descriptions-item>
        <el-descriptions-item label="关闭原因">{{ detail.order.closeReason || '—' }}</el-descriptions-item>
      </el-descriptions>
      <el-divider content-position="left">明细与到货进度</el-divider>
      <el-table :data="detail.items" border size="small">
        <el-table-column label="商品" prop="productName" min-width="140" />
        <el-table-column label="单位" prop="unit" width="80" />
        <el-table-column label="采购量(录入)" prop="orderQty" width="110" align="right" />
        <el-table-column label="采购量(基本)" prop="orderBaseQty" width="110" align="right" />
        <el-table-column label="累计到货" prop="arrivedBaseQty" width="110" align="right" />
        <el-table-column label="累计入库" prop="inBaseQty" width="110" align="right" />
        <el-table-column label="剩余未到" prop="remainBaseQty" width="110" align="right" />
        <el-table-column label="单价" prop="purchasePrice" width="90" align="right" />
      </el-table>
      <el-divider content-position="left">分批到货记录</el-divider>
      <el-table :data="detail.arrivals" border size="small" empty-text="暂无到货登记">
        <el-table-column label="到货单号" prop="arrivalNo" width="160" />
        <el-table-column label="商品" prop="productName" min-width="120" />
        <el-table-column label="到货" prop="arrivalQty" width="90" align="right" />
        <el-table-column label="损耗" prop="lossQty" width="90" align="right" />
        <el-table-column label="拒收" prop="rejectQty" width="90" align="right" />
        <el-table-column label="入库" prop="inQty" width="90" align="right" />
        <el-table-column label="质检" prop="qualityResult" width="100" />
        <el-table-column label="到货时间" prop="arrivalTime" width="160" />
      </el-table>
    </el-dialog>

    <!-- 关闭剩余 -->
    <el-dialog title="关闭采购单剩余量" v-model="closeOpen" width="480px" append-to-body>
      <el-alert type="warning" :closable="false" show-icon title="关闭后剩余未到数量不再允许到货登记" />
      <el-form style="margin-top:14px" label-width="90px">
        <el-form-item label="关闭原因" required>
          <el-input v-model="closeForm.closeReason" type="textarea" :rows="3" placeholder="如：供应商缺货，另行采购" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="closeOpen = false">取消</el-button>
        <el-button type="warning" @click="submitClose">确认关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="BizPurchaseOrder">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listPurchase, getPurchase, addPurchase, updatePurchase, delPurchase, closePurchase, purchaseArrivals } from '@/api/biz/purchase'
import { listSupplier, listProduct } from '@/api/biz/baseData'
import { formatAmount, formatQty, requestNo } from '@/utils/biz/format'

const statusMap = { WAIT_ARRIVAL: '待到货', PARTIAL_ARRIVAL: '部分到货', COMPLETED: '已完成', PARTIAL_CLOSED: '部分到货关闭', REJECT_CLOSED: '已拒收关闭', CANCELLED: '已取消' }
const statusTag = { WAIT_ARRIVAL: 'warning', PARTIAL_ARRIVAL: 'primary', COMPLETED: 'success', PARTIAL_CLOSED: 'info', REJECT_CLOSED: 'danger', CANCELLED: 'info' }

const loading = ref(false)
const showSearch = ref(true)
const total = ref(0)
const list = ref([])
const dateRange = ref([])
const supplierOptions = ref([])
const productOptions = ref([])
const queryParams = reactive({ pageNum: 1, pageSize: 10, orderNo: '', supplierId: undefined, status: '', params: {} })

const open = ref(false)
const title = ref('')
const formRef = ref()
const form = reactive({ id: undefined, supplierId: undefined, orderTime: '', remark: '', items: [] })
const line = reactive({ productId: undefined, unit: '', orderQty: 1, purchasePrice: 0 })
const unitOptions = ref([])
const rules = { supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }] }

const detailOpen = ref(false)
const detail = reactive({ order: null, items: [], arrivals: [] })
const closeOpen = ref(false)
const closeForm = reactive({ id: undefined, closeReason: '' })

const totalOfLines = computed(() => form.items.reduce((s, i) => s + (Number(i.orderQty) || 0) * (Number(i.purchasePrice) || 0), 0))
function productName(id) { const p = productOptions.value.find(x => x.id === id); return p ? p.name : id }
function convertRateOf(id, unit) {
  const p = productOptions.value.find(x => x.id === id)
  if (!p) return '1.000'
  return (p.auxUnit && p.auxUnit === unit && p.convertRate) ? Number(p.convertRate).toFixed(3) : '1.000'
}
function onProductChange(id) {
  const p = productOptions.value.find(x => x.id === id)
  unitOptions.value = p ? [p.baseUnit, ...(p.auxUnit ? [p.auxUnit] : [])].filter(Boolean) : []
  line.unit = p ? p.baseUnit : ''
}
function addLine() {
  if (!line.productId || !line.unit || !line.orderQty || line.orderQty <= 0) { ElMessage.warning('请选择商品、单位并填写数量'); return }
  form.items.push({ productId: line.productId, unit: line.unit, orderQty: line.orderQty, purchasePrice: line.purchasePrice || 0 })
  line.productId = undefined; line.unit = ''; line.orderQty = 1; line.purchasePrice = 0; unitOptions.value = []
}

function getList() {
  queryParams.params = dateRange.value && dateRange.value.length === 2
    ? { beginTime: dateRange.value[0], endTime: dateRange.value[1] } : {}
  loading.value = true
  listPurchase(queryParams).then(res => { list.value = res.rows || []; total.value = res.total || 0 }).finally(() => { loading.value = false })
}
function handleQuery() { queryParams.pageNum = 1; getList() }
function resetQuery() {
  Object.assign(queryParams, { orderNo: '', supplierId: undefined, status: '', params: {} }); dateRange.value = []; handleQuery()
}
function resetForm() {
  Object.assign(form, { id: undefined, supplierId: undefined, orderTime: '', remark: '', items: [] })
}
async function handleAdd() { resetForm(); title.value = '新建采购单'; open.value = true }
async function handleUpdate(row) {
  const res = await getPurchase(row.id)
  const data = res.data || {}
  resetForm()
  Object.assign(form, { id: row.id, supplierId: data.order?.supplierId, orderTime: data.order?.orderTime, remark: data.order?.remark,
    items: (data.items || []).map(i => ({ productId: i.productId, unit: i.unit, orderQty: Number(i.orderQty), purchasePrice: Number(i.purchasePrice) })) })
  title.value = '编辑采购单 · ' + row.orderNo; open.value = true
}
function submitForm() {
  formRef.value.validate(valid => {
    if (!valid) return
    if (!form.items.length) { ElMessage.warning('请至少添加一条采购明细'); return }
    const data = { ...form, requestNo: requestNo('CG') }
    const api = form.id ? updatePurchase : addPurchase
    api(data).then(() => { ElMessage.success('保存成功'); open.value = false; getList() })
  })
}
async function handleDetail(row) {
  const res = await getPurchase(row.id)
  const data = res.data || {}
  detail.order = data.order; detail.items = data.items || []
  const ar = await purchaseArrivals(row.id)
  detail.arrivals = ar.data || []
  detailOpen.value = true
}
function handleClose(row) { closeForm.id = row.id; closeForm.closeReason = ''; closeOpen.value = true }
function submitClose() {
  if (!closeForm.closeReason.trim()) { ElMessage.warning('关闭原因必填'); return }
  closePurchase(closeForm.id, { requestNo: requestNo('CLOSE'), closeReason: closeForm.closeReason }).then(() => {
    ElMessage.success('已关闭'); closeOpen.value = false; getList()
  })
}
function handleDelete(row) {
  ElMessageBox.confirm('确认删除采购单 ' + row.orderNo + '？', '提示', { type: 'warning' }).then(() =>
    delPurchase(row.id).then(() => { ElMessage.success('删除成功'); getList() }))
}
onMounted(() => {
  listSupplier({ pageSize: 200, status: '0' }).then(res => { supplierOptions.value = res.rows || [] })
  listProduct({ pageSize: 200, status: '0' }).then(res => { productOptions.value = res.rows || [] })
  getList()
})
</script>
