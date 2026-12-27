<template>
  <div class="app-container">
    <el-alert type="info" :closable="false" show-icon title="欠款 = 应收 − 累计收款（订单不落实收字段）；到期日 = 最近发货确认日 + 客户账期天数。" />
    <el-form :inline="true" style="margin-top:14px" label-width="80px">
      <el-form-item label="客户"><el-select v-model="q.customerId" clearable filterable placeholder="全部" style="width:190px"><el-option v-for="c in customers" :key="c.id" :label="c.name" :value="c.id" /></el-select></el-form-item>
      <el-form-item><el-button type="primary" icon="Search" @click="getList">搜索</el-button><el-button icon="Refresh" @click="()=>{q.customerId=null;getList()}">重置</el-button><el-button v-hasPermi="['biz:report:export']" icon="Download" @click="doExport">导出收款明细</el-button></el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="客户" prop="customer_name" min-width="150" />
      <el-table-column label="等级" prop="level" width="110" />
      <el-table-column label="账期(天)" prop="credit_days" width="100" align="right" />
      <el-table-column label="订单数" prop="order_count" width="100" align="right" />
      <el-table-column label="应收" prop="receivable_amount" width="140" align="right"><template #default="{row}">{{ formatAmount(row.receivable_amount) }}</template></el-table-column>
      <el-table-column label="已收" prop="paid_amount" width="140" align="right"><template #default="{row}">{{ formatAmount(row.paid_amount) }}</template></el-table-column>
      <el-table-column label="欠款" width="150" align="right"><template #default="{row}"><b style="color:#f56c6c">{{ formatAmount(row.unpaid_amount) }}</b></template></el-table-column>
      <el-table-column label="最近发货" prop="last_deliver_time" width="170" />
      <el-table-column label="到期日" prop="due_date" width="150"><template #default="{row}"><el-tag :type="overdue(row.due_date)?'danger':'info'">{{ overdue(row.due_date)?'已逾期':'未到期' }}</el-tag> {{ String(row.due_date||'').slice(0,10) }}</template></el-table-column>
    </el-table>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { debtReport, downloadExport } from '@/api/biz/report'
import { listCustomer } from '@/api/biz/baseData'
import { formatAmount } from '@/utils/biz/format'
const loading=ref(false), list=ref([]), customers=ref([])
const q=reactive({customerId:null,salesmanId:null})
function overdue(d){ return d && String(d).slice(0,10) < new Date().toISOString().slice(0,10) }
function getList(){ loading.value=true; debtReport(q).then(r=>list.value=r.data||[]).finally(()=>loading.value=false) }
async function doExport(){ try{ await downloadExport('payment',{},'收款明细.xlsx'); ElMessage.success('导出成功') }catch(e){ ElMessage.error(e.message||'导出失败') } }
onMounted(()=>{ listCustomer({pageNum:1,pageSize:500,status:'0'}).then(r=>customers.value=r.rows||[]); getList() })
</script>
