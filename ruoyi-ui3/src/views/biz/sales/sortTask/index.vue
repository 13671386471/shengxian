<template>
  <div class="app-container">
    <el-alert type="info" :closable="false" show-icon title="分拣任务生成即预占库存（只锁不扣）；录入实出数量后订单进入待发货，发货确认才扣实物并重算应收。" />
    <el-form :model="queryParams" :inline="true" style="margin-top:14px" label-width="80px">
      <el-form-item label="分拣单号"><el-input v-model="queryParams.taskNo" clearable style="width:170px" @keyup.enter="handleQuery" /></el-form-item>
      <el-form-item label="状态"><el-select v-model="queryParams.status" clearable style="width:140px"><el-option v-for="(v,k) in statusMap" :key="k" :label="v" :value="k" /></el-select></el-form-item>
      <el-form-item><el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button><el-button icon="Refresh" @click="resetQuery">重置</el-button></el-form-item>
    </el-form>
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="primary" plain icon="Plus" v-hasPermi="['biz:sort:add']" @click="openGenerate">生成分拣任务</el-button></el-col>
      <right-toolbar @queryTable="getList" />
    </el-row>
    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="分拣单号" prop="taskNo" width="170" />
      <el-table-column label="配送日期" width="130"><template #default="{row}">{{ (row.sortDate||'').slice(0,10) }}</template></el-table-column>
      <el-table-column label="状态" width="120" align="center"><template #default="{row}"><el-tag :type="tagMap[row.status]||'info'">{{ statusMap[row.status]||row.status }}</el-tag></template></el-table-column>
      <el-table-column label="明细数" prop="itemCount" width="90" align="right" />
      <el-table-column label="差异合计" width="120" align="right"><template #default="{row}">{{ formatQty(row.totalDiff) }}</template></el-table-column>
      <el-table-column label="分拣完成" width="170"><template #default="{row}">{{ row.sortTime||'—' }}</template></el-table-column>
      <el-table-column label="操作" width="200" align="center" fixed="right">
        <template #default="{row}">
          <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
          <el-button link type="warning" v-hasPermi="['biz:sort:submit']" :disabled="!['CREATED','SORTING'].includes(row.status)" @click="handleSubmit(row)">录入实出</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 生成 -->
    <el-dialog title="生成分拣任务并预占库存" v-model="genOpen" width="640px" append-to-body>
      <el-form label-width="100px">
        <el-form-item label="配送日期"><el-date-picker v-model="genForm.deliveryDate" type="date" value-format="YYYY-MM-DD" style="width:220px" /></el-form-item>
        <el-form-item label="待分拣订单"><el-select v-model="genForm.orderIds" multiple filterable style="width:100%" placeholder="不选则按配送日期自动匹配全部待分拣订单"><el-option v-for="o in waitOrders" :key="o.id" :label="o.orderNo+' · '+(o.customerName||'')" :value="o.id" /></el-select></el-form-item>
        <el-form-item label="配送员ID"><el-input-number v-model="genForm.deliveryUserId" :min="1" :controls="false" /></el-form-item>
      </el-form>
      <el-alert type="warning" :closable="false" title="预占会校验可用库存，不足时整单回滚；同一订单不可重复生成。" />
      <template #footer><el-button @click="genOpen=false">取消</el-button><el-button type="primary" :loading="submitting" @click="submitGenerate">生成并预占</el-button></template>
    </el-dialog>

    <!-- 详情 -->
    <el-dialog title="分拣任务明细" v-model="detailOpen" width="900px" append-to-body>
      <el-table :data="detailItems" border size="small">
        <el-table-column label="订单号" prop="orderNo" width="165" />
        <el-table-column label="客户" prop="customerName" min-width="120" />
        <el-table-column label="商品" prop="productName" min-width="140" />
        <el-table-column label="库区" prop="areaName" width="110" />
        <el-table-column label="理论" prop="orderBaseQty" width="100" align="right" />
        <el-table-column label="实出" prop="actualBaseQty" width="100" align="right" />
        <el-table-column label="称重差异" prop="diffBaseQty" width="110" align="right" />
      </el-table>
    </el-dialog>

    <!-- 实出录入 -->
    <el-dialog title="分拣实出录入（生成称重差异）" v-model="submitOpen" width="760px" append-to-body>
      <el-alert type="info" :closable="false" title="按录入单位填写实出数量，服务端换算为基本单位；此步骤不扣库存、不改应收。" />
      <el-table :data="submitItems" border size="small" style="margin-top:12px">
        <el-table-column label="商品" prop="productName" min-width="150" />
        <el-table-column label="订单" prop="orderNo" width="160" />
        <el-table-column label="理论(基本)" prop="orderBaseQty" width="110" align="right" />
        <el-table-column label="实出(录入单位)" width="180">
          <template #default="{row}"><el-input-number v-model="row.actualQty" :min="0" :precision="3" :controls="false" size="small" style="width:140px" /></template>
        </el-table-column>
      </el-table>
      <template #footer><el-button @click="submitOpen=false">取消</el-button><el-button type="primary" :loading="submitting" @click="submitActual">提交分拣结果</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listSortTask, getSortTask, generateSortTask, submitSortTask, listSalesOrder } from '@/api/biz/sales'
import { formatQty, requestNo } from '@/utils/biz/format'

const statusMap = { CREATED:'已创建', SORTING:'分拣中', DONE:'已完成', CANCELLED:'已取消' }
const tagMap = { CREATED:'info', SORTING:'primary', DONE:'success', CANCELLED:'info' }
const loading=ref(false), total=ref(0), list=ref([]), waitOrders=ref([]), detailItems=ref([]), submitItems=ref([])
const queryParams=reactive({pageNum:1,pageSize:10,taskNo:'',status:''})
const genOpen=ref(false), detailOpen=ref(false), submitOpen=ref(false), submitting=ref(false)
const genForm=reactive({deliveryDate:'',orderIds:[],deliveryUserId:null})
const currentTask=ref(null)

function getList(){ loading.value=true; listSortTask(queryParams).then(r=>{list.value=r.rows||[];total.value=r.total||0}).finally(()=>loading.value=false) }
function handleQuery(){queryParams.pageNum=1;getList()}
function resetQuery(){Object.assign(queryParams,{pageNum:1,taskNo:'',status:''});getList()}
function openGenerate(){
  Object.assign(genForm,{deliveryDate:'',orderIds:[],deliveryUserId:null})
  listSalesOrder({pageNum:1,pageSize:200,status:'WAIT_SORT'}).then(r=>waitOrders.value=r.rows||[])
  genOpen.value=true
}
async function submitGenerate(){
  if(!genForm.orderIds.length && !genForm.deliveryDate){ElMessage.warning('请选择订单或配送日期');return}
  submitting.value=true
  try{ await generateSortTask({requestNo:requestNo('PC_SORT'),...genForm}); ElMessage.success('分拣任务已生成并预占库存'); genOpen.value=false; getList() }
  finally{submitting.value=false}
}
function handleDetail(row){ getSortTask(row.id).then(r=>{ detailItems.value=r.data?.items||[]; detailOpen.value=true }) }
function handleSubmit(row){
  getSortTask(row.id).then(r=>{
    currentTask.value=row
    submitItems.value=(r.data?.items||[]).map(i=>({...i, actualQty:Number(i.actualBaseQty||0)}))
    submitOpen.value=true
  })
}
async function submitActual(){
  const items=submitItems.value.map(i=>({salesItemId:i.salesItemId,actualQty:i.actualQty}))
  if(!items.length){ElMessage.warning('无分拣明细');return}
  submitting.value=true
  try{ await submitSortTask(currentTask.value.id,{requestNo:requestNo('PC_SORT_SUBMIT'),items}); ElMessage.success('实出数量已录入，订单进入待发货'); submitOpen.value=false; getList() }
  finally{submitting.value=false}
}
onMounted(getList)
</script>
