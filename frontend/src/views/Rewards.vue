<template>
  <MainLayout>
    <el-card class="panel">
      <div class="toolbar">
        <div class="filters">
          <el-input v-model="searchQuery" clearable placeholder="搜索任意信息" @keyup.enter="applySearch" @clear="clearSearch" style="width: 250px" />
          <el-select v-model="query.pType" placeholder="奖惩类型" @change="load">
            <el-option label="全部" value="全部" />
            <el-option label="奖励" value="奖励" />
            <el-option label="惩罚" value="惩罚" />
          </el-select>
          <el-button @click="applySearch">查询</el-button>
          <el-button @click="clearSearch">重置</el-button>
        </div>
        <el-button type="primary" @click="openCreate">登记奖惩</el-button>
      </div>

      <el-table :data="filteredList" border stripe>
        <el-table-column prop="pId" label="奖惩号" width="120" />
        <el-table-column prop="student.sId" label="学号" width="120" />
        <el-table-column prop="student.sName" label="姓名" width="90" />
        <el-table-column prop="pName" label="奖惩名称" />
        <el-table-column prop="plan" label="奖惩方案" />
        <el-table-column prop="pType" label="类型" width="80" />
        <el-table-column prop="pGrade" label="等级" width="80" />
        <el-table-column prop="duration" label="持续时间" width="100" />
        <el-table-column label="发生日期" width="120">
          <template #default="scope">{{ formatDate(scope.row.happenDay) }}</template>
        </el-table-column>
        <el-table-column prop="worker.wName" label="登记人" width="90" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="scope">
            <el-button v-if="!(scope.row.pType === '惩罚' && scope.row.pGrade === '退学')" size="small" type="success" @click="openEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="remove(scope.row.pId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="visible" :title="form.pId ? '编辑奖惩' : '登记奖惩'" width="500px">
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="学生" prop="studentId">
          <el-select v-model="form.studentId" filterable placeholder="选择学生">
            <el-option v-for="s in students" :key="s.sId" :label="`${s.sId} - ${s.sName}`" :value="s.sId" />
          </el-select>
        </el-form-item>
        <el-form-item label="奖惩名称" prop="pName"><el-input v-model="form.pName" /></el-form-item>
        <el-form-item label="奖惩方案" prop="plan"><el-input v-model="form.plan" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="类型" prop="pType">
          <el-select v-model="form.pType">
            <el-option label="奖励" value="奖励" />
            <el-option label="惩罚" value="惩罚" />
          </el-select>
        </el-form-item>
        <el-form-item label="等级" prop="pGrade">
          <el-select v-model="form.pGrade" placeholder="选择等级">
            <el-option v-for="item in gradeOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="持续时间" prop="duration">
          <el-input v-model="form.duration" :disabled="form.pType === '奖励'" placeholder="如：6个月、1年" />
        </el-form-item>
        <el-form-item label="发生日期" prop="happenDay"><el-date-picker v-model="form.happenDay" value-format="YYYY-MM-DD" type="date" /></el-form-item>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import MainLayout from '../components/MainLayout.vue'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const list = ref([])
const students = ref([])
const visible = ref(false)
const formRef = ref(null)
const query = reactive({ pType: '全部' })
const rewardGradeOptions = ['国家级', '省级', '市级', '校级', '院级']
const punishmentGradeOptions = ['警告', '严重警告', '记过', '留校察看', '严重违纪', '退学']
const gradeOptions = computed(() => form.pType === '惩罚' ? punishmentGradeOptions : rewardGradeOptions)
const emptyForm = () => ({ studentId: '', pName: '', plan: '', pType: '奖励', pGrade: '', duration: '无', happenDay: '' })
const form = reactive(emptyForm())

// 切换类型时自动设置持续时间并切换等级选项
watch(() => form.pType, (val) => {
  if (val === '奖励') {
    form.duration = '无'
    if (!rewardGradeOptions.includes(form.pGrade)) form.pGrade = ''
  } else {
    if (form.duration === '无') form.duration = ''
    if (!punishmentGradeOptions.includes(form.pGrade)) form.pGrade = ''
  }
})

watch(() => form.pGrade, (val) => {
  if (form.pType === '惩罚' && val === '退学') {
    form.duration = '无'
    ElMessage.warning('选择”退学”后将自动生成学籍异动并将学生状态更新为”退学”，处理人将记为当前审核人。')
  }
})

const rules = {
  studentId: [{ required: true, message: '请选择学生', trigger: 'change' }],
  pName: [{ required: true, message: '请输入奖惩名称', trigger: 'blur' }],
  plan: [{ required: true, message: '请输入奖惩方案', trigger: 'blur' }],
  pType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  pGrade: [{ required: true, message: '请选择等级', trigger: 'change' }],
  happenDay: [{ required: true, message: '请选择发生日期', trigger: 'change' }]
}

// 搜索
const searchQuery = ref('')
const appliedSearch = ref('')

const filteredList = computed(() => {
  if (!appliedSearch.value) return list.value
  const q = appliedSearch.value.toLowerCase().trim()
  if (!q) return list.value
  return list.value.filter(r =>
    (r.pId && r.pId.toLowerCase().includes(q)) ||
    (r.student?.sId && r.student.sId.toLowerCase().includes(q)) ||
    (r.student?.sName && r.student.sName.toLowerCase().includes(q)) ||
    (r.pName && r.pName.toLowerCase().includes(q)) ||
    (r.plan && r.plan.toLowerCase().includes(q)) ||
    (r.pType && r.pType.toLowerCase().includes(q)) ||
    (r.pGrade && r.pGrade.toLowerCase().includes(q)) ||
    (r.worker?.wName && r.worker.wName.toLowerCase().includes(q))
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
  list.value = await http.get('/rewards', { params: query })
}

async function loadStudents() {
  students.value = await http.get('/students')
}

function resetForm(data = emptyForm()) {
  Object.keys(form).forEach(k => delete form[k])
  Object.assign(form, JSON.parse(JSON.stringify(data)))
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}
function toDateString(value) {
  if (!value) return ''
  if (typeof value === 'string') return value.slice(0, 10)
  if (value instanceof Date) return value.toISOString().slice(0, 10)
  return String(value).slice(0, 10)
}

function formatDate(value) {
  return toDateString(value)
}

function openCreate() { resetForm(); visible.value = true }
function openEdit(row) {
  resetForm({
    pId: row.pId,
    studentId: row.student?.sId || '',
    pName: row.pName,
    plan: row.plan,
    pType: row.pType,
    pGrade: row.pGrade,
    duration: row.duration || '无',
    happenDay: toDateString(row.happenDay)
  })
  visible.value = true
}

async function save() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    ElMessage.warning('请填写所有必填项')
    return
  }
  const payload = {
    ...form,
    workerId: auth.user?.wId,
    happenDay: form.happenDay ? `${toDateString(form.happenDay)}T00:00:00` : null
  }
  if (form.pId) await http.put(`/rewards/${form.pId}`, payload)
  else await http.post('/rewards', payload)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(id) {
  if (!id) return
  await ElMessageBox.confirm('确定删除该奖惩记录吗？删除后无法恢复。', '提示')
  await http.delete(`/rewards/${id}`)
  ElMessage.success('删除成功')
  load()
}

onMounted(() => {
  load()
  loadStudents()
})
</script>
