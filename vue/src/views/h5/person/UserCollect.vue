<template>
  <div class="h5-collect">
    <div class="page-header">我的收藏</div>

    <!-- 收藏类型选项卡 -->
    <div class="tabs">
      <div :class="['tab', { active: activeTab === 'scenic' }]" @click="switchTab('scenic')">
        景点收藏
        <span v-if="data.scenicTotal" class="badge">{{ data.scenicTotal }}</span>
      </div>
      <div :class="['tab', { active: activeTab === 'goods' }]" @click="switchTab('goods')">
        商品收藏
        <span v-if="data.goodsTotal" class="badge">{{ data.goodsTotal }}</span>
      </div>
    </div>

    <!-- 景点收藏 -->
    <div v-if="activeTab === 'scenic'">
      <div v-if="data.scenicTableData.length > 0" class="collect-grid">
        <div v-for="item in data.scenicTableData" :key="item.id" class="collect-card" @click="goToScenicDetail(item.id)">
          <img :src="item.scenicCover" class="collect-img" />
          <div class="collect-info">
            <div class="collect-name line1">{{ item.scenicName }}</div>
            <el-button type="danger" size="small" round @click.stop="scenicCancel(item.id)">取消收藏</el-button>
          </div>
        </div>
      </div>
      <div v-else class="empty-tip">暂无景点收藏</div>
      <div v-if="data.scenicTotal > data.scenicPageSize" class="pagination-wrap">
        <el-pagination background layout="prev, pager, next" small :page-size="data.scenicPageSize" v-model:current-page="data.scenicPageNum" :total="data.scenicTotal" @current-change="loadScenic" />
      </div>
    </div>

    <!-- 商品收藏 -->
    <div v-if="activeTab === 'goods'">
      <div v-if="data.goodsTableData.length > 0" class="collect-grid">
        <div v-for="item in data.goodsTableData" :key="item.id" class="collect-card" @click="goToGoodsDetail(item.id)">
          <img :src="item.goodsImg" class="collect-img" />
          <div class="collect-info">
            <div class="collect-name line1">{{ item.goodsName }}</div>
            <div class="collect-bottom">
              <span class="collect-price">￥{{ item.goodsPrice }}</span>
              <el-button type="danger" size="small" round @click.stop="goodsCancel(item.id)">取消收藏</el-button>
            </div>
          </div>
        </div>
      </div>
      <div v-else class="empty-tip">暂无商品收藏</div>
      <div v-if="data.goodsTotal > data.goodsPageSize" class="pagination-wrap">
        <el-pagination background layout="prev, pager, next" small :page-size="data.goodsPageSize" v-model:current-page="data.goodsPageNum" :total="data.goodsTotal" @current-change="loadGoods" />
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
    path: '/h5/scenicDetail',
    query: {
      id: id,
      fromTab: 'scenic'
    }
  })
}

// 跳转到商品详情（带上当前选项卡信息）
const goToGoodsDetail = (id) => {
  router.push({
    path: '/h5/goodsDetail',
    query: {
      id: id,
      fromTab: 'goods'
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
.h5-collect {
  padding: 12px;
  padding-bottom: 24px;
  background: #f8f9fc;
  min-height: 100vh;
}
.page-header {
  font-size: 20px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 12px;
}

/* 选项卡 */
.tabs {
  display: flex;
  background: white;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}
.tab {
  flex: 1;
  text-align: center;
  padding: 12px 0;
  font-size: 14px;
  color: #64748b;
  cursor: pointer;
  position: relative;
  transition: all 0.2s;
}
.tab.active {
  color: #C62F2F;
  font-weight: 600;
  background: #fef2f2;
}
.badge {
  display: inline-block;
  background: #C62F2F;
  color: white;
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 10px;
  margin-left: 4px;
}

/* 收藏网格 */
.collect-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}
.collect-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}
.collect-img {
  width: 100%;
  aspect-ratio: 4/3;
  object-fit: cover;
  display: block;
}
.collect-info {
  padding: 8px 10px 10px;
}
.collect-name {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
  margin-bottom: 6px;
}
.collect-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.collect-price {
  color: #f56c6c;
  font-weight: 700;
  font-size: 16px;
}
.empty-tip {
  text-align: center;
  padding: 40px;
  color: #94a3b8;
  font-size: 14px;
  background: white;
  border-radius: 16px;
}
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>