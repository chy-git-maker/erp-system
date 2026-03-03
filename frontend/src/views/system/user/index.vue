<template>
  <div class="page">
    <el-card>
      <el-form :inline="true" :model="query" class="query-form">
        <el-form-item label="用户名"><el-input v-model="query.username" placeholder="用户名" clearable class="query-input" @clear="onQueryClear" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="query.realName" placeholder="姓名" clearable class="query-input" @clear="onQueryClear" /></el-form-item>
        <el-form-item label="状态"><el-select v-model="query.status" placeholder="请选择状态" clearable class="query-select" @clear="onQueryClear"><el-option label="正常" :value="1" /><el-option label="禁用" :value="0" /></el-select></el-form-item>
        <el-form-item><el-button type="primary" @click="onQuery">查询</el-button>
          <el-button type="primary" @click="openEdit()">新增</el-button>
        </el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="deptName" label="部门" width="120" />
        <el-table-column prop="phone" label="手机" width="120" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }"><StatusIcon :value="row.status" /></template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button v-permission="'system:user:edit'" type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button type="primary" link @click="openRoles(row)">角色</el-button>
            <el-button v-permission="'system:user:delete'" type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next"
        class="pagination"
        @current-change="load"
        @size-change="load"
      />
    </el-card>
    <el-dialog v-model="editVisible" :title="form.id ? '编辑用户' : '新增用户'" width="500px" @close="onEditClose">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="!!form.id" placeholder="登录名，新增后不可改" maxlength="32" show-word-limit />
        </el-form-item>
        <el-form-item v-if="!form.id" label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password autocomplete="new-password" />
        </el-form-item>
        <el-form-item v-if="!form.id" label="确认密码" prop="passwordConfirm">
          <el-input v-model="form.passwordConfirm" type="password" placeholder="请再次输入密码" show-password autocomplete="new-password" />
        </el-form-item>
        <el-form-item v-if="form.id" label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="不填则不修改" show-password autocomplete="new-password" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="真实姓名" maxlength="32" show-word-limit />
        </el-form-item>
        <el-form-item label="部门" prop="deptId">
          <el-tree-select
            v-model="form.deptId"
            :data="deptTree"
            node-key="id"
            :props="{ label: 'deptName', value: 'id' }"
            placeholder="请选择部门（可选）"
            clearable
            check-strictly
            default-expand-all
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="手机" prop="phone">
          <el-input v-model="form.phone" placeholder="手机号" maxlength="20" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
    <el-dialog v-model="roleVisible" title="分配角色" width="400px">
      <el-checkbox-group v-model="selectedRoleIds">
        <el-checkbox v-for="r in roleList" :key="r.id" :label="r.id">{{ r.roleName }}</el-checkbox>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="roleVisible = false">取消</el-button>
        <el-button type="primary" @click="saveRoles">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { userApi, roleApi, deptApi } from '@/api/system'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, username: '', realName: '', status: null })
const editVisible = ref(false)
const roleVisible = ref(false)
const formRef = ref(null)
const form = ref({})
const deptTree = ref([])

const validatePasswordConfirm = (rule, value, callback) => {
  if (!form.value.id && form.value.password && value !== form.value.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}
const formRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }, { min: 2, max: 32, message: '长度 2～32 个字符', trigger: 'blur' }],
  password: [{ validator: (rule, value, cb) => { if (!form.value.id && !value) cb(new Error('请输入密码')); else cb(); }, trigger: 'blur' }],
  passwordConfirm: [{ validator: validatePasswordConfirm, trigger: 'blur' }]
}
const roleList = ref([])
const selectedRoleIds = ref([])
const currentUserId = ref(null)

/** 部门树按「同级+部门名称」去重，同一上级下同名只保留一条，与部门管理展示一致，避免下拉重复选项 */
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
    const res = await userApi.page(query)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function onQuery() { query.pageNum = 1; load() }
function onQueryClear() { query.pageNum = 1; load() }

async function openEdit(row) {
  if (row?.id) {
    form.value = { ...row, password: '', passwordConfirm: '' }
  } else {
    form.value = { username: '', password: '', passwordConfirm: '', realName: '', deptId: null, phone: '', status: 1 }
  }
  if (deptTree.value.length === 0) {
    const res = await deptApi.tree()
    deptTree.value = normalizeDeptTree(res.data || [])
  }
  editVisible.value = true
}

function onEditClose() {
  form.value = {}
  formRef.value?.resetFields?.()
}

async function submitForm() {
  await formRef.value?.validate().catch(() => {})
  const submitData = { ...form.value }
  delete submitData.passwordConfirm
  delete submitData.deptName
  if (form.value.id) {
    if (!submitData.password) delete submitData.password
    await userApi.update(submitData)
  } else {
    await userApi.save(submitData)
  }
  ElMessage.success(form.value.id ? '修改成功' : '新增成功')
  editVisible.value = false
  load()
}

async function openRoles(row) {
  currentUserId.value = row.id
  const [resRoles, resIds] = await Promise.all([roleApi.list(), userApi.roleIds(row.id)])
  roleList.value = resRoles.data || []
  selectedRoleIds.value = resIds.data || []
  roleVisible.value = true
}

async function saveRoles() {
  await userApi.updateRoles(currentUserId.value, selectedRoleIds.value)
  ElMessage.success('保存成功')
  roleVisible.value = false
}

function handleDelete(row) {
  ElMessageBox.confirm('确定删除该用户？', '提示', {
    type: 'warning'
  }).then(async () => {
    await userApi.delete(row.id)
    ElMessage.success('删除成功')
    load()
  }).catch(() => {})
}

onMounted(load)
</script>

<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
