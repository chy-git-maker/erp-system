<template>
  <div class="page">
    <el-card>
      <el-form :inline="true"><el-form-item><el-button type="primary" @click="openEdit(null)">新增根部门</el-button></el-form-item></el-form>
      <el-table v-loading="loading" :data="tableData" row-key="id" border default-expand-all :tree-props="{ children: 'children', hasChildren: 'hasChildren' }">
        <el-table-column prop="deptName" label="部门名称" min-width="200" />
        <el-table-column prop="leader" label="负责人" width="100" />
        <el-table-column prop="phone" label="电话" width="120" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="80" align="center"><template #default="{ row }"><StatusIcon :value="row.status" /></template></el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button type="primary" link @click="openEdit({ parentId: row.id })">新增子部门</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="editVisible" :title="form.id ? '编辑部门' : '新增部门'" width="480px" @close="form = {}">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px">
        <el-form-item label="上级部门" v-if="form.parentId"><el-input :value="parentName" disabled /></el-form-item>
        <el-form-item label="部门名称" prop="deptName"><el-input v-model="form.deptName" placeholder="名称" /></el-form-item>
        <el-form-item label="负责人"><el-input v-model="form.leader" placeholder="负责人" /></el-form-item>
        <el-form-item label="电话"><el-input v-model="form.phone" placeholder="电话" /></el-form-item>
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
import { deptApi } from '@/api/system'

const loading = ref(false)
const tableData = ref([])
const editVisible = ref(false)
const formRef = ref(null)
const form = ref({})
const formRules = { deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }] }
const parentName = computed(() => {
  if (!form.value.parentId) return ''
  const find = (list, id) => { for (const d of list) { if (d.id === id) return d.deptName; if (d.children?.length) { const r = find(d.children, id); if (r) return r } } return '' }
  return find(tableData.value, form.value.parentId) || '根'
})

/** 部门树按「同级+部门名称」去重，同一上级下同名只保留 id 最小的一条，避免重复展示 */
function normalizeDeptTree(nodes) {
  if (!nodes || !nodes.length) return []
  const byId = new Map()
  function collect(list) {
    if (!list || !list.length) return
    list.forEach((n) => {
      if (n && n.id != null && !byId.has(n.id)) {
        byId.set(n.id, { ...n, children: [] })
        if (n.children?.length) collect(n.children)
      }
    })
  }
  collect(nodes)
  const byParentAndName = new Map()
  byId.forEach((node) => {
    const pid = node.parentId == null ? 0 : node.parentId
    const key = `${pid}\t${(node.deptName || '').trim()}`
    const existing = byParentAndName.get(key)
    if (!existing || node.id < existing.id) byParentAndName.set(key, node)
  })
  const roots = []
  byParentAndName.forEach((node) => {
    const pid = node.parentId == null ? 0 : node.parentId
    if (pid === 0) roots.push(node)
  })
  roots.sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0))
  function attachChildren(parent) {
    const list = []
    byParentAndName.forEach((node) => {
    const pid = node.parentId == null ? 0 : node.parentId
      if (pid === parent.id) list.push(node)
    })
    list.sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0))
    parent.children = list
    list.forEach(attachChildren)
  }
  roots.forEach(attachChildren)
  return roots
}

async function load() {
  loading.value = true
  try {
    const res = await deptApi.tree()
    tableData.value = normalizeDeptTree(res.data || [])
  } finally { loading.value = false }
}
function openEdit(row) {
  if (row && row.parentId !== undefined && !row.id) form.value = { parentId: row.parentId, deptName: '', sortOrder: 0, status: 1 }
  else form.value = row?.id ? { ...row } : { parentId: 0, deptName: '', sortOrder: 0, status: 1 }
  editVisible.value = true
}
async function submitForm() {
  await formRef.value?.validate().catch(() => {})
  if (form.value.id) await deptApi.update(form.value)
  else await deptApi.save(form.value)
  ElMessage.success('保存成功')
  editVisible.value = false
  load()
}
function handleDelete(row) {
  ElMessageBox.confirm('确定删除该部门？', '提示', { type: 'warning' }).then(async () => { await deptApi.delete(row.id); ElMessage.success('删除成功'); load() }).catch(() => {})
}
onMounted(load)
</script>
