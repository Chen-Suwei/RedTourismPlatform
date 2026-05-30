<template>
  <div class="route-list">
    <!-- 头部横幅 -->
    <div class="route-banner">
      <h1>发现精彩路线</h1>
      <p>探索红色足迹，传承革命精神</p>
      <el-button type="primary" size="large" @click="goToPublish" v-if="user.id">
        <el-icon><Plus /></el-icon>发布我的路线
      </el-button>
    </div>

    <!-- 筛选栏 -->
    <el-card class="filter-card">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-input v-model="searchForm.name" placeholder="搜索路线名称" clearable @clear="loadData">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </el-col>
        <el-col :span="5">
          <el-select v-model="searchForm.mode" placeholder="出行方式" clearable @change="loadData">
            <el-option label="全部方式" value="" />
            <el-option label="🚗 驾车" value="驾车" />
            <el-option label="🚶 步行" value="步行" />
            <el-option label="🚲 骑行" value="骑行" />
            <el-option label="🚌 公交" value="公交" />
          </el-select>
        </el-col>
        <el-col :span="5">
          <el-select v-model="searchForm.recommend" placeholder="推荐状态" clearable @change="loadData">
            <el-option label="全部路线" value="" />
            <el-option label="⭐ 官方推荐" value="是" />
          </el-select>
        </el-col>
        <el-col :span="8" style="text-align: right">
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 路线列表 -->
    <div class="route-grid">
      <el-row :gutter="20">
        <el-col v-for="route in data.list" :key="route.id" :xs="24" :sm="12" :md="8" :lg="6">
          <el-card class="route-card" :body-style="{ padding: '0px' }" shadow="hover" @click="goToDetail(route.id)">
            <div class="route-cover">
              <el-image :src="route.cover || defaultCover" fit="cover">
                <template #error>
                  <div class="image-placeholder">📸 暂无封面</div>
                </template>
              </el-image>
              <div class="route-tags">
                <el-tag v-if="route.recommend === '是'" type="danger" size="small" effect="dark">官方推荐</el-tag>
                <el-tag :type="getModeType(route.mode)" size="small" effect="plain">{{ route.mode }}</el-tag>
              </div>
            </div>
            <div class="route-info">
              <h3 class="route-name">{{ route.name }}</h3>
              <p class="route-desc">{{ route.description || '暂无描述' }}</p>
              <div class="route-meta">
                <span><el-icon><Timer /></el-icon> {{ route.hours }}小时</span>
                <span><el-icon><MapLocation /></el-icon> {{ formatDistance(route.distance) }}</span>
                <span><el-icon><View /></el-icon> {{ route.visitCount || 0 }}</span>
              </div>
              <div class="route-author">
                <el-avatar :size="24" :src="route.userAvatar" />
                <span>{{ route.userName || '系统推荐' }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
          background
          layout="prev, pager, next"
          :total="data.total"
          :page-size="data.pageSize"
          v-model:current-page="data.pageNum"
          @current-change="loadData"
      />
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
  router.push(`/front/routeDetail?id=${id}`)
}

// 跳转到发布页
const goToPublish = () => {
  if (!user.id) {
    ElMessage.warning('请先登录')
    return
  }
  router.push('/front/routePublish')
}
</script>

<style scoped>
.route-list {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.route-banner {
  text-align: center;
  padding: 60px 20px;
  background: linear-gradient(135deg, #C62F2F 0%, #E6A23C 100%);
  border-radius: 12px;
  margin-bottom: 30px;
  color: white;
}

.route-banner h1 {
  font-size: 36px;
  margin: 0 0 10px;
}

.route-banner p {
  font-size: 16px;
  opacity: 0.9;
  margin-bottom: 20px;
}

.filter-card {
  margin-bottom: 30px;
  border-radius: 8px;
}

.route-grid {
  margin-bottom: 30px;
}

.route-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.route-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0,0,0,0.1);
}

.route-cover {
  height: 200px;
  position: relative;
  overflow: hidden;
}

.route-cover .el-image {
  width: 100%;
  height: 100%;
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #999;
}

.route-tags {
  position: absolute;
  top: 10px;
  left: 10px;
  display: flex;
  gap: 5px;
}

.route-info {
  padding: 15px;
}

.route-name {
  margin: 0 0 8px;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.route-desc {
  margin: 0 0 10px;
  font-size: 13px;
  color: #666;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.route-meta {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-size: 12px;
  color: #999;
}

.route-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.route-author {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #666;
  border-top: 1px solid #ebeef5;
  padding-top: 10px;
}

.pagination {
  text-align: center;
}
</style>