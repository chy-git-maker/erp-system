<template>
  <div class="page">
    <el-card>
      <div class="page-tip">商品流水仅展示采购管理（采购入库）、销售管理（销售出库）、库存管理（调拨单）相关数据，与三模块一一对应。</div>
      <el-form :inline="true" :model="query" class="query-form">
        <el-form-item label="仓库"><el-select v-model="query.warehouseId" placeholder="请选择仓库" clearable class="query-select" @clear="onQueryClear"><el-option v-for="w in warehouseList" :key="w.id" :label="w.warehouseName" :value="Number(w.id)" /></el-select></el-form-item>
        <el-form-item label="商品"><el-select v-model="query.productId" placeholder="请选择商品" clearable filterable class="query-select" @clear="onQueryClear"><el-option v-for="p in productList" :key="p.id" :label="p.productName + ' (' + p.productCode + ')'" :value="Number(p.id)" /></el-select></el-form-item>
        <el-form-item label="业务类型"><el-select v-model="query.bizType" placeholder="请选择业务类型" clearable class="query-select" @clear="onQueryClear"><el-option label="采购入库" value="purchase_inbound" /><el-option label="销售出库" value="sales_outbound" /><el-option label="调拨入" value="transfer_in" /><el-option label="调拨出" value="transfer_out" /></el-select></el-form-item>
        <el-form-item label="业务单号"><el-input v-model="query.bizNo" placeholder="业务单号" clearable class="query-input" @clear="onQueryClear" /></el-form-item>
        <el-form-item label="关联单号"><el-input v-model="query.relatedOrderNo" placeholder="采购订单号/销售订单号/调拨单号" clearable class="query-input" @clear="onQueryClear" /></el-form-item>
        <el-form-item><el-button type="primary" @click="onQuery">查询</el-button></el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="bizDate" label="业务日期" width="120" />
        <el-table-column prop="warehouseName" label="仓库" width="120" />
        <el-table-column prop="productCode" label="商品编码" width="120" />
        <el-table-column prop="productName" label="商品名称" min-width="140" />
        <el-table-column prop="bizType" label="业务类型" width="110">
          <template #default="{ row }">{{ bizTypeMap[row.bizType] || row.bizType }}</template>
        </el-table-column>
        <el-table-column prop="relatedOrderNo" label="关联单号" width="160">
          <template #default="{ row }">{{ relatedOrderLabel(row) }}</template>
        </el-table-column>
        <el-table-column prop="bizNo" label="业务单号" width="160" />
        <el-table-column prop="quantityChange" label="数量变动" width="100" align="right" />
        <el-table-column prop="quantityAfter" label="结存数量" width="100" align="right" />
        <el-table-column prop="costPrice" label="成本单价" width="100" align="right" />
        <el-table-column prop="amountChange" label="金额变动" width="110" align="right" />
        <el-table-column prop="amountAfter" label="结存金额" width="110" align="right" />
      </el-table>
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, sizes, prev, pager, next" class="pagination" @current-change="load" @size-change="load" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { inventoryLogApi, warehouseApi, productApi } from '@/api/biz'

const bizTypeMap = { purchase_inbound: '采购入库', sales_outbound: '销售出库', transfer_in: '调拨入', transfer_out: '调拨出' }
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const warehouseList = ref([])
const productList = ref([])
const query = reactive({ pageNum: 1, pageSize: 10, warehouseId: null, productId: null, bizType: '', bizNo: '', relatedOrderNo: '' })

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
    const res = await inventoryLogApi.page(query)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}
function relatedOrderLabel(row) {
  if (!row.relatedOrderNo) return '—'
  if (row.bizType === 'purchase_inbound') return '采购订单 ' + row.relatedOrderNo
  if (row.bizType === 'sales_outbound') return '销售订单 ' + row.relatedOrderNo
  if (row.bizType === 'transfer_in' || row.bizType === 'transfer_out') return '调拨单 ' + row.relatedOrderNo
  return row.relatedOrderNo
}
function onQuery() { query.pageNum = 1; load() }
function onQueryClear() { query.pageNum = 1; load() }
onMounted(() => { loadWarehouses(); loadProducts(); load() })
</script>
<style scoped>
.page-tip { color: var(--el-text-color-secondary); font-size: 13px; margin-bottom: 12px; }
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
