<template>
  <div class="page">
    <el-card>
      <el-form :inline="true" :model="query" class="query-form">
        <el-form-item label="转账单号"><el-input v-model="query.transferNo" placeholder="转账单号" clearable class="query-input" @clear="onQueryClear" /></el-form-item>
        <el-form-item label="状态"><el-select v-model="query.status" placeholder="请选择状态" clearable class="query-select" @clear="onQueryClear"><el-option label="草稿" value="draft" /><el-option label="已确认" value="confirmed" /></el-select></el-form-item>
        <el-form-item><el-button type="primary" @click="onQuery">查询</el-button><el-button @click="openEdit()">新增</el-button></el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="transferNo" label="转账单号" width="160" />
        <el-table-column prop="outAccountName" label="转出账户" width="140" />
        <el-table-column prop="inAccountName" label="转入账户" width="140" />
        <el-table-column prop="amount" label="金额" width="120" />
        <el-table-column prop="transferDate" label="转账日期" width="120" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }"><StatusIcon mode="order" :value="row.status" /></template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }"><el-button type="primary" link @click="openEdit(row)">编辑</el-button><el-button type="danger" link @click="handleDelete(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, sizes, prev, pager, next" class="pagination" @current-change="load" @size-change="load" />
    </el-card>
    <el-dialog v-model="editVisible" :title="form.id ? '编辑转账' : '新增转账'" width="520px" @close="resetForm">
      <el-form ref="formRef" :model="form" label-width="100px">
        <el-form-item label="转出账户" prop="outAccountId"><el-select v-model="form.outAccountId" placeholder="转出账户" style="width:100%"><el-option v-for="a in accountList" :key="a.id" :label="a.accountName + ' (' + a.accountCode + ')'" :value="a.id" /></el-select></el-form-item>
        <el-form-item label="转入账户" prop="inAccountId"><el-select v-model="form.inAccountId" placeholder="转入账户" style="width:100%"><el-option v-for="a in accountList" :key="a.id" :label="a.accountName + ' (' + a.accountCode + ')'" :value="a.id" /></el-select></el-form-item>
        <el-form-item label="转账金额" prop="amount"><el-input-number v-model="form.amount" :min="0.01" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item label="转账日期" prop="transferDate"><el-date-picker v-model="form.transferDate" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item>
        <el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio label="draft">草稿</el-radio><el-radio label="confirmed">已确认</el-radio></el-radio-group></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" rows="2" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="editVisible = false">取消</el-button><el-button type="primary" @click="submitForm">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { fundTransferApi, fundAccountApi } from '@/api/biz'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, transferNo: '', status: '' })
const editVisible = ref(false)
const formRef = ref(null)
const form = ref({ outAccountId: null, inAccountId: null, amount: 0, transferDate: '', status: 'draft', remark: '' })
const accountList = ref([])

async function loadAccounts() {
  const res = await fundAccountApi.list()
  accountList.value = res.data || []
}
async function load() {
  loading.value = true
  try {
    const res = await fundTransferApi.page(query)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}
function onQuery() { query.pageNum = 1; load() }
function onQueryClear() { query.pageNum = 1; load() }
function resetForm() {
  form.value = { outAccountId: null, inAccountId: null, amount: 0, transferDate: '', status: 'draft', remark: '' }
}
function openEdit(row) {
  if (row?.id) {
    fundTransferApi.getById(row.id).then(res => {
      form.value = { ...res.data }
      editVisible.value = true
    })
  } else {
    resetForm()
    editVisible.value = true
  }
}
async function submitForm() {
  if (!form.value.outAccountId || !form.value.inAccountId || !form.value.amount || !form.value.transferDate) { ElMessage.warning('请填写转出账户、转入账户、金额、转账日期'); return }
  if (form.value.outAccountId === form.value.inAccountId) { ElMessage.warning('转出账户与转入账户不能相同'); return }
  if (form.value.id) await fundTransferApi.update(form.value)
  else await fundTransferApi.save(form.value)
  ElMessage.success('保存成功')
  editVisible.value = false
  load()
}
function handleDelete(row) {
  ElMessageBox.confirm('确定删除该转账单？', '提示', { type: 'warning' }).then(async () => { await fundTransferApi.delete(row.id); ElMessage.success('删除成功'); load() }).catch(() => {})
}
onMounted(() => { loadAccounts(); load() })
</script>
<style scoped>.pagination { margin-top: 16px; justify-content: flex-end; }</style>
