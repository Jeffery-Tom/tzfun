<template>
  <div class="admin-page">
    <el-card>
      <template #header>
        <div class="header">
          <span>优惠券模板管理</span>
          <el-button type="primary" size="small" @click="openCreate">新增券模板</el-button>
        </div>
      </template>
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="券名" min-width="140" />
        <el-table-column label="类型" width="80">
          <template #default="{ row }">{{ COUPON_TYPE[row.type] || row.type }}</template>
        </el-table-column>
        <el-table-column label="面值" width="90">
          <template #default="{ row }">{{ faceValue(row) }}</template>
        </el-table-column>
        <el-table-column label="门槛" width="90">
          <template #default="{ row }">满{{ row.minSpend }}</template>
        </el-table-column>
        <el-table-column label="已领/总量" width="100">
          <template #default="{ row }">{{ row.claimedCount }} / {{ row.totalCount }}</template>
        </el-table-column>
        <el-table-column label="秒杀" width="70">
          <template #default="{ row }">
            <el-tag v-if="row.seckill === 1" type="danger" size="small">秒杀</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '上架' : '下架' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="visible" :title="form.id ? '编辑券模板' : '新增券模板'" width="560px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="券名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.type" style="width: 100%">
            <el-option label="满减" value="FULL_REDUCTION" />
            <el-option label="折扣" value="DISCOUNT" />
            <el-option label="立减" value="DIRECT" />
          </el-select>
        </el-form-item>
        <el-form-item label="面值/折扣">
          <el-input-number v-model="form.value" :min="0" :precision="2" :step="0.1" style="width: 100%" />
          <div class="tip">满减/立减填金额，折扣填折扣率（0.8=8折）</div>
        </el-form-item>
        <el-form-item label="最低消费"><el-input-number v-model="form.minSpend" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="折扣封顶"><el-input-number v-model="form.maxDiscount" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="发放总量"><el-input-number v-model="form.totalCount" :min="1" /></el-form-item>
        <el-form-item label="每人限领"><el-input-number v-model="form.perUserLimit" :min="1" /></el-form-item>
        <el-form-item label="领取时间">
          <el-date-picker v-model="form.claimStart" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" placeholder="开始" style="width: 45%" />
          <span style="margin: 0 8px">至</span>
          <el-date-picker v-model="form.claimEnd" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" placeholder="结束" style="width: 45%" />
        </el-form-item>
        <el-form-item label="使用时间">
          <el-date-picker v-model="form.useStart" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" placeholder="开始" style="width: 45%" />
          <span style="margin: 0 8px">至</span>
          <el-date-picker v-model="form.useEnd" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" placeholder="结束" style="width: 45%" />
        </el-form-item>
        <el-form-item label="秒杀券">
          <el-switch v-model="form.seckill" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="上架">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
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
import { adminListTemplates, createTemplate, updateTemplate, deleteTemplate } from '../../api/coupon'
import { COUPON_TYPE } from '../../utils/const'

const list = ref([])
const loading = ref(false)
const visible = ref(false)
const saving = ref(false)
const form = reactive({
  id: null, name: '', type: 'FULL_REDUCTION', value: null, minSpend: 0, maxDiscount: null,
  totalCount: 100, perUserLimit: 1, claimStart: '', claimEnd: '', useStart: '', useEnd: '', seckill: 0, status: 1,
})

function faceValue(row) {
  if (row.type === 'DISCOUNT') return `${Number(row.value) * 10}折`
  return `¥${Number(row.value)}`
}

function fmt(d) {
  const p = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}T${p(d.getHours())}:${p(d.getMinutes())}:${p(d.getSeconds())}`
}

async function load() {
  loading.value = true
  try {
    list.value = await adminListTemplates()
  } catch (e) {
    // 错误已由拦截器提示
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, {
    id: null, name: '', type: 'FULL_REDUCTION', value: null, minSpend: 0, maxDiscount: null,
    totalCount: 100, perUserLimit: 1, claimStart: fmt(new Date()), claimEnd: fmt(new Date(Date.now() + 365 * 86400000)),
    useStart: fmt(new Date()), useEnd: fmt(new Date(Date.now() + 365 * 86400000)), seckill: 0, status: 1,
  })
  visible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id, name: row.name, type: row.type, value: row.value, minSpend: row.minSpend, maxDiscount: row.maxDiscount,
    totalCount: row.totalCount, perUserLimit: row.perUserLimit, claimStart: row.claimStart, claimEnd: row.claimEnd,
    useStart: row.useStart, useEnd: row.useEnd, seckill: row.seckill, status: row.status,
  })
  visible.value = true
}

async function save() {
  if (!form.name || !form.type || form.value === null) {
    ElMessage.warning('请填写券名、类型和面值')
    return
  }
  saving.value = true
  try {
    if (form.id) await updateTemplate({ ...form })
    else await createTemplate({ ...form })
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
    await ElMessageBox.confirm(`确认删除券模板「${row.name}」？`, '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  try {
    await deleteTemplate(row.id)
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
.tip {
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
}
</style>
