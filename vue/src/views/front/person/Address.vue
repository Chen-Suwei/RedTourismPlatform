<template>
  <div class="front-container">
    <div class="card" style="padding: 20px">
      <div style="font-size: 20px; font-weight: bold; margin-bottom: 20px; border-bottom: 2px solid #C62F2F; padding-bottom: 10px; display: flex; justify-content: space-between; align-items: center;">
        <span>收货地址</span>
        <el-button type="primary" @click="showAddDialog">添加新地址</el-button>
      </div>

      <!-- 加载状态 -->
      <div v-if="data.loading" style="text-align: center; padding: 50px;">
        <el-skeleton :rows="3" animated />
      </div>

      <!-- 空状态 -->
      <div v-else-if="data.addressList.length === 0" style="padding: 50px; text-align: center; color: #666;">
        <el-empty description="暂无收货地址" />
        <el-button type="primary" @click="showAddDialog" style="margin-top: 20px;">添加新地址</el-button>
      </div>

      <!-- 地址列表 -->
      <div v-else>
        <div v-for="item in data.addressList" :key="item.id" class="address-card" :class="{ 'is-default': item.isDefault === 1 }">
          <div class="address-info">
            <div class="address-header">
              <span class="receiver-name">{{ item.receiverName || '未知' }}</span>
              <span class="receiver-phone">{{ item.receiverPhone || '' }}</span>
              <el-tag v-if="item.label" size="small" type="warning" effect="plain" style="margin-left: 8px;">{{ item.label }}</el-tag>
              <el-tag v-if="item.isDefault === 1" size="small" type="danger" style="margin-left: 8px;">默认</el-tag>
            </div>
            <div class="address-detail">
              {{ item.province || '' }}{{ item.city || '' }}{{ item.district || '' }}{{ item.detailAddress || '' }}
            </div>
            <div class="address-desc" v-if="item.description">
              <span style="color: #999; font-size: 13px;">{{ item.description }}</span>
            </div>
          </div>
          <div class="address-actions">
            <el-button type="primary" link size="small" @click="setDefault(item)" v-if="item.isDefault !== 1">设为默认</el-button>
            <el-button type="primary" link size="small" @click="showEditDialog(item)">编辑</el-button>
            <el-button type="danger" link size="small" @click="deleteAddress(item)">删除</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 新增/编辑地址弹窗 -->
    <el-dialog :title="data.editTitle" v-model="data.dialogVisible" width="600px" :close-on-click-modal="false">
      <el-form :model="data.form" label-width="100px" ref="formRef" :rules="data.rules">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="收件人" prop="receiverName">
              <el-input v-model="data.form.receiverName" placeholder="请输入收件人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="receiverPhone">
              <el-input v-model="data.form.receiverPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="所在地区">
          <el-row :gutter="10" style="width: 100%;">
            <el-col :span="8">
              <el-input v-model="data.form.province" placeholder="省" />
            </el-col>
            <el-col :span="8">
              <el-input v-model="data.form.city" placeholder="市" />
            </el-col>
            <el-col :span="8">
              <el-input v-model="data.form.district" placeholder="区/县" />
            </el-col>
          </el-row>
        </el-form-item>

        <el-form-item label="详细地址" prop="detailAddress">
          <el-input v-model="data.form.detailAddress" placeholder="街道、门牌号等" />
        </el-form-item>

        <!-- 高德地图定位 -->
        <el-form-item label="地图定位">
          <div style="width: 100%;">
            <div id="addressMapContainer" style="width: 100%; height: 250px; border-radius: 4px; border: 1px solid #dcdfe6;"></div>
            <div style="margin-top: 8px; display: flex; gap: 10px; align-items: center;">
              <el-input v-model="data.searchKeyword" placeholder="搜索地点或点击地图选点" style="flex: 1;" @keyup.enter="searchPlace" />
              <el-button type="primary" @click="searchPlace">搜索</el-button>
              <el-button @click="getCurrentLocation">当前位置</el-button>
            </div>
            <div v-if="data.form.description" style="margin-top: 5px; font-size: 13px; color: #666;">
              <el-icon><Location /></el-icon> {{ data.form.description }}
            </div>
          </div>
        </el-form-item>

        <el-form-item label="地址标签">
          <el-radio-group v-model="data.form.label">
            <el-radio value="">无</el-radio>
            <el-radio value="家">家</el-radio>
            <el-radio value="公司">公司</el-radio>
            <el-radio value="学校">学校</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item>
          <el-checkbox v-model="data.form.isDefault" :true-value="1" :false-value="0">设为默认地址</el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="data.dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="saveAddress" :loading="data.saving">保 存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, onMounted, nextTick, onUnmounted } from "vue";
import router from "@/router";
import request from "@/utils/request";
import { ElMessage, ElMessageBox } from "element-plus";
import { Location } from '@element-plus/icons-vue';
import amapConfig from '@/config/amap';
import AMapLoader from '@amap/amap-jsapi-loader';

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  addressList: [],
  loading: true,
  dialogVisible: false,
  editTitle: '添加新地址',
  isEdit: false,
  saving: false,
  searchKeyword: '',
  form: {
    id: null,
    userId: null,
    receiverName: '',
    receiverPhone: '',
    province: '',
    city: '',
    district: '',
    detailAddress: '',
    description: '',
    longitude: null,
    latitude: null,
    label: '',
    isDefault: 0
  },
  rules: {
    receiverName: [{ required: true, message: '请输入收件人姓名', trigger: 'blur' }],
    receiverPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
    detailAddress: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
  },
  AMap: null,
  map: null,
  marker: null,
  geocoder: null,
  amapLoaded: false
});

// 加载地址列表
const loadAddressList = () => {
  const userId = data.user?.id;
  if (!userId) {
    ElMessage.warning('用户未登录');
    router.push('/login');
    return;
  }
  data.loading = true;
  request.get('/userLocation/selectByUserId/' + userId).then(res => {
    if (res.code === '200') {
      data.addressList = res.data || [];
    } else {
      ElMessage.error(res.msg || '加载地址失败');
    }
  }).catch(() => {
    ElMessage.error('加载地址异常');
  }).finally(() => {
    data.loading = false;
  });
};

// 初始化高德地图
const initMap = () => {
  if (data.amapLoaded) return;
  nextTick(() => {
    const container = document.getElementById('addressMapContainer');
    if (!container) {
      setTimeout(initMap, 500);
      return;
    }
    // 确保全局安全密钥配置（参考 RouteNavigation.vue 的写法）
    if (!window._AMapSecurityConfig) {
      window._AMapSecurityConfig = {
        securityJsCode: amapConfig.securityJsCode
      }
    }

    AMapLoader.load({
      key: amapConfig.key,
      version: amapConfig.version,
      plugins: ['AMap.Geocoder']
    }).then((AMap) => {
      data.AMap = AMap;
      data.amapLoaded = true;
      data.map = new AMap.Map('addressMapContainer', {
        zoom: 14,
        center: [116.397428, 39.90923], // 默认北京天安门
        resizeEnable: true
      });

      data.geocoder = new AMap.Geocoder({
        city: '北京',
        radius: 1000
      });

      // 地图点击选点
      data.map.on('click', (e) => {
        const lng = e.lnglat.getLng();
        const lat = e.lnglat.getLat();
        data.form.longitude = lng;
        data.form.latitude = lat;
        addMarker(lng, lat);
        // 逆地理编码获取地址
        data.geocoder.getAddress([lng, lat], (status, result) => {
          if (status === 'complete' && result.info === 'OK') {
            const regeo = result.regeocode;
            if (regeo) {
              data.form.description = regeo.formattedAddress;
              const addressComponent = regeo.addressComponent;
              if (addressComponent) {
                if (!data.form.province) data.form.province = addressComponent.province || '';
                if (!data.form.city) data.form.city = addressComponent.city || addressComponent.province || '';
                if (!data.form.district) data.form.district = addressComponent.district || '';
              }
            }
          }
        });
      });

      // 如果已有坐标，定位到该点
      if (data.form.longitude && data.form.latitude) {
        const lng = parseFloat(data.form.longitude);
        const lat = parseFloat(data.form.latitude);
        data.map.setCenter([lng, lat]);
        addMarker(lng, lat);
      }
    }).catch(e => {
      console.error('高德地图加载失败:', e);
    });
  });
};

// 添加/更新标记
const addMarker = (lng, lat) => {
  if (data.marker) {
    data.marker.setPosition([lng, lat]);
  } else {
    data.marker = new AMap.Marker({
      position: [lng, lat],
      draggable: true
    });
    data.marker.on('dragend', (e) => {
      const pos = e.target.getPosition();
      data.form.longitude = pos.getLng();
      data.form.latitude = pos.getLat();
    });
    data.map.add(data.marker);
  }
  data.map.setCenter([lng, lat]);
};

// 搜索地点
const searchPlace = () => {
  if (!data.searchKeyword.trim()) {
    ElMessage.warning('请输入搜索关键词');
    return;
  }
  if (!data.geocoder) return;
  data.geocoder.getLocation(data.searchKeyword, (status, result) => {
    if (status === 'complete' && result.geocodes.length > 0) {
      const loc = result.geocodes[0];
      const lng = loc.location.getLng();
      const lat = loc.location.getLat();
      data.form.longitude = lng;
      data.form.latitude = lat;
      data.form.description = loc.formattedAddress;
      const adInfo = loc.addressComponent;
      if (adInfo) {
        data.form.province = adInfo.province || '';
        data.form.city = adInfo.city || adInfo.province || '';
        data.form.district = adInfo.district || '';
      }
      addMarker(lng, lat);
      data.map.setZoom(15);
    } else {
      ElMessage.warning('未找到该地点');
    }
  });
};

// 获取当前位置（参考 RouteNavigation.vue 的写法）
const getCurrentLocation = () => {
  ElMessage.info('正在获取位置...');
  if (navigator.geolocation) {
    navigator.geolocation.getCurrentPosition(
        (position) => {
          const lng = position.coords.longitude;
          const lat = position.coords.latitude;
          data.form.longitude = lng;
          data.form.latitude = lat;
          addMarker(lng, lat);

          // 逆地理编码获取地址
          if (data.geocoder) {
            data.geocoder.getAddress([lng, lat], (gStatus, gResult) => {
              if (gStatus === 'complete' && gResult.info === 'OK') {
                const regeo = gResult.regeocode;
                if (regeo) {
                  data.form.description = regeo.formattedAddress;
                  const addrComp = regeo.addressComponent;
                  if (addrComp) {
                    data.form.province = addrComp.province || '';
                    data.form.city = addrComp.city || addrComp.province || '';
                    data.form.district = addrComp.district || '';
                  }
                }
              }
            });
          }
          ElMessage.success('定位成功');
        },
        (error) => {
          console.error('定位失败:', error);
          ElMessage.warning('定位失败，已设为默认位置，可在地图上拖动标记调整');
          // 默认使用天安门作为演示起点（同 RouteNavigation.vue 的 fallback）
          const lng = 116.397428;
          const lat = 39.90923;
          data.form.longitude = lng;
          data.form.latitude = lat;
          addMarker(lng, lat);
          if (data.geocoder) {
            data.geocoder.getAddress([lng, lat], (gStatus, gResult) => {
              if (gStatus === 'complete' && gResult.info === 'OK') {
                const regeo = gResult.regeocode;
                if (regeo) {
                  data.form.description = regeo.formattedAddress;
                  const addrComp = regeo.addressComponent;
                  if (addrComp) {
                    data.form.province = addrComp.province || '';
                    data.form.city = addrComp.city || addrComp.province || '';
                    data.form.district = addrComp.district || '';
                  }
                }
              }
            });
          }
        },
        {
          enableHighAccuracy: true,
          timeout: 5000,
          maximumAge: 0
        }
    );
  } else {
    ElMessage.warning('浏览器不支持定位，已设为默认位置');
    const lng = 116.397428;
    const lat = 39.90923;
    data.form.longitude = lng;
    data.form.latitude = lat;
    addMarker(lng, lat);
  }
};

// 显示新增对话框
const showAddDialog = () => {
  data.isEdit = false;
  data.editTitle = '添加新地址';
  data.form = {
    id: null,
    userId: data.user.id,
    receiverName: '',
    receiverPhone: '',
    province: '',
    city: '',
    district: '',
    detailAddress: '',
    description: '',
    longitude: null,
    latitude: null,
    label: '',
    isDefault: 0
  };
  data.searchKeyword = '';
  data.dialogVisible = true;
  data.marker = null;
  nextTick(() => {
    initMap();
  });
};

// 显示编辑对话框
const showEditDialog = (item) => {
  data.isEdit = true;
  data.editTitle = '编辑地址';
  data.form = {
    id: item.id,
    userId: item.userId,
    receiverName: item.receiverName || '',
    receiverPhone: item.receiverPhone || '',
    province: item.province || '',
    city: item.city || '',
    district: item.district || '',
    detailAddress: item.detailAddress || '',
    description: item.description || '',
    longitude: item.longitude,
    latitude: item.latitude,
    label: item.label || '',
    isDefault: item.isDefault || 0
  };
  data.searchKeyword = '';
  data.dialogVisible = true;
  data.marker = null;
  nextTick(() => {
    initMap();
  });
};

// 保存地址
const saveAddress = () => {
  // 简单校验
  if (!data.form.receiverName) { ElMessage.warning('请输入收件人姓名'); return; }
  if (!data.form.receiverPhone) { ElMessage.warning('请输入联系电话'); return; }
  if (!data.form.detailAddress) { ElMessage.warning('请输入详细地址'); return; }

  data.saving = true;
  const formData = { ...data.form, userId: data.user.id };
  const requestFn = data.isEdit ? request.put : request.post;
  const url = data.isEdit ? '/userLocation/update' : '/userLocation/add';

  requestFn(url, formData).then(res => {
    if (res.code === '200') {
      ElMessage.success(data.isEdit ? '地址更新成功' : '地址添加成功');
      data.dialogVisible = false;
      loadAddressList();
    } else {
      ElMessage.error(res.msg || '保存失败');
    }
  }).catch(() => {
    ElMessage.error('保存异常');
  }).finally(() => {
    data.saving = false;
  });
};

// 设为默认
const setDefault = (item) => {
  request.put('/userLocation/setDefault', { id: item.id, userId: item.userId }).then(res => {
    if (res.code === '200') {
      ElMessage.success('已设为默认地址');
      loadAddressList();
    } else {
      ElMessage.error(res.msg || '操作失败');
    }
  });
};

// 删除地址
const deleteAddress = (item) => {
  ElMessageBox.confirm('确定要删除该地址吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    request.delete('/userLocation/delete/' + item.id).then(res => {
      if (res.code === '200') {
        ElMessage.success('地址已删除');
        loadAddressList();
      } else {
        ElMessage.error(res.msg || '删除失败');
      }
    });
  }).catch(() => {});
};

onMounted(() => {
  loadAddressList();
});
</script>

<style scoped>
.address-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  margin-bottom: 12px;
  transition: all 0.3s;
  background: #fff;
}
.address-card:hover {
  border-color: #C62F2F;
  box-shadow: 0 2px 8px rgba(198, 47, 47, 0.1);
}
.address-card.is-default {
  border-color: #C62F2F;
  background: #fff8f8;
}
.address-info {
  flex: 1;
}
.address-header {
  margin-bottom: 8px;
  display: flex;
  align-items: center;
}
.receiver-name {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}
.receiver-phone {
  font-size: 14px;
  color: #666;
  margin-left: 12px;
}
.address-detail {
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
}
.address-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
  margin-left: 20px;
}
</style>
