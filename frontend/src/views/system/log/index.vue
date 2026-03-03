<template>
  <div class="page">
    <el-card>
      <el-form :inline="true" :model="query" class="query-form">
        <el-form-item label="用户"><el-input v-model="query.username" placeholder="用户名" clearable class="query-input" @clear="onQueryClear" /></el-form-item>
        <el-form-item label="模块"><el-input v-model="query.module" placeholder="模块" clearable class="query-input" @clear="onQueryClear" /></el-form-item>
        <el-form-item><el-button type="primary" @click="onQuery">查询</el-button></el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="用户" width="100" />
        <el-table-column prop="module" label="模块" width="100" />
        <el-table-column prop="operation" label="操作" width="100" />
        <el-table-column prop="requestUrl" label="请求URL" min-width="180" show-overflow-tooltip />
        <el-table-column prop="requestMethod" label="方法" width="70" />
        <el-table-column prop="ip" label="IP" width="120" />
        <el-table-column prop="status" label="状态" width="70" align="center"><template #default="{ row }"><StatusIcon mode="log" :value="row.status" /></template></el-table-column>
        <el-table-column prop="costTime" label="耗时(ms)" width="90" />
        <el-table-column prop="createTime" label="操作时间" width="160" />
      </el-table>
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, sizes, prev, pager, next" class="pagination" @current-change="load" @size-change="load" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { logApi } from '@/api/system'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, username: '', module: '' })

async function load() {
  loading.value = true
  try {
    const res = await logApi.page(query)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}
function onQuery() { query.pageNum = 1; load() }
function onQueryClear() { query.pageNum = 1; load() }
onMounted(load)
</script>
<style scoped>.pagination { margin-top: 16px; justify-content: flex-end; }</style>
