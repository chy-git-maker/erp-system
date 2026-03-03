<template>
  <div class="dashboard">
    <header class="dashboard-header">
      <div class="header-left">
        <div class="logo-area">
          <span class="logo-icon">◇</span>
          <div>
            <h1 class="title">经营数据大屏</h1>
            <p class="subtitle">采购 · 销售 · 库存 · 资金 实时联动</p>
          </div>
        </div>
      </div>
      <div class="header-right">
        <el-button type="primary" :loading="loading" @click="refreshStats" size="default">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </header>

    <section class="kpi-section">
      <div class="kpi-grid">
        <div class="kpi-card kpi-sales" @click="goTo('/sales/order')">
          <div class="kpi-icon"><span>销</span></div>
          <div class="kpi-content">
            <div class="kpi-label">销售已收货款</div>
            <div class="kpi-value">¥ {{ formatMoney(stats.salesAmount) }}</div>
            <div class="kpi-note">销售订单中已收到货款合计（不要求收齐），与销售订单模块已收金额一致</div>
          </div>
        </div>
        <div class="kpi-card kpi-purchase" @click="goTo('/purchase/order')">
          <div class="kpi-icon"><span>采</span></div>
          <div class="kpi-content">
            <div class="kpi-label">采购已付款</div>
            <div class="kpi-value">¥ {{ formatMoney(stats.purchaseAmount) }}</div>
            <div class="kpi-note">采购订单中已付过款合计，与采购订单模块已付金额一致</div>
          </div>
        </div>
        <div class="kpi-card kpi-inventory" @click="goTo('/inventory/list')">
          <div class="kpi-icon"><span>库</span></div>
          <div class="kpi-content">
            <div class="kpi-label">库存成本</div>
            <div class="kpi-value">¥ {{ formatMoney(stats.inventoryCost) }}</div>
            <div class="kpi-note">当前库存总金额</div>
          </div>
        </div>
        <div class="kpi-card kpi-fund" @click="goTo('/fund/account')">
          <div class="kpi-icon"><span>资</span></div>
          <div class="kpi-content">
            <div class="kpi-label">资金总额</div>
            <div class="kpi-value">¥ {{ formatMoney(stats.fundBalance) }}</div>
            <div class="kpi-note">资金账户模块下所有账号余额总和，与资金账户列表一致</div>
          </div>
        </div>
      </div>
    </section>

    <section class="chart-section">
      <div class="chart-row">
        <div class="chart-box chart-trend-box">
          <div class="chart-box-header">
            <span class="chart-box-title">销售与采购趋势</span>
            <span class="chart-box-period">蓝=销售已收货款 绿=采购已付款（均为已付/已收金额），按日堆叠（悬停可看当日明细）</span>
          </div>
          <div ref="trendRef" class="chart-trend"></div>
        </div>
        <div class="chart-box chart-rank-box">
          <div class="chart-box-header">
            <span class="chart-box-title">客户销售排行</span>
            <a class="chart-box-link" @click.prevent="goTo('/sales/order')">销售订单</a>
          </div>
          <el-table :data="stats.topCustomer" max-height="320" size="small" class="rank-table">
            <el-table-column type="index" label="排名" width="56" align="center">
              <template #default="{ $index }"><span class="rank-badge">{{ $index + 1 }}</span></template>
            </el-table-column>
            <el-table-column prop="customerName" label="客户名称" min-width="120" show-overflow-tooltip />
            <el-table-column prop="totalAmount" label="销售额" width="120" align="right">
              <template #default="{ row }">¥ {{ formatMoney(row.totalAmount) }}</template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </section>

    <footer class="dashboard-footer">
      <span>数据来源：销售出库 · 采购入库 · 库存 · 资金账户 · 与采购/销售模块同步，每 {{ refreshSeconds }} 秒自动刷新</span>
    </footer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onActivated, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getStats } from '@/api/dashboard'

const router = useRouter()
const loading = ref(false)
const refreshSeconds = 60
let refreshTimer = null
function toDateStr(d) {
  if (!d) return ''
  const x = new Date(d)
  const y = x.getFullYear()
  const m = String(x.getMonth() + 1).padStart(2, '0')
  const day = String(x.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}
const stats = reactive({
  salesAmount: 0,
  purchaseAmount: 0,
  inventoryCost: 0,
  fundBalance: 0,
  topCustomer: [],
  salesTrend: [],
  purchaseTrend: [],
  startDate: '',
  endDate: ''
})

const trendRef = ref(null)
let chartInstance = null

function formatMoney(v) {
  if (v == null) return '0.00'
  const n = Number(v)
  return isNaN(n) ? '0.00' : n.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

function goTo(path) {
  router.push(path)
}

// 使用足够宽的日期范围，使趋势图包含采购、销售模块中全部订单
function getDefaultRange() {
  const end = new Date()
  const start = new Date(end)
  start.setFullYear(start.getFullYear() - 30)
  start.setMonth(0)
  start.setDate(1)
  return [start, end]
}

function listDates(startDate, endDate) {
  const list = []
  const start = new Date(startDate)
  const end = new Date(endDate)
  for (let d = new Date(start); d <= end; d.setDate(d.getDate() + 1)) {
    list.push(d.toISOString().slice(0, 10))
  }
  return list
}

function toMapByDate(arr) {
  const map = {}
  for (const t of arr || []) {
    const date = t.date || t.dateStr
    if (date) map[date] = Number(t.amount) || 0
  }
  return map
}

async function loadStats() {
  const def = getDefaultRange()
  const startStr = toDateStr(def[0])
  const endStr = toDateStr(def[1])
  loading.value = true
  try {
    const res = await getStats({ startDate: startStr, endDate: endStr })
    const d = res.data || {}
    stats.salesAmount = d.salesAmount ?? 0
    stats.purchaseAmount = d.purchaseAmount ?? 0
    stats.inventoryCost = d.inventoryCost
    stats.fundBalance = d.fundBalance != null ? d.fundBalance : 0
    stats.topCustomer = d.topCustomer || []
    stats.salesTrend = d.salesTrend || []
    stats.purchaseTrend = d.purchaseTrend || []
    stats.startDate = d.startDate || startStr
    stats.endDate = d.endDate || endStr

    const salesMap = toMapByDate(stats.salesTrend)
    const purchaseMap = toMapByDate(stats.purchaseTrend)
    const orderDatesSet = new Set()
    for (const t of stats.salesTrend || []) {
      const d = t.date || t.dateStr
      if (d) orderDatesSet.add(d)
    }
    for (const t of stats.purchaseTrend || []) {
      const d = t.date || t.dateStr
      if (d) orderDatesSet.add(d)
    }
    const dates = orderDatesSet.size > 0
      ? Array.from(orderDatesSet).sort()
      : listDates(stats.startDate, stats.endDate)
    const salesData = dates.map(d => Number(salesMap[d] ?? 0))
    const purchaseData = dates.map(d => Number(purchaseMap[d] ?? 0))
    nextTick(() => {
      if (!trendRef.value) return
      if (!chartInstance) chartInstance = echarts.init(trendRef.value)
      chartInstance.setOption({
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' },
          backgroundColor: 'rgba(15,23,42,0.95)',
          borderColor: 'rgba(71,85,105,0.6)',
          formatter: function (params) {
            if (!params || !params.length) return ''
            const idx = params[0].dataIndex
            const sales = salesData[idx]
            const purchase = purchaseData[idx]
            const diff = sales - purchase
            return `${params[0].name}<br/>销售已收货款: ¥ ${Number(sales).toFixed(2)}<br/>采购已付款: ¥ ${Number(purchase).toFixed(2)}<br/>差额: ¥ ${Number(diff).toFixed(2)}`
          }
        },
      legend: {
        data: ['销售已收货款', '采购已付款'],
          textStyle: { color: '#94a3b8', fontSize: 12 },
          top: 8,
          itemGap: 24,
          itemWidth: 14,
          itemHeight: 10
        },
        grid: { left: '3%', right: '4%', bottom: '3%', top: 42, containLabel: true },
        xAxis: {
          type: 'category',
          boundaryGap: true,
          data: dates,
          axisLine: { lineStyle: { color: 'rgba(71,85,105,0.5)' } },
          axisLabel: { color: '#94a3b8', fontSize: 11 }
        },
        yAxis: {
          type: 'value',
          name: '金额',
          nameTextStyle: { color: '#94a3b8', fontSize: 11 },
          axisLine: { show: false },
          splitLine: { lineStyle: { color: 'rgba(71,85,105,0.25)' } },
          axisLabel: { color: '#94a3b8' }
        },
        series: [
          { name: '采购已付款', type: 'bar', stack: 'amount', data: purchaseData, itemStyle: { color: '#34d399' }, barMaxWidth: 36 },
          { name: '销售已收货款', type: 'bar', stack: 'amount', data: salesData, itemStyle: { color: '#38bdf8' }, barMaxWidth: 36 }
        ]
      })
      chartInstance.resize()
    })
  } finally {
    loading.value = false
  }
}

async function refreshStats() {
  await loadStats()
  ElMessage.success('已与采购、销售、库存、资金模块同步')
}

function startAutoRefresh() {
  if (refreshTimer) return
  refreshTimer = setInterval(() => { loadStats() }, refreshSeconds * 1000)
}

function stopAutoRefresh() {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
}

onMounted(() => {
  loadStats()
  startAutoRefresh()
  window.addEventListener('resize', () => chartInstance?.resize())
})
onActivated(() => {
  loadStats()
  startAutoRefresh()
})
onUnmounted(() => {
  stopAutoRefresh()
  window.removeEventListener('resize', () => chartInstance?.resize())
})
</script>

<style scoped lang="scss">
.dashboard {
  min-height: 100vh;
  background: linear-gradient(165deg, #0c1222 0%, #1a2332 35%, #0f172a 70%, #0c1222 100%);
  padding: 20px 24px 16px;
  box-sizing: border-box;
}

.dashboard-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
  padding: 16px 20px;
  background: rgba(30, 41, 59, 0.5);
  border: 1px solid rgba(71, 85, 105, 0.35);
  border-radius: 12px;
  .header-left { display: flex; align-items: center; }
  .header-right .el-button { background: rgba(56, 189, 248, 0.2); border-color: rgba(56, 189, 248, 0.5); color: #38bdf8; }
  .header-right .el-button:hover { background: rgba(56, 189, 248, 0.35); border-color: #38bdf8; color: #f1f5f9; }
  .logo-area {
    display: flex;
    align-items: center;
    gap: 14px;
    .logo-icon {
      width: 44px;
      height: 44px;
      line-height: 44px;
      text-align: center;
      font-size: 22px;
      color: #38bdf8;
      background: rgba(56, 189, 248, 0.12);
      border-radius: 10px;
      font-weight: 700;
    }
    .title {
      font-size: 20px;
      font-weight: 700;
      color: #f1f5f9;
      margin: 0 0 4px 0;
      letter-spacing: 0.5px;
    }
    .subtitle {
      font-size: 12px;
      color: #94a3b8;
      margin: 0;
    }
  }
}

.kpi-section {
  margin-bottom: 22px;
}
.kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}
.kpi-card {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: rgba(30, 41, 59, 0.6);
  border: 1px solid rgba(71, 85, 105, 0.4);
  border-radius: 12px;
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
    border-color: rgba(71, 85, 105, 0.6);
  }
  .kpi-icon {
    width: 48px;
    height: 48px;
    line-height: 48px;
    text-align: center;
    font-size: 18px;
    font-weight: 700;
    color: #fff;
    border-radius: 10px;
    flex-shrink: 0;
  }
  .kpi-sales .kpi-icon { background: linear-gradient(135deg, #0ea5e9, #38bdf8); }
  .kpi-purchase .kpi-icon { background: linear-gradient(135deg, #10b981, #34d399); }
  .kpi-inventory .kpi-icon { background: linear-gradient(135deg, #6366f1, #818cf8); }
  .kpi-fund .kpi-icon { background: linear-gradient(135deg, #f59e0b, #fbbf24); }
  .kpi-content { min-width: 0; }
  .kpi-label {
    font-size: 13px;
    color: #94a3b8;
    margin-bottom: 6px;
    font-weight: 500;
  }
  .kpi-value {
    font-size: 22px;
    font-weight: 700;
    color: #f1f5f9;
    letter-spacing: 0.3px;
    line-height: 1.3;
  }
  .kpi-note {
    font-size: 11px;
    color: #64748b;
    margin-top: 6px;
  }
}

.chart-section { margin-bottom: 16px; }
.chart-row {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 20px;
}
.chart-box {
  background: rgba(30, 41, 59, 0.6);
  border: 1px solid rgba(71, 85, 105, 0.4);
  border-radius: 12px;
  padding: 18px 20px;
  min-height: 380px;
}
.chart-box-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(71, 85, 105, 0.35);
}
.chart-box-title {
  font-size: 15px;
  font-weight: 600;
  color: #e2e8f0;
}
.chart-box-period { font-size: 12px; color: #64748b; }
.chart-box-link {
  font-size: 12px;
  color: #38bdf8;
  text-decoration: none;
  &:hover { text-decoration: underline; }
}
.chart-trend { height: 320px; width: 100%; }
.rank-table {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  color: #cbd5e1;
}
:deep(.el-table th.el-table__cell) {
  background: rgba(51, 65, 85, 0.4) !important;
  color: #94a3b8;
  font-weight: 600;
  font-size: 12px;
}
:deep(.el-table td.el-table__cell) {
  border-color: rgba(71, 85, 105, 0.25);
  font-size: 13px;
}
.rank-badge {
  display: inline-block;
  width: 24px;
  height: 24px;
  line-height: 24px;
  text-align: center;
  font-size: 12px;
  font-weight: 600;
  color: #64748b;
  background: rgba(71, 85, 105, 0.4);
  border-radius: 6px;
}

.dashboard-footer {
  text-align: center;
  padding: 12px 0;
  font-size: 12px;
  color: #64748b;
  border-top: 1px solid rgba(71, 85, 105, 0.25);
}

@media (max-width: 1200px) {
  .kpi-grid { grid-template-columns: repeat(2, 1fr); }
  .chart-row { grid-template-columns: 1fr; }
}
</style>
