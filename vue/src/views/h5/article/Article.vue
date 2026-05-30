<template>
  <div class="h5-article">
    <!-- 轮播图 -->
    <div class="carousel-wrapper">
      <el-carousel height="45vw" indicator-position="dots">
        <el-carousel-item v-for="item in data.articleCarouselList" :key="item.id">
          <img @click="router.push('/h5/articleDetail?id=' + item.articleId)" :src="item.cover" class="carousel-img" />
        </el-carousel-item>
      </el-carousel>
    </div>

    <!-- 为您推荐 -->
    <div class="section">
      <div class="section-header">
        <span class="section-title">❤️ 为您推荐</span>
        <span class="section-more" @click="router.push('/h5/articleDetail')">更多</span>
      </div>
      <div class="recommend-scroll">
        <div
          v-for="item in data.recommendArticle"
          :key="item.id"
          class="recommend-card"
          @click="router.push('/h5/articleDetail?id=' + item.id)"
        >
          <img :src="item.cover" class="recommend-img" />
          <div class="recommend-title line2">{{ item.title }}</div>
        </div>
      </div>
    </div>

    <!-- 选项卡 -->
    <div class="section">
      <div class="tab-header">
        <span
          :class="['tab-item', { active: activeTab === 'hot' }]"
          @click="activeTab = 'hot'">🔥 热门</span>
        <span
          :class="['tab-item', { active: activeTab === 'new' }]"
          @click="activeTab = 'new'">✨ 最新</span>
      </div>

      <div v-if="activeTab === 'hot'" class="article-grid">
        <div
          v-for="item in data.hotArticle"
          :key="item.id"
          class="article-card"
          @click="router.push('/h5/articleDetail?id=' + item.id)"
        >
          <img :src="item.cover" class="article-img" />
          <div class="article-info">
            <div class="article-title line1">{{ item.title }}</div>
            <div class="article-stat">阅读量 {{ item.readCount }}</div>
          </div>
        </div>
      </div>

      <div v-if="activeTab === 'new'" class="article-grid">
        <div
          v-for="item in data.newArticle"
          :key="item.id"
          class="article-card"
          @click="router.push('/h5/articleDetail?id=' + item.id)"
        >
          <img :src="item.cover" class="article-img" />
          <div class="article-info">
            <div class="article-title line1">{{ item.title }}</div>
            <div class="article-stat">阅读量 {{ item.readCount }}</div>
          </div>
        </div>
      </div>

      <el-button @click="router.push('/h5/articleEdit')" type="danger" round class="write-btn">
        <el-icon><EditPen /></el-icon> 写文章
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import request from "@/utils/request";
import router from "@/router";
import { EditPen } from "@element-plus/icons-vue";

const data = reactive({
  articleCarouselList: [],
  hotArticle: [],
  newArticle: [],
  recommendArticle: []
})

const activeTab = ref('hot')

request.get('articleCarousel/selectAll').then(res => {
  data.articleCarouselList = res.data
})

const loadArticles = (status) => {
  return request.get('/article/selectAll', { params: { status } })
}

loadArticles('通过').then(res => {
  const all = res.data || []
  data.hotArticle = [...all].sort((v1, v2) => v2.readCount - v1.readCount).slice(0, 4)
  data.newArticle = [...all].slice(0, 4)
  data.recommendArticle = all.filter(v => v.recommend === '是').slice(0, 6)
})
</script>

<style scoped>
.h5-article {
  padding: 12px;
  padding-bottom: 24px;
  background: #f8f9fc;
  min-height: 100vh;
}

.carousel-wrapper {
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}
.carousel-wrapper :deep(.el-carousel__container) {
  height: 40vw !important;
  min-height: 140px;
  max-height: 200px;
}
.carousel-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  cursor: pointer;
}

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

/* 推荐 - 横向滚动 */
.recommend-scroll {
  display: flex;
  gap: 10px;
  overflow-x: auto;
  padding-bottom: 4px;
  scrollbar-width: none;
  -webkit-overflow-scrolling: touch;
}
.recommend-scroll::-webkit-scrollbar { display: none; }
.recommend-card {
  flex-shrink: 0;
  width: 32vw;
  max-width: 140px;
  min-width: 100px;
  cursor: pointer;
}
.recommend-img {
  width: 100%;
  aspect-ratio: 3/2;
  border-radius: 8px;
  object-fit: cover;
}
.recommend-title {
  font-size: 13px;
  color: #334155;
  margin-top: 4px;
  line-height: 1.4;
}

/* 选项卡 */
.tab-header {
  display: flex;
  gap: 0;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 14px;
}
.tab-item {
  padding: 10px 20px;
  font-size: 15px;
  color: #64748b;
  cursor: pointer;
  border-bottom: 2px solid transparent;
  transition: all 0.2s;
}
.tab-item.active {
  color: #C62F2F;
  font-weight: 600;
  border-bottom-color: #C62F2F;
}

/* 文章列表 - 2列网格 */
.article-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
  margin-bottom: 14px;
}
.article-card {
  border-radius: 10px;
  overflow: hidden;
  background: #fafafa;
  cursor: pointer;
}
.article-img {
  width: 100%;
  aspect-ratio: 16/10;
  object-fit: cover;
  display: block;
}
.article-info {
  padding: 8px 10px 10px;
}
.article-title {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
}
.article-stat {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 2px;
}

.write-btn {
  width: 100%;
  margin-top: 4px;
}
</style>