<template>
  <div class="page">
    <el-card>
      <el-form :inline="true" :model="query" class="query-form">
        <el-form-item><el-input v-model="query.roleName" placeholder="角色名称" clearable class="query-input" @clear="onQueryClear" /></el-form-item>
        <el-form-item><el-button type="primary" @click="onQuery">查询</el-button><el-button @click="openEdit()">新增</el-button></el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="roleCode" label="编码" width="120" />
        <el-table-column prop="roleName" label="角色名称" />
        <el-table-column prop="dataScope" label="数据范围" width="100" />
        <el-table-column prop="status" label="状态" width="80" align="center"><template #default="{ row }"><StatusIcon :value="row.status" /></template></el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button type="primary" link @click="openMenus(row)">菜单</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, prev, pager, next" class="pagination" @current-change="load" />
    </el-card>
    <el-dialog v-model="editVisible" :title="form.id ? '编辑角色' : '新增角色'" width="450px">
      <el-form ref="formRef" :model="form" label-width="80px">
        <el-form-item label="角色编码" prop="roleCode"><el-input v-model="form.roleCode" :disabled="!!form.id" /></el-form-item>
        <el-form-item label="角色名称" prop="roleName"><el-input v-model="form.roleName" /></el-form-item>
        <el-form-item label="数据范围"><el-select v-model="form.dataScope" placeholder="数据权限"><el-option label="全部" :value="1" /><el-option label="本部门" :value="2" /><el-option label="仅本人" :value="4" /></el-select></el-form-item>
        <el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio :label="1">正常</el-radio><el-radio :label="0">禁用</el-radio></el-radio-group></el-form-item>
      </el-form>
      <template #footer><el-button @click="editVisible = false">取消</el-button><el-button type="primary" @click="submitForm">确定</el-button></template>
    </el-dialog>
    <el-dialog v-model="menuVisible" title="分配菜单" width="400px">
      <el-tree ref="menuTreeRef" :data="menuTree" show-checkbox node-key="id" :props="{ label: 'menuName', children: 'children' }" />
      <template #footer><el-button @click="menuVisible = false">取消</el-button><el-button type="primary" @click="saveMenus">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { roleApi, menuApi } from '@/api/system'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, roleName: '' })
const editVisible = ref(false)
const menuVisible = ref(false)
const formRef = ref(null)
const form = ref({})
const menuTree = ref([])
const menuTreeRef = ref(null)
const currentRoleId = ref(null)

async function load() {
  loading.value = true
  try {
    const res = await roleApi.page(query)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

function onQuery() { query.pageNum = 1; load() }
function onQueryClear() { query.pageNum = 1; load() }

function openEdit(row) {
  form.value = row?.id ? { ...row } : { roleCode: '', roleName: '', dataScope: 1, status: 1 }
  editVisible.value = true
}

async function submitForm() {
  if (form.value.id) await roleApi.update(form.value)
  else await roleApi.save(form.value)
  ElMessage.success('保存成功')
  editVisible.value = false
  load()
}

async function openMenus(row) {
  currentRoleId.value = row.id
  const [treeRes, idsRes] = await Promise.all([menuApi.tree(), roleApi.menuIds(row.id)])
  menuTree.value = treeRes.data || []
  menuVisible.value = true
  await nextTick()
  menuTreeRef.value?.setCheckedKeys(idsRes.data || [])
}

async function saveMenus() {
  const ids = menuTreeRef.value?.getCheckedKeys() || []
  await roleApi.updateMenus(currentRoleId.value, ids)
  ElMessage.success('保存成功')
  menuVisible.value = false
}

function handleDelete(row) {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' }).then(async () => {
    await roleApi.delete(row.id)
    ElMessage.success('删除成功')
    load()
  }).catch(() => {})
}

onMounted(load)
</script>

<style scoped>.pagination { margin-top: 16px; }</style>
