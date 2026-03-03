<template>
  <template v-for="m in menus" :key="m.id">
    <!-- 无子菜单或子菜单仅按钮：渲染为菜单项 -->
    <el-menu-item
      v-if="!visibleChildren(m).length"
      :index="m.path"
    >
      <el-icon v-if="iconComponent(m.icon)"><component :is="iconComponent(m.icon)" /></el-icon>
      <span>{{ menuDisplayName(m) }}</span>
    </el-menu-item>
    <!-- 有子菜单：渲染为折叠子菜单 -->
    <el-sub-menu v-else :index="m.path || 'sub-' + m.id">
      <template #title>
        <el-icon v-if="iconComponent(m.icon)"><component :is="iconComponent(m.icon)" /></el-icon>
        <span>{{ menuDisplayName(m) }}</span>
      </template>
      <LayoutMenu :menus="visibleChildren(m)" />
    </el-sub-menu>
  </template>
</template>

<script setup>
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

defineProps({
  menus: {
    type: Array,
    default: () => []
  }
})

function visibleChildren(menu) {
  const children = menu.children || []
  return children.filter(c => c.path || (c.children && c.children.length))
}

function iconComponent(iconName) {
  if (!iconName) return null
  return ElementPlusIconsVue[iconName] || null
}

/** 避免数据库编码导致菜单名乱码：对已知 path 使用前端固定文案 */
function menuDisplayName(m) {
  if (m.path === '/inventory/tracking') return '货品追踪'
  return m.name || ''
}
</script>
