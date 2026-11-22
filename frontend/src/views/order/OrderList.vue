<template>
  <div class="order-list">
    <el-card>
      <template #header>
        <div class="header">
          <span>我的订单</span>
          <el-button type="primary" size="small" @click="refresh">刷新</el-button>
        </div>
      </template>
      <el-tabs v-model="activeTab">
        <el-tab-pane v-for="t in tabs" :key="t.key" :label="t.label" :name="t.key" />
      </el-tabs>
      <el-table :data="filteredList" v-loading="loading" empty-text="暂无订单">
        <el-table-column prop="orderNo" label="订单号" min-width="150" />
        <el-table-column label="车型" min-width="130">
          <template #default="{ row }">{{ typeName(row.carTypeId) }}</template>
        </el-table-column>
        <el-table-column label="门店" min-width="120">
          <template #default="{ row }">{{ storeName(row.storeId) }}</template>
        </el-table-column>
        <el-table-column label="用车时间" min-width="220">
          <template #default="{ row }">
            {{ formatTime(row.startTime) }} ~ {{ formatTime(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column label="实付金额" width="110">
          <template #default="{ row }">¥{{ fmtMoney(row.payAmount) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusInfo(row.status).type">{{ statusInfo(row.status).text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING'" size="small" type="primary" @click="goPay(row)">支付</el-button>
            <el-button v-if="row.status === 'CONFIRMED'" size="small" type="success" @click="pickup(row)">取车</el-button>
            <el-button v-if="row.status === 'IN_USE'" size="small" type="warning" @click="openReturn(row)">还车</el-button>
            <el-button v-if="row.status === 'RETURNED'" size="small" type="primary" @click="settle(row)">结算</el-button>
            <el-button v-if="row.status === 'PENDING' || row.status === 'CONFIRMED'" size="small" @click="cancel(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="returnVisible" title="还车" width="420px">
      <el-form label-width="90px">
        <el-form-item label="行驶里程">
          <el-input-number v-model="returnForm.mileage" :min="0" />
        </el-form-item>
        <el-form-item label="车辆损坏">
          <el-switch v-model="returnForm.damaged" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="returnVisible = false">取消</el-button>
        <el-button type="primary" :loading="returning" @click="doReturn">确认还车</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderList, pickupOrder, returnOrder, settleOrder, cancelOrder } from '../../api/order'
import { storeList, carTypeList } from '../../api/car'
import { ORDER_STATUS, fmtMoney, formatTime } from '../../utils/const'

const router = useRouter()
const list = ref([])
const stores = ref([])
const types = ref([])
const loading = ref(false)
const activeTab = ref('ALL')
const returnVisible = ref(false)
const returning = ref(false)
const currentOrder = ref(null)
const returnForm = reactive({ mileage: 0, damaged: false })

const tabs = [
  { key: 'ALL', label: '全部' },
  { key: 'PENDING', label: '待支付' },
  { key: 'CONFIRMED', label: '待取车' },
  { key: 'IN_USE', label: '使用中' },
  { key: 'RETURNED', label: '已还车' },
  { key: 'SETTLED', label: '已结算' },
  { key: 'CANCELLED', label: '已取消' },
]

const filteredList = computed(() => {
  if (activeTab.value === 'ALL') return list.value
  return list.value.filter((o) => o.status === activeTab.value)
})

function statusInfo(s) {
  return ORDER_STATUS[s] || { text: s, type: 'info' }
}
function storeName(id) {
  return stores.value.find((s) => s.id === id)?.name || '-'
}
function typeName(id) {
  return types.value.find((t) => t.id === id)?.name || '-'
}

async function refresh() {
  loading.value = true
  try {
    list.value = await orderList()
  } catch (e) {
    // 错误已由拦截器提示
  } finally {
    loading.value = false
  }
}

function goPay(row) {
  router.push({ path: '/pay', query: { orderId: row.id, orderNo: row.orderNo, amount: row.payAmount } })
}

async function pickup(row) {
  try {
    await ElMessageBox.confirm('确认取车？', '提示', { type: 'info' })
  } catch (e) {
    return
  }
  try {
    await pickupOrder(row.id)
    ElMessage.success('取车成功')
    refresh()
  } catch (e) {
    // 错误已由拦截器提示
  }
}

function openReturn(row) {
  currentOrder.value = row
  returnForm.mileage = 0
  returnForm.damaged = false
  returnVisible.value = true
}

async function doReturn() {
  returning.value = true
  try {
    await returnOrder(currentOrder.value.id, { mileage: returnForm.mileage, damaged: returnForm.damaged })
    ElMessage.success('还车成功')
    returnVisible.value = false
    refresh()
  } catch (e) {
    // 错误已由拦截器提示
  } finally {
    returning.value = false
  }
}

async function settle(row) {
  try {
    await ElMessageBox.confirm('确认结算该订单？', '提示', { type: 'info' })
  } catch (e) {
    return
  }
  try {
    await settleOrder(row.id)
    ElMessage.success('结算成功')
    refresh()
  } catch (e) {
    // 错误已由拦截器提示
  }
}

async function cancel(row) {
  try {
    await ElMessageBox.confirm('确认取消该订单？', '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  try {
    await cancelOrder(row.id)
    ElMessage.success('已取消')
    refresh()
  } catch (e) {
    // 错误已由拦截器提示
  }
}

onMounted(async () => {
  refresh()
  try {
    stores.value = await storeList()
    types.value = await carTypeList()
  } catch (e) {
    // 错误已由拦截器提示
  }
})
</script>

<style scoped>
.order-list {
  max-width: 1100px;
  margin: 0 auto;
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>
