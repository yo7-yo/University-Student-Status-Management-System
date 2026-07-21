<template>
  <el-container class="layout">
    <el-aside width="230px" class="aside">
      <div class="brand">
        <div class="brand-icon">学</div>
        <div>
          <h2>学籍管理系统</h2>
          <p>Student Status</p>
        </div>
      </div>
      <el-menu router :default-active="$route.path" background-color="#144d4b" text-color="#d0e8e7" active-text-color="#ffffff">
        <!-- 管理员：学生管理、教务人员管理、管理员管理 -->
        <template v-if="auth.user?.theRole?.rId === 'R001'">
          <el-menu-item index="/students"><el-icon><User /></el-icon><span>学生管理</span></el-menu-item>
          <el-menu-item index="/users/teacher"><el-icon><UserFilled /></el-icon><span>教务人员管理</span></el-menu-item>
          <el-menu-item index="/users/admin"><el-icon><Avatar /></el-icon><span>管理员管理</span></el-menu-item>
        </template>
        <!-- 教务人员：学生管理、异动、奖惩、毕业 -->
        <template v-else-if="auth.user?.theRole?.rId === 'R002'">
          <el-menu-item index="/"><el-icon><HomeFilled /></el-icon><span>系统首页</span></el-menu-item>
          <el-menu-item index="/students"><el-icon><User /></el-icon><span>学生信息管理</span></el-menu-item>
          <el-menu-item index="/changes"><el-icon><Switch /></el-icon><span>学籍异动管理</span></el-menu-item>
          <el-menu-item index="/statistics"><el-icon><TrendCharts /></el-icon><span>异动统计查询</span></el-menu-item>
          <el-menu-item index="/rewards"><el-icon><Medal /></el-icon><span>奖惩管理</span></el-menu-item>
          <el-menu-item index="/graduations"><el-icon><Trophy /></el-icon><span>毕业管理</span></el-menu-item>
          <el-menu-item index="/archived"><el-icon><FolderOpened /></el-icon><span>归档管理</span></el-menu-item>
        </template>
        <!-- 学生：个人信息、异动申请、选课、毕业管理 -->
        <template v-else-if="auth.user?.theRole?.rId === 'R003'">
          <el-menu-item index="/profile"><el-icon><User /></el-icon><span>个人信息</span></el-menu-item>
          <el-menu-item index="/student-change-apply"><el-icon><Switch /></el-icon><span>异动申请</span></el-menu-item>
          <el-menu-item index="/student-sc"><el-icon><Reading /></el-icon><span>选课学分查询</span></el-menu-item>
          <el-menu-item index="/student-graduation"><el-icon><Trophy /></el-icon><span>毕业管理</span></el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <div class="title-section">
            <h1>{{ title }}</h1>
          </div>
        </div>
        <div class="header-right">
          <div class="header-info">
            <el-badge v-if="auth.user?.theRole?.rId === 'R002'" :value="pendingCounts.totalPending" :hidden="pendingCounts.totalPending === 0" :max="99" class="badge-item">
              <el-icon><Bell /></el-icon>
            </el-badge>
            <span class="time">{{ currentTime }}</span>
          </div>
          <el-dropdown>
            <div class="user-box">
              <el-avatar :size="36" class="user-avatar">{{ (auth.user?.wName || auth.user?.realName || '用').slice(0, 1) }}</el-avatar>
              <div class="user-info">
                <div class="user-name">{{ auth.user?.wName }}</div>
                <div class="user-role">{{ roleText }}</div>
              </div>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/reset-password')"><el-icon><Lock /></el-icon>重置密码</el-dropdown-item>
                <el-dropdown-item @click="logout"><el-icon><SwitchButton /></el-icon>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <slot />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import http from '../api/http'
import { HomeFilled, TrendCharts, User, UserFilled, Avatar, Switch, Medal, Lock, Bell, ArrowDown, SwitchButton, Trophy, EditPen, Reading, FolderOpened } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

// 学生毕业状态
const studentState = ref(null)

// 待办提醒
const pendingCounts = ref({
  pendingChanges: 0,
  pendingGraduations: 0,
  pendingPermissions: 0,
  totalPending: 0
})

async function loadPendingCounts() {
  if (auth.user?.theRole?.rId === 'R002' || auth.user?.theRole?.rId === 'R001') {
    try {
      const data = await http.get('/homepage/pending-counts', { params: { role: auth.user?.theRole?.rId } })
      pendingCounts.value = data
    } catch (e) {
      // 忽略错误
    }
  }
}

async function loadStudentState() {
  if (auth.user?.theRole?.rId === 'R003' && auth.user?.wId) {
    try {
      const student = await http.get(`/students/profile/${auth.user.wId}`)
      studentState.value = student?.state || null
    } catch (e) {
      studentState.value = null
    }
  }
}

const isGraduated = computed(() => studentState.value === '毕业')

const titleMap = {
  '/': '系统首页',
  '/dashboard': '数据总览',
  '/students': '学生信息管理',
  '/changes': '学籍异动管理',
  '/statistics': '异动统计查询',
  '/rewards': '奖惩管理',
  '/users/student': '学生管理',
  '/users/teacher': '教务人员管理',
  '/users/admin': '管理员管理',
  '/profile': '个人信息',
  '/student-change-apply': '异动申请',
  '/student-sc': '选课学分查询',
  '/student-graduation': '毕业管理',
  '/majors': '专业管理',
  '/classes': '班级管理',
  '/courses': '课程管理',
  '/sc': '选课管理',
  '/graduations': '毕业管理',
  '/archived': '归档管理'
}
const title = computed(() => titleMap[route.path] || '大学生学籍管理系统')
const roleText = computed(() => auth.user?.theRole?.rName || auth.user?.theRole?.rId)

const currentTime = ref('')
let timer = null

function updateTime() {
  const now = new Date()
  const hours = String(now.getHours()).padStart(2, '0')
  const minutes = String(now.getMinutes()).padStart(2, '0')
  currentTime.value = `${hours}:${minutes}`
}

onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 60000)
  loadStudentState()
  loadPendingCounts()
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})

function logout() {
  auth.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout {
  height: 100vh;
  overflow: hidden;
}

.badge-item {
  cursor: pointer;
}

.badge-item :deep(.el-badge__content) {
  font-size: 10px;
}

.aside {
  background-color: #144d4b;
  overflow-y: auto;
  height: 100vh;
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 100;
}

.aside::-webkit-scrollbar {
  width: 0;
}

.header {
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 60px;
  margin-left: 230px;
}

.main {
  background-color: #f5f7fa;
  padding: 20px;
  height: calc(100vh - 60px);
  overflow-y: auto;
  margin-left: 230px;
}

.user-info {
  display: flex;
  flex-direction: column;
  margin-left: 8px;
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  line-height: 1.4;
}

.user-role {
  font-size: 12px;
  color: #909399;
  line-height: 1.4;
}
</style>