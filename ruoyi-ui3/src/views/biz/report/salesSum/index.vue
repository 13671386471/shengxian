<template>
  <div class="app-container">
    <el-alert type="info" :closable="false" show-icon title="销售汇总按出库明细聚合；应收 = 行应收金额之和，毛利 = 应收 − 结转成本；业务员仅可见本人客户数据。" />
    <el-form :inline="true" style="margin-top:14px" label-width="80px">
      <el-form-item label="日期"><el-date-picker v-model="range" type="daterange" value-format="YYYY-MM-DD" start-placeholder="开始" end-placeholder="结束" style="width:240px" /></el-form-item>
      <el-form-item label="维度"><el-select v-model="q.dim" style="width:110px"><el-option label="按日" value="day" /><el-option label="按月" value="month" /><el-option label="按年" value="year" /></el-select></el-form-item>
      <el-form-item label="客户"><el-select v-model="q.customerId" clearable filterable placeholder="全部" style="width:170px"><el-option v-for="c in customers" :key="c.id" :label="c.name" :value="c.id" /></el-select></el-form-item>
      <el-form-item label="品类"><el-select v-model="q.category" clearable placeholder="全部" style="width:120px"><el-option v-for="c in categories" :key="c" :label="c" :value="c" /></el-select></el-form-item>
      <el-form-item><el-button type="primary" icon="Search" @click="getList">搜索</el-button><el-button icon="Refresh" @click="reset">重置</el-button><el-button v-hasPermi="['biz:report:export']" icon="Download" @click="doExport">导出销售明细</el-button></el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="期间" prop="period" min-width="120" />
      <el-table-column label="客户" prop="customer_name" min-width="150" />
      <el-table-column label="品类" prop="category" width="110" />
      <el-table-column label="业务员" prop="salesman_name" width="110" />
      <el-table-column label="出库单数" prop="out_count" width="110" align="right" />
      <el-table-column label="出库数量" prop="out_qty" width="130" align="right"><template #default="{row}">{{ formatQty(row.out_qty) }}</template></el-table-column>
      <el-table-column label="应收金额" prop="amount" width="140" align="right"><template #default="{row}">{{ formatAmount(row.amount) }}</template></el-table-column>
      <el-table-column label="结转成本" prop="cost_amount" width="140" align="right"><template #default="{row}">{{ formatAmount(row.cost_amount) }}</template></el-table-column>
      <el-table-column label="毛利" width="140" align="right"><template #default="{row}"><b>{{ formatAmount(Number(row.amount||0)-Number(row.cost_amount||0)) }}</b></template></el-table-column>
    </el-table>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { salesReport, downloadExport } from '@/api/biz/report'
import { listCustomer } from '@/api/biz/baseData'
import { formatAmount, formatQty } from '@/utils/biz/format'
const loading=ref(false), list=ref([]), customers=ref([]), range=ref([])
const categories=['蔬菜','肉禽','干货','调料']
const q=reactive({dim:'day',beginTime:null,endTime:null,customerId:null,category:null,salesmanId:null})
function getList(){ q.beginTime=range.value?.[0]||null; q.endTime=range.value?.[1]||null; loading.value=true
  salesReport(q).then(r=>list.value=r.data||[]).finally(()=>loading.value=false) }
function reset(){ range.value=[]; q.dim='day'; q.customerId=null; q.category=null; getList() }
async function doExport(){ try{ await downloadExport('sales',{beginTime:q.beginTime,endTime:q.endTime},'销售明细.xlsx'); ElMessage.success('导出成功') }catch(e){ ElMessage.error(e.message||'导出失败') } }
onMounted(()=>{ listCustomer({pageNum:1,pageSize:500,status:'0'}).then(r=>customers.value=r.rows||[]); getList() })
</script>
