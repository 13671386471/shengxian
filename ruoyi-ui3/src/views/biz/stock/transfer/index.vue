<template>
  <div class="app-container">
    <el-alert type="info" :closable="false" show-icon title="调拨同事务完成双库区变动与双流水，创建即完成；成本按出库时点移动加权平均成本结转。" />
    <el-row :gutter="10" class="mb8" style="margin-top:14px"><el-col :span="1.5"><el-button type="primary" plain icon="Plus" v-hasPermi="['biz:transfer:add']" @click="openForm">新增调拨</el-button></el-col><right-toolbar @queryTable="getList" /></el-row>
    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="调拨单号" prop="transferNo" width="170" />
      <el-table-column label="商品" prop="productName" min-width="130" />
      <el-table-column label="调出库区" prop="fromAreaName" width="120" />
      <el-table-column label="调入库区" prop="toAreaName" width="120" />
      <el-table-column label="数量" width="110" align="right"><template #default="{row}">{{ formatQty(row.qty) }} {{ row.baseUnit }}</template></el-table-column>
      <el-table-column label="状态" width="100" align="center"><template #default="{row}"><el-tag :type="row.status==='DONE'?'success':'info'">{{ row.status==='DONE'?'已完成':'已取消' }}</el-tag></template></el-table-column>
      <el-table-column label="创建时间" prop="createTime" width="170" />
    </el-table>
    <pagination v-show="total>0" :total="total" v-model:page="q.pageNum" v-model:limit="q.pageSize" @pagination="getList" />
    <el-dialog title="库区间调拨" v-model="open" width="520px" append-to-body>
      <el-form label-width="90px">
        <el-form-item label="商品"><el-select v-model="form.productId" filterable style="width:100%"><el-option v-for="p in products" :key="p.id" :label="p.name" :value="p.id" /></el-select></el-form-item>
        <el-form-item label="调出库区"><el-select v-model="form.fromAreaId" style="width:100%"><el-option v-for="a in areas" :key="a.id" :label="a.name" :value="a.id" /></el-select></el-form-item>
        <el-form-item label="调入库区"><el-select v-model="form.toAreaId" style="width:100%"><el-option v-for="a in areas" :key="a.id" :label="a.name" :value="a.id" /></el-select></el-form-item>
        <el-form-item label="调拨数量"><el-input-number v-model="form.qty" :min="0.001" :precision="3" :controls="false" style="width:100%" /><div class="tip">按基本单位录入</div></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="open=false">取消</el-button><el-button type="primary" :loading="submitting" @click="submit">确认调拨</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listTransfer, addTransfer } from '@/api/biz/stock'
import { listProduct, listArea } from '@/api/biz/baseData'
import { formatQty, requestNo } from '@/utils/biz/format'
const loading=ref(false), total=ref(0), list=ref([]), products=ref([]), areas=ref([])
const q=reactive({pageNum:1,pageSize:10}), open=ref(false), submitting=ref(false)
const form=reactive({productId:null,fromAreaId:null,toAreaId:null,qty:1,remark:''})
function getList(){ loading.value=true; listTransfer(q).then(r=>{list.value=r.rows||[];total.value=r.total||0}).finally(()=>loading.value=false) }
function openForm(){ Object.assign(form,{productId:null,fromAreaId:areas.value[0]?.id,toAreaId:areas.value[1]?.id,qty:1,remark:''}); open.value=true }
async function submit(){ if(!form.productId||!form.fromAreaId||!form.toAreaId){ElMessage.warning('请填写完整');return} submitting.value=true; try{ await addTransfer({requestNo:requestNo('PC_TRANSFER'),...form}); ElMessage.success('调拨完成'); open.value=false; getList() } finally{submitting.value=false} }
onMounted(()=>{ listProduct({pageNum:1,pageSize:500,status:'0'}).then(r=>products.value=r.rows||[]); listArea({pageNum:1,pageSize:100,status:'0'}).then(r=>areas.value=r.rows||[]); getList() })
</script>
<style scoped>.tip{font-size:12px;color:#909399;margin-top:4px}</style>
