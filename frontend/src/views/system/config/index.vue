<template>
  <div class="page">
    <el-card>
      <el-form :inline="true" :model="query" class="query-form">
        <el-form-item><el-input v-model="query.configKey" placeholder="参数键" clearable class="query-input" @clear="onQueryClear" /></el-form-item>
        <el-form-item><el-button type="primary" @click="onQuery">查询</el-button><el-button @click="openEdit()">新增</el-button></el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="configKey" label="参数键" width="180" />
        <el-table-column prop="configName" label="参数名称" width="140" />
        <el-table-column prop="configValue" label="参数值" min-width="200" show-overflow-tooltip />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="editVisible" :title="form.id ? '编辑配置' : '新增配置'" width="500px" @close="form = {}">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px">
        <el-form-item label="参数键" prop="configKey"><el-input v-model="form.configKey" :disabled="!!form.id" placeholder="唯一键" /></el-form-item>
        <el-form-item label="参数名称"><el-input v-model="form.configName" placeholder="名称" /></el-form-item>
        <el-form-item label="参数值"><el-input v-model="form.configValue" type="textarea" rows="3" placeholder="值" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" rows="2" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="editVisible = false">取消</el-button><el-button type="primary" @click="submitForm">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { configApi } from '@/api/system'

const loading = ref(false)
const tableData = ref([])
const query = reactive({ configKey: '' })
const editVisible = ref(false)
const formRef = ref(null)
const form = ref({})
const formRules = { configKey: [{ required: true, message: '请输入参数键', trigger: 'blur' }] }

async function load() {
  loading.value = true
  try {
    const res = await configApi.list(query)
    tableData.value = res.data || []
  } finally { loading.value = false }
}
function onQuery() { load() }
function onQueryClear() { load() }
function openEdit(row) {
  form.value = row?.id ? { ...row } : { configKey: '', configName: '', configValue: '', remark: '' }
  editVisible.value = true
}
async function submitForm() {
  await formRef.value?.validate().catch(() => {})
  if (form.value.id) await configApi.update(form.value)
  else await configApi.save(form.value)
  ElMessage.success('保存成功')
  editVisible.value = false
  load()
}
function handleDelete(row) {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' }).then(async () => {
    await configApi.delete(row.id)
    ElMessage.success('删除成功')
    load()
  }).catch(() => {})
}
onMounted(load)
</script>
