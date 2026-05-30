<template>
  <div class="front-container">
    <!-- 第一行开始 -->
    <div style="display: flex; grid-gap: 10px; margin-bottom: 30px">
      <div style="flex: 1">
        <div style="width: fit-content">
          <el-input @keyup.enter="search" prefix-icon="Search" style="width: 300px; height: 40px" v-model="data.scenicName" placeholder="请输入景点名称搜索"></el-input>
          <el-button @click="search" type="primary" style="height: 40px; margin-left: 5px">搜 索</el-button>
        </div>
        <!-- 轮播图 -->
        <el-carousel height="450px" style="margin-top: 10px">
          <el-carousel-item v-for="item in data.scenicCarouselList" :key="item.id">
            <img @click="router.push('/front/scenicDetail?id=' + item.scenicId)" :src="item.img" style="width: 100%; height: 100%; cursor: pointer">
          </el-carousel-item>
        </el-carousel>
      </div>
      <div class="card" style="width: 300px">
        <!-- 推荐位 -->
        <div style="display: flex; align-items: center; padding-bottom: 5px; border-bottom: 2px solid #C62F2F">
          <img src="@/assets/imgs/love.png" style="width: 25px">
          <div style="color: #C62F2F; font-weight: bold; font-size:20px; margin-left: 2px">为您推荐</div>
        </div>
        <div style="padding: 20px 0">
          <div class="top-item" @click="router.push('/front/scenicDetail?id=' + item.id)" style="cursor: pointer; display: flex; grid-gap: 10px; margin-bottom: 25px" v-for="item in data.recommendScenic" :key="item.id">
            <img style="width: 100px; height: 70px" :src="item.cover">
            <div class="line2" style="margin-bottom: 5px">{{ item.name }}</div>
          </div>
        </div>
      </div>
    </div>
    <!-- 第一行结束 -->

    <!-- 第二行开始 -->
    <div class="card" style="padding: 20px;">
      <div>
        <div style="display: flex; align-items: flex-end; padding-bottom: 5px; border-bottom: 2px solid #C62F2F; margin-bottom: 10px">
          <div style="flex: 1; display: flex; align-items: center">
            <img src="@/assets/imgs/hot.png" style="width: 25px">
            <div style="padding: 5px">
              <div style="color: #C62F2F; font-weight: bold; font-size:20px; margin-left: 2px">热门景点</div>
            </div>
          </div>
          <div @click="router.push('/front/scenic')" style="cursor: pointer; font-size: 13px">查看更多</div>
        </div>
      </div>
      <div style="margin-bottom: 40px">
        <el-row :gutter="20">
          <el-col :span="6" v-for="item in data.hotScenic" :key="item.id">
            <div @click="router.push('/front/scenicDetail?id=' + item.id)" class="item" style="width: 100%; border-radius: 5px; height: 240px">
              <img :src="item.cover" alt="" style="width: 100%; height: 180px; border-radius: 5px 5px 0 0">
              <div class="line1" style="font-size: 16px;">{{ item.name }}</div>
              <div>
                <span style="color: #666">浏览量：{{ item.visitCount }}</span>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>
    <!-- 第二行结束 -->
  </div>
</template>

<script setup>
import { reactive } from "vue";
import request from "@/utils/request";
import router from "@/router";

const data = reactive({
  scenicCarouselList: [],
  hotScenic: [],
  recommendScenic: []
})

const search = () => {
  if (data.scenicName){
    router.push('/front/scenic?name=' + data.scenicName)
    data.scenicName = null
  }
}

request.get('/scenicCarousel/selectAll').then(res => {
  data.scenicCarouselList = res.data
})

request.get('/scenic/selectAll').then(res => {
  data.hotScenic = res.data.sort((v1, v2) => v2.visitCount - v1.visitCount).splice(0, 4)
})

request.get('/scenic/selectAll').then(res => {
  data.recommendScenic = res.data.filter(v => v.recommend === '是').splice(0, 4)
})

</script>

<style>
.item {
  cursor: pointer;
}
.item:hover {
  border: 1.5px solid #C62F2F
}
.top-item:hover {
  color: #E05454;
}
</style>