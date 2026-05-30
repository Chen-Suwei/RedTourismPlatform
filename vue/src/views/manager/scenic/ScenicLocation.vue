<template>
  <div>

    <div class="card" style="margin-bottom: 5px;">
      <el-input v-model="data.scenicName" style="width: 300px; margin-right: 10px" placeholder="请输入景点名称查询"></el-input>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" style="margin: 0 10px" @click="reset">重置</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <div style="margin-bottom: 10px">
        <el-button type="primary" @click="handleAdd">新增</el-button>
      </div>
      <el-table :data="data.tableData" stripe>
        <el-table-column prop="scenicId" label="景点ID" width="100"></el-table-column>
        <el-table-column prop="scenicName" label="景点名称" width="350"></el-table-column>
        <el-table-column prop="longitude" label="经度"></el-table-column>
        <el-table-column prop="latitude" label="纬度"></el-table-column>

        <el-table-column label="操作" align="center" width="300">
          <template #default="scope">
            <el-button type="success" @click="handleViewMap(scope.row)">查看地图</el-button>
            <el-button type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="card">
      <el-pagination @current-change="load" background layout="total, prev, pager, next" v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total"/>
    </div>

    <el-dialog title="景点位置信息" width="60%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="100px" style="padding-right: 30px;">
        <el-form-item prop="scenicId" label="景点名称">
          <el-select
              style="width: 100%"
              v-model="data.form.scenicId"
              placeholder="请选择景点"
              @change="handleScenicChange"
          >
            <el-option v-for="item in data.scenicList" :key="item.id" :value="item.id" :label="item.name"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="详细地址">
          <el-input
              v-model="data.form.address"
              placeholder="请输入详细地址或在地图上点击选择"
              style="width: 100%; margin-bottom: 10px;"
              @keyup.enter="searchByAddress"
          >
            <template #append>
              <el-button
                  @click="searchByAddress"
                  :loading="data.searchLoading"
              :disabled="!data.form.address || !data.geocoder"
              >
              {{ data.searchLoading ? '搜索中...' : '搜索' }}
              </el-button>
            </template>
          </el-input>
          <div class="address-tip" style="font-size: 12px; color: #999;">
            提示：可输入地址搜索，或直接在地图上点击选择位置
          </div>
        </el-form-item>

        <el-form-item label="地图选择">
          <!-- 地图容器 -->
          <div id="mapContainer" style="width: 100%; height: 400px; border-radius: 4px; border: 1px solid #dcdfe6;"></div>
          <div class="map-tips" style="margin-top: 10px; font-size: 12px; color: #666;">
            已选择位置：{{ data.currentPosition.lng || '--' }}, {{ data.currentPosition.lat || '--' }}
            <span v-if="data.form.address" style="margin-left: 20px;">
              地址：{{ data.form.address }}
            </span>
          </div>
        </el-form-item>

        <el-form-item label="经纬度" required>
          <div style="display: flex; gap: 10px;">
            <el-input v-model="data.form.longitude" placeholder="经度" readonly style="flex: 1;">
              <template #prepend>经度</template>
            </el-input>
            <el-input v-model="data.form.latitude" placeholder="纬度" readonly style="flex: 1;">
              <template #prepend>纬度</template>
            </el-input>
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.formVisible = false">取 消</el-button>
          <el-button type="primary" @click="save">保 存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 新增：查看/编辑地图弹窗 -->
    <el-dialog
        :title="`${data.mapDialogTitle} - ${data.currentScenicName || ''}`"
        width="65%"
        v-model="data.mapDialogVisible"
        :close-on-click-modal="false"
        destroy-on-close
    >
      <div style="display: flex; gap: 20px; height: 550px;">
        <!-- 左侧地图区域 -->
        <div style="flex: 2;">
          <div id="viewMapContainer" style="width: 100%; height: 90%; border-radius: 4px; border: 1px solid #dcdfe6;"></div>
          <div class="map-info" style="margin-top: 10px; font-size: 12px; color: #666;">
            <div>当前位置：{{ data.viewMapPosition.lng || '--' }}, {{ data.viewMapPosition.lat || '--' }}</div>
            <div v-if="data.viewMapAddress">地址：{{ data.viewMapAddress }}</div>
          </div>
        </div>

        <!-- 右侧信息区域 -->
        <div style="flex: 1; display: flex; flex-direction: column; gap: 15px;">
          <div class="info-card" style="border: 1px solid #e4e7ed; border-radius: 4px; padding: 15px;">
            <h4 style="margin-top: 0; margin-bottom: 15px; color: #409eff;">景点信息</h4>
            <div style="margin-bottom: 8px;">
              <span style="color: #909399; min-width: 60px; display: inline-block;">景点ID：</span>
              <span>{{ data.viewForm.scenicId || '--' }}</span>
            </div>
            <div style="margin-bottom: 8px;">
              <span style="color: #909399; min-width: 60px; display: inline-block;">景点名称：</span>
              <span>{{ data.currentScenicName || '--' }}</span>
            </div>
            <div style="margin-bottom: 8px;">
              <span style="color: #909399; min-width: 60px; display: inline-block;">经度：</span>
              <el-input
                  v-model="data.viewForm.longitude"
                  placeholder="经度"
                  size="small"
                  style="width: 180px;"
                  :readonly="!data.isEditMode"
              ></el-input>
            </div>
            <div style="margin-bottom: 8px;">
              <span style="color: #909399; min-width: 60px; display: inline-block;">纬度：</span>
              <el-input
                  v-model="data.viewForm.latitude"
                  placeholder="纬度"
                  size="small"
                  style="width: 180px;"
                  :readonly="!data.isEditMode"
              ></el-input>
            </div>
          </div>

          <div class="address-card" style="border: 1px solid #e4e7ed; border-radius: 4px; padding: 15px;">
            <h4 style="margin-top: 0; margin-bottom: 10px; color: #409eff;">位置信息</h4>
            <div style="margin-bottom: 10px;">
              <div style="color: #909399; margin-bottom: 5px;">详细地址：</div>
              <el-input
                  v-model="data.viewForm.address"
                  type="textarea"
                  :rows="3"
                  placeholder="详细地址"
                  :readonly="!data.isEditMode"
              ></el-input>
            </div>
            <div v-if="data.isEditMode">
              <div style="color: #909399; margin-bottom: 5px;">地址搜索：</div>
              <el-input
                  v-model="data.searchAddress"
                  placeholder="输入地址搜索定位"
                  style="margin-bottom: 10px;"
              >
                <template #append>
                  <el-button @click="searchAddressOnViewMap">搜索</el-button>
                </template>
              </el-input>
            </div>
          </div>

          <div class="action-card" style="border: 1px solid #e4e7ed; border-radius: 4px; padding: 15px;">
            <h4 style="margin-top: 0; margin-bottom: 15px; color: #409eff;">操作</h4>
            <div style="display: flex; flex-direction: column; gap: 10px;">
              <el-button
                  v-if="!data.isEditMode"
                  type="primary"
                  @click="enableEditMode"
                  style="width: 100%;"
              >
                编辑位置
              </el-button>
              <el-button
                  v-if="data.isEditMode"
                  type="success"
                  @click="saveViewMapPosition"
                  style="width: 100%;"
              >
                保存修改
              </el-button>
              <el-button
                  v-if="data.isEditMode"
                  @click="cancelEditMode"
                  style="width: 100%;"
              >
                取消编辑
              </el-button>
              <el-button
                  type="info"
                  @click="data.mapDialogVisible = false"
                  style="width: 100%;"
              >
                关闭窗口
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

  </div>
</template>

<script setup>
import amapConfig from '@/config/amap'
import request from "@/utils/request";
import { reactive, ref, onMounted, nextTick, watch } from "vue";
import { ElMessageBox, ElMessage } from "element-plus";
import { debounce } from 'lodash';
import AMapLoader from '@amap/amap-jsapi-loader';

// 在script setup开头添加
onMounted(() => {
  // 检查高德地图插件
  if (typeof AMap !== 'undefined') {
    const timer = setInterval(() => {
      if (typeof AMap.PlaceSearch !== 'undefined') {
        console.log('PlaceSearch插件已就绪');
        clearInterval(timer);
      }
    }, 100);

    // 10秒后停止检查
    setTimeout(() => clearInterval(timer), 10000);
  }
});

const formRef = ref()
const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  formVisible: false,
  form: {
    scenicId: '',
    longitude: '',
    latitude: '',
    address: '',
    description: ''
  },
  tableData: [],
  scenicList: [],
  scenicName: null,
  // 地图相关变量
  map: null,
  marker: null,
  geocoder: null,
  currentPosition: { lng: '', lat: '' },
  searchLoading: false,
  mapInitialized: false,
  // 验证规则
  rules: {
    scenicId: [
      { required: true, message: '请选择景点', trigger: 'change' }
    ],
    longitude: [
      { required: true, message: '请在地图上选择位置获取经度', trigger: 'blur' }
    ],
    latitude: [
      { required: true, message: '请在地图上选择位置获取纬度', trigger: 'blur' }
    ]
  },
  // 查看/编辑地图相关变量
  mapDialogVisible: false,
  mapDialogTitle: '查看景点位置',
  isEditMode: false,
  currentScenicName: '',
  viewMap: null,
  viewMarker: null,
  viewGeocoder: null,
  viewMapPosition: { lng: '', lat: '' },
  viewMapAddress: '',
  viewMapLoading: false,
  searchAddress: '',
  viewForm: {
    id: '',
    scenicId: '',
    scenicName: '',
    longitude: '',
    latitude: '',
    address: '',
    description: ''
  },
})

// 在弹窗的关闭事件中添加清理
watch(() => data.mapDialogVisible, (newVal) => {
  if (!newVal) {
    // 弹窗关闭时，重置编辑状态
    data.isEditMode = false;
    data.mapDialogTitle = '查看景点位置';
    data.searchAddress = '';

    // 可选：清理地图实例（如果需要）
    // if (data.viewMap) {
    //   data.viewMap.destroy();
    //   data.viewMap = null;
    // }
  }
});

// 查看地图按钮点击事件 - 修复重置问题
const handleViewMap = async (row) => {
  try {
    // 设置当前景点信息
    data.currentScenicName = row.scenicName;
    data.mapDialogTitle = '查看景点位置';
    data.isEditMode = false;

    // 验证并格式化坐标
    const longitude = row.longitude ? parseFloat(row.longitude) : null;
    const latitude = row.latitude ? parseFloat(row.latitude) : null;

    console.log('查看地图，原始数据:', row.longitude, row.latitude, '解析后:', longitude, latitude);

    // 填充表单数据
    data.viewForm = {
      id: row.id,
      scenicId: row.scenicId,
      scenicName: row.scenicName,
      longitude: longitude ? longitude.toString() : '',
      latitude: latitude ? latitude.toString() : '',
      address: row.address || '',
      description: row.description || ''
    };

    data.viewMapPosition = {
      lng: longitude ? longitude.toString() : '',
      lat: latitude ? latitude.toString() : ''
    };
    data.viewMapAddress = row.address || '';
    data.searchAddress = '';

    // 显示弹窗 - watch 会自动处理地图初始化
    data.mapDialogVisible = true;

  } catch (error) {
    console.error('打开查看地图失败:', error);
    ElMessage.error('打开失败: ' + error.message);
  }
}

// 编辑按钮点击事件（跳转到修改表单）
const handleEdit = async (row) => {
  ElMessageBox.confirm('是否要编辑该景点的位置信息？', '编辑确认', {
    confirmButtonText: '编辑位置',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    // 先打开查看地图
    await handleViewMap(row);

    // 等待地图初始化完成
    setTimeout(async () => {
      await enableEditMode();
    }, 500);  // 增加延迟时间，确保地图完全初始化
  }).catch(() => {});
}

// 初始化查看地图 - 修复重用问题
const initViewMap = () => {
  return new Promise((resolve) => {
    nextTick(async () => {
      const container = document.getElementById('viewMapContainer');
      if (!container) {
        console.error('查看地图容器未找到');
        resolve(false);
        return;
      }

      try {
        // 🔴🔴🔴 关键修复1：确保容器是可见的并且有尺寸
        if (container.offsetWidth === 0 || container.offsetHeight === 0) {
          console.warn('地图容器尺寸为0，等待重绘...');
          await new Promise(r => setTimeout(r, 100));
        }

        // 加载AMap（如果还没加载）
        if (typeof AMap === 'undefined') {
          console.log('加载高德地图JSAPI...');
          await AMapLoader.load({
            key: amapConfig.key,
            version: amapConfig.version,
            plugins: ['AMap.Geocoder', 'AMap.PlaceSearch', 'AMap.Scale', 'AMap.ToolBar']
          });
          console.log('✅ 高德地图JSAPI加载成功');
        }

        // 获取当前表单中的坐标
        const currentLng = parseFloat(data.viewForm.longitude);
        const currentLat = parseFloat(data.viewForm.latitude);
        const centerLng = !isNaN(currentLng) ? currentLng : 116.397428;
        const centerLat = !isNaN(currentLat) ? currentLat : 39.90923;
        const hasValidCoord = !isNaN(currentLng) && !isNaN(currentLat);

        console.log('初始化查看地图，坐标:', centerLng, centerLat, '有效:', hasValidCoord);

        // 🔴🔴🔴 关键修复2：清理所有旧标记
        if (data.viewMarker) {
          data.viewMarker.setMap(null);
          data.viewMarker = null;
        }

        // 🔴🔴🔴 关键修复3：如果地图已存在，先清理所有覆盖物，再重新设置
        if (data.viewMap) {
          console.log('重用现有地图实例');

          // 清除所有覆盖物
          data.viewMap.clearMap();

          // 重新设置中心点和缩放级别
          data.viewMap.setCenter([centerLng, centerLat]);
          data.viewMap.setZoom(hasValidCoord ? 15 : 13);

          // 强制地图容器重绘
          data.viewMap.container.style.width = '100%';
          data.viewMap.container.style.height = '100%';
          data.viewMap.resize();

          // 添加新标记
          if (hasValidCoord) {
            addMarkerToViewMap(centerLng, centerLat);
          }

          // 重新绑定点击事件
          bindViewMapClickEvent();

          console.log('✅ 地图重用完成');
          resolve(true);
          return;
        }

        // 创建新地图（首次打开时）
        console.log('创建新地图实例');
        data.viewMap = new AMap.Map('viewMapContainer', {
          zoom: hasValidCoord ? 15 : 13,
          center: [centerLng, centerLat],
          resizeEnable: true,
          viewMode: '2D'
        });

        // 初始化地理编码器
        if (!data.viewGeocoder) {
          data.viewGeocoder = new AMap.Geocoder({ city: '全国' });
        }

        // 添加标记
        if (hasValidCoord) {
          addMarkerToViewMap(centerLng, centerLat);
        }

        // 绑定点击事件
        bindViewMapClickEvent();

        // 添加控件
        data.viewMap.addControl(new AMap.Scale());
        data.viewMap.addControl(new AMap.ToolBar({ position: 'RT' }));

        // 监听地图加载完成事件
        data.viewMap.on('complete', () => {
          console.log('✅ 地图渲染完成');
        });

        console.log('✅ 查看地图初始化成功');
        resolve(true);
      } catch (error) {
        console.error('❌ 查看地图初始化失败:', error);
        ElMessage.error('地图加载失败: ' + (error.message || '请检查网络'));
        resolve(false);
      }
    });
  });
}

// 分离的地图点击事件绑定函数 - 增加空值检查
const bindViewMapClickEvent = () => {
  // 🔴🔴🔴 关键修复：检查地图是否存在
  if (!data.viewMap) {
    console.warn('地图实例不存在，跳过事件绑定');
    return;
  }

  // 清除之前的所有点击事件
  if (data.viewMap.off) {
    data.viewMap.off('click');
  }

  if (data.isEditMode) {
    // 编辑模式：绑定点击选择功能
    data.viewMap.on('click', function(e) {
      const lng = e.lnglat.getLng().toFixed(6);
      const lat = e.lnglat.getLat().toFixed(6);

      // 更新表单数据
      data.viewForm.longitude = lng;
      data.viewForm.latitude = lat;
      data.viewMapPosition = { lng, lat };

      // 更新标记
      addMarkerToViewMap(lng, lat);

      // 逆地理编码获取地址
      if (data.viewGeocoder) {
        data.viewGeocoder.getAddress([lng, lat], (status, result) => {
          if (status === 'complete' && result.info === 'OK') {
            data.viewForm.address = result.regeocode.formattedAddress;
            data.viewMapAddress = result.regeocode.formattedAddress;
          }
        });
      }
    });
  } else {
    // 查看模式：绑定双击放大功能
    data.viewMap.on('dblclick', function(e) {
      const currentZoom = data.viewMap.getZoom();
      data.viewMap.setZoom(currentZoom + 1);
    });
  }
}

// 为查看地图添加标记 - 增强版本
const addMarkerToViewMap = (lng, lat) => {
  try {
    // 验证坐标和地图实例
    if (!lng || !lat || isNaN(lng) || isNaN(lat)) {
      console.warn('无效的坐标:', lng, lat);
      return false;
    }

    if (!data.viewMap) {
      console.warn('地图实例不存在，无法添加标记');
      return false;
    }

    console.log('添加标记，坐标:', lng, lat);

    // 🔴🔴🔴 关键修复：清除旧标记
    if (data.viewMarker) {
      data.viewMarker.setMap(null);
      data.viewMarker = null;
    }

    // 创建新标记
    const position = [parseFloat(lng), parseFloat(lat)];

    data.viewMarker = new AMap.Marker({
      position: position,
      map: data.viewMap,
      title: data.currentScenicName || '景点位置',
      animation: 'AMAP_ANIMATION_DROP', // 添加动画效果，更明显
    });

    // 如果有地址，设置为标记内容
    if (data.viewForm.address) {
      data.viewMarker.setLabel({
        content: data.viewForm.address,
        offset: new AMap.Pixel(20, -10),
        direction: 'right'
      });
    }

    // 🔴🔴🔴 关键修复：强制地图重绘标记
    setTimeout(() => {
      if (data.viewMarker) {
        data.viewMarker.setPosition(position);
      }
    }, 50);

    return true;
  } catch (error) {
    console.error('添加标记失败:', error);
    return false;
  }
}

// 启用地图点击事件（编辑模式）
const enableMapClick = () => {
  data.viewMap.off('click'); // 先移除旧事件

  data.viewMap.on('click', function(e) {
    if (!data.isEditMode) return;

    const lng = e.lnglat.getLng().toFixed(6);
    const lat = e.lnglat.getLat().toFixed(6);

    // 更新表单数据
    data.viewForm.longitude = lng;
    data.viewForm.latitude = lat;
    data.viewMapPosition = { lng, lat };

    // 更新标记
    addMarkerToViewMap(lng, lat);

    // 逆地理编码获取地址
    data.viewGeocoder.getAddress([lng, lat], (status, result) => {
      if (status === 'complete' && result.info === 'OK') {
        data.viewForm.address = result.regeocode.formattedAddress;
        data.viewMapAddress = result.regeocode.formattedAddress;
      }
    });
  });
}

// 地址搜索（查看地图）
const searchAddressOnViewMap = () => {
  if (!data.searchAddress || !data.viewGeocoder) {
    ElMessage.warning('请输入搜索地址');
    return;
  }

  const loading = ElMessage.loading('正在搜索地址...', 0);

  data.viewGeocoder.getLocation(data.searchAddress, (status, result) => {
    loading.close();

    if (status === 'complete' && result.info === 'OK') {
      const geocode = result.geocodes[0];
      if (!geocode || !geocode.location) {
        ElMessage.error('未找到有效位置');
        return;
      }

      const location = geocode.location;
      const lng = parseFloat(location.getLng().toFixed(6));
      const lat = parseFloat(location.getLat().toFixed(6));

      data.viewMap.setCenter([lng, lat]);
      data.viewMap.setZoom(16);

      data.viewForm.longitude = lng.toString();
      data.viewForm.latitude = lat.toString();
      data.viewForm.address = geocode.formattedAddress || data.searchAddress;
      data.viewMapPosition = { lng: lng.toString(), lat: lat.toString() };
      data.viewMapAddress = geocode.formattedAddress || data.searchAddress;

      addMarkerToViewMap(lng, lat);
      ElMessage.success('定位成功');
    } else {
      console.error('地址搜索失败:', status, result);
      ElMessage.error(`地址搜索失败: ${result?.info || '未知错误'}`);
    }
  });
}

// 启用编辑模式
const enableEditMode = async () => {
  // 确保地图已初始化
  if (!data.viewMap) {
    ElMessage.warning('地图正在初始化，请稍后...');
    // 等待地图初始化完成
    await initViewMap();
  }

  data.isEditMode = true;
  data.mapDialogTitle = '编辑景点位置';

  // 重新绑定地图点击事件
  bindViewMapClickEvent();

  ElMessage.info('已进入编辑模式，可点击地图或搜索地址修改位置');
}

// 取消编辑模式 - 修复版本
const cancelEditMode = () => {
  data.isEditMode = false;
  data.mapDialogTitle = '查看景点位置';

  // 恢复原始数据
  const originalRow = data.tableData.find(item => item.id === data.viewForm.id);
  if (originalRow) {
    Object.assign(data.viewForm, {
      id: originalRow.id,
      scenicId: originalRow.scenicId,
      scenicName: originalRow.scenicName,
      longitude: originalRow.longitude,
      latitude: originalRow.latitude,
      address: originalRow.address || '',
      description: originalRow.description || ''
    });

    data.viewMapPosition = {
      lng: originalRow.longitude,
      lat: originalRow.latitude
    };
    data.viewMapAddress = originalRow.address || '';
  }

  // 重新绑定事件（切换回查看模式）
  bindViewMapClickEvent();

  ElMessage.info('已取消编辑');
}

// 保存查看地图的修改
const saveViewMapPosition = () => {
  if (!data.viewForm.longitude || !data.viewForm.latitude) {
    ElMessage.warning('请选择有效的位置坐标');
    return;
  }

  // 构建更新数据
  const updateData = {
    id: data.viewForm.id,
    scenicId: data.viewForm.scenicId,
    scenicName: data.currentScenicName,
    longitude: data.viewForm.longitude,
    latitude: data.viewForm.latitude,
    address: data.viewForm.address,
    description: data.viewForm.description
  };

  // 发送更新请求
  request.put('/scenicLocation/update', updateData).then(res => {
    if (res.code === '200') {
      // 更新表格数据
      const index = data.tableData.findIndex(item => item.id === data.viewForm.id);
      if (index !== -1) {
        data.tableData[index] = { ...data.tableData[index], ...updateData };
      }

      ElMessage.success('位置更新成功');
      data.isEditMode = false;
      data.mapDialogTitle = '查看景点位置';
    } else {
      ElMessage.error(res.msg);
    }
  }).catch(error => {
    ElMessage.error('保存失败：' + error.message);
  });
}

// 地图初始化函数（延迟加载）
const initMap = () => {
  return new Promise((resolve) => {
    nextTick(async () => {
      const mapContainer = document.getElementById('mapContainer');
      if (!mapContainer) {
        resolve(false);
        return;
      }

      try {
        // 确保全局配置已设置
        if (!window._AMapSecurityConfig) {
          window._AMapSecurityConfig = {
            securityJsCode: amapConfig.securityJsCode
          };
        }

        // 加载高德地图（不需要传securityJsCode）
        const AMap = await AMapLoader.load({
          key: amapConfig.key,
          version: amapConfig.version,
          plugins: ['AMap.Geocoder', 'AMap.PlaceSearch', 'AMap.Scale', 'AMap.ToolBar']
          // ❌ 删除 securityJsCode 参数
        });

        console.log('✅ 高德地图JSAPI加载成功');

        // 初始化地图
        data.map = new AMap.Map('mapContainer', {
          zoom: 13,
          center: [116.397428, 39.90923],
          resizeEnable: true,
          viewMode: '2D'
        });

        // 初始化地理编码器
        data.geocoder = new AMap.Geocoder({ city: '全国' });

        // 地图点击事件
        data.map.on('click', handleMapClick);

        // 添加控件
        data.map.addControl(new AMap.Scale());
        data.map.addControl(new AMap.ToolBar({ position: 'RT' }));

        data.mapInitialized = true;
        console.log('✅ 地图初始化成功');
        resolve(true);
      } catch (error) {
        console.error('❌ 地图初始化失败:', error);
        ElMessage.error('地图加载失败：' + (error.message || '请检查网络'));
        resolve(false);
      }
    });
  });
}

// 检查地图插件是否已加载
const checkMapPlugins = () => {
  const requiredPlugins = ['PlaceSearch', 'Geocoder'];
  const missingPlugins = [];

  requiredPlugins.forEach(plugin => {
    if (typeof AMap[plugin] === 'undefined') {
      missingPlugins.push(plugin);
    }
  });

  if (missingPlugins.length > 0) {
    console.error('缺失的插件:', missingPlugins);

    // 动态加载缺失的插件
    missingPlugins.forEach(plugin => {
      AMap.plugin([`AMap.${plugin}`], () => {
        console.log(`插件 ${plugin} 加载成功`);
      });
    });

    return false;
  }

  return true;
}

// 地图点击处理
const handleMapClick = (lnglat) => {
  const lng = lnglat.getLng().toFixed(6);
  const lat = lnglat.getLat().toFixed(6);

  // 更新当前位置
  data.currentPosition = { lng, lat };
  data.form.longitude = lng;
  data.form.latitude = lat;

  // 清除旧标记
  if (data.marker) {
    data.map.remove(data.marker);
  }

  // 添加新标记
  data.marker = new AMap.Marker({
    position: [lng, lat],
    map: data.map
  });

  // 逆地理编码获取地址
  data.geocoder.getAddress([lng, lat], (status, result) => {
    if (status === 'complete' && result.info === 'OK') {
      data.form.address = result.regeocode.formattedAddress;
    }
  });
}

// 根据地址搜索
const searchByAddress = async () => {
  if (!data.form.address?.trim()) {
    ElMessage.warning('请输入要搜索的地址');
    return;
  }

  if (!data.map) {
    ElMessage.warning('地图正在初始化，请稍后...');
    return;
  }

  data.searchLoading = true;
  const searchAddress = data.form.address.trim();

  try {
    // 直接使用AMap，不需要通过loader（因为全局配置已经生效）
    const placeSearch = new AMap.PlaceSearch({
      city: '全国',
      pageSize: 5,
      pageIndex: 1
    });

    placeSearch.search(searchAddress, (status, result) => {
      data.searchLoading = false;

      if (status === 'complete' && result.info === 'OK') {
        const pois = result.poiList?.pois;
        if (pois && pois.length > 0) {
          const poi = pois[0];
          const lng = poi.location.lng;
          const lat = poi.location.lat;

          // 移动地图
          data.map.setCenter([lng, lat]);
          data.map.setZoom(16);

          // 更新表单
          data.form.longitude = lng.toFixed(6);
          data.form.latitude = lat.toFixed(6);
          data.form.address = poi.name + (poi.address ? ` (${poi.address})` : '');
          data.currentPosition = {
            lng: data.form.longitude,
            lat: data.form.latitude
          };

          // 更新标记
          if (data.marker) data.map.remove(data.marker);
          data.marker = new AMap.Marker({
            position: [lng, lat],
            map: data.map,
            title: poi.name
          });

          ElMessage.success(`已定位到: ${poi.name}`);
        } else {
          ElMessage.warning('未找到匹配的地点');
        }
      } else {
        console.error('搜索失败:', result);
        ElMessage.error(`地址搜索失败: ${result?.info || '请稍后重试'}`);
      }
    });
  } catch (error) {
    console.error('搜索出错:', error);
    ElMessage.error('搜索服务异常');
    data.searchLoading = false;
  }
}

// 备用搜索：使用Geocoder（已超时问题，作为备选）
const fallbackGeocoderSearch = (address) => {
  return new Promise((resolve) => {
    console.log('尝试Geocoder备用搜索:', address);

    if (!data.geocoder) {
      data.geocoder = new AMap.Geocoder({
        city: '全国',
        timeout: 5000
      });
    }

    data.geocoder.getLocation(address, (status, result) => {
      if (status === 'complete' && result.info === 'OK' && result.geocodes?.length > 0) {
        const geocode = result.geocodes[0];
        const location = geocode.location;

        data.map.setCenter(location);
        data.map.setZoom(16);

        const lng = location.getLng().toFixed(6);
        const lat = location.getLat().toFixed(6);

        data.form.longitude = lng;
        data.form.latitude = lat;
        data.form.address = geocode.formattedAddress;
        data.currentPosition = { lng, lat };

        if (data.marker) {
          data.map.remove(data.marker);
        }

        data.marker = new AMap.Marker({
          position: [lng, lat],
          map: data.map
        });

        ElMessage.success(`定位成功: ${geocode.formattedAddress}`);
        resolve(true);
      } else {
        ElMessage.warning('搜索失败，请手动在地图上点击选择位置');
        resolve(false);
      }
    });
  });
}

// 景点选择变化 - 使用更稳定的PlaceSearch
const handleScenicChange = async (scenicId) => {
  const selectedScenic = data.scenicList.find(item => item.id === scenicId);
  if (selectedScenic && selectedScenic.name) {
    // 使用景点名称作为关键词搜索
    data.form.address = selectedScenic.name;
    data.form.scenicName = selectedScenic.name;

    // 显示提示
    const loading = ElMessage.info(`正在搜索: ${selectedScenic.name}...`);

    // 延迟执行搜索，确保地图已初始化
    setTimeout(() => {
      loading.close();
      searchByAddress();
    }, 500);
  }
}

// 监听地图弹窗显示状态
watch(() => data.mapDialogVisible, (newVal) => {
  if (newVal) {
    // 弹窗打开时，初始化地图
    nextTick(() => {
      setTimeout(() => {
        initViewMap();
      }, 200);
    });
  } else {
    // 🔴🔴🔴 弹窗关闭时，完全销毁地图实例
    if (data.viewMap) {
      try {
        // 销毁地图实例
        data.viewMap.destroy();
        console.log('地图实例已销毁');
      } catch (error) {
        console.warn('地图实例销毁失败:', error);
      }

      // 清空所有相关变量
      data.viewMap = null;
      data.viewMarker = null;
      data.viewGeocoder = null;
    }

    // 重置编辑状态
    data.isEditMode = false;
    data.mapDialogTitle = '查看景点位置';
    data.searchAddress = '';
  }
});

// 强制刷新地图
const forceResizeMap = () => {
  if (data.viewMap) {
    try {
      // 触发地图容器resize事件
      data.viewMap.resize();

      // 重新设置中心点
      const center = data.viewMap.getCenter();
      data.viewMap.setCenter(center);

      console.log('强制刷新地图完成');
    } catch (error) {
      console.error('强制刷新地图失败:', error);
    }
  }
}

// 新增
const handleAdd = async () => {
  data.form = {
    scenicId: '',
    longitude: '',
    latitude: '',
    address: '',
    description: ''
  };
  data.currentPosition = { lng: '', lat: '' };
  data.formVisible = true;

  await nextTick();

  setTimeout(async () => {
    await initMap();
  }, 300);
}

// 保存前验证坐标
const save = () => {
  if (!data.form.longitude || !data.form.latitude) {
    ElMessage.warning('请在地图上选择位置获取经纬度');
    return;
  }

  formRef.value.validate(valid => {
    if (valid) {
      // 添加景点名称到表单数据
      const scenic = data.scenicList.find(item => item.id === data.form.scenicId);
      if (scenic) {
        data.form.scenicName = scenic.name;
      }

      // data.form有id就是更新，没有就是新增
      data.form.id ? update() : add();
    }
  });
}

// 其他函数保持不变（add、update、load等）
request.get('/scenic/selectAll').then(res => {
  data.scenicList = res.data
})

// 分页查询
const load = () => {
  request.get('/scenicLocation/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      scenicName: data.scenicName
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}
load()

// 新增保存
const add = () => {
  request.post('/scenicLocation/add', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 编辑保存
const update = () => {
  request.put('/scenicLocation/update', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/scenicLocation/delete/' + id).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('操作成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {})
}

// 重置
const reset = () => {
  data.scenicName = null
  load()
}

</script>