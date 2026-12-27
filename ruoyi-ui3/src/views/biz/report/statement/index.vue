<template>
  <div class="app-container">
    <el-alert type="info" :closable="false" show-icon title="对账单按客户 + 自然月生成（DZ 单号，同客户同账期唯一）；D-03：期末欠款 = 期初欠款 + 本期应收 − 本期收款。" />
    <el-form :inline="true" style="margin-top:14px" label-width="80px">
      <el-form-item label="客户"><el-select v-model="q.customerId" clearable filterable placeholder="全部" style="width:190px"><el-option v-for="c in customers" :key="c.id" :label="c.name" :value="c.id" /></el-select></el-form-item>
      <el-form-item label="账期"><el-input v-model="q.period" placeholder="yyyy-MM" style="width:130px" /></el-form-item>
      <el-form-item><el-button type="primary" icon="Search" @click="getList">搜索</el-button><el-button icon="Refresh" @click="()=>{q.customerId=null;q.period='';getList()}">重置</el-button>
        <el-button v-hasPermi="['biz:statement:add']" type="success" icon="Plus" @click="openGen">生成对账单</el-button>
        <el-button v-hasPermi="['biz:report:export']" icon="Download" @click="doExport">导出销售订单</el-button></el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="对账单号" prop="statementNo" width="170" />
      <el-table-column label="客户" prop="customerName" min-width="140" />
      <el-table-column label="账期" prop="period" width="110" />
      <el-table-column label="期初欠款" prop="beginAmount" width="130" align="right"><template #default="{row}">{{ formatAmount(row.beginAmount) }}</template></el-table-column>
      <el-table-column label="本期应收" prop="occurredAmount" width="130" align="right"><template #default="{row}">{{ formatAmount(row.occurredAmount) }}</template></el-table-column>
      <el-table-column label="本期收款" prop="receivedAmount" width="130" align="right"><template #default="{row}">{{ formatAmount(row.receivedAmount) }}</template></el-table-column>
      <el-table-column label="期末欠款" width="140" align="right"><template #default="{row}"><b>{{ formatAmount(row.endAmount) }}</b></template></el-table-column>
      <el-table-column label="订单数" prop="salesOrderCount" width="100" align="right" />
      <el-table-column label="操作" width="120" fixed="right"><template #default="{row}"><el-button link type="primary" @click="openDetail(row)">查看明细</el-button></template></el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" v-model:page="q.pageNum" v-model:limit="q.pageSize" @pagination="getList" />

    <el-dialog v-model="genOpen" title="生成对账单" width="420px">
      <el-form label-width="90px">
        <el-form-item label="客户" required><el-select v-model="gen.customerId" filterable placeholder="请选择" style="width:100%"><el-option v-for="c in customers" :key="c.id" :label="c.name" :value="c.id" /></el-select></el-form-item>
        <el-form-item label="账期" required><el-date-picker v-model="gen.period" type="month" value-format="YYYY-MM" placeholder="选择月份" style="width:100%" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="genOpen=false">取消</el-button><el-button type="primary" @click="submitGen">生成</el-button></template>
    </el-dialog>

    <el-dialog v-model="detailOpen" title="对账单明细" width="820px">
      <template v-if="detail.id">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="单号">{{ detail.statementNo }}</el-descriptions-item>
          <el-descriptions-item label="客户">{{ detail.customerName }}</el-descriptions-item>
          <el-descriptions-item label="账期">{{ detail.period }}</el-descriptions-item>
          <el-descriptions-item label="期初欠款">{{ formatAmount(detail.beginAmount) }}</el-descriptions-item>
          <el-descriptions-item label="本期应收">+ {{ formatAmount(detail.occurredAmount) }}</el-descriptions-item>
          <el-descriptions-item label="本期收款">− {{ formatAmount(detail.receivedAmount) }}</el-descriptions-item>
          <el-descriptions-item label="期末欠款（D-03）"><b>{{ formatAmount(detail.endAmount) }}</b></el-descriptions-item>
        </el-descriptions>
        <el-alert style="margin:12px 0" :closable="false" :type="d03?'success':'error'" :title="d03?'D-03 恒等式校验通过':'D-03 恒等式不一致，请核查'" />
        <el-table :data="detail.items||[]" border max-height="360">
          <el-table-column label="订单号" prop="orderNo" width="170" />
          <el-table-column label="发货时间" prop="deliverTime" width="170" />
          <el-table-column label="应收" prop="receivableAmount" width="130" align="right"><template #default="{row}">{{ formatAmount(row.receivableAmount) }}</template></el-table-column>
          <el-table-column label="已收" prop="receivedAmount" width="130" align="right"><template #default="{row}">{{ formatAmount(row.receivedAmount) }}</template></el-table-column>
          <el-table-column label="未收" prop="unpaidAmount" width="130" align="right"><template #default="{row}">{{ formatAmount(row.unpaidAmount) }}</template></el-table-column>
        </el-table>
      </template>
    </el-dialog>
  </div>
</template>
<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listStatement, getStatement, generateStatement, downloadExport } from '@/api/biz/report'
import { listCustomer } from '@/api/biz/baseData'
import { formatAmount, requestNo } from '@/utils/biz/format'
const loading=ref(false), total=ref(0), list=ref([]), customers=ref([])
const genOpen=ref(false), detailOpen=ref(false), detail=ref({})
const q=reactive({pageNum:1,pageSize:10,customerId:null,period:''})
const gen=reactive({customerId:null,period:null})
const d03=computed(()=>{ const d=detail.value; if(!d.id) return false
  return Math.abs(Number(d.beginAmount||0)+Number(d.occurredAmount||0)-Number(d.receivedAmount||0)-Number(d.endAmount||0))<0.005 })
function getList(){ loading.value=true; listStatement(q).then(r=>{list.value=r.rows||[];total.value=r.total||0}).finally(()=>loading.value=false) }
function openGen(){ gen.customerId=null; gen.period=null; genOpen.value=true }
async function submitGen(){
  if(!gen.customerId||!gen.period){ ElMessage.warning('请选择客户与账期'); return }
  await generateStatement({customerId:gen.customerId,period:gen.period,requestNo:requestNo('PC_DZ')})
  ElMessage.success('对账单已生成'); genOpen.value=false; getList()
}
function openDetail(row){ getStatement(row.id).then(r=>{detail.value=r.data||{};detailOpen.value=true}) }
async function doExport(){ try{ await downloadExport('order',{},'销售订单.xlsx'); ElMessage.success('导出成功') }catch(e){ ElMessage.error(e.message||'导出失败') } }
onMounted(()=>{ listCustomer({pageNum:1,pageSize:500,status:'0'}).then(r=>customers.value=r.rows||[]); getList() })
</script>
