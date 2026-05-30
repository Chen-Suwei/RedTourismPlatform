<template>
  <div class="route-detail">
    <!-- 路线头部 -->
    <div class="route-header" :style="{ backgroundImage: `url(${data.route.cover || defaultCover})` }">
      <div class="header-overlay">
        <div class="header-content">
          <div class="route-tags">
            <el-tag v-if="data.route.recommend === '是'" type="danger" effect="dark">官方推荐</el-tag>
            <el-tag :type="getModeType(data.route.mode)" size="large">{{ data.route.mode }}</el-tag>
          </div>
          <h1>{{ data.route.name }}</h1>
          <div class="route-stats">
            <span><el-icon><User /></el-icon> {{ data.route.userName || '系统推荐' }}</span>
            <span><el-icon><Timer /></el-icon> 预计 {{ data.route.hours }} 小时</span>
            <span><el-icon><MapLocation /></el-icon> {{ formatDistance(data.route.distance) }}</span>
            <span><el-icon><View /></el-icon> {{ data.route.visitCount || 0 }} 次浏览</span>
          </div>
        </div>
      </div>
    </div>

    <div class="detail-content">
      <el-row :gutter="30">
        <!-- 左侧：路线介绍和景点列表 -->
        <el-col :xs="24" :lg="16">
          <!-- 路线简介 -->
          <el-card class="info-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <span><el-icon><InfoFilled /></el-icon> 路线简介</span>
              </div>
            </template>
            <p class="route-description">{{ data.route.description || '暂无详细描述' }}</p>
          </el-card>

          <!-- 行程安排 -->
          <el-card class="itinerary-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <span><el-icon><List /></el-icon> 行程安排</span>
              </div>
            </template>

            <el-timeline>
              <el-timeline-item
                  v-for="(item, index) in data.scenicList"
                  :key="item.id"
                  :timestamp="`第 ${item.order + 1} 站`"
                  :color="index === 0 ? '#C62F2F' : '#409EFF'"
              >
                <div class="itinerary-item">
                  <div class="item-header">
                    <h3>{{ item.scenicName }}</h3>
                    <div class="item-time">
                      <span v-if="item.arrive">🚗 到达需 {{ item.arrive }} 分钟</span>
                      <span>⏱️ 停留 {{ item.stay || 30 }} 分钟</span>
                    </div>
                  </div>
                  <p class="item-address">{{ item.address || '地址待补充' }}</p>
                  <el-button type="primary" link @click="focusScenic(item)">
                    在地图上查看
                  </el-button>
                </div>
              </el-timeline-item>
            </el-timeline>
          </el-card>
        </el-col>

        <!-- 右侧：地图和操作 -->
        <el-col :xs="24" :lg="8">
          <div class="map-sticky">
            <!-- 地图卡片 -->
            <el-card class="map-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <span><el-icon><Location /></el-icon> 路线地图</span>
                  <el-button-group>
                    <el-button size="small" @click="fitRoute">适应路线</el-button>
                    <el-button size="small" @click="startNavigation" :disabled="!selectedMode">
                      开始导航
                    </el-button>
                  </el-button-group>
                </div>
              </template>

              <!-- 地图容器 -->
              <div id="routeMap" class="route-map"></div>

              <!-- 导航控制 -->
              <div class="nav-control" v-if="selectedScenic">
                <p>当前选择：{{ selectedScenic.scenicName }}</p>
                <el-select v-model="selectedMode" placeholder="选择导航方式" size="small">
                  <el-option label="🚗 驾车" value="driving" />
                  <el-option label="🚶 步行" value="walking" />
                  <el-option label="🚲 骑行" value="riding" />
                  <el-option label="🚌 公交" value="transfer" />
                </el-select>
              </div>
            </el-card>

            <!-- 操作按钮 -->
            <el-card class="action-card" shadow="hover">
              <div class="action-buttons">
                <el-button type="primary" :icon="Share" @click="shareRoute">分享路线</el-button>
                <el-button :icon="Star" @click="collectRoute" v-if="!isCollected">收藏</el-button>
                <el-button :icon="StarFilled" type="warning" @click="uncollectRoute" v-else>已收藏</el-button>
              </div>
            </el-card>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  User, Timer, View, MapLocation, InfoFilled, List,
  Location, Share, Star, StarFilled
} from '@element-plus/icons-vue'
import amapConfig from '@/config/amap'
import request from '@/utils/request'
import AMapLoader from '@amap/amap-jsapi-loader'

const route = useRoute()
const router = useRouter()
const user = JSON.parse(localStorage.getItem('system-user') || '{}')

const data = reactive({
  route: {},
  scenicList: [],
  isCollected: false
})

const map = ref(null)
const markers = ref([])
const selectedScenic = ref(null)
const selectedMode = ref('driving')
const defaultCover = 'https://via.placeholder.com/800x400?text=Route+Cover'

// 加载数据
const loadData = () => {
  request.get(`/route/selectById/${route.query.id}`).then(res => {
    if (res.code === '200') {
      data.route = res.data.route
      data.scenicList = res.data.scenicList || []

      // 增加浏览量
      request.put(`/route/increaseVisitCount/${route.query.id}`)

      // 检查是否已收藏
      checkCollection()

      // 初始化地图
      nextTick(() => {
        initMap()
      })
    }
  })
}
loadData()

// 初始化地图
const initMap = async () => {
  if (!window._AMapSecurityConfig) {
    window._AMapSecurityConfig = {
      securityJsCode: amapConfig.securityJsCode
    }
  }

  await AMapLoader.load({
    key: amapConfig.key,
    version: amapConfig.version,
    plugins: ['AMap.Scale', 'AMap.ToolBar', 'AMap.InfoWindow']
  })

  map.value = new AMap.Map('routeMap', {
    zoom: 11,
    center: [116.397428, 39.90923],
    resizeEnable: true
  })

  map.value.addControl(new AMap.Scale())
  map.value.addControl(new AMap.ToolBar())

  // 添加景点标记
  addScenicMarkers()
}

// 添加景点标记
const addScenicMarkers = () => {
  if (!map.value || !data.scenicList.length) return

  data.scenicList.forEach((item, index) => {
    if (!item.longitude || !item.latitude) return

    const marker = new AMap.Marker({
      position: [item.longitude, item.latitude],
      map: map.value,
      title: item.scenicName,
      label: {
        content: `第${index + 1}站`,
        direction: 'top'
      }
    })

    marker.on('click', () => {
      selectedScenic.value = item
      showInfoWindow(marker, item)
    })

    markers.value.push(marker)
  })

  // 适应路线
  fitRoute()
}

// 显示信息窗体
const showInfoWindow = (marker, item) => {
  const infoWindow = new AMap.InfoWindow({
    content: `
      <div style="padding: 12px;">
        <h4 style="margin:0 0 8px;color:#C62F2F;">${item.scenicName}</h4>
        <p style="margin:5px 0;">地址：${item.address || '待补充'}</p>
        <p style="margin:5px 0;">停留时间：${item.stay || 30}分钟</p>
        ${item.arrive ? `<p style="margin:5px 0;">上一站到此：${item.arrive}分钟</p>` : ''}
      </div>
    `
  })
  infoWindow.open(map.value, marker.getPosition())
}

// 适应路线
const fitRoute = () => {
  if (!map.value || markers.value.length === 0) return

  map.value.setFitView(markers.value)
}

// 聚焦景点
const focusScenic = (item) => {
  if (!item.longitude || !item.latitude) return

  map.value.setCenter([item.longitude, item.latitude])
  map.value.setZoom(15)
}

// 开始导航
const startNavigation = () => {
  if (!selectedScenic.value) {
    ElMessage.warning('请先在地图上选择一个景点')
    return
  }

  const end = [selectedScenic.value.longitude, selectedScenic.value.latitude]
  const url = router.resolve({
    path: '/front/routeNavigation',
    query: {
      scenicId: selectedScenic.value.scenicId,
      scenicName: selectedScenic.value.scenicName,
      longitude: selectedScenic.value.longitude,
      latitude: selectedScenic.value.latitude,
      mode: selectedMode.value
    }
  })
  window.open(url.href, '_blank')
}

// 检查收藏
const checkCollection = () => {
  if (!user.id) return
  request.get('/routeCollect/selectAll', {
    params: {
      routeId: route.query.id,
      userId: user.id
    }
  }).then(res => {
    data.isCollected = res.data?.length > 0
  })
}

// 收藏/取消收藏
const collectRoute = () => {
  if (!user.id) {
    ElMessage.warning('请先登录')
    return
  }
  request.post('/routeCollect/add', {
    routeId: route.query.id,
    userId: user.id
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('收藏成功')
      data.isCollected = true
    }
  })
}

const uncollectRoute = () => {
  request.delete('/routeCollect/delete', {
    params: {
      routeId: route.query.id,
      userId: user.id
    }
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('已取消收藏')
      data.isCollected = false
    }
  })
}

// 分享路线
const shareRoute = () => {
  // 复制链接
  const url = window.location.href
  navigator.clipboard.writeText(url).then(() => {
    ElMessage.success('链接已复制，可分享给好友')
  })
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

// 组件卸载
onUnmounted(() => {
  if (map.value) {
    map.value.destroy()
  }
})
</script>

<style scoped>
.route-detail {
  max-width: 1200px;
  margin: 0 auto;
}

.route-header {
  height: 400px;
  background-size: cover;
  background-position: center;
  position: relative;
  margin-bottom: 30px;
}

.header-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(to bottom, rgba(0,0,0,0.2), rgba(0,0,0,0.6));
  display: flex;
  align-items: flex-end;
}

.header-content {
  color: white;
  padding: 40px;
  width: 100%;
}

.route-tags {
  margin-bottom: 15px;
}

.route-tags .el-tag {
  margin-right: 10px;
}

.header-content h1 {
  font-size: 36px;
  margin: 0 0 15px;
}

.route-stats {
  display: flex;
  gap: 30px;
  font-size: 14px;
}

.route-stats span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.detail-content {
  padding: 0 20px;
}

.info-card,
.itinerary-card,
.map-card,
.action-card {
  margin-bottom: 20px;
  border-radius: 8px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header span {
  display: flex;
  align-items: center;
  gap: 5px;
  font-weight: 600;
}

.route-description {
  line-height: 1.8;
  color: #666;
  margin: 0;
}

.itinerary-item {
  padding: 10px 0;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 5px;
}

.item-header h3 {
  margin: 0;
  font-size: 16px;
  color: #303133;
}

.item-time {
  font-size: 12px;
  color: #999;
}

.item-time span {
  margin-left: 10px;
}

.item-address {
  margin: 5px 0;
  font-size: 13px;
  color: #666;
}

.map-sticky {
  position: sticky;
  top: 20px;
}

.route-map {
  width: 100%;
  height: 400px;
  border-radius: 4px;
}

.nav-control {
  margin-top: 15px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
}

.nav-control p {
  margin: 0 0 10px;
  font-size: 13px;
  color: #666;
}

.action-buttons {
  display: flex;
  gap: 10px;
}

.action-buttons .el-button {
  flex: 1;
}

@media (max-width: 768px) {
  .route-header {
    height: 300px;
  }

  .header-content {
    padding: 20px;
  }

  .header-content h1 {
    font-size: 24px;
  }

  .route-stats {
    flex-wrap: wrap;
    gap: 15px;
  }

  .map-sticky {
    position: static;
  }
}
</style>