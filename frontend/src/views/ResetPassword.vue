<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-left">
        <h1>大学生学籍管理系统</h1>
      </div>
      <div class="login-form">
        <h2>重置密码</h2>
        <el-form :model="form" label-position="top" @keyup.enter="submit">
          <el-form-item label="账号">
            <el-input v-model="form.username" disabled />
          </el-form-item>
          <el-form-item label="验证码">
            <div class="captcha-row">
              <el-input v-model="form.captcha" placeholder="请输入验证码" style="flex:1" />
              <span class="captcha-code" @click="refreshCaptcha">{{ captchaCode }}</span>
            </div>
            <p class="captcha-tip">点击验证码可刷新，输入不区分大小写</p>
          </el-form-item>
          <el-form-item label="新密码">
            <el-input v-model="form.newPassword" type="password" show-password placeholder="6-20位，必须包含字母和数字" />
          </el-form-item>
          <el-form-item label="确认密码">
            <el-input v-model="form.confirmPassword" type="password" show-password placeholder="再次输入新密码" />
          </el-form-item>
          <el-button type="primary" class="full" :loading="loading" @click="submit">重置密码</el-button>
        </el-form>
        <p class="tip"><el-link type="primary" @click="router.push('/login')">返回登录</el-link></p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import http from '../api/http'

const router = useRouter()
const auth = useAuthStore()
const loading = ref(false)
const form = reactive({ username: '', captcha: '', newPassword: '', confirmPassword: '' })

// 生成随机验证码（字母+数字）
const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789'
const captchaCode = ref('')

function generateCaptcha() {
  let code = ''
  for (let i = 0; i < 4; i++) {
    code += chars.charAt(Math.floor(Math.random() * chars.length))
  }
  captchaCode.value = code
}

function refreshCaptcha() {
  generateCaptcha()
  form.captcha = ''
}

onMounted(() => {
  generateCaptcha()
  if (auth.user?.wId) {
    form.username = auth.user.wId
  }
})

const passwordRegex = /^(?=.*[a-zA-Z])(?=.*\d)[a-zA-Z\d]{6,20}$/

async function submit() {
  if (!form.username) { ElMessage.warning('账号不能为空'); return }
  if (!form.captcha) { ElMessage.warning('请输入验证码'); return }
  if (form.captcha.toLowerCase() !== captchaCode.value.toLowerCase()) {
    ElMessage.error('验证码错误')
    refreshCaptcha()
    return
  }
  if (!form.newPassword) { ElMessage.warning('请输入新密码'); return }
  if (!passwordRegex.test(form.newPassword)) {
    ElMessage.warning('密码须为6-20位，且包含字母和数字')
    return
  }
  if (form.newPassword !== form.confirmPassword) {
    ElMessage.warning('两次密码不一致')
    return
  }

  loading.value = true
  try {
    await http.post('/auth/reset-password', {
      username: form.username,
      newPassword: form.newPassword
    })
    ElMessage.success('密码重置成功，请重新登录')
    auth.logout()
    router.push('/login')
  } catch (e) {
    ElMessage.error('重置失败：' + (e.response?.data?.message || e.message || '未知错误'))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.captcha-row {
  display: flex;
  gap: 12px;
  align-items: center;
  width: 100%;
}
.captcha-code {
  display: inline-block;
  width: 100px;
  height: 38px;
  line-height: 38px;
  text-align: center;
  background: linear-gradient(135deg, #e8f5e9, #e3f2fd);
  border-radius: 6px;
  font-size: 20px;
  font-weight: bold;
  letter-spacing: 4px;
  color: #144d4b;
  cursor: pointer;
  user-select: none;
  font-family: 'Courier New', monospace;
  border: 1px solid #b3d8ff;
}
.captcha-tip {
  margin: 4px 0 0;
  font-size: 12px;
  color: #909399;
}
</style>
