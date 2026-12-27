<template>
  <div class="app-container">
    <el-alert type="info" :closable="false" show-icon title="发货确认同事务完成：释放锁定 → 扣实物并结转成本 → 按实出数量重算应收 → 生成 CK 出库单；接口幂等，重复点击不会二次扣减。" />
    <el-row :gutter="16" style="margin-top:14px">
      <el-col :span="14">
        <el-card shadow="never">
          <template #header><span>待发货订单（实出数量已录入）</span><el-button link type="primary" style="float:right" @click="loadWait">刷新</el-button></template>
          <el-table v-loading="loading" :data="waitList" border size="small" max-height="420">
            <el-table-column label="订单号" prop="orderNo" width="165" />
            <el-table-column label="客户" prop="customerName" min-width="110" />
            <el-table-column label="应收(预估)" width="110" align="right"><template #default="{row}">{{ formatAmount(row.receivableAmount) }}</template></el-table-column>
            <el-table-column label="操作" width="110" align="center">
              <template #default="{row}"><el-button link type="primary" v-hasPermi="['biz:stockOut:confirm']" @click="handleConfirm(row)">发货确认</el-button></template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card shadow="never">
          <template #header><span>销售出库单</span></template>
          <el-table :data="outList" border size="small" max-height="420" v-loading="outLoading">
            <el-table-column label="出库单号" prop="stockOutNo" min-width="150" />
            <el-table-column label="金额" width="100" align="right"><template #default="{row}">{{ formatAmount(row.totalAmount) }}</template></el-table-column>
            <el-table-column label="操作" width="70" align="center"><template #default="{row}"><el-button link type="primary" @click="handleDetail(row)">详情</el-button></template></el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog title="销售出库单详情（打印数据源）" v-model="detailOpen" width="820px" append-to-body>
      <el-descriptions :column="3" border size="small" v-if="detail.stockOutNo">
        <el-descriptions-item label="出库单号">{{ detail.stockOutNo }}</el-descriptions-item>
        <el-descriptions-item label="关联订单">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="客户">{{ detail.customerName }}</el-descriptions-item>
        <el-descriptions-item label="出库时间">{{ detail.outTime }}</el-descriptions-item>
        <el-descriptions-item label="应收金额">{{ formatAmount(detail.totalAmount) }}</el-descriptions-item>
        <el-descriptions-item label="操作人">{{ detail.operatorId }}</el-descriptions-item>
      </el-descriptions>
      <el-divider content-position="left">出库明细（含成本结转）</el-divider>
      <el-table :data="detail.items||[]" border size="small">
        <el-table-column label="商品" prop="productName" min-width="140" />
        <el-table-column label="库区" prop="areaName" width="100" />
        <el-table-column label="出库数量" prop="outQty" width="110" align="right" />
        <el-table-column label="单位成本" width="110" align="right"><template #default="{row}">{{ Number(row.unitCost).toFixed(4) }}</template></el-table-column>
        <el-table-column label="结转成本" width="110" align="right"><template #default="{row}">{{ formatAmount(row.costAmount) }}</template></el-table-column>
        <el-table-column label="行应收" width="110" align="right"><template #default="{row}">{{ formatAmount(row.lineAmount) }}</template></el-table-column>
      </el-table>
      <template #footer><el-button @click="detailOpen=false">关闭</el-button><el-button type="primary" @click="doPrint">打印</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listSalesOrder, confirmStockOut, getStockOut } from '@/api/biz/sales'
import { formatAmount, requestNo } from '@/utils/biz/format'

const loading=ref(false), outLoading=ref(false), waitList=ref([]), outList=ref([])
const detailOpen=ref(false), detail=ref({})

function loadWait(){ loading.value=true; listSalesOrder({pageNum:1,pageSize:200,status:'WAIT_DELIVERY'}).then(r=>waitList.value=r.rows||[]).finally(()=>loading.value=false) }
function loadOut(){ outLoading.value=true; import('@/utils/request').then(({default:request})=>request({url:'/api/pc/stockOut',method:'get',params:{pageNum:1,pageSize:100}})).then(r=>outList.value=r.rows||[]).finally(()=>outLoading.value=false) }
async function handleConfirm(row){
  await ElMessageBox.confirm(`确认对订单 ${row.orderNo} 发货？将释放预占、扣减实物并按实出数量重算应收。`,'发货确认',{type:'warning'})
  const r=await confirmStockOut({requestNo:requestNo('PC_DELIVER'),salesId:row.id})
  ElMessage.success('发货成功，出库单 '+(r.data?.stockOutNo||''))
  loadWait(); loadOut()
}
function handleDetail(row){ getStockOut(row.id).then(r=>{detail.value=r.data||{};detailOpen.value=true}) }
function doPrint(){ window.print() }
onMounted(()=>{loadWait();loadOut()})
</script>
