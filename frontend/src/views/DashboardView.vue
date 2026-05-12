<template>
  <div class="page">
    <div class="page-header">
      <div>
        <div class="page-kicker">Live Trace</div>
        <h1 class="page-title">今天的设备、订单与链上存证概览</h1>
      </div>
      <el-tag class="chain-mode-tag" :class="{ mock: stats.chainMode === 'MOCK' }" effect="plain" round>
        {{ stats.chainMode === 'MOCK' ? 'Mock 模式' : '链上模式' }}
      </el-tag>
    </div>

    <div class="stat-grid">
      <div class="stat-item">
        <div class="stat-label">设备总数</div>
        <div class="stat-value">{{ stats.deviceTotal ?? 0 }}</div>
      </div>
      <div class="stat-item">
        <div class="stat-label">在库/已归还</div>
        <div class="stat-value">{{ stats.inStockCount ?? 0 }}</div>
      </div>
      <div class="stat-item">
        <div class="stat-label">借用中</div>
        <div class="stat-value">{{ stats.borrowedCount ?? 0 }}</div>
      </div>
      <div class="stat-item">
        <div class="stat-label">今日流转</div>
        <div class="stat-value">{{ stats.todayFlowCount ?? 0 }}</div>
      </div>
    </div>

    <section class="surface">
      <div class="section-head">
        <div>
          <h2>最近流转记录</h2>
          <p>关键动作、机构流向与存证指纹。</p>
        </div>
        <el-button :icon="Refresh" @click="load">刷新</el-button>
      </div>

      <el-table :data="stats.recentFlows || []" v-loading="loading" empty-text="还没有新的流转">
        <el-table-column prop="operateTime" label="时间" min-width="170" />
        <el-table-column prop="deviceCode" label="设备编号" min-width="170" />
        <el-table-column label="事件" min-width="150">
          <template #default="{ row }">{{ EVENT_TYPE_MAP[row.eventType] || row.eventType }}</template>
        </el-table-column>
        <el-table-column prop="fromOrgName" label="来源机构" min-width="160" />
        <el-table-column prop="toOrgName" label="目标机构" min-width="160" />
        <el-table-column prop="txHash" label="txHash" min-width="260">
          <template #default="{ row }"><span class="hash-text">{{ row.txHash || '-' }}</span></template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { dashboardApi } from '@/api/dashboard'
import { EVENT_TYPE_MAP } from '@/utils/constants'

const loading = ref(false)
const stats = reactive({})

async function load() {
  loading.value = true
  try {
    Object.assign(stats, await dashboardApi.stats())
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  padding: 18px 18px 6px;
}

.section-head h2 {
  margin: 0;
  color: #f5f5f7;
  font-size: 18px;
}

.section-head p {
  margin: 4px 0 0;
  color: #a1a1a6;
  font-size: 13px;
}
</style>
