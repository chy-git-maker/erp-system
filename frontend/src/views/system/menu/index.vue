<template>
  <div class="page">
    <el-card>
      <el-form :inline="true"><el-form-item><el-button type="primary" @click="openEdit(null)">新增根菜单</el-button></el-form-item></el-form>
      <el-table v-loading="loading" :data="tableData" row-key="id" border default-expand-all :tree-props="{ children: 'children', hasChildren: 'hasChildren' }">
        <el-table-column prop="menuName" label="菜单名称" min-width="160" />
        <el-table-column prop="menuType" label="类型" width="80"><template #default="{ row }">{{ { 1: '目录', 2: '菜单', 3: '按钮' }[row.menuType] }}</template></el-table-column>
        <el-table-column prop="path" label="路径" width="140" />
        <el-table-column prop="perms" label="权限标识" min-width="160" align="center">
          <template #default="{ row }">
            <span v-if="row.perms" class="perms-tag">{{ row.perms }}</span>
            <span v-else class="perms-empty">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="icon" label="图标" width="100" align="center">
          <template #default="{ row }">
            <span v-if="row.icon" class="icon-cell">
              <el-icon v-if="IconComponent(row.icon)" :size="18"><component :is="IconComponent(row.icon)" /></el-icon>
              <span class="icon-name">{{ row.icon }}</span>
            </span>
            <span v-else class="perms-empty">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="70" />
        <el-table-column prop="status" label="状态" width="70" align="center"><template #default="{ row }"><StatusIcon :value="row.status" /></template></el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button type="primary" link @click="openEdit({ parentId: row.id })">新增子菜单</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="editVisible" :title="form.id ? '编辑菜单' : '新增菜单'" width="520px" @close="form = {}">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px">
        <el-form-item label="上级菜单" v-if="form.parentId"><el-input :value="parentName" disabled /></el-form-item>
        <el-form-item label="菜单名称" prop="menuName"><el-input v-model="form.menuName" placeholder="名称" /></el-form-item>
        <el-form-item label="类型"><el-radio-group v-model="form.menuType"><el-radio :label="1">目录</el-radio><el-radio :label="2">菜单</el-radio><el-radio :label="3">按钮</el-radio></el-radio-group></el-form-item>
        <el-form-item label="路径" v-if="form.menuType !== 3"><el-input v-model="form.path" placeholder="如 /system/user" /></el-form-item>
        <el-form-item label="组件" v-if="form.menuType === 2"><el-input v-model="form.component" placeholder="如 system/user/index" /></el-form-item>
        <el-form-item label="权限标识" v-if="form.menuType === 3"><el-input v-model="form.perms" placeholder="如 system:user:add" /></el-form-item>
        <el-form-item label="图标"><el-input v-model="form.icon" placeholder="如 Setting" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sortOrder" :min="0" style="width:100%" /></el-form-item>
        <el-form-item label="可见"><el-radio-group v-model="form.visible"><el-radio :label="1">是</el-radio><el-radio :label="0">否</el-radio></el-radio-group></el-form-item>
        <el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio :label="1">正常</el-radio><el-radio :label="0">禁用</el-radio></el-radio-group></el-form-item>
      </el-form>
      <template #footer><el-button @click="editVisible = false">取消</el-button><el-button type="primary" @click="submitForm">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import { menuApi } from '@/api/system'

function IconComponent(name) {
  return name && ElementPlusIconsVue[name]
}

const loading = ref(false)
const tableData = ref([])
const editVisible = ref(false)
const formRef = ref(null)
const form = ref({})
const formRules = { menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }] }
const parentName = computed(() => {
  if (!form.value.parentId) return ''
  const find = (list, id) => { for (const m of list) { if (m.id === id) return m.menuName; if (m.children?.length) { const r = find(m.children, id); if (r) return r } } return '' }
  return find(tableData.value, form.value.parentId) || '根'
})

async function load() {
  loading.value = true
  try {
    const res = await menuApi.tree()
    tableData.value = res.data || []
  } finally { loading.value = false }
}
function openEdit(row) {
  if (row && row.parentId !== undefined && !row.id) form.value = { parentId: row.parentId, menuName: '', menuType: 2, path: '', component: '', perms: '', icon: '', sortOrder: 0, visible: 1, status: 1 }
  else form.value = row?.id ? { ...row } : { parentId: 0, menuName: '', menuType: 1, path: '', component: '', perms: '', icon: '', sortOrder: 0, visible: 1, status: 1 }
  editVisible.value = true
}
async function submitForm() {
  await formRef.value?.validate().catch(() => {})
  if (form.value.id) await menuApi.update(form.value)
  else await menuApi.save(form.value)
  ElMessage.success('保存成功')
  editVisible.value = false
  load()
}
function handleDelete(row) {
  ElMessageBox.confirm('确定删除该菜单？', '提示', { type: 'warning' }).then(async () => { await menuApi.delete(row.id); ElMessage.success('删除成功'); load() }).catch(() => {})
}
onMounted(load)
</script>

<style scoped>
.perms-tag {
  display: inline-block;
  padding: 4px 10px;
  font-family: 'Consolas', 'Monaco', 'SF Mono', monospace;
  font-size: 12px;
  color: var(--el-color-primary);
  background: var(--el-fill-color-light);
  border-radius: 4px;
  border: 1px solid var(--el-border-color-lighter);
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.perms-empty {
  color: var(--el-text-color-placeholder);
  font-size: 13px;
}
.icon-cell {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 4px 8px;
  background: var(--el-fill-color-light);
  border-radius: 6px;
  min-height: 28px;
}
.icon-cell .el-icon {
  color: var(--el-color-primary);
  flex-shrink: 0;
}
.icon-name {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  max-width: 72px;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
