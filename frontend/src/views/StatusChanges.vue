<template>
  <MainLayout>
    <el-card class="panel">
      <template #header>
        <div class="toolbar">
          <span>学籍异动管理</span>
          <el-button v-if="auth.user?.theRole?.rId === 'R003'" type="primary" @click="openCreate">提交异动申请</el-button>
        </div>
      </template>
      <div class="filters" style="margin-bottom: 12px">
        <el-input v-model="searchQuery" clearable placeholder="搜索任意信息" @keyup.enter="applySearch" @clear="clearSearch" style="width: 250px" />
        <el-button @click="applySearch">查询</el-button>
        <el-button @click="clearSearch">重置</el-button>
      </div>

      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- 未审核 -->
        <el-tab-pane label="未审核" name="pending">
          <el-table :data="pendingList" border stripe empty-text="暂无待审核记录">
            <el-table-column prop="changeId" label="异动编号" width="120" />
            <el-table-column prop="student.sId" label="学号" width="120" />
            <el-table-column prop="student.sName" label="姓名" width="90" />
            <el-table-column prop="cContent" label="异动类型" width="100" />
            <el-table-column prop="old" label="原状态" width="80" />
            <el-table-column prop="new_" label="新状态" width="80" />
            <el-table-column prop="opinion" label="异动原因" show-overflow-tooltip />
            <el-table-column label="证明材料" width="100">
              <template #default="scope">
                <el-link type="primary" @click="viewProof(scope.row.proofImage)">查看</el-link>
              </template>
            </el-table-column>
            <el-table-column label="申请时间" width="170">
              <template #default="scope">{{ formatTime(scope.row.cTime) }}</template>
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
          <el-table :data="reviewedList" border stripe empty-text="暂无已审核记录">
            <el-table-column prop="changeId" label="异动编号" width="120" />
            <el-table-column prop="student.sId" label="学号" width="120" />
            <el-table-column prop="student.sName" label="姓名" width="90" />
            <el-table-column prop="cContent" label="异动类型" width="100" />
            <el-table-column prop="old" label="原状态" width="80" />
            <el-table-column prop="new_" label="新状态" width="80" />
            <el-table-column label="异动原因" show-overflow-tooltip>
              <template #default="scope">
                {{ scope.row.opinion || '-' }}
              </template>
            </el-table-column>
            <el-table-column label="证明材料" width="100">
              <template #default="scope">
                <el-link type="primary" @click="viewProof(scope.row.proofImage)">查看</el-link>
              </template>
            </el-table-column>
            <el-table-column prop="checkStstus" label="审核状态" width="100">
              <template #default="scope">
                <el-tag :type="statusType(scope.row.checkStstus)">{{ scope.row.checkStstus }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="worker.wName" label="审核人" width="90" />
            <el-table-column label="审核时间" width="170">
              <template #default="scope">{{ formatTime(scope.row.checkDay) }}</template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 提交异动申请对话框 -->
    <el-dialog v-model="visible" title="提交异动申请" width="500px">
      <el-form :model="form" label-width="100px" :rules="createRules" ref="createFormRef">
        <el-form-item label="学生" prop="studentId">
          <el-select v-model="form.studentId" filterable placeholder="选择学生">
            <el-option v-for="s in students" :key="s.sId" :label="`${s.sId} - ${s.sName}`" :value="s.sId" />
          </el-select>
        </el-form-item>
        <el-form-item label="异动类型" prop="cContent">
          <el-select v-model="form.cContent" placeholder="选择异动类型">
            <el-option label="休学" value="休学" />
            <el-option label="复学" value="复学" />
            <el-option label="退学" value="退学" />
            <el-option label="转专业" value="转专业" />
          </el-select>
        </el-form-item>
        <el-form-item label="新状态" prop="newStatus">
          <el-select v-model="form.newStatus" placeholder="选择新状态">
            <el-option label="在籍" value="在籍" />
            <el-option label="休学" value="休学" />
            <el-option label="退学" value="退学" />
          </el-select>
        </el-form-item>
        <el-form-item label="异动原因" prop="opinion"><el-input v-model="form.opinion" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="证明材料" required>
          <el-upload
            :action="uploadUrl"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeUpload"
            :file-list="fileList"
            :limit="1"
            accept=".jpg,.jpeg,.png,.pdf"
          >
            <el-button size="small" type="primary">点击上传</el-button>
            <template #tip>
              <div class="el-upload__tip">支持 jpg/jpeg/png/pdf 格式，最大 10MB</div>
            </template>
          </el-upload>
          <el-image v-if="form.proofImage" :src="form.proofImage" style="max-width: 200px; margin-top: 10px;" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible=false">取消</el-button>
        <el-button type="primary" @click="save">提交</el-button>
      </template>
    </el-dialog>

    <!-- 审核对话框 -->
    <el-dialog v-model="reviewVisible" title="审核异动申请" width="600px">
      <!-- 顶部：学生资料 -->
      <el-divider content-position="left">学生资料</el-divider>
      <el-descriptions :column="2" border size="small" style="margin-bottom: 16px;">
        <el-descriptions-item label="学号">{{ reviewForm.studentId }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ reviewForm.studentName }}</el-descriptions-item>
        <el-descriptions-item label="异动类型">{{ reviewForm.cContent }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ formatTime(reviewForm.cTime) }}</el-descriptions-item>
        <el-descriptions-item label="申请原因" :span="2">{{ reviewForm.opinion || '-' }}</el-descriptions-item>
        <el-descriptions-item label="证明材料" :span="2">
          <el-link v-if="reviewForm.proofImage" type="primary" @click="viewProof(reviewForm.proofImage)">查看</el-link>
          <span v-else>无</span>
        </el-descriptions-item>
      </el-descriptions>

      <!-- 中间：转专业目标 -->
      <template v-if="reviewForm.cContent === '转专业'">
        <el-divider content-position="left">转专业信息</el-divider>
        <el-descriptions :column="2" border size="small" style="margin-bottom: 16px;">
          <el-descriptions-item label="当前专业">{{ reviewForm.oldMajor }}</el-descriptions-item>
          <el-descriptions-item label="目标专业">{{ reviewForm.newMajor }}</el-descriptions-item>
        </el-descriptions>
      </template>

      <!-- 底部：审核操作 -->
      <el-divider content-position="left">审核决定</el-divider>
      <el-form :model="reviewForm" label-width="100px">
        <el-form-item label="审核结果" required>
          <el-radio-group v-model="reviewAction">
            <el-radio value="已通过">通过</el-radio>
            <el-radio value="已驳回">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <!-- 转专业通过时：选择新班级 -->
        <template v-if="reviewAction === '已通过' && reviewForm.cContent === '转专业'">
          <el-form-item label="新专业">
            <el-input :model-value="reviewForm.newMajor" disabled />
          </el-form-item>
          <el-form-item label="新班级" required>
            <el-select v-model="reviewForm.newClassId" placeholder="请选择新班级" style="width: 100%">
              <el-option
                v-for="cls in availableClasses"
                :key="cls.clId"
                :label="cls.clName"
                :value="cls.clId"
              />
            </el-select>
          </el-form-item>
        </template>
        <!-- 驳回时：填写原因 -->
        <el-form-item v-if="reviewAction === '已驳回'" label="驳回原因" required>
          <el-input v-model="reviewForm.rejectReason" type="textarea" :rows="3" placeholder="请输入驳回原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewVisible=false">取消</el-button>
        <el-button type="primary" @click="submitReview">确认</el-button>
      </template>
    </el-dialog>

    <!-- 证明材料预览对话框 -->
    <el-dialog v-model="proofVisible" title="证明材料" width="600px">
      <el-image :src="proofUrl" style="width: 100%;" />
    </el-dialog>
  </MainLayout>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import MainLayout from '../components/MainLayout.vue'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const list = ref([])
const students = ref([])
const majors = ref([])
const availableClasses = ref([])
const visible = ref(false)
const reviewVisible = ref(false)
const reviewAction = ref('')
const proofVisible = ref(false)
const proofUrl = ref('')
const createFormRef = ref(null)
const activeTab = ref('pending')
const fileList = ref([])
const uploadUrl = '/api/status-changes/upload-proof'
const emptyForm = () => ({ studentId: '', cContent: '', newStatus: '', opinion: '', proofImage: '' })
const form = reactive(emptyForm())
const reviewForm = reactive({
  changeId: '', studentId: '', studentName: '', cContent: '', opinion: '',
  proofImage: '', cTime: '', oldMajor: '', newMajor: '', newClassId: '', rejectReason: ''
})

const createRules = {
  studentId: [{ required: true, message: '请选择学生', trigger: 'change' }],
  cContent: [{ required: true, message: '请选择异动类型', trigger: 'change' }],
  newStatus: [{ required: true, message: '请选择新状态', trigger: 'change' }],
  opinion: [{ required: true, message: '请输入异动原因', trigger: 'blur' }]
}

// 搜索
const searchQuery = ref('')
const appliedSearch = ref('')

// 分离已审核和未审核数据（带搜索过滤）
const pendingList = computed(() => {
  return list.value.filter(c => c.checkStstus === '待审核').filter(c => matchSearch(c))
})
const reviewedList = computed(() => {
  return list.value.filter(c => c.checkStstus !== '待审核').filter(c => matchSearch(c))
})

function matchSearch(c) {
  if (!appliedSearch.value) return true
  const q = appliedSearch.value.toLowerCase().trim()
  if (!q) return true
  return (c.changeId && c.changeId.toLowerCase().includes(q)) ||
    (c.student?.sId && c.student.sId.toLowerCase().includes(q)) ||
    (c.student?.sName && c.student.sName.toLowerCase().includes(q)) ||
    (c.cContent && c.cContent.toLowerCase().includes(q)) ||
    (c.old && c.old.toLowerCase().includes(q)) ||
    (c.new_ && c.new_.toLowerCase().includes(q)) ||
    (c.opinion && c.opinion.toLowerCase().includes(q)) ||
    (c.checkStstus && c.checkStstus.toLowerCase().includes(q))
}

function applySearch() {
  appliedSearch.value = searchQuery.value
}

function clearSearch() {
  searchQuery.value = ''
  appliedSearch.value = ''
}

async function load() {
  list.value = await http.get('/status-changes')
}

async function loadStudents() {
  students.value = await http.get('/students')
}

async function loadClassesByMajor(majorName) {
  availableClasses.value = await http.get('/classes/by-major-name', { params: { majorName } })
}

function handleTabChange() {
  // 切换标签时不需要重新加载，数据已经分离
}

function resetForm(data = emptyForm()) {
  Object.keys(form).forEach(k => delete form[k])
  Object.assign(form, JSON.parse(JSON.stringify(data)))
}
function openCreate() { resetForm(); visible.value = true }

function openReview(row) {
  reviewForm.changeId = row.changeId
  reviewForm.studentId = row.student?.sId || ''
  reviewForm.studentName = row.student?.sName || ''
  reviewForm.cContent = row.cContent || ''
  reviewForm.opinion = row.opinion || ''
  reviewForm.proofImage = row.proofImage || ''
  reviewForm.cTime = row.cTime || ''
  reviewForm.oldMajor = row.old || ''
  reviewForm.newMajor = row.new_ || ''
  reviewForm.newClassId = ''
  reviewForm.rejectReason = ''
  reviewAction.value = '已通过'
  // 转专业时加载目标专业的班级列表
  if (row.cContent === '转专业' && row.new_) {
    loadClassesByMajor(row.new_)
  } else {
    availableClasses.value = []
  }
  reviewVisible.value = true
}

function viewProof(url) {
  proofUrl.value = url
  proofVisible.value = true
}

function handleUploadSuccess(response) {
  if (response.success === true) {
    form.proofImage = response.data
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

function handleUploadError() {
  ElMessage.error('文件上传失败')
}

function beforeUpload(file) {
  const allowedTypes = ['image/jpeg', 'image/png', 'application/pdf']
  const allowedExts = ['.jpg', '.jpeg', '.png', '.pdf']
  const fileName = file.name.toLowerCase()
  const hasValidExt = allowedExts.some(ext => fileName.endsWith(ext))
  const hasValidType = allowedTypes.includes(file.type)
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!hasValidExt && !hasValidType) {
    ElMessage.error('仅支持 jpg、jpeg、png、pdf 格式的文件')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('文件大小不能超过 10MB')
    return false
  }
  return true
}

async function save() {
  if (!createFormRef.value) return
  try {
    await createFormRef.value.validate()
  } catch {
    ElMessage.warning('请填写所有必填项')
    return
  }
  await http.post('/status-changes', form)
  ElMessage.success('异动申请已提交')
  visible.value = false
  load()
}

async function submitReview() {
  // 驳回时必须填写原因
  if (reviewAction.value === '已驳回' && !reviewForm.rejectReason) {
    ElMessage.warning('请输入驳回原因')
    return
  }
  // 转专业通过时必须选择班级
  if (reviewAction.value === '已通过' && reviewForm.cContent === '转专业' && !reviewForm.newClassId) {
    ElMessage.warning('请选择新班级')
    return
  }
  const payload = {
    checkStstus: reviewAction.value,
    opinion: reviewAction.value === '已驳回' ? reviewForm.rejectReason : reviewForm.opinion,
    workerId: auth.user?.wId || auth.user?.id
  }
  // 转专业通过时携带新专业和新班级
  if (reviewAction.value === '已通过' && reviewForm.cContent === '转专业') {
    const selectedClass = availableClasses.value.find(c => c.clId === reviewForm.newClassId)
    if (selectedClass?.major?.mId) {
      payload.newMajorId = selectedClass.major.mId
    }
    payload.newClassId = reviewForm.newClassId
  }
  await http.put(`/status-changes/${reviewForm.changeId}/review`, payload)
  ElMessage.success(reviewAction.value === '已通过' ? '已通过' : '已驳回')
  reviewVisible.value = false
  load()
}

function statusType(status) {
  return status === '已通过' ? 'success' : status === '已驳回' ? 'danger' : 'warning'
}

function formatTime(time) {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(() => {
  load()
  loadStudents()
  loadMajors()
})

async function loadMajors() {
  majors.value = await http.get('/majors')
}
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.panel {
  margin-bottom: 20px;
}
</style>
