<template>
  <div class="front-container">
    <!-- 收藏类型选项卡 -->
    <div class="collection-tabs">
      <div :class="['tab-item', { 'active': activeTab === 'scenic' }]"
           @click="switchTab('scenic')">
        景点收藏
        <div v-if="data.scenicTotal > 0" class="count-badge">{{ data.scenicTotal }}</div>
      </div>
      <div :class="['tab-item', { 'active': activeTab === 'goods' }]"
           @click="switchTab('goods')">
        商品收藏
        <div v-if="data.goodsTotal > 0" class="count-badge">{{ data.goodsTotal }}</div>
      </div>
    </div>

    <!-- 景点收藏内容 -->
    <div v-if="activeTab === 'scenic'">
      <div v-if="data.scenicTotal > 0">
        <el-row :gutter="20">
          <el-col :span="6" v-for="item in data.scenicTableData" :key="item.id">
            <div @click="goToScenicDetail(item.id)" class="card"
                 style="cursor: pointer; width: 100%; padding: 0; border-radius: 5px; margin-bottom: 20px">
              <img :src="item.scenicCover" alt="" style="width: 100%; height: 180px; border-radius: 5px 5px 0 0">
              <div style="padding: 5px">
                <div class="line1" style="font-size: 18px; margin-bottom: 5px">{{ item.scenicName }}</div>
                <div style="display: flex; align-items: center">
                  <el-button type="danger" @click.stop="scenicCancel(item.id)">取消收藏</el-button>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>

        <div v-if="data.scenicTotal > 0">
          <el-pagination style="background-color: white; width: fit-content; padding: 5px 10px; border-radius: 5px" @current-change="loadScenic" layout="total, prev, pager, next"
                         v-model:page-size="data.scenicPageSize" v-model:current-page="data.scenicPageNum" :total="data.total"/>
        </div>
        <div v-else style="text-align: center; padding: 50px; color: #999;">
          暂无景点收藏
        </div>
      </div >
    </div>

    <!-- 商品收藏内容 -->
    <div v-if="activeTab === 'goods'">
      <div v-if="data.goodsTotal > 0">
        <el-row :gutter="20">
          <el-col :span="6" v-for="item in data.goodsTableData" :key="item.id">
            <div @click="goToGoodsDetail(item.id)" class="card"
                 style="cursor: pointer; width: 100%; padding: 0; border-radius: 5px; margin-bottom: 20px">
              <img :src="item.goodsImg" alt="" style="width: 100%; height: 180px; border-radius: 5px 5px 0 0">
              <div style="padding: 5px">
                <div class="line1" style="font-size: 18px; margin-bottom: 5px">{{ item.goodsName }}</div>
                <div style="display: flex; align-items: center">
                  <el-button type="danger" @click.stop="goodsCancel(item.id)">取消收藏</el-button>
                  <span style="color: red">￥</span><b style="color: red; font-size: 20px">{{ item.goodsPrice }}</b>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>

        <div v-if="data.total > 0">
          <el-pagination style="background-color: white; width: fit-content; padding: 5px 10px; border-radius: 5px" @current-change="loadGoods" layout="total, prev, pager, next"
                         v-model:page-size="data.goodsPageSize" v-model:current-page="data.goodsPageNum" :total="data.total"/>
        </div>
        <div v-else style="text-align: center; padding: 50px; color: #999;">
          暂无商品收藏
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>
// 分页查询
import request from "@/utils/request";
import { reactive, ref, onMounted } from "vue";
import router from "@/router";
import { useRoute } from "vue-router";
import {ElMessage} from "element-plus";

const route = useRoute()

// 从路由查询参数中获取当前选项卡，如果没有则默认为'scenic'
const activeTab = ref(route.query.tab || 'scenic')

// 切换选项卡
const switchTab = (tab) => {
  activeTab.value = tab
  // 更新路由参数（不刷新页面）
  router.replace({
    query: { ...route.query, tab: tab }
  })
  // 切换到对应选项卡时重新加载数据
  if (tab === 'scenic') {
    data.scenicPageNum = 1
    loadScenic()
  } else if (tab === 'goods') {
    data.goodsPageNum = 1
    loadGoods()
  }
}

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  // 景点收藏分页参数
  scenicPageNum: 1,
  scenicPageSize: 8,
  scenicTotal: 0,
  scenicTableData: [],
  // 商品收藏分页参数
  goodsPageNum: 1,
  goodsPageSize: 8,
  goodsTotal: 0,
  goodsTableData: []
})

// 跳转到景点详情（带上当前选项卡信息）
const goToScenicDetail = (id) => {
  router.push({
    path: '/front/scenicDetail',
    query: {
      id: id,
      fromTab: 'scenic' // 记录来自哪个选项卡
    }
  })
}

// 跳转到商品详情（带上当前选项卡信息）
const goToGoodsDetail = (id) => {
  router.push({
    path: '/front/goodsDetail',
    query: {
      id: id,
      fromTab: 'goods' // 记录来自哪个选项卡
    }
  })
}

// 从详情页返回时，如果有fromTab参数，则切换到对应选项卡
const initFromRoute = () => {
  // 如果有路由参数，使用路由参数
  if (route.query.tab) {
    activeTab.value = route.query.tab
  }
  // 如果没有路由参数，尝试从详情页返回的参数获取
  else if (route.query.fromTab) {
    activeTab.value = route.query.fromTab
    // 清理fromTab参数
    router.replace({ query: { tab: route.query.fromTab } })
  }

  // 根据当前选项卡加载数据
  if (activeTab.value === 'scenic') {
    loadScenic()
  } else {
    loadGoods()
  }
}

//景点分页查询
const loadScenic = () => {
  request.get('/scenicCollect/selectPage', {
    params: {
      pageNum: data.scenicPageNum,
      pageSize: data.scenicPageSize,
      userId: data.user.id
    }
  }).then(res => {
    data.scenicTableData = res.data?.list
    data.scenicTotal = res.data?.total
  })
}

// 商品分页查询
const loadGoods = () => {
  request.get('/goodsCollect/selectPage', {
    params: {
      pageNum: data.goodsPageNum,
      pageSize: data.goodsPageSize,
      userId: data.user.id
    }
  }).then(res => {
    data.goodsTableData = res.data?.list
    data.goodsTotal = res.data?.total
  })
}

//取消景点收藏
const scenicCancel = (collectId) => {
  request.delete('/scenicCollect/delete/' + collectId).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      loadScenic()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

//取消商品收藏
const goodsCancel = (collectId) => {
  request.delete('/goodsCollect/delete/' + collectId).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      loadGoods()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 组件挂载时初始化
onMounted(() => {
  initFromRoute()
})

</script>

<style scoped>
.collection-tabs {
  display: flex;
  background: white;
  border-radius: 8px;
  padding: 0;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 16px 0;
  font-size: 16px;
  font-weight: 500;
  color: #666;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.tab-item:hover {
  background-color: #f8f9fa;
}

.tab-item.active {
  color: #C62F2F;
  background-color: #F8F2EB;
  border-bottom: 3px solid #C62F2F;
}

.tab-item:not(:last-child) {
  border-right: 1px solid #f0f0f0;
}

.count-badge {
  background: #C62F2F;
  color: white;
  font-size: 12px;
  min-width: 20px;
  height: 20px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 6px;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: scale(0.8);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

/* 卡片悬停效果 */
.card {
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  overflow: hidden;
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
}

.card img {
  transition: transform 0.5s ease;
}

.card:hover img {
  transform: scale(1.05);
}

/* 分页样式调整 */
.el-pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

/* 空状态样式 */
.front-container {
  min-height: 400px;
}
</style>