<template>
  <view class="page">
    <view class="topbar"><text class="page-title">对账单明细</text><text class="refresh" @click="load">刷新</text></view>
    <view v-if="loading" class="empty"><text>加载中...</text></view>
    <view v-else-if="!list.length" class="empty"><text>暂无对账单</text></view>
    <view v-for="s in list" :key="s.id" class="card" @click="pick(s)">
      <view class="row"><text class="no">{{ s.period }} 月度对账单</text><text class="tag">{{ s.statementNo }}</text></view>
      <view class="row"><text class="sub">期初 ¥{{ money(s.beginAmount) }} + 应收 ¥{{ money(s.occurredAmount) }} − 收款 ¥{{ money(s.receivedAmount) }}</text></view>
      <view class="row"><text class="sub">{{ s.salesOrderCount||0 }} 笔订单</text><text class="end">期末欠款 ¥{{ money(s.endAmount) }}</text></view>
    </view>
    <view v-if="detail.id" class="detail">
      <view class="sec-title">{{ detail.period }} · 明细（{{ (detail.items||[]).length }} 笔）</view>
      <view class="formula">期末欠款 = 期初 {{ money(detail.beginAmount) }} + 本期应收 {{ money(detail.occurredAmount) }} − 本期收款 {{ money(detail.receivedAmount) }} = <text class="end">{{ money(detail.endAmount) }}</text></view>
      <view class="d03" :class="d03 ? 'ok' : 'bad'">{{ d03 ? 'D-03 恒等式校验通过' : 'D-03 恒等式不一致' }}</view>
      <view v-for="it in (detail.items||[])" :key="it.id" class="item">
        <view class="row"><text class="no">{{ it.orderNo }}</text><text class="tag">{{ (it.deliverTime||'').slice(0,10) }}</text></view>
        <view class="row"><text class="sub">应收 ¥{{ money(it.receivableAmount) }} · 已收 ¥{{ money(it.receivedAmount) }}</text><text class="unpaid">未收 ¥{{ money(it.unpaidAmount) }}</text></view>
      </view>
    </view>
  </view>
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import { myStatements, myStatementDetail } from '@/api/customer'
const loading = ref(false), list = ref([]), detail = ref({})
const money = (v) => (Number(v) || 0).toFixed(2)
const d03 = computed(() => {
  const d = detail.value
  if (!d.id) return false
  return Math.abs(Number(d.beginAmount||0) + Number(d.occurredAmount||0) - Number(d.receivedAmount||0) - Number(d.endAmount||0)) < 0.005
})
function load() {
  loading.value = true
  myStatements().then(res => { list.value = res || []; if (list.value.length) pick(list.value[0]) }).finally(() => loading.value = false)
}
function pick(s) { myStatementDetail(s.id).then(res => detail.value = res || {}) }
onMounted(load)
</script>
<style scoped>
.page{padding:24rpx;}.topbar{display:flex;justify-content:space-between;padding:8rpx 0 20rpx;}
.page-title{font-size:36rpx;font-weight:600;color:#303133;}.refresh{font-size:26rpx;color:#07c160;}
.card{background:#fff;border-radius:16rpx;padding:26rpx;margin-bottom:18rpx;display:flex;flex-direction:column;gap:12rpx;}
.row{display:flex;flex-direction:row;justify-content:space-between;align-items:center;}
.no{font-size:28rpx;font-weight:600;color:#303133;}.tag{font-size:22rpx;color:#909399;}
.sub{font-size:24rpx;color:#909399;}.end{font-size:26rpx;font-weight:600;color:#07c160;}
.unpaid{font-size:24rpx;color:#f56c6c;}
.empty{padding:80rpx 0;text-align:center;color:#909399;font-size:26rpx;}
.sec-title{font-size:28rpx;font-weight:600;color:#303133;margin:24rpx 0 16rpx;}
.detail{background:#fff;border-radius:16rpx;padding:24rpx;margin-top:12rpx;}
.formula{font-size:24rpx;color:#606266;line-height:40rpx;}
.d03{font-size:24rpx;padding:12rpx 0;}.d03.ok{color:#07c160;}.d03.bad{color:#f56c6c;}
.item{border-top:1rpx solid #eee;padding:18rpx 0;display:flex;flex-direction:column;gap:10rpx;}
</style>
