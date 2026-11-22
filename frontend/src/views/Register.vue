<template>
  <div class="login-page">
    <el-card class="login-card">
      <h2 class="title">注册账号</h2>
      <el-form :model="form" @keyup.enter="onRegister">
        <el-form-item>
          <el-input v-model="form.username" placeholder="用户名（3-50 位）" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码（6-100 位）" size="large" show-password />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.name" placeholder="姓名（选填）" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.phone" placeholder="手机号（选填）" size="large" />
        </el-form-item>
        <el-button type="primary" size="large" class="submit" :loading="loading" @click="onRegister">
          注册
        </el-button>
        <div class="foot">
          <el-button text type="primary" @click="router.push('/login')">已有账号？去登录</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '../api/user'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: '', password: '', name: '', phone: '' })

async function onRegister() {
  if (!form.username || !form.password) {
    ElMessage.warning('用户名和密码必填')
    return
  }
  loading.value = true
  try {
    await register(form)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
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
  margin: 0 0 24px;
  text-align: center;
  color: #303133;
}
.submit {
  width: 100%;
}
.foot {
  margin-top: 8px;
  text-align: center;
}
</style>
