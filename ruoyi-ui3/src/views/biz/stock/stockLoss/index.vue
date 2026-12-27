<template>
  <div class="app-container">
    <el-alert type="info" :closable="false" show-icon title="报损按基本单位扣减实物库存，统一走库存变动入口并写 LOSS 流水；库区盘点冻结期间不可报损。" />
    <el-row :gutter="10" class="mb8" style="margin-top:14px"><el-col :span="1.5"><el-button type="primary" plain icon="Plus" v-hasPermi="['biz:loss:add']" @click="openForm">新增报损</el-button></el-col><right-toolbar @queryTable="getList" /></el-row>
    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="报损单号" prop="lossNo" width="170" />
      <el-table-column label="商品" prop="productName" min-width="140" />
      <el-table-column label="库区" prop="areaName" width="110" />
      <el-table-column label="数量" width="110" align="right"><template #default="{row}">{{ formatQty(row.lossQty) }} {{ row.baseUnit }}</template></el-table-column>
      <el-table-column label="原因" prop="lossReason" min-width="130" />
      <el-table-column label="环节" width="130"><template #default="{row}">{{ row.lossStage==='ARRIVAL_LOSS'?'到货损耗':'库存报损' }}</template></el-table-column>
      <el-table-column label="创建时间" prop="createTime" width="170" />
    </el-table>
    <pagination v-show="total>0" :total="total" v-model:page="q.pageNum" v-model:limit="q.pageSize" @pagination="getList" />
    <el-dialog title="新增报损单" v-model="open" width="520px" append-to-body>
      <el-form label-width="90px">
        <el-form-item label="商品"><el-select v-model="form.productId" filterable style="width:100%"><el-option v-for="p in products" :key="p.id" :label="p.name" :value="p.id" /></el-select></el-form-item>
        <el-form-item label="库区"><el-select v-model="form.areaId" style="width:100%"><el-option v-for="a in areas" :key="a.id" :label="a.name+(a.frozen==='Y'?'（盘点冻结）':'')" :value="a.id" /></el-select></el-form-item>
        <el-form-item label="报损数量"><el-input-number v-model="form.lossQty" :min="0.001" :precision="3" :controls="false" style="width:100%" /><div class="tip">按基本单位录入</div></el-form-item>
        <el-form-item label="报损原因"><el-input v-model="form.lossReason" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="open=false">取消</el-button><el-button type="primary" :loading="submitting" @click="submit">提交报损</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listStockLoss, addStockLoss } from '@/api/biz/stock'
import { listProduct, listArea } from '@/api/biz/baseData'
import { formatQty, requestNo } from '@/utils/biz/format'
const loading=ref(false), total=ref(0), list=ref([]), products=ref([]), areas=ref([])
const q=reactive({pageNum:1,pageSize:10}), open=ref(false), submitting=ref(false)
const form=reactive({productId:null,areaId:null,lossQty:1,lossReason:'',remark:''})
function getList(){ loading.value=true; listStockLoss(q).then(r=>{list.value=r.rows||[];total.value=r.total||0}).finally(()=>loading.value=false) }
function openForm(){ Object.assign(form,{productId:null,areaId:areas.value[0]?.id,lossQty:1,lossReason:'',remark:''}); open.value=true }
async function submit(){ if(!form.productId||!form.areaId||!form.lossReason){ElMessage.warning('请填写完整');return} submitting.value=true; try{ await addStockLoss({requestNo:requestNo('PC_LOSS'),...form}); ElMessage.success('报损成功'); open.value=false; getList() } finally{submitting.value=false} }
onMounted(()=>{ listProduct({pageNum:1,pageSize:500,status:'0'}).then(r=>products.value=r.rows||[]); listArea({pageNum:1,pageSize:100,status:'0'}).then(r=>areas.value=r.rows||[]); getList() })
</script>
<style scoped>.tip{font-size:12px;color:#909399;margin-top:4px}</style>
