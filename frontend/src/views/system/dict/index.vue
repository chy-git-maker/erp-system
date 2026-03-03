<template>
  <div class="page">
    <el-card>
      <el-tabs v-model="activeTab">
        <el-tab-pane label="字典类型" name="type">
          <el-form :inline="true" :model="typeQuery">
            <el-form-item><el-input v-model="typeQuery.dictType" placeholder="类型编码" clearable @clear="onTypeQueryClear" /></el-form-item>
            <el-form-item><el-input v-model="typeQuery.dictName" placeholder="类型名称" clearable @clear="onTypeQueryClear" /></el-form-item>
            <el-form-item><el-button type="primary" @click="loadTypes">查询</el-button><el-button @click="openTypeEdit()">新增类型</el-button></el-form-item>
          </el-form>
          <el-table v-loading="typeLoading" :data="typeList" border stripe>
            <el-table-column prop="dictType" label="类型编码" width="140" />
            <el-table-column prop="dictName" label="类型名称" width="140" />
            <el-table-column prop="status" label="状态" width="80" align="center"><template #default="{ row }"><StatusIcon :value="row.status" /></template></el-table-column>
            <el-table-column prop="remark" label="备注" show-overflow-tooltip />
            <el-table-column label="操作" width="180">
              <template #default="{ row }">
                <el-button type="primary" link @click="openTypeEdit(row)">编辑</el-button>
                <el-button type="primary" link @click="selectType(row)">字典项</el-button>
                <el-button type="danger" link @click="deleteType(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane name="data">
          <template #label><span>字典项 <el-tag v-if="currentType" size="small">{{ currentType.dictName }}</el-tag></span></template>
          <el-form :inline="true"><el-form-item><el-button type="primary" @click="openDataEdit()" :disabled="!currentType">新增项</el-button></el-form-item></el-form>
          <el-table v-loading="dataLoading" :data="dataList" border stripe>
            <el-table-column prop="dictLabel" label="标签" width="120" />
            <el-table-column prop="dictValue" label="值" width="120" />
            <el-table-column prop="sortOrder" label="排序" width="80" />
            <el-table-column prop="status" label="状态" width="80" align="center"><template #default="{ row }"><StatusIcon :value="row.status" /></template></el-table-column>
            <el-table-column prop="remark" label="备注" show-overflow-tooltip />
            <el-table-column label="操作" width="140"><template #default="{ row }"><el-button type="primary" link @click="openDataEdit(row)">编辑</el-button><el-button type="danger" link @click="deleteData(row)">删除</el-button></template></el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
    <el-dialog v-model="typeEditVisible" :title="typeForm.id ? '编辑类型' : '新增类型'" width="450px">
      <el-form ref="typeFormRef" :model="typeForm" label-width="90px">
        <el-form-item label="类型编码" prop="dictType"><el-input v-model="typeForm.dictType" :disabled="!!typeForm.id" /></el-form-item>
        <el-form-item label="类型名称" prop="dictName"><el-input v-model="typeForm.dictName" /></el-form-item>
        <el-form-item label="状态"><el-radio-group v-model="typeForm.status"><el-radio :label="1">正常</el-radio><el-radio :label="0">禁用</el-radio></el-radio-group></el-form-item>
        <el-form-item label="备注"><el-input v-model="typeForm.remark" type="textarea" rows="2" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="typeEditVisible = false">取消</el-button><el-button type="primary" @click="submitType">确定</el-button></template>
    </el-dialog>
    <el-dialog v-model="dataEditVisible" :title="dataForm.id ? '编辑字典项' : '新增字典项'" width="450px">
      <el-form ref="dataFormRef" :model="dataForm" label-width="90px">
        <el-form-item label="标签" prop="dictLabel"><el-input v-model="dataForm.dictLabel" /></el-form-item>
        <el-form-item label="值" prop="dictValue"><el-input v-model="dataForm.dictValue" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="dataForm.sortOrder" :min="0" style="width:100%" /></el-form-item>
        <el-form-item label="状态"><el-radio-group v-model="dataForm.status"><el-radio :label="1">正常</el-radio><el-radio :label="0">禁用</el-radio></el-radio-group></el-form-item>
        <el-form-item label="备注"><el-input v-model="dataForm.remark" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dataEditVisible = false">取消</el-button><el-button type="primary" @click="submitData">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { dictApi } from '@/api/system'

const activeTab = ref('type')
const typeLoading = ref(false)
const dataLoading = ref(false)
const typeList = ref([])
const dataList = ref([])
const typeQuery = reactive({ dictType: '', dictName: '' })
const currentType = ref(null)
const typeEditVisible = ref(false)
const dataEditVisible = ref(false)
const typeFormRef = ref(null)
const dataFormRef = ref(null)
const typeForm = ref({})
const dataForm = ref({})

async function loadTypes() {
  typeLoading.value = true
  try {
    const res = await dictApi.typeList(typeQuery)
    typeList.value = res.data || []
  } finally { typeLoading.value = false }
}
function onTypeQueryClear() {
  loadTypes()
}
function openTypeEdit(row) {
  typeForm.value = row?.id ? { ...row } : { dictType: '', dictName: '', status: 1 }
  typeEditVisible.value = true
}
async function submitType() {
  if (typeForm.value.id) await dictApi.updateType(typeForm.value)
  else await dictApi.saveType(typeForm.value)
  ElMessage.success('保存成功')
  typeEditVisible.value = false
  loadTypes()
}
function deleteType(row) {
  ElMessageBox.confirm('确定删除该类型？', '提示', { type: 'warning' }).then(async () => { await dictApi.deleteType(row.id); ElMessage.success('删除成功'); loadTypes() }).catch(() => {})
}
function selectType(row) {
  currentType.value = row
  activeTab.value = 'data'
  loadData()
}
async function loadData() {
  if (!currentType.value) return
  dataLoading.value = true
  try {
    const res = await dictApi.dataByType(currentType.value.dictType)
    dataList.value = res.data || []
  } finally { dataLoading.value = false }
}
watch(activeTab, function(v) { if (v === 'data' && currentType.value) loadData() })
function openDataEdit(row) {
  dataForm.value = row?.id ? { ...row } : { dictType: currentType.value.dictType, dictLabel: '', dictValue: '', sortOrder: 0, status: 1 }
  dataEditVisible.value = true
}
async function submitData() {
  dataForm.value.dictType = currentType.value.dictType
  if (dataForm.value.id) await dictApi.updateData(dataForm.value)
  else await dictApi.saveData(dataForm.value)
  ElMessage.success('保存成功')
  dataEditVisible.value = false
  loadData()
}
function deleteData(row) {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' }).then(async () => { await dictApi.deleteData(row.id); ElMessage.success('删除成功'); loadData() }).catch(() => {})
}
onMounted(loadTypes)
</script>
