<template>
  <div class="admin-page">
    <el-card>
      <template #header>
        <div class="header">
          <span>车辆管理</span>
          <div>
            <el-select v-model="filter.storeId" placeholder="按门店筛选" clearable style="width: 150px; margin-right: 8px" @change="load">
              <el-option v-for="s in stores" :key="s.id" :label="s.name" :value="s.id" />
            </el-select>
            <el-select v-model="filter.carTypeId" placeholder="按车型筛选" clearable style="width: 150px; margin-right: 8px" @change="load">
              <el-option v-for="t in types" :key="t.id" :label="t.name" :value="t.id" />
            </el-select>
            <el-button type="primary" size="small" @click="openCreate">新增车辆</el-button>
          </div>
        </div>
      </template>
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="plateNo" label="车牌号" width="120" />
        <el-table-column label="门店" min-width="130">
          <template #default="{ row }">{{ storeName(row.storeId) }}</template>
        </el-table-column>
        <el-table-column label="车型" min-width="130">
          <template #default="{ row }">{{ typeName(row.carTypeId) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }"><el-tag :type="statusInfo(row.status).type">{{ row.status }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="visible" :title="form.id ? '编辑车辆' : '新增车辆'" width="460px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="门店">
          <el-select v-model="form.storeId" style="width: 100%">
            <el-option v-for="s in stores" :key="s.id" :label="`${s.city}·${s.name}`" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="车型">
          <el-select v-model="form.carTypeId" style="width: 100%">
            <el-option v-for="t in types" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="车牌号"><el-input v-model="form.plateNo" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="在库" value="在库" />
            <el-option label="出租中" value="出租中" />
            <el-option label="维护" value="维护" />
          </el-select>
        </el-form-item>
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
import { carList, createCar, updateCar, deleteCar, storeList, carTypeList } from '../../api/car'
import { CAR_STATUS } from '../../utils/const'

const list = ref([])
const stores = ref([])
const types = ref([])
const loading = ref(false)
const visible = ref(false)
const saving = ref(false)
const filter = reactive({ storeId: null, carTypeId: null })
const form = reactive({ id: null, storeId: null, carTypeId: null, plateNo: '', status: '在库' })

function storeName(id) {
  return stores.value.find((s) => s.id === id)?.name || '-'
}
function typeName(id) {
  return types.value.find((t) => t.id === id)?.name || '-'
}
function statusInfo(s) {
  return CAR_STATUS[s] || { text: s, type: 'info' }
}

async function load() {
  loading.value = true
  try {
    list.value = await carList({ storeId: filter.storeId, carTypeId: filter.carTypeId })
  } catch (e) {
    // 错误已由拦截器提示
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, { id: null, storeId: null, carTypeId: null, plateNo: '', status: '在库' })
  visible.value = true
}

function openEdit(row) {
  Object.assign(form, { id: row.id, storeId: row.storeId, carTypeId: row.carTypeId, plateNo: row.plateNo, status: row.status })
  visible.value = true
}

async function save() {
  if (!form.storeId || !form.carTypeId || !form.plateNo) {
    ElMessage.warning('请填写门店、车型和车牌号')
    return
  }
  saving.value = true
  try {
    if (form.id) await updateCar({ ...form })
    else await createCar({ ...form })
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
    await ElMessageBox.confirm(`确认删除车辆「${row.plateNo}」？`, '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  try {
    await deleteCar(row.id)
    ElMessage.success('已删除')
    load()
  } catch (e) {
    // 错误已由拦截器提示
  }
}

onMounted(async () => {
  load()
  try {
    stores.value = await storeList()
    types.value = await carTypeList()
  } catch (e) {
    // 错误已由拦截器提示
  }
})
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
