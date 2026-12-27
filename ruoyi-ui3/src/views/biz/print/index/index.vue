<template>
  <div class="app-container">
    <el-alert type="info" :closable="false" show-icon title="单据打印：数据与导出/台账同源；四类单据均支持浏览器打印与另存 PDF。" />
    <el-form :inline="true" style="margin-top:14px" label-width="90px">
      <el-form-item label="单据类型"><el-select v-model="type" style="width:170px" @change="onTypeChange">
        <el-option label="销售订单" value="order" /><el-option label="销售出库单" value="out" />
        <el-option label="采购入库单" value="in" /><el-option label="客户对账单" value="statement" /></el-select></el-form-item>
      <el-form-item label="单据号"><el-select v-model="bizNo" filterable clearable placeholder="选择或输入" style="width:230px">
        <el-option v-for="o in options" :key="o.no" :label="o.no + (o.name?' · '+o.name:'')" :value="o.no" /></el-select></el-form-item>
      <el-form-item><el-button type="primary" icon="Search" @click="query">查询</el-button><el-button v-if="doc" type="success" icon="Printer" @click="print">打印</el-button></el-form-item>
    </el-form>
    <div v-if="doc" id="print-area" class="print-sheet">
      <h2 style="text-align:center">{{ title }}</h2>
      <div class="print-meta"><span>单号：{{ bizNo }}</span><span>打印时间：{{ now }}</span></div>
      <table class="print-table">
        <thead><tr><th v-for="h in headers" :key="h.label">{{ h.label }}</th></tr></thead>
        <tbody><tr v-for="(row,i) in rows" :key="i"><td v-for="h in headers" :key="h.label">{{ row[h.key] ?? '' }}</td></tr></tbody>
      </table>
      <div class="print-foot"><span>合计金额：{{ totalAmount }}</span><span>制表：系统</span><span>客户签收：____________</span></div>
    </div>
    <el-empty v-else description="请选择单据并查询" />
  </div>
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listStatement, getStatement } from '@/api/biz/report'
import { listSalesOrder, getSalesOrder, listStockOut } from '@/api/biz/sales'
import { listStockIn } from '@/api/biz/purchase'
import { formatAmount } from '@/utils/biz/format'
const type=ref('order'), bizNo=ref(null), options=ref([]), doc=ref(null)
const now=computed(()=>new Date().toLocaleString())
const title=computed(()=>({order:'销售订单',out:'销售出库单',in:'采购入库单',statement:'客户对账单'})[type.value])
const headers=computed(()=>({
  order:[{label:'商品',key:'productName'},{label:'数量',key:'orderQty'},{label:'单价',key:'salePrice'},{label:'金额',key:'lineAmount'}],
  out:[{label:'出库单号',key:'stockOutNo'},{label:'客户',key:'customerName'},{label:'出库时间',key:'outTime'},{label:'应收金额',key:'totalAmount'}],
  in:[{label:'入库单号',key:'stockInNo'},{label:'入库时间',key:'inTime'},{label:'供应商',key:'supplierName'}],
  statement:[{label:'订单号',key:'orderNo'},{label:'发货时间',key:'deliverTime'},{label:'应收',key:'receivableAmount'},{label:'已收',key:'receivedAmount'},{label:'未收',key:'unpaidAmount'}]
})[type.value])
const rows=ref([])
const totalAmount=computed(()=>{
  const key=type.value==='order'?'lineAmount':type.value==='out'?'totalAmount':type.value==='statement'?'receivableAmount':null
  return key?formatAmount(rows.value.reduce((s,r)=>s+Number(r[key]||0),0)):'—'
})
async function loadOptions(){
  if(type.value==='order'){ const r=await listSalesOrder({pageNum:1,pageSize:100}); options.value=(r.rows||[]).map(o=>({no:o.orderNo,name:o.customerName})) }
  else if(type.value==='out'){ const r=await listStockOut({pageNum:1,pageSize:100}); options.value=(r.rows||[]).map(o=>({no:o.stockOutNo,name:o.customerName})) }
  else if(type.value==='in'){ const r=await listStockIn({pageNum:1,pageSize:100}); options.value=(r.rows||[]).map(o=>({no:o.stockInNo})) }
  else { const r=await listStatement({pageNum:1,pageSize:100}); options.value=(r.rows||[]).map(o=>({no:o.statementNo,name:o.customerName})) }
}
function onTypeChange(){ bizNo.value=null; doc.value=null; rows.value=[]; loadOptions() }
async function query(){
  if(!bizNo.value){ ElMessage.warning('请选择单据号'); return }
  if(type.value==='order'){
    const all=await listSalesOrder({pageNum:1,pageSize:100}); const o=(all.rows||[]).find(x=>x.orderNo===bizNo.value)
    if(!o){ ElMessage.error('未找到该订单'); return }
    const d=await getSalesOrder(o.id); rows.value=(d.data?.items||[]); doc.value=d.data
  } else if(type.value==='statement'){
    const all=await listStatement({pageNum:1,pageSize:100}); const o=(all.rows||[]).find(x=>x.statementNo===bizNo.value)
    if(!o){ ElMessage.error('未找到该对账单'); return }
    const d=await getStatement(o.id); rows.value=(d.data?.items||[]).map(i=>({...i,receivableAmount:formatAmount(i.receivableAmount),receivedAmount:formatAmount(i.receivedAmount),unpaidAmount:formatAmount(i.unpaidAmount)})); doc.value=d.data
  } else if(type.value==='out'){
    const r=await listStockOut({pageNum:1,pageSize:100}); const o=(r.rows||[]).find(x=>x.stockOutNo===bizNo.value); if(!o)return ElMessage.error('未找到该出库单')
    rows.value=[{...o,totalAmount:formatAmount(o.totalAmount)}]; doc.value=o
  } else {
    const r=await listStockIn({pageNum:1,pageSize:100}); const o=(r.rows||[]).find(x=>x.stockInNo===bizNo.value); if(!o)return ElMessage.error('未找到该入库单')
    rows.value=[o]; doc.value=o
  }
}
function print(){ window.print() }
onMounted(loadOptions)
</script>
<style scoped>
.print-sheet{background:#fff;padding:24px;border:1px solid #e4e7ed;max-width:900px}
.print-meta,.print-foot{display:flex;justify-content:space-between;margin:12px 0;font-size:13px;color:#606266}
.print-table{width:100%;border-collapse:collapse;font-size:13px}
.print-table th,.print-table td{border:1px solid #dcdfe6;padding:8px 10px;text-align:left}
@media print{ .app-container>*{ display:none !important } #print-area{ display:block !important;position:absolute;left:0;top:0;width:100% } }
</style>
