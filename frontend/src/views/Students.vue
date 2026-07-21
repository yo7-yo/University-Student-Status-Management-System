<template>
  <MainLayout>
    <!-- 管理员：统计卡片 -->
    <div v-if="isAdmin" class="card-grid">
      <el-card
        v-for="item in overviewCards"
        :key="item.label"
        class="stat-card"
        :class="{ 'stat-active': activeCard === item.key }"
        shadow="hover"
        :style="{ cursor: item.key === 'all' ? 'default' : 'pointer' }"
        @click="item.key !== 'all' && onCardClick(item.key)"
      >
        <div class="stat-icon" :style="{ backgroundColor: item.color + '20', color: item.color }">
          <el-icon :size="28"><component :is="iconMap[item.label]" /></el-icon>
        </div>
        <div class="stat-info">
          <p>{{ item.label }}</p>
          <strong>{{ item.value }}</strong>
        </div>
      </el-card>
    </div>

    <!-- 教务人员：学院人数 -->
    <el-card v-if="!isAdmin" class="panel">
      <template #header>
        <div class="card-header clickable" @click="toggleCollege">
          <span>学院人数 <el-icon><ArrowDown v-if="!collegeVisible" /><ArrowUp v-else /></el-icon></span>
          <el-select v-model="collegeGrade" @change="loadCollegeDistribution" @click.stop style="width: 120px" size="small" clearable placeholder="全部年级">
            <el-option label="全部" value="" />
            <el-option v-for="g in gradeYears" :key="g" :label="g + '级'" :value="g" />
          </el-select>
        </div>
      </template>
      <div v-show="collegeVisible" ref="collegeChartRef" class="chart-container"></div>
    </el-card>

    <!-- 学生列表 -->
    <el-card v-show="showList === 'student'" class="panel">
      <template #header>
        <div class="toolbar">
          <span>{{ isAdmin ? '学生账号' : '学生信息' }}</span>
          <div>
            <el-button v-if="isAdmin" @click="openImport">批量导入</el-button>
            <el-button v-if="isAdmin" type="primary" @click="openCreate">增加学生</el-button>
          </div>
        </div>
      </template>
      <div class="filters" style="margin-bottom: 12px">
        <el-input v-model="query.keyword" clearable placeholder="搜索任意信息" @keyup.enter="load" style="width: 250px" />
        <el-select v-if="!isAdmin" v-model="query.status" placeholder="学籍状态" @change="load" style="width: 120px">
          <el-option label="全部" value="全部" />
          <el-option label="在籍" value="在籍" />
          <el-option label="休学" value="休学" />
          <el-option label="结业" value="结业" />
        </el-select>
        <el-button @click="load">查询</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </div>
      <el-table :data="activeList" border stripe>
        <el-table-column prop="sId" label="账号" min-width="120" />
        <el-table-column prop="sName" label="姓名" min-width="90" />
        <template v-if="!isAdmin">
          <el-table-column prop="sSex" label="性别" width="70" />
          <el-table-column prop="major.mName" label="专业" />
          <el-table-column prop="classInfo.clName" label="班级" />
          <el-table-column prop="major.belongs" label="学院" />
          <el-table-column prop="state" label="学籍状态" width="100">
            <template #default="scope">
              <el-tag :type="stateType(scope.row.state)">{{ scope.row.state }}</el-tag>
            </template>
          </el-table-column>
        </template>
        <el-table-column label="操作" :width="isAdmin ? 150 : 80" fixed="right">
          <template #default="scope">
            <el-button size="small" :type="isAdmin ? 'default' : 'danger'" @click="openEdit(scope.row)">编辑</el-button>
            <el-button v-if="isAdmin" size="small" type="danger" @click="remove(scope.row.sId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 批量导入对话框 -->
    <el-dialog v-model="importVisible" title="批量导入学生" width="580px" @close="resetImport">
      <el-form label-width="100px">
        <el-form-item label="文件格式">
          <div class="el-upload__tip">
            支持 <strong>.csv</strong>、<strong>.xlsx</strong>、<strong>.xls</strong> 格式的文件<br>
            文件内容格式（共13列）：<strong>学号,姓名,性别,身份证号,专业,班级,出生日期,入学日期,政治面貌,学籍状态,联系电话,家庭住址,宿舍号</strong><br>
            第一行为表头<br>所有列均为必填项
          </div>
        </el-form-item>
        <el-form-item label="示例文件">
          <el-button size="small" @click="downloadStudentSample('xlsx')">下载 Excel 示例</el-button>
          <el-button size="small" @click="downloadStudentSample('csv')">下载 CSV 示例</el-button>
          <span style="color: #e6a23c; font-size: 12px; margin-left: 8px;">⚠ 请删掉示例数据后再导入</span>
        </el-form-item>
        <el-form-item label="选择文件">
          <el-upload
            ref="uploadRef"
            :auto-upload="false"
            :limit="1"
            accept=".csv,.xlsx,.xls"
            :on-change="handleFileChange"
            :on-exceed="handleExceed"
          >
            <template #trigger>
              <el-button type="primary" plain>选择文件</el-button>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <div style="display: flex; justify-content: flex-end;">
          <el-button @click="resetImport">取消</el-button>
          <el-button type="primary" :loading="importing" @click="submitImport">确认导入</el-button>
        </div>
      </template>
      <div v-if="importResult" class="import-result">
        <el-alert
          :title="importResult.successCount === 0 && importResult.failCount > 0 ? `导入失败：共 ${importResult.failCount} 条全部失败` : `导入完成：成功 ${importResult.successCount} 条，失败 ${importResult.failCount} 条`"
          :type="importResult.successCount === 0 && importResult.failCount > 0 ? 'error' : (importResult.failCount > 0 ? 'warning' : 'success')"
          show-icon
        />
        <div v-if="importResult.errors?.length" class="error-list">
          <p v-for="(err, i) in importResult.errors" :key="i">{{ err }}</p>
        </div>
      </div>
    </el-dialog>

    <!-- 编辑/录入对话框 -->
    <el-dialog v-model="visible" :title="isEditing ? '编辑学生信息' : '新增学生'" width="800px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="学号" required>
          <el-input v-model="form.sId" />
          <div class="field-tip">学号首字母必须为 S</div>
        </el-form-item>
        <el-form-item label="姓名" required><el-input v-model="form.sName" /></el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别" required><el-select v-model="form.sSex" placeholder="请选择性别" style="width: 100%"><el-option label="男" value="男" /><el-option label="女" value="女" /></el-select></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="身份证号" required>
              <el-input v-model="form.cardId" />
              <div class="field-tip">必须为 18 位字符</div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系电话" required>
              <el-input v-model="form.pnum" />
              <div class="field-tip">必须为 11 位数字</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="家庭住址" required><el-input v-model="form.addrress" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="专业" required>
              <el-input v-model="form.majorName" placeholder="输入专业名称，可自行新增" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="班级" required>
              <el-input v-model="form.className" placeholder="输入班级名称，可自行新增" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="出生日期" required><el-date-picker v-model="form.bornTime" value-format="YYYY-MM-DD" type="date" style="width: 100%" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入学日期" required><el-date-picker v-model="form.time" value-format="YYYY-MM-DD" type="date" style="width: 100%" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="宿舍号" required>
              <el-input v-model="form.dormId" />
              <div class="field-tip field-tip-danger">请输入以 D 开头的宿舍号</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="政治面貌" required>
              <el-select v-model="form.face" placeholder="请选择政治面貌" style="width: 100%">
                <el-option label="共青团员" value="共青团员" />
                <el-option label="党员" value="党员" />
                <el-option label="群众" value="群众" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="学籍状态" required><el-select v-model="form.state" style="width: 100%"><el-option label="在籍" value="在籍" /><el-option label="休学" value="休学" /><el-option label="结业" value="结业" /></el-select></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible=false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </MainLayout>
</template>

<script setup>
import { computed, onMounted, onUnmounted, reactive, ref, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, UserFilled, Avatar, ArrowDown, ArrowUp } from '@element-plus/icons-vue'
import MainLayout from '../components/MainLayout.vue'
import http from '../api/http'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import * as XLSX from 'xlsx'
import ExcelJS from 'exceljs'

const router = useRouter()
const list = ref([])
const majors = ref([])
const classes = ref([])
const userList = ref([])
const visible = ref(false)
const query = reactive({ keyword: '', status: '全部' })
const showList = ref('student')
const activeCard = ref('student')

const iconMap = {
  '用户总数': UserFilled,
  '学生总数': User,
  '教务人员总数': UserFilled,
  '管理员总数': Avatar
}

import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const isAdmin = computed(() => auth.user?.theRole?.rId === 'R001')
const allowedStudentStates = ['在籍', '休学', '结业']

function isVisibleStudent(student) {
  const state = (student?.state || '').trim()
  return state !== '毕业' && state !== '退学'
}

// 过滤掉毕业和退学学生（毕业→毕业归档，退学→退学归档）
const activeList = computed(() => list.value.filter(isVisibleStudent))

const teacherList = computed(() => userList.value.filter(u => u.theRole?.rId === 'R002'))
const adminList = computed(() => userList.value.filter(u => u.theRole?.rId === 'R001'))

const overviewCards = computed(() => [
  { label: '用户总数', value: activeList.value.length + teacherList.value.length + adminList.value.length, icon: '用户总数', color: '#144d4b', key: 'all' },
  { label: '学生总数', value: activeList.value.length, icon: '学生总数', color: '#409EFF', key: 'student' },
  { label: '教务人员总数', value: teacherList.value.length, icon: '教务人员总数', color: '#E6A23C', key: 'teacher' },
  { label: '管理员总数', value: adminList.value.length, icon: '管理员总数', color: '#FF5D20', key: 'admin' }
])

// 图表相关
const collegeChartRef = ref(null)
const collegeGrade = ref('')
const collegeVisible = ref(false)
let collegeChart = null

const gradeYears = computed(() => {
  const current = new Date().getFullYear()
  return Array.from({ length: 5 }, (_, i) => current - i)
})

async function loadCollegeDistribution() {
  const params = {}
  if (collegeGrade.value) params.grade = collegeGrade.value
  const overview = await http.get('/homepage/overview', { params })
  await nextTick()
  renderCollegeChart(overview.collegeDistribution || {})
}

function renderCollegeChart(collegeDistribution) {
  if (!collegeChartRef.value) return
  if (!collegeChart) {
    collegeChart = echarts.init(collegeChartRef.value)
  }

  const entries = Object.entries(collegeDistribution)
    .sort((a, b) => b[1] - a[1])
    .slice(0, 10)

  const option = {
    tooltip: { trigger: 'axis' },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'value'
    },
    yAxis: {
      type: 'category',
      data: entries.map(e => e[0]).reverse(),
      axisLabel: {
        width: 80,
        overflow: 'truncate'
      }
    },
    series: [{
      type: 'bar',
      data: entries.map(e => e[1]).reverse(),
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#1BA084' },
          { offset: 1, color: '#CEEBE5' }
        ])
      },
      barWidth: '60%'
    }]
  }

  collegeChart.setOption(option)
}

function stateType(state) {
  if (state === '在籍') return 'success'
  if (state === '休学') return 'warning'
  if (state === '退学') return 'danger'
  if (state === '结业') return 'warning'
  if (state === '毕业') return 'primary'
  return 'info'
}

function handleResize() {
  collegeChart?.resize()
}

function toggleCollege() {
  collegeVisible.value = !collegeVisible.value
  if (collegeVisible.value) {
    setTimeout(() => collegeChart?.resize(), 300)
  }
}

// 批量导入相关
const importVisible = ref(false)
const importFile = ref(null)
const importing = ref(false)
const importResult = ref(null)
const uploadRef = ref(null)

const emptyForm = () => ({ sId: '', sName: '', sSex: '', cardId: '', pnum: '', addrress: '', majorName: '', className: '', bornTime: '', time: '2026-09-01', dormId: '', face: '', state: '在籍' })
const form = reactive(emptyForm())
const isEditing = ref(false)

async function load() {
  const [studentList, userListData] = await Promise.all([
    http.get('/students', { params: query }),
    http.get('/users')
  ])
  list.value = (studentList || []).filter(isVisibleStudent)
  userList.value = userListData
}

async function loadMajors() {
  majors.value = await http.get('/majors')
}

async function loadClasses() {
  classes.value = await http.get('/classes')
}

function onCardClick(key) {
  activeCard.value = key
  if (key === 'teacher') {
    router.push('/users/teacher')
  } else if (key === 'admin') {
    router.push('/users/admin')
  }
}

function resetForm(data = emptyForm()) {
  Object.keys(form).forEach(k => delete form[k])
  Object.assign(form, JSON.parse(JSON.stringify(data)))
}

function resetSearch() {
  query.keyword = ''
  query.status = '全部'
  load()
}

function openCreate() { resetForm(); isEditing.value = false; visible.value = true }
function openEdit(row) {
  resetForm({
    ...row,
    majorName: row.major?.mName || '',
    className: row.classInfo?.clName || ''
  })
  isEditing.value = true
  visible.value = true
}

async function save() {
  // 验证必填字段
  if (!form.sId || !form.sName || !form.sSex || !form.cardId ||
      !form.pnum || !form.addrress || !form.majorName || !form.className ||
      !form.bornTime || !form.time || !form.face || !form.state) {
    ElMessage.warning('请填写所有必填项')
    return
  }
  if (!/^S/.test(form.sId)) {
    ElMessage.warning('学号首字母必须为 S')
    return
  }
  if (!/^\d{11}$/.test(form.pnum)) {
    ElMessage.warning('联系电话必须为 11 位数字')
    return
  }
  const cardId = (form.cardId || '').trim()
  if (cardId.length !== 18) {
    ElMessage.warning('身份证号必须为 18 位字符')
    return
  }
  if (!allowedStudentStates.includes(form.state)) {
    ElMessage.warning('学籍状态只能选择“在籍”“休学”“结业”')
    return
  }
  const data = { ...form, cardId }
  if (form.majorName) data.major = { mName: form.majorName }
  if (form.className) data.classInfo = { clName: form.className, major: { mName: form.majorName } }
  delete data.majorName
  delete data.className
  if (isEditing.value) await http.put(`/students/${form.sId}`, data)
  else await http.post('/students', data)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(id) {
  try {
    await ElMessageBox.confirm('确定删除该学生吗？此操作不可恢复。', '确认删除', { type: 'warning' })
    await http.delete(`/students/${id}`)
    ElMessage.success('删除成功')
    load()
  } catch {
    // 用户取消
  }
}

function openImport() {
  importVisible.value = true
  importFile.value = null
  importResult.value = null
}

function resetImport() {
  importVisible.value = false
  importFile.value = null
  importResult.value = null
  uploadRef.value?.clearFiles()
}

function handleFileChange(file) {
  importFile.value = file.raw
  importResult.value = null
}

function handleExceed() {
  ElMessage.warning('只能上传一个文件，请先移除已选文件')
}

function downloadStudentSample(type) {
  const headers = ['学号', '姓名', '性别', '身份证号', '专业', '班级', '出生日期', '入学日期', '政治面貌', '学籍状态', '联系电话', '家庭住址', '宿舍号']
  const sampleRow = ['S20230001', '张三', '男', '110101200001011234', '计算机科学与技术', '计科2301', '2000-01-01', '2023-09-01', '共青团员', '在籍', '13800138000', '北京市海淀区', 'D01001']
  if (type === 'csv') {
    const csvContent = [headers.join(','), sampleRow.join(',')].join('\n')
    const BOM = '﻿'
    const blob = new Blob([BOM + csvContent], { type: 'text/csv;charset=utf-8;' })
    const link = document.createElement('a')
    link.href = URL.createObjectURL(blob)
    link.download = '学生批量导入示例.csv'
    link.click()
    URL.revokeObjectURL(link.href)
  } else {
    const workbook = new ExcelJS.Workbook()
    const ws = workbook.addWorksheet('Sheet1')
    ws.addRow(headers)
    const dataRow = ws.addRow(sampleRow)
    dataRow.eachCell(cell => {
      cell.font = { color: { argb: 'FFFF0000' } }
    })
    workbook.xlsx.writeBuffer().then(buffer => {
      const blob = new Blob([buffer], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
      const link = document.createElement('a')
      link.href = URL.createObjectURL(blob)
      link.download = '学生批量导入示例.xlsx'
      link.click()
      URL.revokeObjectURL(link.href)
    })
  }
}

async function submitImport() {
  if (!importFile.value) { ElMessage.warning('请选择文件'); return }
  importing.value = true
  const formData = new FormData()
  formData.append('file', importFile.value)
  try {
    const result = await http.post('/students/import', formData)
    importResult.value = result
    if (result.successCount === 0 && result.failCount > 0) {
      ElMessage.error(`导入失败：共 ${result.failCount} 条全部失败`)
    } else {
      ElMessage.success(`导入完成：成功 ${result.successCount} 条`)
    }
    load()
  } catch (e) {
    ElMessage.error('导入失败：' + (e.message || '未知错误'))
  } finally {
    importing.value = false
  }
}

onMounted(() => {
  load()
  loadMajors()
  loadClasses()
  if (!isAdmin.value) {
    loadCollegeDistribution()
    window.addEventListener('resize', handleResize)
  }
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  collegeChart?.dispose()
})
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
.card-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}
.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s;
}
.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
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
.stat-active {
  background: #188b76 !important;
  color: #fff !important;
  transform: translateY(-4px);
  box-shadow: 0 6px 20px rgba(24,139,118,0.35);
}
.stat-active .stat-info p,
.stat-active .stat-info strong {
  color: #fff !important;
}
.stat-active .stat-icon {
  background-color: rgba(255,255,255,0.2) !important;
  color: #fff !important;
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
.clickable {
  cursor: pointer;
  user-select: none;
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
  max-height: 200px;
  overflow-y: auto;
}
.field-tip {
  color: #ef4444;
  font-size: 11px;
  margin-top: 1px;
}
.field-tip-danger {
  color: #ef4444;
}
.error-list p {
  margin: 4px 0;
}
</style>
