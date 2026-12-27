<template>
  <view class="page">
    <view class="hero">
      <text class="hero-title">内部作业登录</text>
      <text class="hero-sub">到货 · 分拣 · 配送 · 盘点</text>
    </view>
    <view class="card">
      <input v-model="form.username" class="input" placeholder="员工账号" />
      <input v-model="form.password" class="input" placeholder="密码" password />
      <view v-if="captchaEnabled" class="captcha-row">
        <input v-model="form.code" class="input captcha-input" placeholder="验证码" />
        <image v-if="captchaImg" :src="captchaImg" class="captcha-img" @click="loadCaptcha" />
      </view>
      <button class="btn-primary" :loading="loading" @click="doLogin">登录</button>
      <text class="hint">使用 RuoYi 后台账号密码登录，返回员工 Token；菜单与接口按员工角色权限控制。\n本地调试若验证码不可用，可在 sys_config 中关闭 sys.account.captchaEnabled。</text>
      <text class="link" @click="goCustomer">返回客户端入口</text>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { BASE_URL } from '@/api/request'
import { staffLogin } from '@/api/auth'
import { useUserStore } from '@/store/user'

const loading = ref(false)
const captchaEnabled = ref(false)
const captchaImg = ref('')
const uuid = ref('')
const form = reactive({ username: '', password: '', code: '' })
const userStore = useUserStore()

function loadCaptcha() {
  uni.request({
    url: BASE_URL + '/captchaImage',
    success: (res) => {
      const d = res.data || {}
      captchaEnabled.value = d.captchaEnabled !== false
      uuid.value = d.uuid || ''
      captchaImg.value = d.img ? 'data:image/gif;base64,' + d.img : ''
    },
    fail: () => { captchaEnabled.value = false }
  })
}
function doLogin() {
  if (!form.username || !form.password) { uni.showToast({ icon: 'none', title: '请输入账号和密码' }); return }
  if (captchaEnabled.value && !form.code) { uni.showToast({ icon: 'none', title: '请输入验证码' }); return }
  loading.value = true
  staffLogin(form.username, form.password, form.code, uuid.value).then(token => {
    userStore.setStaff({ token })
    uni.showToast({ icon: 'success', title: '登录成功' })
    setTimeout(() => uni.redirectTo({ url: '/pages/staff/arrival/index' }), 600)
  }).catch(() => { form.code = ''; loadCaptcha() }).finally(() => { loading.value = false })
}
function goCustomer() { uni.navigateBack() }
onMounted(loadCaptcha)
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f7fa; }
.hero { padding: 72rpx 40rpx 48rpx; background: #304156; color: #fff; }
.hero-title { display: block; font-size: 46rpx; font-weight: 700; }
.hero-sub { display: block; font-size: 26rpx; margin-top: 12rpx; opacity: 0.85; }
.card { margin: -24rpx 32rpx 0; background: #fff; border-radius: 20rpx; padding: 40rpx 32rpx; display: flex; flex-direction: column; gap: 24rpx; box-shadow: 0 6rpx 24rpx rgba(0,0,0,0.06); }
.input { background: #f5f7fa; border-radius: 10rpx; padding: 20rpx; font-size: 28rpx; height: 44rpx; }
.captcha-row { display: flex; align-items: center; gap: 16rpx; }
.captcha-input { flex: 1; }
.captcha-img { width: 200rpx; height: 84rpx; border-radius: 8rpx; }
.btn-primary { background: #304156; color: #fff; border-radius: 12rpx; font-size: 30rpx; height: 88rpx; line-height: 88rpx; }
.hint { font-size: 22rpx; color: #909399; line-height: 34rpx; }
.link { font-size: 26rpx; color: #409eff; text-align: center; }
</style>
