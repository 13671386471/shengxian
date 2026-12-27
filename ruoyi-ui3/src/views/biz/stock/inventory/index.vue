<template>
  <div class="app-container">
    <el-alert type="info" :closable="false" show-icon title="实时库存只落实物/锁定/移动加权成本；可用量 = 实物 − 锁定，在途量由未到齐采购明细派生。" />
    <el-form :inline="true" style="margin-top:14px" label-width="80px">
      <el-form-item label="商品"><el-select v-model="q.productId" clearable filterable placeholder="全部" style="width:190px"><el-option v-for="p in products" :key="p.id" :label="p.name" :value="p.id" /></el-select></el-form-item>
      <el-form-item label="库区"><el-select v-model="q.areaId" clearable placeholder="全部" style="width:160px"><el-option v-for="a in areas" :key="a.id" :label="a.name" :value="a.id" /></el-select></el-form-item>
      <el-form-item><el-button type="primary" icon="Search" @click="getList">搜索</el-button><el-button icon="Refresh" @click="()=>{q.productId=null;q.areaId=null;getList()}">重置</el-button></el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="商品" prop="productName" min-width="140" />
      <el-table-column label="品类" prop="category" width="100" />
      <el-table-column label="库区" prop="areaName" width="110" />
      <el-table-column label="实物库存" width="120" align="right"><template #default="{row}">{{ formatQty(row.qty) }} {{ row.baseUnit }}</template></el-table-column>
      <el-table-column label="锁定/预占" width="120" align="right"><template #default="{row}">{{ formatQty(row.lockQty) }}</template></el-table-column>
      <el-table-column label="可用量" width="120" align="right"><template #default="{row}"><b>{{ formatQty(row.availableQty) }}</b></template></el-table-column>
      <el-table-column label="在途量" width="110" align="right"><template #default="{row}">{{ formatQty(row.transitQty) }}</template></el-table-column>
      <el-table-column label="平均成本" width="120" align="right"><template #default="{row}">{{ Number(row.avgCost||0).toFixed(4) }}</template></el-table-column>
      <el-table-column label="预警阈值" width="110" align="right"><template #default="{row}">{{ formatQty(row.minStock) }}</template></el-table-column>
      <el-table-column label="状态" width="110" align="center"><template #default="{row}"><el-tag :type="Number(row.availableQty)<Number(row.minStock||0)?'danger':'success'">{{ Number(row.availableQty)<Number(row.minStock||0)?'低于阈值':'正常' }}</el-tag></template></el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" v-model:page="q.pageNum" v-model:limit="q.pageSize" @pagination="getList" />
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { listInventory } from '@/api/biz/stock'
import { listProduct, listArea } from '@/api/biz/baseData'
import { formatQty } from '@/utils/biz/format'
const loading=ref(false), total=ref(0), list=ref([]), products=ref([]), areas=ref([])
const q=reactive({pageNum:1,pageSize:10,productId:null,areaId:null})
function getList(){ loading.value=true; listInventory(q).then(r=>{list.value=r.rows||[];total.value=r.total||0}).finally(()=>loading.value=false) }
onMounted(()=>{ listProduct({pageNum:1,pageSize:500}).then(r=>products.value=r.rows||[]); listArea({pageNum:1,pageSize:100}).then(r=>areas.value=r.rows||[]); getList() })
</script>
