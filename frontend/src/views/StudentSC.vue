<template>
  <MainLayout>
    <el-card class="panel">
      <template #header>我的选课记录</template>

      <!-- 统计信息 -->
      <div class="stats-row">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-statistic title="已选课程数" :value="stats.totalCourses" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="必修已修学分" :value="stats.requiredCredits" :precision="1" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="必修目标学分" :value="targetRequiredCredits" />
          </el-col>
        </el-row>
        <el-row :gutter="20" style="margin-top: 16px;">
          <el-col :span="6" :offset="6">
            <el-statistic title="选修已修学分" :value="stats.electiveCredits" :precision="1" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="选修目标学分" :value="targetElectiveCredits" />
          </el-col>
        </el-row>
      </div>

      <!-- 筛选条件 -->
      <div class="filters">
        <el-select v-model="query.year" placeholder="学年" clearable @change="load">
          <el-option v-for="y in yearOptions" :key="y" :label="y" :value="y" />
        </el-select>
        <el-select v-model="query.term" placeholder="学期" clearable @change="load">
          <el-option label="第一学期" value="1" />
          <el-option label="第二学期" value="2" />
        </el-select>
        <el-select v-model="query.cType" placeholder="课程类型" clearable @change="load">
          <el-option label="必修" value="必修" />
          <el-option label="选修" value="选修" />
        </el-select>
      </div>

      <!-- 选课记录表格 -->
      <el-table :data="filteredRecords" border stripe empty-text="暂无选课记录" style="width: 100%">
        <el-table-column prop="course.cId" label="课程编号" min-width="110" />
        <el-table-column prop="course.cName" label="课程名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="course.credit" label="学分" width="80" align="center" />
        <el-table-column prop="course.cType" label="课程类型" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.course?.cType === '必修' ? 'primary' : 'success'" size="small">
              {{ scope.row.course?.cType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="year" label="学年" min-width="120" />
        <el-table-column prop="term" label="学期" width="100" align="center">
          <template #default="scope">
            {{ scope.row.term === '1' ? '第一学期' : '第二学期' }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </MainLayout>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import MainLayout from '../components/MainLayout.vue'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const student = ref(null)
const records = ref([])

// 目标学分（本科四年一般要求）
const targetCredits = 160
const targetRequiredCredits = 120  // 必修学分目标
const targetElectiveCredits = 40   // 选修学分目标

const query = reactive({ year: '', term: '', cType: '' })

// 学年选项
const yearOptions = computed(() => {
  const years = [...new Set(records.value.map(r => r.year))].filter(Boolean)
  return years.sort().reverse()
})

// 筛选后的记录
const filteredRecords = computed(() => {
  return records.value.filter(r => {
    if (query.year && r.year !== query.year) return false
    if (query.term && r.term !== query.term) return false
    if (query.cType && r.course?.cType !== query.cType) return false
    return true
  })
})

// 统计信息
const stats = computed(() => {
  const totalCourses = records.value.length
  const totalCredits = records.value.reduce((sum, r) => sum + (r.course?.credit || 0), 0)
  const requiredCredits = records.value
    .filter(r => r.course?.cType === '必修')
    .reduce((sum, r) => sum + (r.course?.credit || 0), 0)
  const electiveCredits = records.value
    .filter(r => r.course?.cType === '选修')
    .reduce((sum, r) => sum + (r.course?.credit || 0), 0)
  return { totalCourses, totalCredits, requiredCredits, electiveCredits }
})

async function loadStudent() {
  if (!auth.user?.wId) return
  student.value = await http.get(`/students/profile/${auth.user.wId}`)
}

async function loadRecords() {
  if (!student.value) return
  const allSC = await http.get('/sc')
  records.value = allSC.filter(sc => sc.sId === student.value.sId)
}

async function load() {
  await loadStudent()
  await loadRecords()
}

onMounted(async () => {
  await load()
})
</script>

<style scoped>
.panel {
  margin-bottom: 16px;
}
.stats-row {
  margin-bottom: 20px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}
.stats-row :deep(.el-statistic__head) {
  font-size: 16px;
}
.stats-row :deep(.el-statistic__content) {
  font-size: 28px;
}
.filters {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}
</style>
