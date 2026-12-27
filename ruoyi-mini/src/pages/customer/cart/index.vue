<template>
  <view class="page">
    <view class="topbar"><text class="page-title">购物车与确认下单</text></view>
    <view v-if="!items.length" class="empty"><text>购物车为空，请先到「下单」页选购</text></view>
    <view v-else>
      <view v-for="it in items" :key="it.productId" class="card">
        <view class="row"><text class="name">{{ it.name }}</text><text class="price">¥{{ (Number(it.price)||0).toFixed(2) }}</text></view>
        <text class="sub">{{ it.spec||'' }} · {{ it.unit||'' }}</text>
        <view class="row qty-row">
          <text class="sub">数量</text>
          <view class="stepper">
            <text class="step" @click="change(it, -1)">−</text>
            <input class="qty-input" type="digit" :value="it.qty" @blur="e => setQty(it, e.detail.value)" />
            <text class="step" @click="change(it, 1)">+</text>
          </view>
          <text class="delete" @click="remove(it)">移除</text>
        </view>
      </view>
      <view class="card total-card">
        <view class="row"><text>合计（预估，发货后按实出重算）</text><text class="total">¥{{ amount.toFixed(2) }}</text></view>
      </view>
      <view class="note">提交订单带幂等请求号，点击后立即冻结；失败重试沿用同一请求号，不会重复下单。</view>
      <button class="btn-primary" :loading="submitting" :disabled="submitting" @click="submit">提交订单</button>
    </view>
  </view>
</template>
<script setup>
import { computed, ref } from 'vue'
import { useCartStore } from '@/store/cart'
import { submitOrder } from '@/api/customer'
import { useUserStore } from '@/store/user'
import { requestNo } from '@/utils/requestNo'

const cart = useCartStore()
const user = useUserStore()
const submitting = ref(false)
const frozenNo = ref('')
const items = computed(() => cart.list)
const amount = computed(() => cart.amount)

function change(it, delta) { cart.setQty(it.productId, Number(it.qty) + delta) }
function setQty(it, v) { cart.setQty(it.productId, Number(v)) }
function remove(it) { cart.setQty(it.productId, 0) }

async function submit() {
  if (!user.customerToken) { uni.redirectTo({ url: '/pages/login/index' }); return }
  if (!frozenNo.value) frozenNo.value = requestNo('MINI_ORDER')
  const payload = {
    requestNo: frozenNo.value,
    items: items.value.map(i => ({ productId: i.productId, orderQty: Number(i.qty), unit: i.unit }))
  }
  submitting.value = true
  try {
    await submitOrder(payload)
    uni.showToast({ title: '下单成功', icon: 'success' })
    cart.clear(); frozenNo.value = ''
    setTimeout(() => uni.redirectTo({ url: '/pages/customer/orderList/index' }), 600)
  } catch (e) {
    // 失败保留 frozenNo，重试不重复下单
  } finally { submitting.value = false }
}
</script>
<style scoped>
.page{padding:24rpx;}.topbar{padding:8rpx 0 20rpx;}.page-title{font-size:36rpx;font-weight:600;color:#303133;}
.card{background:#fff;border-radius:16rpx;padding:28rpx;margin-bottom:20rpx;display:flex;flex-direction:column;gap:12rpx;}
.row{display:flex;flex-direction:row;justify-content:space-between;align-items:center;}
.name{font-size:30rpx;color:#303133;font-weight:600;}.price{font-size:30rpx;color:#f56c6c;font-weight:600;}
.sub{font-size:24rpx;color:#909399;}.qty-row{margin-top:8rpx;}
.stepper{display:flex;flex-direction:row;align-items:center;gap:16rpx;}
.step{width:52rpx;height:52rpx;line-height:48rpx;text-align:center;border:1rpx solid #dcdfe6;border-radius:8rpx;font-size:32rpx;}
.qty-input{width:100rpx;height:52rpx;border:1rpx solid #dcdfe6;border-radius:8rpx;text-align:center;font-size:26rpx;}
.delete{font-size:24rpx;color:#f56c6c;}
.total-card{gap:0;}.total{font-size:36rpx;color:#f56c6c;font-weight:600;}
.note{font-size:24rpx;color:#909399;line-height:36rpx;margin:16rpx 8rpx 24rpx;}
.empty{padding:120rpx 0;text-align:center;color:#909399;font-size:28rpx;}
.btn-primary{background:#07c160;color:#fff;border-radius:12rpx;font-size:30rpx;}
</style>
