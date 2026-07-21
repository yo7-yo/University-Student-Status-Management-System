<template>
  <MainLayout>
    <!-- 教务人员视图 -->
    <template v-if="auth.user?.theRole?.rId === 'R002'">
      <!-- 待办提醒 -->
      <el-card v-if="pendingCounts.totalPending > 0" class="pending-card" shadow="always">
        <template #header>
          <div class="card-header">
            <span><el-icon><Bell /></el-icon> 待办提醒</span>
          </div>
        </template>
        <div class="pending-list">
          <div v-if="pendingCounts.pendingChanges > 0" class="pending-item clickable" @click="$router.push('/changes')">
            <span class="pending-label">学籍异动待审核</span>
            <span class="pending-value warning">{{ pendingCounts.pendingChanges }} 条</span>
            <el-icon class="pending-arrow"><ArrowRight /></el-icon>
          </div>
          <div v-if="pendingCounts.pendingGraduations > 0" class="pending-item clickable" @click="$router.push('/graduations')">
            <span class="pending-label">毕业资格待审核</span>
            <span class="pending-value warning">{{ pendingCounts.pendingGraduations }} 条</span>
            <el-icon class="pending-arrow"><ArrowRight /></el-icon>
          </div>
        </div>
      </el-card>

      <!-- 学籍状态总览图和统计柱状图 -->
      <el-row :gutter="16" class="chart-row">
        <!-- 学籍状态总览图 -->
        <el-col :span="12">
          <el-card class="chart-card">
            <template #header>全体学生学籍状态总览图</template>
            <div ref="statusOverviewChartRef" class="status-chart"></div>
          </el-card>
        </el-col>

        <!-- 统计柱状图 -->
        <el-col :span="12">
          <el-card class="chart-card">
            <template #header>异动与奖惩记录统计</template>
            <div ref="statsChartRef" class="status-chart"></div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 学生人数增长趋势 -->
      <el-card class="panel">
        <template #header>
          <div class="card-header">
            <span>学生人数增长趋势</span>
            <el-select v-model="growthYear" @change="loadGrowth" style="width: 120px" size="small" clearable placeholder="全部年份">
              <el-option label="全部" :value="null" />
              <el-option v-for="y in years" :key="y" :label="y + '年'" :value="y" />
            </el-select>
          </div>
        </template>
        <div ref="growthChartRef" class="chart-container"></div>
      </el-card>

      <!-- 毕业处理对话框 -->
      <el-dialog v-model="graduationVisible" title="批量毕业处理" width="800px">
        <div class="graduation-dialog">
          <el-form :inline="true" class="filter-form">
            <el-form-item label="学院">
              <el-select v-model="graduationFilter.college" placeholder="选择学院" clearable @change="loadPendingGraduates">
                <el-option v-for="c in colleges" :key="c" :label="c" :value="c" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="selectAll">全选</el-button>
              <el-button @click="deselectAll">取消全选</el-button>
            </el-form-item>
          </el-form>

          <el-table :data="pendingGraduates" border @selection-change="handleSelectionChange" max-height="400" ref="graduationTableRef">
            <el-table-column type="selection" width="55" />
            <el-table-column prop="sId" label="学号" width="120" />
            <el-table-column prop="sName" label="姓名" width="100" />
            <el-table-column prop="major.belongs" label="学院" />
            <el-table-column prop="major.mName" label="专业" />
            <el-table-column prop="classInfo.clName" label="班级" width="100" />
          </el-table>

          <div class="graduation-footer">
            <span>已选择 {{ selectedStudents.length }} 名学生</span>
            <div>
              <el-button @click="graduationVisible = false">取消</el-button>
              <el-button type="primary" @click="processGraduation" :loading="graduating" :disabled="selectedStudents.length === 0">
                确认毕业处理
              </el-button>
            </div>
          </div>
        </div>
      </el-dialog>
    </template>
  </MainLayout>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useAuthStore } from '../stores/auth'
import { ElMessage } from 'element-plus'
import MainLayout from '../components/MainLayout.vue'
import http from '../api/http'
import * as echarts from 'echarts'

const auth = useAuthStore()

const overview = ref({})
const growthData = ref({})
const growthYear = ref(null)
const growthChartRef = ref(null)
const statusOverviewChartRef = ref(null)
const statsChartRef = ref(null)

let growthChart = null
let statusOverviewChart = null
let statsChart = null

// 待办提醒
const pendingCounts = ref({
  pendingChanges: 0,
  pendingGraduations: 0,
  pendingPermissions: 0,
  totalPending: 0
})

// 毕业管理相关
const graduationVisible = ref(false)
const pendingGraduates = ref([])
const selectedStudents = ref([])
const graduating = ref(false)
const graduationTableRef = ref(null)
const graduationFilter = ref({ college: '', grade: '' })

const years = computed(() => {
  const current = new Date().getFullYear()
  return Array.from({ length: 5 }, (_, i) => current - i)
})

const colleges = computed(() => {
  return Object.keys(overview.value.collegeDistribution || {}).sort()
})

// 教务人员概览卡片
const overviewCards = computed(() => [
  { label: '学生总数', value: overview.value.studentCount || 0, icon: 'User', color: '#144d4b' },
  { label: '在籍人数', value: overview.value.statusDistribution?.['在籍'] || 0, icon: 'UserFilled', color: '#67C23A' },
  { label: '学籍异动总数', value: overview.value.changeCount || 0, icon: 'Switch', color: '#E6A23C' },
  { label: '奖惩记录总数', value: overview.value.rewardCount || 0, icon: 'Medal', color: '#1BA084' }
])

const quickLinks = computed(() => {
  return [
    { path: '/students', label: '学生管理', icon: 'User', color: '#1BA084' },
    { path: '/statistics', label: '异动统计', icon: 'TrendCharts', color: '#144d4b' },
    { path: '/changes', label: '异动管理', icon: 'Switch', color: '#FF5D20' },
    { path: '/rewards', label: '奖惩管理', icon: 'Medal', color: '#1BA084' },
    { path: '/graduations', label: '毕业管理', icon: 'Trophy', color: '#FF5D20' }
  ]
})

async function loadOverview() {
  overview.value = await http.get('/homepage/overview')
  if (auth.user?.theRole?.rId !== 'R001') {
    await nextTick()
    renderStatusOverviewChart()
    renderStatsChart()
    loadGrowth()
  }
}

async function loadPendingCounts() {
  if (auth.user?.theRole?.rId === 'R002' || auth.user?.theRole?.rId === 'R001') {
    try {
      const data = await http.get('/homepage/pending-counts')
      pendingCounts.value = data
    } catch (e) {
      // 忽略错误
    }
  }
}

async function loadGrowth() {
  const params = {}
  if (growthYear.value) params.year = growthYear.value
  growthData.value = await http.get('/homepage/growth', { params })
  await nextTick()
  renderGrowthChart()
}

// 毕业管理相关
function openGraduationDialog() {
  graduationVisible.value = true
  loadPendingGraduates()
}

async function loadPendingGraduates() {
  const params = {}
  if (graduationFilter.value.college) params.college = graduationFilter.value.college
  pendingGraduates.value = await http.get('/students/graduation/pending', { params })
}

function handleSelectionChange(selection) {
  selectedStudents.value = selection
}

function selectAll() {
  if (!graduationTableRef.value) return
  pendingGraduates.value.forEach(row => {
    graduationTableRef.value.toggleRowSelection(row, true)
  })
}

function deselectAll() {
  if (graduationTableRef.value) {
    graduationTableRef.value.clearSelection()
  }
  selectedStudents.value = []
}

function statusColor(status) {
  const map = { '在籍': '#67C23A', '休学': '#E6A23C', '退学': '#F56C6C', '毕业': '#409EFF', '结业': '#909399' }
  return map[status] || '#909399'
}

function renderStatusOverviewChart() {
  if (!statusOverviewChartRef.value || !overview.value.statusDistribution) return
  if (!statusOverviewChart) {
    statusOverviewChart = echarts.init(statusOverviewChartRef.value)
  }

  const data = Object.entries(overview.value.statusDistribution).map(([name, value]) => ({
    name,
    value
  }))

  // 只显示合法状态，按顺序排列
  const statusOrder = ['在籍', '休学', '退学', '结业', '毕业']
  const sortedData = statusOrder
    .filter(s => data.some(d => d.name === s))
    .map(s => data.find(d => d.name === s))

  const colors = ['#156560', '#E66B37', '#CEEBE5', '#FF5D20', '#E6A23C']

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c}人 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center'
    },
    color: colors,
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['40%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: true,
        position: 'center',
        formatter: function() {
          const total = sortedData.reduce((sum, item) => sum + item.value, 0)
          return `{total|${total}}\n{label|学籍记录总数}`
        },
        rich: {
          total: {
            fontSize: 28,
            fontWeight: 'bold',
            color: '#303133',
            lineHeight: 40
          },
          label: {
            fontSize: 14,
            color: '#909399',
            lineHeight: 20
          }
        }
      },
      emphasis: {
        label: { show: true }
      },
      data: sortedData
    }]
  }

  statusOverviewChart.setOption(option)
}

function renderStatsChart() {
  if (!statsChartRef.value) return
  if (!statsChart) {
    statsChart = echarts.init(statsChartRef.value)
  }

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['学籍异动总数', '奖惩记录总数'],
      axisLabel: { color: '#666' }
    },
    yAxis: {
      type: 'value',
      axisLabel: { color: '#666' }
    },
    series: [{
      type: 'bar',
      data: [
        { value: overview.value.changeCount || 0, itemStyle: { color: '#FF5D20' } },
        { value: overview.value.rewardCount || 0, itemStyle: { color: '#1BA084' } }
      ],
      barWidth: '40%',
      label: {
        show: true,
        position: 'top',
        color: '#303133',
        fontWeight: 'bold'
      }
    }]
  }

  statsChart.setOption(option)
}

async function processGraduation() {
  if (selectedStudents.value.length === 0) return

  graduating.value = true
  try {
    const result = await http.post('/students/graduation', {
      studentIds: selectedStudents.value.map(s => s.sId)
    })
    ElMessage.success(`毕业处理完成：${result.successCount} 名学生`)
    graduationVisible.value = false
    loadOverview()
    loadPendingGraduates()
  } catch (error) {
    ElMessage.error('毕业处理失败：' + (error.message || '未知错误'))
  } finally {
    graduating.value = false
  }
}

function renderGrowthChart() {
  if (!growthChartRef.value || !growthData.value.labels) return
  if (!growthChart) {
    growthChart = echarts.init(growthChartRef.value)
  }

  let labels, newValues, cumulativeValues, barName, lineName

  if (!growthYear.value) {
    // 全部年份：按年汇总
    const yearMap = {}
    growthData.value.labels.forEach((l, i) => {
      const year = l.split('-')[0]
      if (!yearMap[year]) yearMap[year] = { new: 0, cumulative: 0 }
      yearMap[year].new += (Object.values(growthData.value.monthlyNew || {})[i] || 0)
      yearMap[year].cumulative = Math.max(yearMap[year].cumulative, Object.values(growthData.value.cumulative || {})[i] || 0)
    })
    labels = Object.keys(yearMap).map(y => y + '年')
    newValues = Object.values(yearMap).map(v => v.new)
    cumulativeValues = Object.values(yearMap).map(v => v.cumulative)
    barName = '每年新增'
    lineName = '累计人数'
  } else {
    // 指定年份：按月显示
    labels = growthData.value.labels.map(l => l.split('-')[1] + '月')
    newValues = Object.values(growthData.value.monthlyNew || {})
    cumulativeValues = Object.values(growthData.value.cumulative || {})
    barName = '每月新增'
    lineName = '累计人数'
  }

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'cross' }
    },
    legend: {
      data: [barName, lineName],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: labels,
      axisLabel: { color: '#666' }
    },
    yAxis: [
      {
        type: 'value',
        name: '人数',
        axisLabel: { color: '#666' }
      }
    ],
    series: [
      {
        name: barName,
        type: 'bar',
        data: newValues,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#1BA084' },
            { offset: 1, color: '#CEEBE5' }
          ])
        },
        barWidth: '40%'
      },
      {
        name: lineName,
        type: 'line',
        data: cumulativeValues,
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: { width: 3, color: '#FF5D20' },
        itemStyle: { color: '#FF5D20' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(255,93,32,0.3)' },
            { offset: 1, color: 'rgba(255,93,32,0.05)' }
          ])
        }
      }
    ]
  }

  growthChart.setOption(option, true)
}

function handleResize() {
  statusOverviewChart?.resize()
  statsChart?.resize()
  growthChart?.resize()
}

onMounted(() => {
  loadOverview()
  loadPendingCounts()
  if (auth.user?.theRole?.rId !== 'R001') {
    window.addEventListener('resize', handleResize)
  }
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  statusOverviewChart?.dispose()
  statsChart?.dispose()
  growthChart?.dispose()
})
</script>

<style scoped>
.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 16px;
}

.pending-card {
  margin-bottom: 16px;
  border-left: 4px solid #FF5D20;
  background: linear-gradient(90deg, #fff5f0, #fff);
}

.pending-list {
  display: flex;
  gap: 24px;
}

.pending-item {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 12px 16px;
  border-radius: 6px;
  transition: all 0.3s;
  border: 1px solid transparent;
}

.pending-item.clickable {
  background-color: #fff;
  border: 1px solid #EBEEF5;
}

.pending-item.clickable:hover {
  background-color: #fef0f0;
  border-color: #FF5D20;
  transform: translateX(4px);
}

.pending-label {
  color: #303133;
  font-size: 14px;
  font-weight: 500;
  flex: 1;
}

.pending-value {
  font-weight: bold;
  font-size: 16px;
}

.pending-value.warning {
  color: #FF5D20;
}

.pending-arrow {
  color: #C0C4CC;
  transition: color 0.3s;
}

.pending-item.clickable:hover .pending-arrow {
  color: #FF5D20;
}

.panel {
  margin-bottom: 16px;
}

.status-overview {
  display: flex;
  flex-wrap: wrap;
  gap: 24px;
  padding: 8px 0;
}

.status-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: #f5f7fa;
  border-radius: 8px;
  min-width: 120px;
}

.status-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.status-name {
  font-size: 14px;
  color: #606266;
}

.status-count {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  margin-left: auto;
}

.status-chart {
  height: 300px;
  width: 100%;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
}

.stat-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  gap: 16px;
  width: 100%;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-info p {
  color: #909399;
  font-size: 14px;
  margin-bottom: 4px;
}

.stat-info strong {
  font-size: 24px;
  color: #303133;
}

.action-row {
  margin-bottom: 16px;
}

.action-card {
  height: 100%;
  margin-bottom: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header span {
  display: flex;
  align-items: center;
  gap: 8px;
}

.action-content {
  padding: 10px 0;
}

.action-desc {
  color: #606266;
  margin-bottom: 12px;
}

.action-hint {
  color: #909399;
  font-size: 12px;
  margin-bottom: 16px;
  background: #f5f7fa;
  padding: 8px 12px;
  border-radius: 4px;
}

.import-result {
  margin-top: 16px;
}

.error-list {
  margin-top: 8px;
  padding: 8px 12px;
  background: #fef0f0;
  border-radius: 4px;
  font-size: 12px;
  color: #f56c6c;
}

.error-list p {
  margin: 4px 0;
}

.graduate-stats {
  display: flex;
  justify-content: space-around;
  padding: 16px 0;
}

.graduate-item {
  text-align: center;
}

.graduate-item .label {
  display: block;
  color: #909399;
  font-size: 14px;
  margin-bottom: 8px;
}

.graduate-item .value {
  font-size: 28px;
  font-weight: bold;
}

.graduate-item .value.warning {
  color: #FF5D20;
}

.graduate-item .value.success {
  color: #1BA084;
}

.chart-row {
  margin-bottom: 16px;
}

.chart-card {
  height: 100%;
}

.chart-container {
  height: 300px;
  width: 100%;
}

.chart-container-small {
  height: 200px;
  width: 100%;
}

.quick-links {
  margin-top: 16px;
}

.links-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 20px;
}

.link-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.link-item:hover {
  background-color: #f5f7fa;
  transform: translateY(-2px);
}

.link-item span {
  font-size: 14px;
  color: #606266;
}

.graduation-dialog {
  padding: 10px 0;
}

.filter-form {
  margin-bottom: 16px;
}

.graduation-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

.graduation-footer span {
  color: #606266;
}
</style>
