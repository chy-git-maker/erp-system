<template>
  <div class="page">
    <el-card>
      <el-form :inline="true" :model="query" class="query-form">
        <el-form-item label="付款单号"><el-input v-model="query.paymentNo" placeholder="请输入完整付款单号" clearable class="query-input" @clear="onQueryClear" /></el-form-item>
        <el-form-item label="供应商">
          <el-select v-model="query.supplierId" placeholder="请选择供应商" clearable filterable class="query-select" @clear="onQueryClear">
            <el-option v-for="s in supplierList" :key="s.id" :label="s.supplierName" :value="Number(s.id)" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="请选择状态" clearable class="query-select" @clear="onQueryClear">
            <el-option label="草稿" value="draft" />
            <el-option label="已确认" value="confirmed" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" @click="onQuery">查询</el-button><el-button @click="openEdit()">新增</el-button></el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="paymentNo" label="付款单号" width="160" />
        <el-table-column prop="supplierName" label="供应商" width="140" />
        <el-table-column prop="paymentDate" label="付款日期" width="120" />
        <el-table-column prop="amount" label="金额" width="120" />
        <el-table-column prop="accountName" label="付款账户" width="140" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }"><StatusIcon mode="order" :value="row.status" /></template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }"><el-button type="primary" link @click="openEdit(row)">编辑</el-button><el-button type="danger" link @click="handleDelete(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, sizes, prev, pager, next" class="pagination" @current-change="load" @size-change="load" />
    </el-card>
    <el-dialog v-model="editVisible" :title="form.id ? '编辑采购付款' : '新增采购付款'" width="560px" @close="resetForm">
      <el-form ref="formRef" :model="form" label-width="100px">
        <el-form-item label="供应商" prop="supplierId"><el-select v-model="form.supplierId" placeholder="供应商" filterable style="width:100%"><el-option v-for="s in supplierList" :key="s.id" :label="s.supplierName" :value="s.id" /></el-select></el-form-item>
        <el-form-item label="付款日期" prop="paymentDate"><el-date-picker v-model="form.paymentDate" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item>
        <el-form-item label="付款金额" prop="amount"><el-input-number v-model="form.amount" :min="0.01" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item label="付款账户" prop="fundAccountId"><el-select v-model="form.fundAccountId" placeholder="资金账户" style="width:100%"><el-option v-for="a in accountList" :key="a.id" :label="a.accountName + ' (' + a.accountCode + ')'" :value="a.id" /></el-select></el-form-item>
        <el-form-item label="关联采购单"><el-select v-model="orderIds" placeholder="关联采购订单，可付金额以采购入库已确认金额为准，确认付款后回写订单已付金额" multiple filterable style="width:100%"><el-option v-for="o in orderList" :key="o.id" :label="(o.orderNo || '') + ' | 入库 ' + (o.inboundTotalAmount != null ? o.inboundTotalAmount : 0) + ' | 已付 ' + (o.paidAmount != null ? o.paidAmount : 0)" :value="o.id" /></el-select></el-form-item>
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
import { purchasePaymentApi, purchaseOrderApi, supplierApi, fundAccountApi } from '@/api/biz'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, paymentNo: '', supplierId: null, status: '' })
const editVisible = ref(false)
const formRef = ref(null)
const form = ref({ supplierId: null, paymentDate: '', amount: 0, fundAccountId: null, purchaseOrderIds: '', status: 'draft', remark: '' })
const orderIds = ref([])
const supplierList = ref([])
const accountList = ref([])
const orderList = ref([])

watch(orderIds, (v) => { form.value.purchaseOrderIds = (v || []).join(',') }, { deep: true })

async function loadOrders() {
  const res = await purchaseOrderApi.page({ pageNum: 1, pageSize: 500 })
  orderList.value = res.data.list || []
}
async function loadSuppliers() {
  const res = await supplierApi.page({ pageNum: 1, pageSize: 500 })
  supplierList.value = res.data.list || []
}
async function loadAccounts() {
  const res = await fundAccountApi.list()
  accountList.value = res.data || []
}
function buildQueryParams() {
  const params = { pageNum: query.pageNum, pageSize: query.pageSize }
  if (query.paymentNo != null && String(query.paymentNo).trim() !== '') params.paymentNo = String(query.paymentNo).trim()
  if (query.supplierId != null && query.supplierId !== '' && query.supplierId !== undefined) params.supplierId = Number(query.supplierId)
  if (query.status != null && String(query.status).trim() !== '') params.status = query.status
  return params
}
async function load() {
  loading.value = true
  try {
    const res = await purchasePaymentApi.page(buildQueryParams())
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}
function onQuery() {
  query.pageNum = 1
  load()
}
function onQueryClear() { query.pageNum = 1; load() }
function resetForm() {
  form.value = { supplierId: null, paymentDate: '', amount: 0, fundAccountId: null, purchaseOrderIds: '', status: 'draft', remark: '' }
  orderIds.value = []
}
function openEdit(row) {
  if (row?.id) {
    purchasePaymentApi.getById(row.id).then(res => {
      form.value = { ...res.data }
      orderIds.value = (res.data.purchaseOrderIds || '').split(',').filter(Boolean).map(Number)
      editVisible.value = true
    })
  } else {
    resetForm()
    editVisible.value = true
  }
}
async function submitForm() {
  if (!form.value.supplierId || !form.value.paymentDate || !form.value.amount || !form.value.fundAccountId) { ElMessage.warning('请填写供应商、付款日期、金额、付款账户'); return }
  form.value.purchaseOrderIds = orderIds.value.join(',')
  if (form.value.id) await purchasePaymentApi.update(form.value)
  else await purchasePaymentApi.save(form.value)
  ElMessage.success('保存成功')
  editVisible.value = false
  load()
}
function handleDelete(row) {
  ElMessageBox.confirm('确定删除该付款单？', '提示', { type: 'warning' }).then(async () => { await purchasePaymentApi.delete(row.id); ElMessage.success('删除成功'); load() }).catch(() => {})
}
onMounted(() => { loadOrders(); loadSuppliers(); loadAccounts(); load() })
</script>
<style scoped>.pagination { margin-top: 16px; justify-content: flex-end; }</style>
