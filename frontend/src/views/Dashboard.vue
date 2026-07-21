<template>
  <MainLayout>
    <div class="card-grid">
      <el-card v-for="item in cards" :key="item.label" class="stat-card">
        <p>{{ item.label }}</p>
        <strong>{{ item.value }}</strong>
      </el-card>
    </div>

    <el-card class="panel">
      <template #header>学籍状态分布</template>
      <el-table :data="distribution" border>
        <el-table-column prop="status" label="学籍状态" />
        <el-table-column prop="count" label="人数" />
      </el-table>
    </el-card>
  </MainLayout>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import MainLayout from '../components/MainLayout.vue'
import http from '../api/http'

const summary = ref({})
const cards = computed(() => [
  { label: '学生总数', value: summary.value.studentCount || 0 },
  { label: '异动记录', value: summary.value.changeCount || 0 },
  { label: '待审核异动', value: summary.value.pendingChangeCount || 0 },
  { label: '奖惩记录', value: summary.value.rewardCount || 0 },
  { label: '系统用户', value: summary.value.userCount || 0 }
])
const distribution = computed(() => Object.entries(summary.value.statusDistribution || {}).map(([status, count]) => ({ status, count })))

onMounted(async () => {
  summary.value = await http.get('/dashboard/summary')
})
</script>
