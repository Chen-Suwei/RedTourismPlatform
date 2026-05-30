<template>
  <div class="h5-scenic-detail">
    <!-- 封面图 -->
    <div class="cover-wrapper">
      <img :src="data.scenic.cover" class="cover-img" />
      <div class="cover-overlay">
        <div class="cover-info">
          <div class="cover-tags">
            <el-tag size="small" effect="dark" color="#C62F2F" v-if="data.scenic.recommend === '是'">推荐</el-tag>
          </div>
          <div class="cover-name">{{ data.scenic.name }}</div>
        </div>
      </div>
      <!-- 收藏按钮 -->
      <div class="collect-btn" @click="data.userCollect?.id ? removeCollect() : addCollect()">
        <el-icon :size="24" :color="data.userCollect?.id ? 'orange' : 'white'">
          <starFilled v-if="data.userCollect?.id" />
          <star v-else />
        </el-icon>
      </div>
    </div>

    <!-- 景点基本信息 -->
    <div class="info-card">
      <div class="info-row">
        <span class="info-label">📍 地址</span>
        <span class="info-value">{{ data.scenic.address }}</span>
      </div>
      <div class="info-row">
        <span class="info-label">🕐 开放时间</span>
        <span class="info-value">{{ data.scenic.opentime }}</span>
      </div>
      <div class="info-desc">{{ data.scenic.description }}</div>
    </div>

    <!-- 门票模块 -->
    <div class="ticket-section">
      <div v-if="data.scenic.ticket !== '免费'" class="ticket-info-card">
        <div class="ticket-info-left">
          <div class="ticket-info-title">门票信息</div>
          <div class="ticket-info-desc">{{ data.scenic.ticket }}</div>
        </div>
        <el-button @click="router.push('/h5/ticket?scenicId=' + data.scenic.id)" type="primary" round size="large">
          前往购票 <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
      <div v-else-if="data.scenic.ticket === '免费'" class="ticket-free-card">
        <el-icon color="#67c23a" size="20"><CircleCheckFilled /></el-icon>
        <span>免费参观，无需预订门票</span>
      </div>
    </div>

    <!-- 选项卡内容 -->
    <div class="tab-card">
      <div class="tab-header">
        <span
          v-for="tab in tabList"
          :key="tab.key"
          :class="['tab-item', { active: data.current === tab.key }]"
          @click="changeTab(tab.key)"
        >{{ tab.label }}</span>
      </div>
      <!-- 景点详情 -->
      <div v-if="data.current === '景点详情'" class="tab-content" v-html="data.scenic.content"></div>

      <!-- 精彩评论 -->
      <div v-if="data.current === '精彩评论'" class="tab-content comment-tab">
        <!-- 发表评论 -->
        <div class="comment-input-area">
          <div class="comment-user-row">
            <img :src="data.user?.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" class="comment-avatar" />
            <span class="comment-name">{{ data.user?.name || '游客' }}</span>
          </div>
          <el-input
            v-model="data.newComment.content"
            type="textarea"
            :rows="3"
            placeholder="分享您的游玩体验..."
            maxlength="500"
            show-word-limit
          />
          <div class="comment-footer">
            <div class="comment-rating">
              <span>评分：</span>
              <el-rate v-model="data.newComment.score" :colors="['#99A9BF', '#F7BA2A', '#FF9900']" />
            </div>
            <el-button type="primary" size="small" round @click="submitComment" :loading="data.submitting">发表评论</el-button>
          </div>
        </div>

        <!-- 评论列表 -->
        <div v-if="data.commentList.length === 0" class="empty-tip">暂无评论...</div>
        <div v-for="item in data.commentList" :key="item.id" class="comment-item">
          <img :src="item.userAvatar" class="comment-avatar" />
          <div class="comment-body">
            <div class="comment-top">
              <span class="comment-user">{{ item.userName }}</span>
              <el-rate v-model="item.score" disabled allow-half show-score size="small" />
              <el-button v-if="item.userId === data.user?.id" type="danger" link size="small" @click="deleteComment(item.id)">
                <el-icon><Delete /></el-icon>删除
              </el-button>
            </div>
            <div class="comment-time">{{ item.time }}</div>
            <div class="comment-text">{{ item.content }}</div>
          </div>
        </div>
        <div v-if="data.total > data.pageSize" class="pagination-wrap">
          <el-pagination background layout="prev, pager, next" small :page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total" @current-change="loadComment" />
        </div>
      </div>

      <!-- 位置导航 -->
      <div v-if="data.current === '位置导航'" class="tab-content">
        <el-empty v-if="!data.location" description="该景点暂无位置信息" :image-size="120">
          <el-button type="primary" size="small" @click="loadLocation">重新加载</el-button>
        </el-empty>
        <div v-else class="map-section">
          <div class="map-actions">
            <el-button type="primary" size="small" round @click="openRouteNavigation">
              <el-icon><Guide /></el-icon> 开始导航
            </el-button>
            <el-button size="small" round @click="openInMapApp">
              <el-icon><Share /></el-icon> 打开地图APP
            </el-button>
          </div>
          <div
            :key="'map-' + data.id + '-' + data.current"
            id="detailMapContainer"
            class="map-container"
          ></div>
          <div class="map-tip">
            <el-icon><InfoFilled /></el-icon> 点击标记查看详情
            <span v-if="data.location.description"> | {{ data.location.description }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, nextTick, watch } from "vue";
import router from "@/router";
import request from "@/utils/request";
import { ElMessage } from "element-plus";
import { Location, ArrowRight, CircleCheckFilled, Star, StarFilled, Delete, Guide, Share, InfoFilled } from '@element-plus/icons-vue';
import amapConfig from '@/config/amap'
import AMapLoader from '@amap/amap-jsapi-loader';

const tabList = [
  { key: '景点详情', label: '景点详情' },
  { key: '精彩评论', label: '精彩评论' },
  { key: '位置导航', label: '位置导航' }
]

const formRef = ref()
const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  id: router.currentRoute.value.query.id,
  scenic: {},
  current: '景点详情',
  commentList: [],
  userCollect: {},
  visitTime: {},
  location: null, // 位置信息
  detailMap: null, // 地图实例
  detailMarker: null, // 标记实例,
  pageNum: 1,
  pageSize: 10,
  total: 0,
  submitting: false,
  newComment: {
    content: '',
    score: 5, // 默认5星
    userId: null,
    scenicId: null
  }
})

// 增加阅读量
const increaseReadCount = async () => {
  try {
    await request.put(`/scenic/increaseVisitCount/${data.id}`)
  } catch (error) {
    console.error('更新阅读量失败:', error)
  }
}

// 当前景点是否被当前登录的用户收藏
const loadCollect = () => {
  request.get('/scenicCollect/selectAll', {
    params:{
      scenicId: data.id,
      userId: data.user.id
    }
  }).then(res => {
    if (res.data?.length > 0) {
      data.userCollect = res.data[0]
    } else {
      data.userCollect = {}
    }
  })
}

// 取消收藏
const removeCollect = () => {
  request.delete('/scenicCollect/delete/' + data.userCollect.id).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      loadCollect()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 收藏
const addCollect = () => {
  request.post('/scenicCollect/add', {scenicId: data.id, userId: data.user.id}).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      loadCollect()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 切换标签
const changeTab = async (tabName) => {
  data.current = tabName
  console.log('切换到标签:', tabName)

  // 当切换到位置导航标签时，初始化地图
  if (tabName === '位置导航') {
    // 确保位置数据已加载
    if (!data.location) {
      await loadLocation()
    }

    // 如果有位置数据，初始化地图
    if (data.location) {
      setTimeout(() => {
        initDetailMap()
      }, 300)
    } else {
      ElMessage.info('该景点暂无位置信息')
    }
  }
}

// 加载景点详情
const load = () => {
  request.get('/scenic/selectById/' + data.id).then( res => {
    data.scenic = res.data
  } )
  increaseReadCount()
}

// 加载评论
const loadComment = () => {
  request.get('/scenicComment/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      scenicId: data.id
    }
  }).then(res => {
    if (res.code === '200') {
      data.commentList = res.data?.list || []
      data.total = res.data?.total
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 提交评论
const submitComment = async () => {
  // 检查用户是否登录
  if (!data.user || !data.user.id) {
    ElMessage.warning('请先登录后再发表评论')
    router.push('/login')
    return
  }

  // 验证评论内容
  if (!data.newComment.content || data.newComment.content.trim() === '') {
    ElMessage.warning('评论内容不能为空')
    return
  }

  // 验证评分
  if (!data.newComment.score || data.newComment.score < 0.5) {
    ElMessage.warning('请给景点评分')
    return
  }

  data.submitting = true

  try {
    // 构建评论对象
    const commentData = {
      content: data.newComment.content.trim(),
      score: data.newComment.score,
      userId: data.user.id,
      userName: data.user.name,
      userAvatar: data.user.avatar,
      scenicId: parseInt(data.id),
      scenicName: data.scenic.name,
      scenicCover: data.scenic.cover,
      time: new Date().toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit',
        hour12: false
      }).replace(/\//g, '-')
    }

    console.log('提交评论数据:', commentData)

    // 调用新增接口
    const res = await request.post('/scenicComment/add', commentData)

    if (res.code === '200') {
      ElMessage.success('评论发表成功')

      // 清空评论输入框
      data.newComment.content = ''
      data.newComment.score = 5

      // 重新加载第一页评论
      data.pageNum = 1
      await loadComment()
    } else {
      ElMessage.error(res.msg || '评论发表失败')
    }
  } catch (error) {
    console.error('提交评论失败:', error)
    ElMessage.error('评论发表失败，请稍后重试')
  } finally {
    data.submitting = false
  }
}

// 删除评论
const deleteComment = (id) => {
  ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await request.delete(`/scenicComment/delete/${id}`)

      if (res.code === '200') {
        ElMessage.success('删除成功')
        loadComment()
      } else {
        ElMessage.error(res.msg || '删除失败')
        console.error('删除失败详细:', res)
      }
    } catch (error) {
      console.error('删除评论异常:', error)

      if (error.response) {
        // 服务器返回了错误响应
        console.error('错误状态码:', error.response.status)
        console.error('错误响应头:', error.response.headers)
        console.error('错误响应数据:', error.response.data)
        ElMessage.error(`删除失败: ${error.response.data?.msg || error.response.statusText}`)
      } else if (error.request) {
        // 请求发送了但没有收到响应
        console.error('没有收到响应:', error.request)
        ElMessage.error('服务器无响应，请稍后重试')
      } else {
        // 请求配置出错
        console.error('请求配置错误:', error.message)
        ElMessage.error('请求配置错误: ' + error.message)
      }
    }
  }).catch(() => {
    console.log('用户取消了删除操作')
  })
}

// 加载位置
const loadLocation = () => {
  console.log('开始加载位置数据, scenicId:', data.id)

  return request.get('/scenicLocation/selectAll', {
    params: {
      scenicId: data.id
    }
  }).then(res => {
    console.log('位置接口返回:', res)

    if (res.code === '200') {
      // 接口返回的是数组，取第一个元素
      const locationData = res.data && res.data.length > 0 ? res.data[0] : null

      if (locationData) {
        data.location = locationData
        console.log('✅ 位置数据加载成功:', data.location)
        console.log('经度:', data.location.longitude, '类型:', typeof data.location.longitude)
        console.log('纬度:', data.location.latitude, '类型:', typeof data.location.latitude)
      } else {
        console.log('该景点暂无位置信息')
        data.location = null
        ElMessage.info('该景点暂无位置信息')
      }

      return data.location
    } else {
      console.error('位置数据加载失败:', res.msg)
      ElMessage.error(res.msg)
      return null
    }
  }).catch(error => {
    console.error('位置接口请求异常:', error)
    return null
  })
}

// 添加标记到详情地图
const addMarkerToDetailMap = (lng, lat) => {
  if (!data.detailMap) {
    console.error('地图实例不存在，无法添加标记')
    return
  }

  try {
    // 清除旧标记
    if (data.detailMarker) {
      data.detailMarker.setMap(null)
      data.detailMarker = null
    }

    console.log('添加标记，坐标:', lng, lat)

    // 创建标记
    data.detailMarker = new AMap.Marker({
      position: [lng, lat],
      map: data.detailMap,
      title: data.location?.scenicName || data.scenic?.name || '景点位置',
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
        <div style="padding: 12px; max-width: 280px;">
          <h4 style="margin: 0 0 8px 0; color: #409eff; font-size: 16px;">
            ${data.location?.scenicName || data.scenic?.name || '景点位置'}
          </h4>
          <p style="margin: 5px 0; color: #666; font-size: 13px;">
            <span style="color: #999;">地址：</span>${data.location?.address || data.scenic?.address || '暂无地址'}
          </p>
          <p style="margin: 5px 0; color: #666; font-size: 13px;">
            <span style="color: #999;">坐标：</span>${lng.toFixed(6)}, ${lat.toFixed(6)}
          </p>
        </div>
      `,
      offset: new AMap.Pixel(0, -30),
      closeWhenClickMap: true
    })

    data.detailMarker.on('click', () => {
      infoWindow.open(data.detailMap, [lng, lat])
    })

    // 自动打开信息窗体
    setTimeout(() => {
      if (data.detailMap && data.detailMarker) {
        infoWindow.open(data.detailMap, [lng, lat])
      }
    }, 500)

    console.log('✅ 标记添加成功')
  } catch (error) {
    console.error('添加标记失败:', error)
  }
}

// 初始化详情页地图
const initDetailMap = async (retryCount = 0) => {
  console.log(`开始初始化地图... (尝试第 ${retryCount + 1} 次)`)

  // 等待DOM渲染完成
  await nextTick()

  // 检查当前是否在位置导航标签
  if (data.current !== '位置导航') {
    console.log('当前不在位置导航标签，跳过地图初始化')
    return
  }

  // 详细检查位置数据
  console.log('当前location数据:', data.location)

  if (!data.location) {
    console.log('位置数据不存在，重新加载...')
    await loadLocation()
  }

  // 再次检查
  if (!data.location) {
    ElMessage.warning('暂无位置信息')
    return
  }

  // 获取坐标 - 支持字符串和数字
  let lng, lat

  // 检查字段是否存在
  if (data.location.longitude === undefined || data.location.longitude === null) {
    console.error('经度字段不存在')
    ElMessage.error('位置数据缺少经度信息')
    return
  }

  if (data.location.latitude === undefined || data.location.latitude === null) {
    console.error('纬度字段不存在')
    ElMessage.error('位置数据缺少纬度信息')
    return
  }

  // 解析坐标
  lng = typeof data.location.longitude === 'string'
      ? parseFloat(data.location.longitude)
      : data.location.longitude

  lat = typeof data.location.latitude === 'string'
      ? parseFloat(data.location.latitude)
      : data.location.latitude

  console.log('解析后坐标:', { lng, lat })
  console.log('是否为有效数字:', {
    lngValid: !isNaN(lng) && isFinite(lng),
    latValid: !isNaN(lat) && isFinite(lat)
  })

  // 验证坐标有效性
  if (isNaN(lng) || isNaN(lat) || !isFinite(lng) || !isFinite(lat)) {
    console.error('坐标数据无效:', { lng, lat })
    ElMessage.warning('坐标数据无效')
    return
  }

  const container = document.getElementById('detailMapContainer')
  if (!container) {
    console.error('地图容器未找到')
    if (retryCount < 5) {
      setTimeout(() => initDetailMap(retryCount + 1), 300)
    }
    return
  }

  // 强制设置容器尺寸和可见性
  container.style.width = '100%'
  container.style.height = '500px'
  container.style.display = 'block'
  container.style.visibility = 'visible'
  container.style.opacity = '1'

  try {
    // 确保全局安全密钥配置
    if (!window._AMapSecurityConfig) {
      window._AMapSecurityConfig = {
        securityJsCode: amapConfig.securityJsCode
      }
    }

    // 如果已有地图实例，先销毁
    if (data.detailMap) {
      try {
        data.detailMap.destroy()
      } catch (e) {
        console.warn('销毁旧地图实例失败:', e)
      }
      data.detailMap = null
      data.detailMarker = null
    }

    console.log('创建地图实例，坐标:', lng, lat)

    // 创建地图实例
    data.detailMap = new AMap.Map('detailMapContainer', {
      zoom: 16,
      center: [lng, lat],
      resizeEnable: true,
      viewMode: '2D'
    })

    // 监听地图加载完成事件
    data.detailMap.on('complete', () => {
      console.log('✅ 地图渲染完成')

      // 添加标记
      addMarkerToDetailMap(lng, lat)

      // 添加控件
      try {
        data.detailMap.addControl(new AMap.Scale())
        data.detailMap.addControl(new AMap.ToolBar({
          position: 'RT',
          ruler: true,
          locate: true
        }))
      } catch (e) {
        console.warn('控件添加失败:', e)
      }

      // 强制地图容器重绘
      setTimeout(() => {
        if (data.detailMap) {
          data.detailMap.resize()
        }
      }, 100)
    })

  } catch (error) {
    console.error('❌ 详情页地图初始化失败:', error)

    // 自动重试
    if (retryCount < 5) {
      console.log(`初始化失败，${retryCount + 1}/5 次重试...`)
      setTimeout(() => initDetailMap(retryCount + 1), 1000)
    } else {
      ElMessage.error('地图加载失败：' + (error.message || '请刷新页面重试'))
    }
  }
}

// 打开路线导航页面（新标签页）
const openRouteNavigation = () => {
  if (!data.location?.longitude || !data.location?.latitude) {
    ElMessage.warning('该景点暂无位置信息')
    return
  }

  console.log('跳转到路线规划，参数:', {
    scenicId: data.id,
    scenicName: data.scenic.name,
    longitude: data.location.longitude,
    latitude: data.location.latitude,
    address: data.location.address || data.scenic.address || ''
  })

  // 方式1：新标签页打开（推荐）
  const routeUrl = router.resolve({
    path: '/h5/routeNavigation',
    query: {
      scenicId: data.id,
      scenicName: data.scenic.name,
      longitude: data.location.longitude,
      latitude: data.location.latitude,
      address: data.location.address || data.scenic.address || ''
    }
  })
  window.open(routeUrl.href, '_blank')

  // 方式2：使用路由跳转
  // router.push({
  //   path: '/front/route-navigation',
  //   query: {
  //     scenicId: data.id,
  //     scenicName: data.scenic.name,
  //     longitude: data.location.longitude,
  //     latitude: data.location.latitude
  //   }
  // })
}

// 打开地图APP导航
const openInMapApp = () => {
  if (!data.location?.longitude || !data.location?.latitude) {
    ElMessage.warning('暂无位置信息')
    return
  }

  const lng = data.location.longitude
  const lat = data.location.latitude
  const name = data.location.scenicName || data.scenic.name || '景点位置'
  const address = data.location.address || data.scenic.address || ''

  // 检测设备环境
  const ua = navigator.userAgent.toLowerCase()
  const isiOS = !!ua.match(/\(i[^;]+;( u;)? cpu.+mac os x/)
  const isAndroid = ua.indexOf('android') > -1 || ua.indexOf('adr') > -1
  const isWeChat = ua.indexOf('micromessenger') > -1
  const isPC = !isiOS && !isAndroid

  console.log('设备环境:', { isiOS, isAndroid, isWeChat, isPC })

  // 根据环境选择不同的打开方式
  if (isPC) {
    // PC端：直接打开高德地图网页版
    const webUrl = `https://uri.amap.com/marker?position=${lng},${lat}&name=${encodeURIComponent(name)}&src=appname`
    window.open(webUrl, '_blank')
    return
  }

  if (isWeChat) {
    // 微信内：提示用户使用浏览器打开
    ElMessage.warning('请点击右上角选择"在浏览器中打开"使用地图导航')

    // 同时提供高德地图网页版链接
    setTimeout(() => {
      const webUrl = `https://uri.amap.com/marker?position=${lng},${lat}&name=${encodeURIComponent(name)}&src=appname`
      window.open(webUrl, '_blank')
    }, 500)
    return
  }

  // 移动端：尝试打开APP
  let mapUrl = ''
  let webUrl = ''

  if (isiOS) {
    // iOS设备 - 优先使用苹果地图，备选高德地图网页版
    mapUrl = `http://maps.apple.com/?ll=${lat},${lng}&q=${encodeURIComponent(name)}`
    webUrl = `https://uri.amap.com/marker?position=${lng},${lat}&name=${encodeURIComponent(name)}&src=appname`
  } else if (isAndroid) {
    // Android设备 - 优先使用高德地图APP，备选网页版
    mapUrl = `androidamap://viewMap?sourceApplication=appname&poiname=${encodeURIComponent(name)}&lat=${lat}&lon=${lng}&dev=0`
    webUrl = `https://uri.amap.com/marker?position=${lng},${lat}&name=${encodeURIComponent(name)}&src=appname`
  }

  // 尝试打开APP
  window.location.href = mapUrl

  // 500ms后检查是否成功打开APP，如果没有则跳转到网页版
  setTimeout(() => {
    // 如果页面还可见，说明没有成功跳转APP
    if (document.hasFocus()) {
      window.open(webUrl, '_blank')
    }
  }, 800)
}

// ✅ 调试方法 - 手动初始化地图（已定义）
const debugInitMap = () => {
  console.log('手动初始化地图')
  if (data.location?.longitude && data.location?.latitude) {
    initDetailMap()
  } else {
    ElMessage.warning('位置数据未加载')
  }
}

// 监听位置数据变化
watch(() => data.location, (newVal) => {
  if (newVal?.longitude && newVal?.latitude && data.current === '位置导航') {
    nextTick(() => {
      initDetailMap()
    })
  }
}, { deep: false })

// 组件挂载时加载数据
onMounted(async () => {
  // 先加载景点详情
  await load()

  // 再加载位置信息（取第一个元素）
  await loadLocation()

  // 加载其他数据
  loadCollect()
  loadComment()

  // 预加载高德地图
  const preloadMap = async () => {
    try {
      if (typeof AMap === 'undefined') {
        await AMapLoader.load({
          key: amapConfig.key,
          version: amapConfig.version,
          plugins: ['AMap.Scale', 'AMap.ToolBar', 'AMap.InfoWindow']
        })
        console.log('✅ 高德地图预加载成功')
      }
    } catch (error) {
      console.error('高德地图预加载失败:', error)
    }
  }

  preloadMap()
})
</script>

<style scoped>
.h5-scenic-detail {
  background: #f8f9fc;
  min-height: 100vh;
  padding-bottom: 24px;
}

/* 封面图 */
.cover-wrapper {
  position: relative;
  width: 100%;
  aspect-ratio: 16/9;
  max-height: 300px;
  overflow: hidden;
}
.cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  position: absolute;
  inset: 0;
}
.cover-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(transparent, rgba(0,0,0,0.7));
  padding: 40px 16px 14px;
}
.cover-info {
  display: flex;
  align-items: center;
  gap: 8px;
}
.cover-name {
  font-size: 22px;
  font-weight: 700;
  color: white;
  text-shadow: 0 1px 4px rgba(0,0,0,0.3);
}
.collect-btn {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(0,0,0,0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

/* 基本信息卡片 */
.info-card {
  background: white;
  border-radius: 16px;
  margin: -16px 12px 12px;
  padding: 16px;
  position: relative;
  z-index: 2;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}
.info-row {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 10px;
  font-size: 14px;
}
.info-label {
  color: #64748b;
  flex-shrink: 0;
  width: 70px;
}
.info-value {
  color: #1e293b;
  flex: 1;
}
.info-desc {
  margin-top: 8px;
  padding: 10px 12px;
  background: #f8f2eb;
  border-radius: 8px;
  font-size: 13px;
  color: #475569;
  line-height: 1.6;
}

/* 门票模块 */
.ticket-section {
  margin: 0 12px 12px;
}
.ticket-info-card {
  background: linear-gradient(135deg, #f0f7ff, #e8f4fd);
  border-radius: 14px;
  padding: 14px 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}
.ticket-info-title {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
}
.ticket-info-desc {
  font-size: 12px;
  color: #64748b;
  margin-top: 2px;
}
.ticket-free-card {
  background: #f0f9f0;
  border-radius: 14px;
  padding: 14px 16px;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #475569;
}

/* 选项卡卡片 */
.tab-card {
  background: white;
  border-radius: 16px;
  margin: 0 12px;
  padding: 0;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}
.tab-header {
  display: flex;
  border-bottom: 1px solid #f0f0f0;
  padding: 0 12px;
  overflow-x: auto;
  scrollbar-width: none;
}
.tab-header::-webkit-scrollbar { display: none; }
.tab-item {
  padding: 14px 16px;
  font-size: 14px;
  color: #64748b;
  cursor: pointer;
  white-space: nowrap;
  border-bottom: 2px solid transparent;
  transition: all 0.2s;
  flex-shrink: 0;
}
.tab-item.active {
  color: #C62F2F;
  font-weight: 600;
  border-bottom-color: #C62F2F;
}
.tab-content {
  padding: 16px;
  font-size: 14px;
  line-height: 1.8;
  color: #334155;
}

/* 评论区域 */
.comment-tab { padding: 16px; }
.comment-input-area {
  background: #f8fafc;
  border-radius: 12px;
  padding: 14px;
  margin-bottom: 20px;
}
.comment-user-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}
.comment-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
}
.comment-name {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
}
.comment-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
  gap: 8px;
  flex-wrap: wrap;
}
.comment-rating {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #475569;
}
.comment-item {
  display: flex;
  gap: 10px;
  padding: 14px 0;
  border-bottom: 1px solid #f1f5f9;
}
.comment-body { flex: 1; min-width: 0; }
.comment-top {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}
.comment-user {
  font-weight: 600;
  font-size: 14px;
  color: #1e293b;
}
.comment-time {
  font-size: 12px;
  color: #94a3b8;
  margin: 2px 0 4px;
}
.comment-text {
  font-size: 14px;
  color: #334155;
  line-height: 1.5;
}
.empty-tip {
  text-align: center;
  padding: 30px;
  color: #94a3b8;
  font-size: 14px;
}
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}

/* 地图区域 */
.map-section { padding: 0; }
.map-actions {
  display: flex;
  gap: 8px;
  margin-bottom: 10px;
}
.map-container {
  width: 100%;
  height: 50vw;
  min-height: 240px;
  max-height: 400px;
  border-radius: 10px;
  border: 1px solid #e2e8f0;
}
.map-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #94a3b8;
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>