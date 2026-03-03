<template>
  <div class="login-wrap">
    <div class="login-left">
      <div class="brand">
        <div class="brand-icon">ERP</div>
        <h1>企业资源管理系统</h1>
        <p>采购 · 销售 · 库存 · 资金一体化</p>
        <p class="slogan">专业、高效、可追溯的数字化管理平台</p>
      </div>
      <div class="decoration">
        <div class="grid"></div>
      </div>
    </div>
    <div class="login-right">
      <div class="login-card">
        <h2 class="card-title">欢迎登录</h2>
        <p class="card-desc">请输入您的账号与密码</p>
        <el-form ref="formRef" :model="form" :rules="rules" class="form" @submit.prevent="onSubmit">
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="用户名"
              size="large"
              :prefix-icon="User"
              class="input-large"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="密码"
              size="large"
              :prefix-icon="Lock"
              show-password
              class="input-large"
              @keyup.enter="onSubmit"
            />
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              class="btn-login"
              @click="onSubmit"
            >
              登 录
            </el-button>
          </el-form-item>
        </el-form>
        <p class="tip">管理员：admin / admin123 · 普通用户：user / user123</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const SWITCH_USER_KEY = 'erp_switch_user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: '', password: '' })

onMounted(() => {
  const switchTo = sessionStorage.getItem(SWITCH_USER_KEY)
  if (switchTo === 'admin' || switchTo === 'user') {
    form.username = switchTo
    sessionStorage.removeItem(SWITCH_USER_KEY)
  }
})
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function onSubmit() {
  await formRef.value?.validate().catch(() => {})
  loading.value = true
  try {
    await userStore.login(form)
    await userStore.fetchUserInfo()
    ElMessage.success('登录成功')
    router.push('/')
  } catch (e) {
    // message by request interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.login-wrap {
  min-height: 100vh;
  display: flex;
  background: #f8fafc;
}

.login-left {
  flex: 1;
  max-width: 55%;
  background: linear-gradient(135deg, #0f172a 0%, #1e293b 40%, #1e40af 100%);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 48px;
  position: relative;
  overflow: hidden;
  .brand {
    position: relative;
    z-index: 1;
    text-align: center;
    .brand-icon {
      width: 64px;
      height: 64px;
      line-height: 64px;
      margin: 0 auto 24px;
      background: rgba(255, 255, 255, 0.15);
      color: #fff;
      font-size: 22px;
      font-weight: 700;
      letter-spacing: 2px;
      border-radius: 16px;
      backdrop-filter: blur(8px);
    }
    h1 {
      font-size: 26px;
      font-weight: 700;
      color: #fff;
      margin: 0 0 12px 0;
      letter-spacing: 2px;
    }
    p {
      font-size: 15px;
      color: rgba(255, 255, 255, 0.85);
      margin: 0 0 6px 0;
    }
    .slogan {
      font-size: 13px;
      color: rgba(255, 255, 255, 0.6);
      margin-top: 16px;
    }
  }
  .decoration {
    position: absolute;
    inset: 0;
    z-index: 0;
    .grid {
      position: absolute;
      inset: -50%;
      background-image:
        linear-gradient(rgba(255, 255, 255, 0.03) 1px, transparent 1px),
        linear-gradient(90deg, rgba(255, 255, 255, 0.03) 1px, transparent 1px);
      background-size: 48px 48px;
    }
  }
}

.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px;
}

.login-card {
  width: 100%;
  max-width: 400px;
  padding: 44px 40px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06), 0 0 1px rgba(0, 0, 0, 0.04);
  .card-title {
    font-size: 22px;
    font-weight: 600;
    color: #0f172a;
    margin: 0 0 8px 0;
    letter-spacing: 0.5px;
  }
  .card-desc {
    font-size: 14px;
    color: #64748b;
    margin: 0 0 28px 0;
  }
  .form {
    :deep(.el-form-item) { margin-bottom: 20px; }
    .input-large { width: 100%; }
    .btn-login {
      width: 100%;
      height: 44px;
      font-size: 15px;
      font-weight: 600;
      border-radius: 8px;
      margin-top: 8px;
    }
  }
  .tip {
    font-size: 12px;
    color: #94a3b8;
    text-align: center;
    margin: 20px 0 0 0;
  }
}

@media (max-width: 900px) {
  .login-left { display: none; }
  .login-right { max-width: 100%; }
}
</style>
