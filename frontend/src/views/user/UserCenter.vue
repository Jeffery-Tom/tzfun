<template>
  <div class="user-center">
    <el-card>
      <template #header>
        <div class="header-row">
          <span>个人中心</span>
          <el-button type="primary" size="small" @click="openEdit">编辑资料</el-button>
        </div>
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

    <el-dialog v-model="editVisible" title="编辑资料" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="驾照号"><el-input v-model="form.licenseNo" /></el-form-item>
        <el-form-item label="身份证号"><el-input v-model="form.idcardNo" /></el-form-item>
        <el-form-item label="头像 URL"><el-input v-model="form.avatar" placeholder="图片链接，可留空" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserInfo, updateUserInfo } from '../../api/user'
import { ROLE, formatTime } from '../../utils/const'

const user = ref(null)
const editVisible = ref(false)
const saving = ref(false)
const form = reactive({ name: '', phone: '', licenseNo: '', idcardNo: '', avatar: '' })

const roleInfo = computed(() => ROLE[user.value?.role] || { text: user.value?.role || '-', type: 'info' })

function openEdit() {
  form.name = user.value?.name || ''
  form.phone = user.value?.phone || ''
  form.licenseNo = user.value?.licenseNo || ''
  form.idcardNo = user.value?.idcardNo || ''
  form.avatar = user.value?.avatar || ''
  editVisible.value = true
}

async function save() {
  saving.value = true
  try {
    await updateUserInfo({ ...form })
    ElMessage.success('保存成功')
    editVisible.value = false
    user.value = await getUserInfo()
  } catch (e) {
    // 错误已由拦截器提示
  } finally {
    saving.value = false
  }
}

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
.header-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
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
