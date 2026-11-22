<template>
  <div class="home">
    <el-card class="banner">
      <h2>欢迎使用 TzFun 租车平台</h2>
      <p>自营车队 · 多城门店 · 便捷取还</p>
      <p class="tip">选车、下单、优惠券等功能随模块逐步开放…</p>
    </el-card>
  </div>
</template>

<script setup>
// 模块0 占位首页，选车入口在模块2 补充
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
.tip {
  color: #c0c4cc;
  font-size: 13px;
}
</style>
