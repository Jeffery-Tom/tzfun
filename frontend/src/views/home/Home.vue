<template>
  <div class="home">
    <el-carousel :interval="4000" height="360px" class="banner">
      <el-carousel-item v-for="b in banners" :key="b.title">
        <div class="banner-item" :style="{ backgroundImage: `url(${b.img})` }" @click="goBanner(b.link)">
          <div class="banner-text">
            <h2>{{ b.title }}</h2>
            <p>{{ b.desc }}</p>
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>

    <div class="hot">
      <div class="section-title">热销车型</div>
      <el-row :gutter="16">
        <el-col v-for="t in types" :key="t.id" :xs="24" :sm="12" :md="8" :lg="6">
          <el-card class="car-card" shadow="hover" @click="goCar(t.id)">
            <el-image :src="t.image" fit="cover" class="car-img">
              <template #error>
                <div class="img-error"><el-icon><Picture /></el-icon></div>
              </template>
            </el-image>
            <div class="car-info">
              <div class="name">{{ t.name }}</div>
              <div class="meta">{{ t.brand }} · {{ t.seats }}座 · {{ t.transmission }}</div>
              <div class="price">¥{{ fmtMoney(t.dailyPrice) }}<span class="unit">/天</span></div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Picture } from '@element-plus/icons-vue'
import { carTypeList } from '../../api/car'
import { fmtMoney } from '../../utils/const'

const router = useRouter()
const types = ref([])

const banners = [
  { title: '新用户立减 100 元', desc: '注册即领券，首单更划算', img: 'https://images.unsplash.com/photo-1503376780353-7e6692767b70?w=1600&q=80', link: '/coupon' },
  { title: '周末出游特惠', desc: 'SUV 车型限时特价', img: 'https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?w=1600&q=80', link: '/car' },
  { title: '新能源车型上新', desc: '特斯拉 / 比亚迪到店可租', img: 'https://images.unsplash.com/photo-1552519507-da3b142c6e3d?w=1600&q=80', link: '/car' },
]

function goBanner(link) {
  router.push(link)
}

function goCar(carTypeId) {
  router.push({ path: '/order/create', query: { carTypeId } })
}

onMounted(async () => {
  try {
    types.value = await carTypeList()
  } catch (e) {
    // 错误已由拦截器提示
  }
})
</script>

<style scoped>
.home {
  max-width: 1200px;
  margin: 0 auto;
}
.banner {
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 24px;
}
.banner-item {
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: center;
  cursor: pointer;
}
.banner-text {
  margin-left: 60px;
  color: #fff;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.5);
}
.banner-text h2 {
  font-size: 34px;
  margin: 0 0 12px;
}
.banner-text p {
  font-size: 18px;
  margin: 0;
}
.section-title {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
  margin-bottom: 16px;
}
.car-card {
  margin-bottom: 16px;
  cursor: pointer;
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
.name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
.meta {
  font-size: 12px;
  color: #909399;
  margin: 4px 0 8px;
}
.price {
  color: #f56c6c;
  font-size: 18px;
  font-weight: 700;
}
.unit {
  font-size: 12px;
  color: #909399;
  font-weight: 400;
}
</style>
