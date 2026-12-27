<template>
  <view class="page">
    <view class="topbar"><text class="page-title">欠款与对账</text><text class="refresh" @click="load">刷新</text></view>
    <view class="summary">
      <view class="sum-item"><text class="label">累计应收</text><text class="val">¥{{ money(d.totalReceivable) }}</text></view>
      <view class="sum-item"><text class="label">累计已收</text><text class="val green">¥{{ money(d.totalPaid) }}</text></view>
      <view class="sum-item"><text class="label">当前欠款</text><text class="val red">¥{{ money(d.totalUnpaid) }}</text></view>
    </view>
    <view class="entry" @click="goStatement"><text>查看月度对账单</text><text class="arrow">›</text></view>
    <view class="sec-title">欠款订单（{{ orders.length }}）</view>
    <view v-if="loading" class="empty"><text>加载中...</text></view>
    <view v-else-if="!orders.length" class="empty"><text>暂无欠款订单</text></view>
    <view v-for="o in orders" :key="o.id" class="card">
      <view class="row"><text class="no">{{ o.orderNo }}</text><text class="tag">{{ (o.deliverTime||'').slice(0,10) }}</text></view>
      <view class="row"><text class="sub">应收 ¥{{ money(o.receivableAmount) }} · 已收 ¥{{ money(o.paidAmount) }}</text><text class="unpaid">欠款 ¥{{ money(o.unpaidAmount) }}</text></view>
    </view>
    <text class="hint">欠款 = 应收 − 累计收款；订单不落实收字段，与 PC 欠款台账同源</text>
  </view>
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import { myDebt } from '@/api/customer'
import { useUserStore } from '@/store/user'
const user = useUserStore()
const loading = ref(false), d = ref({})
const orders = computed(() => (d.value.orders || []).filter(o => Number(o.unpaidAmount || 0) > 0))
const money = (v) => (Number(v) || 0).toFixed(2)
function load() {
  if (!user.customerToken) { uni.redirectTo({ url: '/pages/login/index' }); return }
  loading.value = true
  myDebt().then(res => d.value = res || {}).finally(() => loading.value = false)
}
function goStatement() { uni.navigateTo({ url: '/pages/customer/statement/index' }) }
onMounted(load)
</script>
<style scoped>
.page{padding:24rpx;}.topbar{display:flex;justify-content:space-between;padding:8rpx 0 20rpx;}
.page-title{font-size:36rpx;font-weight:600;color:#303133;}.refresh{font-size:26rpx;color:#07c160;}
.summary{display:flex;background:#fff;border-radius:16rpx;padding:28rpx 0;margin-bottom:20rpx;}
.sum-item{flex:1;display:flex;flex-direction:column;align-items:center;gap:10rpx;border-right:1rpx solid #eee;}
.sum-item:last-child{border-right:none;}
.label{font-size:24rpx;color:#909399;}.val{font-size:32rpx;font-weight:600;color:#303133;}
.val.green{color:#07c160;}.val.red{color:#f56c6c;}
.entry{display:flex;justify-content:space-between;background:#fff;border-radius:16rpx;padding:28rpx;margin-bottom:24rpx;font-size:28rpx;color:#303133;}
.arrow{color:#07c160;font-size:32rpx;}
.sec-title{font-size:28rpx;font-weight:600;color:#303133;margin:8rpx 0 16rpx;}
.card{background:#fff;border-radius:16rpx;padding:26rpx;margin-bottom:18rpx;display:flex;flex-direction:column;gap:12rpx;}
.row{display:flex;flex-direction:row;justify-content:space-between;align-items:center;}
.no{font-size:28rpx;font-weight:600;color:#303133;}.tag{font-size:22rpx;color:#909399;}
.sub{font-size:24rpx;color:#909399;}.unpaid{font-size:26rpx;color:#f56c6c;font-weight:600;}
.empty{padding:80rpx 0;text-align:center;color:#909399;font-size:26rpx;}
.hint{display:block;font-size:22rpx;color:#c0c4cc;line-height:34rpx;margin-top:16rpx;}
</style>
