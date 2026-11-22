<template>
  <div class="user-center">
    <el-card>
      <template #header>
        <span>个人中心</span>
      </template>
      <div v-if="user" class="profile">
        <el-avatar :size="80" :src="user.avatar || undefined" class="avatar">
          {{ (user.name || user.username || '用').slice(0, 1) }}
        </el-avatar>
        <el-descriptions :column="2" border class="desc">
          <el-descriptions-item label="用户名">{{ user.username }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ user.name || '-' }}</el-descriptions-item>
          <el-descriptions-item label="角色">
            <el-tag :type="roleInfo.type">{{ roleInfo.text }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="手机号">{{ user.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="驾照号">{{ user.licenseNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="身份证号">{{ user.idcardNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ formatTime(user.createTime) }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <el-skeleton v-else :rows="4" animated />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getUserInfo } from '../../api/user'
import { ROLE, formatTime } from '../../utils/const'

const user = ref(null)

const roleInfo = computed(() => ROLE[user.value?.role] || { text: user.value?.role || '-', type: 'info' })

onMounted(async () => {
  try {
    user.value = await getUserInfo()
  } catch (e) {
    // 错误已由拦截器提示
  }
})
</script>

<style scoped>
.user-center {
  max-width: 800px;
  margin: 0 auto;
}
.profile {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
}
.avatar {
  background: #409eff;
  font-size: 28px;
}
.desc {
  width: 100%;
}
</style>
