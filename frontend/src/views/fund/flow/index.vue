<template>
  <div class="page">
    <el-card>
      <el-form :inline="true" :model="query" class="query-form">
        <el-form-item label="资金账户"><el-select v-model="query.fundAccountId" placeholder="请选择资金账户" clearable class="query-select" @clear="onQueryClear"><el-option v-for="a in accountList" :key="a.id" :label="a.accountName + ' (' + a.accountCode + ')'" :value="Number(a.id)" /></el-select></el-form-item>
        <el-form-item label="流水类型"><el-select v-model="query.flowType" placeholder="请选择流水类型" clearable class="query-select" @clear="onQueryClear"><el-option label="采购付款" value="purchase_payment" /><el-option label="销售收款" value="sales_receipt" /><el-option label="转账转入" value="transfer_in" /><el-option label="转账转出" value="transfer_out" /><el-option label="调整" value="adjust" /></el-select></el-form-item>
        <el-form-item label="关联订单号"><el-input v-model="query.relatedOrderNo" placeholder="采购/销售订单号" clearable class="query-input" @clear="onQueryClear" /></el-form-item>
        <el-form-item><el-button type="primary" @click="onQuery">查询</el-button></el-form-item>
        <el-form-item><el-button type="warning" :loading="rebuilding" @click="onRebuild">重建流水</el-button></el-form-item>
      </el-form>
      <div class="page-tip">资金流水来源于采购付款、销售收款、资金转账的已确认数据。若与采购管理/销售管理中订单数据对不上，请点击「重建流水」：将清空当前流水，并按采购付款、销售收款、转账的已确认记录重新生成，保证与各模块一致。</div>
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="flowDate" label="业务日期" width="120" />
        <el-table-column prop="flowNo" label="流水号" width="160" />
        <el-table-column prop="accountName" label="账户" width="140" />
        <el-table-column prop="flowType" label="类型" width="110">
          <template #default="{ row }">{{ flowTypeMap[row.flowType] || row.flowType }}</template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="120" align="right">
          <template #default="{ row }"><span :class="(row.amount || 0) >= 0 ? 'text-success' : 'text-danger'">{{ row.amount }}</span></template>
        </el-table-column>
        <el-table-column prop="balanceAfter" label="变动后余额" width="120" align="right" />
        <el-table-column prop="bizNo" label="业务单号" width="160" />
        <el-table-column prop="relatedOrderNo" label="关联订单" width="180" show-overflow-tooltip>
          <template #default="{ row }">{{ row.relatedOrderNo || '-' }}</template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
      </el-table>
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, sizes, prev, pager, next" class="pagination" @current-change="load" @size-change="load" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { fundFlowApi, fundAccountApi } from '@/api/biz'

const flowTypeMap = { purchase_payment: '采购付款', sales_receipt: '销售收款', transfer_in: '转账转入', transfer_out: '转账转出', adjust: '调整' }
const loading = ref(false)
const rebuilding = ref(false)
const tableData = ref([])
const total = ref(0)
const accountList = ref([])
const query = reactive({ pageNum: 1, pageSize: 10, fundAccountId: null, flowType: '', relatedOrderNo: '' })

async function loadAccounts() {
  const res = await fundAccountApi.list()
  accountList.value = res.data || []
}
async function load() {
  loading.value = true
  try {
    const res = await fundFlowApi.page(query)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}
function onQuery() { query.pageNum = 1; load() }
function onQueryClear() { query.pageNum = 1; load() }

async function onRebuild() {
  await ElMessageBox.confirm('将清空当前资金流水，并从采购付款、销售收款、转账的已确认数据重新填入。是否继续？', '重建资金流水', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  rebuilding.value = true
  try {
    const res = await fundFlowApi.rebuild()
    const msg = res.data && res.data.message ? res.data.message : '重建成功'
    ElMessage.success(msg)
    load()
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || e?.message || '重建失败')
  } finally {
    rebuilding.value = false
  }
}

onMounted(() => { loadAccounts(); load() })
</script>
<style scoped>
.page-tip { color: #909399; font-size: 12px; margin-bottom: 12px; }
.pagination { margin-top: 16px; justify-content: flex-end; }
.text-success { color: #67c23a; }
.text-danger { color: #f56c6c; }
.query-input { width: 180px; }
</style>
