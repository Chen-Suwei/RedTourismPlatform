<template>
  <div class="scenic-overview">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>
        <span class="title-icon">🗺️</span>
        北京市红色景点分布图
      </h1>
      <p class="sub-title">探寻红色足迹 · 传承革命精神</p>
    </div>

    <!-- 地图区域 -->
    <el-card class="map-card" shadow="hover">
      <div class="map-header">
        <div class="map-title">
          <el-icon><Location /></el-icon>
          <span>景点分布地图</span>
        </div>
        <div class="map-actions">
          <el-button type="primary" link @click="fitMapToMarkers" :disabled="!mapInitialized || markers.length === 0">
            <el-icon><Aim /></el-icon> 适应地图
          </el-button>
          <el-button type="primary" link @click="refreshMap" :disabled="!mapInitialized">
            <el-icon><Refresh /></el-icon> 刷新地图
          </el-button>
        </div>
      </div>

      <!-- 地图容器 -->
      <div
          id="overviewMapContainer"
          class="overview-map"
          :style="{ height: mapHeight + 'px' }"
      ></div>

      <!-- 加载状态 -->
      <div v-if="loading" class="map-loading">
        <el-skeleton :rows="5" animated />
      </div>
    </el-card>

    <!-- 搜索和筛选区域 -->
    <el-card class="filter-card" shadow="hover">
      <el-row :gutter="20" align="middle">
        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <el-input
              v-model="searchForm.name"
              placeholder="输入景点名称搜索"
              clearable
              @keyup.enter="handleSearch"
              class="search-input"
          >
            <template #prefix>
              <el-icon class="input-icon"><Search /></el-icon>
            </template>
          </el-input>
        </el-col>

        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <div class="filter-item">
            <el-select
                v-model="searchForm.themeId"
                placeholder="按主题筛选"
                clearable
                filterable
                @change="handleSearch"
                class="theme-select"
            >
              <el-option
                  v-for="item in data.themeList"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
              >
                <span class="theme-option">
                  <span class="theme-dot" :style="{ backgroundColor: getThemeColor(item.id) }"></span>
                  {{ item.name }}
                </span>
              </el-option>
            </el-select>
          </div>
        </el-col>

        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <div class="filter-item">
            <el-select
                v-model="searchForm.district"
                placeholder="按区域筛选"
                clearable
                filterable
                allow-create
                @change="handleSearch"
                class="district-select"
            >
              <el-option
                  v-for="item in districtList"
                  :key="item"
                  :label="item"
                  :value="item"
              />
            </el-select>
          </div>
        </el-col>

        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <div class="button-group">
            <el-button type="primary" @click="handleSearch" class="search-btn">
              <el-icon><Search /></el-icon> 搜索
            </el-button>
            <el-button @click="resetSearch" class="search-btn">
              <el-icon><Refresh /></el-icon> 重置
            </el-button>
          </div>
        </el-col>
      </el-row>

      <!-- 统计信息卡片 -->
      <div class="stat-cards">
        <div class="stat-item">
          <span class="stat-label">总景点数</span>
          <span class="stat-value">{{ filteredScenicList.length }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">主题数量</span>
          <span class="stat-value">{{ data.themeList.length }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">覆盖区域</span>
          <span class="stat-value">{{ districtList.length }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">有坐标</span>
          <span class="stat-value">{{ scenicWithLocationCount }}</span>
        </div>
      </div>
    </el-card>

    <!-- 图例说明 -->
    <div class="legend-container">
      <div class="legend-title">
        <el-icon><InfoFilled /></el-icon>
        主题图例
      </div>
      <div class="legend-items">
        <div v-for="theme in themeColors" :key="theme.id" class="legend-item">
          <span class="legend-dot" :style="{ backgroundColor: theme.color }"></span>
          <span class="legend-name">{{ theme.name }}</span>
        </div>
      </div>
    </div>

    <!-- 景点列表区域（紧凑模式） -->
    <el-card class="list-card" shadow="hover" v-if="filteredScenicList.length > 0">
      <template #header>
        <div class="list-header">
          <div class="list-title">
            <el-icon><List /></el-icon>
            <span>景点列表 ({{ filteredScenicList.length }})</span>
          </div>
          <div class="list-actions">
            <el-radio-group v-model="viewMode" size="small">
              <el-radio-button value="grid">
                <el-icon><Grid /></el-icon>
              </el-radio-button>
              <el-radio-button value="list">
                <el-icon><List /></el-icon>
              </el-radio-button>
            </el-radio-group>
          </div>
        </div>
      </template>

      <!-- 网格视图 -->
      <el-row :gutter="20" v-if="viewMode === 'grid'">
        <el-col
            v-for="item in filteredScenicList"
            :key="item.id"
            :xs="24"
            :sm="12"
            :md="8"
            :lg="6"
        >
          <div
              class="scenic-card"
              :class="{ 'has-coord': item.longitude && item.latitude }"
              @click="goToScenicDetail(item)"
          >
            <div class="scenic-cover" :style="{ backgroundImage: item.cover ? `url(${item.cover})` : 'none' }">
              <div class="scenic-theme-tag" :style="{ backgroundColor: getThemeColor(item.themeId) }">
                {{ getThemeName(item.themeId) }}
              </div>
              <div class="scenic-coord-badge" v-if="item.longitude && item.latitude">
                <el-icon><Location /></el-icon>
              </div>
            </div>
            <div class="scenic-info">
              <h4 class="scenic-name">{{ item.name }}</h4>
              <p class="scenic-address">
                <el-icon><Position /></el-icon>
                {{ item.address || '地址待补充' }}
              </p>
              <div class="scenic-footer">
                <span class="scenic-rating" v-if="item.rating">
                  ⭐ {{ item.rating }}
                </span>
                <span class="scenic-visit" v-if="item.visitCount">
                  👁️ {{ item.visitCount }}
                </span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 列表视图 -->
      <el-table
          v-else
          :data="filteredScenicList"
          stripe
          style="width: 100%"
          @row-click="goToScenicDetail"
      >
        <el-table-column prop="name" label="景点名称" min-width="180">
          <template #default="{ row }">
            <div class="table-name-cell">
              <span class="name-dot" :style="{ backgroundColor: getThemeColor(row.themeId) }"></span>
              <span>{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="themeName" label="主题" width="150">
          <template #default="{ row }">
            <el-tag :color="getThemeColor(row.themeId)" effect="dark" size="small" style="color: white">
              {{ getThemeName(row.themeId) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="address" label="地址" min-width="200" show-overflow-tooltip />
        <el-table-column label="坐标" width="180">
          <template #default="{ row }">
            <span v-if="row.longitude && row.latitude" class="coord-text">
              {{ row.longitude.toFixed(4) }}, {{ row.latitude.toFixed(4) }}
            </span>
            <span v-else class="coord-na">暂无坐标</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click.stop="goToScenicDetail(row)">
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container" v-if="data.total > data.pageSize">
        <el-pagination
            background
            layout="prev, pager, next"
            :total="data.total"
            :page-size="data.pageSize"
            v-model:current-page="data.pageNum"
            @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 空状态 -->
    <el-empty
        v-else
        description="暂无符合条件的景点"
        :image-size="200"
    >
      <el-button type="primary" @click="resetSearch">重置筛选</el-button>
    </el-empty>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Location, Aim, InfoFilled, Position, List, Grid } from '@element-plus/icons-vue'
import amapConfig from '@/config/amap'
import AMapLoader from '@amap/amap-jsapi-loader'
import request from '@/utils/request'

const router = useRouter()

// 响应式数据
const data = reactive({
  // 景点列表
  scenicList: [],
  locationList: [],
  themeList: [],

  // 分页
  pageNum: 1,
  pageSize: 999, // 加载全部
  total: 0
})

//搜索条件
const searchForm = reactive({
  name: '',
  themeId: null,
  district: ''
})

// 视图模式
const viewMode = ref('grid')

// 状态
const loading = ref(false)
const map = ref(null)
const markers = ref([])
const currentScenicId = ref(null)

// 地图配置
const mapHeight = ref(550)
const mapInitialized = ref(false)

// 主题颜色配置（可根据需要调整）
const themeColors = [
  { id: 1, name: '革命旧址', color: '#8B4513' },
  { id: 2, name: '纪念馆', color: '#409EFF' },
  { id: 3, name: '博物馆', color: '#E6A23C' },
  { id: 4, name: '纪念园', color: '#67C23A' },
  { id: 5, name: '红色教育基地', color: '#C62F2F' }
]
//后备主题颜色
const defaultThemeColor = '#909399'

// 获取主题颜色
const getThemeColor = (themeId) => {
  try {
    if (!themeId) return defaultThemeColor
    // 确保 themeColors 是数组
    if (!Array.isArray(themeColors)) {
      console.warn('themeColors 不是数组', themeColors)
      return defaultThemeColor
    }
    const theme = themeColors.find(t => t.id === Number(themeId))
    return theme?.color || defaultThemeColor
  } catch (error) {
    console.error('getThemeColor 出错:', error)
    return defaultThemeColor
  }
}

// 获取主题名称
const getThemeName = (themeId) => {
  try {
    if (!themeId) return '未分类'
    // 优先从后端返回的themeList获取
    if (data.themeList && Array.isArray(data.themeList)) {
      const backendTheme = data.themeList.find(t => t.id === Number(themeId))
      if (backendTheme) return backendTheme.name
    }
    // 后备从硬编码获取
    if (Array.isArray(themeColors)) {
      const hardcodedTheme = themeColors.find(t => t.id === Number(themeId))
      return hardcodedTheme?.name || '未分类'
    }
    return '未分类'
  } catch (error) {
    console.error('getThemeName 出错:', error)
    return '未分类'
  }
}

// 区域列表（从景点地址中提取）
const districtList = computed(() => {
  const districts = new Set()

  data.scenicList.forEach(item => {
    if (item.address) {
      // 提取区域名（如"北京市东城区" -> "东城区"）
      const match = item.address.match(/([^市]+区|[^县]+县)/)
      if (match) {
        districts.add(match[0])
      } else {
        // 如果没有匹配到"区"或"县"，取地址的前几个字作为区域标识
        const simpleDistrict = item.address.substring(0, 3)
        if (simpleDistrict) {
          districts.add(simpleDistrict)
        }
      }
    }
  })

  return Array.from(districts).sort()
})

// 有坐标的景点数量
const scenicWithLocationCount = computed(() => {
  return data.scenicList.filter(item => item.longitude && item.latitude).length
})

// 过滤后的景点列表
const filteredScenicList = computed(() => {
  let list = data.scenicList

  // 按区域筛选（前端过滤）
  if (searchForm.district) {
    list = list.filter(item =>
        item.address && item.address.includes(searchForm.district)
    )
  }

  return list
})

// 加载景点列表
const loadScenic = async () => {
  try {
    // 构建请求参数
    const params = {
      pageNum: data.pageNum,
      pageSize: data.pageSize
    }

    // 如果有名称搜索，添加到参数
    if (searchForm.name) {
      params.name = searchForm.name
    }

    // 如果有主题筛选，添加到参数（后端已支持）
    if (searchForm.themeId) {
      params.themeId = searchForm.themeId
    }

    console.log('请求参数:', params)

    const res = await request.get('/scenic/selectPage', { params })

    if (res.code === '200') {
      data.scenicList = res.data?.list || []
      data.total = res.data?.total || 0
      console.log('✅ 景点列表加载成功:', data.scenicList.length)
    }
  } catch (error) {
    console.error('加载景点列表失败:', error)
    ElMessage.error('加载景点列表失败')
  }
}

// 加载位置信息
const loadLocationList = async () => {
  try {
    const res = await request.get('/scenicLocation/selectAll')
    if (res.code === '200') {
      data.locationList = Array.isArray(res.data) ? res.data : []
      console.log('✅ 位置信息加载成功:', data.locationList.length)

      // 调试：查看坐标数据类型
      if (data.locationList.length > 0) {
        const sample = data.locationList[0]
        console.log('坐标数据类型:', {
          longitudeType: typeof sample.longitude,
          longitudeValue: sample.longitude,
          latitudeType: typeof sample.latitude,
          latitudeValue: sample.latitude
        })
      }
    }
  } catch (error) {
    console.error('加载位置信息失败:', error)
  }
}

// 加载主题
const loadTheme = async () => {
  try {
    const res = await request.get('/theme/selectAll')
    if (res.code === '200') {
      data.themeList = res.data || []
    }
  } catch (error) {
    console.error('加载主题失败:', error)
  }
}

// 合并景点和位置数据
const mergeScenicWithLocation = () => {
  console.log('合并景点和位置数据...')

  const locationMap = new Map()
  data.locationList.forEach(loc => {
    locationMap.set(Number(loc.scenicId), loc)
  })

  let validCount = 0
  let invalidCount = 0

  data.scenicList.forEach(scenic => {
    const loc = locationMap.get(Number(scenic.id))
    if (loc) {
      // ✅ 正确处理 BigDecimal 类型
      // BigDecimal 对象可能直接有数值，或者需要调用 .toNumber()
      let lng, lat

      if (loc.longitude !== undefined && loc.longitude !== null) {
        // 如果直接是数字
        if (typeof loc.longitude === 'number') {
          lng = loc.longitude
        }
        // 如果是 BigDecimal 对象，尝试转换为数字
        else if (typeof loc.longitude === 'object' && loc.longitude.toNumber) {
          lng = loc.longitude.toNumber()
        }
        // 如果是字符串
        else {
          lng = parseFloat(loc.longitude)
        }
      }

      if (loc.latitude !== undefined && loc.latitude !== null) {
        if (typeof loc.latitude === 'number') {
          lat = loc.latitude
        }
        else if (typeof loc.latitude === 'object' && loc.latitude.toNumber) {
          lat = loc.latitude.toNumber()
        }
        else {
          lat = parseFloat(loc.latitude)
        }
      }

      // 保存处理后的数值（作为数字）
      scenic.longitude = !isNaN(lng) && isFinite(lng) ? lng : null
      scenic.latitude = !isNaN(lat) && isFinite(lat) ? lat : null
      scenic.locationId = loc.id
      scenic.address = scenic.address || loc.address || ''

      // 验证坐标
      if (scenic.longitude && scenic.latitude) {
        validCount++
      } else {
        invalidCount++
        console.warn('景点坐标无效:', scenic.name, loc.longitude, loc.latitude)
      }
    }
  })

  console.log(`坐标验证结果: 有效 ${validCount} 个, 无效 ${invalidCount} 个`)
}

// 初始化地图
const initMap = async () => {
  if (mapInitialized.value) return

  loading.value = true

  try {
    // 确保全局安全密钥配置
    if (!window._AMapSecurityConfig) {
      window._AMapSecurityConfig = {
        securityJsCode: amapConfig.securityJsCode
      }
    }

    // 加载高德地图
    await AMapLoader.load({
      key: amapConfig.key,
      version: amapConfig.version,
      plugins: [
        'AMap.Scale',
        'AMap.ToolBar',
        'AMap.InfoWindow',
        'AMap.MarkerClusterer'
      ]
    })

    // 创建地图实例
    map.value = new AMap.Map('overviewMapContainer', {
      zoom: 11,
      center: [116.397428, 39.90923], // 北京中心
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

    // 地图加载完成后再添加标记
    map.value.on('complete', () => {
      console.log('✅ 总览地图初始化成功')
      mapInitialized.value = true
      addMarkersToMap()
    })

  } catch (error) {
    console.error('❌ 总览地图初始化失败:', error)
    ElMessage.error('地图加载失败：' + error.message)
  } finally {
    loading.value = false
  }
}

// 添加标记到地图
const addMarkersToMap = () => {
  if (!map.value) return

  clearMarkers()

  const scenicWithLocation = filteredScenicList.value.filter(item =>
      item.longitude && item.latitude &&
      !isNaN(item.longitude) && !isNaN(item.latitude)
  )

  console.log('添加标记数量:', scenicWithLocation.length)

  scenicWithLocation.forEach(item => {
    try {
      const lng = safeCoordinate(item.longitude)
      const lat = safeCoordinate(item.latitude)

      if (lng < 73 || lng > 135 || lat < 3 || lat > 53) {
        console.warn('坐标超出中国范围:', item.name, lng, lat)
        return
      }

      // 验证坐标
      if (isNaN(lng) || isNaN(lat) || !isFinite(lng) || !isFinite(lat)) {
        console.warn('跳过无效坐标:', item.name, lng, lat)
        return
      }

      // 创建标记
      const marker = new AMap.Marker({
        position: [lng, lat],
        map: map.value,
        /*content: markerContent, */
        title: item.name,
        icon: 'https://webapi.amap.com/theme/v1.3/markers/n/mark_b.png'
      })

      // 创建信息窗体
      const infoWindow = new AMap.InfoWindow({
        content: createInfoWindowContent(item),
        offset: new AMap.Pixel(5, -15),
        closeWhenClickMap: true,
        autoMove: true,
        showShadow: true
      })

      marker.on('click', () => {
        // 关闭其他信息窗体
        markers.value.forEach(({infoWindow}) => infoWindow.close())
        // 打开前先设置内容，确保高度正确
        infoWindow.setContent(createInfoWindowContent(item))
        // 打开当前信息窗体
        infoWindow.open(map.value, [lng, lat])
        // 动态调整偏移量
        setTimeout(() => {
          try {
            // 获取信息窗体DOM元素
            const infoContent = document.querySelector('.amap-info-content')
            if (infoContent) {
              const height = infoContent.offsetHeight
              // 如果内容太高，可以动态调整偏移
              if (height > 200) {
                // 这里可以调整偏移，但通常不需要
              }
            }
          } catch (e) {
            console.warn('调整信息窗体偏移失败:', e)
          }
        }, 50)
        currentScenicId.value = item.id
      })

      markers.value.push({marker, infoWindow, scenic: item})
    } catch (error) {
      console.error('添加标记失败:', error, item)
    }
  })

  // 适应地图视野
  if (markers.value.length > 0) {
    setTimeout(() => {
      try {
        map.value.setFitView(markers.value.map(m => m.marker))
      } catch (error) {
        console.error('适应视野失败:', error)
      }
    }, 300)
  }
}

// 创建信息窗体内容 - 优化版卡片
const createInfoWindowContent = (item) => {
  const themeColor = getThemeColor(item.themeId)
  const themeName = getThemeName(item.themeId)

  return `
    <div style="
      padding: 16px;
      width: 280px;
      max-width: 280px;
      font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
    ">
      <div style="
        border-bottom: 2px solid ${themeColor}20;
        padding-bottom: 12px;
        margin-bottom: 12px;
      ">
        <h3 style="
          margin: 0 0 8px 0;
          color: #303133;
          font-size: 18px;
          font-weight: 600;
          line-height: 1.4;
        ">${item.name || '未知景点'}</h3>

        <div style="
          display: inline-flex;
          align-items: center;
          gap: 6px;
          padding: 4px 12px;
          background-color: ${themeColor};
          color: white;
          border-radius: 20px;
          font-size: 12px;
          font-weight: 500;
        ">
          <span>●</span>
          <span>${themeName}</span>
        </div>
      </div>

      <div style="display: flex; flex-direction: column; gap: 10px;">
        ${item.address ? `
          <div style="display: flex; gap: 8px; font-size: 13px; line-height: 1.5;">
            <span style="color: #999; min-width: 60px;">📍 地址</span>
            <span style="color: #303133; flex: 1; word-break: break-word;">${item.address}</span>
          </div>
        ` : ''}

        ${item.opentime ? `
          <div style="display: flex; gap: 8px; font-size: 13px; line-height: 1.5;">
            <span style="color: #999; min-width: 60px;">🕒 时间</span>
            <span style="color: #303133; flex: 1; word-break: break-word;">${item.opentime}</span>
          </div>
        ` : ''}

        ${item.ticket ? `
          <div style="display: flex; gap: 8px; font-size: 13px; line-height: 1.5;">
            <span style="color: #999; min-width: 60px;">🎫 门票</span>
            <span style="color: #303133; flex: 1; word-break: break-word;">${item.ticket}</span>
          </div>
        ` : ''}

        ${item.rating ? `
          <div style="display: flex; gap: 8px; font-size: 13px; line-height: 1.5;">
            <span style="color: #999; min-width: 60px;">⭐ 评分</span>
            <span style="color: #FFB800; font-weight: 500;">${item.rating}</span>
          </div>
        ` : ''}

        <div style="
          margin-top: 8px;
          padding-top: 12px;
          border-top: 1px dashed #dcdfe6;
          font-size: 11px;
          color: #909399;
          font-family: monospace;
          display: flex;
          gap: 8px;
        ">
          <span>🌐 坐标</span>
          <span>${item.longitude?.toFixed(6)}, ${item.latitude?.toFixed(6)}</span>
        </div>
      </div>

      <div style="margin-top: 16px; text-align: center;">
        <button
          style="
            width: 100%;
            background: linear-gradient(135deg, #C62F2F 0%, #E6A23C 100%);
            color: white;
            border: none;
            padding: 10px 20px;
            border-radius: 30px;
            font-size: 14px;
            font-weight: 500;
            cursor: pointer;
            transition: all 0.3s;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            box-shadow: 0 4px 12px rgba(198, 47, 47, 0.3);
          "
          onclick="window.goToDetail(${item.id})"
          onmouseover="this.style.transform='translateY(-2px)';this.style.boxShadow='0 8px 20px rgba(198,47,47,0.4)'"
          onmouseout="this.style.transform='translateY(0)';this.style.boxShadow='0 4px 12px rgba(198,47,47,0.3)'"
        >
          <span>查看详情</span>
          <span style="font-size: 16px;">→</span>
        </button>
      </div>
    </div>
  `
}

// 辅助函数：安全转换坐标
const safeCoordinate = (value, defaultValue = 116.397428) => {
  if (value === undefined || value === null) return defaultValue
  const num = parseFloat(value)
  return !isNaN(num) && isFinite(num) ? num : defaultValue
}

// 清除所有标记
const clearMarkers = () => {
  markers.value.forEach(({ marker, infoWindow }) => {
    if (marker) marker.setMap(null)
    if (infoWindow) infoWindow.close()
  })
  markers.value = []
}

// 完全重建地图实例
const rebuildMap = async () => {
  if (!mapInitialized.value) return

  try {
    // 保存当前标记数据
    const currentScenicList = filteredScenicList.value.filter(item =>
        item.longitude && item.latitude &&
        !isNaN(item.longitude) && !isNaN(item.latitude)
    )

    // 销毁旧地图
    if (map.value) {
      map.value.destroy()
      map.value = null
    }

    // 清除标记数组
    clearMarkers()

    // 重新初始化地图
    mapInitialized.value = false
    await initMap()

    // 重新添加标记
    setTimeout(() => {
      addMarkersToMap()
    }, 500)

  } catch (error) {
    console.error('重建地图失败:', error)
    ElMessage.error('地图重建失败')
  }
}

// 调整地图视野以适应所有标记
const fitMapToMarkers = () => {
  if (!map.value) {
    console.warn('地图实例不存在')
    return
  }

  if (markers.value.length === 0) {
    ElMessage.info('暂无标记可适应')
    return
  }

  try {
    console.log('适应地图，标记数量:', markers.value.length)

    // 收集所有有效标记
    const validPositions = []
    /*const bounds = new AMap.Bounds()
    let hasValidPosition = false */

    markers.value.forEach(({ marker }) => {
      if (!marker) return

      try {
        const position = marker.getPosition()
        if (position && position.lng && position.lat) {
          const lng = safeCoordinate(position.lng)
          const lat = safeCoordinate(position.lat)

          // 严格验证坐标
          if (!isNaN(lng) && !isNaN(lat) &&
              isFinite(lng) && isFinite(lat) &&
              lng >= 73 && lng <= 135 &&
              lat >= 3 && lat <= 53) {
            validPositions.push([lng, lat])
          }
        }
      } catch (error) {
        console.warn('跳过无效标记:', error)
      }
    })

    if (validPositions.length === 0) {
      ElMessage.warning('没有有效的标记位置')
      return
    }

    console.log('有效坐标数量:', validPositions.length)
    console.log('坐标范围:', {
      minLng: Math.min(...validPositions.map(p => p[0])),
      maxLng: Math.max(...validPositions.map(p => p[0])),
      minLat: Math.min(...validPositions.map(p => p[1])),
      maxLat: Math.max(...validPositions.map(p => p[1]))
    })

    // ✅ 方案1：计算中心点和合适缩放级别
    if (validPositions.length === 1) {
      // 只有一个标记，直接定位到该点并设置合适缩放
      map.value.setCenter(validPositions[0])
      map.value.setZoom(13)  // 适合单个地点的缩放级别
    } else {
      // 多个标记，计算合适的视野

      // 计算中心点
      const centerLng = validPositions.reduce((sum, p) => sum + p[0], 0) / validPositions.length
      const centerLat = validPositions.reduce((sum, p) => sum + p[1], 0) / validPositions.length

      // 计算范围
      const minLng = Math.min(...validPositions.map(p => p[0]))
      const maxLng = Math.max(...validPositions.map(p => p[0]))
      const minLat = Math.min(...validPositions.map(p => p[1]))
      const maxLat = Math.max(...validPositions.map(p => p[1]))

      // 计算经纬度跨度
      const lngSpan = maxLng - minLng
      const latSpan = maxLat - minLat

      console.log('中心点:', [centerLng, centerLat])
      console.log('跨度:', { lngSpan, latSpan })

      // 根据跨度计算合适的缩放级别
      let zoom = 11  // 默认

      if (lngSpan > 1 || latSpan > 1) {
        zoom = 9   // 大范围
      } else if (lngSpan > 0.5 || latSpan > 0.5) {
        zoom = 10  // 中范围
      } else if (lngSpan > 0.1 || latSpan > 0.1) {
        zoom = 11  // 小范围
      } else if (lngSpan > 0.05 || latSpan > 0.05) {
        zoom = 12  // 更小范围
      } else {
        zoom = 13  // 最小范围
      }

      // 设置中心点和缩放级别
      map.value.setCenter([centerLng, centerLat])
      map.value.setZoom(zoom)
    }

    ElMessage.success('已调整地图视野')
  } catch (error) {
    console.error('调整地图视野失败:', error)
    ElMessage.error('适应地图失败：' + error.message)

    // 降级方案：尝试使用 setBounds
    try {
      const bounds = new AMap.Bounds()
      markers.value.forEach(({ marker }) => {
        const pos = marker.getPosition()
        if (pos) bounds.extend(pos)
      })
      map.value.setBounds(bounds)
    } catch (boundsError) {
      console.error('降级方案也失败:', boundsError)
    }
  }
}

// 刷新地图
const refreshMap = () => {
  if (!map.value) {
    console.warn('地图实例不存在')
    return
  }

  try {
    console.log('刷新地图')

    // 直接使用绝对坐标
    const defaultCenter = [116.397428, 39.90923]
    const defaultZoom = 11

    // 先设置中心点
    map.value.setCenter(defaultCenter)

    // 再设置缩放级别
    setTimeout(() => {
      try {
        map.value.setZoom(defaultZoom)
        ElMessage.success('已刷新地图')
      } catch (zoomError) {
        console.warn('设置缩放级别失败:', zoomError)
        ElMessage.warning('刷新完成，但缩放设置失败')
      }
    }, 50)
  } catch (error) {
    console.error('刷新地图失败:', error)

    // 降级方案：重建地图
    ElMessage.info('尝试重建地图...')
    rebuildMap()
  }
}

// 跳转到景点详情
const goToScenicDetail = (scenic) => {
  if (!scenic || !scenic.id) return
  const url = router.resolve({
    path: '/front/scenicDetail',
    query: { id: scenic.id }
  })
  window.open(url.href, '_blank')
}

// 全局函数，供信息窗体调用
window.goToDetail = (id) => {
  const url = router.resolve({
    path: '/front/scenicDetail',
    query: { id }
  })
  window.open(url.href, '_blank')
}

// 处理搜索
const handleSearch = async () => {
  console.log('搜索条件:', searchForm)

  // 重置分页
  data.pageNum = 1

  // 重新加载景点列表（会带上名称和主题参数）
  await loadScenic()

  // 合并位置数据
  mergeScenicWithLocation()

  // 重新添加标记
  if (mapInitialized.value) {
    addMarkersToMap()
  }
}

// 重置搜索
const resetSearch = () => {
  searchForm.name = ''
  searchForm.themeId = null
  searchForm.district = ''

  // 重置分页
  data.pageNum = 1

  // 重新加载数据
  handleSearch()
}

// 全局函数，供信息窗体调用
window.handleScenicClick = (id) => {
  router.push(`/front/scenicDetail?id=${id}`)
}

// 监听过滤后的列表变化
watch(filteredScenicList, () => {
  if (mapInitialized.value) {
    addMarkersToMap()
  }
})

// 组件挂载
onMounted(async () => {
  // 加载所有数据
  await Promise.all([
    loadTheme(),
    loadScenic(),
    loadLocationList()
  ])

  // 合并数据
  mergeScenicWithLocation()

  // 初始化地图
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
  clearMarkers()

  // 清理全局函数
  delete window.handleScenicClick
})
</script>

<style scoped>
.scenic-overview {
  max-width: 1400px;
  margin: 0 auto;
  padding: 30px 20px;
  background: linear-gradient(135deg, #FFFBF7 0%, #ffffff 100%);
  min-height: 100vh;
}

/* 页面标题 */
.page-header {
  text-align: center;
  margin-bottom: 30px;
  position: relative;
}

.page-header h1 {
  font-size: 36px;
  margin: 0 0 10px 0;
  background: linear-gradient(135deg, #C62F2F 0%, #E6A23C 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.title-icon {
  font-size: 40px;
  background: none;
  -webkit-text-fill-color: initial;
}

.sub-title {
  color: #666;
  font-size: 16px;
  letter-spacing: 2px;
  margin: 0;
}

/* 筛选卡片 */
.filter-card {
  margin-bottom: 20px;
  border-radius: 16px;
  border: none;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.06);
}

.filter-item {
  margin-bottom: 10px;
}

.search-input .el-input__wrapper {
  border-radius: 30px;
  padding-left: 15px;
}

.input-icon {
  color: #C62F2F;
}

.theme-select .el-input__wrapper,
.district-select .el-input__wrapper {
  border-radius: 30px;
}

.theme-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.theme-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  display: inline-block;
}

.button-group {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.search-btn {
  border-radius: 30px;
  padding: 10px 25px;
  background: linear-gradient(135deg, #C62F2F 0%, #E6A23C 100%);
  border: none;
}

.reset-btn {
  border-radius: 30px;
  padding: 10px 25px;
  border-color: white;
}

/* 统计卡片 */
.stat-cards {
  display: flex;
  gap: 20px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.stat-item {
  flex: 1;
  text-align: center;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 12px;
  transition: all 0.3s;
}

.stat-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(198, 47, 47, 0.1);
}

.stat-label {
  display: block;
  font-size: 13px;
  color: #666;
  margin-bottom: 5px;
}

.stat-value {
  display: block;
  font-size: 28px;
  font-weight: bold;
  color: #C62F2F;
  line-height: 1.2;
}

/* 图例容器 */
.legend-container {
  background: white;
  border-radius: 40px;
  padding: 15px 25px;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 30px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
}

.legend-title {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #606266;
  font-weight: 500;
}

.legend-items {
  display: flex;
  gap: 25px;
  flex-wrap: wrap;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.legend-name {
  font-size: 13px;
  color: #606266;
}

/* 地图卡片 */
.map-card {
  margin-bottom: 30px;
  border-radius: 20px;
  overflow: hidden;
  border: none;
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.1);
}

.map-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
}

.map-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.map-actions {
  display: flex;
  gap: 15px;
}

.overview-map {
  width: 100%;
  height: 550px;
  border-radius: 12px;
  background-color: #f5f7fa;
}

.map-loading {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255,255,255,0.9);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10;
  border-radius: 12px;
}

/* 景点列表卡片 */
.list-card {
  border-radius: 20px;
  border: none;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.06);
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.list-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 500;
  color: #303133;
}

/* 网格视图卡片 */
.scenic-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #ebeef5;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
}

.scenic-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 24px rgba(198, 47, 47, 0.15);
  border-color: #C62F2F;
}

.scenic-card.has-coord {
  border-left: 3px solid #67C23A;
}

.scenic-cover {
  height: 160px;
  background-size: cover;
  background-position: center;
  background-color: #f5f7fa;
  position: relative;
}

.scenic-theme-tag {
  position: absolute;
  top: 12px;
  left: 12px;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  color: white;
  font-weight: 500;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.scenic-coord-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  background: rgba(103, 194, 58, 0.9);
  color: white;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.scenic-info {
  padding: 15px;
}

.scenic-name {
  margin: 0 0 8px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.scenic-address {
  margin: 0 0 12px 0;
  font-size: 13px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.scenic-footer {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #999;
}

/* 表格视图样式 */
.table-name-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.name-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  display: inline-block;
}

.coord-text {
  color: #67C23A;
  font-family: monospace;
}

.coord-na {
  color: #999;
  font-style: italic;
}

/* 分页 */
.pagination-container {
  margin-top: 30px;
  text-align: center;
}

/* 自定义标记样式 */
.custom-marker {
  cursor: pointer;
  position: relative;
}

.marker-pin {
  width: 36px;
  height: 36px;
  border-radius: 50% 50% 50% 0;
  transform: rotate(-45deg);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
  transition: all 0.3s;
}

.custom-marker:hover .marker-pin {
  transform: rotate(-45deg) scale(1.1);
  box-shadow: 0 6px 16px rgba(198, 47, 47, 0.4);
}

.marker-text {
  transform: rotate(45deg);
  color: white;
  font-size: 14px;
  font-weight: bold;
}

.marker-label {
  position: absolute;
  bottom: -20px;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 0, 0, 0.6);
  color: white;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 10px;
  white-space: nowrap;
  opacity: 0;
  transition: opacity 0.3s;
  pointer-events: none;
}

.custom-marker:hover .marker-label {
  opacity: 1;
}

/* 信息窗体样式 */
.info-window {
  padding: 16px;
  min-width: 220px;
}

.info-window h4 {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #303133;
}

.info-theme {
  margin: 0 0 5px 0;
  font-size: 13px;
  font-weight: 500;
}

.info-address {
  margin: 0 0 15px 0;
  font-size: 12px;
  color: #666;
  line-height: 1.5;
}

.info-btn {
  background: linear-gradient(135deg, #C62F2F 0%, #E6A23C 100%);
  color: white;
  border: none;
  padding: 6px 16px;
  border-radius: 20px;
  cursor: pointer;
  font-size: 12px;
  font-weight: 500;
  transition: all 0.3s;
  width: 100%;
}

.info-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(198, 47, 47, 0.3);
}

/* 响应式 */
@media (max-width: 768px) {
  .scenic-overview {
    padding: 20px 10px;
  }

  .page-header h1 {
    font-size: 28px;
  }

  .stat-cards {
    flex-wrap: wrap;
  }

  .stat-item {
    flex: 0 0 calc(50% - 10px);
  }

  .legend-container {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .legend-items {
    width: 100%;
    overflow-x: auto;
    padding-bottom: 5px;
  }

  .overview-map {
    height: 400px;
  }
}
</style>