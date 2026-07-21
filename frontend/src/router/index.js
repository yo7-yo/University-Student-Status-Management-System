import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import Login from '../views/Login.vue'
import Homepage from '../views/Homepage.vue'
import Dashboard from '../views/Dashboard.vue'
import Students from '../views/Students.vue'
import StatusChanges from '../views/StatusChanges.vue'
import Statistics from '../views/Statistics.vue'
import Rewards from '../views/Rewards.vue'
import Users from '../views/Users.vue'
import Profile from '../views/Profile.vue'
import StudentChangeApply from '../views/StudentChangeApply.vue'
import StudentSC from '../views/StudentSC.vue'
import StudentGraduation from '../views/StudentGraduation.vue'
import Majors from '../views/Majors.vue'
import Classes from '../views/Classes.vue'
import Courses from '../views/Courses.vue'
import SC from '../views/SC.vue'
import Graduations from '../views/Graduations.vue'
import ArchivedStudents from '../views/ArchivedStudents.vue'
import ResetPassword from '../views/ResetPassword.vue'

const routes = [
  { path: '/login', component: Login },
  { path: '/reset-password', component: ResetPassword },
  { path: '/', component: Homepage, meta: { requiresAuth: true } },
  { path: '/dashboard', component: Dashboard, meta: { requiresAuth: true } },
  { path: '/students', component: Students, meta: { requiresAuth: true } },
  { path: '/changes', component: StatusChanges, meta: { requiresAuth: true } },
  { path: '/statistics', component: Statistics, meta: { requiresAuth: true } },
  { path: '/rewards', component: Rewards, meta: { requiresAuth: true } },
  { path: '/users/student', component: Users, meta: { requiresAuth: true } },
  { path: '/users/teacher', component: Users, meta: { requiresAuth: true } },
  { path: '/users/admin', component: Users, meta: { requiresAuth: true } },
  { path: '/profile', component: Profile, meta: { requiresAuth: true } },
  { path: '/student-change-apply', component: StudentChangeApply, meta: { requiresAuth: true } },
  { path: '/student-sc', component: StudentSC, meta: { requiresAuth: true } },
  { path: '/student-graduation', component: StudentGraduation, meta: { requiresAuth: true } },
  { path: '/majors', component: Majors, meta: { requiresAuth: true } },
  { path: '/classes', component: Classes, meta: { requiresAuth: true } },
  { path: '/courses', component: Courses, meta: { requiresAuth: true } },
  { path: '/sc', component: SC, meta: { requiresAuth: true } },
  { path: '/graduations', component: Graduations, meta: { requiresAuth: true } },
  { path: '/archived', component: ArchivedStudents, meta: { requiresAuth: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.token) return '/login'
  if (to.path === '/login' && auth.token) {
    if (auth.user?.theRole?.rId === 'R003') return '/profile'
    if (auth.user?.theRole?.rId === 'R001') return '/students'
    return '/'
  }
  if (to.path === '/' && auth.user?.theRole?.rId === 'R003') {
    return '/profile'
  }
  if (to.path === '/' && auth.user?.theRole?.rId === 'R001') {
    return '/students'
  }
})

export default router
