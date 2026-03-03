<template>
  <div class="page">
    <el-card>
      <el-form :inline="true" :model="query" class="query-form">
        <el-form-item label="出库单号"><el-input v-model="query.outboundNo" placeholder="出库单号" clearable class="query-input" @clear="onQueryClear" /></el-form-item>
        <el-form-item label="客户"><el-select v-model="query.customerId" placeholder="请选择客户" clearable filterable class="query-select" @clear="onQueryClear"><el-option v-for="c in customerList" :key="c.id" :label="c.customerName" :value="Number(c.id)" /></el-select></el-form-item>
        <el-form-item label="状态"><el-select v-model="query.status" placeholder="请选择状态" clearable class="query-select" @clear="onQueryClear"><el-option label="草稿" value="draft" /><el-option label="已确认" value="confirmed" /></el-select></el-form-item>
        <el-form-item><el-button type="primary" @click="onQuery">查询</el-button><el-button @click="openEdit()">新增</el-button></el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="outboundNo" label="出库单号" width="160" />
        <el-table-column prop="customerName" label="客户" width="140" />
        <el-table-column prop="warehouseName" label="仓库" width="120" />
        <el-table-column prop="outboundDate" label="出库日期" width="120" />
        <el-table-column prop="totalAmount" label="总金额" width="120" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }"><StatusIcon mode="order" :value="row.status" /></template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }"><el-button type="primary" link @click="openEdit(row)">编辑</el-button><el-button type="danger" link @click="handleDelete(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, sizes, prev, pager, next" class="pagination" @current-change="load" @size-change="load" />
    </el-card>
    <el-dialog v-model="editVisible" :title="form.id ? '编辑销售出库' : '新增销售出库'" width="920px" @close="resetForm">
      <el-form ref="formRef" :model="form" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="关联销售订单"><el-select v-model="form.salesOrderId" placeholder="仅已付清尾款订单可出库，选后带出客户/仓库/明细" clearable filterable style="width:100%" @change="onOrderChange"><el-option v-for="o in orderList" :key="o.id" :label="(o.orderNo || '') + ' | ' + (o.customerName||'') + ' (已付清)'" :value="o.id" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="客户" prop="customerId"><el-select v-model="form.customerId" placeholder="客户" filterable style="width:100%"><el-option v-for="c in customerList" :key="c.id" :label="c.customerName" :value="c.id" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="出库仓库" prop="warehouseId"><el-select v-model="form.warehouseId" placeholder="仓库" style="width:100%"><el-option v-for="w in warehouseList" :key="w.id" :label="w.warehouseName" :value="w.id" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="出库日期" prop="outboundDate"><el-date-picker v-model="form.outboundDate" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="状态">
            <el-radio-group v-model="form.status">
              <el-radio label="draft">草稿</el-radio>
              <el-radio label="confirmed" :disabled="!!(form.salesOrderId && !orderPaidFully)">已确认</el-radio>
            </el-radio-group>
            <div v-if="form.salesOrderId && !orderPaidFully" class="el-form-item__error">关联订单未付清货款时不可确认出库，请先付清尾款</div>
          </el-form-item></el-col>
          <el-col :span="24"><el-form-item label="备注"><el-input v-model="form.remark" type="textarea" rows="1" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="明细">
          <el-button size="small" @click="addDetail">添加行</el-button>
          <el-table :data="form.details" border size="small" style="margin-top:8px">
            <el-table-column label="商品" min-width="200">
              <template #default="{ row, $index }">
                <el-select v-model="row.productId" placeholder="选择商品" filterable style="width:100%" @change="onProductChange($index, row)">
                  <el-option v-for="p in productList" :key="p.id" :label="p.productName + ' (' + p.productCode + ')'" :value="p.id" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="数量" width="120"><template #default="{ row }"><el-input-number v-model="row.quantity" :min="0.0001" :precision="4" size="small" style="width:100%" @change="calcDetailAmount(row)" /></template></el-table-column>
            <el-table-column label="单价" width="120"><template #default="{ row }"><el-input-number v-model="row.price" :min="0" :precision="4" size="small" style="width:100%" @change="calcDetailAmount(row)" /></template></el-table-column>
            <el-table-column label="金额" width="120"><template #default="{ row }">{{ row.amount != null ? row.amount.toFixed(2) : '0.00' }}</template></el-table-column>
            <el-table-column label="操作" width="80"><template #default="{ $index }"><el-button type="danger" link size="small" @click="form.details.splice($index, 1)">删除</el-button></template></el-table-column>
          </el-table>
        </el-form-item>
      </el-form>
      <template #footer><el-button @click="editVisible = false">取消</el-button><el-button type="primary" @click="submitForm">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { salesOutboundApi, salesOrderApi, customerApi, warehouseApi, productApi } from '@/api/biz'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, outboundNo: '', customerId: null, status: '' })
const editVisible = ref(false)
const formRef = ref(null)
const form = ref({ salesOrderId: null, customerId: null, warehouseId: null, outboundDate: '', status: 'draft', remark: '', details: [] })
const customerList = ref([])
const warehouseList = ref([])
const productList = ref([])
const orderList = ref([])
const orderPaidFully = ref(true)

async function loadOrders() {
  const res = await salesOrderApi.page({ pageNum: 1, pageSize: 500, status: 'confirmed', paidOnly: true })
  orderList.value = res.data.list || []
}
async function loadCustomers() {
  const res = await customerApi.page({ pageNum: 1, pageSize: 500 })
  customerList.value = res.data.list || []
}
async function loadWarehouses() {
  const res = await warehouseApi.list()
  warehouseList.value = res.data || []
}
async function loadProducts() {
  const res = await productApi.list()
  productList.value = res.data || []
}
async function load() {
  loading.value = true
  try {
    const res = await salesOutboundApi.page(query)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}
function onQuery() { query.pageNum = 1; load() }
function onQueryClear() { query.pageNum = 1; load() }
function resetForm() {
  form.value = { salesOrderId: null, customerId: null, warehouseId: null, outboundDate: '', status: 'draft', remark: '', details: [] }
  orderPaidFully.value = true
}
function addDetail() {
  form.value.details = form.value.details || []
  form.value.details.push({ salesOrderDetailId: null, productId: null, productName: '', productCode: '', quantity: 0, price: 0, amount: 0 })
}
function onOrderChange(orderId) {
  if (!orderId) { orderPaidFully.value = true; return }
  salesOrderApi.getById(orderId).then(res => {
    const o = res.data
    const total = Number(o.totalAmount) || 0
    const received = Number(o.receivedAmount) || 0
    orderPaidFully.value = received >= total
    form.value.customerId = o.customerId
    form.value.warehouseId = o.warehouseId
    form.value.details = (o.details || []).map(d => ({ salesOrderDetailId: d.id, productId: d.productId, productName: d.productName, productCode: d.productCode, quantity: d.quantity, price: d.price, amount: (d.quantity || 0) * (d.price || 0) }))
    if (!form.value.details.length) addDetail()
    if (form.value.salesOrderId && !orderPaidFully.value && form.value.status === 'confirmed') form.value.status = 'draft'
  })
}
function onProductChange(idx, row) {
  const p = productList.value.find(x => x.id === row.productId)
  if (p) { row.productName = p.productName; row.productCode = p.productCode; row.price = p.salePrice || 0; calcDetailAmount(row) }
}
function calcDetailAmount(row) {
  row.amount = (row.quantity || 0) * (row.price || 0)
}
function openEdit(row) {
  if (row?.id) {
    salesOutboundApi.getById(row.id).then(res => {
      form.value = { ...res.data, details: res.data.details || [] }
      if (!form.value.details.length) addDetail()
      editVisible.value = true
      if (form.value.salesOrderId) {
        salesOrderApi.getById(form.value.salesOrderId).then(r => {
          const o = r.data
          const total = Number(o.totalAmount) || 0
          const received = Number(o.receivedAmount) || 0
          orderPaidFully.value = received >= total
          if (!orderPaidFully.value && form.value.status === 'confirmed') form.value.status = 'draft'
        })
      } else orderPaidFully.value = true
    })
  } else {
    resetForm()
    orderPaidFully.value = true
    addDetail()
    editVisible.value = true
  }
}
async function submitForm() {
  if (!form.value.customerId || !form.value.warehouseId || !form.value.outboundDate) { ElMessage.warning('请填写客户、仓库、出库日期'); return }
  const details = (form.value.details || []).filter(d => d.productId && d.quantity > 0).map(d => ({ ...d, amount: (d.quantity || 0) * (d.price || 0) }))
  if (!details.length) { ElMessage.warning('请至少添加一条明细'); return }
  const payload = { ...form.value, details }
  if (form.value.id) await salesOutboundApi.update(payload)
  else await salesOutboundApi.save(payload)
  ElMessage.success('保存成功')
  editVisible.value = false
  load()
}
function handleDelete(row) {
  ElMessageBox.confirm('确定删除该销售出库单？', '提示', { type: 'warning' }).then(async () => { await salesOutboundApi.delete(row.id); ElMessage.success('删除成功'); load() }).catch(() => {})
}
onMounted(() => { loadOrders(); loadCustomers(); loadWarehouses(); loadProducts(); load() })
</script>
<style scoped>.pagination { margin-top: 16px; justify-content: flex-end; }</style>
