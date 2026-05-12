<template>
  <div class="page">
    <div class="page-header">
      <div>
        <div class="page-kicker">Timeline</div>
        <h1 class="page-title">流转记录</h1>
      </div>
    </div>

    <div class="toolbar">
      <el-input v-model="query.deviceCode" clearable placeholder="设备编号" style="width: 220px" />
      <el-select v-model="query.eventType" clearable filterable placeholder="事件类型" style="width: 220px">
        <el-option v-for="(label, value) in EVENT_TYPE_MAP" :key="value" :label="label" :value="value" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      <el-button :icon="Refresh" @click="reset">重置</el-button>
    </div>

    <section class="surface">
      <el-table :data="flows" v-loading="loading" empty-text="轨迹会在这里展开">
        <el-table-column prop="flowId" label="ID" width="80" />
        <el-table-column prop="deviceCode" label="设备编号" min-width="160" />
        <el-table-column label="事件" min-width="160">
          <template #default="{ row }">{{ EVENT_TYPE_MAP[row.eventType] || row.eventType }}</template>
        </el-table-column>
        <el-table-column prop="fromOrgName" label="来源机构" min-width="160" />
        <el-table-column prop="toOrgName" label="目标机构" min-width="160" />
        <el-table-column prop="operator" label="操作人" width="120" />
        <el-table-column prop="operateTime" label="操作时间" min-width="170" />
        <el-table-column prop="chainStatus" label="链状态" min-width="130">
          <template #default="{ row }">
            <span class="verify-pill" :class="{ failed: row.chainStatus === 'CHAIN_FAILED' }">
              {{ row.chainStatus === 'MOCK_SUCCESS' ? 'MOCK' : row.chainStatus }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="dataHash" label="dataHash" min-width="260">
          <template #default="{ row }"><span class="hash-text">{{ row.dataHash }}</span></template>
        </el-table-column>
        <el-table-column prop="txHash" label="txHash" min-width="280">
          <template #default="{ row }"><span class="hash-text">{{ row.txHash }}</span></template>
        </el-table-column>
        <el-table-column fixed="right" label="校验" width="100">
          <template #default="{ row }">
            <el-button link type="primary" @click="verify(row)">校验</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <section class="surface timeline-panel" v-if="query.deviceCode && flows.length">
      <h2>设备时间线：{{ query.deviceCode }}</h2>
      <el-timeline>
        <el-timeline-item v-for="flow in flows" :key="flow.flowId" :timestamp="flow.operateTime">
          <div class="flow-title">{{ EVENT_TYPE_MAP[flow.eventType] || flow.eventType }}</div>
          <div class="muted">{{ flow.fromOrgName || '-' }} → {{ flow.toOrgName || '-' }} · {{ flow.operator }}</div>
          <div class="hash-text">{{ flow.txHash }}</div>
        </el-timeline-item>
      </el-timeline>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Search } from '@element-plus/icons-vue'
import { flowApi } from '@/api/flow'
import { EVENT_TYPE_MAP } from '@/utils/constants'

const loading = ref(false)
const flows = ref([])
const query = reactive({ deviceCode: '', eventType: '' })

async function load() {
  loading.value = true
  try {
    flows.value = await flowApi.list(query)
  } finally {
    loading.value = false
  }
}

function reset() {
  query.deviceCode = ''
  query.eventType = ''
  load()
}

async function verify(row) {
  const result = await flowApi.verify(row.flowId)
  row.verifyStatus = result.verifyStatus
  ElMessage.success(result.matched ? 'dataHash 校验通过' : 'dataHash 校验失败')
}

onMounted(load)
</script>

<style scoped>
.timeline-panel {
  padding: 18px;
}

.timeline-panel h2 {
  margin: 0 0 18px;
  font-size: 18px;
}

.flow-title {
  font-weight: 650;
  margin-bottom: 4px;
}
</style>
