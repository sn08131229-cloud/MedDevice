<template>
  <div class="page">
    <div class="page-header">
      <div>
        <div class="page-kicker">Procurement</div>
        <h1 class="page-title">采购管理</h1>
      </div>
      <el-button v-if="authStore.hasRole('HOSPITAL')" type="primary" :icon="Plus" @click="openApply">
        发起采购
      </el-button>
    </div>

    <section class="surface">
      <el-table :data="orders" v-loading="loading" empty-text="采购记录会出现在这里">
        <el-table-column prop="orderId" label="订单号" width="96" />
        <el-table-column prop="deviceCode" label="设备编号" min-width="160" />
        <el-table-column prop="supplierName" label="供应商" min-width="190" />
        <el-table-column prop="hospitalName" label="采购医院" min-width="160" />
        <el-table-column label="状态" min-width="150">
          <template #default="{ row }">
            <el-tag effect="plain">{{ PURCHASE_STATUS_MAP[row.status] || row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="申请时间" min-width="170" />
        <el-table-column prop="remark" label="备注" min-width="220" show-overflow-tooltip />
        <el-table-column fixed="right" label="操作" width="220">
          <template #default="{ row }">
            <el-button v-if="canApprove(row)" link type="primary" @click="approve(row)">通过</el-button>
            <el-button v-if="canApprove(row)" link type="danger" @click="reject(row)">拒绝</el-button>
            <el-button v-if="canReceive(row)" link type="success" @click="receive(row)">确认收货</el-button>
            <span v-if="!canApprove(row) && !canReceive(row)" class="muted">无可用操作</span>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog
      v-model="applyVisible"
      title="发起采购申请"
      width="min(620px, calc(100vw - 40px))"
      class="form-dialog"
      append-to-body
      align-center
    >
      <el-form class="premium-form" label-position="top">
        <el-form-item label="可采购设备">
          <el-select v-model="applyForm.deviceCode" filterable placeholder="选择供应商已登记设备" style="width: 100%">
            <el-option
              v-for="device in purchasableDevices"
              :key="device.deviceCode"
              :label="`${device.deviceCode} · ${device.deviceName} · ${device.supplierName}`"
              :value="device.deviceCode"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="applyForm.remark" type="textarea" :rows="3" placeholder="填写采购用途或科室需求" />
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
import { purchaseApi } from '@/api/purchase'
import { deviceApi } from '@/api/device'
import { useAuthStore } from '@/stores/auth'
import { DEVICE_STATUS_MAP, PURCHASE_STATUS_MAP } from '@/utils/constants'

const authStore = useAuthStore()
const loading = ref(false)
const saving = ref(false)
const orders = ref([])
const devices = ref([])
const applyVisible = ref(false)
const applyForm = reactive({ deviceCode: '', remark: '' })

const purchasableDevices = computed(() => devices.value.filter((device) => ['SUPPLIED', 'PRODUCED'].includes(device.status)))

async function load() {
  loading.value = true
  try {
    const [orderRows, deviceRows] = await Promise.all([purchaseApi.list(), deviceApi.list()])
    orders.value = orderRows
    devices.value = deviceRows
  } finally {
    loading.value = false
  }
}

function openApply() {
  applyForm.deviceCode = ''
  applyForm.remark = ''
  applyVisible.value = true
}

function applyAiSuggestion(event) {
  const result = event.detail
  if (result?.intent !== 'PURCHASE_APPLY') return
  openApply()
  const fields = result.fields || {}
  if (fields.deviceCode) {
    applyForm.deviceCode = fields.deviceCode
  } else if (fields.deviceKeyword) {
    const match = purchasableDevices.value.find((device) => {
      const keyword = String(fields.deviceKeyword).toLowerCase()
      return [device.deviceCode, device.deviceName, device.deviceType, device.model]
        .filter(Boolean)
        .some((value) => String(value).toLowerCase().includes(keyword) || keyword.includes(String(value).toLowerCase()))
    })
    applyForm.deviceCode = match?.deviceCode || ''
  }
  applyForm.remark = fields.remark || applyForm.remark
  ElMessage.success('AI 已填入采购申请，请确认设备后提交')
}

async function submitApply() {
  if (!applyForm.deviceCode) {
    ElMessage.warning('请选择要采购的设备')
    return
  }
  saving.value = true
  try {
    await purchaseApi.apply(applyForm)
    ElMessage.success('采购申请已提交')
    applyVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

function canApprove(row) {
  return authStore.hasRole('SUPPLIER') && row.status === 'PURCHASE_APPLIED' && row.supplierId === authStore.orgId
}

function canReceive(row) {
  return authStore.hasRole('HOSPITAL') && row.status === 'PURCHASE_APPROVED' && row.hospitalId === authStore.orgId
}

async function approve(row) {
  await ElMessageBox.confirm(`确认向 ${row.hospitalName} 供应设备 ${row.deviceCode}？`, '采购审批', {
    confirmButtonText: '通过',
    cancelButtonText: '取消',
    type: 'warning',
  })
  await purchaseApi.approve({ orderId: row.orderId, remark: '供应商确认供货' })
  ElMessage.success('已审批通过')
  load()
}

async function reject(row) {
  await ElMessageBox.confirm(`确认拒绝采购申请 ${row.orderId}？`, '采购拒绝', {
    confirmButtonText: '拒绝',
    cancelButtonText: '取消',
    type: 'warning',
  })
  await purchaseApi.reject({ orderId: row.orderId, remark: '供应商拒绝供货' })
  ElMessage.success('已拒绝采购申请')
  load()
}

async function receive(row) {
  await ElMessageBox.confirm(`确认 ${row.deviceCode} 已收货入库？当前状态将更新为“${DEVICE_STATUS_MAP.IN_STOCK}”。`, '确认收货', {
    confirmButtonText: '确认收货',
    cancelButtonText: '取消',
    type: 'success',
  })
  await purchaseApi.receive({ orderId: row.orderId, remark: '医院确认收货入库' })
  ElMessage.success('已确认收货入库')
  load()
}

onMounted(() => {
  window.addEventListener('ai-form-fill-apply', applyAiSuggestion)
  load()
})

onBeforeUnmount(() => {
  window.removeEventListener('ai-form-fill-apply', applyAiSuggestion)
})
</script>
