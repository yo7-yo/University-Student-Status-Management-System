<template>
  <MainLayout>
    <el-card class="panel">
      <div class="toolbar">
        <el-button type="primary" @click="openCreate">添加选课</el-button>
      </div>

      <el-table :data="list" border stripe>
        <el-table-column prop="student.sId" label="学号" width="120" />
        <el-table-column prop="student.sName" label="姓名" width="90" />
        <el-table-column prop="course.cId" label="课程号" width="120" />
        <el-table-column prop="course.cName" label="课程名" />
        <el-table-column prop="score" label="分数" width="80" />
        <el-table-column prop="year" label="学年" width="100" />
        <el-table-column prop="term" label="学期" width="80" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="openScore(scope.row)">录入成绩</el-button>
            <el-button size="small" type="danger" @click="remove(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加选课对话框 -->
    <el-dialog v-model="visible" title="添加选课" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="学生">
          <el-select v-model="form.studentId" filterable placeholder="选择学生">
            <el-option v-for="s in students" :key="s.sId" :label="`${s.sId} - ${s.sName}`" :value="s.sId" />
          </el-select>
        </el-form-item>
        <el-form-item label="课程">
          <el-select v-model="form.courseId" filterable placeholder="选择课程">
            <el-option v-for="c in courses" :key="c.cId" :label="`${c.cId} - ${c.cName}`" :value="c.cId" />
          </el-select>
        </el-form-item>
        <el-form-item label="学年"><el-input v-model="form.year" placeholder="如：2025-2026" /></el-form-item>
        <el-form-item label="学期">
          <el-select v-model="form.term">
            <el-option label="第一学期" value="1" />
            <el-option label="第二学期" value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible=false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <!-- 录入成绩对话框 -->
    <el-dialog v-model="scoreVisible" title="录入成绩" width="400px">
      <el-form :model="scoreForm" label-width="80px">
        <el-form-item label="学生">{{ scoreForm.studentName }}</el-form-item>
        <el-form-item label="课程">{{ scoreForm.courseName }}</el-form-item>
        <el-form-item label="分数"><el-input-number v-model="scoreForm.score" :min="0" :max="100" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="scoreVisible=false">取消</el-button>
        <el-button type="primary" @click="saveScore">保存</el-button>
      </template>
    </el-dialog>
  </MainLayout>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import MainLayout from '../components/MainLayout.vue'
import http from '../api/http'

const list = ref([])
const students = ref([])
const courses = ref([])
const visible = ref(false)
const scoreVisible = ref(false)
const emptyForm = () => ({ studentId: '', courseId: '', year: '2025-2026', term: '1' })
const form = reactive(emptyForm())
const scoreForm = reactive({ sId: null, cId: null, studentName: '', courseName: '', score: 0 })

async function load() {
  list.value = await http.get('/sc')
  students.value = await http.get('/students')
  courses.value = await http.get('/courses')
}

function resetForm(data = emptyForm()) {
  Object.keys(form).forEach(k => delete form[k])
  Object.assign(form, JSON.parse(JSON.stringify(data)))
}
function openCreate() { resetForm(); visible.value = true }

function openScore(row) {
  scoreForm.sId = row.sId
  scoreForm.cId = row.cId
  scoreForm.studentName = row.student?.sName || ''
  scoreForm.courseName = row.course?.cName || ''
  scoreForm.score = row.score || 0
  scoreVisible.value = true
}

async function save() {
  await http.post('/sc', form)
  ElMessage.success('选课成功')
  visible.value = false
  load()
}

async function saveScore() {
  await http.put('/sc', { sId: scoreForm.sId, cId: scoreForm.cId, score: scoreForm.score })
  ElMessage.success('成绩录入成功')
  scoreVisible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm('确定删除该选课记录吗？', '确认删除', { type: 'warning' })
  await http.delete('/sc', { data: { sId: row.sId, cId: row.cId } })
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>