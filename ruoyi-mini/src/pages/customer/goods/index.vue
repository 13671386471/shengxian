<template>
  <view class="page">
    <view class="search-bar">
      <input v-model="keyword" class="search-input" placeholder="搜索商品名称" @confirm="loadGoods" />
      <text class="search-btn" @click="loadGoods">搜索</text>
    </view>
    <scroll-view scroll-x class="tabs">
      <text v-for="c in categories" :key="c" class="tab" :class="{ active: category === c }" @click="selectCategory(c)">{{ c }}</text>
    </scroll-view>

    <view v-if="!logged" class="empty">
      <text>请先登录并绑定客户身份后查看专属报价</text>
      <button class="btn-primary" @click="goLogin">去登录</button>
    </view>
    <view v-else-if="loading" class="empty"><text>加载中...</text></view>
    <view v-else-if="!goods.length" class="empty"><text>暂无商品</text></view>
    <view v-else class="goods-list">
      <view v-for="item in goods" :key="item.id" class="goods-card">
        <view class="goods-main">
          <text class="goods-name">{{ item.name }}</text>
          <text class="goods-spec">{{ item.spec || '—' }} · 基本单位 {{ item.baseUnit }}<text v-if="item.auxUnit"> · 1{{ item.auxUnit }}={{ item.convertRate }}{{ item.baseUnit }}</text></text>
          <view class="price-row">
            <text v-if="item.salePrice !== null" class="price">¥ {{ item.salePrice }}</text>
            <text v-else class="no-price">暂无报价</text>
            <text class="unit">/ {{ item.baseUnit }}</text>
          </view>
        </view>
        <button v-if="item.salePrice !== null" class="btn-add" @click="addToCart(item)">+ 加购</button>
      </view>
    </view>

    <view class="cart-bar" v-if="logged">
      <text class="cart-info">购物车 {{ cart.count }} 种 · ¥ {{ cart.amount.toFixed(2) }}</text>
      <button class="btn-cart" @click="goCart">去下单</button>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { goodsList } from '@/api/customer'
import { useUserStore } from '@/store/user'
import { useCartStore } from '@/store/cart'

const categories = ['全部', '蔬菜', '肉禽', '干货', '调料']
const category = ref('全部')
const keyword = ref('')
const loading = ref(false)
const goods = ref([])
const userStore = useUserStore()
const cart = useCartStore()
const logged = computed(() => userStore.role === 'customer')

function loadGoods() {
  if (!userStore.customerToken) { goods.value = []; return }
  loading.value = true
  goodsList({ category: category.value === '全部' ? '' : category.value, keyword: keyword.value })
    .then(res => { goods.value = res || [] })
    .finally(() => { loading.value = false })
}
function selectCategory(c) { category.value = c; loadGoods() }
function addToCart(item) {
  cart.add(item, 1)
  uni.showToast({ icon: 'none', title: '已加入购物车：' + item.name })
}
function goLogin() { uni.navigateTo({ url: '/pages/login/index' }) }
function goCart() { uni.navigateTo({ url: '/pages/customer/cart/index' }) }
onMounted(loadGoods)
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f7fa; padding-bottom: 120rpx; }
.search-bar { display: flex; align-items: center; gap: 16rpx; padding: 20rpx 24rpx; background: #fff; }
.search-input { flex: 1; background: #f5f7fa; border-radius: 10rpx; padding: 14rpx 20rpx; font-size: 26rpx; }
.search-btn { font-size: 28rpx; color: #07c160; }
.tabs { white-space: nowrap; background: #fff; padding: 0 24rpx 16rpx; border-bottom: 1rpx solid #eee; }
.tab { display: inline-block; padding: 10rpx 24rpx; margin-right: 12rpx; font-size: 26rpx; color: #606266; border-radius: 30rpx; }
.tab.active { background: #07c160; color: #fff; }
.goods-list { padding: 20rpx 24rpx; display: flex; flex-direction: column; gap: 16rpx; }
.goods-card { background: #fff; border-radius: 14rpx; padding: 24rpx; display: flex; align-items: center; justify-content: space-between; }
.goods-main { display: flex; flex-direction: column; gap: 10rpx; flex: 1; }
.goods-name { font-size: 30rpx; font-weight: 600; color: #303133; }
.goods-spec { font-size: 22rpx; color: #909399; }
.price-row { display: flex; align-items: baseline; gap: 6rpx; }
.price { font-size: 32rpx; font-weight: 700; color: #f56c6c; }
.no-price { font-size: 26rpx; color: #c0c4cc; }
.unit { font-size: 22rpx; color: #909399; }
.btn-add { margin: 0 0 0 16rpx; background: #07c160; color: #fff; font-size: 24rpx; border-radius: 30rpx; padding: 0 24rpx; height: 60rpx; line-height: 60rpx; }
.btn-primary { background: #07c160; color: #fff; font-size: 28rpx; border-radius: 10rpx; margin-top: 20rpx; }
.empty { padding: 80rpx 40rpx; text-align: center; font-size: 26rpx; color: #909399; display: flex; flex-direction: column; align-items: center; }
.cart-bar { position: fixed; left: 0; right: 0; bottom: 0; background: #fff; border-top: 1rpx solid #eee; padding: 16rpx 24rpx; display: flex; align-items: center; justify-content: space-between; }
.cart-info { font-size: 26rpx; color: #303133; }
.btn-cart { background: #07c160; color: #fff; font-size: 26rpx; border-radius: 30rpx; padding: 0 36rpx; height: 68rpx; line-height: 68rpx; }
</style>
