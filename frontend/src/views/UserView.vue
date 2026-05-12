<template>
  <div class="page user-page">
    <div class="page-header">
      <div>
        <div class="page-kicker">ACCESS CONTROL</div>
        <h1 class="page-title">用户与权限</h1>
      </div>
      <el-button
        type="primary"
        :icon="Plus"
        @click="openCreateDialog"
      >
        新建用户
      </el-button>
    </div>

    <div class="toolbar">
      <el-input
        v-model="query.keyword"
        clearable
        placeholder="搜索账号、姓名或机构"
        style="width: 280px"
        @keyup.enter="loadUsers"
      />
      <el-button
        type="primary"
        :icon="Search"
        @click="loadUsers"
      >
        查询
      </el-button>
      <el-button
        :icon="Refresh"
        @click="resetQuery"
      >
        重置
      </el-button>
    </div>

    <section class="surface">
      <div class="user-summary">
        <div>
          <span class="summary-label">ACTIVE USERS</span>
          <strong>{{ activeCount }}</strong>
        </div>
        <div>
          <span class="summary-label">DISABLED</span>
          <strong>{{ disabledCount }}</strong>
        </div>
        <div>
          <span class="summary-label">ADMIN ONLY</span>
          <strong>后端校验</strong>
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="users"
        empty-text="暂无用户"
      >
        <el-table-column
          prop="username"
          label="账号"
          min-width="140"
        />
        <el-table-column
          prop="realName"
          label="显示名称"
          min-width="150"
        />
        <el-table-column
          label="角色"
          width="120"
        >
          <template #default="{ row }">
            <el-tag>{{ roleLabel(row.role) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column
          prop="orgName"
          label="所属机构"
          min-width="220"
        />
        <el-table-column
          label="状态"
          width="120"
        >
          <template #default="{ row }">
            <span
              class="status-pill"
              :class="{ disabled: row.status !== 1 }"
            >
              {{ row.status === 1 ? '可登录' : '已停用' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column
          label="操作"
          width="230"
          fixed="right"
        >
          <template #default="{ row }">
            <el-button
              size="small"
              :icon="row.status === 1 ? Lock : Unlock"
              @click="toggleStatus(row)"
            >
              {{ row.status === 1 ? '停用' : '启用' }}
            </el-button>
            <el-button
              size="small"
              :icon="Delete"
              @click="removeUser(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog
      v-model="dialogVisible"
      append-to-body
      align-center
      class="form-dialog"
      width="720px"
      title="新建用户"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        class="premium-form"
      >
        <el-row :gutter="18">
          <el-col :span="12">
            <el-form-item
              label="账号"
              prop="username"
            >
              <el-input
                v-model="form.username"
                placeholder="例如 hospitalD"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item
              label="初始密码"
              prop="password"
            >
              <el-input
                v-model="form.password"
                show-password
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item
              label="显示名称"
              prop="realName"
            >
              <el-input
                v-model="form.realName"
                placeholder="用于页面展示"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item
              label="角色"
              prop="role"
            >
              <el-select
                v-model="form.role"
                placeholder="选择角色"
              >
                <el-option
                  v-for="item in roles"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item
              label="所属机构"
              prop="orgId"
            >
              <el-select
                v-model="form.orgId"
                filterable
                placeholder="选择与角色匹配的机构"
              >
                <el-option
                  v-for="org in filteredOrganizations"
                  :key="org.orgId"
                  :label="org.orgName"
                  :value="org.orgId"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button
            type="primary"
            :loading="saving"
            @click="createUser"
          >
            保存用户
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Delete,
  Lock,
  Plus,
  Refresh,
  Search,
  Unlock,
} from '@element-plus/icons-vue'
import { organizationApi } from '@/api/organization'
import { userApi } from '@/api/user'

const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const formRef = ref()
const users = ref([])
const organizations = ref([])

const query = reactive({
  keyword: '',
})

const form = reactive({
  username: '',
  password: '123456',
  realName: '',
  role: 'HOSPITAL',
  orgId: null,
})

const roles = [
  { label: '管理员', value: 'ADMIN' },
  { label: '供应商', value: 'SUPPLIER' },
  { label: '医院', value: 'HOSPITAL' },
  { label: '监管方', value: 'REGULATOR' },
]

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入初始密码', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
  orgId: [{ required: true, message: '请选择机构', trigger: 'change' }],
}

const activeCount = computed(() => users.value.filter((item) => item.status === 1).length)
const disabledCount = computed(() => users.value.filter((item) => item.status !== 1).length)

const filteredOrganizations = computed(() => {
  return organizations.value.filter((item) => item.orgType === form.role)
})

watch(
  () => form.role,
  () => {
    form.orgId = null
  }
)

onMounted(async () => {
  await Promise.all([
    loadUsers(),
    loadOrganizations(),
  ])
})

async function loadUsers() {
  loading.value = true
  try {
    users.value = await userApi.list({
      keyword: query.keyword || undefined,
    })
  } finally {
    loading.value = false
  }
}

async function loadOrganizations() {
  organizations.value = await organizationApi.list()
}

function resetQuery() {
  query.keyword = ''
  loadUsers()
}

function openCreateDialog() {
  Object.assign(form, {
    username: '',
    password: '123456',
    realName: '',
    role: 'HOSPITAL',
    orgId: null,
  })
  dialogVisible.value = true
}

async function createUser() {
  await formRef.value?.validate()

  saving.value = true
  try {
    await userApi.create({
      username: form.username,
      password: form.password,
      realName: form.realName,
      role: form.role,
      orgId: form.orgId,
    })
    ElMessage.success('用户已创建')
    dialogVisible.value = false
    await loadUsers()
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row) {
  const nextStatus = row.status === 1 ? 0 : 1
  const actionText = nextStatus === 1 ? '启用' : '停用'

  await ElMessageBox.confirm(
    `确认${actionText}账号 ${row.username} 吗？`,
    `${actionText}用户`,
    {
      confirmButtonText: actionText,
      cancelButtonText: '取消',
      type: 'warning',
    }
  )

  await userApi.updateStatus(row.id, nextStatus)
  ElMessage.success(`已${actionText}`)
  await loadUsers()
}

async function removeUser(row) {
  await ElMessageBox.confirm(
    `确认删除账号 ${row.username} 吗？如果该用户已经参与过流转记录，后端会拒绝删除。`,
    '删除用户',
    {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )

  await userApi.remove(row.id)
  ElMessage.success('用户已删除')
  await loadUsers()
}

function roleLabel(role) {
  return roles.find((item) => item.value === role)?.label || role || '-'
}
</script>

<style scoped>
.user-page {
  max-width: 1320px;
}

.user-summary {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 1px;
  background: rgba(255, 255, 255, 0.07);
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.user-summary > div {
  padding: 20px 22px;
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.05), rgba(255, 255, 255, 0.01)),
    rgba(12, 12, 14, 0.92);
}

.summary-label {
  display: block;
  color: #8e8e93;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.user-summary strong {
  display: block;
  margin-top: 8px;
  color: #f5f5f7;
  font-size: 24px;
}

.status-pill {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  height: 24px;
  padding: 0 10px;
  color: #d7f7dd;
  background: rgba(151, 237, 170, 0.08);
  border: 1px solid rgba(151, 237, 170, 0.18);
  border-radius: 999px;
  font-size: 12px;
  font-weight: 650;
}

.status-pill::before {
  content: "";
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #9eedaf;
}

.status-pill.disabled {
  color: #b8b8bd;
  background: rgba(255, 255, 255, 0.055);
  border-color: rgba(255, 255, 255, 0.13);
}

.status-pill.disabled::before {
  background: #8e8e93;
}

@media (max-width: 780px) {
  .user-summary {
    grid-template-columns: 1fr;
  }
}
</style>
