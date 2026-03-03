import { useUserStore } from '@/stores/user'

/**
 * 按钮级权限指令：v-permission="'system:user:add'"
 * 无该权限时从 DOM 移除元素（不占位）
 */
export function setupPermissionDirective(app) {
  app.directive('permission', {
    mounted(el, binding) {
      const perm = binding.value
      if (!perm) return
      const userStore = useUserStore()
      const perms = userStore.userInfo?.perms || []
      if (!perms.includes(perm)) {
        el.parentNode?.removeChild(el)
      }
    }
  })
}
