<template>
  <div class="coupon-center">
    <el-row :gutter="16">
      <el-col v-for="c in list" :key="c.id" :xs="24" :sm="12" :md="8" :lg="6">
        <el-card class="coupon-card" shadow="hover">
          <div class="coupon">
            <div class="left">
              <div class="value">{{ faceValue(c) }}</div>
              <div class="cond">{{ condition(c) }}</div>
            </div>
            <div class="right">
              <div class="name">{{ c.name }}</div>
              <div class="valid">有效期至 {{ formatTime(c.useEnd).slice(0, 10) }}</div>
              <div class="remain">剩余 {{ c.totalCount - c.claimedCount }} 张</div>
              <el-button v-if="c.seckill === 1" type="danger" size="small" @click="seckill(c)">秒杀抢券</el-button>
              <el-button v-else type="primary" size="small" @click="claim(c)">立即领取</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-if="!list.length" description="暂无可领优惠券" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listTemplates, claimCoupon, seckillCoupon } from '../../api/coupon'
import { formatTime } from '../../utils/const'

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

async function claim(c) {
  try {
    await claimCoupon(c.id)
    ElMessage.success('领取成功')
    load()
  } catch (e) {
    // 错误已由拦截器提示
  }
}

async function seckill(c) {
  try {
    await seckillCoupon(c.id)
    ElMessage.success('抢券成功')
    load()
  } catch (e) {
    // 错误已由拦截器提示
  }
}

async function load() {
  try {
    list.value = await listTemplates()
  } catch (e) {
    // 错误已由拦截器提示
  }
}

onMounted(load)
</script>

<style scoped>
.coupon-center {
  max-width: 1200px;
  margin: 0 auto;
}
.coupon-card {
  margin-bottom: 16px;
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
.valid,
.remain {
  font-size: 12px;
  color: #909399;
}
</style>
