<template>
  <view class="page">
    <view class="topbar"><text class="page-title">配送备注</text></view>
    <view class="card">
      <text class="label">订单号</text><text class="value">{{ orderNo }}</text>
      <text class="label">配送备注</text>
      <textarea class="textarea" v-model="remark" placeholder="如：客户收货时间、异常说明" />
      <button class="btn-primary" :loading="submitting" @click="submit">保存备注</button>
    </view>
    <view class="note">备注仅记录配送情况，不修改订单金额与库存。</view>
  </view>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { deliverRemark } from '@/api/staff'
const remark=ref(''), orderNo=ref(''), salesId=ref(null), submitting=ref(false)
onMounted(()=>{ const p=getCurrentPages().slice(-1)[0]; salesId.value=Number(p?.options?.salesId); orderNo.value=p?.options?.orderNo||'' })
async function submit(){
  if(!salesId.value){uni.showToast({icon:'none',title:'缺少订单参数'});return}
  submitting.value=true
  try{ await deliverRemark({salesId:salesId.value,remark:remark.value}); uni.showToast({title:'已保存',icon:'success'}); setTimeout(()=>uni.navigateBack(),600) }
  finally{submitting.value=false}
}
</script>
<style scoped>
.page{padding:24rpx;}.topbar{padding:8rpx 0 20rpx;}.page-title{font-size:36rpx;font-weight:600;color:#303133;}
.card{background:#fff;border-radius:16rpx;padding:28rpx;display:flex;flex-direction:column;gap:16rpx;}
.label{font-size:26rpx;color:#909399;}.value{font-size:30rpx;color:#303133;font-weight:600;}
.textarea{width:100%;height:200rpx;border:1rpx solid #dcdfe6;border-radius:8rpx;padding:16rpx;font-size:26rpx;}
.btn-primary{background:#07c160;color:#fff;border-radius:12rpx;font-size:30rpx;}
.note{font-size:24rpx;color:#909399;line-height:36rpx;margin:20rpx 8rpx;}
</style>
