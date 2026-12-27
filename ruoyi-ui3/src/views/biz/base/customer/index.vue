<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" v-show="showSearch" label-width="70px">
      <el-form-item label="客户名称">
        <el-input v-model="queryParams.name" placeholder="请输入客户名称" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="客户等级">
        <el-select v-model="queryParams.level" placeholder="全部" clearable style="width: 110px">
          <el-option v-for="d in levelOptions" :key="d.value" :label="d.label" :value="d.value" />
        </el-select>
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
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['biz:customer:list']">新增客户</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="ID" prop="id" width="80" />
      <el-table-column label="客户名称" prop="name" min-width="150" />
      <el-table-column label="等级" prop="level" width="90" />
      <el-table-column label="账期" width="90">
        <template #default="{ row }">{{ row.creditDays || 0 }} 天</template>
      </el-table-column>
      <el-table-column label="指定报价方案" prop="pricePlanId" width="120">
        <template #default="{ row }">{{ row.pricePlanId || '按等级/默认' }}</template>
      </el-table-column>
      <el-table-column label="业务员ID" prop="salesmanId" width="100" />
      <el-table-column label="联系电话" prop="phone" width="130" />
      <el-table-column label="状态" width="85" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === '0' ? 'success' : 'danger'">{{ row.status === '0' ? '正常' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="240" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="showBind(row)" v-hasPermi="['biz:customer:bind']">绑定码</el-button>
          <el-button link type="primary" @click="handleUpdate(row)" v-hasPermi="['biz:customer:list']">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)" v-hasPermi="['biz:customer:list']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" v-model="open" width="620px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="客户名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入客户名称" />
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="客户等级">
              <el-select v-model="form.level" placeholder="请选择" clearable style="width: 100%">
                <el-option v-for="d in levelOptions" :key="d.value" :label="d.label" :value="d.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="约定账期(天)">
              <el-input-number v-model="form.creditDays" :min="0" :max="365" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="指定报价方案ID">
              <el-input-number v-model="form.pricePlanId" :min="0" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="业务员ID">
              <el-input-number v-model="form.salesmanId" :min="0" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" placeholder="绑定小程序时校验预留手机号" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio value="0">正常</el-radio>
            <el-radio value="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="open = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog title="小程序客户绑定码" v-model="bindOpen" width="460px" append-to-body>
      <el-alert type="info" :closable="false" show-icon
        title="将绑定码交给客户，在小程序「客户绑定」页输入并校验预留手机号；30 分钟内有效，一个微信仅可绑定一个客户。" />
      <div style="text-align: center; padding: 24px 0">
        <div style="font-size: 13px; color: #909399">客户：{{ bindInfo.customerName }}</div>
        <div style="font-size: 30px; font-weight: 700; letter-spacing: 3px; margin: 14px 0">{{ bindInfo.bindCode }}</div>
        <el-button type="primary" plain @click="copyCode">复制绑定码</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup name="BizCustomer">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listCustomer, addCustomer, updateCustomer, delCustomer, customerBindCode } from '@/api/biz/baseData'

const loading = ref(false)
const showSearch = ref(true)
const total = ref(0)
const list = ref([])
const open = ref(false)
const title = ref('')
const bindOpen = ref(false)
const bindInfo = reactive({ bindCode: '', customerName: '' })
const formRef = ref()
const levelOptions = [
  { label: 'A级', value: 'A' },
  { label: 'B级', value: 'B' },
  { label: 'C级', value: 'C' }
]
const queryParams = reactive({ pageNum: 1, pageSize: 10, name: '', level: '', status: '' })
const form = reactive({ id: undefined, name: '', level: '', creditDays: 0, creditStartBasis: 'DELIVER', pricePlanId: undefined, salesmanId: undefined, phone: '', address: '', status: '0', remark: '' })
const rules = { name: [{ required: true, message: '客户名称不能为空', trigger: 'blur' }] }

function getList() {
  loading.value = true
  listCustomer(queryParams).then(res => { list.value = res.rows || []; total.value = res.total || 0 })
    .finally(() => { loading.value = false })
}
function handleQuery() { queryParams.pageNum = 1; getList() }
function resetQuery() { queryParams.name = ''; queryParams.level = ''; queryParams.status = ''; handleQuery() }
function resetForm() {
  Object.assign(form, { id: undefined, name: '', level: '', creditDays: 0, creditStartBasis: 'DELIVER', pricePlanId: undefined, salesmanId: undefined, phone: '', address: '', status: '0', remark: '' })
}
function handleAdd() { resetForm(); title.value = '新增客户'; open.value = true }
function handleUpdate(row) { resetForm(); Object.assign(form, row); title.value = '编辑客户'; open.value = true }
function submitForm() {
  formRef.value.validate(valid => {
    if (!valid) return
    const api = form.id ? updateCustomer : addCustomer
    api(form).then(() => { ElMessage.success('保存成功'); open.value = false; getList() })
  })
}
function handleDelete(row) {
  ElMessageBox.confirm(`确认删除客户「${row.name}」？`, '警告', { type: 'warning' })
    .then(() => delCustomer(row.id).then(() => { ElMessage.success('删除成功'); getList() }))
}
function showBind(row) {
  customerBindCode(row.id).then(res => {
    bindInfo.bindCode = res.bindCode
    bindInfo.customerName = res.customerName
    bindOpen.value = true
  })
}
function copyCode() {
  navigator.clipboard?.writeText(bindInfo.bindCode).then(() => ElMessage.success('已复制'))
}
onMounted(getList)
</script>
