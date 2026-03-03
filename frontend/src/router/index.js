import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  { path: '/login', name: 'Login', component: () => import('@/views/login/index.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/dashboard/index.vue'), meta: { title: '数据大屏' } },
      { path: 'system/user', name: 'User', component: () => import('@/views/system/user/index.vue'), meta: { title: '用户管理' } },
      { path: 'system/role', name: 'Role', component: () => import('@/views/system/role/index.vue'), meta: { title: '角色管理' } },
      { path: 'system/menu', name: 'Menu', component: () => import('@/views/system/menu/index.vue'), meta: { title: '菜单管理' } },
      { path: 'system/dept', name: 'Dept', component: () => import('@/views/system/dept/index.vue'), meta: { title: '部门管理' } },
      { path: 'system/dict', name: 'Dict', component: () => import('@/views/system/dict/index.vue'), meta: { title: '数据字典' } },
      { path: 'system/config', name: 'Config', component: () => import('@/views/system/config/index.vue'), meta: { title: '参数配置' } },
      { path: 'system/log', name: 'Log', component: () => import('@/views/system/log/index.vue'), meta: { title: '操作日志' } },
      { path: 'base/supplier', name: 'Supplier', component: () => import('@/views/base/supplier/index.vue'), meta: { title: '供应商' } },
      { path: 'base/customer', name: 'Customer', component: () => import('@/views/base/customer/index.vue'), meta: { title: '客户' } },
      { path: 'base/category', name: 'Category', component: () => import('@/views/base/category/index.vue'), meta: { title: '商品分类' } },
      { path: 'base/product', name: 'Product', component: () => import('@/views/base/product/index.vue'), meta: { title: '商品管理' } },
      { path: 'base/warehouse', name: 'Warehouse', component: () => import('@/views/base/warehouse/index.vue'), meta: { title: '仓库' } },
      { path: 'purchase/order', name: 'PurchaseOrder', component: () => import('@/views/purchase/order/index.vue'), meta: { title: '采购订单' } },
      { path: 'purchase/inbound', name: 'PurchaseInbound', component: () => import('@/views/purchase/inbound/index.vue'), meta: { title: '采购入库' } },
      { path: 'purchase/payment', name: 'PurchasePayment', component: () => import('@/views/purchase/payment/index.vue'), meta: { title: '采购付款' } },
      { path: 'sales/order', name: 'SalesOrder', component: () => import('@/views/sales/order/index.vue'), meta: { title: '销售订单' } },
      { path: 'sales/outbound', name: 'SalesOutbound', component: () => import('@/views/sales/outbound/index.vue'), meta: { title: '销售出库' } },
      { path: 'sales/receipt', name: 'SalesReceipt', component: () => import('@/views/sales/receipt/index.vue'), meta: { title: '销售收款' } },
      { path: 'inventory/list', name: 'InventoryList', component: () => import('@/views/inventory/list/index.vue'), meta: { title: '库存查询' } },
      { path: 'inventory/log', name: 'InventoryLog', component: () => import('@/views/inventory/log/index.vue'), meta: { title: '商品流水' } },
      { path: 'inventory/transfer', name: 'InventoryTransfer', component: () => import('@/views/inventory/transfer/index.vue'), meta: { title: '调拨单' } },
      { path: 'inventory/tracking', name: 'InventoryTracking', component: () => import('@/views/inventory/tracking/index.vue'), meta: { title: '货品追踪' } },
      { path: 'fund/account', name: 'FundAccount', component: () => import('@/views/fund/account/index.vue'), meta: { title: '资金账户' } },
      { path: 'fund/flow', name: 'FundFlow', component: () => import('@/views/fund/flow/index.vue'), meta: { title: '资金流水' } },
      { path: 'fund/transfer', name: 'FundTransfer', component: () => import('@/views/fund/transfer/index.vue'), meta: { title: '转账' } },
      { path: 'fund/reconciliation', name: 'FundReconciliation', component: () => import('@/views/fund/reconciliation/index.vue'), meta: { title: '对账单' } }
    ]
  }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach(async (to, from, next) => {
  if (to.meta.public) {
    next()
    return
  }
  const userStore = useUserStore()
  if (!userStore.token) {
    next('/login')
    return
  }
  if (!userStore.userInfo && userStore.token) {
    try {
      await userStore.fetchUserInfo()
    } catch (e) {
      next('/login')
      return
    }
  }
  // 普通用户无系统管理权限：禁止通过 URL 访问 /system/*
  if (to.path.startsWith('/system')) {
    const menus = userStore.menus || []
    const hasPath = (list, pred) => (list || []).some(m => pred(m.path) || hasPath(m.children, pred))
    const hasSystemMenu = hasPath(menus, p => p === '/system' || (p && p.startsWith('/system/')))
    if (!hasSystemMenu) {
      next('/dashboard')
      return
    }
  }
  next()
})

export default router
