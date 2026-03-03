<template>
  <div class="page">
    <el-card>
      <div class="page-tip">货品追踪：通过采购订单与销售订单追踪商品，展示已确认的采购入库、销售出库及关联订单号；可按商品、采购订单号、销售订单号筛选。</div>
      <el-form :inline="true" :model="query" class="query-form">
        <el-form-item label="商品">
          <el-select v-model="query.productId" placeholder="请选择商品" clearable filterable class="query-select" @clear="onQueryClear">
            <el-option v-for="p in productList" :key="p.id" :label="p.productName + ' (' + p.productCode + ')'" :value="Number(p.id)" />
          </el-select>
        </el-form-item>
        <el-form-item label="采购订单号">
          <el-input v-model="query.purchaseOrderNo" placeholder="采购订单号" clearable class="query-input" @clear="onQueryClear" />
        </el-form-item>
        <el-form-item label="销售订单号">
          <el-input v-model="query.salesOrderNo" placeholder="销售订单号" clearable class="query-input" @clear="onQueryClear" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="query.orderType" placeholder="全部" clearable class="query-select" @clear="onQueryClear">
            <el-option label="采购入库" value="purchase_inbound" />
            <el-option label="销售出库" value="sales_outbound" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" @click="onQuery">查询</el-button></el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="productCode" label="商品编码" width="120" />
        <el-table-column prop="productName" label="商品名称" min-width="140" />
        <el-table-column prop="orderType" label="类型" width="100">
          <template #default="{ row }">{{ orderTypeMap[row.orderType] || row.orderType }}</template>
        </el-table-column>
        <el-table-column prop="purchaseOrderNo" label="采购订单号" width="140">
          <template #default="{ row }">{{ row.purchaseOrderNo || '—' }}</template>
        </el-table-column>
        <el-table-column prop="salesOrderNo" label="销售订单号" width="140">
          <template #default="{ row }">{{ row.salesOrderNo || '—' }}</template>
        </el-table-column>
        <el-table-column prop="bizNo" label="入库/出库单号" width="150" />
        <el-table-column prop="warehouseName" label="仓库" width="100">
          <template #default="{ row }">{{ row.warehouseName || '—' }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="100" align="right" />
        <el-table-column prop="amount" label="金额" width="110" align="right">
          <template #default="{ row }">¥ {{ formatMoney(row.amount) }}</template>
        </el-table-column>
        <el-table-column prop="bizDate" label="业务日期" width="120" />
      </el-table>
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, sizes, prev, pager, next" class="pagination" @current-change="load" @size-change="load" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { productTrackingApi, productApi } from '@/api/biz'

const orderTypeMap = { purchase_inbound: '采购入库', sales_outbound: '销售出库' }
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const productList = ref([])
const query = reactive({
  pageNum: 1,
  pageSize: 10,
  productId: null,
  purchaseOrderNo: '',
  salesOrderNo: '',
  orderType: ''
})

function formatMoney(v) {
  if (v == null) return '0.00'
  const n = Number(v)
  return isNaN(n) ? '0.00' : n.toFixed(2)
}

async function loadProducts() {
  const res = await productApi.list()
  productList.value = res.data || []
}
async function load() {
  loading.value = true
  try {
    const res = await productTrackingApi.page(query)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}
function onQuery() {
  query.pageNum = 1
  load()
}
function onQueryClear() {
  query.pageNum = 1
  load()
}
onMounted(() => {
  loadProducts()
  load()
})
</script>
<style scoped>
.page-tip { color: var(--el-text-color-secondary); font-size: 13px; margin-bottom: 12px; }
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
