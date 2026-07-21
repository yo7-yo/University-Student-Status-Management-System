<template>
  <MainLayout>
    <!-- 学生个人信息 -->
    <el-card v-if="auth.user?.theRole?.rId === 'R003'" class="panel">
      <template #header>个人信息</template>
      <el-form :model="form" label-width="100px" disabled>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="学号">
              <el-input v-model="form.sId" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="姓名">
              <el-input v-model="form.sName" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="性别">
              <el-input v-model="form.sSex" disabled />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="专业">
              <el-input :model-value="form.major?.mName" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="班级">
              <el-input :model-value="form.classInfo?.clName" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="学籍状态">
              <el-tag :type="statusType(form.state)">{{ form.state }}</el-tag>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="入学日期">
              <el-input v-model="form.time" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="出生日期">
              <el-input v-model="form.bornTime" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="身份证号">
              <el-input v-model="form.cardId" disabled />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="政治面貌">
              <el-input v-model="form.face" disabled />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="联系电话">
              <el-input v-model="form.pnum" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="家庭住址">
              <el-input v-model="form.addrress" placeholder="请输入家庭住址" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="宿舍号">
              <el-input v-model="form.dormId" placeholder="请输入宿舍号" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <!-- 异动申请记录（仅学生可见） -->
    <el-card v-if="auth.user?.theRole?.rId === 'R003'" class="panel">
      <template #header>我的异动申请</template>
      <el-table :data="myChanges" border stripe>
        <el-table-column prop="cContent" label="异动类型" width="100" />
        <el-table-column prop="old" label="原状态" width="80" />
        <el-table-column label="新班级" width="120">
          <template #default="scope">
            <span v-if="scope.row.cContent === '转专业'" class="highlight-major">{{ scope.row.student?.classInfo?.clName || '-' }}</span>
            <span v-else>{{ scope.row.student?.classInfo?.clName || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="opinion" label="原因" />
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
        <el-table-column label="申请时间" width="170">
          <template #default="scope">{{ formatTime(scope.row.cTime) }}</template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 证明材料预览对话框 -->
    <el-dialog v-model="proofVisible" title="证明材料" width="600px">
      <el-image :src="proofUrl" fit="contain" style="width: 100%; max-height: 500px;" />
    </el-dialog>

    <!-- 奖惩记录（仅学生可见） -->
    <el-card v-if="auth.user?.theRole?.rId === 'R003'" class="panel">
      <template #header>我的奖惩记录</template>
      <el-table :data="myRewards" border stripe empty-text="暂无奖惩记录">
        <el-table-column prop="pName" label="名称" width="180" />
        <el-table-column prop="pType" label="类型" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.pType === '奖励' ? 'success' : 'danger'">{{ scope.row.pType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="pGrade" label="级别" width="100" />
        <el-table-column prop="plan" label="详情" show-overflow-tooltip />
        <el-table-column label="日期" width="120">
          <template #default="scope">{{ formatDate(scope.row.happenDay) }}</template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 申请编辑权限对话框 -->
  </MainLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import MainLayout from '../components/MainLayout.vue'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const form = ref({})
const myChanges = ref([])
const myRewards = ref([])
const proofVisible = ref(false)
const proofUrl = ref('')

async function loadProfile() {
  if (!auth.user?.wId) return
  form.value = await http.get(`/students/profile/${auth.user.wId}`)
}

async function loadMyChanges() {
  if (!form.value?.sName) return
  const allChanges = await http.get('/status-changes')
  myChanges.value = allChanges.filter(c => c.student?.sName === form.value.sName)
}

async function loadMyRewards() {
  if (!form.value?.sName) return
  const allRewards = await http.get('/rewards')
  myRewards.value = allRewards.filter(r => r.student?.sName === form.value.sName)
}

function statusType(status) {
  const map = { '在籍': 'success', '休学': 'warning', '退学': 'danger', '结业': 'warning', '毕业': 'primary' }
  return map[status] || ''
}

function tagType(status) {
  return status === '已通过' ? 'success' : status === '已驳回' ? 'danger' : 'warning'
}

function formatTime(time) {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

function formatDate(date) {
  if (!date) return '-'
  return new Date(date).toLocaleDateString('zh-CN')
}

function viewProof(imagePath) {
  proofUrl.value = imagePath
  proofVisible.value = true
}

onMounted(async () => {
  await loadProfile()
  loadMyChanges()
  loadMyRewards()
})
</script>

<style scoped>
.panel {
  margin-bottom: 16px;
}
.highlight-major {
  color: #409eff;
  font-weight: bold;
  background: #ecf5ff;
  padding: 2px 8px;
  border-radius: 4px;
}
</style>
