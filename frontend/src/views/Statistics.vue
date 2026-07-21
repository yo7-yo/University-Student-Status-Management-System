<template>
  <MainLayout>
    <!-- 异动趋势图 -->
    <el-card class="panel">
      <template #header>
        <div class="card-header">
          <span><el-icon><TrendCharts /></el-icon> 异动趋势图</span>
          <div style="display: flex; gap: 8px;">
            <el-select v-model="trendYear" @change="loadTrend" style="width: 100px" size="small">
              <el-option v-for="y in years" :key="y" :label="y + '年'" :value="y" />
            </el-select>
            <el-select v-model="trendMode" @change="loadTrend" style="width: 80px" size="small">
              <el-option label="按月" value="month" />
              <el-option label="按年" value="year" />
            </el-select>
          </div>
        </div>
      </template>
      <div ref="trendChartRef" class="chart-container"></div>
    </el-card>

    <!-- 筛选条件 -->
    <el-card class="panel">
      <div class="toolbar">
        <div class="filters">
          <el-select v-model="year" @change="load" style="width: 120px">
            <el-option v-for="y in years" :key="y" :label="y + '年'" :value="y" />
          </el-select>
          <el-select v-model="grade" @change="load" style="width: 120px" clearable placeholder="全部年级">
            <el-option label="全部" value="" />
            <el-option v-for="g in gradeYears" :key="g" :label="g + '级'" :value="g" />
          </el-select>
          <el-select v-model="cContent" placeholder="异动类型" clearable @change="load" style="width: 130px">
            <el-option label="全部类型" value="" />
            <el-option v-for="t in filterOptions.changeTypes" :key="t" :label="t" :value="t" />
          </el-select>
          <el-select v-model="checkStstus" placeholder="审核状态" clearable @change="load" style="width: 130px">
            <el-option label="全部状态" value="" />
            <el-option v-for="s in filterOptions.auditStatuses" :key="s" :label="s" :value="s" />
          </el-select>
        </div>
      </div>
    </el-card>

    <!-- 统计卡片 -->
    <div class="card-grid">
      <el-card class="stat-card">
        <p>异动总数</p>
        <strong>{{ data.totalCount || 0 }}</strong>
      </el-card>
      <el-card class="stat-card">
        <p>涉及学生数</p>
        <strong>{{ data.uniqueStudentCount || 0 }}</strong>
      </el-card>
      <el-card class="stat-card">
        <p>已通过</p>
        <strong class="text-success">{{ data.byAuditStatus?.['已通过'] || 0 }}</strong>
      </el-card>
      <el-card class="stat-card">
        <p>待审核</p>
        <strong class="text-warning">{{ data.byAuditStatus?.['待审核'] || 0 }}</strong>
      </el-card>
      <el-card class="stat-card">
        <p>已驳回</p>
        <strong class="text-danger">{{ data.byAuditStatus?.['已驳回'] || 0 }}</strong>
      </el-card>
    </div>

    <!-- 按类型统计 -->
    <el-card class="panel">
      <template #header>按异动类型统计</template>
      <div class="type-stats">
        <div v-for="(count, type) in data.byChangeType" :key="type" class="type-item">
          <el-tag size="large">{{ type }}</el-tag>
          <span class="type-count">{{ count }} 人次</span>
        </div>
      </div>
    </el-card>

    <!-- 按学院统计 -->
    <el-card class="panel">
      <template #header>按学院统计</template>
      <el-table :data="collegeStats" border>
        <el-table-column prop="college" label="学院" />
        <el-table-column prop="count" label="异动人数" width="120" />
      </el-table>
    </el-card>
  </MainLayout>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { TrendCharts } from '@element-plus/icons-vue'
import MainLayout from '../components/MainLayout.vue'
import http from '../api/http'
import * as echarts from 'echarts'

const year = ref(new Date().getFullYear())
const grade = ref('')
const cContent = ref('')
const checkStstus = ref('')
const data = ref({})
const filterOptions = ref({ changeTypes: [], auditStatuses: [] })

// 趋势图相关
const trendChartRef = ref(null)
const trendYear = ref(new Date().getFullYear())
const trendMode = ref('month')
let trendChart = null

// 生成年份选项
const years = computed(() => {
  const current = new Date().getFullYear()
  return Array.from({ length: 5 }, (_, i) => current - i)
})

// 生成年级选项
const gradeYears = computed(() => {
  const current = new Date().getFullYear()
  return Array.from({ length: 5 }, (_, i) => current - i)
})

// 学院统计表格数据
const collegeStats = computed(() => {
  if (!data.value.byCollege) return []
  return Object.entries(data.value.byCollege)
    .map(([college, count]) => ({ college, count }))
    .sort((a, b) => b.count - a.count)
})

async function load() {
  const params = { year: year.value }
  if (grade.value) params.grade = grade.value
  if (cContent.value) params.cContent = cContent.value
  if (checkStstus.value) params.checkStstus = checkStstus.value
  data.value = await http.get('/statistics/changes', { params })
}

async function loadFilters() {
  filterOptions.value = await http.get('/statistics/filters')
}

async function loadTrend() {
  const params = { year: trendYear.value, mode: trendMode.value }
  const trendData = await http.get('/statistics/trend', { params })
  await nextTick()
  renderTrendChart(trendData)
}

function renderTrendChart(trendData) {
  if (!trendChartRef.value || !trendData || !trendData.labels) return
  if (!trendChart) {
    trendChart = echarts.init(trendChartRef.value)
  }

  trendChart.clear()

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'cross' }
    },
    legend: {
      data: ['异动数量'],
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
      data: trendData.labels,
      axisLabel: { color: '#666' }
    },
    yAxis: [
      {
        type: 'value',
        name: '次数',
        axisLabel: { color: '#666' }
      }
    ],
    series: [
      {
        name: '异动数量',
        type: 'bar',
        data: trendData.values,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#FF5D20' },
            { offset: 1, color: '#CEEBE5' }
          ])
        },
        barWidth: '40%'
      }
    ]
  }

  trendChart.setOption(option, true)
}

function renderGrowthChart() {
  if (!growthChartRef.value || !growthData.value.labels) return
  if (!growthChart) {
    growthChart = echarts.init(growthChartRef.value)
  }

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'cross' }
    },
    legend: {
      data: ['每月新增', '累计人数'],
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
      data: growthData.value.labels.map(l => l.split('-')[1] + '月'),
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
        name: '每月新增',
        type: 'bar',
        data: Object.values(growthData.value.monthlyNew || {}),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#1BA084' },
            { offset: 1, color: '#CEEBE5' }
          ])
        },
        barWidth: '40%'
      },
      {
        name: '累计人数',
        type: 'line',
        data: Object.values(growthData.value.cumulative || {}),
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

  growthChart.setOption(option)
}

function formatTime(time) {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

function tagType(status) {
  return status === '已通过' ? 'success' : status === '已驳回' ? 'danger' : 'warning'
}

function exportData() {
  if (!data.value.records?.length) return
  const headers = ['学号', '姓名', '学院', '专业', '班级', '异动类型', '原状态', '新状态', '原因', '审核状态', '申请时间']
  const rows = data.value.records.map(r => [
    r.studentNo, r.studentName, r.college, r.major, r.className,
    r.cContent, r.old, r.new_, r.opinion, r.checkStstus, formatTime(r.cTime)
  ])
  const csv = [headers.join(','), ...rows.map(r => r.map(c => `"${c || ''}"`).join(','))].join('\n')
  const blob = new Blob(['﻿' + csv], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `${year.value}年学籍异动统计.csv`
  a.click()
  URL.revokeObjectURL(url)
}

function handleResize() {
  trendChart?.resize()
}

onMounted(() => {
  loadFilters()
  load()
  loadTrend()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
})
</script>

<style scoped>
.card-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}
.stat-card {
  text-align: center;
}
.stat-card p {
  color: #666;
  margin-bottom: 8px;
}
.stat-card strong {
  font-size: 28px;
}
.text-success { color: #67c23a; }
.text-warning { color: #e6a23c; }
.text-danger { color: #f56c6c; }
.type-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}
.type-item {
  display: flex;
  align-items: center;
  gap: 8px;
}
.type-count {
  font-size: 18px;
  font-weight: bold;
}
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.filters {
  display: flex;
  gap: 12px;
}
.panel {
  margin-bottom: 16px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.chart-container {
  height: 300px;
  width: 100%;
}
</style>
