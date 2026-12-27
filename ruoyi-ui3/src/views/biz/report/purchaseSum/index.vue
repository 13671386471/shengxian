<template>
  <div class="app-container">
    <el-alert type="info" :closable="false" show-icon title="采购汇总按到货登记聚合；金额 = 实际入库数量 × 入库单位成本，口径与 D-01 一致。" />
    <el-form :inline="true" style="margin-top:14px" label-width="80px">
      <el-form-item label="日期"><el-date-picker v-model="range" type="daterange" value-format="YYYY-MM-DD" start-placeholder="开始" end-placeholder="结束" style="width:240px" /></el-form-item>
      <el-form-item label="维度"><el-select v-model="q.dim" style="width:110px"><el-option label="按日" value="day" /><el-option label="按月" value="month" /><el-option label="按年" value="year" /></el-select></el-form-item>
      <el-form-item label="供应商"><el-select v-model="q.supplierId" clearable filterable placeholder="全部" style="width:170px"><el-option v-for="s in suppliers" :key="s.id" :label="s.name" :value="s.id" /></el-select></el-form-item>
      <el-form-item label="品类"><el-select v-model="q.category" clearable placeholder="全部" style="width:120px"><el-option v-for="c in categories" :key="c" :label="c" :value="c" /></el-select></el-form-item>
      <el-form-item><el-button type="primary" icon="Search" @click="getList">搜索</el-button><el-button icon="Refresh" @click="reset">重置</el-button><el-button v-hasPermi="['biz:report:export']" icon="Download" @click="doExport">导出入库明细</el-button></el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="list" border show-summary :summary-method="summary">
      <el-table-column label="期间" prop="period" min-width="120" />
      <el-table-column label="供应商" prop="supplier_name" min-width="150" />
      <el-table-column label="品类" prop="category" width="110" />
      <el-table-column label="到货笔数" prop="arrival_count" width="110" align="right" />
      <el-table-column label="入库数量" prop="in_qty" width="130" align="right"><template #default="{row}">{{ formatQty(row.in_qty) }}</template></el-table-column>
      <el-table-column label="采购金额" prop="amount" width="140" align="right"><template #default="{row}">{{ formatAmount(row.amount) }}</template></el-table-column>
    </el-table>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { purchaseReport, downloadExport } from '@/api/biz/report'
import { listSupplier } from '@/api/biz/baseData'
import { formatAmount, formatQty } from '@/utils/biz/format'
const loading=ref(false), list=ref([]), suppliers=ref([]), range=ref([])
const categories=['蔬菜','肉禽','干货','调料']
const q=reactive({dim:'day',beginTime:null,endTime:null,supplierId:null,category:null})
function getList(){ q.beginTime=range.value?.[0]||null; q.endTime=range.value?.[1]||null; loading.value=true
  purchaseReport(q).then(r=>list.value=r.data||[]).finally(()=>loading.value=false) }
function reset(){ range.value=[]; q.dim='day'; q.supplierId=null; q.category=null; getList() }
function summary({columns,data}){ return columns.map((c,i)=> i===0?'合计':(['in_qty','amount'].includes(c.property)?
  (c.property==='amount'?formatAmount(data.reduce((s,r)=>s+Number(r.amount||0),0)):formatQty(data.reduce((s,r)=>s+Number(r.in_qty||0),0))):'')) }
async function doExport(){ try{ await downloadExport('purchase',{beginTime:q.beginTime,endTime:q.endTime},'入库明细.xlsx'); ElMessage.success('导出成功') }catch(e){ ElMessage.error(e.message||'导出失败') } }
onMounted(()=>{ listSupplier({pageNum:1,pageSize:500}).then(r=>suppliers.value=r.rows||[]); getList() })
</script>
