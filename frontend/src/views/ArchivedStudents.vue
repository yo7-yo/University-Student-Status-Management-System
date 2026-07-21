<template>
  <MainLayout>
    <el-card class="panel">
      <template #header>
        <div class="toolbar">
          <span>归档学生管理</span>
          <el-dropdown @command="exportData">
            <el-button type="success">导出 <el-icon><ArrowDown /></el-icon></el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="csv">导出 CSV</el-dropdown-item>
                <el-dropdown-item command="xlsx">导出 Excel</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </template>
      <div class="filters" style="margin-bottom: 12px">
        <el-input v-model="searchQuery" clearable placeholder="搜索任意信息" @keyup.enter="applySearch" @clear="clearSearch" style="width: 250px" />
        <el-button @click="applySearch">查询</el-button>
        <el-button @click="clearSearch">重置</el-button>
      </div>
      <el-table :data="filteredList" border stripe empty-text="暂无归档学生">
        <el-table-column prop="sId" label="学号" min-width="100" />
        <el-table-column prop="sName" label="姓名" min-width="80" />
        <el-table-column prop="major.belongs" label="学院" min-width="120" />
        <el-table-column prop="major.mName" label="专业" min-width="120" />
        <el-table-column prop="classInfo.clName" label="班级" min-width="100" />
        <el-table-column prop="state" label="学籍状态" min-width="90" />
        <el-table-column label="宿舍号" min-width="100">
          <template #default="scope">{{ scope.row.dormId || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" @click="openDetail(scope.row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="学生详情" width="600px">
      <div v-if="currentRecord" class="detail-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="学号">{{ currentRecord.sId }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ currentRecord.sName }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ currentRecord.sSex || '-' }}</el-descriptions-item>
          <el-descriptions-item label="年级">{{ getGrade(currentRecord.time) }}</el-descriptions-item>
          <el-descriptions-item label="学院">{{ currentRecord.major?.belongs || '-' }}</el-descriptions-item>
          <el-descriptions-item label="专业">{{ currentRecord.major?.mName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="班级">{{ currentRecord.classInfo?.clName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="学籍状态">{{ currentRecord.state || '-' }}</el-descriptions-item>
          <el-descriptions-item label="身份证号">{{ currentRecord.cardId || '-' }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ currentRecord.pnum || '-' }}</el-descriptions-item>
          <el-descriptions-item label="家庭住址" :span="2">{{ currentRecord.addrress || '-' }}</el-descriptions-item>
          <el-descriptions-item label="政治面貌">{{ currentRecord.face || '-' }}</el-descriptions-item>
          <el-descriptions-item label="宿舍号">{{ currentRecord.dormId || '-' }}</el-descriptions-item>
          <el-descriptions-item label="入学日期">{{ formatDate(currentRecord.time) }}</el-descriptions-item>
          <el-descriptions-item label="出生日期">{{ formatDate(currentRecord.bornTime) }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="detailVisible=false">关闭</el-button>
      </template>
    </el-dialog>
  </MainLayout>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ArrowDown } from '@element-plus/icons-vue'
import MainLayout from '../components/MainLayout.vue'
import http from '../api/http'
import * as XLSX from 'xlsx'

const list = ref([])
const searchQuery = ref('')
const appliedSearch = ref('')
const detailVisible = ref(false)
const currentRecord = ref(null)

const filteredList = computed(() => {
  if (!appliedSearch.value) return list.value
  const q = appliedSearch.value.toLowerCase()
  return list.value.filter(student =>
    (student.sId && student.sId.toLowerCase().includes(q)) ||
    (student.sName && student.sName.toLowerCase().includes(q)) ||
    (student.major?.belongs && student.major.belongs.toLowerCase().includes(q)) ||
    (student.major?.mName && student.major.mName.toLowerCase().includes(q)) ||
    (student.classInfo?.clName && student.classInfo.clName.toLowerCase().includes(q)) ||
    (student.state && student.state.toLowerCase().includes(q))
  )
})

function applySearch() {
  appliedSearch.value = searchQuery.value
}

function clearSearch() {
  searchQuery.value = ''
  appliedSearch.value = ''
}

async function load() {
  const students = await http.get('/students')
  list.value = students.filter(student => ['毕业', '退学'].includes(student.state))
}

function openDetail(record) {
  currentRecord.value = record
  detailVisible.value = true
}

function getGrade(time) {
  if (!time) return '-'
  const year = new Date(time).getFullYear()
  return year + '级'
}

function formatDate(date) {
  if (!date) return '-'
  return new Date(date).toLocaleDateString('zh-CN')
}

function getExportData() {
  const headers = ['学号', '姓名', '学院', '专业', '班级', '学籍状态', '宿舍号']
  const rows = filteredList.value.map(student => [
    student.sId || '',
    student.sName || '',
    student.major?.belongs || '',
    student.major?.mName || '',
    student.classInfo?.clName || '',
    student.state || '',
    student.dormId || ''
  ])
  return { headers, rows }
}

function exportData(format) {
  if (!filteredList.value.length) return
  const { headers, rows } = getExportData()

  if (format === 'csv') {
    const csv = [headers.join(','), ...rows.map(r => r.map(c => `"${c}"`).join(','))].join('\n')
    const blob = new Blob(['﻿' + csv], { type: 'text/csv;charset=utf-8' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = '归档学生.csv'
    a.click()
    URL.revokeObjectURL(url)
  } else if (format === 'xlsx') {
    const data = [headers, ...rows]
    const ws = XLSX.utils.aoa_to_sheet(data)
    // 设置列宽
    ws['!cols'] = [
      { wch: 12 }, { wch: 10 }, { wch: 16 }, { wch: 16 },
      { wch: 14 }, { wch: 10 }, { wch: 12 }, { wch: 20 }, { wch: 14 }
    ]
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, '归档学生')
    XLSX.writeFile(wb, '归档学生.xlsx')
  }
}

onMounted(load)
</script>

<style scoped>
.panel {
  margin-bottom: 16px;
}
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
