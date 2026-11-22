<template>
  <div class="login-page">
    <div class="left-banner">
      <div class="banner-mask">
        <h1>TzFun 租车平台</h1>
        <p>注册即享多城取还 · 优惠不断</p>
      </div>
    </div>
    <div class="login-panel">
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
        </el-form>
        <div class="foot">
          <span class="tip">已有账号？</span>
          <el-button text type="primary" @click="router.push('/login')">去登录</el-button>
        </div>
      </el-card>
    </div>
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
    // 错误已由拦截器提示
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
}
.left-banner {
  flex: 1;
  background: url('https://images.unsplash.com/photo-1494976388531-d1058494cdd8?w=1600&q=80') center/cover no-repeat;
}
.banner-mask {
  width: 100%;
  height: 100%;
  min-height: 100vh;
  background: rgba(0, 0, 0, 0.45);
  color: #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 0 40px;
  text-align: center;
}
.banner-mask h1 {
  font-size: 40px;
  margin: 0 0 16px;
}
.banner-mask p {
  font-size: 18px;
  opacity: 0.9;
  margin: 0;
}
.login-panel {
  width: 460px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
}
.login-card {
  width: 360px;
  border: none;
  box-shadow: none;
}
.title {
  margin: 0 0 24px;
  color: #303133;
}
.submit {
  width: 100%;
}
.foot {
  margin-top: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}
.tip {
  color: #909399;
}
</style>
