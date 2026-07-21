<template>
  <MainLayout>
    <el-card class="panel">
      <div class="toolbar">
        <el-button type="primary" @click="openCreate">添加专业</el-button>
      </div>

      <el-table :data="list" border stripe>
        <el-table-column prop="mId" label="专业代码" width="120" />
        <el-table-column prop="mName" label="专业名称" />
        <el-table-column prop="belongs" label="所属学院" />
        <el-table-column prop="schYear" label="学制" width="80" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="openEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="remove(scope.row.mId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="visible" :title="form.mId ? '编辑专业' : '添加专业'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="专业代码"><el-input v-model="form.mId" :disabled="!!form.mId" /></el-form-item>
        <el-form-item label="专业名称"><el-input v-model="form.mName" /></el-form-item>
        <el-form-item label="所属学院"><el-input v-model="form.belongs" /></el-form-item>
        <el-form-item label="学制"><el-input-number v-model="form.schYear" :min="1" :max="10" /></el-form-item>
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
const emptyForm = () => ({ mId: '', mName: '', belongs: '', schYear: 4 })
const form = reactive(emptyForm())

async function load() {
  list.value = await http.get('/majors')
}

function resetForm(data = emptyForm()) {
  Object.keys(form).forEach(k => delete form[k])
  Object.assign(form, JSON.parse(JSON.stringify(data)))
}
function openCreate() { resetForm(); visible.value = true }
function openEdit(row) { resetForm(row); visible.value = true }

async function save() {
  if (form.mId) await http.put(`/majors/${form.mId}`, form)
  else await http.post('/majors', form)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(id) {
  await ElMessageBox.confirm('确定删除该专业吗？', '确认删除', { type: 'warning' })
  await http.delete(`/majors/${id}`)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>
