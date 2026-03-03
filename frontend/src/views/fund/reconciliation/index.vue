<template>
  <div class="page">
    <el-card>
      <el-form :inline="true" :model="query" class="query-form">
        <el-form-item label="资金账户"><el-select v-model="query.fundAccountId" placeholder="请选择资金账户" clearable class="query-select" @clear="onQueryClear"><el-option v-for="a in accountList" :key="a.id" :label="a.accountName + ' (' + a.accountCode + ')'" :value="Number(a.id)" /></el-select></el-form-item>
        <el-form-item label="状态"><el-select v-model="query.status" placeholder="请选择状态" clearable class="query-select" @clear="onQueryClear"><el-option label="待对账" value="pending" /><el-option label="已匹配" value="matched" /><el-option label="未匹配" value="unmatched" /></el-select></el-form-item>
        <el-form-item><el-button type="primary" @click="onQuery">查询</el-button><el-button @click="openEdit()">新增</el-button></el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="reconciliationNo" label="对账单号" width="160" />
        <el-table-column prop="accountName" label="资金账户" width="140" />
        <el-table-column prop="reconciliationDate" label="对账日期" width="120" />
        <el-table-column prop="systemBalance" label="系统余额" width="120" align="right" />
        <el-table-column prop="actualBalance" label="实际余额" width="120" align="right" />
        <el-table-column prop="diffAmount" label="差异金额" width="120" align="right">
          <template #default="{ row }"><span :class="(row.diffAmount || 0) === 0 ? '' : 'text-danger'">{{ row.diffAmount }}</span></template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">{{ statusMap[row.status] || row.status }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }"><el-button type="primary" link @click="openEdit(row)">编辑</el-button><el-button type="danger" link @click="handleDelete(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, sizes, prev, pager, next" class="pagination" @current-change="load" @size-change="load" />
    </el-card>
    <el-dialog v-model="editVisible" :title="form.id ? '编辑对账单' : '新增对账单'" width="520px" @close="resetForm">
      <el-form ref="formRef" :model="form" label-width="100px">
        <el-form-item label="资金账户" prop="fundAccountId"><el-select v-model="form.fundAccountId" placeholder="资金账户" style="width:100%"><el-option v-for="a in accountList" :key="a.id" :label="a.accountName + ' (' + a.accountCode + ')'" :value="a.id" /></el-select></el-form-item>
        <el-form-item label="对账日期" prop="reconciliationDate"><el-date-picker v-model="form.reconciliationDate" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item>
        <el-form-item label="系统余额"><el-input-number v-model="form.systemBalance" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item label="实际余额"><el-input-number v-model="form.actualBalance" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio label="pending">待对账</el-radio><el-radio label="matched">已匹配</el-radio><el-radio label="unmatched">未匹配</el-radio></el-radio-group></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" rows="2" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="editVisible = false">取消</el-button><el-button type="primary" @click="submitForm">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { reconciliationApi, fundAccountApi } from '@/api/biz'

const statusMap = { pending: '待对账', matched: '已匹配', unmatched: '未匹配' }
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, fundAccountId: null, status: '' })
const editVisible = ref(false)
const formRef = ref(null)
const form = ref({ fundAccountId: null, reconciliationDate: '', systemBalance: null, actualBalance: null, status: 'pending', remark: '' })
const accountList = ref([])

async function loadAccounts() {
  const res = await fundAccountApi.list()
  accountList.value = res.data || []
}
async function load() {
  loading.value = true
  try {
    const res = await reconciliationApi.page(query)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}
function onQuery() { query.pageNum = 1; load() }
function onQueryClear() { query.pageNum = 1; load() }
function resetForm() {
  form.value = { fundAccountId: null, reconciliationDate: '', systemBalance: null, actualBalance: null, status: 'pending', remark: '' }
}
function openEdit(row) {
  if (row?.id) {
    reconciliationApi.getById(row.id).then(res => {
      form.value = { ...res.data }
      editVisible.value = true
    })
  } else {
    resetForm()
    editVisible.value = true
  }
}
async function submitForm() {
  if (!form.value.fundAccountId || !form.value.reconciliationDate) { ElMessage.warning('请填写资金账户、对账日期'); return }
  const sys = Number(form.value.systemBalance)
  const act = Number(form.value.actualBalance)
  form.value.diffAmount = (act - sys)
  if (form.value.id) await reconciliationApi.update(form.value)
  else await reconciliationApi.save(form.value)
  ElMessage.success('保存成功')
  editVisible.value = false
  load()
}
function handleDelete(row) {
  ElMessageBox.confirm('确定删除该对账单？', '提示', { type: 'warning' }).then(async () => { await reconciliationApi.delete(row.id); ElMessage.success('删除成功'); load() }).catch(() => {})
}
onMounted(() => { loadAccounts(); load() })
</script>
<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
.text-danger { color: #f56c6c; }
</style>
