<template>
  <div class="h5-scenic">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <div class="search-input-wrapper">
        <el-input
          clearable
          @clear="load"
          v-model="data.name"
          placeholder="搜索景点名称"
          prefix-icon="Search"
          size="large"
        />
      </div>
      <el-button type="primary" class="search-btn" @click="load">搜索</el-button>
    </div>

    <!-- 主题筛选 - 横向滚动 -->
    <div class="theme-scroll">
      <div
        :class="['theme-tag', { active: null === data.themeId }]"
        @click="loadByTheme(null)"
      >全部</div>
      <div
        v-for="item in data.themeList"
        :key="item.id"
        :class="['theme-tag', { active: item.id === data.themeId }]"
        @click="loadByTheme(item.id)"
      >{{ item.name }}</div>
    </div>

    <!-- 景点列表 -->
    <div v-if="data.total > 0" class="scenic-grid">
      <div
        v-for="item in data.tableData"
        :key="item.id"
        class="scenic-card"
        @click="router.push('/h5/scenicDetail?id=' + item.id)"
      >
        <img :src="item.cover" class="scenic-img" />
        <div class="scenic-info">
          <div class="scenic-name line1">{{ item.name }}</div>
          <div class="scenic-stats">
            <span>浏览量 {{ item.visitCount }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-else class="empty-state">
      <el-empty description="暂无数据" />
    </div>

    <!-- 加载更多 -->
    <div v-if="data.total > data.pageSize" class="load-more">
      <el-pagination
        background
        layout="prev, pager, next"
        :page-size="data.pageSize"
        v-model:current-page="data.pageNum"
        :total="data.total"
        @current-change="load"
        small
      />
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import router from "@/router";
import request from "@/utils/request";

const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  name: router.currentRoute.value.query.name || '',
  tableData: [],
  themeId: null,
  themeList: []
})

const loadByTheme = (themeId) => {
  data.themeId = themeId
  data.pageNum = 1
  load()
}

const load = () => {
  request.get('/scenic/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name,
      themeId: data.themeId
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}
load()

const loadTheme = () => {
  request.get('/theme/selectAll').then(res => {
    data.themeList = res.data
  })
}
loadTheme()
</script>

<style scoped>
.h5-scenic {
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
.search-input-wrapper { flex: 1; }
.search-btn { flex-shrink: 0; height: 40px; }

/* 主题筛选 - 横向滚动 */
.theme-scroll {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding-bottom: 8px;
  margin-bottom: 12px;
  scrollbar-width: none;
  -webkit-overflow-scrolling: touch;
}
.theme-scroll::-webkit-scrollbar { display: none; }
.theme-tag {
  flex-shrink: 0;
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 14px;
  background: white;
  color: #64748b;
  cursor: pointer;
  border: 1px solid #e2e8f0;
  transition: all 0.2s;
  white-space: nowrap;
}
.theme-tag.active {
  background: #C62F2F;
  color: white;
  border-color: #C62F2F;
  font-weight: 500;
}

/* 景点列表 - 2列网格 */
.scenic-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}
.scenic-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}
.scenic-img {
  width: 100%;
  aspect-ratio: 4/3;
  object-fit: cover;
  display: block;
}
.scenic-info {
  padding: 8px 10px 10px;
}
.scenic-name {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
  margin-bottom: 4px;
}
.scenic-stats {
  font-size: 12px;
  color: #94a3b8;
}

/* 空状态 */
.empty-state {
  background: white;
  border-radius: 16px;
  padding: 40px 20px;
}

/* 分页 */
.load-more {
  display: flex;
  justify-content: center;
  margin-top: 16px;
  padding: 10px;
}
</style>