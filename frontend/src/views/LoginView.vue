<template>
  <div class="login-page">
    <section class="login-copy">
      <div class="eyebrow">基于 WeBASE / FISCO BCOS 的联盟链存证</div>
      <h1>医疗器械流转多方查验平台</h1>
      <p>
        设备登记、采购入库、医院借用归还与监管查验，在一条清晰的可信流转链路里完成。
      </p>
      <div class="signal-row">
        <span>业务记录</span>
        <span>dataHash</span>
        <span>txHash</span>
        <span>多方查验</span>
      </div>
    </section>

    <section class="login-panel">
      <div class="panel-head">
        <div>
          <h2>登录</h2>
          <p>输入账号密码，或从演示账号中快速选择。</p>
        </div>
      </div>

      <div class="quick-picker">
        <el-select
          v-model="selectedAccount"
          clearable
          filterable
          size="large"
          placeholder="选择演示账号"
          @change="fillAccount"
        >
          <el-option
            v-for="account in loginAccounts"
            :key="account.username"
            :label="accountLabel(account)"
            :value="account.username"
          >
            <div class="account-option">
              <span>{{ account.realName || account.username }}</span>
              <small>{{ account.username }} · {{ roleLabel(account.role) }}</small>
            </div>
          </el-option>
        </el-select>
        <el-button
          :loading="accountsLoading"
          @click="loadLoginAccounts"
        >
          刷新
        </el-button>
      </div>

      <el-form
        :model="form"
        label-position="top"
        @submit.prevent="submit"
      >
        <el-form-item label="账号">
          <el-input
            v-model="form.username"
            placeholder="请输入账号"
            size="large"
          />
        </el-form-item>

        <el-form-item label="密码">
          <el-input
            v-model="form.password"
            placeholder="请输入密码"
            type="password"
            show-password
            size="large"
          />
        </el-form-item>

        <el-button
          type="primary"
          size="large"
          :loading="loading"
          class="login-button"
          @click="submit"
        >
          登录平台
        </el-button>
      </el-form>

      <p class="login-note">
        账号由管理员在用户管理中维护。停用后的账号不会出现在这里，也不能登录。
      </p>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '@/api/auth'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const loading = ref(false)
const accountsLoading = ref(false)
const selectedAccount = ref('')
const loginAccounts = ref([])

const form = reactive({
  username: 'admin',
  password: '123456',
})

const roleMap = {
  ADMIN: '管理员',
  SUPPLIER: '供应商',
  HOSPITAL: '医院',
  REGULATOR: '监管方',
}

onMounted(() => {
  loadLoginAccounts()
})

async function loadLoginAccounts() {
  accountsLoading.value = true
  try {
    loginAccounts.value = await authApi.loginAccounts()
  } finally {
    accountsLoading.value = false
  }
}

function fillAccount(username) {
  const account = loginAccounts.value.find((item) => item.username === username)
  if (!account) {
    return
  }

  form.username = account.username

  if (!form.password) {
    form.password = '123456'
  }
}

function accountLabel(account) {
  return `${account.realName || account.username} / ${account.username}`
}

function roleLabel(role) {
  return roleMap[role] || role || '-'
}

async function submit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }

  loading.value = true
  try {
    await authStore.login(form.username, form.password)
    ElMessage.success('登录成功')
    router.push(route.query.redirect || '/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(420px, 0.9fr);
  background:
    linear-gradient(135deg, #050505 0%, #111111 52%, #242426 100%);
}

.login-copy {
  padding: 9vh 7vw;
  display: flex;
  flex-direction: column;
  justify-content: center;
  animation: hero-in 760ms var(--motion-ease-soft) both;
}

.eyebrow {
  color: #d2d2d7;
  font-weight: 650;
  margin-bottom: 18px;
}

h1 {
  max-width: 680px;
  margin: 0;
  color: #f5f5f7;
  font-size: 54px;
  line-height: 1.08;
  font-weight: 700;
  letter-spacing: 0;
}

p {
  max-width: 580px;
  color: #a1a1a6;
  margin: 22px 0 0;
  font-size: 18px;
  line-height: 1.7;
}

.signal-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 34px;
}

.signal-row span {
  padding: 8px 12px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: 999px;
  color: #f5f5f7;
  font-size: 13px;
  animation: chip-in 560ms var(--motion-ease-soft) both;
}

.signal-row span:nth-child(2) {
  animation-delay: 90ms;
}

.signal-row span:nth-child(3) {
  animation-delay: 180ms;
}

.signal-row span:nth-child(4) {
  animation-delay: 270ms;
}

.login-panel {
  align-self: center;
  margin: 32px 7vw 32px 0;
  padding: 30px;
  background: rgba(12, 12, 13, 0.92);
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: 28px;
  box-shadow:
    0 28px 90px rgba(0, 0, 0, 0.48),
    inset 0 1px 0 rgba(255, 255, 255, 0.06);
  animation: panel-in 720ms var(--motion-ease-soft) 120ms both;
}

.panel-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.panel-head h2 {
  margin: 0;
  color: #f5f5f7;
  font-size: 28px;
}

.panel-head p,
.login-note {
  margin: 6px 0 20px;
  color: #a1a1a6;
  font-size: 14px;
  line-height: 1.6;
}

.quick-picker {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 10px;
  margin-bottom: 22px;
}

.account-option {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.account-option small {
  color: #8e8e93;
}

.login-button {
  width: 100%;
}

.login-note {
  margin: 16px 0 0;
  font-size: 12px;
}

@keyframes hero-in {
  from {
    opacity: 0;
    transform: translateY(22px) scale(0.992);
    filter: blur(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
    filter: blur(0);
  }
}

@keyframes panel-in {
  from {
    opacity: 0;
    transform: translateY(24px) scale(0.985);
    filter: blur(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
    filter: blur(0);
  }
}

@keyframes chip-in {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 920px) {
  .login-page {
    grid-template-columns: 1fr;
  }

  h1 {
    font-size: 38px;
  }

  .login-copy {
    padding: 44px 22px 18px;
  }

  .login-panel {
    margin: 16px 22px 34px;
  }
}
</style>
