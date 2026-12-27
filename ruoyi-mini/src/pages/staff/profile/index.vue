<template>
  <view class="page">
    <view class="header"><text class="title">个人中心</text><text class="sub">{{ user.role==='staff'?'内部员工':'客户 / 未登录' }}</text></view>
    <view class="card">
      <text class="label">当前身份</text>
      <text class="value">{{ displayName }}</text>
      <text class="label">登录状态</text>
      <text class="value">{{ user.staffToken||user.customerToken?'已登录':'未登录' }}</text>
    </view>
    <view class="card">
      <text class="section">内部作业</text>
      <view class="entry" @click="go('/pages/staff/arrival/index')"><text>采购到货登记</text><text class="arrow">›</text></view>
      <view class="entry" @click="go('/pages/staff/sort/index')"><text>分拣任务</text><text class="arrow">›</text></view>
      <view class="entry" @click="go('/pages/staff/deliver/index')"><text>配送与发货</text><text class="arrow">›</text></view>
      <view class="entry" @click="go('/pages/staff/check/index')"><text>扫码盘点</text><text class="arrow">›</text></view>
    </view>
    <view class="card">
      <text class="section">客户端</text>
      <view class="entry" @click="go('/pages/customer/goods/index')"><text>商品下单</text><text class="arrow">›</text></view>
      <view class="entry" @click="go('/pages/customer/orderList/index')"><text>我的订单</text><text class="arrow">›</text></view>
      <view class="entry" @click="go('/pages/customer/debt/index')"><text>欠款与对账</text><text class="arrow">›</text></view>
    </view>
    <button v-if="user.staffToken||user.customerToken" class="btn-logout" @click="logout">退出登录</button>
  </view>
</template>
<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/store/user'
const user=useUserStore()
const displayName=computed(()=>user.role==='staff'?(user.userInfo?.nickName||user.userInfo?.userName||'员工'):(user.customerName||'客户'))
function go(url){ uni.navigateTo({url}) }
function logout(){ user.logout(); uni.showToast({title:'已退出',icon:'success'}); setTimeout(()=>uni.redirectTo({url:'/pages/login/index'}),500) }
</script>
<style scoped>
.page{padding:24rpx;}.header{display:flex;flex-direction:column;gap:8rpx;padding:20rpx 8rpx 28rpx;}
.title{font-size:40rpx;font-weight:600;color:#303133;}.sub{font-size:26rpx;color:#909399;}
.card{background:#fff;border-radius:16rpx;padding:28rpx;margin-bottom:20rpx;display:flex;flex-direction:column;gap:14rpx;}
.label{font-size:24rpx;color:#909399;}.value{font-size:30rpx;color:#303133;}
.section{font-size:30rpx;font-weight:600;color:#303133;}
.entry{display:flex;flex-direction:row;justify-content:space-between;padding:14rpx 0;border-top:1rpx solid #f0f0f0;font-size:28rpx;color:#606266;}
.arrow{color:#07c160;}.btn-logout{background:#f56c6c;color:#fff;border-radius:12rpx;font-size:30rpx;margin-top:20rpx;}
</style>
