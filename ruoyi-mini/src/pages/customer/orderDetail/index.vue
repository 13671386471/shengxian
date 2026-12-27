<template>
  <view class="page">
    <view class="topbar"><text class="page-title">订单详情</text></view>
    <view v-if="loading" class="empty"><text>加载中...</text></view>
    <view v-else-if="!order.orderNo" class="empty"><text>订单不存在或无权查看</text></view>
    <view v-else>
      <view class="card">
        <view class="row"><text class="no">{{ order.orderNo }}</text><text class="tag">{{ statusMap[order.status]||order.status }}</text></view>
        <text class="sub">客户 {{ order.customerName||order.customerId }} · 来源 {{ order.source==='MINI'?'小程序下单':'后台开单' }}</text>
        <text class="sub">下单 {{ (order.orderDate||'').slice(0,10) }} · 配送 {{ (order.deliveryDate||'—').slice(0,10) }}</text>
        <view class="kv"><text>应收</text><text>¥{{ (Number(order.receivableAmount)||0).toFixed(2) }}</text></view>
        <view class="kv"><text>已收</text><text>¥{{ (Number(order.paidAmount)||0).toFixed(2) }}</text></view>
        <view class="kv"><text>欠款</text><text class="debt">¥{{ (Number(order.unpaidAmount)||0).toFixed(2) }}</text></view>
        <view class="kv"><text>结算状态</text><text>{{ settleMap[order.settlementStatus]||order.settlementStatus }}</text></view>
      </view>
      <view class="card">
        <text class="section">订单明细</text>
        <view v-for="it in (order.items||[])" :key="it.id" class="item">
          <view class="row"><text class="name">{{ it.productName||it.productId }}</text><text class="money">¥{{ (Number(it.lineAmount)||0).toFixed(2) }}</text></view>
          <text class="sub">下单 {{ it.orderQty }} {{ it.unit }} · 单价 ¥{{ (Number(it.salePrice)||0).toFixed(2) }} · 实出 {{ it.actualQty??'—' }}</text>
        </view>
      </view>
      <view v-if="order.deliveryRemark" class="card"><text class="section">配送备注</text><text class="sub">{{ order.deliveryRemark }}</text></view>
      <view class="note">应收在发货确认时按实出数量 × 订单单价重算；欠款由收款记录派生，不冗余存储。</view>
    </view>
  </view>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { orderDetail } from '@/api/customer'
const loading = ref(false), order = ref({})
const statusMap = { WAIT_AUDIT:'待审核', WAIT_SORT:'待分拣', SORTING:'分拣中', WAIT_DELIVERY:'待发货', DELIVERING:'配送中', COMPLETED:'已完成', CANCELLED:'已取消' }
const settleMap = { UNPAID:'未收款', PARTIAL:'部分收款', PAID:'已结清' }
onMounted(() => {
  const pages = getCurrentPages(); const id = pages[pages.length-1]?.options?.id
  if (!id) return
  loading.value = true
  orderDetail(id).then(d => order.value = d || {}).finally(() => loading.value = false)
})
</script>
<style scoped>
.page{padding:24rpx;}.topbar{padding:8rpx 0 20rpx;}.page-title{font-size:36rpx;font-weight:600;color:#303133;}
.card{background:#fff;border-radius:16rpx;padding:28rpx;margin-bottom:20rpx;display:flex;flex-direction:column;gap:14rpx;}
.row{display:flex;flex-direction:row;justify-content:space-between;align-items:center;}
.no{font-size:32rpx;font-weight:600;color:#303133;}.tag{font-size:24rpx;color:#07c160;background:#e8f8ee;border-radius:8rpx;padding:6rpx 14rpx;}
.sub{font-size:24rpx;color:#909399;line-height:34rpx;}.section{font-size:30rpx;font-weight:600;color:#303133;}
.kv{display:flex;justify-content:space-between;font-size:26rpx;color:#606266;}.debt{color:#f56c6c;font-weight:600;}
.item{border-top:1rpx solid #f0f0f0;padding-top:16rpx;display:flex;flex-direction:column;gap:8rpx;}
.name{font-size:28rpx;color:#303133;}.money{font-size:26rpx;color:#f56c6c;}
.note{font-size:24rpx;color:#909399;line-height:36rpx;margin:8rpx;}
.empty{padding:120rpx 0;text-align:center;color:#909399;font-size:28rpx;}
</style>
