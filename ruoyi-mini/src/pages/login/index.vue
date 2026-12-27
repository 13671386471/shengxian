<template>
  <view class="page">
    <view class="hero">
      <text class="hero-title">食材配送</text>
      <text class="hero-sub">新鲜直达 · 报价随客户而变</text>
    </view>
    <view class="card">
      <button class="btn-primary" :loading="loading" @click="customerLogin">客户下单</button>
      <button class="btn-plain" @click="goStaffLogin">内部员工登录</button>
      <text class="hint">客户首次进入需使用 PC 端生成的绑定码完成绑定；一个微信仅可绑定一个客户。</text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { wxLogin } from '@/api/auth'
import { useUserStore } from '@/store/user'

const loading = ref(false)
const userStore = useUserStore()

function customerLogin() {
  loading.value = true
  wxLogin().then(res => {
    if (res.bindStatus === 'BOUND') {
      userStore.setCustomer(res)
      uni.switchTab({ url: '/pages/customer/goods/index' })
    } else {
      userStore.setWxUnbound(res)
      uni.navigateTo({ url: '/pages/bind/index' })
    }
  }).finally(() => { loading.value = false })
}
function goStaffLogin() {
  uni.navigateTo({ url: '/pages/staff/login/index' })
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f7fa; }
.hero { padding: 80rpx 40rpx 48rpx; background: #07c160; color: #fff; }
.hero-title { display: block; font-size: 52rpx; font-weight: 700; }
.hero-sub { display: block; font-size: 26rpx; margin-top: 12rpx; opacity: 0.9; }
.card { margin: -24rpx 32rpx 0; background: #fff; border-radius: 20rpx; padding: 40rpx 32rpx; display: flex; flex-direction: column; gap: 24rpx; box-shadow: 0 6rpx 24rpx rgba(0,0,0,0.06); }
.btn-primary { background: #07c160; color: #fff; border-radius: 12rpx; font-size: 30rpx; height: 88rpx; line-height: 88rpx; }
.btn-plain { background: #fff; color: #07c160; border: 1rpx solid #07c160; border-radius: 12rpx; font-size: 30rpx; height: 88rpx; line-height: 88rpx; }
.hint { font-size: 22rpx; color: #909399; line-height: 34rpx; }
</style>
