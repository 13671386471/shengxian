<template>
  <view class="page">
    <view class="topbar">
      <text class="page-title">采购到货登记</text>
      <text class="refresh" @click="loadTasks">刷新</text>
    </view>
    <view class="note">实际入库 = 到货 − 损耗 − 拒收；提交即生成入库单并回写库存，不可改删。数量按基本单位录入。</view>

    <view v-if="loading" class="empty"><text>加载中...</text></view>
    <view v-else-if="!tasks.length" class="empty"><text>暂无待到货采购单</text></view>
    <view v-else class="task-list">
      <view v-for="t in tasks" :key="t.order.id" class="task-card">
        <view class="task-head" @click="toggle(t.order.id)">
          <view class="task-info">
            <text class="order-no">{{ t.order.orderNo }}</text>
            <text class="order-sub">{{ t.order.supplierName || '—' }} · {{ t.order.status === 'PARTIAL_ARRIVAL' ? '部分到货' : '待到货' }}</text>
          </view>
          <text class="arrow">{{ expanded === t.order.id ? '收起' : '展开' }}</text>
        </view>
        <view v-if="expanded === t.order.id" class="task-body">
          <view v-for="item in t.items" :key="item.id" class="item-row" @click="openForm(t.order, item)">
            <view class="item-main">
              <text class="item-name">{{ item.productName || item.productId }}</text>
              <text class="item-sub">采购 {{ item.orderBaseQty }} {{ item.baseUnit || '' }} · 已到 {{ item.arrivedBaseQty }} · 剩余 {{ item.remainBaseQty }}</text>
            </view>
            <text v-if="Number(item.remainBaseQty) > 0" class="item-action">登记</text>
            <text v-else class="item-done">已到齐</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 简化到货登记表单 -->
    <view v-if="formVisible" class="mask" @click="formVisible = false">
      <view class="sheet" @click.stop>
        <view class="sheet-head">
          <text class="sheet-title">登记到货 · {{ form.productName }}</text>
          <text class="sheet-close" @click="formVisible = false">×</text>
        </view>
        <view class="sheet-body">
          <view class="field">
            <text class="label">剩余可到货</text>
            <text class="value">{{ form.remainBaseQty }} {{ form.baseUnit || '' }}</text>
          </view>
          <view class="field">
            <text class="label">到货数量</text>
            <input v-model="form.arrivalQty" class="input" type="digit" placeholder="基本单位" />
          </view>
          <view class="field">
            <text class="label">损耗数量</text>
            <input v-model="form.lossQty" class="input" type="digit" placeholder="0" />
          </view>
          <view class="field">
            <text class="label">拒收数量</text>
            <input v-model="form.rejectQty" class="input" type="digit" placeholder="0" />
          </view>
          <view class="field">
            <text class="label">质检结果</text>
            <picker :range="qualityLabels" :value="qualityIndex" @change="onQualityChange">
              <view class="picker">{{ qualityLabels[qualityIndex] }}</view>
            </picker>
          </view>
          <view class="field">
            <text class="label">入库库区</text>
            <picker :range="areaNames" :value="areaIndex" @change="onAreaChange">
              <view class="picker">{{ areaNames[areaIndex] || '默认库区' }}</view>
            </picker>
          </view>
          <view class="field">
            <text class="label">损耗承担方</text>
            <picker :range="bearerLabels" :value="bearerIndex" @change="onBearerChange">
              <view class="picker">{{ bearerLabels[bearerIndex] }}</view>
            </picker>
          </view>
          <view class="calc">实际入库：<text class="calc-num">{{ inQty }}</text> {{ form.baseUnit || '' }}</view>
          <view class="req-no">幂等请求号 {{ currentRequestNo }}</view>
        </view>
        <button class="btn-primary" :loading="submitting" @click="submit">提交并生成入库单</button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { arrivalTasks, submitArrival, areaOptions } from '@/api/staff'
import { useUserStore } from '@/store/user'
import { requestNo } from '@/utils/requestNo'

const userStore = useUserStore()
const loading = ref(false)
const tasks = ref([])
const expanded = ref(null)
const areas = ref([])
const areaNames = computed(() => areas.value.map(a => a.name))
const areaIndex = ref(0)

const qualityLabels = ['合格', '让步接收', '不合格', '拒收']
const qualityValues = ['QUALIFIED', 'CONCESSION', 'UNQUALIFIED', 'REJECT']
const qualityIndex = ref(0)
const bearerLabels = ['采购成本 COST', '供应商承担 SUPPLIER']
const bearerValues = ['COST', 'SUPPLIER']
const bearerIndex = ref(0)

const formVisible = ref(false)
const submitting = ref(false)
const currentRequestNo = ref('')
const form = ref({})

const inQty = computed(() => {
  const v = (Number(form.value.arrivalQty) || 0) - (Number(form.value.lossQty) || 0) - (Number(form.value.rejectQty) || 0)
  return Number(v.toFixed(3))
})

function loadTasks() {
  if (!userStore.staffToken) { uni.redirectTo({ url: '/pages/staff/login/index' }); return }
  loading.value = true
  Promise.all([arrivalTasks(), areaOptions()]).then(([t, a]) => {
    tasks.value = t || []
    areas.value = a || []
    if (areas.value.length) areaIndex.value = 0
  }).finally(() => { loading.value = false })
}
function toggle(id) { expanded.value = expanded.value === id ? null : id }
function openForm(order, item) {
  if (Number(item.remainBaseQty) <= 0) return
  form.value = {
    purchaseId: order.id, purchaseItemId: item.id, productName: item.productName || item.productId,
    baseUnit: item.baseUnit, remainBaseQty: Number(item.remainBaseQty),
    arrivalQty: String(Number(item.remainBaseQty)), lossQty: '0', rejectQty: '0'
  }
  qualityIndex.value = 0
  bearerIndex.value = 0
  areaIndex.value = areas.value.length ? 0 : -1
  // 点击后立即生成并冻结 requestNo，重试沿用同一值（幂等）
  currentRequestNo.value = requestNo('ARRIVAL')
  formVisible.value = true
}
function onQualityChange(e) { qualityIndex.value = Number(e.detail.value) }
function onAreaChange(e) { areaIndex.value = Number(e.detail.value) }
function onBearerChange(e) { bearerIndex.value = Number(e.detail.value) }
function submit() {
  if (submitting.value) return
  if (inQty.value < 0) { uni.showToast({ icon: 'none', title: '损耗+拒收不能超过到货数量' }); return }
  const q = qualityValues[qualityIndex.value]
  if ((q === 'REJECT' || q === 'UNQUALIFIED') && inQty.value !== 0) {
    uni.showToast({ icon: 'none', title: '拒收/不合格时入库须为 0' }); return
  }
  const lossQty = Number(form.value.lossQty) || 0
  const payload = {
    requestNo: currentRequestNo.value,
    purchaseItemId: form.value.purchaseItemId,
    areaId: areas.value.length ? areas.value[areaIndex.value].id : undefined,
    arrivalQty: Number(form.value.arrivalQty) || 0,
    lossQty,
    lossReason: lossQty > 0 ? '运输挤压' : undefined,
    lossBearer: lossQty > 0 ? bearerValues[bearerIndex.value] : undefined,
    qualityResult: q,
    rejectQty: Number(form.value.rejectQty) || 0,
    rejectReason: Number(form.value.rejectQty) > 0 ? '小程序登记拒收' : undefined,
    inQty: inQty.value
  }
  submitting.value = true
  submitArrival(payload).then(res => {
    uni.showToast({ icon: 'success', title: '登记成功 ' + (res?.arrivalNo || '') })
    formVisible.value = false
    loadTasks()
  }).finally(() => { submitting.value = false })
}
onMounted(loadTasks)
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f7fa; padding-bottom: 40rpx; }
.topbar { display: flex; align-items: center; justify-content: space-between; padding: 24rpx 28rpx; background: #304156; color: #fff; }
.page-title { font-size: 32rpx; font-weight: 600; }
.refresh { font-size: 26rpx; }
.note { padding: 18rpx 28rpx; font-size: 22rpx; color: #e6a23c; background: #fdf6ec; line-height: 34rpx; }
.empty { padding: 100rpx 40rpx; text-align: center; font-size: 26rpx; color: #909399; }
.task-list { padding: 20rpx 24rpx; display: flex; flex-direction: column; gap: 16rpx; }
.task-card { background: #fff; border-radius: 14rpx; overflow: hidden; }
.task-head { display: flex; align-items: center; justify-content: space-between; padding: 24rpx; }
.task-info { display: flex; flex-direction: column; gap: 8rpx; }
.order-no { font-size: 28rpx; font-weight: 600; color: #303133; }
.order-sub { font-size: 22rpx; color: #909399; }
.arrow { font-size: 24rpx; color: #409eff; }
.task-body { border-top: 1rpx solid #eee; padding: 0 24rpx; }
.item-row { display: flex; align-items: center; justify-content: space-between; padding: 20rpx 0; border-bottom: 1rpx solid #f5f5f5; }
.item-row:last-child { border-bottom: none; }
.item-main { display: flex; flex-direction: column; gap: 6rpx; flex: 1; }
.item-name { font-size: 26rpx; color: #303133; }
.item-sub { font-size: 22rpx; color: #909399; }
.item-action { font-size: 24rpx; color: #07c160; padding: 8rpx 20rpx; border: 1rpx solid #07c160; border-radius: 24rpx; }
.item-done { font-size: 22rpx; color: #c0c4cc; }
.mask { position: fixed; inset: 0; background: rgba(0,0,0,0.45); display: flex; align-items: flex-end; z-index: 99; }
.sheet { width: 100%; background: #fff; border-radius: 24rpx 24rpx 0 0; padding: 28rpx; }
.sheet-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20rpx; }
.sheet-title { font-size: 30rpx; font-weight: 600; }
.sheet-close { font-size: 44rpx; color: #909399; line-height: 1; }
.sheet-body { max-height: 62vh; overflow-y: auto; }
.field { display: flex; align-items: center; justify-content: space-between; padding: 16rpx 0; border-bottom: 1rpx solid #f5f5f5; }
.label { font-size: 26rpx; color: #606266; }
.value { font-size: 26rpx; color: #303133; }
.input { background: #f5f7fa; border-radius: 8rpx; padding: 12rpx 16rpx; font-size: 26rpx; text-align: right; width: 260rpx; }
.picker { font-size: 26rpx; color: #303133; text-align: right; min-width: 260rpx; }
.calc { padding: 20rpx 0; font-size: 26rpx; color: #606266; }
.calc-num { font-size: 34rpx; font-weight: 700; color: #07c160; }
.req-no { font-size: 20rpx; color: #c0c4cc; padding-bottom: 16rpx; }
.btn-primary { background: #304156; color: #fff; font-size: 30rpx; border-radius: 12rpx; height: 88rpx; line-height: 88rpx; margin-top: 12rpx; }
</style>
