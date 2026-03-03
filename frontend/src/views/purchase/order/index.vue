<template>
  <div class="page">
    <el-card>
      <el-form :inline="true" :model="query" class="query-form">
        <el-form-item label="单号"><el-input v-model="query.orderNo" placeholder="采购单号" clearable class="query-input" @clear="onQueryClear" /></el-form-item>
        <el-form-item label="状态"><el-select v-model="query.status" placeholder="请选择状态" clearable class="query-select" @clear="onQueryClear"><el-option label="草稿" value="draft" /><el-option label="已确认" value="confirmed" /></el-select></el-form-item>
        <el-form-item><el-button type="primary" @click="onQuery">查询</el-button><el-button @click="openEdit()">新增</el-button></el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="orderNo" label="单号" width="160" />
        <el-table-column prop="supplierName" label="供应商" width="140" />
        <el-table-column prop="warehouseName" label="仓库" width="120" />
        <el-table-column prop="orderDate" label="订单日期" width="120" />
        <el-table-column prop="totalAmount" label="总金额" width="120" />
        <el-table-column prop="paidAmount" label="已付" width="100" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }"><StatusIcon mode="order" :value="row.status" /></template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }"><el-button type="primary" link @click="openEdit(row)">编辑</el-button><el-button type="primary" link @click="openStatusDialog(row)">修改状态</el-button><el-button type="danger" link @click="handleDelete(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, sizes, prev, pager, next" class="pagination" @current-change="load" @size-change="load" />
    </el-card>
    <el-dialog v-model="editVisible" :title="form.id ? '编辑采购订单' : '新增采购订单'" width="900px" @close="resetForm">
      <el-form ref="formRef" :model="form" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="供应商" prop="supplierId"><el-select v-model="form.supplierId" placeholder="供应商" filterable style="width:100%"><el-option v-for="s in supplierList" :key="s.id" :label="s.supplierName" :value="s.id" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="入库仓库" prop="warehouseId"><el-select v-model="form.warehouseId" placeholder="仓库" style="width:100%"><el-option v-for="w in warehouseList" :key="w.id" :label="w.warehouseName" :value="w.id" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="订单日期" prop="orderDate"><el-date-picker v-model="form.orderDate" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item></el-col>
          <template v-if="form.id">
            <el-col :span="8"><el-form-item label="总金额"><el-input :model-value="form.totalAmount != null ? Number(form.totalAmount).toFixed(2) : '0.00'" disabled /></el-form-item></el-col>
            <el-col :span="8"><el-form-item label="已付"><el-input :model-value="form.paidAmount != null ? Number(form.paidAmount).toFixed(2) : '0.00'" disabled /></el-form-item></el-col>
            <el-col :span="8"><el-form-item label="状态"><el-input :model-value="form.status === 'confirmed' ? '已确认' : '草稿'" disabled /></el-form-item></el-col>
          </template>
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
    <el-dialog v-model="statusVisible" title="修改状态" width="400px">
      <el-form label-width="80px">
        <el-form-item label="订单单号">{{ statusRow.orderNo }}</el-form-item>
        <el-form-item label="当前状态"><StatusIcon mode="order" :value="statusRow.status" /></el-form-item>
        <el-form-item label="新状态">
          <el-select v-model="statusNew" placeholder="请选择状态" style="width:100%">
            <el-option label="草稿" value="draft" />
            <el-option label="已确认" value="confirmed" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer><el-button @click="statusVisible = false">取消</el-button><el-button type="primary" @click="submitStatus">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { purchaseOrderApi, supplierApi, warehouseApi, productApi } from '@/api/biz'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, orderNo: '', supplierId: null, status: '' })
const editVisible = ref(false)
const statusVisible = ref(false)
const statusRow = ref({ orderNo: '', status: '' })
const statusNew = ref('')
const formRef = ref(null)
const form = ref({ supplierId: null, warehouseId: null, orderDate: '', remark: '', details: [] })
const supplierList = ref([])
const warehouseList = ref([])
const productList = ref([])

async function loadSuppliers() {
  const res = await supplierApi.page({ pageNum: 1, pageSize: 500 })
  supplierList.value = res.data.list || []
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
    const res = await purchaseOrderApi.page(query)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}
function onQuery() { query.pageNum = 1; load() }
function onQueryClear() { query.pageNum = 1; load() }
function resetForm() {
  form.value = { supplierId: null, warehouseId: null, orderDate: '', remark: '', details: [] }
}
function addDetail() {
  form.value.details = form.value.details || []
  form.value.details.push({ productId: null, productName: '', productCode: '', unit: '', quantity: 0, price: 0, amount: 0 })
}
function onProductChange(idx, row) {
  const p = productList.value.find(x => x.id === row.productId)
  if (p) { row.productName = p.productName; row.productCode = p.productCode; row.unit = p.unit; row.price = p.purchasePrice || 0; calcDetailAmount(row) }
}
function calcDetailAmount(row) {
  row.amount = (row.quantity || 0) * (row.price || 0)
}
function openEdit(row) {
  if (row && row.id) {
    purchaseOrderApi.getById(row.id).then(res => {
      form.value = { ...res.data, details: res.data.details || [] }
      if (!form.value.details.length) addDetail()
      editVisible.value = true
    })
  } else {
    resetForm()
    addDetail()
    editVisible.value = true
  }
}
async function submitForm() {
  if (!form.value.supplierId || !form.value.warehouseId || !form.value.orderDate) { ElMessage.warning('请填写供应商、仓库、订单日期'); return }
  const details = (form.value.details || []).filter(d => d.productId && d.quantity > 0)
  if (!details.length) { ElMessage.warning('请至少添加一条明细'); return }
  details.forEach(d => { d.amount = (d.quantity || 0) * (d.price || 0) })
  const payload = { ...form.value, details }
  if (form.value.id) await purchaseOrderApi.update(payload)
  else await purchaseOrderApi.save(payload)
  ElMessage.success('保存成功')
  editVisible.value = false
  load()
}
function openStatusDialog(row) {
  statusRow.value = { id: row.id, orderNo: row.orderNo || '', status: row.status || '' }
  statusNew.value = row.status || 'draft'
  statusVisible.value = true
}
async function submitStatus() {
  if (!statusNew.value) { ElMessage.warning('请选择新状态'); return }
  if (statusNew.value === statusRow.value.status) { ElMessage.info('状态未变更'); statusVisible.value = false; return }
  await purchaseOrderApi.updateStatus(statusRow.value.id, statusNew.value)
  ElMessage.success('状态已更新')
  statusVisible.value = false
  load()
}
function handleDelete(row) {
  ElMessageBox.confirm('确定删除该采购订单？', '提示', { type: 'warning' }).then(async () => { await purchaseOrderApi.delete(row.id); ElMessage.success('删除成功'); load() }).catch(() => {})
}
onMounted(function() { loadSuppliers(); loadWarehouses(); loadProducts(); load() })
</script>
<style scoped>.pagination { margin-top: 16px; justify-content: flex-end; }</style>
