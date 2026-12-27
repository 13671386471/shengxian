<template>
  <view class="page">
    <view class="topbar"><text class="page-title">配送与发货</text><text class="refresh" @click="load">刷新</text></view>
    <view class="note">发货确认释放预占、扣减实物并按实出数量重算应收；重复点击由幂等请求号拦截，不会二次扣减。</view>
    <view v-if="loading" class="empty"><text>加载中...</text></view>
    <view v-else-if="!tasks.length" class="empty"><text>暂无配送任务</text></view>
    <view v-for="t in tasks" :key="t.order.id" class="card">
      <view class="row"><text class="no">{{ t.order.orderNo }}</text><text class="tag">{{ t.order.status==='WAIT_DELIVERY'?'待发货':'配送中' }}</text></view>
      <text class="sub">{{ t.order.customerName||'' }} · 配送 {{ (t.order.deliveryDate||'—').slice(0,10) }}</text>
      <text class="sub">应收 ¥{{ (Number(t.order.receivableAmount)||0).toFixed(2) }}</text>
      <view v-for="it in t.items" :key="it.id" class="item">
        <view class="row"><text class="name">{{ it.productName||it.productId }}</text><text class="sub">实出 {{ it.actualQty??'—' }} {{ it.unit }}</text></view>
      </view>
      <view class="actions">
        <button v-if="t.order.status==='WAIT_DELIVERY'" class="btn-primary" :loading="busy===t.order.id" @click="confirm(t)">发货确认</button>
        <button v-else class="btn-plain" @click="goRemark(t)">配送备注</button>
        <button v-if="t.order.status==='DELIVERING'" class="btn-plain" @click="complete(t)">确认送达</button>
      </view>
    </view>
  </view>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { deliverTasks, confirmDeliver, completeDeliver } from '@/api/staff'
import { useUserStore } from '@/store/user'
import { requestNo } from '@/utils/requestNo'
const user=useUserStore()
const loading=ref(false), tasks=ref([]), busy=ref(null), reqNos=reactive({})
function load(){
  if(!user.staffToken){uni.redirectTo({url:'/pages/staff/login/index'});return}
  loading.value=true
  deliverTasks().then(d=>tasks.value=d||[]).finally(()=>loading.value=false)
}
async function confirm(t){
  if(!reqNos[t.order.id]) reqNos[t.order.id]=requestNo('MINI_DELIVER')
  busy.value=t.order.id
  try{ await confirmDeliver({requestNo:reqNos[t.order.id],salesId:t.order.id}); uni.showToast({title:'发货成功',icon:'success'}); delete reqNos[t.order.id]; load() }
  finally{busy.value=null}
}
function goRemark(t){ uni.navigateTo({url:`/pages/staff/remark/index?salesId=${t.order.id}&orderNo=${t.order.orderNo}`}) }
async function complete(t){ await completeDeliver({salesId:t.order.id}); uni.showToast({title:'已确认送达',icon:'success'}); load() }
onMounted(load)
</script>
<style scoped>
.page{padding:24rpx;}.topbar{display:flex;justify-content:space-between;padding:8rpx 0 12rpx;}
.page-title{font-size:36rpx;font-weight:600;color:#303133;}.refresh{font-size:26rpx;color:#07c160;}
.note{font-size:24rpx;color:#909399;line-height:36rpx;margin:8rpx 8rpx 20rpx;}
.card{background:#fff;border-radius:16rpx;padding:28rpx;margin-bottom:20rpx;display:flex;flex-direction:column;gap:12rpx;}
.row{display:flex;flex-direction:row;justify-content:space-between;align-items:center;}
.no{font-size:30rpx;font-weight:600;color:#303133;}.tag{font-size:24rpx;color:#07c160;background:#e8f8ee;padding:6rpx 14rpx;border-radius:8rpx;}
.sub{font-size:24rpx;color:#909399;}.item{border-top:1rpx solid #f0f0f0;padding-top:12rpx;}
.name{font-size:27rpx;color:#303133;}.actions{display:flex;flex-direction:row;gap:16rpx;margin-top:10rpx;}
.btn-primary{background:#07c160;color:#fff;border-radius:12rpx;font-size:27rpx;flex:1;}
.btn-plain{background:#f4f4f5;color:#606266;border-radius:12rpx;font-size:27rpx;flex:1;}
.empty{padding:120rpx 0;text-align:center;color:#909399;font-size:28rpx;}
</style>
