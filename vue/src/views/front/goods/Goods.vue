<template>
  <div class="front-container">
    <div style="display: flex; grid-gap: 20px; margin-bottom: 20px">
      <div style="flex: 1; display: contents; align-items: center; overflow-x: auto; white-space: nowrap; gap: 20px;">
        <div :class="{'active': null === data.categoryId}" @click="loadByCategory(null)"
             style="font-size: 16px; cursor: pointer; padding: 0 10px 5px; flex-shrink: 0;">全部分类</div>
      </div>
      <div style="flex: 1; display: flex; align-items: center; overflow-x: auto; white-space: nowrap; gap: 20px;">
        <div :class="{'active': item.id === data.categoryId}" @click="loadByCategory(item.id)"
             style="font-size: 16px; cursor: pointer; padding: 0 10px 5px; flex-shrink: 0;"
             v-for="item in data.categoryList" :key="item.id">{{ item.name }}</div>
      </div>
      <div>
        <el-input clearable @clear="load" style="height: 40px; width: 240px" v-model="data.name" placeholder="请输入商品名称搜索"></el-input>
        <el-button type="primary" style="height: 40px; margin-left: 5px">搜 索</el-button>
      </div>
    </div>
    <div v-if="data.total > 0">
      <el-row :gutter="20">
        <el-col :span="6" v-for="item in data.tableData" :key="item.id">
          <div @click="router.push('/front/goodsDetail?id=' + item.id)" class="card mod-item"
               style="width: 100%; padding: 0; border-radius: 5px; margin-bottom: 20px">
            <img :src="item.img" alt="" style="width: 100%; height: 180px; border-radius: 5px 5px 0 0">
            <div style="padding: 5px">
              <div class="line1" style="font-size: 18px; margin-bottom: 5px">{{ item.name }}</div>
              <div>
                <span style="color: red">￥</span><b style="color: red; font-size: 20px">{{ item.price }}</b>
                <span style="margin-left: 10px; color: #666">销量：{{ item.saleCount }}</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>

      <div v-if="data.total > 0">
        <el-pagination style="background-color: white; width: fit-content; padding: 5px 10px; border-radius: 5px" @current-change="load" layout="total, prev, pager, next"
                       v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total"/>
      </div>
    </div>
    <div v-else style="padding: 50px; text-align: center; color: #666">暂无数据...</div>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import router from "@/router";
import request from "@/utils/request";

const data = reactive({
  pageNum: 1,
  pageSize: 8,
  total: 0,
  name: router.currentRoute.value.query.name,
  tableData: [],
  goodsList: [],
  scenicId: null,
  scenicList: [],
  categoryId: null,
  categoryList: []
})

const loadByScenic = (goodsId) => {
  data.scenicId = goodsId
  load()
}

const loadByCategory = (goodsId) => {
  data.categoryId = goodsId
  load()
}

// 分页查询
const load = () => {
  request.get('/goods/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      status: '上架',
      name: data.name,
      scenicId: data.scenicId,
      categoryId: data.categoryId
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}
load()

const loadScenic = () => {
  request.get('/scenic/selectAll').then(res => {
    data.scenicList = res.data
  })
}
loadScenic()

const loadCategory = () => {
  request.get('/category/selectAll').then(res => {
    data.categoryList = res.data
  })
}
loadCategory()

const clearPathParam = () => {
  let url = location.href
  url = url.replace(/(\?|#)[^'"]*/, '');           //去除参数
  window.history.pushState({},0, url);
}
clearPathParam()
</script>

<style scoped>
.active {
  font-weight: bold;
  color: #333333;
  border-bottom: 2px solid #C62F2F;
}

.mod-item {
  cursor: pointer;
  transition: all 0.5s;
}
.mod-item:hover {
  transform: scale(1.05);
}

</style>