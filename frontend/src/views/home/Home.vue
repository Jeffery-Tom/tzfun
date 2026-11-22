<template>
  <div class="home">
    <el-card class="banner">
      <h2>欢迎使用 TzFun 租车平台</h2>
      <p>自营车队 · 多城门店 · 便捷取还</p>
      <el-button type="primary" size="large" @click="router.push('/car')">立即选车</el-button>
    </el-card>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<style scoped>
.home {
  max-width: 1100px;
  margin: 0 auto;
}
.banner {
  text-align: center;
  padding: 48px 0;
}
.banner h2 {
  margin: 0 0 8px;
  color: #303133;
}
.banner p {
  margin: 0 0 24px;
  color: #909399;
}
</style>
