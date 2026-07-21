<template>
  <MainLayout>
    <!-- 统计卡片 -->
    <div class="card-grid">
      <el-card
        v-for="item in overviewCards"
        :key="item.label"
        class="stat-card"
        :class="{ 'stat-active': activeTab === item.key }"
        shadow="hover"
        :style="{ cursor: item.key === 'all' ? 'default' : 'pointer' }"
        @click="item.key !== 'all' && onTabClick(item.key)"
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

    <!-- 教务人员账号 -->
    <el-card v-show="activeTab === 'teacher'" class="panel">
      <template #header>
        <div class="toolbar">
          <span>教务人员账号</span>
          <div>
            <el-button @click="openImport('R002')">批量导入</el-button>
            <el-button type="primary" @click="openCreate('TEACHER')">新增教务人员</el-button>
          </div>
        </div>
      </template>
      <div class="filters" style="margin-bottom: 12px">
        <el-input v-model="teacherQuery" clearable placeholder="搜索任意信息" style="width: 250px" />
        <el-button @click="teacherQuery = ''">重置</el-button>
      </div>
      <el-table :data="filteredTeacherList" border stripe empty-text="暂无教务人员账号">
        <el-table-column prop="wId" label="账号" min-width="120" />
        <el-table-column prop="wName" label="姓名" min-width="100" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="openEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="remove(scope.row.wId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 管理员账号 -->
    <el-card v-show="activeTab === 'admin'" class="panel">
      <template #header>
        <div class="toolbar">
          <span>管理员账号</span>
          <div>
            <el-button type="primary" @click="openCreate('ADMIN')">新增管理员</el-button>
          </div>
        </div>
      </template>
      <div class="filters" style="margin-bottom: 12px">
        <el-input v-model="adminQuery" clearable placeholder="搜索任意信息" style="width: 250px" />
        <el-button @click="adminQuery = ''">重置</el-button>
      </div>
      <el-table :data="filteredAdminList" border stripe empty-text="暂无管理员账号">
        <el-table-column prop="wId" label="账号" min-width="120" />
        <el-table-column prop="wName" label="姓名" min-width="100" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="openEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="remove(scope.row.wId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 批量导入对话框 -->
    <el-dialog v-model="importVisible" title="批量导入用户" width="580px" @close="resetImport">
      <el-form label-width="100px">
        <el-form-item label="文件格式">
          <div class="el-upload__tip">
            支持 <strong>.csv</strong>、<strong>.xlsx</strong>、<strong>.xls</strong> 格式的文件<br>
            文件内容格式：<strong>工号,姓名</strong><br>
            第一行为表头<br>
            必填项：工号、姓名
          </div>
        </el-form-item>
        <el-form-item label="示例文件">
          <el-button size="small" @click="downloadUserSample('xlsx')">下载 Excel 示例</el-button>
          <el-button size="small" @click="downloadUserSample('csv')">下载 CSV 示例</el-button>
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

    <!-- 新增/编辑用户对话框 -->
    <el-dialog v-model="visible" :title="dialogTitle" :width="isEditingStudent ? '760px' : '500px'">
      <el-form :model="form" label-width="100px">
        <!-- 学生编辑：显示完整基本信息 -->
        <template v-if="isEditingStudent">
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="学号"><el-input v-model="form.sId" /></el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="姓名"><el-input v-model="form.sName" /></el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="性别">
                <el-select v-model="form.sSex" style="width:100%">
                  <el-option label="男" value="男" />
                  <el-option label="女" value="女" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="专业"><el-input v-model="form.majorName" /></el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="班级"><el-input v-model="form.className" /></el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="学籍状态">
                <el-select v-model="form.state" style="width:100%">
                  <el-option label="在籍" value="在籍" />
                  <el-option label="休学" value="休学" />
                  <el-option label="退学" value="退学" />
                  <el-option label="结业" value="结业" />
                  <el-option label="毕业" value="毕业" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="入学日期"><el-input v-model="form.time" /></el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="出生日期"><el-input v-model="form.bornTime" /></el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="政治面貌"><el-input v-model="form.face" /></el-form-item>
            </el-col>
          </el-row>
        </template>
        <!-- 教务/管理员编辑：显示工号、姓名和角色 -->
        <template v-else>
          <el-form-item label="角色">
            <el-input :model-value="form.theRole?.rId === 'R001' ? '管理员' : '教务人员'" disabled />
          </el-form-item>
          <el-form-item label="工号">
            <el-input v-model="form.wId" :disabled="!!form._editing" />
            <div class="field-tip">{{ form._roleHint || '' }}</div>
          </el-form-item>
          <el-form-item label="姓名">
            <el-input v-model="form.wName" />
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="visible=false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </MainLayout>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, UserFilled } from '@element-plus/icons-vue'
import MainLayout from '../components/MainLayout.vue'
import http from '../api/http'
import * as XLSX from 'xlsx'
import ExcelJS from 'exceljs'

const route = useRoute()
const router = useRouter()
const list = ref([])
const students = ref([])
const visible = ref(false)
const activeTab = ref('student')
const empty = () => ({ wId: '', wName: '', _editing: false })
const form = reactive(empty())

const iconMap = { '用户总数': UserFilled, '学生总数': User, '教务人员总数': UserFilled, '管理员总数': UserFilled }

// 排除毕业和退学学生（归档管理中查看）
const activeStudents = computed(() => students.value.filter(s => s.state !== '毕业' && s.state !== '退学'))

const overviewCards = computed(() => [
  { label: '用户总数', value: activeStudents.value.length + teacherList.value.length + adminList.value.length, color: '#144d4b', key: 'all' },
  { label: '学生总数', value: activeStudents.value.length, color: '#409EFF', key: 'student' },
  { label: '教务人员总数', value: teacherList.value.length, color: '#E6A23C', key: 'teacher' },
  { label: '管理员总数', value: adminList.value.length, color: '#FF5D20', key: 'admin' }
])

const teacherList = computed(() => list.value.filter(u => u.theRole?.rId === 'R002'))
const adminList = computed(() => list.value.filter(u => u.theRole?.rId === 'R001'))

// 搜索相关
const teacherQuery = ref('')
const adminQuery = ref('')

const filteredTeacherList = computed(() => {
  if (!teacherQuery.value) return teacherList.value
  const q = teacherQuery.value.toLowerCase()
  return teacherList.value.filter(u =>
    (u.wId && u.wId.toLowerCase().includes(q)) ||
    (u.wName && u.wName.toLowerCase().includes(q))
  )
})

const filteredAdminList = computed(() => {
  if (!adminQuery.value) return adminList.value
  const q = adminQuery.value.toLowerCase()
  return adminList.value.filter(u =>
    (u.wId && u.wId.toLowerCase().includes(q)) ||
    (u.wName && u.wName.toLowerCase().includes(q))
  )
})

// 学生表格合并 stu 表数据
const studentTableList = computed(() => {
  return students.value.map(s => ({
    ...s,
    wAccount: list.value.find(u => u.wName === s.sName)
  }))
})

const isEditingStudent = computed(() => form._studentRole === 'R003')

const dialogTitle = computed(() => {
  if (form._editing) return isEditingStudent.value ? '编辑学生信息' : '编辑用户'
  return '新增用户'
})

async function load() {
  list.value = await http.get('/users')
  students.value = await http.get('/students')
}

function onTabClick(key) {
  if (key === 'all') return
  if (key === 'student') {
    router.push('/students')
    return
  }
  activeTab.value = key
  router.push(`/users/${key}`)
}

function reset(data = empty()) {
  Object.keys(form).forEach(k => delete form[k])
  Object.assign(form, JSON.parse(JSON.stringify(data)))
}

function openCreate(role) {
  reset()
  if (role === 'TEACHER') {
    form.theRole = { rId: 'R002' }
    form.wId = 'W'
    form._roleHint = '教务人员工号必须以 W 开头'
  } else if (role === 'ADMIN') {
    form.theRole = { rId: 'R001' }
    form.wId = 'A'
    form._roleHint = '管理员工号必须以 A 开头'
  }
  visible.value = true
}

function openEdit(row) {
  // 如果是学生，查找对应的 stu 记录
  if (row.theRole?.rId === 'R003' || row.wId?.startsWith('S')) {
    const stu = students.value.find(s => s.sName === (row.wName || row.realName || ''))
    if (stu) {
      reset({
        ...row,
        sId: stu.sId,
        sName: stu.sName,
        sSex: stu.sSex,
        majorName: stu.major?.mName || '',
        className: stu.classInfo?.clName || '',
        state: stu.state || '在籍',
        time: stu.time || '',
        bornTime: stu.bornTime || '',
        face: stu.face || '',
        _studentRole: 'R003',
        _stuId: stu.sId
      })
    } else {
      reset(row)
      form._studentRole = 'R003'
    }
  } else {
    reset(row)
  }
  form._editing = true
  visible.value = true
}

async function save() {
  if (!form.wId || !form.wName) {
    ElMessage.warning('请填写所有必填项')
    return
  }
  // 前端校验工号前缀
  if (!form._editing) {
    if (form.theRole?.rId === 'R001' && !form.wId.startsWith('A')) {
      ElMessage.error('管理员工号必须以 A 开头')
      return
    }
    if (form.theRole?.rId === 'R002' && !form.wId.startsWith('W')) {
      ElMessage.error('教务人员工号必须以 W 开头')
      return
    }
  }
  const payload = { wId: form.wId, wName: form.wName }
  if (form.theRole) {
    payload.theRole = form.theRole
  }
  try {
    if (form._editing) {
      await http.put(`/users/${form.wId}`, payload)
      ElMessage.success('修改成功')
    } else {
      await http.post('/users', payload)
      ElMessage.success('创建成功')
    }
    visible.value = false
    load()
  } catch (e) {
    // 错误已在 http 拦截器中处理，这里不需要额外操作
  }
}

async function remove(id) {
  if (!id) return
  await ElMessageBox.confirm('确定彻底删除该用户吗？删除后无法恢复。', '提示')
  await http.delete(`/users/${id}`)
  ElMessage.success('删除成功')
  load()
}

const importVisible = ref(false)
const importRole = ref('')
const importFile = ref(null)
const importing = ref(false)
const importResult = ref(null)
const uploadRef = ref(null)

function openImport(role) {
  importRole.value = role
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

function downloadUserSample(type) {
  const headers = ['工号', '姓名']
  const sampleRow = ['W0001', '李老师']
  if (type === 'csv') {
    const csvContent = [headers.join(','), sampleRow.join(',')].join('\n')
    const BOM = '﻿'
    const blob = new Blob([BOM + csvContent], { type: 'text/csv;charset=utf-8;' })
    const link = document.createElement('a')
    link.href = URL.createObjectURL(blob)
    link.download = '用户批量导入示例.csv'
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
      link.download = '用户批量导入示例.xlsx'
      link.click()
      URL.revokeObjectURL(link.href)
    })
  }
}

async function submitImport() {
  if (!importFile.value) { ElMessage.warning('请选择CSV文件'); return }
  importing.value = true
  const formData = new FormData()
  formData.append('file', importFile.value)
  formData.append('role', importRole.value)
  try {
    const result = await http.post('/users/import', formData)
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

const tabMap = { student: 'student', teacher: 'teacher', admin: 'admin' }
function syncTabFromRoute() {
  const seg = route.path.split('/').pop()
  activeTab.value = tabMap[seg] || 'student'
}

onMounted(() => {
  load()
  syncTabFromRoute()
})

watch(() => route.path, () => {
  syncTabFromRoute()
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
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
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
.import-result {
  margin-top: 16px;
  margin-left: 100px;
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
.error-list p {
  margin: 4px 0;
}
.field-tip {
  color: #ef4444;
  font-size: 11px;
  margin-top: 1px;
}
</style>