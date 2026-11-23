<template>
  <div class="car-list">
    <el-card class="filter-card">
      <el-form inline>
        <el-form-item label="车型">
          <el-select v-model="query.carTypeId" placeholder="全部车型" clearable style="width: 170px">
            <el-option v-for="t in types" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="门店">
          <el-select v-model="query.storeId" placeholder="选择门店" style="width: 190px">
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
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="search">查询</el-button>
          <el-button v-if="searched" @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <div v-if="searched && !displayList.length" class="empty">
      <el-empty description="该时段暂无可用车辆" />
    </div>
    <el-row v-else :gutter="16" class="list">
      <el-col v-for="item in displayList" :key="item.carTypeId" :xs="24" :sm="12" :md="8" :lg="6">
        <el-card class="car-card" shadow="hover">
          <el-image :src="typeMap[item.carTypeId]?.image" fit="cover" class="car-img">
            <template #error>
              <div class="img-error"><el-icon><Picture /></el-icon></div>
            </template>
          </el-image>
          <div class="car-info">
            <div class="brand">{{ item.brand }}</div>
            <div class="name">{{ item.name }}</div>
            <div class="meta">{{ typeMap[item.carTypeId]?.seats || '-' }}座 · {{ typeMap[item.carTypeId]?.transmission || '-' }}</div>
            <div class="bottom">
              <span class="price">¥{{ fmtMoney(item.dailyPrice) }}<span class="unit">/天</span></span>
              <span v-if="item.available !== null && item.available !== undefined" class="avail">可租 {{ item.available }} 辆</span>
            </div>
            <el-button type="primary" class="book-btn" @click="book(item)">{{ searched ? '立即预订' : '去下单' }}</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'
import { storeList, carTypeList, available } from '../../api/car'
import { fmtMoney } from '../../utils/const'

const router = useRouter()
const route = useRoute()
const stores = ref([])
const types = ref([])
const dateRange = ref(null)
const list = ref([])
const searched = ref(false)
const loading = ref(false)
const query = reactive({ storeId: null, carTypeId: null })

const typeMap = computed(() => Object.fromEntries(types.value.map((t) => [t.id, t])))

// 未筛选时默认展示全部车型；筛选后展示可用车型
const displayList = computed(() => {
  if (!searched.value) {
    return types.value.map((t) => ({
      carTypeId: t.id, name: t.name, brand: t.brand, dailyPrice: t.dailyPrice, available: null,
    }))
  }
  return list.value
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

async function search() {
  if (!query.storeId) {
    ElMessage.warning('请选择门店')
    return
  }
  if (!dateRange.value || dateRange.value.length !== 2) {
    ElMessage.warning('请选择用车日期')
    return
  }
  loading.value = true
  try {
    list.value = await available({
      storeId: query.storeId,
      carTypeId: query.carTypeId || undefined,
      start: dateRange.value[0],
      end: dateRange.value[1],
    })
    searched.value = true
  } catch (e) {
    // 错误已由拦截器提示
  } finally {
    loading.value = false
  }
}

function reset() {
  searched.value = false
  query.storeId = null
  query.carTypeId = null
  list.value = []
}

function book(item) {
  const q = { carTypeId: item.carTypeId }
  if (searched.value) {
    q.storeId = item.storeId
    q.start = dateRange.value[0]
    q.end = dateRange.value[1]
  }
  router.push({ path: '/order/create', query: q })
}

onMounted(async () => {
  const today = new Date()
  const tomorrow = new Date(Date.now() + 86400000)
  dateRange.value = [fmtDate(today), fmtDate(tomorrow)]
  try {
    stores.value = await storeList()
    types.value = await carTypeList()
    // 从首页点车型进入时预选车型
    if (route.query.carTypeId) {
      query.carTypeId = Number(route.query.carTypeId)
    }
  } catch (e) {
    // 错误已由拦截器提示
  }
})
</script>

<style scoped>
.car-list {
  max-width: 1200px;
  margin: 0 auto;
}
.filter-card {
  margin-bottom: 16px;
}
.empty {
  margin-top: 40px;
}
.list {
  margin-top: 4px;
}
.car-card {
  margin-bottom: 16px;
}
.car-img {
  width: 100%;
  height: 150px;
  border-radius: 4px;
}
.img-error {
  width: 100%;
  height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #c0c4cc;
  font-size: 40px;
}
.car-info {
  padding-top: 10px;
}
.brand {
  font-size: 13px;
  color: #909399;
}
.name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 2px 0 4px;
}
.meta {
  font-size: 12px;
  color: #c0c4cc;
  margin-bottom: 8px;
}
.bottom {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 10px;
}
.price {
  color: #f56c6c;
  font-size: 20px;
  font-weight: 700;
}
.unit {
  font-size: 12px;
  color: #909399;
  font-weight: 400;
}
.avail {
  font-size: 12px;
  color: #67c23a;
}
.book-btn {
  width: 100%;
}
</style>
