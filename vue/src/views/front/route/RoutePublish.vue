<template>
  <div class="route-publish">
    <el-card class="publish-card">
      <template #header>
        <div class="card-header">
          <h2>发布新路线</h2>
          <el-button @click="router.back()">取消</el-button>
        </div>
      </template>

      <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="100px"
          style="max-width: 800px; margin: 0 auto"
      >
        <!-- 基本信息 -->
        <el-divider content-position="left">基本信息</el-divider>

        <el-form-item label="路线名称" prop="name">
          <el-input v-model="form.name" placeholder="例如：红色之旅一日游" />
        </el-form-item>

        <el-form-item label="封面图片">
          <el-upload :action="uploadUrl" list-type="picture" :show-file-list="false"
                     :on-success="handleCoverSuccess" :before-upload="beforeCoverUpload" :headers="{ Authorization: `Bearer ${token}` }">
            <img v-if="form.cover" :src="form.cover" class="cover-image" alt="封面图" style="height: 100px">
            <el-icon v-else class="cover-uploader-icon">
              <Plus />
            </el-icon>
            <template #tip>
              <div>建议尺寸：1200×630px，支持 JPG、PNG 格式，大小不超过 10MB</div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item label="出行方式" prop="mode">
          <el-radio-group v-model="form.mode">
            <el-radio-button value="驾车">🚗 驾车</el-radio-button>
            <el-radio-button value="步行">🚶 步行</el-radio-button>
            <el-radio-button value="骑行">🚲 骑行</el-radio-button>
            <el-radio-button value="公交">🚌 公交</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="路线描述" prop="description">
          <el-input
              v-model="form.description"
              type="textarea"
              :rows="10"
              placeholder="请描述路线的特色和亮点..."
              maxlength="500"
              show-word-limit
          />
        </el-form-item>

        <!-- 景点选择 -->
        <el-divider content-position="left">选择景点</el-divider>

        <el-form-item label="添加景点" prop="scenicList">
          <div class="scenic-selector">
            <el-select
                v-model="selectedScenic"
                filterable
                remote
                reserve-keyword
                placeholder="搜索并选择景点"
                :remote-method="searchScenic"
                :loading="scenicLoading"
                style="width: 100%"
                @change="addScenic"
            >
              <el-option
                  v-for="item in scenicOptions"
                  :key="item.id"
                  :label="item.name"
                  :value="item"
              >
                <span>{{ item.name }}</span>
                <span style="float: right; color: #999; font-size: 12px">{{ item.address }}</span>
              </el-option>
            </el-select>
          </div>
        </el-form-item>

        <!-- 已选景点列表 -->
        <div class="selected-scenics" v-if="form.scenicList.length">
          <el-timeline>
            <el-timeline-item
                v-for="(item, index) in form.scenicList"
                :key="item.scenicId"
                :color="index === 0 ? '#C62F2F' : '#409EFF'"
            >
              <div class="selected-item">
                <div class="item-info">
                  <span class="item-order">第 {{ index + 1 }} 站</span>
                  <span class="item-name">{{ item.scenicName }}</span>
                </div>
                <div class="item-controls">
                  <el-input-number
                      v-model="item.stay"
                      :min="10"
                      :max="480"
                      size="small"
                      placeholder="停留(分钟)"
                  />
                  <el-button
                      type="danger"
                      :icon="Delete"
                      size="small"
                      circle
                      @click="removeScenic(index)"
                  />
                </div>
                <div class="item-time" v-if="index > 0">
                  <el-input-number
                      v-model="item.arrive"
                      :min="1"
                      :max="480"
                      size="small"
                      placeholder="到达时间(分钟)"
                  />
                  <span class="time-label">分钟到达</span>
                </div>
              </div>
            </el-timeline-item>
          </el-timeline>

          <!-- 自动计算总耗时和距离 -->
          <div class="route-summary">
            <el-alert
                :title="`预计总耗时：${totalHours} 小时 | 总距离：${totalDistance}`"
                type="info"
                :closable="false"
                show-icon
            />
          </div>
        </div>

        <!-- 提交按钮 -->
        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="submitting">
            提交审核
          </el-button>
          <el-button @click="router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const user = JSON.parse(localStorage.getItem('system-user') || '{}')

// 表单数据
const form = reactive({
  name: '',
  mode: '驾车',
  description: '',
  scenicList: []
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
    { required: true, message: '请输入路线描述', trigger: 'blur' },
    { max: 500, message: '不能超过500字', trigger: 'blur' }
  ],
  scenicList: [
    { required: true, message: '请至少选择1个景点', trigger: 'change' }
  ]
}

const uploadUrl = import.meta.env.VITE_BASE_URL + '/files/upload'

// 封面上传处理
const handleCoverSuccess = (response) => {
  form.cover = response.data
}

const beforeCoverUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB！')
    return false
  }

  return true
}

// 景点搜索
const scenicLoading = ref(false)
const scenicOptions = ref([])
const selectedScenic = ref(null)

const searchScenic = (query) => {
  if (!query) return
  scenicLoading.value = true
  request.get('/scenic/selectPage', {
    params: {
      pageNum: 1,
      pageSize: 20,
      name: query
    }
  }).then(res => {
    scenicOptions.value = res.data?.list || []
  }).finally(() => {
    scenicLoading.value = false
  })
}

// 添加景点
const addScenic = (scenic) => {
  // 检查是否已添加
  if (form.scenicList.some(item => item.scenicId === scenic.id)) {
    ElMessage.warning('该景点已添加')
    selectedScenic.value = null
    return
  }

  form.scenicList.push({
    scenicId: scenic.id,
    scenicName: scenic.name,
    order: form.scenicList.length,
    stay: 30,  // 默认停留30分钟
    arrive: form.scenicList.length > 0 ? 30 : null,  // 到达时间，第一站为null
    longitude: scenic.longitude,
    latitude: scenic.latitude
  })

  selectedScenic.value = null
}

// 移除景点
const removeScenic = (index) => {
  ElMessageBox.confirm('确定要移除此景点吗？', '提示', {
    type: 'warning'
  }).then(() => {
    form.scenicList.splice(index, 1)
    // 重新排序
    form.scenicList.forEach((item, i) => {
      item.order = i
      if (i > 0) {
        // 保持原有的到达时间
      }
    })
  }).catch(() => {})
}

// 计算总耗时
const totalHours = computed(() => {
  if (!form.scenicList || form.scenicList.length === 0) return '0'

  let totalMinutes = form.scenicList.reduce((sum, item) => sum + (item.stay || 0), 0)

  // 加上路程时间
  form.scenicList.forEach((item, index) => {
    if (index > 0) {
      totalMinutes += item.arrive || 0
    }
  })

  return (totalMinutes / 60).toFixed(1)
})

// 计算两点之间的距离（Haversine公式）
const calculateDistance = (lat1, lng1, lat2, lng2) => {
  if (!lat1 || !lng1 || !lat2 || !lng2) return 0

  const R = 6371; // 地球半径（公里）

  const dLat = (lat2 - lat1) * Math.PI / 180;
  const dLng = (lng2 - lng1) * Math.PI / 180;

  const a = Math.sin(dLat/2) * Math.sin(dLat/2) +
            Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) *
            Math.sin(dLng/2) * Math.sin(dLng/2);

  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));

  return R * c;
}

// 根据出行方式调整距离
const adjustDistanceByMode = (distance, mode) => {
  const factors = {
    '驾车': 1.2,    // 实际道路距离比直线距离多20%
    '公交': 1.3,    // 公交可能需要绕路
    '骑行': 1.15,   // 骑行路线通常较直
    '步行': 1.1     // 步行路线最接近直线
  };

  return distance * (factors[mode] || 1.2);
}

// 计算总距离
const totalDistance = computed(() => {
  if (!form.scenicList || form.scenicList.length < 2) return '0'

  let total = 0;

  for (let i = 0; i < form.scenicList.length - 1; i++) {
    const current = form.scenicList[i];
    const next = form.scenicList[i + 1];

    // 确保有坐标数据
    if (current.latitude && current.longitude &&
        next.latitude && next.longitude) {

      const distance = calculateDistance(
          current.latitude, current.longitude,
          next.latitude, next.longitude
      );

      total += adjustDistanceByMode(distance, form.mode);
    }
  }

  return total < 1
      ? (total * 1000).toFixed(0) + 'm'
      : total.toFixed(1) + 'km';
})

// 提交表单
const submitting = ref(false)
const formRef = ref()

const submitForm = () => {
  formRef.value.validate(valid => {
    if (!valid) return

    if (form.scenicList.length < 2) {
      ElMessage.warning('至少选择2个景点才能发布路线')
      return
    }

    submitting.value = true

    const submitData = {
      ...form,
      userId: user.id,
      status: '待审核',
      recommend: '否',
      scenicList: form.scenicList.map((item, index) => ({
        ...item,
        order: index
      }))
    }

    request.post('/route/add', submitData).then(res => {
      if (res.code === '200') {
        ElMessage.success('发布成功，请等待管理员审核')
        setTimeout(() => {
          router.push('/front/route')
        }, 1500)
      } else {
        ElMessage.error(res.msg)
      }
    }).finally(() => {
      submitting.value = false
    })
  })
}
</script>

<style scoped>
.route-publish {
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
  color: #303133;
}

.selected-scenics {
  margin: 20px 0;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.selected-item {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  align-items: center;
}

.item-info {
  min-width: 150px;
}

.item-order {
  display: inline-block;
  padding: 2px 8px;
  background: #409eff;
  color: white;
  border-radius: 4px;
  font-size: 12px;
  margin-right: 10px;
}

.item-name {
  font-weight: 600;
  color: #303133;
}

.item-controls {
  display: flex;
  gap: 10px;
  align-items: center;
}

.item-time {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-left: 40px;
}

.time-label {
  color: #666;
  font-size: 13px;
}

.route-summary {
  margin-top: 20px;
}

.el-timeline-item__node {
  width: 12px;
  height: 12px;
}

.el-timeline-item__wrapper {
  padding-left: 25px;
}

@media (max-width: 768px) {
  .selected-item {
    flex-direction: column;
    align-items: flex-start;
  }

  .item-time {
    margin-left: 0;
  }
}
</style>