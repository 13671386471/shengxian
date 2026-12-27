<template>
  <div class="app-container">
    <el-alert type="info" :closable="false" show-icon title="损耗汇总合并「库存报损」与「到货损耗」两部分，按环节与品类统计，口径与 D-02 一致。" />
    <el-form :inline="true" style="margin-top:14px" label-width="80px">
      <el-form-item label="日期"><el-date-picker v-model="range" type="daterange" value-format="YYYY-MM-DD" start-placeholder="开始" end-placeholder="结束" style="width:240px" /></el-form-item>
      <el-form-item label="维度"><el-select v-model="q.dim" style="width:110px"><el-option label="按日" value="day" /><el-option label="按月" value="month" /><el-option label="按年" value="year" /></el-select></el-form-item>
      <el-form-item label="环节"><el-select v-model="q.lossStage" clearable placeholder="全部" style="width:160px"><el-option label="到货损耗" value="ARRIVAL_LOSS" /><el-option label="库存报损" value="STOCK_LOSS" /></el-select></el-form-item>
      <el-form-item><el-button type="primary" icon="Search" @click="getList">搜索</el-button><el-button icon="Refresh" @click="reset">重置</el-button><el-button v-hasPermi="['biz:report:export']" icon="Download" @click="doExport">导出损耗明细</el-button></el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="期间" prop="period" min-width="120" />
      <el-table-column label="损耗环节" prop="loss_stage" width="150"><template #default="{row}"><el-tag :type="row.loss_stage==='ARRIVAL_LOSS'?'warning':'danger'">{{ stageMap[row.loss_stage]||row.loss_stage }}</el-tag></template></el-table-column>
      <el-table-column label="品类" prop="category" width="130" />
      <el-table-column label="笔数" prop="loss_count" width="110" align="right" />
      <el-table-column label="损耗数量" prop="loss_qty" width="150" align="right"><template #default="{row}">{{ formatQty(row.loss_qty) }}</template></el-table-column>
    </el-table>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { lossReport, downloadExport } from '@/api/biz/report'
import { formatQty } from '@/utils/biz/format'
const loading=ref(false), list=ref([]), range=ref([])
const stageMap={ARRIVAL_LOSS:'到货损耗',STOCK_LOSS:'库存报损'}
const q=reactive({dim:'day',beginTime:null,endTime:null,lossStage:null})
function getList(){ q.beginTime=range.value?.[0]||null; q.endTime=range.value?.[1]||null; loading.value=true
  lossReport(q).then(r=>list.value=r.data||[]).finally(()=>loading.value=false) }
function reset(){ range.value=[]; q.dim='day'; q.lossStage=null; getList() }
async function doExport(){ try{ await downloadExport('loss',{beginTime:q.beginTime,endTime:q.endTime},'损耗明细.xlsx'); ElMessage.success('导出成功') }catch(e){ ElMessage.error(e.message||'导出失败') } }
onMounted(getList)
</script>
