<template>
  <div class="page">
    <el-card>
      <el-form :inline="true" :model="query" class="query-form">
        <el-form-item label="仓库"><el-select v-model="query.warehouseId" placeholder="请选择仓库" clearable class="query-select" @clear="onQueryClear"><el-option v-for="w in warehouseList" :key="w.id" :label="w.warehouseName" :value="Number(w.id)" /></el-select></el-form-item>
        <el-form-item><el-button type="primary" @click="onQuery">查询</el-button></el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="warehouseName" label="仓库" width="120" />
        <el-table-column prop="productCode" label="商品编码" width="120" />
        <el-table-column prop="productName" label="商品名称" min-width="140" />
        <el-table-column prop="unit" label="单位" width="60" />
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="costPrice" label="成本单价" width="100" />
        <el-table-column prop="amount" label="库存金额" width="120" />
        <el-table-column prop="lockQuantity" label="锁定数量" width="100" />
      </el-table>
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, sizes, prev, pager, next" class="pagination" @current-change="load" @size-change="load" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { inventoryApi, warehouseApi } from '@/api/biz'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const warehouseList = ref([])
const query = reactive({ pageNum: 1, pageSize: 10, warehouseId: null, productId: null })

async function loadWarehouses() {
  const res = await warehouseApi.list()
  warehouseList.value = res.data || []
}
async function load() {
  loading.value = true
  try {
    const res = await inventoryApi.page(query)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}
function onQuery() { query.pageNum = 1; load() }
function onQueryClear() { query.pageNum = 1; load() }
onMounted(() => { loadWarehouses(); load() })
</script>
<style scoped>.pagination { margin-top: 16px; justify-content: flex-end; }</style>
