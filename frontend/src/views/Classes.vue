<template>
  <MainLayout>
    <el-card class="panel">
      <div class="toolbar">
        <el-button type="primary" @click="openCreate">添加班级</el-button>
      </div>

      <el-table :data="list" border stripe>
        <el-table-column prop="clId" label="班号" width="120" />
        <el-table-column prop="clName" label="班级名称" />
        <el-table-column prop="major.mName" label="所属专业" />
        <el-table-column prop="clNum" label="人数" width="80" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="openEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="remove(scope.row.clId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="visible" :title="form.clId ? '编辑班级' : '添加班级'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="班号"><el-input v-model="form.clId" :disabled="!!form.clId" /></el-form-item>
        <el-form-item label="班级名称"><el-input v-model="form.clName" /></el-form-item>
        <el-form-item label="所属专业">
          <el-select v-model="form.majorId" placeholder="选择专业">
            <el-option v-for="m in majors" :key="m.mId" :label="m.mName" :value="m.mId" />
          </el-select>
        </el-form-item>
        <el-form-item label="人数"><el-input v-model="form.clNum" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible=false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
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
const majors = ref([])
const visible = ref(false)
const emptyForm = () => ({ clId: '', clName: '', majorId: '', clNum: '' })
const form = reactive(emptyForm())

async function load() {
  list.value = await http.get('/classes')
  majors.value = await http.get('/majors')
}

function resetForm(data = emptyForm()) {
  Object.keys(form).forEach(k => delete form[k])
  Object.assign(form, JSON.parse(JSON.stringify(data)))
}
function openCreate() { resetForm(); visible.value = true }
function openEdit(row) {
  resetForm({ ...row, majorId: row.major?.mId || '' })
  visible.value = true
}

async function save() {
  const data = { ...form }
  if (form.majorId) data.major = { mId: form.majorId }
  if (form.clId) await http.put(`/classes/${form.clId}`, data)
  else await http.post('/classes', data)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(id) {
  await ElMessageBox.confirm('确定删除该班级吗？', '确认删除', { type: 'warning' })
  await http.delete(`/classes/${id}`)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>
