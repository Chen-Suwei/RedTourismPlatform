<template>
  <div class="my-checkins">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>
        <el-icon><Camera /></el-icon>
        我的打卡记录
      </h1>
      <p class="sub-title">记录您的红色足迹</p>
      <el-button type="primary" @click="goToPublish">
        <el-icon><Plus /></el-icon> 立即打卡
      </el-button>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="10" class="stat-cards">
      <el-col :xs="8" :sm="8">
        <el-card class="stat-card" shadow="hover" :body-style="{ padding: '12px 8px' }">
          <div class="stat-item">
            <div class="stat-icon" style="background: #ecf5ff">
              <el-icon color="#409eff"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.total }}</div>
              <div class="stat-label">总打卡数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="8" :sm="8">
        <el-card class="stat-card" shadow="hover" :body-style="{ padding: '12px 8px' }">
          <div class="stat-item">
            <div class="stat-icon" style="background: #f0f9eb">
              <el-icon color="#67c23a"><MapLocation /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.scenicCount }}</div>
              <div class="stat-label">打卡景点数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="8" :sm="8">
        <el-card class="stat-card" shadow="hover" :body-style="{ padding: '12px 8px' }">
          <div class="stat-item">
            <div class="stat-icon" style="background: #fdf6ec">
              <el-icon color="#e6a23c"><Picture /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.photoCount }}</div>
              <div class="stat-label">上传照片数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 时间轴视图 -->
    <el-timeline class="checkin-timeline">
      <el-timeline-item
          v-for="(group, date) in groupedCheckins"
          :key="date"
          :timestamp="date"
          placement="top"
      >
        <el-card v-for="item in group" :key="item.id" class="checkin-card" shadow="hover">
          <div class="checkin-content">
            <!-- 左侧：照片墙 -->
            <div class="checkin-images">
              <el-image
                  v-for="(img, index) in item.imgList"
                  :key="index"
                  :src="img"
                  :preview-src-list="item.imgList"
                  fit="cover"
                  class="checkin-image"
              />
            </div>

            <!-- 右侧：信息 -->
            <div class="checkin-info">
              <div class="info-header">
                <h3>{{ item.scenicName }}</h3>
                <span class="checkin-time">{{ item.time }}</span>
              </div>

              <p class="checkin-content-text">{{ item.content }}</p>

              <div class="info-footer">
                <el-button-group>
                  <el-button type="primary" link @click="viewScenic(item.scenicId)">
                    查看景点
                  </el-button>
                  <el-button type="danger" link @click="deleteCheckin(item.id)">
                    删除记录
                  </el-button>
                </el-button-group>
              </div>
            </div>
          </div>
        </el-card>
      </el-timeline-item>
    </el-timeline>

    <!-- 空状态 -->
    <el-empty
        v-if="!loading && data.list.length === 0"
        description="暂无打卡记录"
        :image-size="200"
    >
      <el-button type="primary" @click="goToPublish">立即打卡</el-button>
    </el-empty>

    <!-- 分页 -->
    <div class="pagination" v-if="data.total > data.pageSize">
      <el-pagination
          background
          layout="total, prev, pager, next"
          :total="data.total"
          :page-size="data.pageSize"
          v-model:current-page="data.pageNum"
          @current-change="loadData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Camera, Plus, Document, MapLocation, Picture } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const user = JSON.parse(localStorage.getItem('system-user') || '{}')

const data = reactive({
  list: [],
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const loading = ref(false)

// 统计信息
const statistics = computed(() => {
  const scenicSet = new Set()
  let photoCount = 0

  data.list.forEach(item => {
    if (item.scenicId) scenicSet.add(item.scenicId)
    if (item.img) photoCount += item.img.split(',').length
  })

  return {
    total: data.list.length,
    scenicCount: scenicSet.size,
    photoCount
  }
})

// 按日期分组
const groupedCheckins = computed(() => {
  const groups = {}

  data.list.forEach(item => {
    // 格式化 img 字段为数组
    item.imgList = item.img ? item.img.split(',').filter(Boolean) : []

    const date = item.time ? item.time.substring(0, 10) : '未知日期'
    if (!groups[date]) {
      groups[date] = []
    }
    groups[date].push(item)
  })

  // 按时间倒序排序
  return Object.keys(groups)
      .sort((a, b) => b.localeCompare(a))
      .reduce((acc, key) => {
        acc[key] = groups[key].sort((a, b) => b.time.localeCompare(a.time))
        return acc
      }, {})
})

// 加载数据
const loadData = () => {
  if (!user.id) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  loading.value = true

  const params = {
    pageNum: data.pageNum,
    pageSize: data.pageSize,
    userId: user.id
  }

  request.get('/checkIn/selectPage', { params }).then(res => {
    if (res.code === '200') {
      data.list = res.data?.list || []
      data.total = res.data?.total || 0
    }
  }).finally(() => {
    loading.value = false
  })
}

// 查看景点
const viewScenic = (scenicId) => {
  router.push(`/h5/scenicDetail?id=${scenicId}`)
}

// 删除打卡记录
const deleteCheckin = (id) => {
  ElMessageBox.confirm('确定删除这条打卡记录吗？', '提示', {
    type: 'warning'
  }).then(() => {
    request.delete(`/checkIn/delete/${id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        loadData()
      }
    })
  }).catch(() => {})
}

// 去打卡
const goToPublish = () => {
  router.push('/h5/checkInPublish')
}

// 组件挂载
onMounted(() => {
  if (!user.id) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  loadData()
})
</script>

<style scoped>
.my-checkins {
  padding: 12px;
  padding-bottom: 24px;
  background: #f8f9fc;
  min-height: 100vh;
}

.page-header {
  margin-bottom: 16px;
}

.page-header h1 {
  margin: 0;
  font-size: 22px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #1e293b;
}

.page-header .el-button {
  margin-top: 8px;
}

.sub-title {
  margin: 4px 0 10px;
  font-size: 13px;
  color: #909399;
}

.stat-cards {
  margin-bottom: 16px;
}

.stat-card {
  border-radius: 12px;
  border: none;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.stat-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.stat-info .stat-value {
  font-size: 18px;
  font-weight: 700;
  color: #1e293b;
}
.stat-info .stat-label {
  font-size: 11px;
  color: #94a3b8;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.checkin-timeline {
  margin: 30px 0;
}

.checkin-card {
  margin-bottom: 20px;
  border-radius: 8px;
}

.checkin-content {
  display: flex;
  gap: 20px;
}

.checkin-images {
  flex-shrink: 0;
  width: 200px;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 5px;
}

.checkin-image {
  width: 100%;
  aspect-ratio: 1;
  border-radius: 4px;
  cursor: pointer;
  object-fit: cover;
}

.checkin-info {
  flex: 1;
}

.info-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.info-header h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}

.checkin-time {
  font-size: 13px;
  color: #909399;
}

.checkin-content-text {
  margin: 0 0 15px;
  font-size: 14px;
  line-height: 1.6;
  color: #666;
}

.info-footer {
  text-align: right;
}

.pagination {
  text-align: center;
  margin-top: 30px;
}

@media (max-width: 768px) {
  .checkin-content {
    flex-direction: column;
  }

  .checkin-images {
    width: 100%;
  }
}
</style>