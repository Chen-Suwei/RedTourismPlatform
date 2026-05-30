<template>
  <div class="h5-goods">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <div class="search-input-wrapper">
        <el-input
          clearable @clear="load"
          v-model="data.name"
          placeholder="搜索商品名称"
          prefix-icon="Search"
          size="large"
        />
      </div>
      <el-button type="primary" class="search-btn" @click="load">搜索</el-button>
    </div>

    <!-- 分类筛选 -->
    <div class="category-scroll">
      <div
        :class="['cat-tag', { active: null === data.categoryId }]"
        @click="loadByCategory(null)"
      >全部分类</div>
      <div
        v-for="item in data.categoryList"
        :key="item.id"
        :class="['cat-tag', { active: item.id === data.categoryId }]"
        @click="loadByCategory(item.id)"
      >{{ item.name }}</div>
    </div>

    <!-- 商品列表 -->
    <div v-if="data.total > 0" class="goods-grid">
      <div
        v-for="item in data.tableData"
        :key="item.id"
        class="goods-card"
        @click="router.push('/h5/goodsDetail?id=' + item.id)"
      >
        <img :src="item.img" class="goods-img" />
        <div class="goods-info">
          <div class="goods-name line1">{{ item.name }}</div>
          <div class="goods-bottom">
            <span class="goods-price">￥{{ item.price }}</span>
            <span class="goods-sale">已售 {{ item.saleCount }}</span>
          </div>
        </div>
      </div>
    </div>

    <div v-else class="empty-state">
      <el-empty description="暂无商品" />
    </div>

    <div v-if="data.total > data.pageSize" class="load-more">
      <el-pagination
        background
        layout="prev, pager, next"
        small
        :page-size="data.pageSize"
        v-model:current-page="data.pageNum"
        :total="data.total"
        @current-change="load"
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
  categoryId: null,
  categoryList: []
})

const loadByCategory = (catId) => {
  data.categoryId = catId
  data.pageNum = 1
  load()
}

const load = () => {
  request.get('/goods/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      status: '上架',
      name: data.name,
      categoryId: data.categoryId
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}
load()

const loadCategory = () => {
  request.get('/category/selectAll').then(res => {
    data.categoryList = res.data
  })
}
loadCategory()
</script>

<style scoped>
.h5-goods {
  padding: 12px;
  padding-bottom: 24px;
  background: #f8f9fc;
  min-height: 100vh;
}
.search-bar {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}
.search-input-wrapper { flex: 1; }
.search-btn { flex-shrink: 0; height: 40px; }

/* 分类 - 横向滚动 */
.category-scroll {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding-bottom: 8px;
  margin-bottom: 12px;
  scrollbar-width: none;
}
.category-scroll::-webkit-scrollbar { display: none; }
.cat-tag {
  flex-shrink: 0;
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 14px;
  background: white;
  color: #64748b;
  cursor: pointer;
  border: 1px solid #e2e8f0;
  white-space: nowrap;
  transition: all 0.2s;
}
.cat-tag.active {
  background: #C62F2F;
  color: white;
  border-color: #C62F2F;
  font-weight: 500;
}

/* 商品 - 2列网格 */
.goods-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}
.goods-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}
.goods-img {
  width: 100%;
  aspect-ratio: 1/1;
  object-fit: cover;
  display: block;
}
.goods-info {
  padding: 8px 10px 10px;
}
.goods-name {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
  margin-bottom: 6px;
}
.goods-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.goods-price {
  color: #f56c6c;
  font-weight: 700;
  font-size: 16px;
}
.goods-sale {
  font-size: 11px;
  color: #94a3b8;
}

.empty-state {
  background: white;
  border-radius: 16px;
  padding: 40px 20px;
}
.load-more {
  display: flex;
  justify-content: center;
  margin-top: 16px;
  padding: 10px;
}
</style>