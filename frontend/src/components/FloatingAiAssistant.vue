<template>
  <div class="ai-copilot" :class="{ open: panelOpen }">
    <transition name="ai-panel">
      <section v-if="panelOpen" class="ai-panel">
        <header class="ai-head">
          <div>
            <span class="ai-kicker">MedTrace AI</span>
            <strong>自动填单助手</strong>
          </div>
          <el-button :icon="Close" circle text @click="panelOpen = false" />
        </header>

        <div class="ai-body">
          <div class="ai-bubble assistant">
            说一句业务需求，我会解析成表单字段。结果只填入页面，不会自动提交。
          </div>
          <div v-if="lastResult" class="ai-result">
            <div class="result-line">
              <span>意图</span>
              <strong>{{ intentLabel }}</strong>
            </div>
            <div class="fields-list">
              <div v-for="(value, key) in lastResult.fields" :key="key">
                <span>{{ key }}</span>
                <strong>{{ value || '-' }}</strong>
              </div>
            </div>
            <div v-if="lastResult.missingFields?.length" class="missing">
              还缺：{{ lastResult.missingFields.join('、') }}
            </div>
            <button class="apply-btn" @click="applySuggestion">应用到当前页面</button>
          </div>
        </div>

        <footer class="ai-input">
          <el-input
            v-model="message"
            type="textarea"
            :autosize="{ minRows: 2, maxRows: 5 }"
            resize="none"
            placeholder="例如：帮医院B向医院A借 MD-2026-XR-001，发热门诊用，5月20日还"
            @keydown.ctrl.enter.prevent="submit"
          />
          <el-button type="primary" :icon="Promotion" :loading="loading" @click="submit">解析</el-button>
        </footer>
      </section>
    </transition>

    <button class="ai-fab" @click="panelOpen = !panelOpen">
      <el-icon><MagicStick /></el-icon>
      <span>AI</span>
    </button>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Close, MagicStick, Promotion } from '@element-plus/icons-vue'
import { useRoute } from 'vue-router'
import { aiApi } from '@/api/ai'

const route = useRoute()
const panelOpen = ref(false)
const message = ref('')
const loading = ref(false)
const lastResult = ref(null)

const intentMap = {
  DEVICE_REGISTER: '设备登记',
  PURCHASE_APPLY: '采购申请',
  BORROW_APPLY: '借用申请',
  REGULATE_QUERY: '监管查验',
  UNKNOWN: '需要补充',
}

const intentLabel = computed(() => intentMap[lastResult.value?.intent] || lastResult.value?.intent || '-')

async function submit() {
  if (!message.value.trim()) {
    ElMessage.warning('先告诉我你想填什么')
    return
  }
  loading.value = true
  try {
    lastResult.value = await aiApi.formFill({
      message: message.value.trim(),
      page: route.name,
      path: route.path,
      title: route.meta.title,
    })
    ElMessage.success('AI 已生成填单建议')
  } finally {
    loading.value = false
  }
}

function applySuggestion() {
  if (!lastResult.value) return
  window.dispatchEvent(new CustomEvent('ai-form-fill-apply', { detail: lastResult.value }))
  panelOpen.value = false
  ElMessage.success('已发送到当前页面')
}
</script>

<style scoped>
.ai-copilot {
  position: fixed;
  right: 28px;
  bottom: 28px;
  z-index: 1800;
  display: flex;
  align-items: flex-end;
  gap: 14px;
  pointer-events: none;
}

.ai-panel,
.ai-fab {
  pointer-events: auto;
}

.ai-fab {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  height: 48px;
  padding: 0 18px;
  border: 1px solid rgba(255, 255, 255, 0.22);
  color: #050505;
  background: #f5f5f7;
  border-radius: 999px;
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.42);
  cursor: pointer;
  font-weight: 800;
  transition:
    transform var(--motion-base) var(--motion-ease-soft),
    filter var(--motion-base) var(--motion-ease-soft);
}

.ai-fab:hover {
  transform: translateY(-4px) scale(1.02);
  filter: brightness(1.05);
}

.ai-panel {
  width: min(420px, calc(100vw - 36px));
  max-height: min(680px, calc(100vh - 92px));
  overflow: hidden;
  display: flex;
  flex-direction: column;
  color: #f5f5f7;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.1), rgba(255, 255, 255, 0.035)),
    rgba(14, 14, 16, 0.94);
  border: 1px solid rgba(255, 255, 255, 0.16);
  border-radius: 28px;
  box-shadow: 0 28px 90px rgba(0, 0, 0, 0.56);
  backdrop-filter: blur(24px);
}

.ai-head {
  min-height: 70px;
  padding: 18px 18px 14px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.ai-head strong,
.ai-head span {
  display: block;
}

.ai-kicker {
  color: #a1a1a6;
  font-size: 12px;
  letter-spacing: 0;
}

.ai-head strong {
  margin-top: 3px;
  font-size: 18px;
}

.ai-body {
  padding: 16px;
  overflow: auto;
  display: flex;
  flex-direction: column;
  gap: 12px;
  scrollbar-width: thin;
  scrollbar-color: rgba(255, 255, 255, 0.24) transparent;
}

.ai-body::-webkit-scrollbar {
  width: 6px;
}

.ai-body::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.22);
  border-radius: 999px;
}

.ai-body::-webkit-scrollbar-track {
  background: transparent;
}

.ai-bubble {
  padding: 13px 14px;
  color: #d1d1d6;
  background: rgba(255, 255, 255, 0.065);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 18px;
  line-height: 1.65;
}

.ai-result {
  padding: 14px;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.92);
  color: #111;
  box-shadow: inset 0 0 0 1px rgba(0, 0, 0, 0.08);
}

.result-line {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.result-line span,
.fields-list span {
  color: #6e6e73;
  font-size: 12px;
}

.fields-list {
  display: grid;
  gap: 8px;
}

.fields-list div {
  display: grid;
  gap: 2px;
  padding: 9px 10px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.045);
}

.fields-list strong {
  font-size: 13px;
  word-break: break-word;
}

.missing {
  margin-top: 12px;
  color: #8a6d1d;
  font-size: 13px;
}

.apply-btn {
  width: 100%;
  height: 38px;
  margin-top: 14px;
  border: 0;
  border-radius: 999px;
  color: #f5f5f7;
  background: #111;
  font-weight: 700;
  cursor: pointer;
  transition:
    transform var(--motion-fast) var(--motion-ease),
    background-color var(--motion-fast) var(--motion-ease);
}

.apply-btn:hover {
  transform: translateY(-1px);
  background: #000;
}

.ai-input {
  padding: 14px;
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 10px;
  align-items: end;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.ai-panel-enter-active,
.ai-panel-leave-active {
  transition:
    opacity 260ms var(--motion-ease-soft),
    transform 260ms var(--motion-ease-soft),
    filter 260ms var(--motion-ease-soft);
}

.ai-panel-enter-from,
.ai-panel-leave-to {
  opacity: 0;
  transform: translateY(18px) scale(0.96);
  filter: blur(8px);
}

@media (max-width: 680px) {
  .ai-copilot {
    right: 16px;
    bottom: 16px;
  }

  .ai-input {
    grid-template-columns: 1fr;
  }
}
</style>
