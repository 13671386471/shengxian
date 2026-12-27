<template>
  <view class="page">
    <view class="topbar"><text class="page-title">分拣任务</text><text class="refresh" @click="load">刷新</text></view>
    <view class="note">按录入单位填写实出数量，服务端换算为基本单位并生成称重差异；此步骤不扣库存、不改应收。</view>
    <view v-if="loading" class="empty"><text>加载中...</text></view>
    <view v-else-if="!tasks.length" class="empty"><text>暂无分拣任务</text></view>
    <view v-for="t in tasks" :key="t.task.id" class="card">
      <view class="row"><text class="no">{{ t.task.taskNo }}</text><text class="tag">{{ t.task.status==='SORTING'?'分拣中':'待开始' }}</text></view>
      <text class="sub">配送 {{ (t.task.sortDate||'').slice(0,10) }} · {{ t.items.length }} 个明细</text>
      <view v-for="it in t.items" :key="it.id" class="item">
        <view class="row"><text class="name">{{ it.productName||it.salesItemId }}</text><text class="theory">理论 {{ it.orderBaseQty }} {{ it.baseUnit||'' }}</text></view>
        <view class="row input-row">
          <text class="sub">实出（{{ it.unit||it.baseUnit||'基本单位' }}）</text>
          <input class="input" type="digit" :value="draft[t.task.id]?.[it.salesItemId]" placeholder="默认理论量" @input="e => setVal(t.task.id, it, e.detail.value)" />
        </view>
      </view>
      <button class="btn-primary" :loading="submitting===t.task.id" @click="submit(t)">提交分拣结果</button>
    </view>
  </view>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { sortTasks, submitSort } from '@/api/staff'
import { useUserStore } from '@/store/user'
import { requestNo } from '@/utils/requestNo'
const user = useUserStore()
const loading=ref(false), tasks=ref([]), submitting=ref(null), draft=reactive({}), reqNos=reactive({})
function load(){
  if(!user.staffToken){uni.redirectTo({url:'/pages/staff/login/index'});return}
  loading.value=true
  sortTasks().then(d=>{ tasks.value=d||[]; tasks.value.forEach(t=>{draft[t.task.id]={};reqNos[t.task.id]=''}) }).finally(()=>loading.value=false)
}
function setVal(taskId,it,v){ if(!draft[taskId])draft[taskId]={}; draft[taskId][it.salesItemId]=v }
async function submit(t){
  if(!reqNos[t.task.id]) reqNos[t.task.id]=requestNo('MINI_SORT')
  const items=t.items.map(it=>({salesItemId:it.salesItemId,
    actualQty:draft[t.task.id]?.[it.salesItemId]!==undefined&&draft[t.task.id]?.[it.salesItemId]!==''
      ? Number(draft[t.task.id][it.salesItemId]) : Number(it.actualBaseQty||0)}))
  submitting.value=t.task.id
  try{ await submitSort(t.task.id,{requestNo:reqNos[t.task.id],items}); uni.showToast({title:'提交成功',icon:'success'}); load() }
  finally{submitting.value=null}
}
onMounted(load)
</script>
<style scoped>
.page{padding:24rpx;}.topbar{display:flex;justify-content:space-between;padding:8rpx 0 12rpx;}
.page-title{font-size:36rpx;font-weight:600;color:#303133;}.refresh{font-size:26rpx;color:#07c160;}
.note{font-size:24rpx;color:#909399;line-height:36rpx;margin:8rpx 8rpx 20rpx;}
.card{background:#fff;border-radius:16rpx;padding:28rpx;margin-bottom:20rpx;display:flex;flex-direction:column;gap:14rpx;}
.row{display:flex;flex-direction:row;justify-content:space-between;align-items:center;}
.no{font-size:30rpx;font-weight:600;color:#303133;}.tag{font-size:24rpx;color:#07c160;background:#e8f8ee;padding:6rpx 14rpx;border-radius:8rpx;}
.sub{font-size:24rpx;color:#909399;}.theory{font-size:24rpx;color:#606266;}
.item{border-top:1rpx solid #f0f0f0;padding-top:14rpx;display:flex;flex-direction:column;gap:10rpx;}
.name{font-size:28rpx;color:#303133;}.input-row{margin-top:4rpx;}
.input{width:220rpx;height:60rpx;border:1rpx solid #dcdfe6;border-radius:8rpx;padding:0 16rpx;font-size:26rpx;}
.btn-primary{background:#07c160;color:#fff;border-radius:12rpx;font-size:28rpx;margin-top:10rpx;}
.empty{padding:120rpx 0;text-align:center;color:#909399;font-size:28rpx;}
</style>
