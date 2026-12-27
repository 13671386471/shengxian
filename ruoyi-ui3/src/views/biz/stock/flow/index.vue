<template>
  <div class="app-container">
    <el-alert type="info" :closable="false" show-icon title="库存流水 append-only，逐笔累加应等于当前实物库存（D-02 恒等式）；只增不改。" />
    <el-form :inline="true" style="margin-top:14px" label-width="80px">
      <el-form-item label="关联单号"><el-input v-model="q.bizNo" clearable style="width:170px" /></el-form-item>
      <el-form-item label="业务类型"><el-select v-model="q.bizType" clearable style="width:160px"><el-option v-for="(v,k) in typeMap" :key="k" :label="v" :value="k" /></el-select></el-form-item>
      <el-form-item label="商品"><el-select v-model="q.productId" clearable filterable style="width:180px"><el-option v-for="p in products" :key="p.id" :label="p.name" :value="p.id" /></el-select></el-form-item>
      <el-form-item label="库区"><el-select v-model="q.areaId" clearable style="width:150px"><el-option v-for="a in areas" :key="a.id" :label="a.name" :value="a.id" /></el-select></el-form-item>
      <el-form-item label="日期"><el-date-picker v-model="dateRange" type="daterange" value-format="YYYY-MM-DD" range-separator="至" start-placeholder="开始" end-placeholder="结束" style="width:240px" /></el-form-item>
      <el-form-item><el-button type="primary" icon="Search" @click="getList">搜索</el-button></el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="业务类型" width="130"><template #default="{row}"><el-tag size="small">{{ typeMap[row.bizType]||row.bizType }}</el-tag></template></el-table-column>
      <el-table-column label="关联单号" prop="bizNo" width="170" />
      <el-table-column label="商品" prop="productName" min-width="130" />
      <el-table-column label="库区" prop="areaName" width="100" />
      <el-table-column label="变动前" prop="beforeQty" width="110" align="right" />
      <el-table-column label="变动量" width="110" align="right"><template #default="{row}"><b :style="{color:Number(row.changeQty)>=0?'#67c23a':'#f56c6c'}">{{ formatQty(row.changeQty) }}</b></template></el-table-column>
      <el-table-column label="变动后" prop="afterQty" width="110" align="right" />
      <el-table-column label="锁定变动" width="110" align="right"><template #default="{row}">{{ formatQty(row.lockChange) }}</template></el-table-column>
      <el-table-column label="单位成本" width="110" align="right"><template #default="{row}">{{ Number(row.unitCost||0).toFixed(4) }}</template></el-table-column>
      <el-table-column label="时间" prop="createTime" width="170" />
    </el-table>
    <pagination v-show="total>0" :total="total" v-model:page="q.pageNum" v-model:limit="q.pageSize" @pagination="getList" />
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { listInventoryFlow } from '@/api/biz/stock'
import { listProduct, listArea } from '@/api/biz/baseData'
import { formatQty } from '@/utils/biz/format'
const typeMap={STOCK_IN:'采购入库',STOCK_OUT:'销售出库',LOSS:'库存报损',TRANSFER_OUT:'调拨出库',TRANSFER_IN:'调拨入库',CHECK_GAIN:'盘盈',CHECK_LOSS:'盘亏',LOCK:'预占锁定',UNLOCK:'释放锁定',INIT:'期初入库'}
const loading=ref(false), total=ref(0), list=ref([]), products=ref([]), areas=ref([]), dateRange=ref([])
const q=reactive({pageNum:1,pageSize:10,bizNo:'',bizType:'',productId:null,areaId:null,beginTime:'',endTime:''})
function getList(){ const p={...q}; if(dateRange.value?.length===2){p.beginTime=dateRange.value[0];p.endTime=dateRange.value[1]} loading.value=true; listInventoryFlow(p).then(r=>{list.value=r.rows||[];total.value=r.total||0}).finally(()=>loading.value=false) }
onMounted(()=>{ listProduct({pageNum:1,pageSize:500}).then(r=>products.value=r.rows||[]); listArea({pageNum:1,pageSize:100}).then(r=>areas.value=r.rows||[]); getList() })
</script>
