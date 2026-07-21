<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-left">
        <h1>大学生学籍管理系统</h1>
      </div>
      <div class="login-form">
        <h2>系统登录</h2>
        <el-form :model="form" label-position="top" @keyup.enter="submit">
          <el-form-item label="工号/学号">
            <el-input v-model="form.username" placeholder="请输入工号或学号" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="form.password" type="password" show-password placeholder="x123456" />
          </el-form-item>
          <el-button type="primary" class="full" :loading="loading" @click="submit">登录</el-button>
        </el-form>
        <p class="tip">默认密码均为：x123456</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

async function submit() {
  loading.value = true
  try {
    await auth.login(form)
    ElMessage.success('登录成功')
    router.push('/')
  } finally {
    loading.value = false
  }
}
</script>
