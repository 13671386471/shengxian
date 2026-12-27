<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="订单号"><el-input v-model="queryParams.orderNo" placeholder="XS..." clearable style="width:170px" @keyup.enter="handleQuery" /></el-form-item>
      <el-form-item label="客户"><el-select v-model="queryParams.customerId" clearable filterable placeholder="全部" style="width:180px"><el-option v-for="c in customers" :key="c.id" :label="c.name" :value="c.id" /></el-select></el-form-item>
      <el-form-item label="状态"><el-select v-model="queryParams.status" clearable placeholder="全部" style="width:150px"><el-option v-for="(v,k) in statusMap" :key="k" :label="v" :value="k" /></el-select></el-form-item>
      <el-form-item label="结算"><el-select v-model="queryParams.settlementStatus" clearable placeholder="全部" style="width:130px"><el-option v-for="(v,k) in settleMap" :key="k" :label="v" :value="k" /></el-select></el-form-item>
      <el-form-item label="下单日期"><el-date-picker v-model="dateRange" type="daterange" value-format="YYYY-MM-DD" range-separator="至" start-placeholder="开始" end-placeholder="结束" style="width:240px" /></el-form-item>
      <el-form-item><el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button><el-button icon="Refresh" @click="resetQuery">重置</el-button></el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="primary" plain icon="Plus" v-hasPermi="['biz:sales:order:add']" @click="handleAdd">后台开单</el-button></el-col>
      <el-col :span="1.5"><el-button plain icon="Sort" @click="$router.push('/biz/sales/sortTask')">分拣任务</el-button></el-col>
      <el-col :span="1.5"><el-button plain icon="Van" @click="$router.push('/biz/sales/stockOut')">发货出库</el-button></el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="订单号" prop="orderNo" width="170" />
      <el-table-column label="客户" prop="customerName" min-width="130" />
      <el-table-column label="来源" width="90" align="center"><template #default="{row}">{{ row.source === 'MINI' ? '小程序' : '后台' }}</template></el-table-column>
      <el-table-column label="状态" width="120" align="center"><template #default="{row}"><el-tag :type="statusTag[row.status]||'info'">{{ statusMap[row.status]||row.status }}</el-tag></template></el-table-column>
      <el-table-column label="应收" width="110" align="right"><template #default="{row}">{{ formatAmount(row.receivableAmount) }}</template></el-table-column>
      <el-table-column label="已收" width="110" align="right"><template #default="{row}">{{ formatAmount(row.paidAmount) }}</template></el-table-column>
      <el-table-column label="欠款" width="110" align="right"><template #default="{row}"><b :style="{color:Number(row.unpaidAmount)>0?'#f56c6c':'#67c23a'}">{{ formatAmount(row.unpaidAmount) }}</b></template></el-table-column>
      <el-table-column label="结算" width="100" align="center"><template #default="{row}"><el-tag size="small" :type="settleTag[row.settlementStatus]||'info'">{{ settleMap[row.settlementStatus]||row.settlementStatus }}</el-tag></template></el-table-column>
      <el-table-column label="操作" width="280" align="center" fixed="right">
        <template #default="{row}">
          <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
          <el-button link type="warning" v-hasPermi="['biz:sales:order:add']" :disabled="!['WAIT_AUDIT','WAIT_SORT'].includes(row.status)" @click="handlePrice(row)">改价</el-button>
          <el-button link type="primary" v-hasPermi="['biz:sales:order:add']" :disabled="row.status!=='WAIT_AUDIT'" @click="handleAudit(row)">审核</el-button>
          <el-button link type="danger" v-hasPermi="['biz:sales:order:cancel']" :disabled="!['WAIT_AUDIT','WAIT_SORT','SORTING','WAIT_DELIVERY'].includes(row.status)" @click="handleCancel(row)">取消</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 开单 -->
    <el-dialog :title="title" v-model="open" width="940px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" inline label-width="90px">
        <el-form-item label="客户" prop="customerId"><el-select v-model="form.customerId" filterable placeholder="请选择" style="width:220px" @change="onCustomerChange"><el-option v-for="c in customers" :key="c.id" :label="c.name+'（'+(c.level||'-')+'级）'" :value="c.id" /></el-select></el-form-item>
        <el-form-item label="配送日期"><el-date-picker v-model="form.deliveryDate" type="date" value-format="YYYY-MM-DD" style="width:200px" /></el-form-item>
        <el-form-item label="优惠金额"><el-input-number v-model="form.discountAmount" :min="0" :precision="2" :controls="false" style="width:130px" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" style="width:200px" /></el-form-item>
      </el-form>
      <el-divider content-position="left">订单明细（单价自动带出三级报价，可人工改价并留痕）</el-divider>
      <el-form :model="line" inline>
        <el-form-item label="商品"><el-select v-model="line.productId" filterable placeholder="请选择商品" style="width:220px" @change="onProductChange"><el-option v-for="p in products" :key="p.id" :label="p.name+(p.spec?' / '+p.spec:'')" :value="p.id" /></el-select></el-form-item>
        <el-form-item label="单位"><el-select v-model="line.unit" style="width:100px"><el-option v-for="u in unitOptions" :key="u" :label="u" :value="u" /></el-select></el-form-item>
        <el-form-item label="数量"><el-input-number v-model="line.orderQty" :min="0" :precision="3" :controls="false" style="width:110px" /></el-form-item>
        <el-form-item label="单价"><el-input-number v-model="line.salePrice" :min="0" :precision="2" :controls="false" style="width:110px" /></el-form-item>
        <el-form-item><el-button type="primary" plain icon="Plus" @click="addLine">添加明细</el-button></el-form-item>
      </el-form>
      <el-alert v-if="priceTip" type="success" :closable="false" :title="priceTip" style="margin-bottom:10px" />
      <el-table :data="form.items" border size="small" max-height="240">
        <el-table-column label="商品" min-width="150"><template #default="{row}">{{ productName(row.productId) }}</template></el-table-column>
        <el-table-column label="单位" prop="unit" width="90" />
        <el-table-column label="换算率" width="100" align="right"><template #default="{row}">{{ row.convertRate }}</template></el-table-column>
        <el-table-column label="数量" prop="orderQty" width="100" align="right" />
        <el-table-column label="单价" width="100" align="right"><template #default="{row}">{{ formatAmount(row.salePrice) }}</template></el-table-column>
        <el-table-column label="预估金额" width="110" align="right"><template #default="{row}">{{ formatAmount((row.orderQty||0)*(row.salePrice||0)) }}</template></el-table-column>
        <el-table-column label="操作" width="70" align="center"><template #default="{$index}"><el-button link type="danger" @click="form.items.splice($index,1)">移除</el-button></template></el-table-column>
      </el-table>
      <div style="text-align:right;margin-top:10px">预估应收：<b>{{ formatAmount(preAmount) }}</b>（发货后按实出数量重算）</div>
      <template #footer><el-button @click="open=false">取消</el-button><el-button type="primary" :loading="submitting" @click="submitForm">提交订单</el-button></template>
    </el-dialog>

    <!-- 详情 -->
    <el-dialog title="订单详情" v-model="detailOpen" width="900px" append-to-body>
      <el-descriptions :column="3" border size="small" v-if="detail.orderNo">
        <el-descriptions-item label="订单号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="客户">{{ detail.customerName }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statusMap[detail.status] }}</el-descriptions-item>
        <el-descriptions-item label="来源">{{ detail.source==='MINI'?'小程序':'后台' }}</el-descriptions-item>
        <el-descriptions-item label="配送日期">{{ detail.deliveryDate||'—' }}</el-descriptions-item>
        <el-descriptions-item label="发货时间">{{ detail.deliverTime||'—' }}</el-descriptions-item>
        <el-descriptions-item label="应收">{{ formatAmount(detail.receivableAmount) }}</el-descriptions-item>
        <el-descriptions-item label="已收">{{ formatAmount(detail.paidAmount) }}</el-descriptions-item>
        <el-descriptions-item label="欠款">{{ formatAmount(detail.unpaidAmount) }}</el-descriptions-item>
        <el-descriptions-item label="取消原因">{{ detail.cancelReason||'—' }}</el-descriptions-item>
        <el-descriptions-item label="配送备注">{{ detail.deliveryRemark||'—' }}</el-descriptions-item>
        <el-descriptions-item label="结算">{{ settleMap[detail.settlementStatus] }}</el-descriptions-item>
      </el-descriptions>
      <el-divider content-position="left">订单明细（含分拣实出与预占）</el-divider>
      <el-table :data="detail.items||[]" border size="small">
        <el-table-column label="商品" prop="productName" min-width="140" />
        <el-table-column label="单位" prop="unit" width="80" />
        <el-table-column label="下单" prop="orderQty" width="90" align="right" />
        <el-table-column label="实出" width="90" align="right"><template #default="{row}">{{ row.actualQty??'—' }}</template></el-table-column>
        <el-table-column label="单价" width="100" align="right"><template #default="{row}">{{ formatAmount(row.salePrice) }}</template></el-table-column>
        <el-table-column label="行金额" width="110" align="right"><template #default="{row}">{{ formatAmount(row.lineAmount) }}</template></el-table-column>
        <el-table-column label="锁定" width="100" align="right"><template #default="{row}">{{ formatQty(row.lockedQty) }}</template></el-table-column>
      </el-table>
    </el-dialog>

    <!-- 改价 -->
    <el-dialog title="人工改价（留痕）" v-model="priceOpen" width="480px" append-to-body>
      <el-form label-width="90px">
        <el-form-item label="订单明细"><el-select v-model="priceForm.itemId" style="width:100%"><el-option v-for="i in priceItems" :key="i.id" :label="(i.productName||i.productId)+' 现价 '+formatAmount(i.salePrice)" :value="i.id" /></el-select></el-form-item>
        <el-form-item label="新单价"><el-input-number v-model="priceForm.salePrice" :min="0" :precision="2" :controls="false" /></el-form-item>
        <el-form-item label="改价原因"><el-input v-model="priceForm.reason" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="priceOpen=false">取消</el-button><el-button type="primary" @click="submitPrice">确定</el-button></template>
    </el-dialog>

    <!-- 取消 -->
    <el-dialog title="取消订单（自动释放预占）" v-model="cancelOpen" width="440px" append-to-body>
      <el-form label-width="90px"><el-form-item label="取消原因"><el-input v-model="cancelReason" type="textarea" :rows="3" /></el-form-item></el-form>
      <template #footer><el-button @click="cancelOpen=false">取消</el-button><el-button type="danger" @click="submitCancel">确定取消</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listSalesOrder, getSalesOrder, addSalesOrder, cancelSalesOrder, changeSalesPrice, auditSalesOrder } from '@/api/biz/sales'
import { listCustomer, listProduct, matchPrice } from '@/api/biz/baseData'
import { formatAmount, formatQty, requestNo } from '@/utils/biz/format'

const statusMap = { WAIT_AUDIT:'待审核', WAIT_SORT:'待分拣', SORTING:'分拣中', WAIT_DELIVERY:'待发货', DELIVERING:'配送中', COMPLETED:'已完成', CANCELLED:'已取消' }
const statusTag = { WAIT_AUDIT:'warning', WAIT_SORT:'warning', SORTING:'primary', WAIT_DELIVERY:'primary', DELIVERING:'success', COMPLETED:'success', CANCELLED:'info' }
const settleMap = { UNPAID:'未收款', PARTIAL:'部分收款', PAID:'已结清' }
const settleTag = { UNPAID:'danger', PARTIAL:'warning', PAID:'success' }

const loading = ref(false), showSearch = ref(true), total = ref(0), list = ref([])
const customers = ref([]), products = ref([]), dateRange = ref([])
const queryParams = reactive({ pageNum:1, pageSize:10, orderNo:'', customerId:null, status:'', settlementStatus:'' })
const open = ref(false), title = ref(''), submitting = ref(false), priceTip = ref('')
const detailOpen = ref(false), detail = ref({})
const priceOpen = ref(false), priceItems = ref([]), priceForm = reactive({ orderId:null, itemId:null, salePrice:0, reason:'' })
const cancelOpen = ref(false), cancelReason = ref(''), cancelId = ref(null)
const formRef = ref()
const form = reactive({ customerId:null, deliveryDate:'', discountAmount:0, remark:'', items:[] })
const line = reactive({ productId:null, unit:'', orderQty:1, salePrice:null, convertRate:1 })
const unitOptions = computed(() => { const p = products.value.find(x=>x.id===line.productId); return p ? [p.baseUnit, p.auxUnit].filter(Boolean) : [] })
const preAmount = computed(() => Math.max(0, form.items.reduce((s,i)=>s+Number(i.orderQty||0)*Number(i.salePrice||0),0) - Number(form.discountAmount||0)))
const rules = { customerId:[{ required:true, message:'请选择客户', trigger:'change' }] }

function getList() {
  loading.value = true
  const q = { ...queryParams }
  if (dateRange.value?.length===2) { q['params[beginTime]']=dateRange.value[0]; q['params[endTime]']=dateRange.value[1] }
  listSalesOrder(q).then(res => { list.value = res.rows||[]; total.value = res.total||0 }).finally(()=>loading.value=false)
}
function handleQuery() { queryParams.pageNum=1; getList() }
function resetQuery() { Object.assign(queryParams,{pageNum:1,orderNo:'',customerId:null,status:'',settlementStatus:''}); dateRange.value=[]; getList() }
function loadOptions() {
  listCustomer({pageNum:1,pageSize:500,status:'0'}).then(r=>customers.value=r.rows||[])
  listProduct({pageNum:1,pageSize:500,status:'0'}).then(r=>products.value=r.rows||[])
}
onMounted(()=>{ loadOptions(); getList() })

function handleAdd() {
  Object.assign(form,{customerId:null,deliveryDate:'',discountAmount:0,remark:'',items:[]})
  Object.assign(line,{productId:null,unit:'',orderQty:1,salePrice:null,convertRate:1})
  priceTip.value=''; title.value='后台开单'; open.value=true
}
function productName(id) { const p=products.value.find(x=>x.id===id); return p?p.name:id }
function onCustomerChange() { priceTip.value=''; }
async function onProductChange(id) {
  const p = products.value.find(x=>x.id===id)
  if (!p) return
  line.unit = p.auxUnit || p.baseUnit
  line.convertRate = p.convertRate || 1
  line.salePrice = null
  if (!form.customerId) { priceTip.value='请先选择客户再带出报价'; return }
  try {
    const r = (await matchPrice(form.customerId, id)).data || {}
    line.salePrice = Number(r.sale_price)
    priceTip.value = `命中${r.target_type==='CUSTOMER'?'客户专属':r.target_type==='LEVEL'?'客户等级':'默认'}报价 ${formatAmount(line.salePrice)}；如需改价可修改单价后添加，服务端会留痕`
  } catch (e) { priceTip.value='该商品暂无有效报价，可手工指定单价' }
}
function addLine() {
  if (!line.productId || !line.orderQty || line.salePrice==null) { ElMessage.warning('请选择商品、数量与单价'); return }
  if (form.items.some(i=>i.productId===line.productId)) { ElMessage.warning('同一商品请勿重复添加'); return }
  form.items.push({ productId:line.productId, unit:line.unit, convertRate:line.convertRate, orderQty:line.orderQty, salePrice:line.salePrice })
  line.productId=null; line.salePrice=null; line.orderQty=1
}
async function submitForm() {
  await formRef.value?.validate()
  if (!form.items.length) { ElMessage.warning('请添加订单明细'); return }
  submitting.value=true
  try {
    await addSalesOrder({ requestNo:requestNo('PC_SO'), ...form, items:form.items.map(i=>({...i})) })
    ElMessage.success('订单创建成功'); open.value=false; getList()
  } finally { submitting.value=false }
}
function handleDetail(row) { getSalesOrder(row.id).then(r=>{ detail.value=r.data||{}; detailOpen.value=true }) }
function handlePrice(row) {
  getSalesOrder(row.id).then(r=>{ priceItems.value=(r.data?.items||[]).map(i=>({...i})); priceForm.orderId=row.id; priceForm.itemId=priceItems.value[0]?.id; priceForm.salePrice=priceItems.value[0]?.salePrice||0; priceForm.reason=''; priceOpen.value=true })
}
async function submitPrice() {
  if (!priceForm.itemId) return
  await changeSalesPrice({ requestNo:requestNo('PC_PRICE'), itemId:priceForm.itemId, salePrice:priceForm.salePrice, reason:priceForm.reason })
  ElMessage.success('改价成功并已留痕'); priceOpen.value=false; getList()
}
async function handleAudit(row) {
  await auditSalesOrder(row.id, { requestNo:requestNo('PC_AUDIT') })
  ElMessage.success('审核通过'); getList()
}
function handleCancel(row) { cancelId.value=row.id; cancelReason.value=''; cancelOpen.value=true }
async function submitCancel() {
  if (!cancelReason.value.trim()) { ElMessage.warning('请填写取消原因'); return }
  await cancelSalesOrder(cancelId.value,{ requestNo:requestNo('PC_CANCEL'), cancelReason:cancelReason.value })
  ElMessage.success('订单已取消，预占已释放'); cancelOpen.value=false; getList()
}
</script>
