<template>
  <div class="page">
    <div class="page-header">
      <div>
        <div class="page-kicker">Verification</div>
        <h1 class="page-title">监管查验</h1>
      </div>
    </div>

    <div class="verify-grid">
      <section class="surface verify-panel">
        <h2>按设备编号查验</h2>
        <div class="inline-form">
          <el-input v-model="deviceCode" placeholder="如 MD-2026-XR-001" clearable />
          <el-button type="primary" :icon="Search" @click="queryDevice">查验</el-button>
        </div>
        <div v-if="device" class="device-summary">
          <div><span>设备名称</span><strong>{{ device.deviceName }}</strong></div>
          <div><span>当前状态</span><strong>{{ DEVICE_STATUS_MAP[device.status] || device.status }}</strong></div>
          <div><span>当前归属方</span><strong>{{ device.currentOwnerOrgName }}</strong></div>
          <div><span>当前持有方</span><strong>{{ device.currentHolderOrgName }}</strong></div>
        </div>
        <div v-else class="empty-copy">输入设备编号后可查看设备当前状态和完整轨迹</div>
      </section>

      <section class="surface verify-panel">
        <h2>按交易哈希查验</h2>
        <div class="inline-form">
          <el-input v-model="txHash" placeholder="0x..." clearable />
          <el-button type="primary" :icon="Link" @click="queryTx">查验</el-button>
        </div>
        <div v-if="txFlow" class="chain-box">
          <div class="chain-title">{{ EVENT_TYPE_MAP[txFlow.eventType] || txFlow.eventType }}</div>
          <div class="hash-text">dataHash: {{ txFlow.dataHash }}</div>
          <div class="hash-text">txHash: {{ txFlow.txHash }}</div>
          <el-button size="small" :icon="CircleCheck" @click="verify(txFlow)">校验 dataHash</el-button>
        </div>
        <div v-else class="empty-copy">输入 txHash 后可定位单条链上存证记录</div>
      </section>
    </div>

    <div class="toolbar">
      <el-select v-model="filter.orgId" clearable filterable placeholder="机构筛选" style="width: 240px">
        <el-option v-for="org in orgs" :key="org.orgId" :label="org.orgName" :value="org.orgId" />
      </el-select>
      <el-select v-model="filter.eventType" clearable filterable placeholder="事件类型" style="width: 220px">
        <el-option v-for="(label, value) in EVENT_TYPE_MAP" :key="value" :label="label" :value="value" />
      </el-select>
      <el-date-picker
        v-model="timeRange"
        type="datetimerange"
        value-format="YYYY-MM-DD HH:mm:ss"
        range-separator="至"
        start-placeholder="开始时间"
        end-placeholder="结束时间"
      />
      <el-button type="primary" :icon="Search" @click="loadFlows">筛选记录</el-button>
    </div>

    <section class="surface split-info">
      <div class="split-head">
        <h2>流转脉络</h2>
        <h2>存证指纹</h2>
      </div>
      <el-table :data="flows" v-loading="loading" empty-text="输入条件后开始查验">
        <el-table-column label="流转脉络" min-width="520">
          <template #default="{ row }">
            <div class="business-line">
              <strong>{{ EVENT_TYPE_MAP[row.eventType] || row.eventType }}</strong>
              <span>{{ row.deviceCode }} · {{ row.fromOrgName || '-' }} → {{ row.toOrgName || '-' }}</span>
              <small>{{ row.operateTime }} · {{ row.operator }}</small>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="存证指纹" min-width="520">
          <template #default="{ row }">
            <div class="chain-line">
              <span class="verify-pill" :class="{ failed: row.verifyStatus === 'FAILED' }">
                {{ row.verifyStatus || 'PASS' }}
              </span>
              <span class="hash-text">dataHash: {{ row.dataHash }}</span>
              <span class="hash-text">txHash: {{ row.txHash }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column fixed="right" label="操作" width="110">
          <template #default="{ row }">
            <el-button link type="primary" @click="verify(row)">校验</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { CircleCheck, Link, Search } from '@element-plus/icons-vue'
import { deviceApi } from '@/api/device'
import { flowApi } from '@/api/flow'
import { organizationApi } from '@/api/organization'
import { DEVICE_STATUS_MAP, EVENT_TYPE_MAP } from '@/utils/constants'

const loading = ref(false)
const deviceCode = ref('MD-2026-XR-001')
const txHash = ref('')
const device = ref(null)
const txFlow = ref(null)
const flows = ref([])
const orgs = ref([])
const timeRange = ref([])
const filter = reactive({ orgId: undefined, eventType: '' })

async function queryDevice() {
  if (!deviceCode.value) {
    ElMessage.warning('请输入设备编号')
    return
  }
  device.value = await deviceApi.detail(deviceCode.value)
  flows.value = await deviceApi.flows(deviceCode.value)
}

async function queryTx() {
  if (!txHash.value) {
    ElMessage.warning('请输入 txHash')
    return
  }
  txFlow.value = await flowApi.byTxHash(txHash.value)
}

async function loadFlows() {
  loading.value = true
  try {
    flows.value = await flowApi.list({
      orgId: filter.orgId,
      eventType: filter.eventType,
      startTime: timeRange.value?.[0],
      endTime: timeRange.value?.[1],
    })
  } finally {
    loading.value = false
  }
}

async function verify(row) {
  const result = await flowApi.verify(row.flowId)
  row.verifyStatus = result.verifyStatus
  ElMessage.success(result.matched ? 'dataHash 校验通过' : 'dataHash 校验失败')
}

async function applyAiSuggestion(event) {
  const result = event.detail
  if (result?.intent !== 'REGULATE_QUERY') return
  const fields = result.fields || {}
  if (fields.deviceCode) {
    deviceCode.value = fields.deviceCode
  }
  if (fields.txHash) {
    txHash.value = fields.txHash
  }
  if (fields.orgName) {
    const org = orgs.value.find((item) => namesMatch(item.orgName, fields.orgName))
    filter.orgId = org?.orgId
  }
  if (fields.eventType) {
    filter.eventType = fields.eventType
  }
  if (fields.startTime || fields.endTime) {
    timeRange.value = [fields.startTime || '', fields.endTime || '']
  }

  if (fields.queryType === 'TX_HASH' && txHash.value) {
    await queryTx()
  } else if (['DEVICE_FLOW', 'DEVICE_DETAIL'].includes(fields.queryType) && deviceCode.value) {
    await queryDevice()
  } else {
    await loadFlows()
  }
  ElMessage.success('AI 已应用监管查验条件')
}

function namesMatch(left = '', right = '') {
  const a = String(left).toLowerCase()
  const b = String(right).toLowerCase()
  return a.includes(b) || b.includes(a)
}

onMounted(async () => {
  window.addEventListener('ai-form-fill-apply', applyAiSuggestion)
  orgs.value = await organizationApi.list()
  await queryDevice()
})

onBeforeUnmount(() => {
  window.removeEventListener('ai-form-fill-apply', applyAiSuggestion)
})
</script>

<style scoped>
.verify-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.verify-panel {
  padding: 18px;
}

.verify-panel h2,
.split-head h2 {
  margin: 0 0 14px;
  font-size: 18px;
}

.inline-form {
  display: flex;
  gap: 10px;
}

.device-summary {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
  margin-top: 16px;
}

.device-summary div {
  padding: 12px;
  background: #171719;
  border-radius: 18px;
}

.device-summary span,
.device-summary strong {
  display: block;
}

.device-summary span {
  color: #a1a1a6;
  font-size: 12px;
}

.device-summary strong {
  margin-top: 5px;
}

.chain-box {
  margin-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.chain-title {
  font-weight: 650;
}

.split-info {
  padding-top: 16px;
}

.split-head {
  display: grid;
  grid-template-columns: 1fr 1fr;
  padding: 0 18px;
}

.business-line,
.chain-line {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.business-line small,
.business-line span {
  color: #a1a1a6;
}

@media (max-width: 980px) {
  .verify-grid,
  .split-head {
    grid-template-columns: 1fr;
  }
}
</style>
