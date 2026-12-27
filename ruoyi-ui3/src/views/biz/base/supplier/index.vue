<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" v-show="showSearch" label-width="70px">
      <el-form-item label="名称">
        <el-input v-model="queryParams.name" placeholder="请输入供应商名称" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="联系人">
        <el-input v-model="queryParams.contact" placeholder="请输入联系人" clearable @keyup.enter="handleQuery" />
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
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['biz:supplier:list']">新增供应商</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="ID" prop="id" width="80" />
      <el-table-column label="供应商名称" prop="name" min-width="160" />
      <el-table-column label="联系人" prop="contact" width="110" />
      <el-table-column label="联系电话" prop="phone" width="130" />
      <el-table-column label="地址" prop="address" min-width="180" show-overflow-tooltip />
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === '0' ? 'success' : 'danger'">{{ row.status === '0' ? '正常' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleUpdate(row)" v-hasPermi="['biz:supplier:list']">编辑</el-button>
          <el-button link type="warning" @click="toggleStatus(row)" v-hasPermi="['biz:supplier:list']">
            {{ row.status === '0' ? '停用' : '启用' }}
          </el-button>
          <el-button link type="danger" @click="handleDelete(row)" v-hasPermi="['biz:supplier:list']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" v-model="open" width="560px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="供应商名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入供应商名称" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="form.contact" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio value="0">正常</el-radio>
            <el-radio value="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="open = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="BizSupplier">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listSupplier, addSupplier, updateSupplier, delSupplier } from '@/api/biz/baseData'

const loading = ref(false)
const showSearch = ref(true)
const total = ref(0)
const list = ref([])
const open = ref(false)
const title = ref('')
const formRef = ref()
const queryParams = reactive({ pageNum: 1, pageSize: 10, name: '', contact: '', status: '' })
const form = reactive({ id: undefined, name: '', contact: '', phone: '', address: '', status: '0', remark: '' })
const rules = { name: [{ required: true, message: '供应商名称不能为空', trigger: 'blur' }] }

function getList() {
  loading.value = true
  listSupplier(queryParams).then(res => {
    list.value = res.rows || []
    total.value = res.total || 0
  }).finally(() => { loading.value = false })
}
function handleQuery() { queryParams.pageNum = 1; getList() }
function resetQuery() {
  queryParams.name = ''; queryParams.contact = ''; queryParams.status = ''
  handleQuery()
}
function resetForm() {
  Object.assign(form, { id: undefined, name: '', contact: '', phone: '', address: '', status: '0', remark: '' })
}
function handleAdd() { resetForm(); title.value = '新增供应商'; open.value = true }
function handleUpdate(row) { resetForm(); Object.assign(form, row); title.value = '编辑供应商'; open.value = true }
function submitForm() {
  formRef.value.validate(valid => {
    if (!valid) return
    const api = form.id ? updateSupplier : addSupplier
    api(form).then(() => { ElMessage.success('保存成功'); open.value = false; getList() })
  })
}
function toggleStatus(row) {
  const next = row.status === '0' ? '1' : '0'
  ElMessageBox.confirm(`确认${next === '1' ? '停用' : '启用'}供应商「${row.name}」？`, '提示', { type: 'warning' })
    .then(() => updateSupplier({ ...row, status: next }).then(() => { ElMessage.success('操作成功'); getList() }))
}
function handleDelete(row) {
  ElMessageBox.confirm(`确认删除供应商「${row.name}」？`, '警告', { type: 'warning' })
    .then(() => delSupplier(row.id).then(() => { ElMessage.success('删除成功'); getList() }))
}
onMounted(getList)
</script>
