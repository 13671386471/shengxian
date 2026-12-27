<template>
  <view class="page">
    <view class="topbar"><text class="page-title">扫码盘点</text><text class="refresh" @click="loadTasks">刷新</text></view>
    <view class="note">扫码累加实盘数，断网时本地暂存；联网后批量提交，失败重试沿用原幂等请求号，不重复产生盈亏。</view>

    <view v-if="!checkId" class="task-list">
      <view v-if="loading" class="empty"><text>加载中...</text></view>
      <view v-else-if="!tasks.length" class="empty"><text>暂无待盘任务（请先到 PC 创建盘点单）</text></view>
      <view v-for="t in tasks" :key="t.id" class="card" @click="selectTask(t)">
        <view class="row"><text class="no">{{ t.checkNo }}</text><text class="tag">{{ t.itemCount||0 }} 个明细</text></view>
        <text class="sub">{{ t.isRecheck==='Y'?'复盘单':'常规盘点' }} · {{ (t.createTime||'').slice(0,16) }}</text>
      </view>
      <button class="btn-primary" @click="createTask">创建盘点任务（常温区）</button>
    </view>

    <view v-else>
      <view class="card">
        <view class="row"><text class="no">{{ checkNo }}</text><text class="back" @click="back">切换任务</text></view>
        <view class="draft-bar">
          <text>待提交 {{ draftCount }} 条</text>
          <text>{{ draft.updatedAt ? '最后同步 '+draft.updatedAt.slice(11,19) : '尚无草稿' }}</text>
        </view>
      </view>
      <view class="card">
        <text class="section">扫码录入</text>
        <button class="btn-scan" @click="scan">调起扫码</button>
        <view class="search-row">
          <input class="input" v-model="keyword" placeholder="条码/名称/拼音码兜底检索" />
          <text class="search-btn" @click="search">检索</text>
        </view>
        <view v-for="p in searchResult" :key="p.id" class="search-item" @click="addProduct(p)">
          <text class="name">{{ p.name }}</text><text class="sub">{{ p.barcode||p.pinyinCode||'' }}</text><text class="add">+</text>
        </view>
      </view>
      <view class="card">
        <text class="section">待盘明细（账面数）</text>
        <view v-for="it in items" :key="it.id" class="item">
          <view class="row"><text class="name">{{ it.productName||it.productId }}</text><text class="sub">账面 {{ it.bookQty }} {{ it.baseUnit }}</text></view>
          <text class="sub">实盘累计 {{ draftQty(it.productId,it.areaId) }}</text>
        </view>
      </view>
      <button class="btn-primary" :loading="submitting" :disabled="!draftCount" @click="submitDraft">批量提交（{{ draftCount }} 条）</button>
    </view>
  </view>
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import { checkTasks, checkItems, createCheck, checkProduct, submitCheck } from '@/api/staff'
import { useCheckDraftStore } from '@/store/checkDraft'
import { useUserStore } from '@/store/user'
const user=useUserStore(), draftStore=useCheckDraftStore()
const loading=ref(false), tasks=ref([]), items=ref([]), searchResult=ref([]), keyword=ref('')
const checkId=ref(null), checkNo=ref(''), submitting=ref(false)
const draft=computed(()=>({requestNo:draftStore.requestNo, items:draftStore.items, updatedAt:draftStore.updatedAt}))
const draftCount=computed(()=>Object.keys(draftStore.items||{}).length)
function draftQty(pid,aid){ return (draftStore.items||{})[`${pid}:${aid}`]?.qty||0 }
function loadTasks(){
  if(!user.staffToken){uni.redirectTo({url:'/pages/staff/login/index'});return}
  loading.value=true
  checkTasks().then(d=>tasks.value=d||[]).finally(()=>loading.value=false)
}
function selectTask(t){ checkId.value=t.id; checkNo.value=t.checkNo; draftStore.load(t.id); loadItems() }
function back(){ checkId.value=null; items.value=[]; loadTasks() }
function loadItems(){ checkItems(checkId.value).then(d=>items.value=d||[]) }
async function createTask(){
  try{ const c=await createCheck({requestNo:`MINI_CHECK_${Date.now()}`,areaIds:[1],remark:'小程序创建'});
    uni.showToast({title:'盘点任务已创建',icon:'success'}); selectTask(c)
  }catch(e){}
}
function scan(){
  uni.scanCode({ success: async (res)=>{
    const kw=res.result||''
    const list=await checkProduct(kw).catch(()=>[])
    if(!list.length){ uni.showToast({icon:'none',title:'未匹配商品，请用名称/拼音码检索'}); keyword.value=kw; searchResult.value=[]; return }
    addProduct(list[0])
  }, fail:()=>uni.showToast({icon:'none',title:'扫码取消，可用检索兜底'}) })
}
async function search(){ if(!keyword.value.trim())return; searchResult.value=await checkProduct(keyword.value.trim()).catch(()=>[]) }
function addProduct(p){
  if(!checkId.value)return
  const area=items.value.find(i=>i.productId===p.id)?.areaId || 1
  draftStore.scan(p.id, area, 1)
  uni.showToast({icon:'none',title:'已累加 1'})
}
async function submitDraft(){
  const list=Object.values(draftStore.items||{}).map(x=>({productId:x.productId,areaId:x.areaId,qty:x.qty}))
  if(!list.length)return
  submitting.value=true
  try{
    await submitCheck({requestNo:draftStore.requestNo,checkId:checkId.value,items:list})
    uni.showToast({title:'提交成功',icon:'success'})
    draftStore.clear(); loadItems()
  }catch(e){ /* 草稿与 requestNo 保留，重试不重复累加 */ }
  finally{submitting.value=false}
}
onMounted(loadTasks)
</script>
<style scoped>
.page{padding:24rpx;}.topbar{display:flex;justify-content:space-between;padding:8rpx 0 12rpx;}
.page-title{font-size:36rpx;font-weight:600;color:#303133;}.refresh{font-size:26rpx;color:#07c160;}
.note{font-size:24rpx;color:#909399;line-height:36rpx;margin:8rpx 8rpx 20rpx;}
.card{background:#fff;border-radius:16rpx;padding:28rpx;margin-bottom:20rpx;display:flex;flex-direction:column;gap:14rpx;}
.row{display:flex;flex-direction:row;justify-content:space-between;align-items:center;}
.no{font-size:30rpx;font-weight:600;color:#303133;}.tag{font-size:24rpx;color:#07c160;background:#e8f8ee;padding:6rpx 14rpx;border-radius:8rpx;}
.back{font-size:24rpx;color:#07c160;}.sub{font-size:24rpx;color:#909399;}
.section{font-size:30rpx;font-weight:600;color:#303133;}
.draft-bar{display:flex;justify-content:space-between;font-size:24rpx;color:#606266;background:#f4f4f5;padding:16rpx;border-radius:8rpx;}
.btn-scan{background:#07c160;color:#fff;border-radius:12rpx;font-size:28rpx;}
.search-row{display:flex;flex-direction:row;gap:16rpx;align-items:center;}
.input{flex:1;height:64rpx;border:1rpx solid #dcdfe6;border-radius:8rpx;padding:0 16rpx;font-size:26rpx;}
.search-btn{font-size:26rpx;color:#07c160;}
.search-item{display:flex;flex-direction:row;justify-content:space-between;align-items:center;border-top:1rpx solid #f0f0f0;padding-top:14rpx;}
.name{font-size:28rpx;color:#303133;}.add{font-size:36rpx;color:#07c160;}
.item{border-top:1rpx solid #f0f0f0;padding-top:14rpx;display:flex;flex-direction:column;gap:6rpx;}
.btn-primary{background:#07c160;color:#fff;border-radius:12rpx;font-size:30rpx;}
.empty{padding:100rpx 0;text-align:center;color:#909399;font-size:28rpx;}
</style>
