<template>
  <div class="h5-goods-detail">
    <!-- 商品主图 -->
    <div class="goods-cover">
      <img :src="data.goods.img" class="goods-img" />
      <div class="collect-btn" @click="data.userCollect?.id ? removeCollect() : addCollect()">
        <el-icon :size="22" :color="data.userCollect?.id ? 'orange' : 'white'">
          <starFilled v-if="data.userCollect?.id" />
          <star v-else />
        </el-icon>
      </div>
    </div>

    <!-- 商品信息 -->
    <div class="info-card">
      <div class="goods-header">
        <div class="goods-name">
          <el-tag v-if="data.goods.recommend === '是'" size="small" color="#C62F2F" effect="dark" style="margin-right: 6px;">推荐</el-tag>
          {{ data.goods.name }}
        </div>
      </div>
      <div class="goods-price-row">
        <span class="price-symbol">￥</span>
        <span class="price-value">{{ data.goods.price }}</span>
      </div>
      <div class="goods-meta">
        <span>累计销量 {{ data.goods.saleCount }}</span>
        <span>剩余库存 {{ data.goods.store }}</span>
      </div>
      <div class="goods-desc">{{ data.goods.description }}</div>

      <!-- 操作栏 -->
      <div class="action-bar">
        <div class="num-control">
          <span class="num-label">数量</span>
          <el-input-number :min="1" v-model="data.num" size="small" />
        </div>
        <div class="action-btns">
          <el-button @click="addCart" type="danger" round size="default">
            <el-icon><ShoppingCart /></el-icon> 加入购物车
          </el-button>
          <el-button type="danger" round size="default" plain>立即购买</el-button>
        </div>
      </div>
    </div>

    <!-- 选项卡 -->
    <div class="tab-card">
      <div class="tab-header">
        <span
          :class="['tab-item', { active: data.current === '商品详情' }]"
          @click="changeTab('商品详情')">商品详情</span>
        <span
          :class="['tab-item', { active: data.current === '商品评论' }]"
          @click="changeTab('商品评论')">商品评论</span>
      </div>
      <div v-if="data.current === '商品详情'" class="tab-content" v-html="data.goods.content"></div>
      <div v-if="data.current === '商品评论'" class="tab-content">
        <div v-if="data.commentList.length === 0" class="empty-tip">暂无评论...</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import router from "@/router";
import request from "@/utils/request";
import {ElMessage} from "element-plus";
import { ShoppingCart, Star, StarFilled } from "@element-plus/icons-vue";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  id: router.currentRoute.value.query.id,
  goods: {},
  num: 1,
  current: '商品详情',
  commentList: [],
  userCollect: {}
})

const addCart = () => {
  request.post('/cart/add', {goodsId: data.id, num:data.num, userId: data.user.id}).then(res => {
    if( res.code === '200' ) {
      ElMessage.success('加入购物车成功')
    }else {
      ElMessage.error(res.msg)
    }
  })
}

//当前商品是否被当前登录的用户收藏
const loadCollect = () => {
  request.get('/goodsCollect/selectAll', {
    params:{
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
loadCollect()

//取消收藏
const removeCollect = () => {
  request.delete('/goodsCollect/delete/' + data.userCollect.id).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      loadCollect()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

//收藏
const addCollect = () => {
  request.post('/goodsCollect/add', {goodsId: data.id, userId: data.user.id}).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      loadCollect()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const changeTab = (tabName) => {
  data.current = tabName
}

const load = () => {
  request.get('/goods/selectById/' + data.id).then(res => {
    data.goods = res.data
  })
}
load()
</script>

<style scoped>
.h5-goods-detail {
  background: #f8f9fc;
  min-height: 100vh;
  padding-bottom: 24px;
}

/* 商品主图 */
.goods-cover {
  position: relative;
  width: 100%;
  aspect-ratio: 1/1;
  max-height: 375px;
  background: #f0f0f0;
}
.goods-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  position: absolute;
  inset: 0;
}
.collect-btn {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(0,0,0,0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

/* 信息卡片 */
.info-card {
  background: white;
  border-radius: 16px;
  margin: -16px 12px 12px;
  padding: 16px;
  position: relative;
  z-index: 2;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}
.goods-header {
  margin-bottom: 8px;
}
.goods-name {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  line-height: 1.4;
}
.goods-price-row {
  margin-bottom: 8px;
  display: flex;
  align-items: baseline;
  gap: 2px;
}
.price-symbol {
  color: #f56c6c;
  font-size: 16px;
  font-weight: 600;
}
.price-value {
  color: #f56c6c;
  font-size: 30px;
  font-weight: 700;
}
.goods-meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #94a3b8;
  margin-bottom: 10px;
}
.goods-desc {
  padding: 10px 12px;
  background: #f8f2eb;
  border-radius: 8px;
  font-size: 13px;
  color: #475569;
  line-height: 1.6;
  margin-bottom: 14px;
}

/* 操作栏 */
.action-bar {
  border-top: 1px solid #f1f5f9;
  padding-top: 14px;
}
.num-control {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}
.num-label {
  font-size: 14px;
  color: #475569;
}
.action-btns {
  display: flex;
  gap: 10px;
}
.action-btns .el-button {
  flex: 1;
  font-size: 13px;
}

/* 选项卡 */
.tab-card {
  background: white;
  border-radius: 16px;
  margin: 0 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}
.tab-header {
  display: flex;
  border-bottom: 1px solid #f0f0f0;
  padding: 0 12px;
}
.tab-item {
  padding: 14px 16px;
  font-size: 14px;
  color: #64748b;
  cursor: pointer;
  border-bottom: 2px solid transparent;
  transition: all 0.2s;
}
.tab-item.active {
  color: #C62F2F;
  font-weight: 600;
  border-bottom-color: #C62F2F;
}
.tab-content {
  padding: 16px;
  font-size: 14px;
  line-height: 1.8;
  color: #334155;
}
.empty-tip {
  text-align: center;
  padding: 30px;
  color: #94a3b8;
}
</style>