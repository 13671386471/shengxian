<template>
  <view class="page">
    <view class="topbar"><text class="page-title">我的订单</text><text class="refresh" @click="load">刷新</text></view>
    <view v-if="loading" class="empty"><text>加载中...</text></view>
    <view v-else-if="!orders.length" class="empty"><text>暂无订单</text></view>
    <view v-for="o in orders" :key="o.id" class="card" @click="goDetail(o)">
      <view class="row"><text class="no">{{ o.orderNo }}</text><text class="tag" :class="o.status">{{ statusMap[o.status]||o.status }}</text></view>
      <text class="sub">下单 {{ (o.orderDate||o.createTime||'').slice(0,10) }} · {{ o.itemCount||0 }} 个商品 · {{ o.source==='MINI'?'小程序':'后台' }}</text>
      <view class="row money"><text class="sub">应收 ¥{{ (Number(o.receivableAmount)||0).toFixed(2) }} · 欠款 ¥{{ (Number(o.unpaidAmount)||0).toFixed(2) }}</text><text class="arrow">详情 ›</text></view>
    </view>
  </view>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { myOrders } from '@/api/customer'
import { useUserStore } from '@/store/user'
const user = useUserStore()
const loading = ref(false), orders = ref([])
const statusMap = { WAIT_AUDIT:'待审核', WAIT_SORT:'待分拣', SORTING:'分拣中', WAIT_DELIVERY:'待发货', DELIVERING:'配送中', COMPLETED:'已完成', CANCELLED:'已取消' }
function load() {
  if (!user.customerToken) { uni.redirectTo({ url: '/pages/login/index' }); return }
  loading.value = true
  myOrders().then(d => orders.value = d || []).finally(() => loading.value = false)
}
function goDetail(o) { uni.navigateTo({ url: `/pages/customer/orderDetail/index?id=${o.id}` }) }
onMounted(load)
</script>
<style scoped>
.page{padding:24rpx;}.topbar{display:flex;justify-content:space-between;padding:8rpx 0 20rpx;}
.page-title{font-size:36rpx;font-weight:600;color:#303133;}.refresh{font-size:26rpx;color:#07c160;}
.card{background:#fff;border-radius:16rpx;padding:28rpx;margin-bottom:20rpx;display:flex;flex-direction:column;gap:12rpx;}
.row{display:flex;flex-direction:row;justify-content:space-between;align-items:center;}
.no{font-size:30rpx;font-weight:600;color:#303133;}
.tag{font-size:24rpx;color:#909399;background:#f4f4f5;border-radius:8rpx;padding:6rpx 14rpx;}
.tag.DELIVERING,.tag.COMPLETED{color:#07c160;background:#e8f8ee;}.tag.CANCELLED{color:#999;}
.sub{font-size:24rpx;color:#909399;line-height:34rpx;}.money{margin-top:6rpx;}.arrow{font-size:24rpx;color:#07c160;}
.empty{padding:120rpx 0;text-align:center;color:#909399;font-size:28rpx;}
</style>
