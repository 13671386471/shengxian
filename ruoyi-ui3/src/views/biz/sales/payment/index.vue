<template>
  <div class="app-container">
    <el-alert type="info" :closable="false" show-icon title="欠款 = 应收 − 累计收款，全部由收款记录派生；订单不落实收字段。收款记录不可改删，超额收款会被拒绝。" />
    <el-row :gutter="16" style="margin-top:14px">
      <el-col :span="14">
        <el-card shadow="never">
          <template #header><span>待收款订单</span><el-button link type="primary" style="float:right" @click="loadDebt">刷新</el-button></template>
          <el-table v-loading="loading" :data="debtList" border size="small" max-height="430">
            <el-table-column label="订单号" prop="orderNo" width="165" />
            <el-table-column label="客户" prop="customerName" min-width="110" />
            <el-table-column label="应收" width="100" align="right"><template #default="{row}">{{ formatAmount(row.receivableAmount) }}</template></el-table-column>
            <el-table-column label="已收" width="100" align="right"><template #default="{row}">{{ formatAmount(row.paidAmount) }}</template></el-table-column>
            <el-table-column label="欠款" width="100" align="right"><template #default="{row}"><b style="color:#f56c6c">{{ formatAmount(row.unpaidAmount) }}</b></template></el-table-column>
            <el-table-column label="操作" width="90" align="center"><template #default="{row}"><el-button link type="primary" v-hasPermi="['biz:payment:add']" @click="handleReceive(row)">收款</el-button></template></el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card shadow="never"><template #header><span>收款流水</span></template>
          <el-table :data="recordList" border size="small" max-height="430">
            <el-table-column label="收款单号" prop="paymentNo" min-width="150" />
            <el-table-column label="金额" width="90" align="right"><template #default="{row}">{{ formatAmount(row.amount) }}</template></el-table-column>
            <el-table-column label="方式" prop="payMethod" width="90" />
            <el-table-column label="时间" width="150"><template #default="{row}">{{ row.payTime||row.createTime }}</template></el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog title="收款登记" v-model="open" width="460px" append-to-body>
      <el-form label-width="90px">
        <el-form-item label="订单">{{ form.orderNo }}</el-form-item>
        <el-form-item label="未结欠款"><b style="color:#f56c6c">{{ formatAmount(form.unpaidAmount) }}</b></el-form-item>
        <el-form-item label="本次收款"><el-input-number v-model="form.amount" :min="0.01" :precision="2" :controls="false" style="width:100%" /></el-form-item>
        <el-form-item label="收款方式"><el-select v-model="form.payMethod" style="width:100%"><el-option v-for="m in ['现金','转账','微信线下']" :key="m" :label="m" :value="m" /></el-select></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="open=false">取消</el-button><el-button type="primary" :loading="submitting" @click="submit">确认收款</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listSalesOrder, addPayment, listPayment } from '@/api/biz/sales'
import { formatAmount, requestNo } from '@/utils/biz/format'

const loading=ref(false), debtList=ref([]), recordList=ref([])
const open=ref(false), submitting=ref(false)
const form=reactive({salesId:null,orderNo:'',unpaidAmount:0,amount:0,payMethod:'现金',remark:''})

function loadDebt(){
  loading.value=true
  Promise.all([listSalesOrder({pageNum:1,pageSize:200,status:'DELIVERING'}),listSalesOrder({pageNum:1,pageSize:200,status:'COMPLETED'})])
    .then(([a,b])=>{ debtList.value=[...(a.rows||[]),...(b.rows||[])].filter(o=>Number(o.unpaidAmount)>0) })
    .finally(()=>loading.value=false)
}
function loadRecords(){ listPayment({pageNum:1,pageSize:100}).then(r=>recordList.value=r.rows||[]) }
function handleReceive(row){ Object.assign(form,{salesId:row.id,orderNo:row.orderNo,unpaidAmount:row.unpaidAmount,amount:Number(row.unpaidAmount),payMethod:'现金',remark:''}); open.value=true }
async function submit(){
  if(!form.amount||form.amount<=0){ElMessage.warning('请输入收款金额');return}
  submitting.value=true
  try{ await addPayment({requestNo:requestNo('PC_PAY'),salesId:form.salesId,amount:form.amount,payMethod:form.payMethod,remark:form.remark}); ElMessage.success('收款登记成功'); open.value=false; loadDebt(); loadRecords() }
  finally{submitting.value=false}
}
onMounted(()=>{loadDebt();loadRecords()})
</script>
