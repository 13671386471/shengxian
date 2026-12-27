<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" v-show="showSearch" label-width="70px">
      <el-form-item label="编码">
        <el-input v-model="queryParams.code" placeholder="请输入库区编码" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="名称">
        <el-input v-model="queryParams.name" placeholder="请输入库区名称" clearable @keyup.enter="handleQuery" />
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
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['biz:area:list']">新增库区</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="ID" prop="id" width="80" />
      <el-table-column label="编码" prop="code" width="120" />
      <el-table-column label="库区名称" prop="name" min-width="140" />
      <el-table-column label="温层类型" prop="type" width="110" />
      <el-table-column label="状态" width="85" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === '0' ? 'success' : 'danger'">{{ row.status === '0' ? '正常' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleUpdate(row)" v-hasPermi="['biz:area:list']">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)" v-hasPermi="['biz:area:list']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" v-model="open" width="480px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="95px">
        <el-form-item label="库区编码" prop="code"><el-input v-model="form.code" placeholder="如 A01" /></el-form-item>
        <el-form-item label="库区名称" prop="name"><el-input v-model="form.name" placeholder="如 常温库" /></el-form-item>
        <el-form-item label="温层类型">
          <el-select v-model="form.type" placeholder="请选择" clearable style="width: 100%">
            <el-option label="常温" value="常温" />
            <el-option label="冷藏" value="冷藏" />
            <el-option label="冷冻" value="冷冻" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio value="0">正常</el-radio>
            <el-radio value="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="open = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="BizWarehouseArea">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listArea, addArea, updateArea, delArea } from '@/api/biz/baseData'

const loading = ref(false)
const showSearch = ref(true)
const total = ref(0)
const list = ref([])
const open = ref(false)
const title = ref('')
const formRef = ref()
const queryParams = reactive({ pageNum: 1, pageSize: 10, code: '', name: '', status: '' })
const form = reactive({ id: undefined, code: '', name: '', type: '', status: '0', remark: '' })
const rules = {
  code: [{ required: true, message: '库区编码不能为空', trigger: 'blur' }],
  name: [{ required: true, message: '库区名称不能为空', trigger: 'blur' }]
}

function getList() {
  loading.value = true
  listArea(queryParams).then(res => { list.value = res.rows || []; total.value = res.total || 0 })
    .finally(() => { loading.value = false })
}
function handleQuery() { queryParams.pageNum = 1; getList() }
function resetQuery() { queryParams.code = ''; queryParams.name = ''; queryParams.status = ''; handleQuery() }
function resetForm() { Object.assign(form, { id: undefined, code: '', name: '', type: '', status: '0', remark: '' }) }
function handleAdd() { resetForm(); title.value = '新增库区'; open.value = true }
function handleUpdate(row) { resetForm(); Object.assign(form, row); title.value = '编辑库区'; open.value = true }
function submitForm() {
  formRef.value.validate(valid => {
    if (!valid) return
    const api = form.id ? updateArea : addArea
    api(form).then(() => { ElMessage.success('保存成功'); open.value = false; getList() })
  })
}
function handleDelete(row) {
  ElMessageBox.confirm(`确认删除库区「${row.name}」？`, '警告', { type: 'warning' })
    .then(() => delArea(row.id).then(() => { ElMessage.success('删除成功'); getList() }))
}
onMounted(getList)
</script>
