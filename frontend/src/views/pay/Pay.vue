<template>
  <div class="pay">
    <el-card>
      <template #header><span>订单支付</span></template>
      <div class="content">
        <el-descriptions :column="1" border class="desc">
          <el-descriptions-item label="订单号">{{ orderNo }}</el-descriptions-item>
          <el-descriptions-item label="应付金额">
            <span class="amount">¥{{ fmtMoney(amount) }}</span>
          </el-descriptions-item>
        </el-descriptions>
        <div class="coupon-row">
          <span class="label">使用优惠券</span>
          <el-select v-model="couponId" placeholder="选择优惠券（可选）" clearable style="width: 320px">
            <el-option v-for="c in coupons" :key="c.id" :label="couponLabel(c)" :value="c.id" />
          </el-select>
        </div>
        <el-button type="primary" size="large" class="submit" :loading="loading" @click="pay">
          立即支付
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createPay, payNotify } from '../../api/payment'
import { myCoupons } from '../../api/coupon'
import { fmtMoney } from '../../utils/const'

const router = useRouter()
const route = useRoute()
const orderId = Number(route.query.orderId)
const orderNo = route.query.orderNo
const amount = route.query.amount
const coupons = ref([])
const couponId = ref(null)
const loading = ref(false)

function couponLabel(c) {
  if (c.type === 'DISCOUNT') {
    return `${c.templateName}（${Number(c.value) * 10} 折）`
  }
  return `${c.templateName}（减 ${fmtMoney(c.value)} 元）`
}

async function pay() {
  loading.value = true
  try {
    await createPay(orderId)
    const result = await payNotify({
      outTradeNo: orderNo,
      orderId,
      amount: Number(amount),
      couponId: couponId.value || null,
    })
    if (result === 'SUCCESS') {
      ElMessage.success('支付成功')
      router.push('/order/list')
    } else {
      ElMessage.error('支付失败，请重试')
    }
  } catch (e) {
    // 错误已由拦截器提示
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  try {
    const list = await myCoupons()
    coupons.value = (list || []).filter((c) => c.status === 0)
  } catch (e) {
    // 错误已由拦截器提示
  }
})
</script>

<style scoped>
.pay {
  max-width: 560px;
  margin: 0 auto;
}
.desc {
  margin-bottom: 20px;
}
.amount {
  color: #f56c6c;
  font-size: 22px;
  font-weight: 700;
}
.coupon-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
}
.label {
  color: #606266;
}
.submit {
  width: 100%;
}
</style>
