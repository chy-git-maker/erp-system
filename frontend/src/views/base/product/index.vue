<template>
  <div class="page">
    <el-card>
      <el-form :inline="true" :model="query" class="query-form">
        <el-form-item label="编码"><el-input v-model="query.productCode" placeholder="商品编码" clearable class="query-input" @clear="onQueryClear" /></el-form-item>
        <el-form-item label="名称"><el-input v-model="query.productName" placeholder="商品名称" clearable class="query-input" @clear="onQueryClear" /></el-form-item>
        <el-form-item label="分类"><el-select v-model="query.categoryId" placeholder="请选择分类" clearable class="query-select" @clear="onQueryClear"><el-option v-for="c in flatCategories" :key="c.id" :label="c.categoryNamePath" :value="Number(c.id)" /></el-select></el-form-item>
        <el-form-item label="状态"><el-select v-model="query.status" placeholder="请选择状态" clearable class="query-select" @clear="onQueryClear"><el-option label="正常" :value="1" /><el-option label="禁用" :value="0" /></el-select></el-form-item>
        <el-form-item><el-button type="primary" @click="onQuery">查询</el-button><el-button @click="openEdit()">新增</el-button></el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="productCode" label="编码" width="120" />
        <el-table-column prop="productName" label="商品名称" min-width="140" />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="spec" label="规格" width="100" />
        <el-table-column prop="unit" label="单位" width="60" />
        <el-table-column prop="purchasePrice" label="参考采购价" width="100" />
        <el-table-column prop="salePrice" label="参考销售价" width="100" />
        <el-table-column prop="status" label="状态" width="80" align="center"><template #default="{ row }"><StatusIcon :value="row.status" /></template></el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }"><el-button type="primary" link @click="openEdit(row)">编辑</el-button><el-button type="danger" link @click="handleDelete(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, sizes, prev, pager, next" class="pagination" @current-change="load" @size-change="load" />
    </el-card>
    <el-dialog v-model="editVisible" :title="form.id ? '编辑商品' : '新增商品'" width="560px" @close="form = {}">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="商品编码" prop="productCode"><el-input v-model="form.productCode" :disabled="!!form.id" placeholder="唯一编码" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="商品名称" prop="productName"><el-input v-model="form.productName" placeholder="名称" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="分类"><el-select v-model="form.categoryId" placeholder="分类" clearable style="width:100%"><el-option v-for="c in flatCategories" :key="c.id" :label="c.categoryNamePath" :value="c.id" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="单位"><el-input v-model="form.unit" placeholder="如：个、台" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="规格"><el-input v-model="form.spec" placeholder="规格型号" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="参考采购价"><el-input-number v-model="form.purchasePrice" :min="0" :precision="4" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="参考销售价"><el-input-number v-model="form.salePrice" :min="0" :precision="4" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio :label="1">正常</el-radio><el-radio :label="0">禁用</el-radio></el-radio-group></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="备注"><el-input v-model="form.remark" type="textarea" rows="2" /></el-form-item></el-col>
        </el-row>
      </el-form>
      <template #footer><el-button @click="editVisible = false">取消</el-button><el-button type="primary" @click="submitForm">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { productApi, categoryApi } from '@/api/biz'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, productCode: '', productName: '', categoryId: null, status: null })
const editVisible = ref(false)
const formRef = ref(null)
const form = ref({})
const categoryTree = ref([])
/** 将树扁平化并带上层级路径，便于下拉与分类管理一一对应且不重名 */
function flattenWithPath(list, out, parentPath) {
  if (!out) out = []
  const prefix = parentPath != null && parentPath !== '' ? parentPath + ' / ' : ''
  list.forEach(c => {
    const path = prefix + (c.categoryName || '')
    out.push({ ...c, categoryNamePath: path })
    if (c.children && c.children.length) flattenWithPath(c.children, out, path)
  })
  return out
}
const flatCategories = computed(() => flattenWithPath(categoryTree.value))
const formRules = { productCode: [{ required: true, message: '请输入商品编码', trigger: 'blur' }], productName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }] }

async function loadCategories() {
  const res = await categoryApi.tree()
  categoryTree.value = res.data || []
}
async function load() {
  loading.value = true
  try {
    const res = await productApi.page(query)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}
function onQuery() { query.pageNum = 1; load() }
function onQueryClear() { query.pageNum = 1; load() }
function openEdit(row) {
  form.value = row?.id ? { ...row } : { productCode: '', productName: '', unit: '个', status: 1 }
  editVisible.value = true
}
async function submitForm() {
  await formRef.value?.validate().catch(() => {})
  if (form.value.id) await productApi.update(form.value)
  else await productApi.save(form.value)
  ElMessage.success('保存成功')
  editVisible.value = false
  load()
}
function handleDelete(row) {
  ElMessageBox.confirm('确定删除该商品？', '提示', { type: 'warning' }).then(async () => {
    await productApi.delete(row.id)
    ElMessage.success('删除成功')
    load()
  }).catch(() => {})
}
onMounted(function() { loadCategories(); load() })
</script>
<style scoped>.pagination { margin-top: 16px; justify-content: flex-end; }</style>
