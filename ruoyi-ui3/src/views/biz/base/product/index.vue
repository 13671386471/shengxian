<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" v-show="showSearch" label-width="70px">
      <el-form-item label="商品名称">
        <el-input v-model="queryParams.name" placeholder="请输入商品名称" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="分类">
        <el-select v-model="queryParams.category" placeholder="全部" clearable style="width: 110px">
          <el-option v-for="d in categoryOptions" :key="d.value" :label="d.label" :value="d.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="条码">
        <el-input v-model="queryParams.barcode" placeholder="请输入条码" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 110px">
          <el-option label="正常" value="0" />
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
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['biz:product:list']">新增商品</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button plain icon="Printer" @click="handleBatchBarcode" v-hasPermi="['biz:product:barcode']">批量生成条码标签</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="list" border @selection-change="rows => selected = rows">
      <el-table-column type="selection" width="45" align="center" />
      <el-table-column label="ID" prop="id" width="70" />
      <el-table-column label="商品名称" prop="name" min-width="130" />
      <el-table-column label="分类" prop="category" width="80" />
      <el-table-column label="规格" prop="spec" width="100" />
      <el-table-column label="基本单位" prop="baseUnit" width="80" />
      <el-table-column label="辅助单位" prop="auxUnit" width="80" />
      <el-table-column label="换算率" width="90">
        <template #default="{ row }">{{ row.convertRate }}</template>
      </el-table-column>
      <el-table-column label="条码" prop="barcode" width="140" />
      <el-table-column label="拼音码" prop="pinyinCode" width="90" />
      <el-table-column label="温层" prop="storageTemp" width="75" />
      <el-table-column label="最低库存" prop="minStock" width="90" />
      <el-table-column label="状态" width="75" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === '0' ? 'success' : 'danger'">{{ row.status === '0' ? '正常' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleUpdate(row)" v-hasPermi="['biz:product:list']">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)" v-hasPermi="['biz:product:list']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" v-model="open" width="680px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="商品名称" prop="name"><el-input v-model="form.name" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" prop="category">
              <el-select v-model="form.category" placeholder="请选择" style="width: 100%">
                <el-option v-for="d in categoryOptions" :key="d.value" :label="d.label" :value="d.value" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="规格"><el-input v-model="form.spec" /></el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="基本单位" prop="baseUnit"><el-input v-model="form.baseUnit" placeholder="斤/kg/瓶" /></el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="辅助单位"><el-input v-model="form.auxUnit" placeholder="筐/件/箱" /></el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="换算率">
              <el-input-number v-model="form.convertRate" :min="0.001" :precision="3" :step="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="16">
            <div class="convert-tip">1 {{ form.auxUnit || '辅助单位' }} = {{ form.convertRate || 1 }} {{ form.baseUnit || '基本单位' }}（库存按基本单位记账）</div>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="条码"><el-input v-model="form.barcode" placeholder="唯一条码，可留空" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="拼音码"><el-input v-model="form.pinyinCode" placeholder="扫码检索兜底" /></el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="温层">
              <el-select v-model="form.storageTemp" placeholder="请选择" clearable style="width: 100%">
                <el-option v-for="d in tempOptions" :key="d.value" :label="d.label" :value="d.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="是否称重">
              <el-radio-group v-model="form.isWeigh">
                <el-radio value="Y">是</el-radio>
                <el-radio value="N">否</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="最低库存">
              <el-input-number v-model="form.minStock" :min="0" :precision="3" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="默认供应商ID">
              <el-input-number v-model="form.defaultSupplierId" :min="0" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio value="0">正常</el-radio>
                <el-radio value="1">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="open = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog title="条码标签数据" v-model="barcodeOpen" width="600px" append-to-body>
      <el-table :data="barcodeLabels" border size="small">
        <el-table-column label="商品" prop="name" />
        <el-table-column label="规格" prop="spec" />
        <el-table-column label="基本单位" prop="baseUnit" />
        <el-table-column label="条码" prop="barcode" />
      </el-table>
      <template #footer><el-button @click="barcodeOpen = false">关闭</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup name="BizProduct">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listProduct, addProduct, updateProduct, delProduct, batchBarcode } from '@/api/biz/baseData'

const loading = ref(false)
const showSearch = ref(true)
const total = ref(0)
const list = ref([])
const selected = ref([])
const open = ref(false)
const barcodeOpen = ref(false)
const barcodeLabels = ref([])
const title = ref('')
const formRef = ref()
const categoryOptions = [
  { label: '蔬菜', value: '蔬菜' }, { label: '肉禽', value: '肉禽' },
  { label: '干货', value: '干货' }, { label: '调料', value: '调料' }
]
const tempOptions = [
  { label: '常温', value: '常温' }, { label: '冷藏', value: '冷藏' }, { label: '冷冻', value: '冷冻' }
]
const queryParams = reactive({ pageNum: 1, pageSize: 10, name: '', category: '', barcode: '', status: '' })
const form = reactive({ id: undefined, name: '', category: '蔬菜', spec: '', baseUnit: '斤', auxUnit: '', convertRate: 1, barcode: '', pinyinCode: '', defaultSupplierId: undefined, storageTemp: '常温', isWeigh: 'Y', minStock: 0, imageUrl: '', status: '0', remark: '' })
const rules = {
  name: [{ required: true, message: '商品名称不能为空', trigger: 'blur' }],
  category: [{ required: true, message: '分类不能为空', trigger: 'change' }],
  baseUnit: [{ required: true, message: '基本单位不能为空', trigger: 'blur' }]
}

function getList() {
  loading.value = true
  listProduct(queryParams).then(res => { list.value = res.rows || []; total.value = res.total || 0 })
    .finally(() => { loading.value = false })
}
function handleQuery() { queryParams.pageNum = 1; getList() }
function resetQuery() { queryParams.name = ''; queryParams.category = ''; queryParams.barcode = ''; queryParams.status = ''; handleQuery() }
function resetForm() {
  Object.assign(form, { id: undefined, name: '', category: '蔬菜', spec: '', baseUnit: '斤', auxUnit: '', convertRate: 1, barcode: '', pinyinCode: '', defaultSupplierId: undefined, storageTemp: '常温', isWeigh: 'Y', minStock: 0, imageUrl: '', status: '0', remark: '' })
}
function handleAdd() { resetForm(); title.value = '新增商品'; open.value = true }
function handleUpdate(row) { resetForm(); Object.assign(form, row); title.value = '编辑商品'; open.value = true }
function submitForm() {
  formRef.value.validate(valid => {
    if (!valid) return
    const api = form.id ? updateProduct : addProduct
    api(form).then(() => { ElMessage.success('保存成功'); open.value = false; getList() })
  })
}
function handleDelete(row) {
  ElMessageBox.confirm(`确认删除商品「${row.name}」？`, '警告', { type: 'warning' })
    .then(() => delProduct(row.id).then(() => { ElMessage.success('删除成功'); getList() }))
}
function handleBatchBarcode() {
  const ids = selected.value.map(r => r.id)
  if (!ids.length) { ElMessage.warning('请先勾选商品'); return }
  batchBarcode(ids).then(res => { barcodeLabels.value = res || []; barcodeOpen.value = true })
}
onMounted(getList)
</script>

<style scoped>
.convert-tip { color: #606266; font-size: 12px; line-height: 32px; padding-left: 8px; }
</style>
