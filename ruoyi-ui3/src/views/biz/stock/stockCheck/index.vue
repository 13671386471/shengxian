<template>
  <div class="app-container">
    <el-alert type="info" :closable="false" show-icon title="创建盘点即冻结涉及库区并生成账面快照；小程序扫码累加实盘数；提交时盘盈/盘亏分别调整库存并写流水，复盘另建单不改原单。" />
    <el-row :gutter="10" class="mb8" style="margin-top:14px"><el-col :span="1.5"><el-button type="primary" plain icon="Plus" v-hasPermi="['biz:check:add']" @click="openCreate">创建盘点任务</el-button></el-col><right-toolbar @queryTable="getList" /></el-row>
    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="盘点单号" prop="checkNo" width="170" />
      <el-table-column label="状态" width="110" align="center"><template #default="{row}"><el-tag :type="tagMap[row.status]||'info'">{{ statusMap[row.status]||row.status }}</el-tag></template></el-table-column>
      <el-table-column label="复盘" width="90" align="center"><template #default="{row}">{{ row.isRecheck==='Y'?'是':'否' }}</template></el-table-column>
      <el-table-column label="明细数" prop="itemCount" width="90" align="right" />
      <el-table-column label="盘盈合计" width="110" align="right"><template #default="{row}">{{ formatQty(row.totalGain) }}</template></el-table-column>
      <el-table-column label="盘亏合计" width="110" align="right"><template #default="{row}">{{ formatQty(row.totalLoss) }}</template></el-table-column>
      <el-table-column label="提交时间" prop="submitTime" width="170" />
      <el-table-column label="操作" width="260" align="center" fixed="right">
        <template #default="{row}">
          <el-button link type="primary" @click="handleDetail(row)">明细</el-button>
          <el-button link type="success" v-hasPermi="['biz:check:add']" :disabled="row.status!=='CHECKING'" @click="handleSubmit(row)">提交盘点</el-button>
          <el-button link type="warning" v-hasPermi="['biz:check:add']" :disabled="row.status!=='DONE'" @click="handleRecheck(row)">发起复盘</el-button>
          <el-button link type="danger" v-hasPermi="['biz:check:add']" :disabled="row.status!=='CHECKING'" @click="handleCancel(row)">取消</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" v-model:page="q.pageNum" v-model:limit="q.pageSize" @pagination="getList" />

    <el-dialog title="创建盘点任务" v-model="open" width="520px" append-to-body>
      <el-form label-width="90px">
        <el-form-item label="盘点库区"><el-select v-model="form.areaIds" multiple style="width:100%"><el-option v-for="a in areas" :key="a.id" :label="a.name+(a.frozen==='Y'?'（已冻结）':'')" :value="a.id" :disabled="a.frozen==='Y'" /></el-select></el-form-item>
        <el-form-item label="指定商品"><el-select v-model="form.productId" clearable filterable placeholder="全部商品" style="width:100%"><el-option v-for="p in products" :key="p.id" :label="p.name" :value="p.id" /></el-select></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <el-alert type="warning" :closable="false" title="创建后库区冻结，冻结期间禁止报损/调拨/发货/到货等库存变动。" />
      <template #footer><el-button @click="open=false">取消</el-button><el-button type="primary" :loading="submitting" @click="submit">创建并冻结</el-button></template>
    </el-dialog>

    <el-dialog title="盘点明细（账面 / 实盘 / 盈亏）" v-model="detailOpen" width="860px" append-to-body>
      <el-table :data="detail.items||[]" border size="small">
        <el-table-column label="商品" prop="productName" min-width="140" />
        <el-table-column label="条码" prop="barcode" width="140" />
        <el-table-column label="库区" prop="areaName" width="110" />
        <el-table-column label="账面" prop="bookQty" width="110" align="right" />
        <el-table-column label="实盘" prop="actualQty" width="110" align="right" />
        <el-table-column label="盘盈" prop="gainQty" width="100" align="right" />
        <el-table-column label="盘亏" prop="lossQty" width="100" align="right" />
      </el-table>
      <template #footer><el-button @click="detailOpen=false">关闭</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listStockCheck, getStockCheck, createStockCheck, submitStockCheck, recheckStockCheck, cancelStockCheck } from '@/api/biz/stock'
import { listProduct, listArea } from '@/api/biz/baseData'
import { formatQty, requestNo } from '@/utils/biz/format'
const statusMap={CHECKING:'盘点中',DONE:'已完成',CANCELLED:'已取消'}
const tagMap={CHECKING:'primary',DONE:'success',CANCELLED:'info'}
const loading=ref(false), total=ref(0), list=ref([]), products=ref([]), areas=ref([]), detail=ref({})
const q=reactive({pageNum:1,pageSize:10}), open=ref(false), detailOpen=ref(false), submitting=ref(false)
const form=reactive({areaIds:[],productId:null,remark:''})
function getList(){ loading.value=true; listStockCheck(q).then(r=>{list.value=r.rows||[];total.value=r.total||0}).finally(()=>loading.value=false) }
function openCreate(){ Object.assign(form,{areaIds:[],productId:null,remark:''}); open.value=true }
async function submit(){ if(!form.areaIds.length){ElMessage.warning('请选择盘点库区');return} submitting.value=true; try{ await createStockCheck({requestNo:requestNo('PC_CHECK'),...form}); ElMessage.success('盘点任务已创建，库区已冻结'); open.value=false; getList(); listArea({pageNum:1,pageSize:100}).then(r=>areas.value=r.rows||[]) } finally{submitting.value=false} }
function handleDetail(row){ getStockCheck(row.id).then(r=>{detail.value=r.data||{};detailOpen.value=true}) }
async function handleSubmit(row){ await ElMessageBox.confirm('提交后将按实盘数生成盈亏并调整库存、解冻库区，确认继续？','提交盘点',{type:'warning'}); await submitStockCheck(row.id,{requestNo:requestNo('PC_CHECK_SUBMIT')}); ElMessage.success('盘点已提交'); getList() }
async function handleRecheck(row){ await recheckStockCheck(row.id,{requestNo:requestNo('PC_RECHECK')}); ElMessage.success('复盘单已创建'); getList() }
async function handleCancel(row){ await ElMessageBox.confirm('取消盘点会解冻库区，确认？','取消盘点',{type:'warning'}); await cancelStockCheck(row.id,{}); ElMessage.success('已取消'); getList() }
onMounted(()=>{ listProduct({pageNum:1,pageSize:500}).then(r=>products.value=r.rows||[]); listArea({pageNum:1,pageSize:100}).then(r=>areas.value=r.rows||[]); getList() })
</script>
