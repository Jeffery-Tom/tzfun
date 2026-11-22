<template>
  <div class="login-page">
    <el-card class="login-card">
      <h2 class="title">TzFun 租车平台</h2>
      <p class="subtitle">欢迎回来，请登录</p>
      <el-form :model="form" @keyup.enter="onLogin">
        <el-form-item>
          <el-input v-model="form.username" placeholder="用户名" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password />
        </el-form-item>
        <el-button type="primary" size="large" class="submit" :loading="loading" @click="onLogin">
          登录
        </el-button>
        <div class="foot">
          <el-button text type="primary" @click="router.push('/register')">没有账号？去注册</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../api/user'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

async function onLogin() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const data = await login({ username: form.username, password: form.password })
    userStore.setLogin(data)
    ElMessage.success('登录成功')
    router.push('/home')
  } catch (e) {
    // 错误已由拦截器统一提示
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #e0ecff 0%, #f5f7fa 100%);
}
.login-card {
  width: 380px;
  padding: 12px 8px;
}
.title {
  margin: 0 0 4px;
  text-align: center;
  color: #303133;
}
.subtitle {
  margin: 0 0 24px;
  text-align: center;
  color: #909399;
  font-size: 14px;
}
.submit {
  width: 100%;
}
.foot {
  margin-top: 8px;
  text-align: center;
}
</style>
