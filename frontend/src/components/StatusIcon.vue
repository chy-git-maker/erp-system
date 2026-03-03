<template>
  <el-tooltip :content="state.label" placement="top">
    <span class="status-icon" :class="state.iconClass">
      <el-icon :size="size">
        <CircleCheck v-if="state.iconName === 'CircleCheck'" />
        <CircleClose v-else-if="state.iconName === 'CircleClose'" />
        <Edit v-else-if="state.iconName === 'Edit'" />
        <DocumentChecked v-else-if="state.iconName === 'DocumentChecked'" />
      </el-icon>
    </span>
  </el-tooltip>
</template>

<script setup>
import { computed } from 'vue'
import { CircleCheck, CircleClose, Edit, DocumentChecked } from '@element-plus/icons-vue'

const props = defineProps({
  /** 模式: enable=正常/禁用(0|1), order=订单状态(draft|confirmed等), log=操作结果(0|1) */
  mode: { type: String, default: 'enable' },
  /** 值: 0|1 或 'draft'|'confirmed' 等 */
  value: { type: [Number, String], default: 1 },
  /** 图标尺寸 */
  size: { type: Number, default: 18 }
})

const state = computed(() => {
  if (props.mode === 'log') {
    const ok = props.value === 1 || props.value === '1'
    return {
      label: ok ? '成功' : '失败',
      iconName: ok ? 'CircleCheck' : 'CircleClose',
      iconClass: ok ? 'status-success' : 'status-danger'
    }
  }
  if (props.mode === 'order') {
    const v = String(props.value || '').toLowerCase()
    const isDraft = v === 'draft' || v === ''
    return {
      label: isDraft ? '草稿' : '已确认',
      iconName: isDraft ? 'Edit' : 'DocumentChecked',
      iconClass: isDraft ? 'status-info' : 'status-success'
    }
  }
  const ok = props.value === 1 || props.value === '1'
  return {
    label: ok ? '正常' : '禁用',
    iconName: ok ? 'CircleCheck' : 'CircleClose',
    iconClass: ok ? 'status-success' : 'status-danger'
  }
})
</script>

<style scoped>
.status-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: default;
}
.status-success { color: #67c23a; }
.status-danger { color: #f56c6c; }
.status-info { color: #909399; }
</style>
