<template>
  <el-container class="layout">
    <el-aside width="240px" class="aside">
      <div class="logo">
        <span class="logo-icon">ERP</span>
        <span class="logo-text">企业资源管理</span>
      </div>
      <el-scrollbar class="menu-scroll">
        <el-menu
          :default-active="activeMenu"
          background-color="#0f172a"
          text-color="#94a3b8"
          active-text-color="#fff"
          router
          class="sidebar-menu el-menu--dark"
        >
          <LayoutMenu :menus="userStore.menus || []" />
        </el-menu>
      </el-scrollbar>
    </el-aside>
    <el-container class="main-wrap">
      <el-header class="header">
        <div class="header-left">
          <span class="page-title">{{ currentTitle }}</span>
        </div>
        <div class="header-right">
          <el-dropdown trigger="click" @command="handleSwitchUser" class="switch-dropdown">
            <span class="user-name">
              {{ userStore.userInfo?.realName || userStore.userInfo?.username }}
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="admin">
                  <el-icon><UserFilled /></el-icon>
                  切换到管理员
                </el-dropdown-item>
                <el-dropdown-item command="user">
                  <el-icon><User /></el-icon>
                  切换到普通用户
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ArrowDown, UserFilled, User, SwitchButton } from '@element-plus/icons-vue'
import LayoutMenu from '@/components/LayoutMenu.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta.title || '数据大屏')

const SWITCH_USER_KEY = 'erp_switch_user'

function handleSwitchUser(command) {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
    return
  }
  if (command === 'admin' || command === 'user') {
    sessionStorage.setItem(SWITCH_USER_KEY, command)
    userStore.logout()
    router.push('/login')
  }
}

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped lang="scss">
.layout {
  height: 100vh;
  overflow: hidden;
}

.aside {
  background: linear-gradient(180deg, #0f172a 0%, #1e293b 100%);
  display: flex;
  flex-direction: column;
  .logo {
    flex-shrink: 0;
    height: 60px;
    padding: 0 20px;
    display: flex;
    align-items: center;
    gap: 10px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.08);
    .logo-icon {
      width: 36px;
      height: 36px;
      line-height: 36px;
      text-align: center;
      background: linear-gradient(135deg, #1e40af 0%, #3b82f6 100%);
      color: #fff;
      font-size: 12px;
      font-weight: 700;
      letter-spacing: 0.5px;
      border-radius: 8px;
    }
    .logo-text {
      color: #f1f5f9;
      font-size: 16px;
      font-weight: 600;
      letter-spacing: 0.5px;
    }
  }
  .menu-scroll {
    flex: 1;
    :deep(.el-scrollbar__wrap) { overflow-x: hidden; }
  }
  .sidebar-menu {
    border-right: none !important;
    padding: 8px 0;
    .el-menu-item,
    .el-sub-menu__title {
      height: 44px;
      line-height: 44px;
      margin: 2px 10px;
      border-radius: 8px;
    }
    .el-sub-menu .el-menu-item {
      min-width: auto;
      margin: 2px 10px 2px 20px;
    }
  }
}

.main-wrap {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.header {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: #fff;
  border-bottom: 1px solid var(--el-border-color);
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.04);
  .header-left { flex: 1; }
  .page-title {
    font-size: 17px;
    font-weight: 600;
    color: var(--el-text-color-primary);
    letter-spacing: 0.3px;
  }
  .header-right {
    display: flex;
    align-items: center;
    gap: 8px;
    .switch-dropdown .user-name {
      display: inline-flex;
      align-items: center;
      gap: 4px;
      cursor: pointer;
      padding: 4px 8px;
      border-radius: 6px;
      font-size: 14px;
      color: var(--el-text-color-regular);
      font-weight: 500;
    }
    .switch-dropdown .user-name:hover {
      background: var(--el-fill-color-light);
    }
    .el-divider--vertical { margin: 0 4px; height: 16px; }
    .btn-logout { font-weight: 500; }
  }
}

.main {
  flex: 1;
  background: var(--erp-page-bg);
  padding: 20px;
  overflow: auto;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
