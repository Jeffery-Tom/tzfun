<template>
  <el-container class="layout">
    <el-header class="header">
      <div class="logo" @click="router.push('/home')">TzFun 租车平台</div>
      <el-menu mode="horizontal" :default-active="activePath" router class="menu" :ellipsis="false">
        <el-menu-item index="/home">首页</el-menu-item>
        <el-menu-item index="/car">选车</el-menu-item>
        <el-menu-item index="/order/list">我的订单</el-menu-item>
        <el-menu-item index="/coupon">领券中心</el-menu-item>
        <el-menu-item index="/my-coupons">我的卡包</el-menu-item>
        <el-sub-menu v-if="userStore.isAdmin" index="admin">
          <template #title>管理端</template>
          <el-menu-item index="/admin/store">门店管理</el-menu-item>
          <el-menu-item index="/admin/carType">车型管理</el-menu-item>
          <el-menu-item index="/admin/car">车辆管理</el-menu-item>
          <el-menu-item index="/admin/coupon">券模板管理</el-menu-item>
        </el-sub-menu>
      </el-menu>
      <el-dropdown v-if="userStore.isLogin" @command="onCommand">
        <span class="user">
          {{ userStore.name || '用户' }}
          <el-icon><ArrowDown /></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="center">个人中心</el-dropdown-item>
            <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </el-header>
    <el-main class="main">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { logout as logoutApi } from '../api/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activePath = computed(() => route.path)

async function onCommand(cmd) {
  if (cmd === 'center') {
    router.push('/user-center')
  } else if (cmd === 'logout') {
    try {
      await logoutApi()
    } catch (e) {
      // token 已失效等，忽略
    }
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  }
}
</script>

<style scoped>
.layout {
  min-height: 100vh;
  background: #f5f7fa;
}
.header {
  display: flex;
  align-items: center;
  gap: 24px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}
.logo {
  font-size: 18px;
  font-weight: 700;
  color: #409eff;
  cursor: pointer;
  white-space: nowrap;
}
.menu {
  flex: 1;
  border-bottom: none;
}
.user {
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  color: #303133;
}
.main {
  padding: 20px;
}
</style>
