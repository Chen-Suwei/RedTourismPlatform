<template>
  <div class="front-container" style="width: 60%">
    <div class="card" style="padding: 20px; display: flex; grid-gap: 20px; margin-bottom: 10px">
      <img :src="data.scenic.cover" alt="" style="width: 400px; height: 300px">
      <div style="flex: 1">
        <div style="display: flex; align-items: flex-start; grid-gap: 20px; margin-bottom: 10px">
          <div style="font-size: 22px; font-weight: bold; flex: 1; line-height: 25px" class="line1">
            <el-tag style="margin-right: 5px; float: left; background-color: red; color: white" type="danger" v-if="data.scenic.recommend === '是'">推荐</el-tag>
            {{ data.scenic.name }}
          </div>
          <div style="width: fit-content; cursor: pointer; color: #666" @click="addCollect" v-if="!data.userCollect?.id">
            <el-icon style="position: relative; top: 2px" size="18"><star /></el-icon>收藏
          </div>
          <div style="width: fit-content; cursor: pointer; color: orange" @click="removeCollect" v-if="data.userCollect?.id">
            <el-icon style="position: relative; top: 2px" size="18"><starFilled /></el-icon>取消收藏
          </div>
        </div>
        <div style="display: flex; margin-bottom: 10px">
          <div style="width: 80px"><b>地址：</b></div>
          <div class="line1">{{ data.scenic.address }}</div>
        </div>
        <div style="display: flex; margin-bottom: 10px">
          <div style="width: 80px"><b>开放时间：</b></div>
          <div class="line2">{{ data.scenic.opentime }}</div>
        </div>
        <div style="margin-bottom: 10px; padding: 10px;border-radius: 5px; background-color: #F8F2EB; line-height: 20px; text-align: justify">
          {{ data.scenic.description }}</div>

      </div>
    </div>

    <!-- 门票模块 -->
    <div class="ticket-module">
      <!-- 收费门票 -->
      <div v-if="data.scenic.ticket !== '免费'" class="ticket-card ticket-paid">
        <el-alert
            title="门票信息"
            type="info"
            :description="data.scenic.ticket"
            show-icon
            :closable="false"
        />
        <el-button @click="router.push('/front/ticket?scenicId=' + data.scenic.id)" type="primary" round class="purchase-btn">
          前往购票
          <el-icon class="el-icon--right"><ArrowRight /></el-icon>
        </el-button>
      </div>

      <!-- 免费门票 -->
      <div v-else-if="data.scenic.ticket === '免费'" class="ticket-card ticket-free">
        <el-alert
            title="免费参观"
            type="success"
            description="此景点免费参观，无需预订门票"
            show-icon
            :closable="false"
        />
      </div>
    </div>

    <div class="card" style="padding: 20px; margin-bottom: 50px">
      <div style="font-size: 20px; padding-bottom: 10px; border-bottom: 1px solid #ddd">
        <span @click="changeTab('景点详情')" style="cursor: pointer" :class="{'current-active': data.current === '景点详情' }">景点详情</span>
        <span @click="changeTab('精彩评论')" :class="{'current-active': data.current === '精彩评论' }" style="cursor: pointer; margin-left: 20px">精彩评论</span>
        <span @click="changeTab('位置导航')" :class="{'current-active': data.current === '位置导航' }" style="cursor: pointer; margin-left: 20px">位置导航</span>
      </div>
      <div v-if="data.current === '景点详情'" style="padding: 10px" v-html="data.scenic.content"></div>

      <div v-if="data.current === '精彩评论'" style="min-height: 700px">
        <!-- 发表评论区域 -->
        <div class="comment-input-area">
          <div class="comment-user-info">
            <img :src="data.user?.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" alt="" class="comment-user-avatar">
            <span class="comment-user-name">{{ data.user?.name || '游客' }}</span>
          </div>
          <div class="comment-input-wrapper">
            <el-input
                v-model="data.newComment.content"
                type="textarea"
                :rows="3"
                placeholder="分享您的游玩体验，帮助更多人了解这个景点..."
                maxlength="500"
                show-word-limit
            />
            <div class="comment-input-footer">
              <div class="comment-rating">
                <span class="rating-label">评分：</span>
                <el-rate v-model="data.newComment.score" :colors="['#99A9BF', '#F7BA2A', '#FF9900']" />
              </div>
              <el-button type="primary" @click="submitComment" :loading="data.submitting">
                发表评论
              </el-button>
            </div>
          </div>
        </div>
        <!-- 评论列表 -->
        <div v-if="data.commentList.length === 0" style="padding: 50px; text-align: center; color: #666">暂无评论...</div>
        <div v-if="data.commentList.length > 0" style="padding: 20px; text-align: center">

          <div v-for="item in data.commentList" :key="item.id">
            <div style="display: flex; grid-gap: 10px; margin: 20px 0; border-bottom: 1px solid #ddd; padding-bottom: 10px">
              <img :src="item.userAvatar" alt="" style="display: block; width: 50px; height: 50px; border-radius: 50%">
              <div style="flex: 1; text-align: left">
                <div style="flex: 1; text-align: left">
                  <div style="display: flex; align-items: center;">
                    <span style="margin-right: 10px; font-weight: bold">{{ item.userName }}</span>
                    <el-rate v-model="item.score" disabled allow-half show-score></el-rate>
                  </div>
                  <!-- 如果是当前用户的评论，显示删除按钮 -->
                  <el-button
                      v-if="item.userId === data.user?.id"
                      type="danger"
                      link
                      size="small"
                      @click="deleteComment(item.id)"
                  >
                    <el-icon><Delete /></el-icon>删除
                  </el-button>
                </div>
                <div style="font-size: 13px; color: #666; margin-bottom: 5px">{{ item.time }}</div>
                <div>{{ item.content }}</div>
              </div>
            </div>
          </div>
          <div style="margin-top: 20px" v-if="data.total">
            <el-pagination @current-change="loadComment" layout="total, prev, pager, next" :page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total" />
          </div>
        </div>
      </div>

      <div v-if="data.current === '位置导航'">
        <!-- 无数据时的提示 -->
        <el-empty
            v-if="!data.location"
            description="该景点暂无位置信息"
            :image-size="200"
        >
          <el-button type="primary" @click="loadLocation">重新加载</el-button>
        </el-empty>

        <!-- 景点位置地图卡片 -->
        <el-card shadow="never" style="margin-top: 20px;">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
          <span style="font-size: 16px; font-weight: bold; color: #409eff;">
            <el-icon style="vertical-align: middle; margin-right: 5px;"><Location /></el-icon>
            景点位置地图
          </span>
              <div v-if="data.location">
                <el-tag type="info" size="small" effect="plain">
                  经度: {{ data.location.longitude }}
                </el-tag>
                <el-tag type="info" size="small" effect="plain" style="margin-left: 10px;">
                  纬度: {{ data.location.latitude }}
                </el-tag>
              </div>
              <el-col :span="8" style="text-align: right;">
                <el-button type="primary" link @click="openRouteNavigation">
                  <el-icon><Guide /></el-icon>
                  开始导航
                </el-button>
                <el-button type="primary" link @click="openInMapApp">
                  <el-icon><Share /></el-icon>
                  打开地图APP
                </el-button>
              </el-col>
            </div>
          </template>

          <!-- 地图加载状态 -->
          <div v-if="!data.location" style="text-align: center; padding: 60px 0;">
            <el-skeleton :rows="5" animated />
            <p style="color: #999; margin-top: 20px;">暂无位置信息</p>
          </div>

          <!-- 有坐标时显示地图 -->
          <div v-else>
            <!-- 地图容器 -->
            <div
                :key="'map-' + data.id + '-' + data.current"
                id="detailMapContainer"
                style="width: 100%; height: 400px; border-radius: 8px; border: 1px solid #dcdfe6; background-color: #f5f7fa;"
            ></div>

            <!-- 地图操作提示 -->
            <div style="margin-top: 10px; font-size: 12px; color: #999; display: flex; justify-content: space-between;">
          <span>
            <el-icon><InfoFilled /></el-icon>
            点击地图上的标记可查看详细信息
          </span>
              <span v-if="data.location.description">
            位置描述：{{ data.location.description }}
          </span>
            </div>
          </div>
        </el-card>
      </div>

    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, nextTick, watch } from "vue";
import router from "@/router";
import request from "@/utils/request";
import { ElMessage } from "element-plus";
import { Location, Position, Share, InfoFilled } from '@element-plus/icons-vue';
import amapConfig from '@/config/amap'
import AMapLoader from '@amap/amap-jsapi-loader';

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
    path: '/front/routeNavigation',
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
.current-active {
  color: #C62F2F;
  border-bottom: 2px solid #C62F2F;
  padding-bottom: 10px
}

.ticket-module {
  margin: 16px 0;
  width: 100%;
}

.ticket-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 4px;
  border-radius: 8px;
  background: linear-gradient(to right, #f9f9fc, #ffffff);
  transition: all 0.3s ease;
}

.ticket-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transform: translateY(-1px);
}

.ticket-paid {
  border-left: 4px solid #409EFF;
}

.ticket-free {
  border-left: 4px solid #67C23A;
}

/* 评论输入区域样式 */
.comment-input-area {
  background-color: #f9f9fc;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 30px;
  border: 1px solid #e4e7ed;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.02);
}

.comment-user-info {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.comment-user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  margin-right: 10px;
  object-fit: cover;
  border: 2px solid #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.comment-user-name {
  font-weight: 500;
  color: #303133;
}

.comment-input-wrapper {
  background-color: #ffffff;
  border-radius: 8px;
  padding: 15px;
  border: 1px solid #e4e7ed;
}

.comment-input-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px dashed #e4e7ed;
}

.comment-rating {
  display: flex;
  align-items: center;
}

.rating-label {
  margin-right: 10px;
  color: #606266;
  font-size: 14px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .comment-input-footer {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .comment-rating {
    margin-bottom: 10px;
  }
}
</style>