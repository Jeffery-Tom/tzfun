<template>
  <div class="order-create">
    <el-card>
      <template #header><span>确认订单</span></template>
      <div v-if="carType" class="content">
        <div class="car-row">
          <el-image :src="carType.image" fit="cover" class="car-img">
            <template #error>
              <div class="img-error"><el-icon><Picture /></el-icon></div>
            </template>
          </el-image>
          <div class="car-meta">
            <div class="name">{{ carType.name }}</div>
            <div class="brand">{{ carType.brand }} · {{ carType.seats }}座 · {{ carType.transmission }}</div>
            <div class="price">¥{{ fmtMoney(carType.dailyPrice) }}<span class="unit">/天</span></div>
          </div>
        </div>
        <el-form label-width="90px">
          <el-form-item label="取车门店">
            <el-select v-model="form.storeId" placeholder="选择门店" style="width: 100%">
              <el-option v-for="s in stores" :key="s.id" :label="`${s.city} · ${s.name}`" :value="s.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="用车日期">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              value-format="YYYY-MM-DD"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              :disabled-date="disabledDate"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="租期">
            <span v-if="days > 0">{{ days }} 天</span>
            <span v-else class="hint">请选择用车日期</span>
          </el-form-item>
          <el-form-item label="订单总额">
            <span class="total">¥{{ fmtMoney(total) }}</span>
          </el-form-item>
        </el-form>
        <el-button type="primary" size="large" class="submit" :loading="loading" @click="submit">
          确认下单
        </el-button>
      </div>
      <el-skeleton v-else :rows="6" animated />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'
import { storeList, carTypeList } from '../../api/car'
import { createOrder } from '../../api/order'
import { fmtMoney } from '../../utils/const'

const router = useRouter()
const route = useRoute()
const stores = ref([])
const types = ref([])
const loading = ref(false)
const dateRange = ref(null)
const form = reactive({ storeId: null })

const carTypeId = Number(route.query.carTypeId)

const carType = computed(() => types.value.find((t) => t.id === carTypeId))

const days = computed(() => {
  if (!dateRange.value || dateRange.value.length !== 2) return 0
  const s = new Date(dateRange.value[0] + 'T00:00:00')
  const e = new Date(dateRange.value[1] + 'T00:00:00')
  return Math.round((e - s) / 86400000) + 1
})

const total = computed(() => {
  if (!carType.value || !days.value) return 0
  return Number(carType.value.dailyPrice) * days.value
})

function fmtDate(d) {
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}

function disabledDate(d) {
  return d < new Date(new Date().toDateString())
}

async function submit() {
  if (!form.storeId) {
    ElMessage.warning('请选择取车门店')
    return
  }
  if (!dateRange.value || dateRange.value.length !== 2) {
    ElMessage.warning('请选择用车日期')
    return
  }
  loading.value = true
  try {
    const order = await createOrder({
      storeId: form.storeId,
      carTypeId,
      startTime: `${dateRange.value[0]}T09:00:00`,
      endTime: `${dateRange.value[1]}T18:00:00`,
    })
    router.push({
      path: '/pay',
      query: { orderId: order.id, orderNo: order.orderNo, amount: order.payAmount },
    })
  } catch (e) {
    // 错误已由拦截器提示
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  const today = new Date()
  const tomorrow = new Date(Date.now() + 86400000)
  dateRange.value = [fmtDate(today), fmtDate(tomorrow)]
  try {
    stores.value = await storeList()
    types.value = await carTypeList()
    // 从选车页跳转时预填门店与日期
    if (route.query.storeId) form.storeId = Number(route.query.storeId)
    if (route.query.start && route.query.end) dateRange.value = [route.query.start, route.query.end]
  } catch (e) {
    // 错误已由拦截器提示
  }
})
</script>

<style scoped>
.order-create {
  max-width: 720px;
  margin: 0 auto;
}
.car-row {
  display: flex;
  gap: 16px;
  align-items: center;
  margin-bottom: 20px;
}
.car-img {
  width: 200px;
  height: 120px;
  border-radius: 6px;
}
.img-error {
  width: 200px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #c0c4cc;
  font-size: 40px;
}
.car-meta .name {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}
.car-meta .brand {
  color: #909399;
  margin: 6px 0;
}
.car-meta .price {
  color: #f56c6c;
  font-size: 18px;
  font-weight: 700;
}
.unit {
  font-size: 12px;
  color: #909399;
  font-weight: 400;
}
.hint {
  color: #c0c4cc;
}
.total {
  color: #f56c6c;
  font-size: 22px;
  font-weight: 700;
}
.submit {
  width: 100%;
}
</style>
