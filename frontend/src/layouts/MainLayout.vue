<template>
  <div class="layout">
    <aside class="sidebar">
      <div
        class="brand"
        @click="router.push('/dashboard')"
      >
        <div class="brand-mark">M</div>
        <div>
          <div class="brand-title">MedTrace</div>
          <div class="brand-subtitle">多方查验平台</div>
        </div>
      </div>

      <el-menu
        :default-active="route.path"
        router
        class="nav-menu"
      >
        <el-menu-item
          v-for="item in visibleMenus"
          :key="item.path"
          :index="item.path"
        >
          <el-icon>
            <component :is="item.icon" />
          </el-icon>
          <template #title>{{ item.title }}</template>
        </el-menu-item>
      </el-menu>
    </aside>

    <section class="workspace">
      <header class="topbar">
        <div>
          <div class="topbar-title">{{ route.meta.title || '仪表盘' }}</div>
          <div class="topbar-subtitle">{{ authStore.orgName || '未绑定机构' }}</div>
        </div>

        <div class="user-box">
          <el-tag
            class="user-role-tag"
            effect="plain"
            round
          >
            {{ authStore.username }}
          </el-tag>
          <el-button
            :icon="SwitchButton"
            @click="logout"
          >
            退出
          </el-button>
        </div>
      </header>

      <main class="content">
        <router-view v-slot="{ Component }">
          <transition
            name="route-flow"
            mode="out-in"
          >
            <component
              :is="Component"
              :key="route.fullPath"
            />
          </transition>
        </router-view>
      </main>
    </section>

    <FloatingAiAssistant />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { SwitchButton } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import FloatingAiAssistant from '@/components/FloatingAiAssistant.vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const menus = [
  {
    path: '/dashboard',
    title: '仪表盘',
    icon: 'DataLine',
    roles: ['ADMIN', 'SUPPLIER', 'HOSPITAL', 'REGULATOR'],
  },
  {
    path: '/devices',
    title: '设备管理',
    icon: 'Monitor',
    roles: ['ADMIN', 'SUPPLIER', 'HOSPITAL', 'REGULATOR'],
  },
  {
    path: '/purchase',
    title: '采购管理',
    icon: 'ShoppingCart',
    roles: ['ADMIN', 'SUPPLIER', 'HOSPITAL'],
  },
  {
    path: '/borrow',
    title: '借用管理',
    icon: 'Switch',
    roles: ['ADMIN', 'HOSPITAL'],
  },
  {
    path: '/flows',
    title: '流转记录',
    icon: 'Connection',
    roles: ['ADMIN', 'SUPPLIER', 'HOSPITAL', 'REGULATOR'],
  },
  {
    path: '/regulator',
    title: '监管查验',
    icon: 'View',
    roles: ['ADMIN', 'REGULATOR'],
  },
  {
    path: '/users',
    title: '用户与权限',
    icon: 'User',
    roles: ['ADMIN'],
  },
]

const visibleMenus = computed(() => {
  return menus.filter((item) => item.roles.includes(authStore.role))
})

async function logout() {
  await ElMessageBox.confirm(
    '确定退出当前账号吗？',
    '退出登录',
    {
      confirmButtonText: '退出',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )

  authStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout {
  display: flex;
  min-height: 100vh;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.045), rgba(255, 255, 255, 0)),
    #050505;
}

.sidebar {
  width: 246px;
  flex-shrink: 0;
  background: rgba(5, 5, 5, 0.92);
  border-right: 1px solid rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(18px);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 22px 20px;
  cursor: pointer;
  transition: transform var(--motion-base) var(--motion-ease);
}

.brand:hover {
  transform: translateX(2px);
}

.brand-mark {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  color: #050505;
  background: #f5f5f7;
  border-radius: 14px;
  font-weight: 700;
  transition: transform var(--motion-base) var(--motion-ease);
}

.brand:hover .brand-mark {
  transform: scale(1.05);
}

.brand-title {
  color: #f5f5f7;
  font-weight: 700;
  line-height: 1.2;
}

.brand-subtitle {
  color: #a1a1a6;
  font-size: 12px;
  margin-top: 2px;
}

.nav-menu {
  border-right: none;
  padding: 8px;
  background: transparent;
  --el-menu-bg-color: transparent;
  --el-menu-text-color: #f5f5f7;
  --el-menu-hover-bg-color: rgba(255, 255, 255, 0.08);
  --el-menu-active-color: #ffffff;
}

.nav-menu :deep(.el-menu-item) {
  height: 42px;
  border-radius: 14px;
  margin-bottom: 4px;
  color: #f5f5f7;
  background: transparent;
  transition:
    transform var(--motion-fast) var(--motion-ease),
    background-color var(--motion-fast) var(--motion-ease),
    color var(--motion-fast) var(--motion-ease);
}

.nav-menu :deep(.el-menu-item.is-active) {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.14);
  transform: translateX(3px);
}

.nav-menu :deep(.el-menu-item:hover) {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.08);
  transform: translateX(3px);
}

.workspace {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.topbar {
  height: 72px;
  padding: 0 28px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.045), rgba(255, 255, 255, 0)),
    rgba(10, 10, 10, 0.82);
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(18px);
}

.topbar-title {
  color: #f5f5f7;
  font-size: 20px;
  font-weight: 650;
}

.topbar-subtitle {
  color: #a1a1a6;
  font-size: 13px;
  margin-top: 4px;
}

.user-box {
  display: flex;
  align-items: center;
  gap: 10px;
}

.content {
  flex: 1;
  padding: 24px 28px 34px;
  overflow: auto;
}

.route-flow-enter-active {
  transition:
    opacity var(--motion-base) var(--motion-ease-soft),
    transform var(--motion-base) var(--motion-ease-soft),
    filter var(--motion-base) var(--motion-ease-soft);
}

.route-flow-leave-active {
  transition:
    opacity 160ms var(--motion-ease),
    transform 160ms var(--motion-ease),
    filter 160ms var(--motion-ease);
}

.route-flow-enter-from {
  opacity: 0;
  transform: translateY(16px) scale(0.992);
  filter: blur(8px);
}

.route-flow-leave-to {
  opacity: 0;
  transform: translateY(-6px) scale(0.996);
  filter: blur(4px);
}

@media (max-width: 900px) {
  .layout {
    flex-direction: column;
  }

  .sidebar {
    width: 100%;
  }

  .brand {
    padding: 14px 18px;
  }

  .nav-menu {
    display: flex;
    overflow-x: auto;
  }

  .topbar {
    height: auto;
    align-items: flex-start;
    gap: 12px;
    padding: 16px 18px;
    flex-direction: column;
  }

  .content {
    padding: 18px;
  }
}
</style>
