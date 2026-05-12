<template>
  <div class="page">
    <div class="page-header">
      <div>
        <div class="page-kicker">Device Registry</div>
        <h1 class="page-title">医疗设备管理</h1>
      </div>
      <el-button v-if="authStore.hasRole('SUPPLIER', 'ADMIN')" type="primary" :icon="Plus" @click="openCreate">
        新增设备
      </el-button>
    </div>

    <div class="toolbar">
      <el-input v-model="query.keyword" clearable placeholder="设备编号 / 名称 / 批次号" style="width: 260px" @keyup.enter="load" />
      <el-select v-model="query.status" clearable placeholder="设备状态" style="width: 180px">
        <el-option v-for="(label, value) in DEVICE_STATUS_MAP" :key="value" :label="label" :value="value" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      <el-button :icon="Refresh" @click="reset">重置</el-button>
    </div>

    <section class="surface">
      <el-table :data="devices" v-loading="loading" empty-text="设备会出现在这里">
        <el-table-column prop="deviceCode" label="设备编号" min-width="160" />
        <el-table-column prop="deviceName" label="设备名称" min-width="190" />
        <el-table-column prop="deviceType" label="类型" min-width="110" />
        <el-table-column prop="manufacturer" label="生产方" min-width="170" />
        <el-table-column prop="supplierName" label="供应商" min-width="190" />
        <el-table-column label="状态" width="130">
          <template #default="{ row }">
            <el-tag effect="plain">{{ DEVICE_STATUS_MAP[row.status] || row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="currentOwnerOrgName" label="当前归属方" min-width="160" />
        <el-table-column prop="currentHolderOrgName" label="当前持有方" min-width="160" />
        <el-table-column fixed="right" label="操作" width="120">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog
      v-model="createVisible"
      title="新增医疗设备"
      width="min(860px, calc(100vw - 40px))"
      class="form-dialog"
      append-to-body
      align-center
      destroy-on-close
    >
      <el-form :model="form" class="premium-form" label-position="top">
        <el-row :gutter="18">
          <el-col :span="12">
            <el-form-item label="设备编号" required>
              <el-input v-model="form.deviceCode" placeholder="如 MD-2026-CT-001" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备名称" required>
              <el-input v-model="form.deviceName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备类型">
              <el-input v-model="form.deviceType" placeholder="影像设备 / 输注设备" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="型号">
              <el-input v-model="form.model" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="生产方" required>
              <el-input v-model="form.manufacturer" />
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="authStore.hasRole('ADMIN')">
            <el-form-item label="供应商">
              <el-select v-model="form.supplierId" placeholder="选择供应商" style="width: 100%">
                <el-option v-for="supplier in suppliers" :key="supplier.orgId" :label="supplier.orgName" :value="supplier.orgId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="批次号">
              <el-input v-model="form.batchNo" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="序列号">
              <el-input v-model="form.serialNo" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="生产日期">
              <el-date-picker v-model="form.productionDate" value-format="YYYY-MM-DD" type="date" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="有效期至">
              <el-date-picker v-model="form.validUntil" value-format="YYYY-MM-DD" type="date" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="createDevice">保存并存证</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="detailVisible" size="52%" title="设备详情">
      <template v-if="current">
        <div class="detail-grid">
          <div><span>设备编号</span><strong>{{ current.deviceCode }}</strong></div>
          <div><span>设备名称</span><strong>{{ current.deviceName }}</strong></div>
          <div><span>当前状态</span><strong>{{ DEVICE_STATUS_MAP[current.status] || current.status }}</strong></div>
          <div><span>维护状态</span><strong>{{ current.maintenanceStatus || 'NORMAL' }}</strong></div>
          <div><span>当前归属方</span><strong>{{ current.currentOwnerOrgName }}</strong></div>
          <div><span>当前持有方</span><strong>{{ current.currentHolderOrgName }}</strong></div>
        </div>
        <h3>完整流转轨迹</h3>
        <el-timeline>
          <el-timeline-item v-for="flow in flows" :key="flow.flowId" :timestamp="flow.operateTime">
            <div class="flow-title">{{ EVENT_TYPE_MAP[flow.eventType] || flow.eventType }}</div>
            <div class="muted">{{ flow.fromOrgName || '-' }} → {{ flow.toOrgName || '-' }}</div>
            <div class="hash-text">txHash: {{ flow.txHash }}</div>
          </el-timeline-item>
        </el-timeline>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import { deviceApi } from '@/api/device'
import { organizationApi } from '@/api/organization'
import { useAuthStore } from '@/stores/auth'
import { DEVICE_STATUS_MAP, EVENT_TYPE_MAP } from '@/utils/constants'

const authStore = useAuthStore()
const loading = ref(false)
const saving = ref(false)
const devices = ref([])
const suppliers = ref([])
const flows = ref([])
const current = ref(null)
const createVisible = ref(false)
const detailVisible = ref(false)
const query = reactive({ keyword: '', status: '' })
const form = reactive(defaultForm())

function defaultForm() {
  return {
    deviceCode: '',
    deviceName: '',
    deviceType: '',
    model: '',
    manufacturer: '',
    supplierId: undefined,
    batchNo: '',
    serialNo: '',
    productionDate: '',
    validUntil: '',
    maintenanceStatus: 'NORMAL',
  }
}

async function load() {
  loading.value = true
  try {
    devices.value = await deviceApi.list({ keyword: query.keyword, status: query.status })
  } finally {
    loading.value = false
  }
}

function reset() {
  query.keyword = ''
  query.status = ''
  load()
}

async function loadSuppliers() {
  suppliers.value = await organizationApi.list({ orgType: 'SUPPLIER' })
}

function openCreate() {
  Object.assign(form, defaultForm())
  createVisible.value = true
}

function applyAiSuggestion(event) {
  const result = event.detail
  if (result?.intent !== 'DEVICE_REGISTER') return
  openCreate()
  const fields = result.fields || {}
  const allowed = [
    'deviceCode',
    'deviceName',
    'deviceType',
    'model',
    'manufacturer',
    'batchNo',
    'serialNo',
    'productionDate',
    'validUntil',
    'maintenanceStatus',
  ]
  allowed.forEach((key) => {
    if (fields[key] !== undefined && fields[key] !== null) {
      form[key] = fields[key]
    }
  })
  if (fields.supplierName && authStore.hasRole('ADMIN')) {
    const supplier = suppliers.value.find((item) => namesMatch(item.orgName, fields.supplierName))
    form.supplierId = supplier?.orgId
  }
  ElMessage.success('AI 已填入设备登记表单，请确认后保存')
}

function namesMatch(left = '', right = '') {
  const a = String(left).toLowerCase()
  const b = String(right).toLowerCase()
  return a.includes(b) || b.includes(a)
}

async function createDevice() {
  if (!form.deviceCode || !form.deviceName || !form.manufacturer) {
    ElMessage.warning('请填写设备编号、设备名称和生产方')
    return
  }
  saving.value = true
  try {
    await deviceApi.create(form)
    ElMessage.success('设备登记成功，已生成流转记录')
    createVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function openDetail(row) {
  current.value = row
  detailVisible.value = true
  flows.value = await deviceApi.flows(row.deviceCode)
}

onMounted(async () => {
  window.addEventListener('ai-form-fill-apply', applyAiSuggestion)
  await Promise.all([load(), loadSuppliers()])
})

onBeforeUnmount(() => {
  window.removeEventListener('ai-form-fill-apply', applyAiSuggestion)
})
</script>

<style scoped>
.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 24px;
}

.detail-grid div {
  padding: 14px;
  border: 1px solid rgba(255, 255, 255, 0.12);
  background: #171719;
  border-radius: 18px;
}

.detail-grid span,
.detail-grid strong {
  display: block;
}

.detail-grid span {
  color: #a1a1a6;
  font-size: 13px;
}

.detail-grid strong {
  color: #f5f5f7;
  margin-top: 6px;
}

h3 {
  margin: 0 0 14px;
  font-size: 17px;
}

.flow-title {
  font-weight: 650;
  margin-bottom: 4px;
}
</style>
