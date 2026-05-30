<template>
  <div class="my-routes">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>
        <el-icon><MapLocation /></el-icon>
        我的路线
      </h1>
      <p class="sub-title">管理您发布的旅游路线，查看审核状态</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-item">
            <div class="stat-icon" style="background: #ecf5ff">
              <el-icon color="#409eff"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.total }}</div>
              <div class="stat-label">总路线</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-item">
            <div class="stat-icon" style="background: #f0f9eb">
              <el-icon color="#67c23a"><SuccessFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.passed }}</div>
              <div class="stat-label">已通过</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-item">
            <div class="stat-icon" style="background: #fdf6ec">
              <el-icon color="#e6a23c"><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.pending }}</div>
              <div class="stat-label">待审核</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-item">
            <div class="stat-icon" style="background: #fef0f0">
              <el-icon color="#f56c6c"><CircleCloseFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.rejected }}</div>
              <div class="stat-label">未通过</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 筛选栏 -->
    <el-card class="filter-card" shadow="hover">
      <el-row :gutter="20" align="middle">
        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <el-input
              v-model="searchForm.name"
              placeholder="搜索路线名称"
              clearable
              @keyup.enter="loadData"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8" :lg="5">
          <el-select
              v-model="searchForm.mode"
              placeholder="出行方式"
              clearable
              @change="loadData"
          >
            <el-option label="全部方式" value="" />
            <el-option label="🚗 驾车" value="驾车" />
            <el-option label="🚶 步行" value="步行" />
            <el-option label="🚲 骑行" value="骑行" />
            <el-option label="🚌 公交" value="公交" />
          </el-select>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8" :lg="5">
          <el-select
              v-model="searchForm.status"
              placeholder="审核状态"
              clearable
              @change="loadData"
          >
            <el-option label="全部状态" value="" />
            <el-option label="待审核" value="待审核" />
            <el-option label="已通过" value="通过" />
            <el-option label="已拒绝" value="拒绝" />
            <el-option label="已下架" value="已下架" />
          </el-select>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8" :lg="8" style="text-align: right">
          <el-button type="primary" @click="loadData">
            <el-icon><Search /></el-icon> 查询
          </el-button>
          <el-button @click="resetSearch">
            <el-icon><Refresh /></el-icon> 重置
          </el-button>
          <el-button type="success" @click="goToPublish">
            <el-icon><Plus /></el-icon> 发布新路线
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 路线列表 - 网格视图 -->
    <div class="route-grid" v-loading="loading">
      <el-row :gutter="20">
        <el-col
            v-for="route in data.list"
            :key="route.id"
            :xs="24"
            :sm="12"
            :md="8"
            :lg="6"
        >
          <el-card class="route-card" :body-style="{ padding: '0px' }" shadow="hover">
            <!-- 路线封面 -->
            <div class="route-cover">
              <el-image
                  :src="route.cover || defaultCover"
                  fit="cover"
                  @click="goToDetail(route.id)"
              >
                <template #error>
                  <div class="image-placeholder">📸 暂无封面</div>
                </template>
              </el-image>

              <!-- 状态标签 -->
              <div class="route-status">
                <el-tag :type="getStatusType(route.status)" size="small" effect="dark">
                  {{ route.status }}
                </el-tag>
                <el-tag v-if="route.recommend === '是'" type="danger" size="small" effect="dark">
                  官方推荐
                </el-tag>
              </div>

              <!-- 出行方式图标 -->
              <div class="route-mode-icon">
                <el-tag :type="getModeType(route.mode)" size="small" effect="light">
                  {{ route.mode }}
                </el-tag>
              </div>
            </div>

            <!-- 路线信息 -->
            <div class="route-info" @click="goToDetail(route.id)">
              <h3 class="route-name">{{ route.name }}</h3>
              <p class="route-desc">{{ route.description || '暂无描述' }}</p>

              <div class="route-meta">
                <span><el-icon><Timer /></el-icon> {{ route.hours }}小时</span>
                <span><el-icon><MapLocation /></el-icon> {{ formatDistance(route.distance) }}</span>
                <span><el-icon><View /></el-icon> {{ route.visitCount || 0 }}</span>
              </div>

              <div class="route-time">
                <el-icon><Calendar /></el-icon>
                {{ formatDate(route.createdTime) }}
              </div>
            </div>

            <!-- 操作按钮 -->
            <div class="route-actions">
              <el-button-group>
                <el-button size="small" type="primary" @click="editRoute(route)">
                  <el-icon><Edit /></el-icon> 编辑
                </el-button>
                <el-button size="small" type="danger" @click="deleteRoute(route.id)">
                  <el-icon><Delete /></el-icon> 删除
                </el-button>
              </el-button-group>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 空状态 -->
    <el-empty
        v-if="!loading && data.list.length === 0"
        description="暂无路线数据"
        :image-size="200"
    >
      <el-button type="primary" @click="goToPublish">立即发布路线</el-button>
    </el-empty>

    <!-- 分页 -->
    <div class="pagination" v-if="data.total > data.pageSize">
      <el-pagination
          background
          layout="total, prev, pager, next, sizes"
          :total="data.total"
          :page-size="data.pageSize"
          :page-sizes="[12, 24, 36, 48]"
          v-model:current-page="data.pageNum"
          @current-change="loadData"
          @size-change="handleSizeChange"
      />
    </div>

    <!-- 编辑弹窗 -->
    <el-dialog
        v-model="editDialog.visible"
        :title="'编辑路线 - ' + editDialog.form.name"
        width="800px"
        destroy-on-close
    >
      <el-form
          ref="editFormRef"
          :model="editDialog.form"
          :rules="rules"
          label-width="100px"
      >
        <el-form-item label="路线名称" prop="name">
          <el-input v-model="editDialog.form.name" />
        </el-form-item>

        <el-form-item label="出行方式" prop="mode">
          <el-radio-group v-model="editDialog.form.mode">
            <el-radio-button value="驾车">🚗 驾车</el-radio-button>
            <el-radio-button value="步行">🚶 步行</el-radio-button>
            <el-radio-button value="骑行">🚲 骑行</el-radio-button>
            <el-radio-button value="公交">🚌 公交</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="路线描述" prop="description">
          <el-input
              v-model="editDialog.form.description"
              type="textarea"
              :rows="3"
              maxlength="500"
              show-word-limit
          />
        </el-form-item>

        <el-divider>行程安排</el-divider>

        <!-- 景点列表 -->
        <div class="scenic-list">
          <el-timeline>
            <el-timeline-item
                v-for="(item, index) in editDialog.form.scenicList"
                :key="index"
                :color="index === 0 ? '#C62F2F' : '#409EFF'"
            >
              <div class="timeline-content">
                <div class="scenic-order">第 {{ index + 1 }} 站</div>
                <div class="scenic-name">{{ item.scenicName }}</div>
                <div class="scenic-controls">
                  <el-input-number
                      v-model="item.stay"
                      :min="10"
                      :max="480"
                      size="small"
                      placeholder="停留(分钟)"
                  />
                  <el-input-number
                      v-if="index > 0"
                      v-model="item.arrive"
                      :min="1"
                      :max="480"
                      size="small"
                      placeholder="到达(分钟)"
                  />
                  <el-button
                      type="danger"
                      :icon="Delete"
                      size="small"
                      circle
                      @click="removeScenic(index)"
                  />
                </div>
              </div>
            </el-timeline-item>
          </el-timeline>
        </div>

        <!-- 添加景点按钮 -->
        <div class="add-scenic">
          <el-button type="primary" plain @click="showScenicSelector">
            <el-icon><Plus /></el-icon> 添加景点
          </el-button>
        </div>
      </el-form>

      <template #footer>
        <el-button @click="editDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="saveEdit" :loading="editDialog.submitting">
          保存修改
        </el-button>
      </template>
    </el-dialog>

    <!-- 景点选择弹窗 -->
    <el-dialog v-model="scenicDialog.visible" title="选择景点" width="600px">
      <el-input
          v-model="scenicDialog.keyword"
          placeholder="搜索景点名称"
          :prefix-icon="Search"
          clearable
          @keyup.enter="searchScenics"
      />

      <el-table
          :data="scenicDialog.list"
          style="margin-top: 15px"
          @row-click="addScenic"
      >
        <el-table-column prop="name" label="景点名称" min-width="150" />
        <el-table-column prop="address" label="地址" show-overflow-tooltip />
        <el-table-column label="操作" width="80">
          <template #default="{ row }">
            <el-button type="primary" link @click="addScenic(row)">选择</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
          v-if="scenicDialog.total > scenicDialog.pageSize"
          small
          background
          layout="prev, pager, next"
          :total="scenicDialog.total"
          :page-size="scenicDialog.pageSize"
          v-model:current-page="scenicDialog.pageNum"
          @current-change="searchScenics"
          style="margin-top: 15px; text-align: center"
      />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  MapLocation, Document, SuccessFilled, Clock, CircleCloseFilled,
  Search, Refresh, Plus, Edit, Delete, Timer, View,
  Calendar
} from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const user = JSON.parse(localStorage.getItem('system-user') || '{}')

// 数据
const data = reactive({
  list: [],
  pageNum: 1,
  pageSize: 12,
  total: 0
})

const loading = ref(false)
const searchForm = reactive({
  name: '',
  mode: '',
  status: ''
})

const defaultCover = 'https://via.placeholder.com/300x200?text=Route+Cover'

// 统计信息
const statistics = computed(() => {
  const stats = {
    total: data.list.length,
    passed: 0,
    pending: 0,
    rejected: 0
  }

  data.list.forEach(route => {
    if (route.status === '通过') stats.passed++
    else if (route.status === '待审核') stats.pending++
    else if (route.status === '拒绝') stats.rejected++
  })

  return stats
})

// 编辑弹窗
const editDialog = reactive({
  visible: false,
  submitting: false,
  form: {
    id: null,
    name: '',
    mode: '驾车',
    description: '',
    scenicList: []
  }
})

const editFormRef = ref()

// 景点选择弹窗
const scenicDialog = reactive({
  visible: false,
  keyword: '',
  list: [],
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// 表单验证规则
const rules = {
  name: [
    { required: true, message: '请输入路线名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  mode: [
    { required: true, message: '请选择出行方式', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请输入路线描述', trigger: 'blur' }
  ]
}

// 加载数据
const loadData = () => {
  if (!user.id) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  loading.value = true

  request.get('/route/selectByUser', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      userId: user.id,
      name: searchForm.name,
      mode: searchForm.mode,
      status: searchForm.status
    }
  }).then(res => {
    if (res.code === '200') {
      data.list = res.data?.list || []
      data.total = res.data?.total || 0
    }
  }).finally(() => {
    loading.value = false
  })
}

// 重置搜索
const resetSearch = () => {
  searchForm.name = ''
  searchForm.mode = ''
  searchForm.status = ''
  data.pageNum = 1
  loadData()
}

// 分页大小改变
const handleSizeChange = (size) => {
  data.pageSize = size
  loadData()
}

// 获取状态标签类型
const getStatusType = (status) => {
  const types = {
    '待审核': 'warning',
    '通过': 'success',
    '拒绝': 'danger',
    '已下架': 'info'
  }
  return types[status] || 'primary'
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

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return dateStr.substring(0, 10) // 只显示年月日
}

// 跳转到详情
const goToDetail = (id) => {
  router.push(`/front/routeDetail?id=${id}`)
}

// 跳转到发布页
const goToPublish = () => {
  router.push('/front/routePublish')
}

// 编辑路线
const editRoute = (route) => {
  // 加载完整路线数据
  request.get(`/route/selectById/${route.id}`).then(res => {
    if (res.code === '200') {
      editDialog.form = {
        id: res.data.route.id,
        name: res.data.route.name,
        mode: res.data.route.mode,
        description: res.data.route.description,
        scenicList: res.data.scenicList || []
      }
      editDialog.visible = true
    }
  })
}

// 保存编辑
const saveEdit = () => {
  editFormRef.value.validate(valid => {
    if (!valid) return

    editDialog.submitting = true

    const submitData = {
      id: editDialog.form.id,
      name: editDialog.form.name,
      mode: editDialog.form.mode,
      description: editDialog.form.description,
      userId: user.id,
      scenicList: editDialog.form.scenicList.map((item, index) => ({
        scenicId: item.scenicId,
        order: index,
        stay: item.stay || 30,
        arrive: index > 0 ? (item.arrive || 30) : null
      }))
    }

    request.put('/route/update', submitData).then(res => {
      if (res.code === '200') {
        ElMessage.success('更新成功')
        editDialog.visible = false
        loadData()
      } else {
        ElMessage.error(res.msg)
      }
    }).finally(() => {
      editDialog.submitting = false
    })
  })
}

// 删除路线
const deleteRoute = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，确定删除吗？', '警告', {
    type: 'warning'
  }).then(() => {
    request.delete(`/route/delete/${id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        loadData()
      }
    })
  }).catch(() => {})
}

// 显示景点选择器
const showScenicSelector = () => {
  scenicDialog.visible = true
  scenicDialog.keyword = ''
  searchScenics()
}

// 搜索景点
const searchScenics = () => {
  request.get('/scenic/selectPage', {
    params: {
      pageNum: scenicDialog.pageNum,
      pageSize: scenicDialog.pageSize,
      name: scenicDialog.keyword
    }
  }).then(res => {
    if (res.code === '200') {
      scenicDialog.list = res.data?.list || []
      scenicDialog.total = res.data?.total || 0
    }
  })
}

// 添加景点到编辑表单
const addScenic = (scenic) => {
  // 检查是否已存在
  if (editDialog.form.scenicList.some(item => item.scenicId === scenic.id)) {
    ElMessage.warning('该景点已添加')
    return
  }

  editDialog.form.scenicList.push({
    scenicId: scenic.id,
    scenicName: scenic.name,
    stay: 30,
    arrive: editDialog.form.scenicList.length > 0 ? 30 : null,
    latitude: scenic.latitude,
    longitude: scenic.longitude
  })

  scenicDialog.visible = false
}

// 移除景点
const removeScenic = (index) => {
  editDialog.form.scenicList.splice(index, 1)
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
.my-routes {
  max-width: 1400px;
  margin: 0 auto;
  padding: 30px 20px;
  background: #f5f7fa;
  min-height: 100vh;
}

/* 页面标题 */
.page-header {
  margin-bottom: 30px;
}

.page-header h1 {
  font-size: 32px;
  margin: 0 0 10px;
  display: flex;
  align-items: center;
  gap: 10px;
  color: #303133;
}

.sub-title {
  color: #909399;
  font-size: 14px;
  margin: 0;
}

/* 统计卡片 */
.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 8px;
  border: none;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 10px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

/* 筛选卡片 */
.filter-card {
  margin-bottom: 30px;
  border-radius: 8px;
  border: none;
}

/* 路线网格 */
.route-grid {
  margin-bottom: 30px;
}

.route-card {
  margin-bottom: 20px;
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s;
  border: none;
}

.route-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 24px rgba(0,0,0,0.1);
}

.route-cover {
  height: 160px;
  position: relative;
  cursor: pointer;
  overflow: hidden;
}

.route-cover .el-image {
  width: 100%;
  height: 100%;
  transition: transform 0.3s;
}

.route-cover:hover .el-image {
  transform: scale(1.05);
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  color: #909399;
  font-size: 14px;
}

.route-status {
  position: absolute;
  top: 10px;
  left: 10px;
  display: flex;
  gap: 5px;
}

.route-mode-icon {
  position: absolute;
  top: 10px;
  right: 10px;
}

.route-info {
  padding: 15px;
  cursor: pointer;
}

.route-name {
  margin: 0 0 8px;
  font-size: 16px;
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
  margin-bottom: 8px;
  font-size: 12px;
  color: #999;
}

.route-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.route-time {
  font-size: 12px;
  color: #999;
  display: flex;
  align-items: center;
  gap: 4px;
}

.route-actions {
  padding: 10px 15px 15px;
  border-top: 1px solid #f0f0f0;
}

.route-actions .el-button-group {
  width: 100%;
  display: flex;
}

.route-actions .el-button {
  flex: 1;
}

/* 编辑弹窗样式 */
.scenic-list {
  max-height: 400px;
  overflow-y: auto;
  padding: 0 10px;
}

.timeline-content {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
  padding: 5px 0;
}

.scenic-order {
  min-width: 70px;
  font-size: 13px;
  color: #409eff;
  font-weight: 500;
}

.scenic-name {
  flex: 1;
  font-weight: 500;
  color: #303133;
}

.scenic-controls {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.scenic-controls .el-input-number {
  width: 120px;
}

.add-scenic {
  text-align: center;
  margin-top: 20px;
}

/* 分页 */
.pagination {
  text-align: center;
  margin-top: 30px;
}

/* 响应式 */
@media (max-width: 768px) {
  .my-routes {
    padding: 20px 10px;
  }

  .page-header h1 {
    font-size: 24px;
  }

  .stat-cards .el-col {
    margin-bottom: 10px;
  }

  .route-cover {
    height: 140px;
  }

  .scenic-controls .el-input-number {
    width: 100px;
  }
}
</style>