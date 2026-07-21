<template>
  <MainLayout>
    <!-- 毕业管理卡片 -->
    <el-card class="panel">
      <template #header>
        <div class="card-header">
          <span><el-icon><Stamp /></el-icon> 毕业管理</span>
        </div>
      </template>
      <div class="graduate-stats">
        <div class="graduate-item">
          <span class="label">论文已通过</span>
          <span class="value primary">{{ thesisPassedCount }}</span>
        </div>
        <div class="graduate-item">
          <span class="label">全部已通过</span>
          <span class="value success">{{ allPassedCount }}</span>
        </div>
        <div class="graduate-item">
          <span class="label">未通过</span>
          <span class="value danger">{{ notPassedCount }}</span>
        </div>
      </div>
    </el-card>

    <el-card class="panel">
      <template #header>
        <div class="toolbar">
          <span>毕业管理</span>
          <div style="display: flex; gap: 8px;">
            <el-button type="success" @click="openBatchImport">批量导入</el-button>
            <el-button type="primary" @click="openCreate">添加毕业记录</el-button>
          </div>
        </div>
      </template>
      <div class="filters" style="margin-bottom: 12px">
        <el-input v-model="searchQuery" clearable placeholder="搜索任意信息" @keyup.enter="applySearch" @clear="clearSearch" style="width: 250px" />
        <el-button @click="applySearch">查询</el-button>
        <el-button @click="clearSearch">重置</el-button>
      </div>

      <el-tabs v-model="activeTab">
        <!-- 未审核 -->
        <el-tab-pane label="未审核" name="pending">
          <el-table :data="pendingList" border stripe empty-text="无待审核记录">
            <el-table-column prop="gradId" label="毕业编号" min-width="100" />
            <el-table-column prop="student.sId" label="学号" min-width="100" />
            <el-table-column prop="student.sName" label="姓名" min-width="80" />
            <el-table-column label="毕业日期" min-width="110">
              <template #default="scope">{{ formatDate(scope.row.gradDate) }}</template>
            </el-table-column>
            <el-table-column label="毕业结论" min-width="80">
              <template #default="scope">{{ scope.row.conclusion || '无' }}</template>
            </el-table-column>
            <el-table-column label="论文审核" min-width="80">
              <template #default="scope">
                <el-tag :type="statusType(scope.row.thesisStatus)" size="small">{{ statusText(scope.row.thesisStatus) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="其他审核" min-width="80">
              <template #default="scope">
                <el-tag :type="statusType(scope.row.checkStatus)" size="small">{{ statusText(scope.row.checkStatus) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="scope">
                <el-button size="small" type="primary" @click="openReview(scope.row)">审核</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 已审核 -->
        <el-tab-pane label="已审核" name="reviewed">
          <el-table :data="reviewedList" border stripe empty-text="无已审核记录">
            <el-table-column prop="gradId" label="毕业编号" min-width="100" />
            <el-table-column prop="student.sId" label="学号" min-width="100" />
            <el-table-column prop="student.sName" label="姓名" min-width="80" />
            <el-table-column label="毕业日期" min-width="110">
              <template #default="scope">{{ formatDate(scope.row.gradDate) }}</template>
            </el-table-column>
            <el-table-column prop="conclusion" label="毕业结论" min-width="80" />
            <el-table-column label="毕业证编号" min-width="130">
              <template #default="scope">{{ scope.row.checkStatus === '已通过' ? scope.row.diplomaNo : '-' }}</template>
            </el-table-column>
            <el-table-column label="论文审核" min-width="80">
              <template #default="scope">
                <el-tag :type="statusType(scope.row.thesisStatus)" size="small">{{ statusText(scope.row.thesisStatus) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="其他审核" min-width="80">
              <template #default="scope">
                <el-tag :type="statusType(scope.row.checkStatus)" size="small">{{ statusText(scope.row.checkStatus) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="审核人" min-width="80">
              <template #default="scope">{{ scope.row.worker?.wName || '-' }}</template>
            </el-table-column>
            <el-table-column label="总体状态" min-width="80">
              <template #default="scope">
                <el-tag :type="conclusionType(scope.row.conclusion)">{{ scope.row.conclusion || '待审核' }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 审核对话框 -->
    <el-dialog v-model="reviewVisible" title="毕业审核" width="500px">
      <div v-if="currentRecord" class="detail-content">
        <div class="detail-item">
          <span class="detail-label">学号：</span>
          <span>{{ currentRecord.student?.sId }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">姓名：</span>
          <span>{{ currentRecord.student?.sName }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">性别：</span>
          <span>{{ currentRecord.student?.sSex || '-' }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">年级：</span>
          <span>{{ getGrade(currentRecord.student?.time) }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">学院：</span>
          <span>{{ currentRecord.student?.major?.belongs || '-' }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">专业：</span>
          <span>{{ currentRecord.student?.major?.mName || '-' }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">班级：</span>
          <span>{{ currentRecord.student?.classInfo?.clName || '-' }}</span>
        </div>
        <el-divider />
        <div class="detail-item">
          <span class="detail-label">论文审核状态：</span>
          <el-tag :type="statusType(currentRecord.thesisStatus)">{{ statusText(currentRecord.thesisStatus) }}</el-tag>
        </div>
        <div v-if="currentRecord.thesisStatus === '待审核'" style="margin: 16px 0;">
          <el-button type="success" @click="reviewThesis(currentRecord.gradId, '已通过')">通过</el-button>
          <el-button type="danger" @click="reviewThesis(currentRecord.gradId, '已驳回')">未通过</el-button>
        </div>
        <template v-if="currentRecord.thesisStatus === '已通过'">
          <el-divider />
          <div class="detail-item">
            <span class="detail-label">是否修满学分：</span>
            <span>{{ studentCredits >= 160 ? '是' : '否' }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">处分情况：</span>
            <span>{{ punishmentList.length > 0 ? punishmentList.join('、') : '无' }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">异动情况：</span>
            <span>{{ pendingChangeCount > 0 ? '有' + pendingChangeCount + '条待审核异动' : '无待审核异动' }}</span>
          </div>
          <div style="margin-top: 16px;">
            <el-button type="success" @click="reviewOther(currentRecord.gradId, '已通过')">通过</el-button>
            <el-button type="danger" @click="reviewOther(currentRecord.gradId, '已驳回')">未通过</el-button>
          </div>
        </template>
      </div>
      <template #footer>
        <el-button @click="reviewVisible=false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="visible" title="添加毕业记录" width="500px">
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="学生" prop="studentId">
          <el-select v-model="form.studentId" filterable placeholder="选择学生">
            <el-option
              v-for="s in allStudentsWithStatus"
              :key="s.sId"
              :label="getStudentLabel(s)"
              :value="s.sId"
              :disabled="!s._canAdd"
              :class="{ 'disabled-option': !s._canAdd }"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="毕业日期" prop="gradDate"><el-date-picker v-model="form.gradDate" value-format="YYYY-MM-DD" type="date" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible=false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <!-- 批量导入对话框 -->
    <el-dialog v-model="batchVisible" title="批量导入毕业记录" width="800px" @close="resetBatch">
      <div style="display: flex; gap: 16px; margin-bottom: 16px;">
        <el-select v-model="batchGrade" placeholder="选择年级" style="width: 150px" @change="loadBatchStudents">
          <el-option v-for="y in gradeOptions" :key="y" :label="y + '级'" :value="y" />
        </el-select>
        <el-date-picker v-model="batchGradDate" value-format="YYYY-MM-DD" type="date" placeholder="选择毕业日期" />
      </div>
      <el-table
        v-if="batchStudents.length > 0"
        :data="batchStudents"
        border
        stripe
        max-height="400"
        @selection-change="handleBatchSelectionChange"
        ref="batchTableRef"
      >
        <el-table-column type="selection" width="55" :selectable="isSelectable" />
        <el-table-column prop="sId" label="学号" min-width="100" />
        <el-table-column prop="sName" label="姓名" min-width="80" />
        <el-table-column prop="sSex" label="性别" width="60" />
        <el-table-column label="学院" min-width="120">
          <template #default="scope">{{ scope.row.major?.belongs || '-' }}</template>
        </el-table-column>
        <el-table-column label="专业" min-width="120">
          <template #default="scope">{{ scope.row.major?.mName || '-' }}</template>
        </el-table-column>
        <el-table-column label="班级" min-width="100">
          <template #default="scope">{{ scope.row.classInfo?.clName || '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row._canSelect" type="success" size="small">可导入</el-tag>
            <el-tag v-else type="info" size="small">{{ scope.row._reason }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else-if="batchGrade" description="该年级暂无学生" />
      <div v-if="batchSelected.length > 0" style="margin-top: 12px; color: #606266;">
        已选择 <strong>{{ batchSelected.length }}</strong> 名学生
      </div>
      <template #footer>
        <el-button @click="batchVisible = false">取消</el-button>
        <el-button type="primary" :disabled="batchSelected.length === 0 || !batchGradDate" @click="submitBatch">
          确认导入 ({{ batchSelected.length }}人)
        </el-button>
      </template>
    </el-dialog>
  </MainLayout>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Stamp } from '@element-plus/icons-vue'
import MainLayout from '../components/MainLayout.vue'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const list = ref([])
const students = ref([])
const allStudents = ref([])

// 计算所有学生的状态（可添加/不可添加及原因）
const allStudentsWithStatus = computed(() => {
  const gradStudentIds = new Set(list.value.map(g => g.student?.sId).filter(Boolean))
  const currentYear = new Date().getFullYear()
  return students.value.map(s => {
    let _canAdd = true
    let _reason = ''
    if (gradStudentIds.has(s.sId)) {
      _canAdd = false
      _reason = '已有毕业记录'
    } else if (s.state !== '在籍') {
      _canAdd = false
      _reason = s.state
    } else if (s.time && (currentYear - new Date(s.time).getFullYear()) < 4) {
      _canAdd = false
      _reason = '入学未满4年'
    }
    return { ...s, _canAdd, _reason }
  }).sort((a, b) => {
    // 可添加的排在前面
    if (a._canAdd !== b._canAdd) return a._canAdd ? -1 : 1
    return a.sId.localeCompare(b.sId)
  })
})

// 获取学生显示标签
function getStudentLabel(s) {
  let label = `${s.sId} - ${s.sName}`
  if (s._reason) {
    label += ` (${s._reason})`
  }
  return label
}

const rewards = ref([])
const statusChanges = ref([])
const scList = ref([])
const visible = ref(false)
const reviewVisible = ref(false)
const currentRecord = ref(null)
const formRef = ref(null)
const activeTab = ref('pending')
const studentCredits = ref(0)
const punishmentList = ref([])
const pendingChangeCount = ref(0)
const emptyForm = () => ({ studentId: '', gradDate: '' })
const form = reactive(emptyForm())

// 批量导入相关
const batchVisible = ref(false)
const batchGrade = ref('')
const batchGradDate = ref('')
const batchStudents = ref([])
const batchSelected = ref([])
const batchTableRef = ref(null)

// 年级选项（最近8年）
const gradeOptions = computed(() => {
  const current = new Date().getFullYear()
  return Array.from({ length: 8 }, (_, i) => current - i)
})

const rules = {
  studentId: [{ required: true, message: '请选择学生', trigger: 'change' }],
  gradDate: [{ required: true, message: '请选择毕业日期', trigger: 'change' }]
}

// 搜索
const searchQuery = ref('')
const appliedSearch = ref('')

function matchSearch(g) {
  if (!appliedSearch.value) return true
  const q = appliedSearch.value.toLowerCase().trim()
  if (!q) return true
  return (g.gradId && g.gradId.toLowerCase().includes(q)) ||
    (g.student?.sId && g.student.sId.toLowerCase().includes(q)) ||
    (g.student?.sName && g.student.sName.toLowerCase().includes(q)) ||
    (g.conclusion && g.conclusion.toLowerCase().includes(q)) ||
    (g.diplomaNo && g.diplomaNo.toLowerCase().includes(q)) ||
    (g.thesisStatus && g.thesisStatus.toLowerCase().includes(q)) ||
    (g.checkStatus && g.checkStatus.toLowerCase().includes(q))
}

function applySearch() {
  appliedSearch.value = searchQuery.value
}

function clearSearch() {
  searchQuery.value = ''
  appliedSearch.value = ''
}

// 未审核（论文待审核，或论文已通过但其他审核待审核）
const pendingList = computed(() => {
  return list.value.filter(g =>
    g.thesisStatus === '待审核' || (g.thesisStatus === '已通过' && g.checkStatus === '待审核')
  ).filter(g => matchSearch(g))
})
// 已审核（论文驳回，或两个审核都完成）
const reviewedList = computed(() => {
  return list.value.filter(g =>
    g.thesisStatus === '已驳回' || (g.thesisStatus !== '待审核' && g.checkStatus !== '待审核')
  ).filter(g => matchSearch(g))
})

// 毕业统计
const thesisPassedCount = computed(() => {
  return list.value.filter(g => g.thesisStatus === '已通过').length
})
const allPassedCount = computed(() => {
  return list.value.filter(g => g.thesisStatus === '已通过' && g.checkStatus === '已通过').length
})
const notPassedCount = computed(() => {
  return list.value.filter(g => g.thesisStatus === '已驳回' || g.checkStatus === '已驳回').length
})

async function load() {
  const [gradList, studentList, rewardList, changeList, scData] = await Promise.all([
    http.get('/graduations'),
    http.get('/students'),
    http.get('/rewards'),
    http.get('/status-changes'),
    http.get('/sc')
  ])
  list.value = gradList
  students.value = studentList
  allStudents.value = studentList
  rewards.value = rewardList
  statusChanges.value = changeList
  scList.value = scData
}

function resetForm(data = emptyForm()) {
  Object.keys(form).forEach(k => delete form[k])
  Object.assign(form, JSON.parse(JSON.stringify(data)))
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}
function openCreate() { resetForm(); visible.value = true }

async function save() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    ElMessage.warning('请填写所有必填项')
    return
  }
  const payload = {
    studentId: form.studentId,
    gradDate: form.gradDate + 'T00:00:00',
    workerId: auth.user?.wId
  }
  await http.post('/graduations', payload)
  ElMessage.success('创建成功')
  visible.value = false
  load()
}

function openReview(row) {
  currentRecord.value = row
  // 加载学生详情
  loadStudentDetails(row.student?.sId)
  reviewVisible.value = true
}

async function loadStudentDetails(sId) {
  if (!sId) return
  // 计算学分
  const studentSC = scList.value.filter(sc => sc.sId === sId)
  studentCredits.value = studentSC.reduce((sum, sc) => sum + (sc.course?.credit || 0), 0)
  // 获取处分记录
  const studentRewards = rewards.value.filter(r => r.student?.sId === sId && r.pType === '惩罚')
  punishmentList.value = studentRewards.map(r => r.pName)
  // 获取待审核异动
  const studentChanges = statusChanges.value.filter(c => c.student?.sId === sId && c.checkStstus === '待审核')
  pendingChangeCount.value = studentChanges.length
}

async function reviewThesis(id, status) {
  await http.put(`/graduations/${id}/review-thesis`, {
    checkStatus: status,
    workerId: auth.user?.wId
  })
  ElMessage.success(status === '已通过' ? '论文审核通过' : '论文审核驳回')
  await load()
  // 论文驳回后关闭弹窗
  if (status === '已驳回') {
    reviewVisible.value = false
  } else {
    currentRecord.value = list.value.find(g => g.gradId === id)
  }
}

async function reviewOther(id, status) {
  await http.put(`/graduations/${id}/review-other`, {
    checkStatus: status,
    workerId: auth.user?.wId
  })
  ElMessage.success(status === '已通过' ? '其他审核通过' : '其他审核驳回')
  reviewVisible.value = false
  load()
}

function statusType(status) {
  if (status === '已通过') return 'success'
  if (status === '已驳回') return 'danger'
  if (status === '未触发') return 'info'
  return 'warning'
}

function statusText(status) {
  if (status === '已驳回') return '未通过'
  return status
}

function conclusionType(conclusion) {
  if (conclusion === '毕业') return 'success'
  if (conclusion === '未通过' || conclusion === '结业') return 'danger'
  return 'info'
}

function getGrade(time) {
  if (!time) return '-'
  const year = new Date(time).getFullYear()
  return year + '级'
}

function formatDate(date) {
  if (!date) return '-'
  if (typeof date === 'string') {
    return date.split('T')[0]
  }
  return new Date(date).toLocaleDateString('zh-CN')
}

// 批量导入相关函数
function openBatchImport() {
  batchVisible.value = true
  batchGrade.value = ''
  batchGradDate.value = ''
  batchStudents.value = []
  batchSelected.value = []
}

function resetBatch() {
  batchGrade.value = ''
  batchGradDate.value = ''
  batchStudents.value = []
  batchSelected.value = []
}

function loadBatchStudents() {
  if (!batchGrade.value) {
    batchStudents.value = []
    return
  }
  // 筛选该年级的所有学生
  const gradStudentIds = new Set(list.value.map(g => g.student?.sId).filter(Boolean))
  const currentYear = new Date().getFullYear()
  batchStudents.value = allStudents.value
    .filter(s => s.time && new Date(s.time).getFullYear() === batchGrade.value)
    .map(s => {
      const _hasGradRecord = gradStudentIds.has(s.sId)
      const _notEnrolled = s.state !== '在籍'
      const enrollYear = new Date(s.time).getFullYear()
      const _notEnoughYears = (currentYear - enrollYear) < 4
      let _reason = ''
      if (_hasGradRecord) _reason = '已有记录'
      else if (_notEnrolled) _reason = s.state
      else if (_notEnoughYears) _reason = '入学未满4年'
      return {
        ...s,
        _hasGradRecord,
        _notEnrolled,
        _notEnoughYears,
        _canSelect: !_hasGradRecord && !_notEnrolled && !_notEnoughYears,
        _reason
      }
    })
    .sort((a, b) => {
      // 可选的排在前面
      if (a._canSelect !== b._canSelect) return a._canSelect ? -1 : 1
      return a.sId.localeCompare(b.sId)
    })
}

function isSelectable(row) {
  return row._canSelect
}

function handleBatchSelectionChange(selection) {
  batchSelected.value = selection.filter(s => s._canSelect)
}

async function submitBatch() {
  if (batchSelected.value.length === 0) {
    ElMessage.warning('请至少选择一名学生')
    return
  }
  if (!batchGradDate.value) {
    ElMessage.warning('请选择毕业日期')
    return
  }

  const studentIds = batchSelected.value.map(s => s.sId)
  const result = await http.post('/graduations/batch', {
    studentIds,
    gradDate: batchGradDate.value + 'T00:00:00',
    workerId: auth.user?.wId
  })

  ElMessage.success(`成功导入 ${result.createdCount} 条记录` + (result.skippedCount > 0 ? `，跳过 ${result.skippedCount} 条（已有记录）` : ''))
  batchVisible.value = false
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.section-title {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 12px;
  padding-left: 10px;
  border-left: 3px solid #144d4b;
}
.detail-content {
  padding: 10px 0;
}
.detail-item {
  margin-bottom: 16px;
  font-size: 14px;
}
.detail-label {
  font-weight: bold;
  color: #606266;
  margin-right: 8px;
}
.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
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
  color: #67C23A;
}
.graduate-item .value.primary {
  color: #409EFF;
}
.graduate-item .value.danger {
  color: #F56C6C;
}
.panel {
  margin-bottom: 20px;
}
.disabled-option {
  opacity: 0.5;
}
.disabled-option :deep(.el-select-dropdown__item) {
  color: #c0c4cc !important;
  cursor: not-allowed !important;
}
</style>
