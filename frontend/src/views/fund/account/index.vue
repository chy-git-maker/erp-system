<template>
  <div class="page">
    <el-card>
      <el-form :inline="true" :model="query" class="query-form">
        <el-form-item label="类型"><el-select v-model="query.accountType" placeholder="请选择账户类型" clearable class="query-select" @clear="onQueryClear"><el-option label="银行" value="bank" /><el-option label="现金" value="cash" /><el-option label="支付宝" value="alipay" /><el-option label="微信" value="wechat" /></el-select></el-form-item>
        <el-form-item label="状态"><el-select v-model="query.status" placeholder="请选择状态" clearable class="query-select" @clear="onQueryClear"><el-option label="正常" :value="1" /><el-option label="禁用" :value="0" /></el-select></el-form-item>
        <el-form-item><el-button type="primary" @click="onQuery">查询</el-button><el-button @click="openEdit()">新增账户</el-button></el-form-item>
      </el-form>
      <div class="page-tip">资金账户与采购付款、销售收款、资金转账、对账单等模块关联，选择账户后业务数据将与该账户绑定。</div>
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="accountCode" label="编码" width="120" />
        <el-table-column prop="accountName" label="账户名称" min-width="140" />
        <el-table-column prop="accountType" label="类型" width="90"><template #default="{ row }">{{ { bank: '银行', cash: '现金', alipay: '支付宝', wechat: '微信', other: '其他' }[row.accountType] || row.accountType }}</template></el-table-column>
        <el-table-column prop="bankName" label="开户行" width="140" show-overflow-tooltip />
        <el-table-column prop="bankAccount" label="账号" width="140" show-overflow-tooltip />
        <el-table-column prop="balance" label="余额" width="120" />
        <el-table-column label="关联业务" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="assoc-text">采购付款 {{ row.paymentCount || 0 }} 笔</span>
            <span class="assoc-text">销售收款 {{ row.receiptCount || 0 }} 笔</span>
            <span class="assoc-text">转账 {{ row.transferCount || 0 }} 笔</span>
            <span class="assoc-text">对账 {{ row.reconciliationCount || 0 }} 笔</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center"><template #default="{ row }"><StatusIcon :value="row.status" /></template></el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }"><el-button type="primary" link @click="openEdit(row)">编辑</el-button><el-button type="danger" link @click="handleDelete(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, sizes, prev, pager, next" class="pagination" @current-change="load" @size-change="load" />
    </el-card>
    <el-dialog v-model="editVisible" :title="form.id ? '编辑账户' : '新增账户'" width="520px" @close="form = {}">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="账户编码" prop="accountCode"><el-input v-model="form.accountCode" :disabled="!!form.id" placeholder="唯一编码" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="账户名称" prop="accountName"><el-input v-model="form.accountName" placeholder="名称" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="类型" prop="accountType"><el-select v-model="form.accountType" placeholder="类型" style="width:100%"><el-option label="银行" value="bank" /><el-option label="现金" value="cash" /><el-option label="支付宝" value="alipay" /><el-option label="微信" value="wechat" /><el-option label="其他" value="other" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="余额"><el-input-number v-model="form.balance" :min="0" :precision="2" style="width:100%" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="开户行" v-if="form.accountType === 'bank'"><el-input v-model="form.bankName" placeholder="开户行" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="账号"><el-input v-model="form.bankAccount" placeholder="银行账号/支付宝账号等" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio :label="1">正常</el-radio><el-radio :label="0">禁用</el-radio></el-radio-group></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="备注"><el-input v-model="form.remark" type="textarea" rows="2" /></el-form-item></el-col>
        </el-row>
      </el-form>
      <template #footer><el-button @click="editVisible = false">取消</el-button><el-button type="primary" @click="submitForm">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { fundAccountApi } from '@/api/biz'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, accountType: '', status: null })
const editVisible = ref(false)
const formRef = ref(null)
const form = ref({})
const formRules = { accountCode: [{ required: true, message: '请输入账户编码', trigger: 'blur' }], accountName: [{ required: true, message: '请输入账户名称', trigger: 'blur' }], accountType: [{ required: true, message: '请选择类型', trigger: 'change' }] }

async function load() {
  loading.value = true
  try {
    const res = await fundAccountApi.page(query)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}
function onQuery() { query.pageNum = 1; load() }
function onQueryClear() {
  query.pageNum = 1
  load()
}
function openEdit(row) {
  form.value = row?.id ? { ...row } : { accountCode: '', accountName: '', accountType: 'bank', balance: 0, status: 1 }
  editVisible.value = true
}
async function submitForm() {
  await formRef.value?.validate().catch(() => {})
  if (form.value.id) await fundAccountApi.update(form.value)
  else await fundAccountApi.save(form.value)
  ElMessage.success('保存成功')
  editVisible.value = false
  load()
}
function handleDelete(row) {
  ElMessageBox.confirm('确定删除该账户？', '提示', { type: 'warning' }).then(async () => { await fundAccountApi.delete(row.id); ElMessage.success('删除成功'); load() }).catch(() => {})
}
onMounted(load)
</script>
<style scoped>
.page-tip { color: #909399; font-size: 12px; margin-bottom: 12px; }
.assoc-text { margin-right: 8px; white-space: nowrap; }
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
