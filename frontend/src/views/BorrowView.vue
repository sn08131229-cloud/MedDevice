<template>
  <div class="page">
    <div class="page-header">
      <div>
        <div class="page-kicker">Inter-Hospital Flow</div>
        <h1 class="page-title">借用管理</h1>
      </div>
      <el-button v-if="authStore.hasRole('HOSPITAL')" type="primary" :icon="Plus" @click="openApply">
        发起借用
      </el-button>
    </div>

    <section class="surface">
      <el-table :data="orders" v-loading="loading" empty-text="借用记录会出现在这里">
        <el-table-column prop="borrowId" label="单号" width="90" />
        <el-table-column prop="deviceCode" label="设备编号" min-width="160" />
        <el-table-column prop="lenderHospitalName" label="借出医院" min-width="160" />
        <el-table-column prop="borrowerHospitalName" label="借入医院" min-width="160" />
        <el-table-column label="状态" min-width="150">
          <template #default="{ row }">
            <el-tag effect="plain">{{ BORROW_STATUS_MAP[row.status] || row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="expectedReturnDate" label="预计归还" width="120" />
        <el-table-column prop="reason" label="借用原因" min-width="210" show-overflow-tooltip />
        <el-table-column fixed="right" label="操作" width="260">
          <template #default="{ row }">
            <el-button v-if="canApprove(row)" link type="primary" @click="approve(row)">通过</el-button>
            <el-button v-if="canApprove(row)" link type="danger" @click="reject(row)">拒绝</el-button>
            <el-button v-if="canLend(row)" link type="primary" @click="lend(row)">确认借出</el-button>
            <el-button v-if="canReceive(row)" link type="success" @click="receive(row)">确认收到</el-button>
            <el-button v-if="canReturnApply(row)" link type="warning" @click="returnApply(row)">发起归还</el-button>
            <el-button v-if="canReturnConfirm(row)" link type="success" @click="returnConfirm(row)">确认归还</el-button>
            <span v-if="!hasAction(row)" class="muted">无可用操作</span>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog
      v-model="applyVisible"
      title="发起医院间借用申请"
      width="min(680px, calc(100vw - 40px))"
      class="form-dialog"
      append-to-body
      align-center
    >
      <el-form class="premium-form" label-position="top">
        <el-form-item label="目标设备">
          <el-select v-model="applyForm.deviceCode" filterable placeholder="选择其他医院持有的可借设备" style="width: 100%" @change="syncLender">
            <el-option
              v-for="device in borrowableDevices"
              :key="device.deviceCode"
              :label="`${device.deviceCode} · ${device.deviceName} · 持有方：${device.currentHolderOrgName}`"
              :value="device.deviceCode"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="借出医院">
          <el-select v-model="applyForm.lenderHospitalId" placeholder="选择借出医院" style="width: 100%">
            <el-option v-for="hospital in hospitals" :key="hospital.orgId" :label="hospital.orgName" :value="hospital.orgId" />
          </el-select>
        </el-form-item>
        <el-form-item label="预计归还日期">
          <el-date-picker v-model="applyForm.expectedReturnDate" value-format="YYYY-MM-DD" type="date" style="width: 100%" />
        </el-form-item>
        <el-form-item label="借用原因">
          <el-input v-model="applyForm.reason" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="applyVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitApply">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { borrowApi } from '@/api/borrow'
import { deviceApi } from '@/api/device'
import { organizationApi } from '@/api/organization'
import { useAuthStore } from '@/stores/auth'
import { BORROW_STATUS_MAP } from '@/utils/constants'

const authStore = useAuthStore()
const loading = ref(false)
const saving = ref(false)
const orders = ref([])
const devices = ref([])
const hospitals = ref([])
const applyVisible = ref(false)
const applyForm = reactive({
  deviceCode: '',
  lenderHospitalId: undefined,
  expectedReturnDate: '',
  reason: '',
})

const borrowableDevices = computed(() =>
  devices.value.filter((device) =>
    ['IN_STOCK', 'IN_USE', 'RETURNED'].includes(device.status) && device.currentHolderOrgId !== authStore.orgId
  )
)

async function load() {
  loading.value = true
  try {
    const [borrowRows, deviceRows, hospitalRows] = await Promise.all([
      borrowApi.list(),
      deviceApi.list(),
      organizationApi.list({ orgType: 'HOSPITAL' }),
    ])
    orders.value = borrowRows
    devices.value = deviceRows
    hospitals.value = hospitalRows
  } finally {
    loading.value = false
  }
}

function openApply() {
  applyForm.deviceCode = ''
  applyForm.lenderHospitalId = undefined
  applyForm.expectedReturnDate = ''
  applyForm.reason = ''
  applyVisible.value = true
}

function applyAiSuggestion(event) {
  const result = event.detail
  if (result?.intent !== 'BORROW_APPLY') return
  openApply()
  const fields = result.fields || {}
  if (fields.deviceCode) {
    applyForm.deviceCode = fields.deviceCode
    syncLender(fields.deviceCode)
  } else if (fields.deviceKeyword) {
    const match = borrowableDevices.value.find((device) => {
      const keyword = String(fields.deviceKeyword).toLowerCase()
      return [device.deviceCode, device.deviceName, device.deviceType, device.model]
        .filter(Boolean)
        .some((value) => String(value).toLowerCase().includes(keyword) || keyword.includes(String(value).toLowerCase()))
    })
    if (match) {
      applyForm.deviceCode = match.deviceCode
      syncLender(match.deviceCode)
    }
  }
  if (fields.lenderHospitalName && !applyForm.lenderHospitalId) {
    const hospital = hospitals.value.find((item) => namesMatch(item.orgName, fields.lenderHospitalName))
    applyForm.lenderHospitalId = hospital?.orgId
  }
  if (fields.expectedReturnDate && /^\d{4}-\d{2}-\d{2}$/.test(fields.expectedReturnDate)) {
    applyForm.expectedReturnDate = fields.expectedReturnDate
  }
  applyForm.reason = fields.reason || applyForm.reason
  ElMessage.success('AI 已填入借用申请，请确认日期和借出医院')
}

function namesMatch(left = '', right = '') {
  const a = String(left).toLowerCase()
  const b = String(right).toLowerCase()
  return a.includes(b) || b.includes(a)
}

function syncLender(deviceCode) {
  const device = devices.value.find((item) => item.deviceCode === deviceCode)
  applyForm.lenderHospitalId = device?.currentHolderOrgId
}

async function submitApply() {
  if (!applyForm.deviceCode || !applyForm.lenderHospitalId || !applyForm.reason) {
    ElMessage.warning('请选择设备、借出医院并填写借用原因')
    return
  }
  saving.value = true
  try {
    await borrowApi.apply(applyForm)
    ElMessage.success('借用申请已提交')
    applyVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

function canApprove(row) {
  return row.status === 'BORROW_APPLIED' && row.lenderHospitalId === authStore.orgId
}

function canLend(row) {
  return row.status === 'BORROW_APPROVED' && row.lenderHospitalId === authStore.orgId
}

function canReceive(row) {
  return row.status === 'LENT_OUT' && row.borrowerHospitalId === authStore.orgId
}

function canReturnApply(row) {
  return row.status === 'BORROW_RECEIVED' && row.borrowerHospitalId === authStore.orgId
}

function canReturnConfirm(row) {
  return row.status === 'RETURN_APPLIED' && row.lenderHospitalId === authStore.orgId
}

function hasAction(row) {
  return canApprove(row) || canLend(row) || canReceive(row) || canReturnApply(row) || canReturnConfirm(row)
}

async function approve(row) {
  await ElMessageBox.confirm(`确认同意 ${row.borrowerHospitalName} 借用 ${row.deviceCode}？`, '借用审批', {
    confirmButtonText: '通过',
    cancelButtonText: '取消',
    type: 'warning',
  })
  await borrowApi.approve({ borrowId: row.borrowId, remark: '借出医院审批通过' })
  ElMessage.success('已审批通过')
  load()
}

async function reject(row) {
  await ElMessageBox.confirm(`确认拒绝借用申请 ${row.borrowId}？`, '借用拒绝', {
    confirmButtonText: '拒绝',
    cancelButtonText: '取消',
    type: 'warning',
  })
  await borrowApi.reject({ borrowId: row.borrowId, remark: '借出医院拒绝借用' })
  ElMessage.success('已拒绝借用申请')
  load()
}

async function lend(row) {
  await confirmAction(`确认设备 ${row.deviceCode} 已从 ${row.lenderHospitalName} 发出？`, '确认借出')
  await borrowApi.lend({ borrowId: row.borrowId, remark: '借出医院确认设备发出' })
  ElMessage.success('已确认借出')
  load()
}

async function receive(row) {
  await confirmAction(`确认 ${row.borrowerHospitalName} 已收到设备 ${row.deviceCode}？`, '确认收到')
  await borrowApi.receive({ borrowId: row.borrowId, remark: '借入医院确认收到设备' })
  ElMessage.success('已确认收到')
  load()
}

async function returnApply(row) {
  await confirmAction(`确认发起 ${row.deviceCode} 的归还流程？`, '发起归还')
  await borrowApi.returnApply({ borrowId: row.borrowId, remark: '借入医院发起归还' })
  ElMessage.success('已发起归还')
  load()
}

async function returnConfirm(row) {
  await confirmAction(`确认 ${row.deviceCode} 已归还至 ${row.lenderHospitalName}？`, '确认归还')
  await borrowApi.returnConfirm({ borrowId: row.borrowId, remark: '借出医院确认归还入库' })
  ElMessage.success('已确认归还')
  load()
}

function confirmAction(message, title) {
  return ElMessageBox.confirm(message, title, {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning',
  })
}

onMounted(() => {
  window.addEventListener('ai-form-fill-apply', applyAiSuggestion)
  load()
})

onBeforeUnmount(() => {
  window.removeEventListener('ai-form-fill-apply', applyAiSuggestion)
})
</script>
