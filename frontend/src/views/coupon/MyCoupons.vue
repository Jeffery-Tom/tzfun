<template>
  <div class="my-coupons">
    <el-row :gutter="16">
      <el-col v-for="c in list" :key="c.id" :xs="24" :sm="12" :md="8" :lg="6">
        <el-card class="coupon-card" :class="{ used: c.status !== 0 }" shadow="hover">
          <div class="coupon">
            <div class="left">
              <div class="value">{{ faceValue(c) }}</div>
              <div class="cond">{{ condition(c) }}</div>
            </div>
            <div class="right">
              <div class="name">{{ c.templateName }}</div>
              <el-tag :type="statusInfo(c.status).type" size="small">{{ statusInfo(c.status).text }}</el-tag>
              <div class="expire">过期时间 {{ formatTime(c.expireTime).slice(0, 10) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-if="!list.length" description="暂无优惠券，去领券中心看看吧" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { myCoupons } from '../../api/coupon'
import { USER_COUPON_STATUS, formatTime } from '../../utils/const'

const list = ref([])

function faceValue(c) {
  if (c.type === 'DISCOUNT') return `${Number(c.value) * 10}折`
  return `¥${Number(c.value)}`
}

function condition(c) {
  if (c.type === 'FULL_REDUCTION') return `满${Number(c.minSpend)}可用`
  if (c.type === 'DISCOUNT') return `最高减${Number(c.maxDiscount)}元`
  return '无门槛'
}

function statusInfo(s) {
  return USER_COUPON_STATUS[s] || { text: s, type: 'info' }
}

onMounted(async () => {
  try {
    list.value = await myCoupons()
  } catch (e) {
    // 错误已由拦截器提示
  }
})
</script>

<style scoped>
.my-coupons {
  max-width: 1200px;
  margin: 0 auto;
}
.coupon-card {
  margin-bottom: 16px;
}
.coupon-card.used {
  opacity: 0.6;
}
.coupon {
  display: flex;
  gap: 12px;
}
.left {
  min-width: 90px;
  text-align: center;
  color: #f56c6c;
  border-right: 1px dashed #e4e7ed;
  padding-right: 12px;
}
.value {
  font-size: 22px;
  font-weight: 700;
}
.cond {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
.right {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.name {
  font-weight: 600;
  color: #303133;
}
.expire {
  font-size: 12px;
  color: #909399;
}
</style>
