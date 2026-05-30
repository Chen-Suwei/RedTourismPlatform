<template>
  <div class="front-container" style="width: 60%">
    <div class="card" style="padding: 20px; display: flex; grid-gap: 20px; margin-bottom: 10px">
      <img :src="data.goods.img" alt="" style="width: 400px; height: 300px; border-radius: 5px; object-fit: cover;">
      <div style="flex: 1">
        <div style="display: flex; align-items: flex-start; grid-gap: 20px; margin-bottom: 10px">
          <div style="font-size: 22px; font-weight: bold; flex: 1; line-height: 25px" class="line1">
            {{ data.goods.name }}
          </div>
          <div style="width: fit-content; cursor: pointer; color: #666" @click="addCollect" v-if="!data.userCollect?.id">
            <el-icon style="position: relative; top: 2px" size="18"><star /></el-icon>收藏
          </div>
          <div style="width: fit-content; cursor: pointer; color: orange" @click="removeCollect" v-if="data.userCollect?.id">
            <el-icon style="position: relative; top: 2px" size="18"><starFilled /></el-icon>取消收藏
          </div>
        </div>
        <div style="display: flex; margin-bottom: 10px">
          <div style="width: 80px"><b>价格：</b></div>
          <div style="color: red; font-size: 24px; font-weight: bold">￥{{ data.goods.price }}</div>
        </div>
        <div style="display: flex; margin-bottom: 10px">
          <div style="width: 80px"><b>简介：</b></div>
          <div class="line2">{{ data.goods.description }}</div>
        </div>
        <div style="display: flex; margin-bottom: 10px">
          <div style="width: 80px"><b>分类：</b></div>
          <div>{{ data.goods.categoryName }}</div>
        </div>
        <div style="display: flex; margin-bottom: 10px">
          <div style="width: 80px"><b>景点：</b></div>
          <div>{{ data.goods.scenicName }}</div>
        </div>
        <div style="display: flex; margin-bottom: 10px">
          <div style="width: 80px"><b>库存：</b></div>
          <div>{{ data.goods.store }}</div>
        </div>
        <div style="display: flex; margin-bottom: 10px">
          <div style="width: 80px"><b>销量：</b></div>
          <div>{{ data.goods.saleCount }}</div>
        </div>
        <div style="display: flex; margin-bottom: 10px" class="line1">
          <div style="width: 80px"><b>浏览量：</b></div>
          <div>{{ data.goods.views }}</div>
        </div>

        <!-- 购买区域 -->
        <div style="margin-top: 20px; display: flex; align-items: center; gap: 10px;">
          <div style="display: flex; align-items: center; border: 1px solid #ddd; border-radius: 3px;">
            <el-button @click="data.num > 1 && data.num--" style="border: none; border-radius: 0;" size="small">-</el-button>
            <span style="padding: 0 15px; border-left: 1px solid #ddd; border-right: 1px solid #ddd;">{{ data.num }}</span>
            <el-button @click="data.num++" style="border: none; border-radius: 0;" size="small">+</el-button>
          </div>
          <el-button @click="addCart" style="height: 40px;" type="danger">加入购物车</el-button>
          <el-button @click="buyNow" style="height: 40px;" type="danger">立即购买</el-button>
        </div>
      </div>
    </div>

    <div class="card" style="padding: 20px; margin-bottom: 50px">
      <div style="font-size: 20px; padding-bottom: 10px; border-bottom: 1px solid #ddd">
        <span @click="data.currentTab = 'detail'" style="cursor: pointer; margin-right: 20px"
              :class="{'current-active': data.currentTab === 'detail' }">商品详情</span>
        <span @click="data.currentTab = 'comment'" style="cursor: pointer"
              :class="{'current-active': data.currentTab === 'comment' }">商品评论</span>
      </div>

      <!-- 商品详情 -->
      <div v-if="data.currentTab === 'detail'" style="padding: 10px" v-html="data.goods.content"></div>

      <!-- 商品评论 -->
      <div v-if="data.currentTab === 'comment'" style="min-height: 300px;">
        <div v-if="data.commentList.length === 0" style="padding: 50px; text-align: center; color: #666;">暂无评论...</div>
        <div v-else style="padding: 10px;">
          <div v-for="item in data.commentList" :key="item.id" style="display: flex; grid-gap: 10px; margin: 15px 0; border-bottom: 1px solid #eee; padding-bottom: 10px;">
            <img :src="item.userAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" alt="" style="width: 40px; height: 40px; border-radius: 50%; object-fit: cover;">
            <div style="flex: 1; text-align: left">
              <div style="display: flex; align-items: center; margin-bottom: 4px;">
                <span style="margin-right: 10px; font-weight: bold;">{{ item.userName || '匿名' }}</span>
                <el-rate v-model="item.score" disabled allow-half show-score style="display: inline-block;"></el-rate>
              </div>
              <div style="font-size: 13px; color: #999; margin-bottom: 5px">{{ item.time }}</div>
              <div style="color: #303133;">{{ item.content }}</div>
            </div>
          </div>
          <div style="margin-top: 20px; text-align: center;" v-if="data.commentTotal > data.pageSize">
            <el-pagination @current-change="loadComment" layout="prev, pager, next" :page-size="data.pageSize"
                           v-model:current-page="data.pageNum" :total="data.commentTotal" />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import {reactive, onMounted} from "vue";
import router from "@/router";
import request from "@/utils/request";
import {ElMessage} from "element-plus";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  id: router.currentRoute.value.query.id,
  goods: {},
  num: 1,
  userCollect: {},
  currentTab: 'detail',
  commentList: [],
  pageNum: 1,
  pageSize: 10,
  commentTotal: 0
})

// 加载商品详情
const load = () => {
  const id = data.id
  if (!id) {
    ElMessage.warning('商品ID缺失')
    return
  }
  request.get('/goods/selectById/' + id).then(res => {
    data.goods = res.data || {}
  })
}

// 当前商品是否被当前用户收藏
const loadCollect = () => {
  request.get('/goodsCollect/selectAll', {
    params: {
      goodsId: data.id,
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

// 收藏
const addCollect = () => {
  request.post('/goodsCollect/add', {goodsId: data.id, userId: data.user.id}).then(res => {
    if (res.code === '200') {
      ElMessage.success('收藏成功')
      loadCollect()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 取消收藏
const removeCollect = () => {
  request.delete('/goodsCollect/delete/' + data.userCollect.id).then(res => {
    if (res.code === '200') {
      ElMessage.success('已取消收藏')
      loadCollect()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 加入购物车
const addCart = () => {
  if (!data.user?.id) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  request.post('/cart/add', {goodsId: data.id, num: data.num, userId: data.user.id}).then(res => {
    if (res.code === '200') {
      ElMessage.success('加入购物车成功')
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 立即购买（先加购物车再跳转结算）
const buyNow = () => {
  if (!data.user?.id) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  request.post('/cart/add', {goodsId: data.id, num: data.num, userId: data.user.id}).then(res => {
    if (res.code === '200') {
      ElMessage.success('已加入购物车，即将跳转结算')
      router.push('/front/cart')
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  })
}

// 加载商品评论
const loadComment = () => {
  request.get('/goodsComment/selectPage', {
    params: {
      goodsId: data.id,
      pageNum: data.pageNum,
      pageSize: data.pageSize
    }
  }).then(res => {
    if (res.code === '200') {
      data.commentList = res.data?.list || []
      data.commentTotal = res.data?.total || 0
    }
  })
}

// 监听 tab 切换，切换到评论时加载数据
const origCurrentTab = data.currentTab
// 用 watch 方式
import { watch } from 'vue'
watch(() => data.currentTab, (val) => {
  if (val === 'comment' && data.commentList.length === 0) {
    loadComment()
  }
})

load()
loadCollect()
</script>

<style scoped>
.line1 {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.line2 {
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.current-active {
  color: #C62F2F !important;
  border-bottom: 2px solid #C62F2F !important;
  padding-bottom: 10px;
}
</style>