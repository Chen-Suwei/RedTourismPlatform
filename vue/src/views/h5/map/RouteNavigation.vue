<template>
  <div class="route-navigation">
    <!-- 路线规划头部 -->
    <div class="route-header">
      <h3>
        <el-icon><Location /></el-icon>
        前往 {{ scenicName }}
      </h3>
    </div>

    <!-- 出行方式切换 -->
    <el-tabs v-model="activeTab" class="route-tabs" @tab-change="handleTabChange">
      <el-tab-pane label="🚗 驾车" name="driving"></el-tab-pane>
      <el-tab-pane label="🚶 步行" name="walking"></el-tab-pane>
      <el-tab-pane label="🚲 骑行" name="riding"></el-tab-pane>
      <el-tab-pane label="🚌 公交" name="transfer"></el-tab-pane>
    </el-tabs>

    <!-- 起点输入（默认当前位置） -->
    <div class="start-point">
      <el-input
          v-model="startAddress"
          placeholder="输入起点（默认为我的位置）"
          clearable
      >
        <template #prepend>
          <el-icon><Position /></el-icon>
          起点
        </template>
        <template #append>
          <el-button @click="useCurrentLocation" :loading="locating">
            {{ locating ? '定位中...' : '我的位置' }}
          </el-button>
        </template>
      </el-input>
    </div>

    <!-- 终点信息（景点位置） -->
    <div class="end-point">
      <el-input
          :model-value="scenicName"
          readonly
      >
        <template #prepend>
          <el-icon><LocationFilled /></el-icon>
          终点
        </template>
      </el-input>
      <div class="coord-info" v-if="longitude && latitude">
        坐标：{{ longitude }}, {{ latitude }}
      </div>
    </div>

    <!-- 地图容器 -->
    <div
        id="routeMapContainer"
        class="route-map"
        :style="{ height: mapHeight + 'px' }"
    ></div>

    <!-- 路线面板 -->
    <div id="routePanel" class="route-panel"></div>

    <!-- 操作按钮 -->
    <div class="route-actions">
      <el-button type="primary" @click="planRoute" :loading="planning">
        开始规划路线
      </el-button>
      <el-button @click="clearRoute">清除路线</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, watch, nextTick, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Location, Position, LocationFilled, MapLocation, ArrowRight, Guide } from '@element-plus/icons-vue'
import amapConfig from '@/config/amap'
import AMapLoader from '@amap/amap-jsapi-loader'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()

const props = defineProps({
  scenicId: {
    type: [String, Number],
    required: true
  },
  scenicName: {
    type: String,
    default: ''
  },
  longitude: {
    type: [String, Number],
    default: null
  },
  latitude: {
    type: [String, Number],
    default: null
  },
  address: {
    type: String,
    default: ''
  },
  mapHeight: {
    type: Number,
    default: 500
  }
})

const urlParams = new URLSearchParams(window.location.search)

// ✅ 添加响应式数据，从 props 或 route.query 获取值
const scenicId = ref(props.scenicId || route.query.scenicId)
const scenicName = ref(props.scenicName || route.query.scenicName || '')
const longitude = ref(props.longitude || route.query.longitude || null)
const latitude = ref(props.latitude || route.query.latitude || null)
const address = ref(props.address || route.query.address || '')

// 调试输出
console.log('===== RouteNavigation 参数接收 =====')
console.log('1. props:', {
  scenicId: props.scenicId,
  scenicName: props.scenicName,
  longitude: props.longitude,
  latitude: props.latitude,
  address: props.address
})
console.log('2. URL参数:', {
  scenicId: urlParams.get('scenicId'),
  scenicName: urlParams.get('scenicName'),
  longitude: urlParams.get('longitude'),
  latitude: urlParams.get('latitude'),
  address: urlParams.get('address')
})
console.log('3. 最终使用:', {
  scenicId: scenicId.value,
  scenicName: decodeURIComponent(scenicName.value),
  longitude: longitude.value,
  latitude: latitude.value,
  address: decodeURIComponent(address.value)
})
console.log('=====================================')

// 解码中文字符
const decodedScenicName = computed(() => {
  try {
    return decodeURIComponent(scenicName.value)
  } catch {
    return scenicName.value
  }
})

const decodedAddress = computed(() => {
  try {
    return decodeURIComponent(address.value)
  } catch {
    return address.value
  }
})

// 状态变量
const activeTab = ref('driving')
const startAddress = ref('')
const startLngLat = ref(null)
const locating = ref(false)
const planning = ref(false)

// 地图实例
const map = ref(null)
const driving = ref(null)
const walking = ref(null)
const riding = ref(null)
const transfer = ref(null)

// 初始化地图
const initMap = async () => {
  try {
    // 确保全局安全密钥配置
    if (!window._AMapSecurityConfig) {
      window._AMapSecurityConfig = {
        securityJsCode: amapConfig.securityJsCode
      }
    }

    // 加载高德地图
    const AMap = await AMapLoader.load({
      key: amapConfig.key,
      version: amapConfig.version,
      plugins: [
        'AMap.Driving',
        'AMap.Walking',
        'AMap.Riding',
        'AMap.Transfer',
        'AMap.Scale',
        'AMap.ToolBar',
        'AMap.InfoWindow',
        'AMap.Geocoder'
      ]
    })

    // 创建地图实例
    map.value = new AMap.Map('routeMapContainer', {
      zoom: 13,
      center: [
        parseFloat(props.longitude) || 116.397428,
        parseFloat(props.latitude) || 39.90923
      ],
      resizeEnable: true,
      viewMode: '2D'
    })

    // 添加控件
    map.value.addControl(new AMap.Scale())
    map.value.addControl(new AMap.ToolBar({
      position: 'RT',
      ruler: true,
      locate: true
    }))

    // 如果有景点坐标，添加标记
    if (props.longitude && props.latitude) {
      addDestinationMarker()
    }

    // 初始化路线规划实例
    initRouteInstances()

    console.log('✅ 路线规划地图初始化成功')
  } catch (error) {
    console.error('❌ 路线规划地图初始化失败:', error)
    ElMessage.error('地图加载失败：' + error.message)
  }
}

// 初始化各路线规划实例
const initRouteInstances = () => {
  if (!map.value) return

  try {
    // 驾车路线
    driving.value = new AMap.Driving({
      map: map.value,
      panel: 'routePanel',
      hideMarkers: false,
      showTraffic: true,
      policy: AMap.DrivingPolicy.LEAST_TIME
    })

    // 步行路线
    walking.value = new AMap.Walking({
      map: map.value,
      panel: 'routePanel',
      hideMarkers: false,
      autoFitView: true
    })

    // 骑行路线
    riding.value = new AMap.Riding({
      map: map.value,
      panel: 'routePanel',
      hideMarkers: false,
      policy: AMap.RidingPolicy.RECOMMENDED,
      autoFitView: true
    })

    // 公交换乘
    transfer.value = new AMap.Transfer({
      map: map.value,
      panel: 'routePanel',
      city: '全国',
      policy: AMap.TransferPolicy.LEAST_TIME
    })

    console.log('✅ 路线规划实例初始化完成')
  } catch (error) {
    console.error('❌ 路线规划实例初始化失败:', error)
  }
}

// 添加终点标记
const addDestinationMarker = () => {
  if (!map.value) return

  const lng = parseFloat(longitude.value)
  const lat = parseFloat(latitude.value)

  if (isNaN(lng) || isNaN(lat)) return

  new AMap.Marker({
    position: [lng, lat],
    map: map.value,
    title: decodedScenicName.value || '景点位置',
    animation: 'AMAP_ANIMATION_DROP',
    icon: new AMap.Icon({
      size: new AMap.Size(32, 32),
      image: 'https://a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-red.png',
      imageSize: new AMap.Size(32, 32)
    })
  })

  // 添加信息窗体
  const infoWindow = new AMap.InfoWindow({
    content: `
      <div style="padding: 12px;">
        <h4 style="margin: 0 0 5px 0; color: #409eff;">${decodedScenicName.value || '景点位置'}</h4>
        <p style="margin: 0; color: #666;">地址：${decodedAddress.value || '暂无地址'}</p>
        <p style="margin: 0; color: #666;">经度: ${lng.toFixed(6)}</p>
        <p style="margin: 5px 0 0 0; color: #666;">纬度: ${lat.toFixed(6)}</p>
      </div>
    `,
    offset: new AMap.Pixel(0, -30)
  })

  setTimeout(() => {
    infoWindow.open(map.value, [lng, lat])
  }, 500)
}

// 使用当前位置
const useCurrentLocation = () => {
  locating.value = true

  if (navigator.geolocation) {
    navigator.geolocation.getCurrentPosition(
        (position) => {
          const lng = position.coords.longitude
          const lat = position.coords.latitude

          startLngLat.value = new AMap.LngLat(lng, lat)
          startAddress.value = `当前位置 (${lng.toFixed(6)}, ${lat.toFixed(6)})`
          locating.value = false

          ElMessage.success('定位成功')
        },
        (error) => {
          console.error('定位失败:', error)
          ElMessage.warning('定位失败，请手动输入起点')
          locating.value = false

          // 默认使用天安门作为演示起点
          startLngLat.value = new AMap.LngLat(116.397428, 39.90923)
          startAddress.value = '天安门 (演示起点)'
        },
        {
          enableHighAccuracy: true,
          timeout: 5000,
          maximumAge: 0
        }
    )
  } else {
    ElMessage.warning('您的浏览器不支持地理定位')
    locating.value = false
  }
}

// 根据地址搜索起点
const searchStartAddress = async () => {
  if (!startAddress.value) {
    ElMessage.warning('请输入起点地址')
    return false
  }

  try {
    const geocoder = new AMap.Geocoder({ city: '全国' })

    const result = await new Promise((resolve, reject) => {
      geocoder.getLocation(startAddress.value, (status, result) => {
        if (status === 'complete' && result.info === 'OK' && result.geocodes?.length > 0) {
          resolve(result.geocodes[0])
        } else {
          reject(new Error('地址解析失败'))
        }
      })
    })

    // 保存为 LngLat 对象
    startLngLat.value = result.location
    return true
  } catch (error) {
    console.error('地址解析失败:', error)
    ElMessage.error('地址解析失败，请检查输入')
    return false
  }
}

// 规划路线
const planRoute = async () => {
  // 检查终点坐标
  if (!longitude.value || !latitude.value) {
    ElMessage.warning('景点位置信息不完整')
    return
  }

  const endLng = parseFloat(longitude.value)
  const endLat = parseFloat(latitude.value)

  if (isNaN(endLng) || isNaN(endLat)) {
    ElMessage.error('景点坐标无效')
    return
  }

  const endPoint = [endLng, endLat]

  // 处理起点
  let startPoint = null

  if (startLngLat.value) {
    // 如果已经有起点坐标
    startPoint = [startLngLat.value.getLng(), startLngLat.value.getLat()]
  } else if (startAddress.value) {
    // 如果有地址，尝试解析
    const success = await searchStartAddress()
    if (success && startLngLat.value) {
      startPoint = [startLngLat.value.getLng(), startLngLat.value.getLat()]
    } else {
      ElMessage.warning('无法解析起点地址')
      planning.value = false
      return
    }
  } else {
    // 默认使用当前位置或天安门
    if (navigator.geolocation) {
      ElMessage.info('正在获取您的位置...')
      await new Promise((resolve) => {
        navigator.geolocation.getCurrentPosition(
            (position) => {
              startPoint = [position.coords.longitude, position.coords.latitude]
              startLngLat.value = new AMap.LngLat(startPoint[0], startPoint[1])
              resolve()
            },
            () => {
              startPoint = [116.397428, 39.90923]
              startLngLat.value = new AMap.LngLat(startPoint[0], startPoint[1])
              resolve()
            }
        )
      })
    } else {
      startPoint = [116.397428, 39.90923]
      startLngLat.value = new AMap.LngLat(startPoint[0], startPoint[1])
    }
  }

  if (!startPoint) {
    ElMessage.warning('无法确定起点位置')
    planning.value = false
    return
  }

  // 计算两点距离（单位：米）
  const distance = calculateDistance(
      startPoint[1], startPoint[0],
      endLat, endLng
  )
  console.log('起点:', startPoint, '终点:', endPoint, '距离:', distance, '米')

  planning.value = true

  try {
    // 根据当前选中的标签执行不同的路线规划
    switch (activeTab.value) {
      case 'driving':
        driving.value.search(
            new AMap.LngLat(startPoint[0], startPoint[1]),
            new AMap.LngLat(endPoint[0], endPoint[1]),
            (status, result) => {
              if (status === 'complete') {
                ElMessage.success('驾车路线规划成功')
              } else {
                ElMessage.error('驾车路线规划失败：' + (result.info || '未知错误'))
              }
              planning.value = false
            }
          )
        break

      case 'walking':
        // 检查距离，超过5公里提示
        if (distance > 5000) {
          ElMessage.warning(`步行距离约 ${(distance/1000).toFixed(1)} 公里，距离较远，建议选择其他出行方式`)
        }
        walking.value.search(startPoint, endPoint, (status, result) => {
          planning.value = false
          if (status === 'complete') {
            ElMessage.success('步行路线规划成功')
          } else {
            console.error('步行路线规划失败:', result)
            if (result?.info === 'OVER_DIRECTION_RANGE') {
              ElMessage.warning('步行距离超出规划范围（建议5公里以内）')
            } else {
              ElMessage.error('步行路线规划失败：' + (result?.info || '无法规划步行路线'))
            }
          }
        })
        break

      case 'riding':
        // 检查距离，超过20公里提示
        if (distance > 20000) {
          ElMessage.warning(`骑行距离约 ${(distance/1000).toFixed(1)} 公里，距离较远，建议选择其他出行方式`)
        }
        riding.value.search(startPoint, endPoint, (status, result) => {
          planning.value = false
          if (status === 'complete') {
            ElMessage.success('骑行路线规划成功')
          } else {
            console.error('骑行路线规划失败:', result)
            if (result?.info === 'OVER_DIRECTION_RANGE') {
              ElMessage.warning('骑行距离超出规划范围（建议20公里以内）')
            } else if (!result) {
              ElMessage.error('骑行路线规划失败，请检查起点和终点坐标')
            } else {
              ElMessage.error('骑行路线规划失败：' + (result?.info || '无法规划骑行路线'))
            }
          }
          planning.value = false
        })
        break

      case 'transfer':
        transfer.value.search(
            new AMap.LngLat(startPoint[0], startPoint[1]),
            new AMap.LngLat(endPoint[0], endPoint[1]),
            (status, result) => {
              planning.value = false
              if (status === 'complete') {
                ElMessage.success('公交路线规划成功')
              } else {
                ElMessage.error('公交路线规划失败：' + (result.info || '未知错误'))
              }
            }
          )
        break
    }
  } catch (error) {
    console.error('路线规划失败:', error)
    ElMessage.error('路线规划失败：' + error.message)
    planning.value = false
  }
}

// 清除路线
const clearRoute = () => {
  // 清除驾车路线
  if (driving.value) {
    driving.value.clear()
  }
  // 清除步行路线
  if (walking.value) {
    walking.value.clear()
  }
  // 清除骑行路线
  if (riding.value) {
    riding.value.clear()
  }
  // 清除公交换乘
  if (transfer.value) {
    transfer.value.clear()
  }

  // 清空路线面板
  const panel = document.getElementById('routePanel')
  if (panel) {
    panel.innerHTML = ''
  }

  ElMessage.success('已清除路线')
}

// 计算两点距离（Haversine公式）
const calculateDistance = (lat1, lng1, lat2, lng2) => {
  const R = 6371000 // 地球半径（米）
  const φ1 = lat1 * Math.PI / 180
  const φ2 = lat2 * Math.PI / 180
  const Δφ = (lat2 - lat1) * Math.PI / 180
  const Δλ = (lng2 - lng1) * Math.PI / 180

  const a = Math.sin(Δφ/2) * Math.sin(Δφ/2) +
      Math.cos(φ1) * Math.cos(φ2) *
      Math.sin(Δλ/2) * Math.sin(Δλ/2)
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a))

  return R * c
}

// 切换出行方式
const handleTabChange = () => {
  // 不清除路线，只切换规划实例
  console.log('切换到:', activeTab.value)
}

// 监听坐标变化
watch(() => [props.longitude, props.latitude], () => {
  if (map.value && props.longitude && props.latitude) {
    addDestinationMarker()
  }
})

// 组件挂载
onMounted(() => {
  console.log('组件挂载，最终参数:', {
    scenicId: scenicId.value,
    scenicName: decodedScenicName.value,
    longitude: longitude.value,
    latitude: latitude.value,
    address: decodedAddress.value
  })

  nextTick(() => {
    initMap()
  })
})

// 组件卸载
onUnmounted(() => {
  if (map.value) {
    map.value.destroy()
    map.value = null
  }
})
</script>

<style scoped>
.route-navigation {
  width: 100%;
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-sizing: border-box;
}

.route-header {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.route-header h3 {
  margin: 0;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
}

.route-tabs {
  margin-bottom: 20px;
}

.start-point,
.end-point {
  margin-bottom: 15px;
}

.end-point .coord-info {
  margin-top: 5px;
  font-size: 12px;
  color: #909399;
  padding-left: 70px;
}

.route-map {
  width: 100%;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
  margin-bottom: 15px;
}

.route-panel {
  width: 100%;
  overflow-y: auto;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  margin-bottom: 15px;
  padding: 10px;
  box-sizing: border-box;
  background: #f5f7fa;
}

.route-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}
</style>