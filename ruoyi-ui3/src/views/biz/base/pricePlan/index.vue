<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="方案名称">
        <el-input v-model="queryParams.name" placeholder="请输入方案名称" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="适用类型">
        <el-select v-model="queryParams.targetType" placeholder="全部" clearable style="width: 130px">
          <el-option label="指定客户" value="CUSTOMER" />
          <el-option label="客户等级" value="LEVEL" />
          <el-option label="默认" value="DEFAULT" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 110px">
          <el-option label="启用" value="0" />
          <el-option label="停用" value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['biz:pricePlan:list']">新增方案</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button plain icon="Check" @click="matchOpen = true" v-hasPermi="['biz:pricePlan:list']">报价试算</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="ID" prop="id" width="70" />
      <el-table-column label="方案名称" prop="name" min-width="150" />
      <el-table-column label="适用类型" width="110">
        <template #default="{ row }">{{ targetTypeLabel(row.targetType) }}</template>
      </el-table-column>
      <el-table-column label="适用目标" prop="targetId" width="110">
        <template #default="{ row }">{{ row.targetType === 'DEFAULT' ? '-' : row.targetId }}</template>
      </el-table-column>
      <el-table-column label="生效时间" prop="effectiveTime" width="160" />
      <el-table-column label="失效时间" prop="expireTime" width="160">
        <template #default="{ row }">{{ row.expireTime || '长期' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === '0' ? 'success' : 'danger'">{{ row.status === '0' ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleItems(row)" v-hasPermi="['biz:pricePlan:list']">商品报价明细</el-button>
          <el-button link type="primary" @click="handleUpdate(row)" v-hasPermi="['biz:pricePlan:list']">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)" v-hasPermi="['biz:pricePlan:list']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" v-model="open" width="760px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="方案名称" prop="name"><el-input v-model="form.name" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="适用类型" prop="targetType">
              <el-select v-model="form.targetType" style="width: 100%" @change="onTargetTypeChange">
                <el-option label="指定客户" value="CUSTOMER" />
                <el-option label="客户等级" value="LEVEL" />
                <el-option label="默认" value="DEFAULT" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item :label="targetLabel" prop="targetId">
              <el-input v-if="form.targetType !== 'LEVEL'" v-model="form.targetId" :disabled="form.targetType === 'DEFAULT'" placeholder="客户ID" />
              <el-select v-else v-model="form.targetId" placeholder="请选择等级" style="width: 100%">
                <el-option label="A级" value="A" />
                <el-option label="B级" value="B" />
                <el-option label="C级" value="C" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio value="0">启用</el-radio>
                <el-radio value="1">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="商品报价">
          <el-button size="small" type="primary" plain icon="Plus" @click="addItem">添加商品行</el-button>
          <el-table :data="form.items" border size="small" style="margin-top: 8px">
            <el-table-column label="商品" width="240">
              <template #default="{ row }">
                <el-select v-model="row.productId" filterable placeholder="选择商品" style="width: 100%">
                  <el-option v-for="p in products" :key="p.id" :label="p.name + (p.spec ? ' / ' + p.spec : '')" :value="p.id" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="销售单价" width="160">
              <template #default="{ row }">
                <el-input-number v-model="row.salePrice" :min="0" :precision="2" controls-position="right" style="width: 100%" />
              </template>
            </el-table-column>
            <el-table-column label="操作" align="center">
              <template #default="scope">
                <el-button link type="danger" @click="form.items.splice(scope.$index, 1)">移除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="open = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog title="报价试算（客户专属 > 等级 > 默认）" v-model="matchOpen" width="480px" append-to-body>
      <el-form :model="matchForm" label-width="90px">
        <el-form-item label="客户ID"><el-input-number v-model="matchForm.customerId" :min="1" style="width: 100%" /></el-form-item>
        <el-form-item label="商品ID"><el-input-number v-model="matchForm.productId" :min="1" style="width: 100%" /></el-form-item>
      </el-form>
      <el-button type="primary" @click="doMatch">试算命中价格</el-button>
      <el-alert v-if="matchResult" style="margin-top: 12px" :type="matchResult.sale_price ? 'success' : 'error'" :closable="false"
        :title="matchResult.sale_price ? `命中 ${matchResult.target_type} 方案，单价 ¥${matchResult.sale_price}` : '未命中有效报价（B1003）'" />
    </el-dialog>
  </div>
</template>

<script setup name="BizPricePlan">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listPricePlan, addPricePlan, updatePricePlan, delPricePlan, matchPrice, listProduct } from '@/api/biz/baseData'

const loading = ref(false)
const showSearch = ref(true)
const total = ref(0)
const list = ref([])
const products = ref([])
const open = ref(false)
const matchOpen = ref(false)
const matchResult = ref(null)
const title = ref('')
const formRef = ref()
const matchForm = reactive({ customerId: 1, productId: 1 })
const queryParams = reactive({ pageNum: 1, pageSize: 10, name: '', targetType: '', status: '' })
const form = reactive({ id: undefined, name: '', targetType: 'DEFAULT', targetId: '0', effectiveTime: undefined, expireTime: undefined, status: '0', remark: '', items: [] })
const rules = {
  name: [{ required: true, message: '方案名称不能为空', trigger: 'blur' }],
  targetType: [{ required: true, message: '适用类型不能为空', trigger: 'change' }]
}
const targetLabel = computed(() => {
  if (form.targetType === 'CUSTOMER') return '指定客户ID'
  if (form.targetType === 'LEVEL') return '客户等级'
  return '适用目标'
})

function targetTypeLabel(t) {
  return { CUSTOMER: '指定客户', LEVEL: '客户等级', DEFAULT: '默认' }[t] || t
}
function getList() {
  loading.value = true
  listPricePlan(queryParams).then(res => { list.value = res.rows || []; total.value = res.total || 0 })
    .finally(() => { loading.value = false })
}
function handleQuery() { queryParams.pageNum = 1; getList() }
function resetQuery() { queryParams.name = ''; queryParams.targetType = ''; queryParams.status = ''; handleQuery() }
function resetForm() {
  Object.assign(form, { id: undefined, name: '', targetType: 'DEFAULT', targetId: '0', effectiveTime: undefined, expireTime: undefined, status: '0', remark: '', items: [] })
}
function onTargetTypeChange() {
  form.targetId = form.targetType === 'DEFAULT' ? '0' : (form.targetType === 'LEVEL' ? 'A' : '')
}
function addItem() { form.items.push({ productId: undefined, salePrice: 0 }) }
function handleAdd() { resetForm(); title.value = '新增报价方案'; open.value = true }
function handleUpdate(row) {
  resetForm()
  Object.assign(form, row)
  form.targetId = row.targetId == null ? '0' : String(row.targetId)
  title.value = '编辑报价方案'
  open.value = true
}
function handleItems(row) { handleUpdate(row) }
function submitForm() {
  formRef.value.validate(valid => {
    if (!valid) return
    const api = form.id ? updatePricePlan : addPricePlan
    api(form).then(() => { ElMessage.success('保存成功'); open.value = false; getList() })
  })
}
function handleDelete(row) {
  ElMessageBox.confirm(`确认删除报价方案「${row.name}」？`, '警告', { type: 'warning' })
    .then(() => delPricePlan(row.id).then(() => { ElMessage.success('删除成功'); getList() }))
}
function doMatch() {
  matchResult.value = null
  matchPrice(matchForm.customerId, matchForm.productId)
    .then(res => { matchResult.value = res })
    .catch(() => { matchResult.value = { sale_price: null, target_type: 'NONE' } })
}
onMounted(() => {
  getList()
  listProduct({ pageNum: 1, pageSize: 500 }).then(res => { products.value = res.rows || [] })
})
</script>
