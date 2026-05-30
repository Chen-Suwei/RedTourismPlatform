<template>
  <div class="h5-home">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <div class="search-input-wrapper">
        <el-input
          @keyup.enter="search"
          prefix-icon="Search"
          v-model="data.scenicName"
          placeholder="搜索景点名称"
          clearable
          size="large"
        />
      </div>
      <el-button @click="search" type="primary" class="search-btn">搜索</el-button>
    </div>

    <!-- 轮播图 -->
    <div class="carousel-wrapper">
      <el-carousel height="50vw" indicator-position="dots">
        <el-carousel-item v-for="item in data.scenicCarouselList" :key="item.id">
          <img
            @click="router.push('/h5/scenicDetail?id=' + item.scenicId)"
            :src="item.img"
            class="carousel-img"
          />
        </el-carousel-item>
      </el-carousel>
    </div>

    <!-- 功能快捷入口 -->
    <div class="quick-actions">
      <div class="quick-item" @click="router.push('/h5/scenic')">
        <div class="quick-icon" style="background:#fef2f2;color:#C62F2F">🏛️</div>
        <span class="quick-label">景点浏览</span>
      </div>
      <div class="quick-item" @click="router.push('/h5/scenicOverview')">
        <div class="quick-icon" style="background:#f0f9ff;color:#409eff">🗺️</div>
        <span class="quick-label">景点总览</span>
      </div>
      <div class="quick-item" @click="router.push('/h5/article')">
        <div class="quick-icon" style="background:#fefce8;color:#e6a23c">📝</div>
        <span class="quick-label">攻略文章</span>
      </div>
      <div class="quick-item" @click="router.push('/h5/route')">
        <div class="quick-icon" style="background:#f0fdf4;color:#67c23a">🗺️</div>
        <span class="quick-label">旅游路线</span>
      </div>
      <div class="quick-item" @click="router.push('/h5/goods')">
        <div class="quick-icon" style="background:#fff7ed;color:#f97316">🛍️</div>
        <span class="quick-label">精选商品</span>
      </div>
      <div class="quick-item" @click="router.push('/h5/checkInPublish')">
        <div class="quick-icon" style="background:#f5f3ff;color:#8b5cf6">📸</div>
        <span class="quick-label">拍照打卡</span>
      </div>
    </div>

    <!-- 为您推荐 -->
    <div class="section">
      <div class="section-header">
        <span class="section-title">❤️ 为您推荐</span>
        <span class="section-more" @click="router.push('/h5/scenic')">更多</span>
      </div>
      <div class="recommend-scroll">
        <div
          v-for="item in data.recommendScenic"
          :key="item.id"
          class="recommend-card"
          @click="router.push('/h5/scenicDetail?id=' + item.id)"
        >
          <img :src="item.cover" class="recommend-img" />
          <div class="recommend-name line1">{{ item.name }}</div>
        </div>
      </div>
    </div>

    <!-- 热门景点 -->
    <div class="section">
      <div class="section-header">
        <span class="section-title">🔥 热门景点</span>
        <span class="section-more" @click="router.push('/h5/scenic')">查看更多</span>
      </div>
      <div class="hot-grid">
        <div
          v-for="item in data.hotScenic"
          :key="item.id"
          class="hot-card"
          @click="router.push('/h5/scenicDetail?id=' + item.id)"
        >
          <img :src="item.cover" class="hot-img" />
          <div class="hot-info">
            <div class="hot-name line1">{{ item.name }}</div>
            <div class="hot-stats">浏览量 {{ item.visitCount }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import request from "@/utils/request";
import router from "@/router";

const data = reactive({
  scenicCarouselList: [],
  hotScenic: [],
  recommendScenic: [],
  scenicName: null
})

const search = () => {
  if (data.scenicName) {
    router.push('/h5/scenic?name=' + data.scenicName)
    data.scenicName = null
  }
}

request.get('/scenicCarousel/selectAll').then(res => {
  data.scenicCarouselList = res.data
})

request.get('/scenic/selectAll').then(res => {
  const list = res.data || []
  data.hotScenic = [...list].sort((v1, v2) => v2.visitCount - v1.visitCount).slice(0, 4)
  data.recommendScenic = list.filter(v => v.recommend === '是').slice(0, 6)
})
</script>

<style scoped>
.h5-home {
  padding: 12px;
  padding-bottom: 24px;
  background: #f8f9fc;
  min-height: 100vh;
}

/* 搜索栏 */
.search-bar {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}
.search-input-wrapper {
  flex: 1;
}
.search-btn {
  flex-shrink: 0;
  height: 40px;
}

/* 轮播图 */
.carousel-wrapper {
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}
.carousel-wrapper :deep(.el-carousel__container) {
  height: 50vw !important;
  min-height: 160px;
  max-height: 230px;
}
.carousel-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  cursor: pointer;
}

/* 功能快捷入口 - 3列网格 */
.quick-actions {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin-bottom: 14px;
}
.quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 14px 6px;
  background: white;
  border-radius: 14px;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  transition: transform 0.15s;
  -webkit-tap-highlight-color: transparent;
}
.quick-item:active {
  transform: scale(0.95);
}
.quick-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}
.quick-label {
  font-size: 12px;
  color: #475569;
  font-weight: 500;
}

/* 通用区块 */
.section {
  background: white;
  border-radius: 16px;
  padding: 16px;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
}
.section-more {
  font-size: 13px;
  color: #C62F2F;
  cursor: pointer;
}

/* 推荐位 - 横向滚动 */
.recommend-scroll {
  display: flex;
  gap: 10px;
  overflow-x: auto;
  padding-bottom: 4px;
  scrollbar-width: none;
  -webkit-overflow-scrolling: touch;
}
.recommend-scroll::-webkit-scrollbar {
  display: none;
}
.recommend-card {
  flex-shrink: 0;
  width: 30vw;
  max-width: 130px;
  min-width: 100px;
  cursor: pointer;
}
.recommend-img {
  width: 100%;
  aspect-ratio: 3/2;
  border-radius: 8px;
  object-fit: cover;
}
.recommend-name {
  font-size: 13px;
  color: #333;
  margin-top: 4px;
  text-align: center;
}

/* 热门景点网格 */
.hot-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}
.hot-card {
  border-radius: 10px;
  overflow: hidden;
  background: #fafafa;
  cursor: pointer;
}
.hot-img {
  width: 100%;
  aspect-ratio: 16/10;
  object-fit: cover;
  display: block;
}
.hot-info {
  padding: 8px 10px;
}
.hot-name {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
}
.hot-stats {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 2px;
}
</style>