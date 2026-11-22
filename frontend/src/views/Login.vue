<template>
  <div class="login-page">
    <div class="left-banner">
      <div class="banner-mask">
        <h1>TzFun 租车平台</h1>
        <p>自营车队 · 多城门店 · 便捷取还</p>
      </div>
    </div>
    <div class="login-panel">
      <el-card class="login-card">
        <h2 class="title">欢迎登录</h2>
        <el-form :model="form" @keyup.enter="onLogin">
          <el-form-item>
            <el-input v-model="form.username" placeholder="用户名" size="large" />
          </el-form-item>
          <el-form-item>
            <el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password />
          </el-form-item>
          <el-form-item>
            <div class="captcha-row">
              <el-input v-model="form.captchaCode" placeholder="验证码" size="large" />
              <img v-if="captchaImg" :src="captchaImg" class="captcha-img" title="点击刷新" @click="refreshCaptcha" />
            </div>
          </el-form-item>
          <el-button type="primary" size="large" class="submit" :loading="loading" @click="onLogin">
            登录
          </el-button>
        </el-form>
        <div class="foot">
          <span class="tip">没有账号？</span>
          <el-button text type="primary" @click="router.push('/register')">立即注册</el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, getCaptcha } from '../api/user'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const captchaImg = ref('')
const form = reactive({ username: '', password: '', captchaKey: '', captchaCode: '' })

async function refreshCaptcha() {
  try {
    const data = await getCaptcha()
    form.captchaKey = data.captchaKey
    captchaImg.value = data.captchaImg
    form.captchaCode = ''
  } catch (e) {
    // 错误已由拦截器提示
  }
}

async function onLogin() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  if (!form.captchaCode) {
    ElMessage.warning('请输入验证码')
    return
  }
  loading.value = true
  try {
    const data = await login({ ...form })
    userStore.setLogin(data)
    ElMessage.success('登录成功')
    router.push('/home')
  } catch (e) {
    refreshCaptcha()
  } finally {
    loading.value = false
  }
}

onMounted(refreshCaptcha)
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
}
.left-banner {
  flex: 1;
  background: url('https://images.unsplash.com/photo-1503376780353-7e6692767b70?w=1600&q=80') center/cover no-repeat;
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
.captcha-row {
  display: flex;
  gap: 8px;
  width: 100%;
}
.captcha-img {
  width: 110px;
  height: 40px;
  border-radius: 4px;
  cursor: pointer;
  border: 1px solid #e4e7ed;
  flex-shrink: 0;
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
