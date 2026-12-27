<template>
  <view class="page">
    <view class="card">
      <text class="title">绑定客户身份</text>
      <text class="hint">请输入业务员提供的绑定码与客户档案预留手机号；绑定码 30 分钟内有效，一个微信仅可绑定一个客户。</text>
      <view class="field">
        <text class="label">绑定码</text>
        <input v-model="bindCode" placeholder="如 BDXXXXXXXXXX" class="input" />
      </view>
      <view class="field">
        <text class="label">预留手机号</text>
        <input v-model="phone" placeholder="请输入客户档案预留手机号" class="input" type="number" />
      </view>
      <button class="btn-primary" :loading="loading" @click="submit">确认绑定</button>
      <text class="link" @click="relogin">凭证失效？重新获取微信登录态</text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { bindCustomer } from '@/api/auth'
import { useUserStore } from '@/store/user'

const bindCode = ref('')
const phone = ref('')
const loading = ref(false)
const userStore = useUserStore()

function submit() {
  if (!bindCode.value.trim() || !phone.value.trim()) {
    uni.showToast({ icon: 'none', title: '请填写绑定码和手机号' })
    return
  }
  if (!userStore.preToken) {
    uni.showToast({ icon: 'none', title: '登录凭证已失效，请重新进入' })
    return
  }
  loading.value = true
  bindCustomer({ preToken: userStore.preToken, bindCode: bindCode.value.trim(), phone: phone.value.trim() })
    .then(res => {
      userStore.setCustomer(res)
      uni.showToast({ icon: 'success', title: '绑定成功' })
      setTimeout(() => uni.switchTab({ url: '/pages/customer/goods/index' }), 600)
    })
    .finally(() => { loading.value = false })
}
function relogin() {
  userStore.logout()
  uni.redirectTo({ url: '/pages/login/index' })
}
</script>

<style scoped>
.page { padding: 24rpx; }
.card { background: #fff; border-radius: 16rpx; padding: 32rpx; display: flex; flex-direction: column; gap: 20rpx; }
.title { font-size: 36rpx; font-weight: 600; color: #303133; }
.hint { font-size: 24rpx; color: #909399; line-height: 36rpx; }
.field { display: flex; flex-direction: column; gap: 8rpx; }
.label { font-size: 26rpx; color: #303133; }
.input { border: 1rpx solid #dcdfe6; border-radius: 8rpx; padding: 16rpx; font-size: 28rpx; }
.btn-primary { background: #07c160; color: #fff; border-radius: 12rpx; font-size: 30rpx; height: 84rpx; line-height: 84rpx; }
.link { font-size: 24rpx; color: #07c160; text-align: center; }
</style>
