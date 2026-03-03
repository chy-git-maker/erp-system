<template>
  <div class="page">
    <el-card>
      <el-form :inline="true"><el-form-item><el-button type="primary" @click="openEdit(null)">新增根分类</el-button></el-form-item></el-form>
      <el-table v-loading="loading" :data="tableData" row-key="id" border default-expand-all :tree-props="{ children: 'children', hasChildren: 'hasChildren' }">
        <el-table-column prop="categoryName" label="分类名称" min-width="200" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="80" align="center"><template #default="{ row }"><StatusIcon :value="row.status" /></template></el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button type="primary" link @click="openEdit({ parentId: row.id })">新增子分类</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="editVisible" :title="form.id ? '编辑分类' : '新增分类'" width="420px" @close="form = {}">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px">
        <el-form-item label="上级分类" v-if="form.parentId"><el-input :value="parentName" disabled /></el-form-item>
        <el-form-item label="分类名称" prop="categoryName"><el-input v-model="form.categoryName" placeholder="名称" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sortOrder" :min="0" style="width:100%" /></el-form-item>
        <el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio :label="1">正常</el-radio><el-radio :label="0">禁用</el-radio></el-radio-group></el-form-item>
      </el-form>
      <template #footer><el-button @click="editVisible = false">取消</el-button><el-button type="primary" @click="submitForm">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { categoryApi } from '@/api/biz'

const loading = ref(false)
const tableData = ref([])
const editVisible = ref(false)
const formRef = ref(null)
const form = ref({})
const formRules = { categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }] }
const parentName = computed(() => {
  if (!form.value.parentId) return ''
  const find = (list, id) => { for (const c of list) { if (c.id === id) return c.categoryName; if (c.children?.length) { const r = find(c.children, id); if (r) return r } } return '' }
  return find(tableData.value, form.value.parentId) || '根'
})

async function load() {
  loading.value = true
  try {
    const res = await categoryApi.tree()
    tableData.value = res.data || []
  } finally { loading.value = false }
}
function openEdit(row) {
  if (row && row.parentId !== undefined && !row.id) {
    form.value = { parentId: row.parentId, categoryName: '', sortOrder: 0, status: 1 }
  } else {
    form.value = row?.id ? { ...row } : { parentId: 0, categoryName: '', sortOrder: 0, status: 1 }
  }
  editVisible.value = true
}
async function submitForm() {
  await formRef.value?.validate().catch(() => {})
  const payload = { ...form.value }
  if (payload.categoryName != null) payload.categoryName = payload.categoryName.trim()
  if (!payload.categoryName) {
    ElMessage.warning('请输入分类名称')
    return
  }
  try {
    if (payload.id) await categoryApi.update(payload)
    else await categoryApi.save(payload)
    ElMessage.success('保存成功')
    editVisible.value = false
    load()
  } catch (_) {
    // 错误已由 request 拦截器统一提示
  }
}
function handleDelete(row) {
  ElMessageBox.confirm('确定删除该分类？若存在子分类或已被商品引用将无法删除。', '提示', { type: 'warning' }).then(async () => {
    try {
      await categoryApi.delete(row.id)
      ElMessage.success('删除成功')
      load()
    } catch (_) {
      // 错误已由 request 拦截器统一提示
    }
  }).catch(() => {})
}
onMounted(load)
</script>
