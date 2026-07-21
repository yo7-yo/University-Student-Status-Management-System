<template>
  <MainLayout>
    <!-- 申请表单和要求说明 -->
    <el-row :gutter="16" class="form-row">
      <el-col :span="14">
        <el-card class="panel form-card">
          <template #header>提交学籍异动申请</template>
          <el-form :model="form" label-width="100px" style="height: 100%; display: flex; flex-direction: column;">
            <el-form-item label="异动类型" required>
              <el-select v-model="form.cContent" placeholder="请选择异动类型" style="width: 100%">
                <el-option label="休学" value="休学" />
                <el-option label="复学" value="复学" />
                <el-option label="转专业" value="转专业" />
                <el-option label="退学" value="退学" />
              </el-select>
            </el-form-item>
            <el-form-item v-if="form.cContent === '转专业'" label="目标专业" required>
              <el-select v-model="form.newMajorName" placeholder="请选择目标专业" style="width: 100%">
                <el-option
                  v-for="m in majors.filter(m => m.mName !== (student?.major?.mName || ''))"
                  :key="m.mId"
                  :label="m.mName"
                  :value="m.mName"
                />
              </el-select>
              <div v-if="student?.major?.mName" style="color: #909399; font-size: 12px; margin-top: 4px;">
                当前专业：{{ student.major.mName }}
              </div>
            </el-form-item>
            <el-form-item label="申请原因" required style="flex: 1;">
              <el-input v-model="form.opinion" type="textarea" :rows="8" placeholder="请详细说明异动原因" style="height: 100%; margin-right: -20px;" />
            </el-form-item>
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
                  <div class="el-upload__tip">支持 jpg/jpeg/png/pdf 格式，最大 10MB（必填）</div>
                </template>
              </el-upload>
              <el-image v-if="form.proofImage" :src="form.proofImage" style="max-width: 200px; margin-top: 10px;" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submitApply" :loading="submitting">提交申请</el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card class="panel requirement-card">
          <template #header>申请要求说明</template>
          <div class="requirement-content">
            <h4>基础审核条件：</h4>
            <ol>
              <li>学生信息必须存在</li>
              <li>学生当前状态不能为"退学"或"毕业"</li>
              <li>正在毕业审核阶段的学生不能提交异动申请</li>
              <li>同一学生不能同时存在未审核完成的申请</li>
            </ol>

            <h4>异动类型特定条件：</h4>
            <el-table :data="requirementData" border size="small" style="margin-bottom: 12px;">
              <el-table-column prop="type" label="异动类型" width="80" />
              <el-table-column prop="condition" label="要求学生当前状态" />
            </el-table>

            <h4>必填项：</h4>
            <ul>
              <li>异动类型</li>
              <li>申请原因</li>
              <li>证明材料</li>
            </ul>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 我的申请历史 -->
    <el-card class="panel" style="margin-top: 24px;">
      <template #header>我的申请记录</template>
      <el-table :data="myChanges" border stripe empty-text="暂无申请记录">
        <el-table-column prop="cContent" label="异动类型" width="100" />
        <el-table-column prop="old" label="原状态" width="80" />
        <el-table-column label="新班级" width="120">
          <template #default="scope">
            <span v-if="scope.row.cContent === '转专业'" class="highlight-major">{{ scope.row.student?.classInfo?.clName || '-' }}</span>
            <span v-else>{{ scope.row.student?.classInfo?.clName || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="opinion" label="申请原因" show-overflow-tooltip />
        <el-table-column label="证明材料" width="100">
          <template #default="scope">
            <el-link v-if="scope.row.proofImage" type="primary" @click="viewProof(scope.row.proofImage)">查看</el-link>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="checkStstus" label="审核状态" width="100">
          <template #default="scope">
            <el-tag :type="tagType(scope.row.checkStstus)">{{ scope.row.checkStstus }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="审核意见" width="150" show-overflow-tooltip>
          <template #default="scope">{{ scope.row.opinion || '-' }}</template>
        </el-table-column>
        <el-table-column label="申请时间" width="170">
          <template #default="scope">{{ formatTime(scope.row.cTime) }}</template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 证明材料预览对话框 -->
    <el-dialog v-model="proofVisible" title="证明材料" width="600px">
      <el-image :src="proofUrl" style="width: 100%;" />
    </el-dialog>
  </MainLayout>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import MainLayout from '../components/MainLayout.vue'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const student = ref(null)
const myChanges = ref([])
const submitting = ref(false)
const proofVisible = ref(false)
const proofUrl = ref('')
const fileList = ref([])
const majors = ref([])

const uploadUrl = '/api/status-changes/upload-proof'

const form = reactive({ cContent: '', opinion: '', proofImage: '', newMajorName: '' })

const requirementData = [
  { type: '休学', condition: '在籍' },
  { type: '复学', condition: '休学' },
  { type: '转专业', condition: '在籍' },
  { type: '退学', condition: '在籍或休学' }
]

async function loadStudent() {
  if (!auth.user?.wId) return
  student.value = await http.get(`/students/profile/${auth.user.wId}`)
}

async function loadMyChanges() {
  if (!student.value) return
  const allChanges = await http.get('/status-changes')
  myChanges.value = allChanges.filter(c => c.student?.sId === student.value.sId)
}

async function loadMajors() {
  majors.value = await http.get('/majors')
}

async function submitApply() {
  if (!form.cContent) { ElMessage.warning('请选择异动类型'); return }
  if (form.cContent === '转专业' && !form.newMajorName) { ElMessage.warning('请选择目标专业'); return }
  if (!form.opinion) { ElMessage.warning('请填写申请原因'); return }
  if (!form.proofImage) { ElMessage.warning('请上传证明材料'); return }
  if (!student.value) { ElMessage.warning('未获取到学生信息'); return }

  submitting.value = true
  try {
    await http.post('/status-changes', {
      studentId: student.value.sId,
      cContent: form.cContent,
      newStatus: getNewStatus(form.cContent),
      newMajorName: form.cContent === '转专业' ? form.newMajorName : undefined,
      opinion: form.opinion,
      proofImage: form.proofImage
    })
    ElMessage.success('申请提交成功')
    resetForm()
    loadMyChanges()
  } catch (e) {
    // 错误已在 http 拦截器中处理
  } finally {
    submitting.value = false
  }
}

function getNewStatus(cContent) {
  const map = { '休学': '休学', '复学': '在籍', '转专业': '在籍', '退学': '退学' }
  return map[cContent] || '在籍'
}

function resetForm() {
  form.cContent = ''
  form.opinion = ''
  form.proofImage = ''
  form.newMajorName = ''
  fileList.value = []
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

function viewProof(url) {
  proofUrl.value = url
  proofVisible.value = true
}

function tagType(status) {
  return status === '已通过' ? 'success' : status === '已驳回' ? 'danger' : 'warning'
}

function formatTime(time) {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(async () => {
  await loadStudent()
  loadMyChanges()
  loadMajors()
})
</script>

<style scoped>
.panel {
  margin-bottom: 16px;
}
.form-row {
  display: flex;
  align-items: stretch;
}
.form-card,
.requirement-card {
  height: 100%;
}
.requirement-content h4 {
  margin: 12px 0 8px;
  color: #303133;
  font-size: 14px;
}
.requirement-content ol,
.requirement-content ul {
  padding-left: 20px;
  margin: 8px 0;
}
.requirement-content li {
  margin-bottom: 4px;
  font-size: 14px;
  color: #606266;
}
.highlight-major {
  color: #409eff;
  font-weight: bold;
  background: #ecf5ff;
  padding: 2px 8px;
  border-radius: 4px;
}
</style>
