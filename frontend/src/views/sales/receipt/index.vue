<template>
  <div class="page">
    <el-card>
      <el-form :inline="true" :model="query" class="query-form">
        <el-form-item label="收款单号"><el-input v-model="query.receiptNo" placeholder="收款单号" clearable class="query-input" @clear="onQueryClear" /></el-form-item>
        <el-form-item label="客户"><el-select v-model="query.customerId" placeholder="请选择客户" clearable filterable class="query-select" @clear="onQueryClear"><el-option v-for="c in customerList" :key="c.id" :label="c.customerName" :value="Number(c.id)" /></el-select></el-form-item>
        <el-form-item label="状态"><el-select v-model="query.status" placeholder="请选择状态" clearable class="query-select" @clear="onQueryClear"><el-option label="草稿" value="draft" /><el-option label="已确认" value="confirmed" /></el-select></el-form-item>
        <el-form-item><el-button type="primary" @click="onQuery">查询</el-button><el-button @click="openEdit()">新增</el-button></el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="receiptNo" label="收款单号" width="160" />
        <el-table-column prop="customerName" label="客户" width="140" />
        <el-table-column prop="receiptDate" label="收款日期" width="120" />
        <el-table-column prop="amount" label="金额" width="120" />
        <el-table-column prop="accountName" label="收款账户" width="140" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }"><StatusIcon mode="order" :value="row.status" /></template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }"><el-button type="primary" link @click="openEdit(row)">编辑</el-button><el-button type="danger" link @click="handleDelete(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, sizes, prev, pager, next" class="pagination" @current-change="load" @size-change="load" />
    </el-card>
    <el-dialog v-model="editVisible" :title="form.id ? '编辑销售收款' : '新增销售收款'" width="560px" @close="resetForm">
      <el-form ref="formRef" :model="form" label-width="100px">
        <el-form-item label="客户" prop="customerId"><el-select v-model="form.customerId" placeholder="客户" filterable style="width:100%"><el-option v-for="c in customerList" :key="c.id" :label="c.customerName" :value="c.id" /></el-select></el-form-item>
        <el-form-item label="收款日期" prop="receiptDate"><el-date-picker v-model="form.receiptDate" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item>
        <el-form-item label="收款金额" prop="amount"><el-input-number v-model="form.amount" :min="0.01" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item label="收款账户" prop="fundAccountId"><el-select v-model="form.fundAccountId" placeholder="资金账户" style="width:100%"><el-option v-for="a in accountList" :key="a.id" :label="a.accountName + ' (' + a.accountCode + ')'" :value="a.id" /></el-select></el-form-item>
        <el-form-item label="关联销售单"><el-select v-model="orderIds" placeholder="关联销售订单以记录收款（有付款即需在收款模块体现，可多选核销）" multiple filterable style="width:100%"><el-option v-for="o in orderList" :key="o.id" :label="orderOptionLabel(o)" :value="o.id" /></el-select></el-form-item>
        <el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio label="draft">草稿</el-radio><el-radio label="confirmed">已确认</el-radio></el-radio-group></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" rows="2" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="editVisible = false">取消</el-button><el-button type="primary" @click="submitForm">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { salesReceiptApi, salesOrderApi, customerApi, fundAccountApi } from '@/api/biz'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, receiptNo: '', customerId: null, status: '' })
const editVisible = ref(false)
const formRef = ref(null)
const form = ref({ customerId: null, receiptDate: '', amount: 0, fundAccountId: null, salesOrderIds: '', status: 'draft', remark: '' })
const orderIds = ref([])
const customerList = ref([])
const accountList = ref([])
const orderList = ref([])

watch(orderIds, (v) => { form.value.salesOrderIds = (v || []).join(',') }, { deep: true })

async function loadOrders() {
  const res = await salesOrderApi.page({ pageNum: 1, pageSize: 500, status: 'confirmed' })
  orderList.value = res.data.list || []
}
function orderOptionLabel(o) {
  const total = Number(o.totalAmount) || 0
  const received = Number(o.receivedAmount) || 0
  const pay = received >= total ? '已付清' : (received > 0 ? '部分收款' : '未收款')
  return (o.orderNo || '') + ' | ' + (o.customerName || '') + ' (' + pay + ')'
}
async function loadCustomers() {
  const res = await customerApi.page({ pageNum: 1, pageSize: 500 })
  customerList.value = res.data.list || []
}
async function loadAccounts() {
  const res = await fundAccountApi.list()
  accountList.value = res.data || []
}
async function load() {
  loading.value = true
  try {
    const res = await salesReceiptApi.page(query)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}
function onQuery() { query.pageNum = 1; load() }
function onQueryClear() { query.pageNum = 1; load() }
function resetForm() {
  form.value = { customerId: null, receiptDate: '', amount: 0, fundAccountId: null, salesOrderIds: '', status: 'draft', remark: '' }
  orderIds.value = []
}
function openEdit(row) {
  if (row?.id) {
    salesReceiptApi.getById(row.id).then(res => {
      form.value = { ...res.data }
      orderIds.value = (res.data.salesOrderIds || '').split(',').filter(Boolean).map(Number)
      editVisible.value = true
    })
  } else {
    resetForm()
    editVisible.value = true
  }
}
async function submitForm() {
  if (!form.value.customerId || !form.value.receiptDate || !form.value.amount || !form.value.fundAccountId) { ElMessage.warning('请填写客户、收款日期、金额、收款账户'); return }
  form.value.salesOrderIds = orderIds.value.join(',')
  if (form.value.id) await salesReceiptApi.update(form.value)
  else await salesReceiptApi.save(form.value)
  ElMessage.success('保存成功')
  editVisible.value = false
  load()
}
function handleDelete(row) {
  ElMessageBox.confirm('确定删除该收款单？', '提示', { type: 'warning' }).then(async () => { await salesReceiptApi.delete(row.id); ElMessage.success('删除成功'); load() }).catch(() => {})
}
onMounted(() => { loadOrders(); loadCustomers(); loadAccounts(); load() })
</script>
<style scoped>.pagination { margin-top: 16px; justify-content: flex-end; }</style>
