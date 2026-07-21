<template>
  <MainLayout>
    <el-card class="panel">
      <div class="toolbar">
        <el-button type="primary" @click="openCreate">添加课程</el-button>
      </div>

      <el-table :data="list" border stripe>
        <el-table-column prop="cId" label="课程号" width="120" />
        <el-table-column prop="cName" label="课程名" />
        <el-table-column prop="credit" label="学分" width="80" />
        <el-table-column prop="cType" label="课程性质" width="120" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="openEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="remove(scope.row.cId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="visible" :title="form.cId ? '编辑课程' : '添加课程'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="课程号"><el-input v-model="form.cId" :disabled="!!form.cId" /></el-form-item>
        <el-form-item label="课程名"><el-input v-model="form.cName" /></el-form-item>
        <el-form-item label="学分"><el-input-number v-model="form.credit" :min="0" :max="20" :step="0.5" /></el-form-item>
        <el-form-item label="课程性质">
          <el-select v-model="form.cType" placeholder="选择课程性质">
            <el-option label="必修" value="必修" />
            <el-option label="选修" value="选修" />
            <el-option label="公选" value="公选" />
          </el-select>
        </el-form-item>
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
const visible = ref(false)
const emptyForm = () => ({ cId: '', cName: '', credit: 0, cType: '必修' })
const form = reactive(emptyForm())

async function load() {
  list.value = await http.get('/courses')
}

function resetForm(data = emptyForm()) {
  Object.keys(form).forEach(k => delete form[k])
  Object.assign(form, JSON.parse(JSON.stringify(data)))
}
function openCreate() { resetForm(); visible.value = true }
function openEdit(row) { resetForm(row); visible.value = true }

async function save() {
  if (form.cId) await http.put(`/courses/${form.cId}`, form)
  else await http.post('/courses', form)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(id) {
  await ElMessageBox.confirm('确定删除该课程吗？', '确认删除', { type: 'warning' })
  await http.delete(`/courses/${id}`)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>
