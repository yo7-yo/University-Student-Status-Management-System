<template>
  <MainLayout>
    <el-card class="panel">
      <template #header>毕业管理</template>

      <div v-if="loading" class="loading">
        <el-skeleton :rows="5" animated />
      </div>

      <div v-else-if="!graduation" class="empty-state">
        <el-empty description="无">
          <template #image>
            <el-icon :size="60" color="#c0c4cc"><Trophy /></el-icon>
          </template>
          <p class="empty-desc">暂无毕业信息</p>
        </el-empty>
      </div>

      <div v-else class="graduation-info">
        <!-- 状态卡片 -->
        <el-alert
          :title="statusTitle"
          :type="statusType"
          :closable="false"
          show-icon
          class="status-alert"
        />

        <!-- 详细信息 -->
        <el-descriptions :column="2" border class="info-table">
          <el-descriptions-item label="毕业编号">{{ graduation.gradId }}</el-descriptions-item>
          <el-descriptions-item label="学号">{{ student?.sId }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ student?.sName }}</el-descriptions-item>
          <el-descriptions-item label="专业">{{ student?.major?.mName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="班级">{{ student?.classInfo?.clName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="学籍状态">
            <el-tag :type="studentStateType">{{ student?.state }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="毕业日期">{{ formatDate(graduation.gradDate) }}</el-descriptions-item>
          <el-descriptions-item label="论文审核状态">
            <el-tag :type="thesisStatusType">{{ graduation.thesisStatus || '待审核' }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="毕业结论">
            <span :class="conclusionClass">{{ graduation.conclusion || '待定' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="毕业审核状态">
            <el-tag :type="statusType" size="large">{{ overallStatus }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item v-if="graduation.diplomaNo" label="证书编号" :span="2">
            <span class="diploma-no">{{ graduation.diplomaNo }}</span>
          </el-descriptions-item>
          <el-descriptions-item v-if="graduation.worker" label="审核人" :span="2">
            {{ graduation.worker.wName }}
          </el-descriptions-item>
        </el-descriptions>

        <!-- 审核说明 -->
        <div v-if="overallStatus === '已通过' && graduation.conclusion === '毕业'" class="tips">
          <h4>温馨提示</h4>
          <ul>
            <li>请妥善保管您的毕业证书编号</li>
            <li>如需补办毕业证明，请联系教务处</li>
            <li>学位证书领取事宜请关注学院通知</li>
          </ul>
        </div>

        <div v-if="overallStatus === '待审核'" class="tips info">
          <h4>审核进度</h4>
          <p>您的毕业资格正在审核中，请耐心等待。如有问题请联系教务处。</p>
        </div>
      </div>
    </el-card>
  </MainLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Trophy } from '@element-plus/icons-vue'
import MainLayout from '../components/MainLayout.vue'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const student = ref(null)
const graduation = ref(null)
const loading = ref(true)

// 状态标题
const statusTitle = computed(() => {
  if (!graduation.value) return ''
  const conclusion = graduation.value.conclusion
  if (conclusion === '毕业') return '恭喜您，已通过毕业审核！'
  if (conclusion === '结业') return '您已结业'
  if (conclusion === '未通过') return '毕业审核未通过'
  return '毕业审核'
})

// 总体审核状态（综合论文审核和其他审核）
const overallStatus = computed(() => {
  if (!graduation.value) return '待审核'
  const thesis = graduation.value.thesisStatus
  const check = graduation.value.checkStatus
  if (thesis === '已通过' && check === '已通过') return '已通过'
  if (thesis === '已驳回' || check === '已驳回') return '未通过'
  return '待审核'
})

// 状态类型
const statusType = computed(() => {
  const status = overallStatus.value
  if (status === '已通过') return 'success'
  if (status === '未通过') return 'error'
  return 'warning'
})

// 论文审核状态类型
const thesisStatusType = computed(() => {
  const status = graduation.value?.thesisStatus
  if (status === '已通过') return 'success'
  if (status === '已驳回') return 'error'
  return 'warning'
})

// 学生状态类型
const studentStateType = computed(() => {
  const state = student.value?.state
  if (state === '毕业') return 'success'
  if (state === '在籍') return 'primary'
  if (state === '休学') return 'warning'
  if (state === '退学') return 'danger'
  if (state === '结业') return 'warning'
  return 'info'
})

// 结论样式
const conclusionClass = computed(() => {
  const conclusion = graduation.value?.conclusion
  if (conclusion === '毕业') return 'text-success'
  if (conclusion === '结业') return 'text-warning'
  return ''
})

function formatDate(date) {
  if (!date) return '-'
  return new Date(date).toLocaleDateString('zh-CN')
}

async function loadData() {
  loading.value = true
  try {
    if (!auth.user?.wId) return
    student.value = await http.get(`/students/profile/${auth.user.wId}`)

    if (student.value) {
      const graduations = await http.get('/graduations')
      graduation.value = graduations.find(g => g.student?.sId === student.value.sId) || null
    }
  } catch (e) {
    console.error('加载毕业信息失败', e)
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.panel {
  margin-bottom: 16px;
}
.loading {
  padding: 20px;
}
.empty-state {
  padding: 40px 0;
}
.empty-desc {
  color: #909399;
  margin-top: 10px;
}
.graduation-info {
  max-width: 800px;
}
.status-alert {
  margin-bottom: 24px;
}
.info-table {
  margin-bottom: 24px;
}
.text-success {
  color: #67c23a;
  font-weight: bold;
  font-size: 16px;
}
.text-warning {
  color: #e6a23c;
  font-weight: bold;
  font-size: 16px;
}
.diploma-no {
  font-family: monospace;
  font-size: 14px;
  letter-spacing: 1px;
  color: #409eff;
}
.tips {
  background: #f0f9ff;
  border: 1px solid #b3d8ff;
  border-radius: 8px;
  padding: 16px 20px;
  margin-top: 20px;
}
.tips.info {
  background: #fdf6ec;
  border-color: #f5dab1;
}
.tips h4 {
  margin: 0 0 10px 0;
  color: #303133;
}
.tips ul {
  margin: 0;
  padding-left: 20px;
  color: #606266;
}
.tips li {
  margin-bottom: 5px;
}
</style>
