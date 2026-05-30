<template>
  <div class="h5-route">
    <!-- 头部横幅 -->
    <div class="route-banner">
      <div class="banner-content">
        <div class="banner-title">发现精彩路线</div>
        <div class="banner-sub">探索红色足迹，传承革命精神</div>
        <el-button type="primary" round size="default" @click="goToPublish" v-if="user.id">
          <el-icon><Plus /></el-icon> 发布我的路线
        </el-button>
      </div>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <div class="filter-row">
        <el-input
          v-model="searchForm.name"
          placeholder="搜索路线名称"
          clearable
          @clear="loadData"
          prefix-icon="Search"
          size="default"
        />
      </div>
      <div class="filter-row filter-selects">
        <el-select v-model="searchForm.mode" placeholder="出行方式" clearable @change="loadData" size="default">
          <el-option label="全部方式" value="" />
          <el-option label="🚗 驾车" value="驾车" />
          <el-option label="🚶 步行" value="步行" />
          <el-option label="🚲 骑行" value="骑行" />
          <el-option label="🚌 公交" value="公交" />
        </el-select>
        <el-select v-model="searchForm.recommend" placeholder="推荐状态" clearable @change="loadData" size="default">
          <el-option label="全部路线" value="" />
          <el-option label="⭐ 官方推荐" value="是" />
        </el-select>
      </div>
      <div class="filter-actions">
        <el-button type="primary" size="small" round @click="loadData">查询</el-button>
        <el-button size="small" round @click="resetSearch">重置</el-button>
      </div>
    </div>

    <!-- 路线列表 -->
    <div class="route-list">
      <div v-for="route in data.list" :key="route.id" class="route-card" @click="goToDetail(route.id)">
        <div class="route-cover">
          <img :src="route.cover || defaultCover" class="route-img" />
          <div class="route-tags">
            <el-tag v-if="route.recommend === '是'" type="danger" size="small" effect="dark">官方推荐</el-tag>
            <el-tag :type="getModeType(route.mode)" size="small" effect="plain">{{ route.mode }}</el-tag>
          </div>
        </div>
        <div class="route-info">
          <div class="route-name line1">{{ route.name }}</div>
          <div class="route-desc line2">{{ route.description || '暂无描述' }}</div>
          <div class="route-meta">
            <span><el-icon><Timer /></el-icon> {{ route.hours }}h</span>
            <span><el-icon><MapLocation /></el-icon> {{ formatDistance(route.distance) }}</span>
            <span><el-icon><View /></el-icon> {{ route.visitCount || 0 }}</span>
          </div>
          <div class="route-author">
            <el-avatar :size="22" :src="route.userAvatar" />
            <span>{{ route.userName || '系统推荐' }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div v-if="data.total > data.pageSize" class="pagination-wrap">
      <el-pagination background layout="prev, pager, next" small :total="data.total" :page-size="data.pageSize" v-model:current-page="data.pageNum" @current-change="loadData" />
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Plus, Timer, MapLocation, View } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const user = JSON.parse(localStorage.getItem('system-user') || '{}')

const data = reactive({
  list: [],
  pageNum: 1,
  pageSize: 12,
  total: 0
})

const searchForm = reactive({
  name: '',
  mode: '',
  recommend: ''
})

const defaultCover = 'https://via.placeholder.com/300x200?text=No+Image'

// 加载数据
const loadData = () => {
  request.get('/route/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      ...searchForm
    }
  }).then(res => {
    if (res.code === '200') {
      data.list = res.data?.list || []
      data.total = res.data?.total || 0
    }
  })
}
loadData()

// 重置搜索
const resetSearch = () => {
  searchForm.name = ''
  searchForm.mode = ''
  searchForm.recommend = ''
  data.pageNum = 1
  loadData()
}

// 获取出行方式标签类型
const getModeType = (mode) => {
  const types = {
    '驾车': 'danger',
    '步行': 'success',
    '骑行': 'warning',
    '公交': 'info'
  }
  return types[mode] || 'primary'
}

// 格式化距离
const formatDistance = (distance) => {
  if (!distance) return '0km'
  if (distance < 1) return (distance * 1000).toFixed(0) + 'm'
  return distance.toFixed(1) + 'km'
}

// 跳转到详情
const goToDetail = (id) => {
  router.push(`/h5/routeDetail?id=${id}`)
}

// 跳转到发布页
const goToPublish = () => {
  if (!user.id) {
    ElMessage.warning('请先登录')
    return
  }
  router.push('/h5/routePublish')
}
</script>

<style scoped>
.h5-route {
  padding: 12px;
  padding-bottom: 24px;
  background: #f8f9fc;
  min-height: 100vh;
}

/* 横幅 */
.route-banner {
  background: linear-gradient(135deg, #C62F2F 0%, #E6A23C 100%);
  border-radius: 14px;
  padding: 30px 20px;
  margin-bottom: 12px;
  color: white;
  text-align: center;
}
.banner-title {
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 6px;
}
.banner-sub {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 16px;
}

/* 筛选 */
.filter-bar {
  background: white;
  border-radius: 14px;
  padding: 14px;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}
.filter-row {
  margin-bottom: 10px;
}
.filter-selects {
  display: flex;
  gap: 10px;
}
.filter-selects .el-select {
  flex: 1;
}
.filter-actions {
  display: flex;
  gap: 10px;
}
.filter-actions .el-button {
  flex: 1;
}

/* 路线列表 */
.route-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.route-card {
  background: white;
  border-radius: 14px;
  overflow: hidden;
  cursor: pointer;
  display: flex;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}
.route-cover {
  position: relative;
  width: 100px;
  min-width: 100px;
  max-width: 130px;
  min-height: 110px;
  flex-shrink: 0;
  overflow: hidden;
}
.route-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  position: absolute;
  inset: 0;
}
.route-tags {
  position: absolute;
  top: 6px;
  left: 6px;
  display: flex;
  gap: 4px;
}
.route-info {
  flex: 1;
  padding: 10px 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}
.route-name {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
}
.route-desc {
  font-size: 12px;
  color: #64748b;
  line-height: 1.4;
  flex: 1;
}
.route-meta {
  display: flex;
  gap: 10px;
  font-size: 11px;
  color: #94a3b8;
}
.route-meta span {
  display: flex;
  align-items: center;
  gap: 2px;
}
.route-author {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #64748b;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 16px;
  padding: 10px;
}
</style>