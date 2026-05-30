<template>
  <div class="checkin-publish">
    <el-card class="publish-card">
      <template #header>
        <div class="card-header">
          <h2>
            <el-icon><Camera /></el-icon>
            景点打卡
          </h2>
          <el-button @click="router.back()">返回</el-button>
        </div>
      </template>

      <el-steps :active="step" finish-status="success" simple>
        <el-step title="选择景点" icon="MapLocation" />
        <el-step title="拍照上传" icon="Camera" />
        <el-step title="填写内容" icon="Edit" />
        <el-step title="完成发布" icon="Check" />
      </el-steps>

      <!-- 步骤1：选择景点 -->
      <div v-if="step === 1" class="step-content">
        <h3>请选择您要打卡的景点</h3>

        <!-- 当前位置检测 -->
        <el-card class="location-card" shadow="hover">
          <div class="location-header">
            <el-icon><Location /></el-icon>
            <span>当前位置检测</span>
          </div>

          <div class="location-status">
            <el-alert
                v-if="locationStatus === 'loading'"
                type="info"
                :closable="false"
                show-icon
            >
              正在获取您的位置...
            </el-alert>

            <el-alert
                v-else-if="locationStatus === 'error'"
                type="error"
                :closable="false"
                show-icon
            >
              位置获取失败，请确保已开启定位权限
            </el-alert>

            <div v-else-if="currentLocation" class="location-info">
              <p><strong>当前位置：</strong>{{ currentLocation.address }}</p>
              <p><strong>坐标：</strong>{{ currentLocation.lng }}, {{ currentLocation.lat }}</p>
            </div>
          </div>

          <div class="location-actions">
            <el-button type="primary" @click="getCurrentLocation" :loading="locating">
              <el-icon><Aim /></el-icon> 重新定位
            </el-button>
          </div>
        </el-card>

        <!-- 附近景点列表 -->
        <el-card class="scenic-list-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>附近景点</span>
              <el-input
                  v-model="searchKeyword"
                  placeholder="搜索景点"
                  :prefix-icon="Search"
                  size="small"
                  style="width: 200px"
                  @keyup.enter="searchScenics"
              />
            </div>
          </template>

          <el-table
              :data="nearbyScenics"
              highlight-current-row
              @row-click="selectScenic"
          >
            <el-table-column prop="name" label="景点名称" min-width="180" />
            <el-table-column prop="address" label="地址" show-overflow-tooltip />
            <el-table-column label="距离" width="100">
              <template #default="{ row }">
                <span v-if="row.distance">
                  {{ row.distance < 1 ? (row.distance * 1000).toFixed(0) + 'm' : row.distance.toFixed(1) + 'km' }}
                </span>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="{ row }">
                <el-button
                    type="primary"
                    link
                    @click.stop="selectScenic(row)"
                >
                  选择
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </div>

      <!-- 步骤2：拍照上传 -->
      <div v-if="step === 2" class="step-content">
        <h3>请上传打卡照片</h3>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-card class="upload-card" shadow="hover">
              <template #header>
                <div class="card-header">拍照上传</div>
              </template>

              <el-upload
                  class="upload-area"
                  drag
                  :action="uploadUrl"
                  :headers="uploadHeaders"
                  :on-success="handleUploadSuccess"
                  :on-error="handleUploadError"
                  :before-upload="beforeUpload"
                  multiple
                  limit="9"
              >
                <el-icon class="el-icon--upload"><upload-filled /></el-icon>
                <div class="el-upload__text">
                  拖拽照片到此处或 <em>点击上传</em>
                </div>
                <template #tip>
                  <div class="el-upload__tip">
                    最多上传9张照片，每张不超过5MB
                  </div>
                </template>
              </el-upload>
            </el-card>
          </el-col>

          <el-col :span="12">
            <el-card class="preview-card" shadow="hover">
              <template #header>
                <div class="card-header">已上传照片</div>
              </template>

              <div class="image-preview">
                <div
                    v-for="(img, index) in uploadedImages"
                    :key="index"
                    class="preview-item"
                >
                  <el-image :src="img" fit="cover" />
                  <div class="preview-actions">
                    <el-button
                        type="danger"
                        :icon="Delete"
                        size="small"
                        circle
                        @click="removeImage(index)"
                    />
                  </div>
                </div>
                <div v-if="uploadedImages.length === 0" class="no-image">
                  暂无上传照片
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 步骤3：填写内容 -->
      <div v-if="step === 3" class="step-content">
        <h3>分享您的打卡感受</h3>

        <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            label-width="80px"
        >
          <el-form-item label="景点名称">
            <el-input v-model="selectedScenic.name" disabled />
          </el-form-item>

          <el-form-item label="打卡内容" prop="content">
            <el-input
                v-model="form.content"
                type="textarea"
                :rows="5"
                placeholder="分享您的打卡感受..."
                maxlength="500"
                show-word-limit
            />
          </el-form-item>

          <el-form-item label="打卡时间">
            <el-input :value="currentTime" disabled />
          </el-form-item>
        </el-form>
      </div>

      <!-- 步骤4：完成发布 -->
      <div v-if="step === 4" class="step-content">
        <el-result
            icon="success"
            title="打卡成功"
            sub-title="您的打卡记录已发布"
        >
          <template #extra>
            <el-button type="primary" @click="goToMyCheckins">查看我的打卡</el-button>
            <el-button @click="resetAndPublish">继续打卡</el-button>
          </template>
        </el-result>
      </div>

      <!-- 步骤按钮 -->
      <div class="step-actions">
        <el-button v-if="step > 1 && step < 4" @click="step--">上一步</el-button>
        <el-button v-if="step < 3" type="primary" @click="nextStep">下一步</el-button>
        <el-button v-if="step === 3" type="primary" @click="submitCheckIn" :loading="submitting">
          发布打卡
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Camera, MapLocation, Edit, Check, Location,
  Aim, Search, UploadFilled, Delete
} from '@element-plus/icons-vue'
import request from '@/utils/request'
import { calculateDistance } from '@/utils/geo'

const router = useRouter()
const user = JSON.parse(localStorage.getItem('system-user') || '{}')

// 步骤
const step = ref(1)

// 位置相关
const locating = ref(false)
const locationStatus = ref('')
const currentLocation = ref(null)
const nearbyScenics = ref([])
const searchKeyword = ref('')

// 选中的景点
const selectedScenic = ref(null)

// 上传相关
const uploadedImages = ref([])
const uploadUrl = import.meta.env.VITE_API_URL + '/file/upload'
const uploadHeaders = {
  Authorization: localStorage.getItem('token') || ''
}

// 表单
const form = reactive({
  content: ''
})

const formRef = ref()
const submitting = ref(false)

// 当前时间
const currentTime = computed(() => {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')} ${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`
})

// 表单验证规则
const rules = {
  content: [
    { required: true, message: '请输入打卡内容', trigger: 'blur' },
    { max: 500, message: '不能超过500字', trigger: 'blur' }
  ]
}

// 获取当前位置
const getCurrentLocation = () => {
  locating.value = true
  locationStatus.value = 'loading'

  if (!navigator.geolocation) {
    locationStatus.value = 'error'
    ElMessage.error('您的浏览器不支持地理定位')
    locating.value = false
    return
  }

  navigator.geolocation.getCurrentPosition(
      async (position) => {
        const { longitude, latitude } = position.coords

        try {
          // 调用高德地图逆地理编码获取地址
          const res = await request.get('/amap/regeo', {
            params: { location: `${longitude},${latitude}` }
          })

          currentLocation.value = {
            lng: longitude,
            lat: latitude,
            address: res.data?.formattedAddress || '未知地址'
          }

          locationStatus.value = 'success'

          // 搜索附近景点
          searchNearbyScenics(longitude, latitude)
        } catch (error) {
          console.error('获取地址失败:', error)
          currentLocation.value = {
            lng: longitude,
            lat: latitude,
            address: '地址解析失败'
          }
          locationStatus.value = 'success'
        }

        locating.value = false
      },
      (error) => {
        console.error('定位失败:', error)
        locationStatus.value = 'error'
        locating.value = false
        ElMessage.error('定位失败，请检查权限设置')
      }
  )
}

// 搜索附近景点
const searchNearbyScenics = async (lng, lat) => {
  try {
    // 获取所有景点
    const res = await request.get('/scenic/selectAll')

    if (res.code === '200') {
      const scenics = res.data || []

      // 计算距离并排序
      nearbyScenics.value = scenics
          .map(scenic => {
            if (scenic.longitude && scenic.latitude) {
              const distance = calculateDistance(
                  lat, lng,
                  scenic.latitude, scenic.longitude
              )
              return { ...scenic, distance }
            }
            return { ...scenic, distance: null }
          })
          .filter(s => s.distance !== null && s.distance < 10) // 只显示10公里内的景点
          .sort((a, b) => a.distance - b.distance)
    }
  } catch (error) {
    console.error('获取景点列表失败:', error)
  }
}

// 搜索景点
const searchScenics = () => {
  if (!searchKeyword.value) {
    if (currentLocation.value) {
      searchNearbyScenics(currentLocation.value.lng, currentLocation.value.lat)
    }
    return
  }

  request.get('/scenic/selectPage', {
    params: {
      pageNum: 1,
      pageSize: 50,
      name: searchKeyword.value
    }
  }).then(res => {
    if (res.code === '200') {
      const scenics = res.data?.list || []

      // 如果有当前位置，计算距离
      if (currentLocation.value) {
        nearbyScenics.value = scenics
            .map(scenic => {
              if (scenic.longitude && scenic.latitude) {
                const distance = calculateDistance(
                    currentLocation.value.lat,
                    currentLocation.value.lng,
                    scenic.latitude,
                    scenic.longitude
                )
                return { ...scenic, distance }
              }
              return { ...scenic, distance: null }
            })
            .sort((a, b) => (a.distance || Infinity) - (b.distance || Infinity))
      } else {
        nearbyScenics.value = scenics
      }
    }
  })
}

// 选择景点
const selectScenic = (scenic) => {
  selectedScenic.value = scenic
  ElMessage.success(`已选择：${scenic.name}`)
  step.value = 2
}

// 下一步
const nextStep = () => {
  if (step.value === 1 && !selectedScenic.value) {
    ElMessage.warning('请先选择景点')
    return
  }
  if (step.value === 2 && uploadedImages.value.length === 0) {
    ElMessage.warning('请至少上传一张照片')
    return
  }
  step.value++
}

// 上传前验证
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片不能超过5MB')
    return false
  }
  return true
}

// 上传成功
const handleUploadSuccess = (response, file) => {
  if (response.code === '200') {
    uploadedImages.value.push(response.data)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.msg || '上传失败')
  }
}

// 上传失败
const handleUploadError = () => {
  ElMessage.error('上传失败，请重试')
}

// 移除图片
const removeImage = (index) => {
  uploadedImages.value.splice(index, 1)
}

// 提交打卡
const submitCheckIn = () => {
  formRef.value.validate(valid => {
    if (!valid) return

    submitting.value = true

    const submitData = {
      userId: user.id,
      userName: user.username,
      userAvatar: user.avatar,
      scenicId: selectedScenic.value.id,
      scenicName: selectedScenic.value.name,
      img: uploadedImages.value.join(','),
      content: form.content,
      time: currentTime.value
    }

    request.post('/checkIn/add', submitData).then(res => {
      if (res.code === '200') {
        step.value = 4
        ElMessage.success('打卡成功')
      } else {
        ElMessage.error(res.msg)
      }
    }).finally(() => {
      submitting.value = false
    })
  })
}

// 查看我的打卡
const goToMyCheckins = () => {
  router.push('/front/myCheckins')
}

// 重置并继续打卡
const resetAndPublish = () => {
  step.value = 1
  selectedScenic.value = null
  uploadedImages.value = []
  form.content = ''
  if (currentLocation.value) {
    searchNearbyScenics(currentLocation.value.lng, currentLocation.value.lat)
  }
}

// 组件挂载
onMounted(() => {
  if (!user.id) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  getCurrentLocation()
})
</script>

<style scoped>
.checkin-publish {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.publish-card {
  border-radius: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.step-content {
  margin: 40px 0;
  min-height: 400px;
}

.step-content h3 {
  margin: 0 0 20px;
  font-size: 18px;
  color: #303133;
}

.location-card,
.scenic-list-card,
.upload-card,
.preview-card {
  margin-bottom: 20px;
}

.location-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 15px;
  font-weight: 600;
}

.location-info {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.location-info p {
  margin: 5px 0;
}

.location-actions {
  margin-top: 15px;
  text-align: center;
}

.upload-area {
  min-height: 200px;
}

.image-preview {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  min-height: 150px;
}

.preview-item {
  position: relative;
  aspect-ratio: 1;
  border-radius: 4px;
  overflow: hidden;
}

.preview-item .el-image {
  width: 100%;
  height: 100%;
}

.preview-actions {
  position: absolute;
  top: 5px;
  right: 5px;
  opacity: 0;
  transition: opacity 0.3s;
}

.preview-item:hover .preview-actions {
  opacity: 1;
}

.no-image {
  grid-column: 1 / -1;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 150px;
  background: #f5f7fa;
  color: #999;
  border-radius: 4px;
}

.step-actions {
  text-align: center;
  margin-top: 30px;
}

.step-actions .el-button {
  min-width: 120px;
}
</style>