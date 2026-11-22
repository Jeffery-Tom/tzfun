<template>
  <div class="admin-page">
    <el-card>
      <template #header>
        <div class="header">
          <span>门店管理</span>
          <el-button type="primary" size="small" @click="openCreate">新增门店</el-button>
        </div>
      </template>
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="门店名称" min-width="140" />
        <el-table-column prop="city" label="城市" width="90" />
        <el-table-column prop="address" label="地址" min-width="180" />
        <el-table-column prop="lng" label="经度" width="110" />
        <el-table-column prop="lat" label="纬度" width="110" />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="visible" :title="form.id ? '编辑门店' : '新增门店'" width="480px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="门店名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="城市"><el-input v-model="form.city" /></el-form-item>
        <el-form-item label="地址"><el-input v-model="form.address" /></el-form-item>
        <el-form-item label="经度"><el-input-number v-model="form.lng" :precision="7" :step="0.01" /></el-form-item>
        <el-form-item label="纬度"><el-input-number v-model="form.lat" :precision="7" :step="0.01" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { storeList, createStore, updateStore, deleteStore } from '../../api/car'

const list = ref([])
const loading = ref(false)
const visible = ref(false)
const saving = ref(false)
const form = reactive({ id: null, name: '', city: '', address: '', lng: null, lat: null })

async function load() {
  loading.value = true
  try {
    list.value = await storeList()
  } catch (e) {
    // 错误已由拦截器提示
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, { id: null, name: '', city: '', address: '', lng: null, lat: null })
  visible.value = true
}

function openEdit(row) {
  Object.assign(form, { id: row.id, name: row.name, city: row.city, address: row.address, lng: row.lng, lat: row.lat })
  visible.value = true
}

async function save() {
  if (!form.name || !form.city) {
    ElMessage.warning('请填写门店名称和城市')
    return
  }
  saving.value = true
  try {
    if (form.id) await updateStore({ ...form })
    else await createStore({ ...form })
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } catch (e) {
    // 错误已由拦截器提示
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确认删除门店「${row.name}」？`, '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  try {
    await deleteStore(row.id)
    ElMessage.success('已删除')
    load()
  } catch (e) {
    // 错误已由拦截器提示
  }
}

onMounted(load)
</script>

<style scoped>
.admin-page {
  max-width: 1100px;
  margin: 0 auto;
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>
