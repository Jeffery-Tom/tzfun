<template>
  <div class="order-create">
    <el-card>
      <template #header><span>确认订单</span></template>
      <div v-if="carType && store" class="content">
        <div class="car-row">
          <el-image :src="carType.image" fit="cover" class="car-img">
            <template #error>
              <div class="img-error"><el-icon><Picture /></el-icon></div>
            </template>
          </el-image>
          <div class="car-meta">
            <div class="name">{{ carType.name }}</div>
            <div class="brand">{{ carType.brand }} · {{ carType.seats }}座 · {{ carType.transmission }}</div>
          </div>
        </div>
        <el-descriptions :column="1" border class="desc">
          <el-descriptions-item label="取车门店">{{ store.name }}（{{ store.city }} · {{ store.address }}）</el-descriptions-item>
          <el-descriptions-item label="取车时间">{{ start }} 09:00</el-descriptions-item>
          <el-descriptions-item label="还车时间">{{ end }} 18:00</el-descriptions-item>
          <el-descriptions-item label="租期">{{ days }} 天</el-descriptions-item>
          <el-descriptions-item label="日租金">¥{{ fmtMoney(carType.dailyPrice) }} / 天</el-descriptions-item>
          <el-descriptions-item label="订单总额">
            <span class="total">¥{{ fmtMoney(total) }}</span>
          </el-descriptions-item>
        </el-descriptions>
        <el-button type="primary" size="large" class="submit" :loading="loading" @click="submit">
          确认下单
        </el-button>
      </div>
      <el-skeleton v-else :rows="6" animated />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Picture } from '@element-plus/icons-vue'
import { storeList, carTypeList } from '../../api/car'
import { createOrder } from '../../api/order'
import { fmtMoney } from '../../utils/const'

const router = useRouter()
const route = useRoute()
const stores = ref([])
const types = ref([])
const loading = ref(false)

const storeId = Number(route.query.storeId)
const carTypeId = Number(route.query.carTypeId)
const start = route.query.start
const end = route.query.end

const store = computed(() => stores.value.find((s) => s.id === storeId))
const carType = computed(() => types.value.find((t) => t.id === carTypeId))

const days = computed(() => {
  const s = new Date(start + 'T00:00:00')
  const e = new Date(end + 'T00:00:00')
  return Math.round((e - s) / 86400000) + 1
})

const total = computed(() => {
  if (!carType.value) return 0
  return Number(carType.value.dailyPrice) * days.value
})

async function submit() {
  loading.value = true
  try {
    const order = await createOrder({
      storeId,
      carTypeId,
      startTime: `${start}T09:00:00`,
      endTime: `${end}T18:00:00`,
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
  try {
    stores.value = await storeList()
    types.value = await carTypeList()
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
  margin-top: 6px;
}
.desc {
  margin-bottom: 20px;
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
