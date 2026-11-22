<template>
  <div class="admin-page">
    <el-card>
      <template #header>
        <div class="header">
          <span>车型管理</span>
          <el-button type="primary" size="small" @click="openCreate">新增车型</el-button>
        </div>
      </template>
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column label="图片" width="90">
          <template #default="{ row }">
            <el-image :src="row.image" fit="cover" style="width: 60px; height: 40px; border-radius: 4px">
              <template #error><div style="text-align:center;line-height:40px;color:#ccc">无图</div></template>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="车型名" min-width="130" />
        <el-table-column prop="brand" label="品牌" width="90" />
        <el-table-column prop="seats" label="座位" width="70" />
        <el-table-column prop="transmission" label="变速箱" width="80" />
        <el-table-column label="日租金" width="100">
          <template #default="{ row }">¥{{ row.dailyPrice }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="visible" :title="form.id ? '编辑车型' : '新增车型'" width="480px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="车型名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="品牌"><el-input v-model="form.brand" /></el-form-item>
        <el-form-item label="座位数"><el-input-number v-model="form.seats" :min="1" :max="20" /></el-form-item>
        <el-form-item label="变速箱">
          <el-select v-model="form.transmission" style="width: 100%">
            <el-option label="自动" value="自动" />
            <el-option label="手动" value="手动" />
          </el-select>
        </el-form-item>
        <el-form-item label="日租金"><el-input-number v-model="form.dailyPrice" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="图片 URL"><el-input v-model="form.image" placeholder="图片链接" /></el-form-item>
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
import { carTypeList, createCarType, updateCarType, deleteCarType } from '../../api/car'

const list = ref([])
const loading = ref(false)
const visible = ref(false)
const saving = ref(false)
const form = reactive({ id: null, name: '', brand: '', seats: 5, transmission: '自动', dailyPrice: null, image: '' })

async function load() {
  loading.value = true
  try {
    list.value = await carTypeList()
  } catch (e) {
    // 错误已由拦截器提示
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, { id: null, name: '', brand: '', seats: 5, transmission: '自动', dailyPrice: null, image: '' })
  visible.value = true
}

function openEdit(row) {
  Object.assign(form, { id: row.id, name: row.name, brand: row.brand, seats: row.seats, transmission: row.transmission, dailyPrice: row.dailyPrice, image: row.image })
  visible.value = true
}

async function save() {
  if (!form.name || !form.brand || !form.dailyPrice) {
    ElMessage.warning('请填写车型名、品牌和日租金')
    return
  }
  saving.value = true
  try {
    if (form.id) await updateCarType({ ...form })
    else await createCarType({ ...form })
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
    await ElMessageBox.confirm(`确认删除车型「${row.name}」？`, '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  try {
    await deleteCarType(row.id)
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
